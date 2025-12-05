// TaskDTO.java - Data Transfer Object
package com.zentasks.dto;

// TaskDTO.java - Data Transfer Object
// package com.zentasks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CONCEPT 38: DTO (Data Transfer Object)
 *
 * DTOs are used to transfer data between layers, especially
 * between the API and external clients
 *
 * Why not use Entity directly?
 * 1. Hide internal structure (security)
 * 2. Prevent lazy loading issues (Hibernate sessions)
 * 3. Different validation rules for API vs database
 * 4. API stability (entity changes don't break API)
 * 5. Circular reference issues with JSON serialization
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {

    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Type is required")
    private String type;  // "DAILY_TASK" or "TODO"

    private String status;  // "PENDING", "COMPLETED", "SKIPPED"

    @NotNull(message = "Task date is required")
    private LocalDate taskDate;

    private LocalDate completedDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
