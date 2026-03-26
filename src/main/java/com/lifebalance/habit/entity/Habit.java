package com.lifebalance.habit.entity;

import com.lifebalance.common.entity.BaseEntity;
import com.lifebalance.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "habits")
@Getter
@Setter
public class Habit extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private String emoji;                    // ← "🧘" "💧" shown on dashboard card

    @Column(nullable = false)
    private Integer targetFrequency = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FrequencyType frequencyType = FrequencyType.DAILY;  // ← DAILY | WEEKLY | CUSTOM

    @Column(nullable = false)
    private boolean archived = false;        // ← soft delete flag

    @ManyToOne(fetch = FetchType.LAZY)       // ← add LAZY, avoid N+1
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HabitLog> habitLogs;        // ← cascade + orphanRemoval for clean deletes

}