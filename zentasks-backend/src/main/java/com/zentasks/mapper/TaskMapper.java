package com.zentasks.mapper;

import com.zentasks.dto.TaskDTO;
import com.zentasks.entity.Task;

public class TaskMapper {

    public static TaskDTO toDTO(Task t) {
        return new TaskDTO(
                t.getId(),
                t.getTitle(),
                t.getDescription(),
                t.getType(),
                t.getStatus(),
                t.getTaskDate(),
                t.getCompletedDate(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }

    public static Task toEntity(TaskDTO dto) {
        return Task.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .type(dto.getType())
                .status(dto.getStatus())
                .taskDate(dto.getTaskDate())
                .completedDate(dto.getCompletedDate())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }
}
