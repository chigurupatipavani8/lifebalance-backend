package com.lifebalance.habit.dto;

import java.util.List;

public record HabitWeeklyOverviewResponse(
    List<HabitDashboardItem> habits,
    double overallCompletionRate,
    int totalCompletedToday,
    int totalHabits
) {}
