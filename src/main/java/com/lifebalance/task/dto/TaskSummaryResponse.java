package com.lifebalance.task.dto;

public record TaskSummaryResponse(
    int totalTasks,
    int completedTasks,
    int pendingTasks,
    int overdueTasks,
    int highPriorityPending,
    double completionRate
) {}
