package com.twigaretails.dao.impl;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.dao.SalesDAO;
import com.twigaretails.model.Payment;
import com.twigaretails.model.Sale;
import com.twigaretails.model.SaleItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SalesDAOImpl implements SalesDAO {

    private static final DateTimeFormatter TRANSACTION_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * Represents the latest product information retrieved
     * while its database row is locked.
     */
    private record ProductSnapshot(
            String productName,
            BigDecimal sellingPrice,
            int quantity,
            boolean active
    ) {
    }

    @Override
    public Sale completeSale(Sale sale) throws SQLException {

        validateBasicSale(sale);

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Lock products and retrieve their latest database values.
                Map<Long, ProductSnapshot> lockedProducts =
                        lockProducts(connection, sale);

                // Recalculate the total using current database prices.
                BigDecimal totalAmount =
                        calculateSaleTotal(sale, lockedProducts);

                // Validate the payment against the recalculated total.
                validatePayment(sale.getPayment(), totalAmount);

                // Generate a unique transaction reference.
                String transactionNumber = generateTransactionNumber();

                // Save the main sale record.
                long saleId = insertSale(
                        connection,
                        sale,
                        transactionNumber,
                        totalAmount
                );

                // Save individual products sold.
                insertSaleItems(connection, saleId, sale);

                // Deduct the sold quantities from inventory.
                deductStock(connection, sale);

                // Save payment information.
                insertPayment(
                        connection,
                        saleId,
                        sale.getPayment()
                );

                // Everything succeeded. Commit the transaction.
                connection.commit();

                // Update the Java model with generated information.
                sale.setSaleId(saleId);
                sale.setTransactionNumber(transactionNumber);
                sale.setTotalAmount(totalAmount);
                sale.setStatus("completed");

                return sale;

            } catch (SQLException | RuntimeException exception) {

                // If anything fails, undo every database operation.
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }
        }
    }

    /**
     * Performs initial validation before opening the transaction.
     */
    private void validateBasicSale(Sale sale) throws SQLException {

        if (sale == null) {
            throw new SQLException("Sale information is missing.");
        }

        if (sale.getSaleItems() == null
                || sale.getSaleItems().isEmpty()) {

            throw new SQLException("The shopping cart is empty.");
        }

        if (sale.getPayment() == null) {
            throw new SQLException("Payment information is missing.");
        }

        Set<Long> productIds = new HashSet<>();

        for (SaleItem item : sale.getSaleItems()) {

            if (item == null) {
                throw new SQLException("Invalid product in the cart.");
            }

            if (item.getProductId() <= 0) {
                throw new SQLException("Invalid product ID.");
            }

            if (item.getQuantity() <= 0) {
                throw new SQLException(
                        "Product quantity must be greater than zero."
                );
            }

            if (!productIds.add(item.getProductId())) {
                throw new SQLException(
                        "Duplicate product entries detected in the cart."
                );
            }
        }
    }

    /**
     * Locks product rows in ascending product ID order.
     * This helps reduce deadlocks when multiple cashiers
     * complete transactions simultaneously.
     */
    private Map<Long, ProductSnapshot> lockProducts(
            Connection connection,
            Sale sale
    ) throws SQLException {

        Map<Long, ProductSnapshot> products = new HashMap<>();

        String sql = """
                SELECT product_name,
                       selling_price,
                       quantity,
                       active
                FROM products
                WHERE product_id = ?
                FOR UPDATE
                """;

        // Sort IDs so concurrent transactions lock products consistently.
        java.util.List<Long> productIds = sale.getSaleItems()
                .stream()
                .map(SaleItem::getProductId)
                .sorted()
                .toList();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Long productId : productIds) {

                statement.setLong(1, productId);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException(
                                "Product ID " + productId
                                + " does not exist."
                        );
                    }

                    String productName =
                            result.getString("product_name");

                    BigDecimal sellingPrice =
                            result.getBigDecimal("selling_price");

                    int quantity =
                            result.getInt("quantity");

                    boolean active =
                            result.getBoolean("active");

                    if (!active) {
                        throw new SQLException(
                                productName + " is no longer available."
                        );
                    }

                    products.put(
                            productId,
                            new ProductSnapshot(
                                    productName,
                                    sellingPrice,
                                    quantity,
                                    active
                            )
                    );
                }
            }
        }

        // Check available stock after locking all required products.
        for (SaleItem item : sale.getSaleItems()) {

            ProductSnapshot product =
                    products.get(item.getProductId());

            if (item.getQuantity() > product.quantity()) {

                throw new SQLException(
                        "Insufficient stock for "
                        + product.productName()
                        + ". Available: "
                        + product.quantity()
                );
            }
        }

        return products;
    }

    /**
     * Recalculates the sale using current selling prices
     * from PostgreSQL instead of trusting the cart prices.
     */
    private BigDecimal calculateSaleTotal(
            Sale sale,
            Map<Long, ProductSnapshot> products
    ) throws SQLException {

        BigDecimal total = BigDecimal.ZERO;

        for (SaleItem item : sale.getSaleItems()) {

            ProductSnapshot product =
                    products.get(item.getProductId());

            BigDecimal currentPrice = product.sellingPrice();

            if (currentPrice == null
                    || currentPrice.signum() < 0) {

                throw new SQLException(
                        "Invalid selling price for "
                        + product.productName()
                );
            }

            // Preserve the current product name and price in the sale.
            item.setProductName(product.productName());
            item.setUnitPrice(currentPrice);

            item.calculateSubtotal();

            total = total.add(item.getSubtotal());
        }

        if (total.signum() <= 0) {
            throw new SQLException(
                    "Sale total must be greater than zero."
            );
        }

        return total;
    }

    /**
     * Validates payment information.
     */
    private void validatePayment(
            Payment payment,
            BigDecimal totalAmount
    ) throws SQLException {

        String method = payment.getPaymentMethod();

        if (method == null || method.isBlank()) {
            throw new SQLException("Select a payment method.");
        }

        method = method.trim().toLowerCase();

        if (!method.equals("cash")
                && !method.equals("mpesa")
                && !method.equals("card")) {

            throw new SQLException(
                    "Unsupported payment method."
            );
        }

        payment.setPaymentMethod(method);

        BigDecimal amountPaid = payment.getAmountPaid();
        BigDecimal amountTendered = payment.getAmountTendered();

        if (amountPaid == null
                || amountPaid.compareTo(totalAmount) != 0) {

            throw new SQLException(
                    "Payment amount must equal the sale total."
            );
        }

        if (amountTendered == null
                || amountTendered.signum() <= 0) {

            throw new SQLException(
                    "Enter a valid payment amount."
            );
        }

        if (method.equals("cash")) {

            if (amountTendered.compareTo(totalAmount) < 0) {

                throw new SQLException(
                        "Cash received is less than the sale total."
                );
            }

        } else {

            if (amountTendered.compareTo(totalAmount) != 0) {

                throw new SQLException(
                        "M-Pesa and card payments must match "
                        + "the sale total."
                );
            }
        }

        BigDecimal change = amountTendered.subtract(totalAmount);

        payment.setChangeGiven(change);
    }

    /**
     * Generates a unique transaction number.
     */
    private String generateTransactionNumber() {

        String date = LocalDateTime.now()
                .format(TRANSACTION_DATE_FORMAT);

        String uniquePart = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        return "TR-" + date + "-" + uniquePart;
    }

    /**
     * Inserts the main sale record.
     */
    private long insertSale(
            Connection connection,
            Sale sale,
            String transactionNumber,
            BigDecimal totalAmount
    ) throws SQLException {

        String sql = """
                INSERT INTO sales (
                    transaction_number,
                    user_id,
                    total_amount,
                    status
                )
                VALUES (?, ?, ?, ?)
                RETURNING sale_id, sale_date
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, transactionNumber);

            if (sale.getUserId() == null) {
                statement.setNull(2, Types.BIGINT);
            } else {
                statement.setLong(2, sale.getUserId());
            }

            statement.setBigDecimal(3, totalAmount);
            statement.setString(4, "completed");

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    throw new SQLException(
                            "Failed to create sale record."
                    );
                }

                long saleId = result.getLong("sale_id");

                Timestamp saleTimestamp =
                        result.getTimestamp("sale_date");

                if (saleTimestamp != null) {
                    sale.setSaleDate(
                            saleTimestamp.toLocalDateTime()
                    );
                }

                return saleId;
            }
        }
    }

    /**
     * Inserts individual sale items.
     * The database calculates subtotal automatically.
     */
    private void insertSaleItems(
            Connection connection,
            long saleId,
            Sale sale
    ) throws SQLException {

        String sql = """
                INSERT INTO sale_items (
                    sale_id,
                    product_id,
                    quantity,
                    unit_price
                )
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (SaleItem item : sale.getSaleItems()) {

                statement.setLong(1, saleId);
                statement.setLong(2, item.getProductId());
                statement.setInt(3, item.getQuantity());
                statement.setBigDecimal(4, item.getUnitPrice());

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    /**
     * Deducts purchased quantities from inventory.
     */
    private void deductStock(
            Connection connection,
            Sale sale
    ) throws SQLException {

        String sql = """
                UPDATE products
                SET quantity = quantity - ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE product_id = ?
                  AND quantity >= ?
                  AND active = TRUE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (SaleItem item : sale.getSaleItems()) {

                statement.setInt(1, item.getQuantity());
                statement.setLong(2, item.getProductId());
                statement.setInt(3, item.getQuantity());

                int affectedRows = statement.executeUpdate();

                if (affectedRows != 1) {

                    throw new SQLException(
                            "Stock deduction failed for product ID "
                            + item.getProductId()
                    );
                }
            }
        }
    }

    /**
     * Records the payment.
     */
    private void insertPayment(
            Connection connection,
            long saleId,
            Payment payment
    ) throws SQLException {

        String sql = """
                INSERT INTO payments (
                    sale_id,
                    amount_paid,
                    amount_tendered,
                    change_given,
                    payment_method,
                    reference_number
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, saleId);
            statement.setBigDecimal(2, payment.getAmountPaid());
            statement.setBigDecimal(3, payment.getAmountTendered());
            statement.setBigDecimal(4, payment.getChangeGiven());
            statement.setString(5, payment.getPaymentMethod());

            if (payment.getReferenceNumber() == null
                    || payment.getReferenceNumber().isBlank()) {

                statement.setNull(6, Types.VARCHAR);

            } else {

                statement.setString(
                        6,
                        payment.getReferenceNumber().trim()
                );
            }

            statement.executeUpdate();
        }
    }
}