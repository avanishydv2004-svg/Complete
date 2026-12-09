package com.petadopt.petadoption.dto;

// Razorpay popup kholne ke liye React ko ye chahiye
public class PaymentOrderResponse {

    private String orderId;

    // Paise me (Rs. 1 = 100 paise)
    private long amount;

    private String currency;

    // Public Key Id (secret nahi)
    private String keyId;

    public PaymentOrderResponse(String orderId, long amount, String currency, String keyId) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
    }

    public String getOrderId() {
        return orderId;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getKeyId() {
        return keyId;
    }
}