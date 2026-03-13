package com.example.user_management_microservice.handlers.exceptions.model;

import org.springframework.http.HttpStatus;

import java.util.Collections;

/**
 * Thrown when a requested resource (e.g. user) does not exist in the system.
 */
public class ResourceNotFoundException extends CustomException {

    private static final String DEFAULT_MESSAGE = "Resource not found!";
    private static final HttpStatus STATUS = HttpStatus.NOT_FOUND;

    public ResourceNotFoundException(String resource) {
        super(DEFAULT_MESSAGE, STATUS, resource, Collections.emptyList());
    }
}
