package com.petadopt.petadoption.exception;

// Jab pet ya product database me mile hi nahi
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}