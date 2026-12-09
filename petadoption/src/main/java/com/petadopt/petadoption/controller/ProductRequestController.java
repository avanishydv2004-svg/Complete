package com.petadopt.petadoption.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.petadopt.petadoption.dto.PaymentRequest;
import com.petadopt.petadoption.dto.ProductOrderCreateRequest;
import com.petadopt.petadoption.entity.ProductRequest;
import com.petadopt.petadoption.service.ProductRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product-requests")
public class ProductRequestController {

    private final ProductRequestService productRequestService;

    public ProductRequestController(ProductRequestService productRequestService) {
        this.productRequestService = productRequestService;
    }

    // Order form submit
    @PostMapping
    public ResponseEntity<List<ProductRequest>> create(@Valid @RequestBody ProductOrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productRequestService.createRequests(request));
    }

    // Payment
    @PostMapping("/pay")
    public List<ProductRequest> pay(@Valid @RequestBody PaymentRequest request) {
        return productRequestService.pay(request);
    }

    // Admin: saari requests
    @GetMapping
    public List<ProductRequest> getAll() {
        return productRequestService.getAllRequests();
    }

    // User: apni requests (My Orders)
    @GetMapping("/user/{userId}")
    public List<ProductRequest> getByUser(@PathVariable Long userId) {
        return productRequestService.getUserRequests(userId);
    }

    // Admin: "Delivered" button
    @PatchMapping("/{id}/deliver")
    public ProductRequest markAsDelivered(@PathVariable Long id) {
        return productRequestService.markAsDelivered(id);
    }

    // User: "Cancel" button (userId se pakka hota hai ki apni hi request hai)
    @PatchMapping("/{id}/cancel")
    public ProductRequest cancel(@PathVariable Long id, @RequestParam Long userId) {
        return productRequestService.cancelRequest(id, userId);
    }
}