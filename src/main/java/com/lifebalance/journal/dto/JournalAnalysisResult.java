package com.lifebalance.journal.dto;

public record JournalAnalysisResult(
    String detectedEmotion,
    int emotionScore,
    String recommendation
) {}
