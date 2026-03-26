package com.lifebalance.task.dto;

import java.util.List;

public record TaskDashboardResponse(
    int totalToday,
    int completedToday,
    int overdueCount,
    int highPriorityCount,
    List<TaskResponse> upcomingTasks
) {}
