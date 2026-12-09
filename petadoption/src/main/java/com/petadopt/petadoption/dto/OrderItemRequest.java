package com.petadopt.petadoption.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Cart ka ek item: kaunsa pet ya product, aur kitni quantity
public class OrderItemRequest {

    @NotNull(message = "Item id is required")
    private Long itemId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}