package com.lifebalance.ai.entity;

import com.lifebalance.journal.entity.Journal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ai_analysis")
@Getter
@Setter
public class AIAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String detectedEmotion;

    private Integer stressLevel;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @OneToOne
    @JoinColumn(name = "journal_id")
    private Journal journal;
}