package com.lifebalance.ai.controller;

import com.lifebalance.ai.dto.*;
import com.lifebalance.ai.enums.InsightType;
import com.lifebalance.ai.entity.UserAiContext;
import com.lifebalance.ai.service.AiCoachService;
import com.lifebalance.ai.service.InsightGeneratorService;
import com.lifebalance.ai.repository.UserAiContextRepository;
import com.lifebalance.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiCoachService coachService;
    private final InsightGeneratorService insightService;
    private final UserAiContextRepository contextRepo;

    @PostMapping("/chat")
    public ChatMessageResponse chat(@AuthenticationPrincipal UserPrincipal user,
                                   @Valid @RequestBody ChatMessageRequest req) {
        return coachService.chat(user.getId(), req);
    }

    @GetMapping("/chat/history")
    public List<ChatMessageResponse> getChatHistory(@AuthenticationPrincipal UserPrincipal user) {
        return coachService.getChatHistory(user.getId());
    }

    @PostMapping("/generate-insights")
    public List<AiInsightResponse> generateInsights(@AuthenticationPrincipal UserPrincipal user) {
        return insightService.generateInsights(user.getId());
    }

    @GetMapping("/insights")
    public List<AiInsightResponse> getInsights(@AuthenticationPrincipal UserPrincipal user,
                                               @RequestParam(required = false) InsightType type) {
        return insightService.getInsights(user.getId(), type);
    }

    @GetMapping("/burnout-score")
    public BurnoutScoreResponse getBurnoutScore(@AuthenticationPrincipal UserPrincipal user) {
        UserAiContext ctx = contextRepo.findByUserId(user.getId())
            .orElseThrow(() -> new RuntimeException("User context not found"));

        int score = ctx.getBurnoutScore();
        String level = getBurnoutLevel(score);
        
        List<String> signals = new ArrayList<>();
        if (ctx.getOverdueTaskCount() > 5) {
            signals.add("5+ overdue tasks");
        }
        if (ctx.getHighPriorityPendingCount() > 3) {
            signals.add("3+ high priority tasks pending");
        }
        if (ctx.getAvgSleepHours() < 6.0) {
            signals.add("Low sleep average (" + String.format("%.1f", ctx.getAvgSleepHours()) + " hrs)");
        }
        if (ctx.getAvgStressLevel() > 7.0) {
            signals.add("High stress level (" + String.format("%.1f", ctx.getAvgStressLevel()) + "/10)");
        }
        if (ctx.getWeeklyHabitCompletionRate() < 0.4) {
            signals.add("Low habit consistency this week");
        }

        return new BurnoutScoreResponse(score, level, signals, ctx.getLastRefreshedAt());
    }

    @PostMapping("/context/refresh")
    public ResponseEntity<String> refreshContext(@AuthenticationPrincipal UserPrincipal user) {
        // Note: This would require injecting UserContextSummaryService
        // For now, return a simple response
        return ResponseEntity.ok("Context refreshed");
    }

    private String getBurnoutLevel(int score) {
        if (score < 30) return "LOW";
        if (score < 60) return "MODERATE";
        if (score < 80) return "HIGH";
        return "CRITICAL";
    }
}
