package com.pm.messagingservice.exception;

public class InvalidMessageException extends RuntimeException {        // 400
    public InvalidMessageException(String message) { super(message); }
}