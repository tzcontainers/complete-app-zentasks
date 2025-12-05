#!/bin/bash

# ZenTasks Project Setup Script
# This script creates the complete project structure and all necessary files

echo "🚀 Setting up ZenTasks Backend Project..."

# Navigate to Downloads folder
cd ~/Downloads || cd %USERPROFILE%\Downloads

# Create project directory
PROJECT_DIR="zentasks-backend"
mkdir -p "$PROJECT_DIR"
cd "$PROJECT_DIR"

echo "📁 Creating directory structure..."

# Create directory structure
mkdir -p src/main/java/com/zentasks/{controller,service,repository,model,dto,exception}
mkdir -p src/main/resources
mkdir -p src/test/java/com/zentasks

echo "📝 Creating source files..."


# ============================================================================
# pom.xml
# ============================================================================
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.zentasks</groupId>
    <artifactId>zentasks-backend</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>ZenTasks Backend</name>
    <description>Task management application backend with Spring Boot</description>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
EOF

# ============================================================================
# application.properties
# ============================================================================
cat > src/main/resources/application.properties << 'EOF'
# Server Configuration
server.port=8080
spring.application.name=ZenTasks

# H2 Database
spring.datasource.url=jdbc:h2:mem:zentasksdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.root=INFO
logging.level.com.zentasks=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n
EOF

# ============================================================================
# Main Application
# ============================================================================
cat > src/main/java/com/zentasks/ZenTasksApplication.java << 'EOF'
package com.zentasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class ZenTasksApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZenTasksApplication.class, args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:3000", "http://localhost:8080")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
EOF

# ============================================================================
# Task Entity
# ============================================================================
cat > src/main/java/com/zentasks/model/Task.java << 'EOF'
package com.zentasks.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Task title cannot be empty")
    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false, length = 20)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.PENDING;

    @NotNull
    @Column(nullable = false)
    private LocalDate taskDate;

    @Column
    private LocalDate completedDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (taskDate == null) {
            taskDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = TaskStatus.COMPLETED;
        this.completedDate = LocalDate.now();
    }

    public void reopen() {
        this.status = TaskStatus.PENDING;
        this.completedDate = null;
    }

    public enum TaskType {
        DAILY_TASK,
        TODO
    }

    public enum TaskStatus {
        PENDING,
        COMPLETED,
        SKIPPED
    }
}
EOF

# ============================================================================
# Repository
# ============================================================================
cat > src/main/java/com/zentasks/repository/TaskRepository.java << 'EOF'
package com.zentasks.repository;

import com.zentasks.model.Task;
import com.zentasks.model.Task.TaskStatus;
import com.zentasks.model.Task.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTaskDate(LocalDate date);
    List<Task> findByType(TaskType type);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByTaskDateAndStatus(LocalDate date, TaskStatus status);
    List<Task> findByTypeAndStatus(TaskType type, TaskStatus status);
    List<Task> findByTaskDateBetween(LocalDate startDate, LocalDate endDate);
    List<Task> findByTypeOrderByTaskDateDesc(TaskType type);
    List<Task> findByTitleContainingIgnoreCase(String keyword);
    boolean existsByTaskDateAndTitleAndType(LocalDate date, String title, TaskType type);
}
EOF

# ============================================================================
# DTOs
# ============================================================================
cat > src/main/java/com/zentasks/dto/TaskDTO.java << 'EOF'
package com.zentasks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Type is required")
    private String type;
    
    private String status;
    
    @NotNull(message = "Task date is required")
    private LocalDate taskDate;
    
    private LocalDate completedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
EOF

cat > src/main/java/com/zentasks/dto/WeeklyStatsDTO.java << 'EOF'
package com.zentasks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyStatsDTO {
    private long totalTasks;
    private long completedTasks;
    private double completionRate;
    
    public String getFormattedCompletionRate() {
        return String.format("%.1f%%", completionRate);
    }
}
EOF

# ============================================================================
# Exceptions
# ============================================================================
cat > src/main/java/com/zentasks/exception/ResourceNotFoundException.java << 'EOF'
package com.zentasks.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
EOF

cat > src/main/java/com/zentasks/exception/ErrorResponse.java << 'EOF'
package com.zentasks.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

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
EOF

cat > src/main/java/com/zentasks/exception/GlobalExceptionHandler.java << 'EOF'
package com.zentasks.exception;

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

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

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
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        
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
    
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            IllegalStateException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            WebRequest request) {
        
        log.error("Unexpected error", ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred",
                request.getDescription(false).replace("uri=", "")
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
EOF

# ============================================================================
# Service
# ============================================================================
cat > src/main/java/com/zentasks/service/TaskService.java << 'EOF'
package com.zentasks.service;

import com.zentasks.dto.TaskDTO;
import com.zentasks.dto.WeeklyStatsDTO;
import com.zentasks.exception.ResourceNotFoundException;
import com.zentasks.model.Task;
import com.zentasks.model.Task.TaskStatus;
import com.zentasks.model.Task.TaskType;
import com.zentasks.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;

    @Transactional(readOnly = true)
    public List<TaskDTO> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TaskDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return convertToDTO(task);
    }

    @Transactional
    public TaskDTO createTask(TaskDTO taskDTO) {
        Task task = new Task();
        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setType(TaskType.valueOf(taskDTO.getType()));
        task.setTaskDate(taskDTO.getTaskDate());
        task.setStatus(TaskStatus.PENDING);
        
        Task savedTask = taskRepository.save(task);
        return convertToDTO(savedTask);
    }

    @Transactional
    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        if (taskDTO.getTitle() != null) {
            task.setTitle(taskDTO.getTitle());
        }
        if (taskDTO.getDescription() != null) {
            task.setDescription(taskDTO.getDescription());
        }
        if (taskDTO.getTaskDate() != null) {
            task.setTaskDate(taskDTO.getTaskDate());
        }
        
        Task updatedTask = taskRepository.save(task);
        return convertToDTO(updatedTask);
    }

    @Transactional
    public TaskDTO completeTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException("Task is already completed");
        }
        
        task.complete();
        Task completedTask = taskRepository.save(task);
        return convertToDTO(completedTask);
    }

    @Transactional
    public TaskDTO reopenTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        task.reopen();
        Task reopenedTask = taskRepository.save(task);
        return convertToDTO(reopenedTask);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<TaskDTO> getTasksForToday() {
        return taskRepository.findByTaskDate(LocalDate.now())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskDTO> getDailyTasks() {
        return taskRepository.findByType(TaskType.DAILY_TASK)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskDTO> getTodos() {
        return taskRepository.findByType(TaskType.TODO)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WeeklyStatsDTO getWeeklyStats() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        
        List<Task> weekTasks = taskRepository.findByTaskDateBetween(weekAgo, today);
        
        long totalTasks = weekTasks.size();
        long completedTasks = weekTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();
        
        double completionRate = totalTasks > 0 ? (completedTasks * 100.0 / totalTasks) : 0.0;
        
        return new WeeklyStatsDTO(totalTasks, completedTasks, completionRate);
    }

    private TaskDTO convertToDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setType(task.getType().name());
        dto.setStatus(task.getStatus().name());
        dto.setTaskDate(task.getTaskDate());
        dto.setCompletedDate(task.getCompletedDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        return dto;
    }
}
EOF

# ============================================================================
# Controller
# ============================================================================
cat > src/main/java/com/zentasks/controller/TaskController.java << 'EOF'
package com.zentasks.controller;

import com.zentasks.dto.TaskDTO;
import com.zentasks.dto.WeeklyStatsDTO;
import com.zentasks.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<TaskDTO>> getAllTasks() {
        List<TaskDTO> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id) {
        TaskDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO createdTask = taskService.createTask(taskDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO updatedTask = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(updatedTask);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskDTO> completeTask(@PathVariable Long id) {
        TaskDTO completedTask = taskService.completeTask(id);
        return ResponseEntity.ok(completedTask);
    }

    @PatchMapping("/{id}/reopen")
    public ResponseEntity<TaskDTO> reopenTask(@PathVariable Long id) {
        TaskDTO reopenedTask = taskService.reopenTask(id);
        return ResponseEntity.ok(reopenedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/today")
    public ResponseEntity<List<TaskDTO>> getTodayTasks() {
        List<TaskDTO> tasks = taskService.getTasksForToday();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/daily")
    public ResponseEntity<List<TaskDTO>> getDailyTasks() {
        List<TaskDTO> tasks = taskService.getDailyTasks();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/todos")
    public ResponseEntity<List<TaskDTO>> getTodos() {
        List<TaskDTO> tasks = taskService.getTodos();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/stats/weekly")
    public ResponseEntity<WeeklyStatsDTO> getWeeklyStats() {
        WeeklyStatsDTO stats = taskService.getWeeklyStats();
        return ResponseEntity.ok(stats);
    }
}
EOF

# ============================================================================
# README
# ============================================================================
cat > README.md << 'EOF'
# ZenTasks Backend

A Spring Boot REST API for task management.

## Quick Start

1. Build: `mvn clean install`
2. Run: `mvn spring-boot:run`
3. Access: http://localhost:8080/api/tasks

## H2 Console

- URL: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:zentasksdb
- Username: sa
- Password: (blank)

## API Endpoints

- GET /api/tasks - Get all tasks
- POST /api/tasks - Create task
- GET /api/tasks/{id} - Get task by ID
- PUT /api/tasks/{id} - Update task
- DELETE /api/tasks/{id} - Delete task
- PATCH /api/tasks/{id}/complete - Complete task
- GET /api/tasks/today - Get today's tasks
- GET /api/tasks/stats/weekly - Get weekly stats
EOF

echo ""
echo "✅ Project setup complete!"
echo ""
echo "📁 Location: $(pwd)"
echo ""
echo "🚀 Next steps:"
echo "   1. cd $PROJECT_DIR"
echo "   2. mvn clean install"
echo "   3. mvn spring-boot:run"
echo ""
echo "🌐 Then access:"
echo "   - API: http://localhost:8080/api/tasks"
echo "   - H2 Console: http://localhost:8080/h2-console"
echo ""
echo "📚 Happy coding! 🎉"