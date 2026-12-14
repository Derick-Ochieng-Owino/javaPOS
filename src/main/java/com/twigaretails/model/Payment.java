package com.twigaretails.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private long paymentId;
    private long saleId;
    private BigDecimal amountPaid;
    private BigDecimal amountTendered;
    private BigDecimal changeGiven;
    private String paymentMethod;
    private String referenceNumber;
    private LocalDateTime paymentDate;

    public Payment() {
        this.paymentDate = LocalDateTime.now();
        this.amountPaid = BigDecimal.ZERO;
        this.amountTendered = BigDecimal.ZERO;
        this.changeGiven = BigDecimal.ZERO;
    }

    public void calculateChange() {

        if (amountTendered != null && amountPaid != null) {
            changeGiven = amountTendered.subtract(amountPaid);
        } else {
            changeGiven = BigDecimal.ZERO;
        }
    }

    public long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(long paymentId) {
        this.paymentId = paymentId;
    }

    public long getSaleId() {
        return saleId;
    }

    public void setSaleId(long saleId) {
        this.saleId = saleId;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
        calculateChange();
    }

    public BigDecimal getAmountTendered() {
        return amountTendered;
    }

    public void setAmountTendered(BigDecimal amountTendered) {
        this.amountTendered = amountTendered;
        calculateChange();
    }

    public BigDecimal getChangeGiven() {
        return changeGiven;
    }

    public void setChangeGiven(BigDecimal changeGiven) {
        this.changeGiven = changeGiven;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
}