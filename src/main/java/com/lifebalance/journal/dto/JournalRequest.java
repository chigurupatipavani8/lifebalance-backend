package com.lifebalance.journal.dto;

import com.lifebalance.journal.entity.JournalMood;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record JournalRequest(
    @NotBlank String content,
    String title,
    JournalMood mood,
    LocalDate entryDate
) {}
