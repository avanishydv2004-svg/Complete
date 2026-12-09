package com.petadopt.petadoption.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// Payment page ka data (adoption aur product dono ke liye)
public class PaymentRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotEmpty(message = "At least one request is required")
    private List<Long> requestIds;

    // Adoption ke liye: online ya reserve. Product ke liye: online ya cod.
    @NotBlank(message = "Payment mode is required")
    private String paymentMode;

    // Sirf online (Razorpay) payment me chahiye
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Long> getRequestIds() {
        return requestIds;
    }

    public void setRequestIds(List<Long> requestIds) {
        this.requestIds = requestIds;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }

    public String getRazorpaySignature() {
        return razorpaySignature;
    }

    public void setRazorpaySignature(String razorpaySignature) {
        this.razorpaySignature = razorpaySignature;
    }
}