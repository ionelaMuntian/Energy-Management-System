package com.example.user_management_microservice.handlers.exceptions.model;

import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.List;

/**
 * A generic custom exception that supports HTTP status codes,
 * resource identifiers, and a list of validation or domain-specific error messages.
 */
public class CustomException extends RuntimeException {

    private final String resource;
    private final HttpStatus status;
    private final List<String> validationErrors;

    public CustomException(String message, HttpStatus status, String resource, List<String> validationErrors) {
        super(message);
        this.resource = resource;
        this.status = status;
        this.validationErrors = validationErrors != null ? validationErrors : Collections.emptyList();
    }

    public String getResource() {
        return resource;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
