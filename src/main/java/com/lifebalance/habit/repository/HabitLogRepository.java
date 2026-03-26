package com.lifebalance.habit.repository;

import com.lifebalance.habit.entity.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {

    boolean existsByHabitIdAndLogDate(Long habitId, LocalDate logDate);

    List<HabitLog> findByHabitIdAndLogDateBetweenOrderByLogDateAsc(
        Long habitId, LocalDate from, LocalDate to);

    Optional<HabitLog> findByHabitIdAndLogDate(Long habitId, LocalDate logDate);

    Optional<HabitLog> findByIdAndHabitId(Long logId, Long habitId);

    @Query("""
        SELECT hl FROM HabitLog hl
        JOIN hl.habit h
        WHERE h.user.id = :userId
          AND hl.logDate BETWEEN :from AND :to
          AND hl.completed = true
    """)
    List<HabitLog> findCompletedByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to);
}
