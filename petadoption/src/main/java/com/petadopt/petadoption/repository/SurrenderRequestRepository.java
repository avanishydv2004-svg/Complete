package com.petadopt.petadoption.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.SurrenderRequest;

public interface SurrenderRequestRepository extends JpaRepository<SurrenderRequest, Long> {

    // Naye request sabse upar
    List<SurrenderRequest> findAllByOrderByIdDesc();

    List<SurrenderRequest> findByUserIdOrderByIdDesc(Long userId);

    // "Pending" gino: jinka status diye gaye status se alag hai
    long countByStatusNot(String status);
}