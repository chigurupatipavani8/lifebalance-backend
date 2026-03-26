package com.lifebalance.ai.dto;

import com.lifebalance.ai.enums.InsightType;

import java.time.LocalDateTime;

public record AiInsightResponse(
    Long id,
    String insightText,
    InsightType type,
    LocalDateTime createdAt
) {}
