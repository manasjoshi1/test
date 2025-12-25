package com.splitease.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends SplitEaseException {
    public ResourceNotFoundException(String resourceName, Object id) {
        super(
            String.format("%s not found with id: %s", resourceName, id),
            "RESOURCE_NOT_FOUND",
            HttpStatus.NOT_FOUND
        );
    }

    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
