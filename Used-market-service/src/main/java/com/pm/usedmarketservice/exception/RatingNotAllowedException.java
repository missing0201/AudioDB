package com.pm.usedmarketservice.exception;

public class RatingNotAllowedException extends RuntimeException {   // 409
    public RatingNotAllowedException(String message) { super(message); }
}