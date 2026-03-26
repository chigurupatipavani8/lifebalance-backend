package com.lifebalance.ai.dto;

import java.util.List;

public record HabitSnapshot(
    double weeklyCompletionRate,
    int currentStreakAvg,
    List<String> topMissedHabits,
    int totalHabits,
    int completedTodayCount
) {}
