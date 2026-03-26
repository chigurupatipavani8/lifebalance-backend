package com.lifebalance.habit.dto;

import java.time.LocalDate;

public record HabitSummaryResponse(
    Long habitId,
    String habitName,
    int totalCompletedLogs,
    double completionRate,
    LocalDate from,
    LocalDate to
) {}
