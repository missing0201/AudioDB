package com.pm.usedmarketservice.exception;

public class TradeNotFoundException extends RuntimeException {            // 404
    public TradeNotFoundException(Long id) { super("Trade " + id + " not found"); }
}