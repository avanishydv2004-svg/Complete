package com.petadopt.petadoption.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findTopByOrderByIdDesc();
}