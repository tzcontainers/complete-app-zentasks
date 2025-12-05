// TaskController.java - REST API Controller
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

/**
 * CONCEPT 27: REST Controller
 *
 * @RestController combines:
 * - @Controller: Marks this as a Spring MVC controller
 * - @ResponseBody: Automatically converts return values to JSON
 *
 * This class handles HTTP requests and returns HTTP responses
 *
 * REST (Representational State Transfer) principles:
 * - Use HTTP methods semantically (GET, POST, PUT, DELETE)
 * - Stateless (each request is independent)
 * - Resource-based URLs (/api/tasks/123)
 * - Standard HTTP status codes (200, 404, 500)
 */
@RestController
@RequestMapping("/api/tasks")  // Base path for all endpoints
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")  // Allow requests from any origin (for development)
public class TaskController {

    private final TaskService taskService;

    /**
     * CONCEPT 28: HTTP Methods Mapping
     *
     * @GetMapping: HTTP GET - Retrieve data (safe, idempotent)
     * @PostMapping: HTTP POST - Create new resource
     * @PutMapping: HTTP PUT - Update entire resource (idempotent)
     * @PatchMapping: HTTP PATCH - Partial update
     * @DeleteMapping: HTTP DELETE - Delete resource (idempotent)
     *
     * Idempotent: Same request multiple times = same result
     * Safe: Doesn't modify server state
     */

    /**
     * GET /api/tasks
     * Returns all tasks
     *
     * CONCEPT 29: ResponseEntity
     *
     * ResponseEntity gives full control over HTTP response:
     * - Status code (200, 404, 500)
     * - Headers (Content-Type, Cache-Control)
     * - Body (JSON data)
     *
     * Alternative: Return just the data (Spring auto-wraps in 200 OK)
     */
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getAllTasks() {
        log.info("GET /api/tasks - Fetching all tasks");
        List<TaskDTO> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);  // 200 OK with body
    }

    /**
     * GET /api/tasks/{id}
     * Returns a specific task
     *
     * CONCEPT 30: Path Variables
     *
     * @PathVariable extracts values from URL path
     * /api/tasks/123 → id = 123
     *
     * RESTful URL design: /resource/{identifier}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id) {
        log.info("GET /api/tasks/{} - Fetching task", id);
        TaskDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * POST /api/tasks
     * Creates a new task
     *
     * CONCEPT 31: Request Body & Validation
     *
     * @RequestBody: Converts JSON from request body to Java object
     * @Valid: Triggers Bean Validation before method execution
     *
     * Example JSON:
     * {
     *   "title": "Morning exercise",
     *   "description": "30 min jog",
     *   "type": "DAILY_TASK",
     *   "taskDate": "2024-12-05"
     * }
     *
     * If validation fails (e.g., title is blank), Spring returns 400 Bad Request
     * with error details automatically
     */
    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        log.info("POST /api/tasks - Creating task: {}", taskDTO.getTitle());
        TaskDTO createdTask = taskService.createTask(taskDTO);

        /**
         * CONCEPT 32: HTTP Status Codes
         *
         * 201 CREATED: Resource successfully created
         * More semantically correct than 200 OK for creation
         *
         * Common status codes:
         * 200 OK: Success
         * 201 Created: Resource created
         * 204 No Content: Success, no body to return
         * 400 Bad Request: Invalid input
         * 401 Unauthorized: Not authenticated
         * 403 Forbidden: Not authorized
         * 404 Not Found: Resource doesn't exist
         * 500 Internal Server Error: Server error
         */
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    /**
     * PUT /api/tasks/{id}
     * Updates a task
     *
     * CONCEPT 33: Combining Path Variable and Request Body
     *
     * Path variable: Which resource to update
     * Request body: New data for the resource
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDTO taskDTO) {
        log.info("PUT /api/tasks/{} - Updating task", id);
        TaskDTO updatedTask = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * PATCH /api/tasks/{id}/complete
     * Marks a task as complete
     *
     * CONCEPT 34: Action-based Endpoints
     *
     * Sometimes you need endpoints for actions, not just CRUD
     * Use verbs in URL when it's not a simple CRUD operation
     *
     * Alternative design: PATCH with {"status": "COMPLETED"}
     * This approach is more semantic and easier to understand
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskDTO> completeTask(@PathVariable Long id) {
        log.info("PATCH /api/tasks/{}/complete - Completing task", id);
        TaskDTO completedTask = taskService.completeTask(id);
        return ResponseEntity.ok(completedTask);
    }

    @PatchMapping("/{id}/reopen")
    public ResponseEntity<TaskDTO> reopenTask(@PathVariable Long id) {
        log.info("PATCH /api/tasks/{}/reopen - Reopening task", id);
        TaskDTO reopenedTask = taskService.reopenTask(id);
        return ResponseEntity.ok(reopenedTask);
    }

    /**
     * DELETE /api/tasks/{id}
     * Deletes a task
     *
     * CONCEPT 35: No Content Response
     *
     * 204 No Content: Success, but no body to return
     * Appropriate for DELETE operations
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("DELETE /api/tasks/{} - Deleting task", id);
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();  // 204 No Content
    }

    /**
     * CONCEPT 36: Query Parameters
     *
     * @RequestParam extracts values from query string
     * /api/tasks/search?type=DAILY_TASK
     *
     * Optional parameters with default values
     */
    @GetMapping("/today")
    public ResponseEntity<List<TaskDTO>> getTodayTasks() {
        log.info("GET /api/tasks/today - Fetching today's tasks");
        List<TaskDTO> tasks = taskService.getTasksForToday();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/daily")
    public ResponseEntity<List<TaskDTO>> getDailyTasks() {
        log.info("GET /api/tasks/daily - Fetching daily tasks");
        List<TaskDTO> tasks = taskService.getDailyTasks();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/todos")
    public ResponseEntity<List<TaskDTO>> getTodos() {
        log.info("GET /api/tasks/todos - Fetching todos");
        List<TaskDTO> tasks = taskService.getTodos();
        return ResponseEntity.ok(tasks);
    }

    /**
     * CONCEPT 37: Analytics/Statistics Endpoints
     *
     * Separate endpoints for derived data (not direct CRUD)
     */
    @GetMapping("/stats/weekly")
    public ResponseEntity<WeeklyStatsDTO> getWeeklyStats() {
        log.info("GET /api/tasks/stats/weekly - Fetching weekly statistics");
        WeeklyStatsDTO stats = taskService.getWeeklyStats();
        return ResponseEntity.ok(stats);
    }
}

/**
 * TESTING THIS API:
 *
 * 1. Using curl:
 *    curl http://localhost:8080/api/tasks
 *
 * 2. Using Postman:
 *    - Set method to GET
 *    - URL: http://localhost:8080/api/tasks
 *    - Send
 *
 * 3. Using browser:
 *    - Navigate to http://localhost:8080/api/tasks
 *    - Only works for GET requests
 *
 * 4. Using JavaScript (from React app):
 *    fetch('http://localhost:8080/api/tasks')
 *      .then(res => res.json())
 *      .then(data => console.log(data));
 */

/**
 * KEY LEARNING POINTS:
 *
 * 1. RESTful API DESIGN:
 *    - Use nouns for resources (/tasks, not /getTasks)
 *    - Use HTTP methods for actions (GET, POST, PUT, DELETE)
 *    - Use HTTP status codes correctly
 *    - Stateless design (no session state)
 *
 * 2. LAYERED ARCHITECTURE:
 *    Request → Controller → Service → Repository → Database
 *    Response ← Controller ← Service ← Repository ← Database
 *
 * 3. DATA FLOW:
 *    JSON → @RequestBody → DTO → Service → Entity → Database
 *    Database → Entity → Service → DTO → @ResponseBody → JSON
 *
 * 4. ERROR HANDLING (next concept):
 *    - Controller advice for global exception handling
 *    - Convert exceptions to appropriate HTTP responses
 *
 * 5. CONTENT NEGOTIATION:
 *    - Accept: application/json (client wants JSON)
 *    - Content-Type: application/json (server sends JSON)
 *    - Spring handles this automatically
 *
 * 6. VERSIONING (production consideration):
 *    - /api/v1/tasks for version 1
 *    - /api/v2/tasks for version 2
 *    - Allows breaking changes without affecting existing clients
 */