package com.splitease.common.exception;

import org.springframework.http.HttpStatus;

public class ValidationException extends SplitEaseException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
    }

    public ValidationException(String message, Object details) {
        super(message, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST, details);
    }
}
