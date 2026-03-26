package com.lifebalance.ai.service;

import com.lifebalance.ai.entity.UserAiContext;
import org.springframework.stereotype.Component;

@Component
public class AiContextPromptBuilder {

    public String buildSystemPrompt(UserAiContext ctx, String userName) {
        String burnoutLevel = getBurnoutLevel(ctx.getBurnoutScore());
        String burnoutWarning = ctx.getBurnoutScore() > 60 ? 
            "This user may be experiencing burnout — gently acknowledge this." : "";

        return """
            You are a personal AI life coach for %s.
            You have access to their recent behavioral data.
            Give specific, actionable, empathetic advice — not generic wellness tips.
            Always refer to their actual data. Keep responses to 3–5 sentences unless asked to elaborate.

            === HABIT DATA (last 7 days) ===
            %s

            === TASK DATA ===
            Overdue tasks: %d
            High priority pending: %d

            === MOOD AND WELLBEING ===
            Avg sleep: %.1f hrs/night
            Avg stress level: %.1f / 10

            === BURNOUT SIGNAL ===
            Score: %d / 100 — %s
            %s
            """.formatted(
                userName,
                ctx.getHabitSummaryJson(),
                ctx.getOverdueTaskCount(),
                ctx.getHighPriorityPendingCount(),
                ctx.getAvgSleepHours(),
                ctx.getAvgStressLevel(),
                ctx.getBurnoutScore(),
                burnoutLevel,
                burnoutWarning
            );
    }

    private String getBurnoutLevel(int score) {
        if (score < 30) return "LOW";
        if (score < 60) return "MODERATE";
        if (score < 80) return "HIGH";
        return "CRITICAL";
    }
}
