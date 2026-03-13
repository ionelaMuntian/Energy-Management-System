package com.example.user_management_microservice.handlers.exceptions.model;

import java.util.Collection;
import java.util.Date;

/**
 * Standard error response format for REST exceptions.
 * Encapsulates metadata about the error, such as status, reason, resource, and detailed messages.
 */
public class ExceptionHandlerResponseDTO {

    private final Date timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String resource;
    private final Collection<?> details;

    public ExceptionHandlerResponseDTO(
            String resource,
            String error,
            int status,
            String message,
            Collection<?> details,
            String path
    ) {
        this.timestamp = new Date();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.resource = resource;
        this.details = details;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public String getResource() {
        return resource;
    }

    public Collection<?> getDetails() {
        return details;
    }
}
