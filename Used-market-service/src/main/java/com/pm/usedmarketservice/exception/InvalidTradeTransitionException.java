package com.pm.usedmarketservice.exception;

public class InvalidTradeTransitionException extends RuntimeException {   // 409
    public InvalidTradeTransitionException(String message) { super(message); }
}