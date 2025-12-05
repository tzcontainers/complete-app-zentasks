package com.zentasks.repository;

//package com.zentasks.repository;

import com.zentasks.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByType(String type);

    List<Task> findByTaskDate(LocalDate date);

    List<Task> findByStatus(String status);
}

