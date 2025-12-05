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
