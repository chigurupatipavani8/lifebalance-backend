package com.lifebalance.task.repository;

import com.lifebalance.task.entity.Task;
import com.lifebalance.task.enums.Priority;
import com.lifebalance.task.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    List<Task> findByUserIdAndStatusNot(Long userId, TaskStatus excluded);

    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);

    int countByUserIdAndStatus(Long userId, TaskStatus status);

    int countByUserId(Long userId);

    int countByUserIdAndPriorityAndStatusNot(Long userId, Priority priority, TaskStatus status);

    @Query("""
        SELECT t FROM Task t
        WHERE t.user.id = :userId 
          AND t.dueDate < :today
          AND t.status NOT IN (DONE, CANCELLED)
        ORDER BY t.dueDate ASC
    """)
    List<Task> findOverdueTasks(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("""
        SELECT t FROM Task t
        WHERE t.user.id = :userId 
          AND t.dueDate BETWEEN :from AND :to
          AND t.status NOT IN (DONE, CANCELLED)
        ORDER BY t.dueDate ASC, t.priority DESC
    """)
    List<Task> findUpcomingTasks(
        @Param("userId") Long userId, 
        @Param("from") LocalDate from, 
        @Param("to") LocalDate to
    );

    @Query("""
        SELECT t FROM Task t
        WHERE t.user.id = :userId 
          AND t.dueDate = :today
        ORDER BY t.priority DESC
    """)
    List<Task> findTodaysTasks(@Param("userId") Long userId, @Param("today") LocalDate today);
}
