package com.lifebalance.habit.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record HabitLogRequest(
    @NotNull LocalDate logDate,
    String note
) {}
