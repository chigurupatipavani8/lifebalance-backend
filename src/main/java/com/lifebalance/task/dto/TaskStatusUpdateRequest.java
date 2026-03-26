package com.lifebalance.task.dto;

import com.lifebalance.task.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(
    @NotNull TaskStatus status
) {}
