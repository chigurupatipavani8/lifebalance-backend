package com.lifebalance.ai.dto;

import java.time.Instant;

public record ChatMessageResponse(
    String role,
    String message,
    Instant createdAt
) {}
