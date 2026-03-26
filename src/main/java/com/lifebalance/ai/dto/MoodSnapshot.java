package com.lifebalance.ai.dto;

public record MoodSnapshot(
    double avgSleepHours,
    double avgStressLevel,
    double avgEnergyLevel,
    int totalLogsThisWeek
) {}
