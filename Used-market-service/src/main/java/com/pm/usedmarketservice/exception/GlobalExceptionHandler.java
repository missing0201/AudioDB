package com.pm.usedmarketservice.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static ResponseEntity<Map<String, String>> body(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleBadParam(MethodArgumentTypeMismatchException ex) {
        return body(HttpStatus.BAD_REQUEST, "Invalid value for '" + ex.getName() + "'");
    }

    @ExceptionHandler(InvalidListingException.class)
    public ResponseEntity<Map<String, String>> handleInvalid(InvalidListingException ex) {
        return body(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ListingNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ListingNotFoundException ex) {
        return body(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NotAllowedException.class)
    public ResponseEntity<Map<String, String>> handleNotAllowed(NotAllowedException ex) {
        return body(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // ConcurrencyFailureException covers optimistic lock failures and database deadlocks
    @ExceptionHandler({ListingStateException.class, ConcurrencyFailureException.class})
    public ResponseEntity<Map<String, String>> handleConflict(RuntimeException ex) {
        return body(HttpStatus.CONFLICT, ex instanceof ListingStateException
                ? ex.getMessage() : "This item was changed by someone else. Please retry.");
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<Map<String, String>> handleExternal(ExternalServiceException ex) {
        log.error("Dependency failure: {}", ex.getMessage());
        return body(HttpStatus.BAD_GATEWAY, ex.getMessage());
    }

    @ExceptionHandler(InvalidTradeTransitionException.class)
    public ResponseEntity<Map<String, String>> handleTransition(InvalidTradeTransitionException ex) {
        return body(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(TradeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTradeNotFound(TradeNotFoundException ex) {
        return body(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleIntegrity(
            org.springframework.dao.DataIntegrityViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMostSpecificCause().getMessage());
        return body(HttpStatus.CONFLICT, "That action conflicts with another change. Please retry.");
    }

    @ExceptionHandler(RatingNotAllowedException.class)
    public ResponseEntity<Map<String, String>> handleRatingNotAllowed(RatingNotAllowedException ex) {
        return body(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RatingNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRatingNotFound(RatingNotFoundException ex) {
        return body(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}