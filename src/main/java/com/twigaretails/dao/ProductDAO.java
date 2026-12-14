package com.twigaretails.dao;

import com.twigaretails.model.Product;
import java.sql.SQLException;
import java.util.List;

public interface ProductDAO {

    // Register a new product
    boolean addProduct(Product product) throws SQLException;

    // Retrieve all active products
    List<Product> getAllProducts() throws SQLException;

    // Find a product using its ID
    Product getProductById(long productId) throws SQLException;

    // Update existing product details
    boolean updateProduct(Product product) throws SQLException;

    // Deactivate a product instead of permanently deleting it
    boolean deactivateProduct(long productId) throws SQLException;
}