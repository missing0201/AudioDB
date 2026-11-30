package com.pm.usedmarketservice.exception;

public class InvalidListingException extends RuntimeException {      // 400
    public InvalidListingException(String message) { super(message); }
}