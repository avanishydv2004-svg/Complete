package com.petadopt.petadoption.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.Pet;

public interface PetRepository extends JpaRepository<Pet, Long> {

    // Sabse badi ID wala pet (naya ID banane ke kaam aata hai)
    Optional<Pet> findTopByOrderByIdDesc();
}