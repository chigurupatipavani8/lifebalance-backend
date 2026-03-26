package com.lifebalance.task.dto;

import com.lifebalance.task.enums.Priority;
import com.lifebalance.task.enums.TaskStatus;

import java.time.LocalDateTime;
import java.time.LocalDate;

public record TaskResponse(
    Long id,
    String title,
    String description,
    Priority priority,
    TaskStatus status,
    LocalDate dueDate,
    LocalDateTime createdAt,
    boolean overdue
) {}
