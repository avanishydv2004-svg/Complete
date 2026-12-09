package com.petadopt.petadoption.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// "Razorpay order banao" ke liye React se aane wala data
public class PaymentOrderRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotEmpty(message = "At least one request is required")
    private List<Long> requestIds;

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
}