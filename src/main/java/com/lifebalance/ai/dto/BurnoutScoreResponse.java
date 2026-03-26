package com.lifebalance.ai.dto;

import java.time.Instant;
import java.util.List;

public record BurnoutScoreResponse(
    int score,
    String level,
    List<String> signals,
    Instant lastCalculatedAt
) {}
