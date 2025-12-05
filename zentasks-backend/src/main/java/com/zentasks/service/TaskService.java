package com.zentasks.service;

import com.zentasks.dto.TaskDTO;
import com.zentasks.dto.WeeklyStatsDTO;
import com.zentasks.entity.Task;
import com.zentasks.exception.ResourceNotFoundException;
import com.zentasks.mapper.TaskMapper;
import com.zentasks.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    // ----------------------------------------------------
    // GET ALL
    // ----------------------------------------------------
    public List<TaskDTO> getAllTasks() {
        return repo.findAll()
                .stream()
                .map(TaskMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------
    // GET BY ID
    // ----------------------------------------------------
    public TaskDTO getTaskById(Long id) {
        Task task = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        return TaskMapper.toDTO(task);
    }

    // ----------------------------------------------------
    // CREATE
    // ----------------------------------------------------
    public TaskDTO createTask(@Valid TaskDTO dto) {

        Task task = TaskMapper.toEntity(dto);

        task.setStatus("PENDING");
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        // For TODO tasks → no taskDate needed
        if ("TODO".equals(dto.getType())) {
            task.setTaskDate(null);
        }

        return TaskMapper.toDTO(repo.save(task));
    }

    // ----------------------------------------------------
    // UPDATE
    // ----------------------------------------------------
    public TaskDTO updateTask(Long id, @Valid TaskDTO dto) {

        Task task = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setType(dto.getType());
        task.setTaskDate(dto.getTaskDate());
        task.setUpdatedAt(LocalDateTime.now());

        return TaskMapper.toDTO(repo.save(task));
    }

    // ----------------------------------------------------
    // COMPLETE TASK
    // ----------------------------------------------------
    public TaskDTO completeTask(Long id) {

        Task task = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        task.setStatus("COMPLETED");
        task.setCompletedDate(LocalDate.now());
        task.setUpdatedAt(LocalDateTime.now());

        return TaskMapper.toDTO(repo.save(task));
    }

    // ----------------------------------------------------
    // REOPEN TASK
    // ----------------------------------------------------
    public TaskDTO reopenTask(Long id) {

        Task task = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        task.setStatus("PENDING");
        task.setCompletedDate(null);
        task.setUpdatedAt(LocalDateTime.now());

        return TaskMapper.toDTO(repo.save(task));
    }

    // ----------------------------------------------------
    // DELETE
    // ----------------------------------------------------
    public void deleteTask(Long id) {
        if (!repo.existsById(id))
            throw new ResourceNotFoundException("Task not found: " + id);
        repo.deleteById(id);
    }

    // ----------------------------------------------------
    // DAILY TASKS
    // ----------------------------------------------------
    public List<TaskDTO> getDailyTasks() {
        return repo.findByType("DAILY_TASK")
                .stream()
                .map(TaskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksForToday() {
        return repo.findByTaskDate(LocalDate.now())
                .stream()
                .map(TaskMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------
    // TODOS
    // ----------------------------------------------------
    public List<TaskDTO> getTodos() {
        return repo.findByType("TODO")
                .stream()
                .map(TaskMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------
    // WEEKLY STATS
    // ----------------------------------------------------
    public WeeklyStatsDTO getWeeklyStats() {

        List<Task> tasks = repo.findAll();

        long total = tasks.size();
        long completed = tasks.stream()
                .filter(t -> "COMPLETED".equals(t.getStatus()))
                .count();

        double rate = total == 0 ? 0 : (completed * 100.0) / total;

        return new WeeklyStatsDTO(
                total,
                completed,
                rate
        );
    }
}
