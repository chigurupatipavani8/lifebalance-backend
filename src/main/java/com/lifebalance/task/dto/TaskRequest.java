package com.lifebalance.task.dto;

import com.lifebalance.task.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TaskRequest(
    @NotBlank String title,
    String description,
    @NotNull Priority priority,
    @NotNull LocalDate dueDate
) {}
