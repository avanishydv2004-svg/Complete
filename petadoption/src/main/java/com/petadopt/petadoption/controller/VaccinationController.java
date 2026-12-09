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

import com.petadopt.petadoption.dto.VaccinationCreateRequest;
import com.petadopt.petadoption.entity.VaccinationRequest;
import com.petadopt.petadoption.service.VaccinationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vaccination-requests")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    // User ka "Vaccinate My Pet" form
    @PostMapping
    public ResponseEntity<VaccinationRequest> create(@Valid @RequestBody VaccinationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vaccinationService.createRequest(request));
    }

    // Admin: saari requests
    @GetMapping
    public List<VaccinationRequest> getAll() {
        return vaccinationService.getAllRequests();
    }

    // User: apni requests (dashboard)
    @GetMapping("/user/{userId}")
    public List<VaccinationRequest> getByUser(@PathVariable Long userId) {
        return vaccinationService.getUserRequests(userId);
    }

    // Admin: "Completed" button
    @PatchMapping("/{id}/complete")
    public VaccinationRequest markAsCompleted(@PathVariable Long id) {
        return vaccinationService.markAsCompleted(id);
    }

    // User: "Cancel" button (userId se pakka hota hai ki apni hi request hai)
    @PatchMapping("/{id}/cancel")
    public VaccinationRequest cancel(@PathVariable Long id, @RequestParam Long userId) {
        return vaccinationService.cancelRequest(id, userId);
    }
}