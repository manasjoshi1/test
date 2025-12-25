package com.splitease.common.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends SplitEaseException {
    public ForbiddenException(String message) {
        super(message, "FORBIDDEN", HttpStatus.FORBIDDEN);
    }
}
