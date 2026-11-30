package com.pm.usedmarketservice.exception;

public class ListingNotFoundException extends RuntimeException {     // 404
    public ListingNotFoundException(Long id) { super("Listing " + id + " not found"); }
}