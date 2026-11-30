package com.pm.usedmarketservice.exception;

public class NotAllowedException extends RuntimeException {          // 403
    public NotAllowedException(String message) { super(message); }
}