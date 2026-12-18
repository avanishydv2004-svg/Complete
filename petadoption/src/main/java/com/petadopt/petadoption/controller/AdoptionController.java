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

import com.petadopt.petadoption.dto.AdoptionCreateRequest;
import com.petadopt.petadoption.dto.PaymentRequest;
import com.petadopt.petadoption.entity.AdoptionRequest;
import com.petadopt.petadoption.service.AdoptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    // Adopt form submit + meeting book
    @PostMapping
    public ResponseEntity<List<AdoptionRequest>> create(@Valid @RequestBody AdoptionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adoptionService.createRequests(request));
    }

    // Payment (meeting ke baad)
    @PostMapping("/pay")
    public List<AdoptionRequest> pay(@Valid @RequestBody PaymentRequest request) {
        return adoptionService.pay(request);
    }

    // Admin: saari requests
    @GetMapping
    public List<AdoptionRequest> getAll() {
        return adoptionService.getAllRequests();
    }

    // User: apni requests (My Orders)
    @GetMapping("/user/{userId}")
    public List<AdoptionRequest> getByUser(@PathVariable Long userId) {
        return adoptionService.getUserRequests(userId);
    }

    // Admin: "Meeting Done" button
    @PatchMapping("/{id}/meeting-done")
    public AdoptionRequest markMeetingDone(@PathVariable Long id) {
        return adoptionService.markMeetingDone(id);
    }

    // Admin: "Adopted" button
    @PatchMapping("/{id}/adopt")
    public AdoptionRequest markAsAdopted(@PathVariable Long id) {
        return adoptionService.markAsAdopted(id);
    }

    // User: "Cancel" button (userId se pakka hota hai ki apni hi request hai)
    @PatchMapping("/{id}/cancel")
    public AdoptionRequest cancel(@PathVariable Long id, @RequestParam Long userId) {
        return adoptionService.cancelRequest(id, userId);
    }
}