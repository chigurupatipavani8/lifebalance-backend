package com.lifebalance.habit.dto;

import com.lifebalance.habit.entity.FrequencyType;

public record HabitResponse(
        Long id,
        String name,
        String description,
        int targetFrequency,
        FrequencyType frequencyType,
        java.time.LocalDateTime createdAt
) {}
