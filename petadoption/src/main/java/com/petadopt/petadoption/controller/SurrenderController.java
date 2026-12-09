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

import com.petadopt.petadoption.dto.SurrenderCreateRequest;
import com.petadopt.petadoption.entity.SurrenderRequest;
import com.petadopt.petadoption.service.SurrenderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/surrender-requests")
public class SurrenderController {

    private final SurrenderService surrenderService;

    public SurrenderController(SurrenderService surrenderService) {
        this.surrenderService = surrenderService;
    }

    // User ka "Send a Pet to Shelter" form
    @PostMapping
    public ResponseEntity<SurrenderRequest> create(@Valid @RequestBody SurrenderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(surrenderService.createRequest(request));
    }

    // Admin: saari requests
    @GetMapping
    public List<SurrenderRequest> getAll() {
        return surrenderService.getAllRequests();
    }

    // User: apni requests (dashboard)
    @GetMapping("/user/{userId}")
    public List<SurrenderRequest> getByUser(@PathVariable Long userId) {
        return surrenderService.getUserRequests(userId);
    }

    // Admin: "Reviewed" button
    @PatchMapping("/{id}/review")
    public SurrenderRequest markAsReviewed(@PathVariable Long id) {
        return surrenderService.markAsReviewed(id);
    }

    // User: "Cancel" button (userId se pakka hota hai ki apni hi request hai)
    @PatchMapping("/{id}/cancel")
    public SurrenderRequest cancel(@PathVariable Long id, @RequestParam Long userId) {
        return surrenderService.cancelRequest(id, userId);
    }
}