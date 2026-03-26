package com.lifebalance.habit.dto;

import java.time.LocalDate;

public record HabitLogResponse(
    Long id,
    Long habitId,
    LocalDate logDate,
    boolean completed,
    String note
) {}
