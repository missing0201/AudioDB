package com.pm.personalaudioservice.exception;

import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(
                error -> errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(errors);
    }

    // Errors coming back from sound-signature-service over gRPC
    @ExceptionHandler(StatusRuntimeException.class)
    public ResponseEntity<Map<String, String>> handleGrpcException(StatusRuntimeException ex) {
        HttpStatus status = switch (ex.getStatus().getCode()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case ALREADY_EXISTS -> HttpStatus.CONFLICT;
            case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case PERMISSION_DENIED -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.BAD_GATEWAY;
        };
        log.warn("Sound signature call failed: {}", ex.getStatus());
        String description = ex.getStatus().getDescription();
        Map<String, String> errors = new HashMap<>();
        errors.put("message", status == HttpStatus.BAD_GATEWAY || description == null
                ? "Sound signature service error"
                : description);
        return ResponseEntity.status(status).body(errors);
    }

    @ExceptionHandler(ModelAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleModelAlreadyExistsException(ModelAlreadyExistsException ex) {

        log.warn("Model already exists! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Model already exists!");
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(EarphoneNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEarphoneNotFoundException(EarphoneNotFoundException ex) {
        log.warn("Earphone not found! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Earphone not found!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors);
    }

    @ExceptionHandler(DriverNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleDriverNotFoundException(DriverNotFoundException ex) {
        log.warn("Driver not found! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Driver not found!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors);
    }

    @ExceptionHandler(BrandNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleBrandNotFoundException(BrandNotFoundException ex) {
        log.warn("Brand not found! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Brand not found!");
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errors);
    }

    @ExceptionHandler(HeadphoneNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleHeadphoneNotFoundException(HeadphoneNotFoundException ex) {

        log.warn("Headphone not found! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Headphone not found!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors);
    }

    @ExceptionHandler(DriverTypeDuplicateException.class)
    public ResponseEntity<Map<String, String>> handleDriverTypeDuplicateException(DriverTypeDuplicateException ex) {
        log.warn("Driver type duplicate! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Driver type duplicate!");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errors);
    }

    @ExceptionHandler(DriverTypeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleDriverTypeNotFoundException(DriverTypeNotFoundException ex) {
        log.warn("Driver type not found! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Driver type not found!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors);
    }

    @ExceptionHandler(DriverFieldNullException.class)
    public ResponseEntity<Map<String, String>> handleDriverFieldNullException(DriverFieldNullException ex) {
        log.warn("Driver field null! {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Driver field null!");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
