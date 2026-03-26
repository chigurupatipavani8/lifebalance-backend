package com.lifebalance.habit.dto;

import com.lifebalance.habit.entity.FrequencyType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record HabitRequest(
    @NotBlank String name,
    String description,
    @Min(1) int targetFrequency,
    FrequencyType frequencyType
) {}
