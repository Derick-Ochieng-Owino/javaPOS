package com.twigaretails.service;

import com.twigaretails.dao.SalesDAO;
import com.twigaretails.dao.impl.SalesDAOImpl;
import com.twigaretails.model.Payment;
import com.twigaretails.model.Sale;
import com.twigaretails.model.SaleItem;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class SalesService {

    private final SalesDAO salesDAO;

    public SalesService() {
        this.salesDAO = new SalesDAOImpl();
    }

    // Constructor for testing or alternative DAO implementations.
    public SalesService(SalesDAO salesDAO) {
        this.salesDAO = salesDAO;
    }

    //Validates and processes a customer sale.
    public Sale completeSale(Sale sale) throws SQLException {
        validateSale(sale);
        return salesDAO.completeSale(sale);
    }

    //Validates the sale before sending it to the database.
    private void validateSale(Sale sale) throws SQLException {

        if (sale == null) {
            throw new SQLException("Sale information is missing.");
        }

        if (sale.getSaleItems() == null
                || sale.getSaleItems().isEmpty()) {

            throw new SQLException(
                    "Cannot complete checkout. The cart is empty."
            );
        }

        if (sale.getPayment() == null) {
            throw new SQLException(
                    "Payment information is required."
            );
        }

        Set<Long> productIds = new HashSet<>();

        for (SaleItem item : sale.getSaleItems()) {

            if (item == null) {
                throw new SQLException(
                        "Invalid product information in the cart."
                );
            }

            if (item.getProductId() <= 0) {
                throw new SQLException("Invalid product selected.");
            }

            if (item.getQuantity() <= 0) {
                throw new SQLException(
                        "Product quantity must be greater than zero."
                );
            }

            if (!productIds.add(item.getProductId())) {
                throw new SQLException(
                        "A product appears more than once in the cart."
                );
            }
        }

        validatePayment(sale.getPayment());
    }

    /**
     * Validates the payment information.
     */
    private void validatePayment(Payment payment) throws SQLException {

        String method = payment.getPaymentMethod();

        if (method == null || method.isBlank()) {
            throw new SQLException(
                    "Please select a payment method.");
        }

        method = method.trim().toLowerCase();

        if (!method.equals("cash")&& !method.equals("mpesa")&& !method.equals("card")) {
            throw new SQLException(
                    "Invalid payment method selected."
            );
        }

        payment.setPaymentMethod(method);
        BigDecimal amountPaid = payment.getAmountPaid();
        BigDecimal amountTendered = payment.getAmountTendered();

        if (amountPaid == null || amountPaid.signum() <= 0) {
            throw new SQLException(
                    "Invalid payment amount."
            );
        }

        if (amountTendered == null
                || amountTendered.signum() <= 0) {

            throw new SQLException(
                    "Please enter the amount received."
            );
        }

        if (method.equals("cash")) {

            if (amountTendered.compareTo(amountPaid) < 0) {
                throw new SQLException(
                        "The amount received is insufficient."
                );
            }

        } else {

            if (amountTendered.compareTo(amountPaid) != 0) {
                throw new SQLException(
                        "M-Pesa and card payments must match "
                        + "the payment amount."
                );
            }
        }

        payment.setChangeGiven(
                amountTendered.subtract(amountPaid)
        );
    }
}