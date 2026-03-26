package com.lifebalance.mood.repository;

import com.lifebalance.mood.entity.MoodLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MoodLogRepository extends JpaRepository<MoodLog, Long> {
    Optional<MoodLog> findByIdAndMoodDate(Long userId, LocalDate moodDate);

    Optional<MoodLog> findByUserIdAndMoodDate(Long userId, LocalDate moodDate);

    Optional<MoodLog> findFirstByUserIdAndMoodDateOrderByCreatedAtDesc(Long userId, LocalDate moodDate);


    @Query("""
       SELECT m FROM MoodLog m
       WHERE m.user.id = :userId
       AND m.moodDate = CURRENT_DATE
       """)
    Optional<MoodLog> getTodayMood(@Param("userId") Long userId);

    List<MoodLog> findByUserIdAndMoodDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

}
