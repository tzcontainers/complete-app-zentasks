package com.zentasks.exception;

// ErrorResponse.java
//package com.zentasks.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * CONCEPT 41: Error Response DTO
 *
 * Standardized error response format
 * Sent to clients when exceptions occur
 *
 * Example JSON:
 * {
 *   "timestamp": "2024-12-05T14:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Task not found with id: 123",
 *   "path": "/api/tasks/123"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}
