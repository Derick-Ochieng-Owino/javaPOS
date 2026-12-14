package com.twigaretails.model;

import java.math.BigDecimal;

public class Product {

    // Product attributes
    private long productId;
    private String productName;
    private String barcode;
    private String description;
    private BigDecimal buyingPrice;
    private BigDecimal sellingPrice;
    private int quantity;
    private int minimumStock;
    private boolean active;

    // Default constructor
    public Product() {
    }

    // Constructor for creating a new product
    public Product(String productName, String barcode,
                   String description, BigDecimal buyingPrice,
                   BigDecimal sellingPrice, int quantity,
                   int minimumStock) {

        this.productName = productName;
        this.barcode = barcode;
        this.description = description;
        this.buyingPrice = buyingPrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.active = true;
    }

    // Getters and Setters

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBuyingPrice() {
        return buyingPrice;
    }

    public void setBuyingPrice(BigDecimal buyingPrice) {
        this.buyingPrice = buyingPrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Display product information
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", sellingPrice=" + sellingPrice +
                ", quantity=" + quantity +
                '}';
    }
}
































// public class User {

//     private Long userId;
//     private String fullName;
//     private String username;
//     private String passwordHash;
//     private String role;
//     private boolean active;
//     private LocalDateTime createdAt;

//     public User() {
//     }

//     public User(Long userId, String fullName, String username,
//                 String passwordHash, String role,
//                 boolean active, LocalDateTime createdAt) {

//         this.userId = userId;
//         this.fullName = fullName;
//         this.username = username;
//         this.passwordHash = passwordHash;
//         this.role = role;
//         this.active = active;
//         this.createdAt = createdAt;
//     }

//     public Long getUserId() {
//         return userId;
//     }

//     public void setUserId(Long userId) {
//         this.userId = userId;
//     }

//     public String getFullName() {
//         return fullName;
//     }

//     public void setFullName(String fullName) {
//         this.fullName = fullName;
//     }

//     public String getUsername() {
//         return username;
//     }

//     public void setUsername(String username) {
//         this.username = username;
//     }

//     public String getPasswordHash() {
//         return passwordHash;
//     }

//     public void setPasswordHash(String passwordHash) {
//         this.passwordHash = passwordHash;
//     }

//     public String getRole() {
//         return role;
//     }

//     public void setRole(String role) {
//         this.role = role;
//     }

//     public boolean isActive() {
//         return active;
//     }

//     public void setActive(boolean active) {
//         this.active = active;
//     }

//     public LocalDateTime getCreatedAt() {
//         return createdAt;
//     }

//     public void setCreatedAt(LocalDateTime createdAt) {
//         this.createdAt = createdAt;
//     }
// }