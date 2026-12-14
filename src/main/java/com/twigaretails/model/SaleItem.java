package com.twigaretails.model;

import java.math.BigDecimal;

public class SaleItem {

    private long saleItemId;
    private long saleId;
    private long productId;

    // Used for displaying the receipt.
    // The product name is retrieved from the products table.
    private String productName;

    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public SaleItem() {
    }

    public SaleItem(long productId, String productName,
                    int quantity, BigDecimal unitPrice) {

        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;

        calculateSubtotal();
    }

    public void calculateSubtotal() {

        if (unitPrice != null && quantity > 0) {
            subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }

    public long getSaleItemId() {
        return saleItemId;
    }

    public void setSaleItemId(long saleItemId) {
        this.saleItemId = saleItemId;
    }

    public long getSaleId() {
        return saleId;
    }

    public void setSaleId(long saleId) {
        this.saleId = saleId;
    }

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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}