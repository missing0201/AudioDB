package com.pm.usedmarketservice.exception;

public class ExternalServiceException extends RuntimeException {     // 502
    public ExternalServiceException(String message) { super(message); }
}