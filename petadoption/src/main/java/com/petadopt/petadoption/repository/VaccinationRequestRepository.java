package com.petadopt.petadoption.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.VaccinationRequest;

public interface VaccinationRequestRepository extends JpaRepository<VaccinationRequest, Long> {

    // Naye request sabse upar
    List<VaccinationRequest> findAllByOrderByIdDesc();

    List<VaccinationRequest> findByUserIdOrderByIdDesc(Long userId);

    // "Pending" gino: jinka status diye gaye status se alag hai
    long countByStatusNot(String status);
}