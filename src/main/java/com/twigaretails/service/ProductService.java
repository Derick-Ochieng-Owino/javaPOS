package com.twigaretails.service;

import com.twigaretails.dao.ProductDAO;
import com.twigaretails.dao.impl.ProductDAOImpl;
import com.twigaretails.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAOImpl();
    }

    // Register a new product
    public boolean addProduct(Product product) throws SQLException {

        validateProduct(product);

        return productDAO.addProduct(product);
    }

    // Retrieve all active products
    public List<Product> getAllProducts() throws SQLException {

        return productDAO.getAllProducts();
    }

    // Find a product by ID
    public Product getProductById(long productId)
            throws SQLException {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID."
            );
        }

        return productDAO.getProductById(productId);
    }

    // Update an existing product
    public boolean updateProduct(Product product)
            throws SQLException {

        validateProduct(product);

        if (product.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID."
            );
        }

        return productDAO.updateProduct(product);
    }

    // Deactivate a product
    public boolean deactivateProduct(long productId)
            throws SQLException {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID."
            );
        }

        return productDAO.deactivateProduct(productId);
    }

    // Validate product information
    private void validateProduct(Product product) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null."
            );
        }

        if (product.getProductName() == null
                || product.getProductName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Product name is required."
            );
        }

        if (product.getBuyingPrice() == null
                || product.getSellingPrice() == null) {

            throw new IllegalArgumentException(
                    "Product prices are required."
            );
        }

        if (product.getBuyingPrice().compareTo(BigDecimal.ZERO) < 0
                || product.getSellingPrice()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Prices cannot be negative."
            );
        }

        if (product.getSellingPrice()
                .compareTo(product.getBuyingPrice()) < 0) {

            throw new IllegalArgumentException(
                    "Selling price cannot be lower than buying price."
            );
        }

        if (product.getQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative."
            );
        }

        if (product.getMinimumStock() < 0) {
            throw new IllegalArgumentException(
                    "Minimum stock cannot be negative."
            );
        }
    }
}