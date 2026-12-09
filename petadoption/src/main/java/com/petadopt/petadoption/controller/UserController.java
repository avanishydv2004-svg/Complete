package com.petadopt.petadoption.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petadopt.petadoption.dto.ProfileUpdateRequest;
import com.petadopt.petadoption.dto.UserResponse;
import com.petadopt.petadoption.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    // Profile edit (email, mobile, address)
    @PutMapping("/{id}")
    public UserResponse updateProfile(@PathVariable Long id,
                                      @Valid @RequestBody ProfileUpdateRequest request) {
        return authService.updateProfile(id, request);
    }
}