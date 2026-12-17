package com.eventhub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String m) { super(m); }
    }
    public static class SoldOutException extends RuntimeException {
        public SoldOutException(String m) { super(m); }
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus s, String message) {
        return ResponseEntity.status(s).body(Map.of("status", s.value(), "message", message));
    }

    @ExceptionHandler(NotFoundException.class) ResponseEntity<?> notFound(NotFoundException e) { return body(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler(SoldOutException.class) ResponseEntity<?> soldOut(SoldOutException e) { return body(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<?> bad(IllegalArgumentException e) { return body(HttpStatus.BAD_REQUEST, e.getMessage()); }
    @ExceptionHandler(BadCredentialsException.class) ResponseEntity<?> creds(BadCredentialsException e) { return body(HttpStatus.UNAUTHORIZED, "Invalid email or password"); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> invalid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("status", 400, "message", "Validation failed: " + errors, "errors", errors));
    }
}
