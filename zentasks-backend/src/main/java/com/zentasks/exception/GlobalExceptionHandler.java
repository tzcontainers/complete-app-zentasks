package com.zentasks.exception;

// GlobalExceptionHandler.java
//package com.zentasks.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * CONCEPT 42: Global Exception Handler
 *
 * @RestControllerAdvice: Intercepts exceptions from all controllers
 * Converts exceptions to proper HTTP responses
 *
 * Without this, exceptions would show as 500 Internal Server Error
 * with stack traces (security risk!)
 *
 * This provides:
 * 1. Consistent error format across all endpoints
 * 2. Appropriate HTTP status codes
 * 3. User-friendly error messages
 * 4. Security (no stack traces to clients)
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * CONCEPT 43: Exception Handler Methods
     *
     * @ExceptionHandler: Catches specific exception types
     * Each method handles different exception scenarios
     */

    // Handle ResourceNotFoundException (404 Not Found)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            WebRequest request) {

        log.error("Resource not found: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    // Handle validation errors (400 Bad Request)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        log.error("Validation error: {}", ex.getMessage());

        /**
         * CONCEPT 44: Validation Error Response
         *
         * When @Valid fails, extract field-level errors
         * Return detailed error for each invalid field
         *
         * Example:
         * {
         *   "timestamp": "2024-12-05T14:30:00",
         *   "status": 400,
         *   "errors": {
         *     "title": "Title is required",
         *     "taskDate": "Task date is required"
         *   }
         * }
         */
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // Handle illegal state (400 Bad Request)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            IllegalStateException ex,
            WebRequest request) {

        log.error("Illegal state: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Handle all other exceptions (500 Internal Server Error)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            WebRequest request) {

        log.error("Unexpected error", ex);

        /**
         * CONCEPT 45: Generic Error Handling
         *
         * Catch-all for unexpected errors
         * Don't expose internal details to clients
         * Log full exception for debugging
         */
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred. Please try again later.",
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

/**
 * KEY LEARNING POINTS:
 *
 * 1. DTO PATTERN:
 *    - Separate API contracts from internal models
 *    - Enables API versioning
 *    - Prevents accidental exposure of sensitive data
 *
 * 2. EXCEPTION HANDLING STRATEGY:
 *    - Fail fast (throw exceptions early)
 *    - Handle centrally (don't repeat try-catch everywhere)
 *    - Log appropriately (ERROR for unexpected, WARN for expected)
 *    - Return user-friendly messages
 *
 * 3. HTTP STATUS CODE SEMANTICS:
 *    - 4xx: Client error (bad request, not found, unauthorized)
 *    - 5xx: Server error (database down, null pointer exception)
 *    - Choose codes that match the error type
 *
 * 4. SECURITY CONSIDERATIONS:
 *    - Never expose stack traces to clients
 *    - Generic messages for 500 errors
 *    - Log detailed errors server-side
 *    - Validate all inputs
 *
 * 5. DEBUGGING:
 *    - Correlation IDs for tracking requests
 *    - Structured logging (timestamp, level, message)
 *    - Exception cause chains
 */