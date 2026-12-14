package com.twigaretails.twigaretails;

import com.twigaretails.dao.ProductDAO;
import com.twigaretails.dao.impl.ProductDAOImpl;
import com.twigaretails.model.Product;

import java.math.BigDecimal;

public class ProductDAOTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAOImpl();

        try {
            System.out.println("==================================");
            System.out.println("   TWIGA RETAILS - PRODUCT TEST");
            System.out.println("==================================");

            // Create a sample product
            String barcode = "TEST-" + System.currentTimeMillis();

            Product product = new Product(
                    "Test Sugar 1KG",
                    barcode,
                    "Sample product for testing",
                    new BigDecimal("120.00"),
                    new BigDecimal("150.00"),
                    50,
                    5
            );

            // Register product
            boolean added = productDAO.addProduct(product);

            if (added) {
                System.out.println("\nProduct registered successfully!");
            }

            // Retrieve products
            System.out.println("\nREGISTERED PRODUCTS:");

            for (Product p : productDAO.getAllProducts()) {
                System.out.println("--------------------------");
                System.out.println("ID: " + p.getProductId());
                System.out.println("Name: " + p.getProductName());
                System.out.println("Selling Price: " + p.getSellingPrice());
                System.out.println("Quantity: " + p.getQuantity());
            }

        } catch (Exception e) {
            System.out.println("Product test failed!");
            e.printStackTrace();
        }
    }
}