package com.example.shoppingapplicationbeckend.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom application exception carrying an HTTP status and optional error code.
 */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String error;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.error = null;
    }

    public ApiException(HttpStatus status, String message, String error) {
        super(message);
        this.status = status;
        this.error = error;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }
}

