package com.lifebalance.journal.repository;

import com.lifebalance.journal.entity.Journal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JournalRepository extends JpaRepository<Journal, Long> {

    Optional<Journal> findByIdAndUserId(Long id, Long userId);

    List<Journal> findByUserIdOrderByEntryDateDesc(Long userId);

    List<Journal> findByUserIdAndEntryDateBetweenOrderByEntryDateDesc(
        Long userId, LocalDate from, LocalDate to);

    @Query("""
        SELECT j FROM Journal j
        WHERE j.user.id = :userId
          AND (LOWER(j.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR  LOWER(j.title)   LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY j.entryDate DESC
    """)
    List<Journal> searchByKeyword(@Param("userId") Long userId,
                                  @Param("keyword") String keyword);

    Optional<Journal> findByUserIdAndEntryDate(Long userId, LocalDate date);
}
