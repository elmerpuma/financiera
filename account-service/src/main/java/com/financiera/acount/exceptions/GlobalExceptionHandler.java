package com.financiera.acount.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(ex.getMessage(), HttpStatus.NOT_FOUND, request));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String,Object>> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(ex.getMessage(), HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).toList();
        String msg = errors.isEmpty() ? "Validación inválida" : errors.get(0);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorWithErrors(msg, HttpStatus.BAD_REQUEST, request, errors));
    }

    private Map<String,Object> error(String message, HttpStatus status, HttpServletRequest request) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", message,
                "path", request.getRequestURI()
        );
    }

    private Map<String,Object> errorWithErrors(String message, HttpStatus status, HttpServletRequest request, List<String> errors) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", message,
                "errors", errors,
                "path", request.getRequestURI()
        );
    }
}