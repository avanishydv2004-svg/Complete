package com.petadopt.petadoption.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petadopt.petadoption.dto.PaymentOrderRequest;
import com.petadopt.petadoption.dto.PaymentOrderResponse;
import com.petadopt.petadoption.service.AdoptionService;
import com.petadopt.petadoption.service.ProductRequestService;

import jakarta.validation.Valid;

// Razorpay ka order banane ke endpoints
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final AdoptionService adoptionService;
    private final ProductRequestService productRequestService;

    public PaymentController(AdoptionService adoptionService,
                             ProductRequestService productRequestService) {
        this.adoptionService = adoptionService;
        this.productRequestService = productRequestService;
    }

    // Pet adoption payment ke liye order
    @PostMapping("/adoption-order")
    public PaymentOrderResponse createAdoptionOrder(@Valid @RequestBody PaymentOrderRequest request) {
        return adoptionService.createPaymentOrder(request);
    }

    // Product order payment ke liye order
    @PostMapping("/product-order")
    public PaymentOrderResponse createProductOrder(@Valid @RequestBody PaymentOrderRequest request) {
        return productRequestService.createPaymentOrder(request);
    }
}