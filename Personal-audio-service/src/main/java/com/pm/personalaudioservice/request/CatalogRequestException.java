package com.pm.personalaudioservice.request;

import org.springframework.http.HttpStatus;

/** Carries the HTTP status to answer with: 400 bad input, 404 unknown id, 409 already reviewed. */
public class CatalogRequestException extends RuntimeException {
    private final HttpStatus status;

    public CatalogRequestException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
