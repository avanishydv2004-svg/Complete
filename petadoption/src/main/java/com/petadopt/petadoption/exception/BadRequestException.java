package com.petadopt.petadoption.exception;

// Jab kaam business rule ki wajah se nahi ho sakta (jaise stock kam hai)
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}