package com.petadopt.petadoption.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.AdoptionRequest;

public interface AdoptionRequestRepository extends JpaRepository<AdoptionRequest, Long> {

    // Naye request sabse upar
    List<AdoptionRequest> findAllByOrderByIdDesc();

    List<AdoptionRequest> findByUserIdOrderByIdDesc(Long userId);

    // Dashboard ke liye: jo abhi Adopted nahi hue
    long countByStatusNot(String status);
}