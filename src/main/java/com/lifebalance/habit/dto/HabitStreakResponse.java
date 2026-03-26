package com.lifebalance.habit.dto;

import java.time.LocalDate;

public record HabitStreakResponse(
    Long habitId,
    String habitName,
    int currentStreak,
    int longestStreak,
    LocalDate lastCompletedDate
) {}
