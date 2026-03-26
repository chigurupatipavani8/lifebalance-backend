package com.lifebalance.insight.entity;

import com.lifebalance.ai.enums.InsightType;
import com.lifebalance.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "insights")
@Getter
@Setter
public class Insight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String insightText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InsightType type;         // DAILY | WEEKLY | HABIT | MOOD | PRODUCTIVITY | BURNOUT

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}