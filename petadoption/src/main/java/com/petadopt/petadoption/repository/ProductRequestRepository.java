package com.petadopt.petadoption.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.ProductRequest;

public interface ProductRequestRepository extends JpaRepository<ProductRequest, Long> {

    List<ProductRequest> findAllByOrderByIdDesc();

    List<ProductRequest> findByUserIdOrderByIdDesc(Long userId);

    // Dashboard ke liye: jo abhi Delivered nahi hue
    long countByStatusNot(String status);
}