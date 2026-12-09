package com.petadopt.petadoption.exception;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Saare errors ek hi jagah se JSON me badalte hain
@RestControllerAdvice
public class GlobalExceptionHandler {

    // { "errors": { "email": "..." } }
    @ExceptionHandler(FieldException.class)
    public ResponseEntity<Map<String, Map<String, String>>> handleFieldException(FieldException ex) {

        Map<String, String> errors = new HashMap<>();
        errors.put(ex.getField(), ex.getMessage());

        Map<String, Map<String, String>> body = new HashMap<>();
        body.put("errors", errors);

        return ResponseEntity.badRequest().body(body);
    }

    // Form validation ke errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        Map<String, Map<String, String>> body = new HashMap<>();
        body.put("errors", errors);

        return ResponseEntity.badRequest().body(body);
    }

    // { "message": "Pet not found with id 5" }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {

        Map<String, String> body = new HashMap<>();
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // { "message": "Only 1 Rocky available" }
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(BadRequestException ex) {

        Map<String, String> body = new HashMap<>();
        body.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(body);
    }
}