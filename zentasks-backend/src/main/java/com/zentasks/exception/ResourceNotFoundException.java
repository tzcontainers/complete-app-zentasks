package com.zentasks.exception;

// ===================================================================
// EXCEPTION HANDLING
// ===================================================================

// ResourceNotFoundException.java
//package com.zentasks.exception;

/**
 * CONCEPT 40: Custom Exceptions
 *
 * Custom exceptions for domain-specific errors
 * Makes error handling more semantic
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
