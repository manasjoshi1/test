package com.splitease.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends SplitEaseException {
    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED", HttpStatus.UNAUTHORIZED);
    }
}
