package com.lifebalance.journal.entity;

import com.lifebalance.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "journals")
@Getter @Setter
public class Journal {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private String title;                    // optional short title

    @Enumerated(EnumType.STRING)
    private JournalMood mood;                // HAPPY | GRATEFUL | SAD | ANXIOUS | ANGRY | NEUTRAL

    @Column(nullable = false)
    private LocalDate entryDate;             // the day this entry is for

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // AI analysis results — populated after save
    private String detectedEmotion;          // from AI
    private Integer emotionScore;            // 0–100 positivity score
    private String aiRecommendation;         // short AI tip

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (entryDate == null) entryDate = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}