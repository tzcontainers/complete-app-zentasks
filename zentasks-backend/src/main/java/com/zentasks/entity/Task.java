package com.zentasks.entity;

//package com.zentasks.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 1000)
    private String description;

    private String type;      // DAILY_TASK or TODO

    private String status;    // PENDING, COMPLETED, SKIPPED

    private LocalDate taskDate;

    private LocalDate completedDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
