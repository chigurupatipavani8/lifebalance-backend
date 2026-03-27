package com.lifebalance.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifebalance.ai.dto.AiInsightResponse;
import com.lifebalance.ai.entity.UserAiContext;
import com.lifebalance.ai.enums.InsightType;
import com.lifebalance.ai.provider.AiProvider;
import com.lifebalance.ai.repository.UserAiContextRepository;
import com.lifebalance.insight.entity.Insight;
import com.lifebalance.insight.repository.InsightRepository;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InsightGeneratorService {

    private final AiProvider aiProvider;
    private final AiContextPromptBuilder promptBuilder;
    private final UserAiContextRepository contextRepo;
    private final UserRepository userRepo;
    private final InsightRepository insightRepo;
    private final UserContextSummaryService contextService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<AiInsightResponse> generateInsights(Long userId) {
        try {
            // 1. Refresh context
            contextService.refreshForUser(userId);

            // 2. Load UserAiContext
            UserAiContext context = contextRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User context not found"));

            // 3. Build insight prompt
            String insightPrompt = """
                Based on this user's data, generate exactly 3 personalized insights.
                Return ONLY a JSON array with this structure — no explanation, no markdown:
                [
                  { "type": "DAILY", "text": "..." },
                  { "type": "HABIT", "text": "..." },
                  { "type": "PRODUCTIVITY", "text": "..." }
                ]
                Data: %s %s %s
                """.formatted(
                    context.getHabitSummaryJson(),
                    context.getTaskSummaryJson(),
                    context.getMoodSummaryJson()
                );

            // 4. Load User for system prompt
            User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            String systemPrompt = promptBuilder.buildSystemPrompt(context, user.getName());

            // 5. Call AI provider
            String aiResponse = aiProvider.chat(List.of(), systemPrompt + "\n\n" + insightPrompt);

            // 6. Parse JSON response
            String cleanedResponse = stripMarkdown(aiResponse);
            JsonNode insightsArray = objectMapper.readTree(cleanedResponse);

            List<AiInsightResponse> responses = new ArrayList<>();

            // 7. Save each insight
            if (insightsArray.isArray()) {
                for (JsonNode insightNode : insightsArray) {
                    String typeStr = insightNode.get("type").asText();
                    String text = insightNode.get("text").asText();

                    InsightType type;
                    try {
                        type = InsightType.valueOf(typeStr);
                    } catch (IllegalArgumentException e) {
                        type = InsightType.DAILY; // fallback
                    }

                    Insight insight = new Insight();
                    insight.setInsightText(text);
                    insight.setType(type);
                    insight.setCreatedAt(LocalDateTime.now());
                    insight.setUser(user);

                    Insight saved = insightRepo.save(insight);
                    responses.add(new AiInsightResponse(
                        saved.getId(),
                        saved.getInsightText(),
                        saved.getType(),
                        saved.getCreatedAt()
                    ));
                }
            }

            return responses;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate insights", e);
        }
    }

    @Transactional(readOnly = true)
    public List<AiInsightResponse> getInsights(Long userId, InsightType type) {
        List<Insight> insights;
        if (type == null) {
            insights = insightRepo.findByUserIdOrderByCreatedAtDesc(userId);
        } else {
            insights = insightRepo.findByUserIdAndType(userId, type);
        }

        return insights.stream()
            .map(insight -> new AiInsightResponse(
                insight.getId(),
                insight.getInsightText(),
                insight.getType(),
                insight.getCreatedAt()
            ))
            .toList();
    }

    private String stripMarkdown(String response) {
        // Remove ```json and ``` markers if present
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }
}
