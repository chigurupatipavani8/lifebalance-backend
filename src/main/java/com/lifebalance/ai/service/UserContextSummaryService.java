package com.lifebalance.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifebalance.ai.dto.HabitSnapshot;
import com.lifebalance.ai.dto.MoodSnapshot;
import com.lifebalance.ai.dto.TaskSnapshot;
import com.lifebalance.ai.entity.UserAiContext;
import com.lifebalance.ai.repository.UserAiContextRepository;
import com.lifebalance.habit.entity.Habit;
import com.lifebalance.habit.entity.HabitLog;
import com.lifebalance.habit.repository.HabitLogRepository;
import com.lifebalance.habit.repository.HabitRepository;
import com.lifebalance.mood.entity.MoodLog;
import com.lifebalance.mood.repository.MoodLogRepository;
import com.lifebalance.task.entity.Task;
import com.lifebalance.task.enums.Priority;
import com.lifebalance.task.enums.TaskStatus;
import com.lifebalance.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserContextSummaryService {

    private final HabitRepository habitRepo;
    private final HabitLogRepository habitLogRepo;
    private final TaskRepository taskRepo;
    private final MoodLogRepository moodRepo;
    private final UserAiContextRepository contextRepo;
    private final ObjectMapper objectMapper;

    public void refreshForUser(Long userId) {
        try {
            // 1. Fetch habits
            List<Habit> habits = habitRepo.findByUserIdAndArchivedFalse(userId);
            
            // 2. Fetch habit logs for last 7 days
            LocalDate weekStart = LocalDate.now().minusDays(6);
            LocalDate today = LocalDate.now();
            List<HabitLog> weekLogs = habitLogRepo.findCompletedByUserIdAndDateRange(userId, weekStart, today);
            
            // 3. Build HabitSnapshot
            HabitSnapshot habitSnapshot = buildHabitSnapshot(habits, weekLogs, today);
            
            // 4. Fetch task counts
            int totalTasks = taskRepo.countByUserId(userId);
            int completedTasks = taskRepo.countByUserIdAndStatus(userId, TaskStatus.DONE);
            int overdueTaskCount = taskRepo.findOverdueTasks(userId, today).size();
            int highPriorityPendingCount = taskRepo.countByUserIdAndPriorityAndStatusNot(userId, Priority.HIGH, TaskStatus.DONE) +
                                          taskRepo.countByUserIdAndPriorityAndStatusNot(userId, Priority.URGENT, TaskStatus.DONE);
            
            TaskSnapshot taskSnapshot = new TaskSnapshot(
                totalTasks, completedTasks, overdueTaskCount, highPriorityPendingCount,
                totalTasks > 0 ? (double) completedTasks / totalTasks : 0.0
            );
            
            // 6. Fetch mood logs for last 7 days
            List<MoodLog> moodLogs = moodRepo.findByUserIdAndMoodDateBetween(userId, weekStart, today);
            
            // 7. Build MoodSnapshot
            MoodSnapshot moodSnapshot = buildMoodSnapshot(moodLogs);
            
            // 8. Calculate burnout score
            int burnoutScore = calculateBurnoutScore(
                overdueTaskCount, highPriorityPendingCount, 
                habitSnapshot.weeklyCompletionRate(), moodSnapshot.avgSleepHours(), 
                moodSnapshot.avgStressLevel()
            );
            
            // 9. Serialize snapshots to JSON
            String habitSummaryJson = objectMapper.writeValueAsString(habitSnapshot);
            String taskSummaryJson = objectMapper.writeValueAsString(taskSnapshot);
            String moodSummaryJson = objectMapper.writeValueAsString(moodSnapshot);
            
            // 10. Upsert UserAiContext
            UserAiContext context = contextRepo.findByUserId(userId)
                .orElse(new UserAiContext());
            context.setUserId(userId);
            context.setHabitSummaryJson(habitSummaryJson);
            context.setTaskSummaryJson(taskSummaryJson);
            context.setMoodSummaryJson(moodSummaryJson);
            context.setWeeklyHabitCompletionRate(habitSnapshot.weeklyCompletionRate());
            context.setOverdueTaskCount(overdueTaskCount);
            context.setHighPriorityPendingCount(highPriorityPendingCount);
            context.setAvgSleepHours(moodSnapshot.avgSleepHours());
            context.setAvgStressLevel(moodSnapshot.avgStressLevel());
            context.setBurnoutScore(burnoutScore);
            context.setTopMissedHabits(String.join(",", habitSnapshot.topMissedHabits()));
            context.setLastRefreshedAt(Instant.now());
            
            contextRepo.save(context);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to refresh user context", e);
        }
    }
    
    private HabitSnapshot buildHabitSnapshot(List<Habit> habits, List<HabitLog> weekLogs, LocalDate today) {
        Map<Long, List<HabitLog>> logsByHabit = weekLogs.stream()
            .collect(Collectors.groupingBy(log -> log.getHabit().getId()));
        
        List<String> topMissedHabits = new ArrayList<>();
        int completedTodayCount = 0;
        
        for (Habit habit : habits) {
            List<HabitLog> habitLogs = logsByHabit.getOrDefault(habit.getId(), List.of());
            if (habitLogs.isEmpty()) {
                topMissedHabits.add(habit.getName());
                if (topMissedHabits.size() >= 3) break;
            }
            
            completedTodayCount += (int) habitLogs.stream()
                .filter(log -> log.getLogDate().equals(today))
                .count();
        }
        
        double weeklyCompletionRate = habits.isEmpty() ? 0.0 : 
            (double) weekLogs.size() / (habits.size() * 7.0);
        
        return new HabitSnapshot(
            weeklyCompletionRate, 0, topMissedHabits, 
            habits.size(), completedTodayCount
        );
    }
    
    private MoodSnapshot buildMoodSnapshot(List<MoodLog> moodLogs) {
        if (moodLogs.isEmpty()) {
            return new MoodSnapshot(0.0, 0.0, 0.0, 0);
        }
        
        double avgSleepHours = moodLogs.stream()
            .mapToDouble(MoodLog::getSleepHours)
            .average().orElse(0.0);
        
        double avgStressLevel = moodLogs.stream()
            .mapToInt(MoodLog::getStressLevel)
            .average().orElse(0.0);
        
        double avgEnergyLevel = moodLogs.stream()
            .mapToInt(MoodLog::getEnergyLevel)
            .average().orElse(0.0);
        
        return new MoodSnapshot(avgSleepHours, avgStressLevel, avgEnergyLevel, moodLogs.size());
    }
    
    private int calculateBurnoutScore(int overdueTaskCount, int highPriorityPendingCount, 
                                     double weeklyHabitCompletionRate, double avgSleepHours, 
                                     double avgStressLevel) {
        int score = 0;
        
        if (overdueTaskCount > 5) score += 25;
        if (highPriorityPendingCount > 3) score += 20;
        if (weeklyHabitCompletionRate < 0.4) score += 20;
        if (avgSleepHours < 6.0) score += 20;
        if (avgStressLevel > 7.0) score += 15;
        
        return Math.min(score, 100);
    }
}
