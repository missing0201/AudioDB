package com.pm.mediaservice.exception;

public class MediaAccessDeniedException extends RuntimeException {
    public MediaAccessDeniedException(String message) { super(message); }
}