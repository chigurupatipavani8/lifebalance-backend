package com.lifebalance.habit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "habit_logs",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"habit_id", "log_date"}    // ← prevents duplicate logs per day
        )
)
@Getter
@Setter
public class HabitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)            // ← LAZY to avoid N+1
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(nullable = false)
    private boolean completed = true;              // ← renamed from isCompleted (Lombok issue)

    private String note;                           // ← optional user note on completion

    private Instant completedAt;                   // ← timestamp of when they logged it
}