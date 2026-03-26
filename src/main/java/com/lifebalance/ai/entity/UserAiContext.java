package com.lifebalance.ai.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "user_ai_context")
@Getter
@Setter
public class UserAiContext {

    @Id
    private Long userId;

    @Column(columnDefinition = "TEXT")
    private String habitSummaryJson;

    @Column(columnDefinition = "TEXT")
    private String taskSummaryJson;

    @Column(columnDefinition = "TEXT")
    private String moodSummaryJson;

    private double weeklyHabitCompletionRate;

    private int overdueTaskCount;

    private int highPriorityPendingCount;

    private double avgSleepHours;

    private double avgStressLevel;

    private int burnoutScore;

    private String topMissedHabits;

    private Instant lastRefreshedAt;
}
