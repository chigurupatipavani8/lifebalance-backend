package com.lifebalance.journal.dto;

import com.lifebalance.journal.entity.JournalMood;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record JournalResponse(
    Long id,
    String title,
    String content,
    JournalMood mood,
    LocalDate entryDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String detectedEmotion,
    Integer emotionScore,
    String aiRecommendation
) {}
