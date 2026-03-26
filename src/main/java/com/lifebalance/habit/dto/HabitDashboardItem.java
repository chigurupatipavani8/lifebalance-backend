package com.lifebalance.habit.dto;

public record HabitDashboardItem(
    Long habitId,
    String habitName,
    String emoji,
    boolean completedToday,
    int currentStreak,
    double weeklyCompletionRate
) {}
