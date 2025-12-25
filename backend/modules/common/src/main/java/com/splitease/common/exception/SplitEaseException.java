package com.splitease.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class SplitEaseException extends RuntimeException {
    private final String code;
    private final HttpStatus status;
    private final Object details;

    public SplitEaseException(String message, String code, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
        this.details = null;
    }

    public SplitEaseException(String message, String code, HttpStatus status, Object details) {
        super(message);
        this.code = code;
        this.status = status;
        this.details = details;
    }
}
