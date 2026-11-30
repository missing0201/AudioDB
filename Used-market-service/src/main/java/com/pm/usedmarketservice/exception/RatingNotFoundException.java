package com.pm.usedmarketservice.exception;

public class RatingNotFoundException extends RuntimeException {     // 404
    public RatingNotFoundException(Long id) { super("Rating " + id + " not found"); }
}