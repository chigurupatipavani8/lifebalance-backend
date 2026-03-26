package com.lifebalance.ai.dto;

public record TaskSnapshot(
    int totalActive,
    int completedCount,
    int overdueCount,
    int highPriorityPendingCount,
    double completionRate
) {}
