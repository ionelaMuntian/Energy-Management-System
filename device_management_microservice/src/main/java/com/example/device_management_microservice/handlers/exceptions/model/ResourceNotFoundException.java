package com.example.device_management_microservice.handlers.exceptions.model;

import org.springframework.http.HttpStatus;
import java.util.Collections;

public class ResourceNotFoundException extends CustomException {

    private static final String MESSAGE = "Resource not found!";
    private static final HttpStatus STATUS = HttpStatus.NOT_FOUND;

    public ResourceNotFoundException(String resourceName) {
        super(MESSAGE, STATUS, resourceName, Collections.emptyList());
    }
}