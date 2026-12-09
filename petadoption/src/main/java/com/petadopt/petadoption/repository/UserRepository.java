package com.petadopt.petadoption.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petadopt.petadoption.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);

    // Profile edit ke liye: apne ko chhodkar kisi aur ke paas wahi email / mobile to nahi
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByMobileAndIdNot(String mobile, Long id);
}