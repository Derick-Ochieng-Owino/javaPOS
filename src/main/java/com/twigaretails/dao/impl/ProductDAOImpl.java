package com.twigaretails.dao.impl;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.dao.ProductDAO;
import com.twigaretails.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class ProductDAOImpl implements ProductDAO {

    // 1. Add a new product
    @Override
    public boolean addProduct(Product product) throws SQLException {

        String sql = """
            INSERT INTO products (
                product_name,
                barcode,
                description,
                buying_price,
                selling_price,
                quantity,
                minimum_stock
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product.getProductName());
            statement.setString(2, product.getBarcode());
            statement.setString(3, product.getDescription());
            statement.setBigDecimal(4, product.getBuyingPrice());
            statement.setBigDecimal(5, product.getSellingPrice());
            statement.setInt(6, product.getQuantity());
            statement.setInt(7, product.getMinimumStock());

            return statement.executeUpdate() > 0;
        }
    }

    // 2. Retrieve all active products
    @Override
    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = """
            SELECT *
            FROM products
            WHERE active = TRUE
            ORDER BY product_name ASC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                products.add(mapResultSetToProduct(result));
            }
        }

        return products;
    }

    // 3. Retrieve a product using its ID
    @Override
    public Product getProductById(long productId) throws SQLException {

        String sql = """
            SELECT *
            FROM products
            WHERE product_id = ?
            AND active = TRUE
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, productId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapResultSetToProduct(result);
                }
            }
        }

        return null;
    }

    // 4. Update an existing product
    @Override
    public boolean updateProduct(Product product) throws SQLException {

        String sql = """
            UPDATE products
            SET product_name = ?,
                barcode = ?,
                description = ?,
                buying_price = ?,
                selling_price = ?,
                quantity = ?,
                minimum_stock = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE product_id = ?
            AND active = TRUE
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product.getProductName());
            statement.setString(2, product.getBarcode());
            statement.setString(3, product.getDescription());
            statement.setBigDecimal(4, product.getBuyingPrice());
            statement.setBigDecimal(5, product.getSellingPrice());
            statement.setInt(6, product.getQuantity());
            statement.setInt(7, product.getMinimumStock());
            statement.setLong(8, product.getProductId());

            return statement.executeUpdate() > 0;
        }
    }

    // 5. Deactivate a product
    @Override
    public boolean deactivateProduct(long productId) throws SQLException {

        String sql = """
            UPDATE products
            SET active = FALSE,
                updated_at = CURRENT_TIMESTAMP
            WHERE product_id = ?
            AND active = TRUE
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, productId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database records into Product objects
    private Product mapResultSetToProduct(ResultSet result)
            throws SQLException {

        Product product = new Product();

        product.setProductId(result.getLong("product_id"));
        product.setProductName(result.getString("product_name"));
        product.setBarcode(result.getString("barcode"));
        product.setDescription(result.getString("description"));
        product.setBuyingPrice(result.getBigDecimal("buying_price"));
        product.setSellingPrice(result.getBigDecimal("selling_price"));
        product.setQuantity(result.getInt("quantity"));
        product.setMinimumStock(result.getInt("minimum_stock"));
        product.setActive(result.getBoolean("active"));

        return product;
    }
}