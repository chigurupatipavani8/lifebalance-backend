package com.lifebalance.habit.service;

import com.lifebalance.exception.common_exception.ResourceNotFoundException;
import com.lifebalance.habit.dto.*;
import com.lifebalance.habit.entity.Habit;
import com.lifebalance.habit.entity.HabitLog;
import com.lifebalance.exception.common_exception.DuplicateHabitLogException;
import com.lifebalance.habit.repository.HabitLogRepository;
import com.lifebalance.habit.repository.HabitRepository;
import com.lifebalance.user.repository.UserRepository;
import com.lifebalance.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class HabitService {

    private final HabitRepository habitRepo;
    private final HabitLogRepository habitLogRepo;
    private final UserRepository userRepo;

    // ─────────────────────────────────────────
    //  CRUD
    // ─────────────────────────────────────────

    public HabitResponse createHabit(Long userId, HabitRequest req) {
        log.info("Creating habit for userId={} with name='{}'", userId, req.name());
        User user = userRepo.getReferenceById(userId);
        Habit habit = new Habit();
        habit.setUser(user);
        habit.setName(req.name());
        habit.setDescription(req.description());
        habit.setTargetFrequency(req.targetFrequency());
//        habit.setFrequencyType(req.frequencyType());
        habit.setCreatedAt(LocalDate.now().atStartOfDay());
        Habit saved = habitRepo.save(habit);
        log.info("Habit created with id={} for userId={}", saved.getId(), userId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<HabitResponse> getAllHabits(Long userId) {
        log.debug("Fetching all active habits for userId={}", userId);
        List<HabitResponse> habits = habitRepo.findByUserIdAndArchivedFalse(userId)
                .stream().map(this::toResponse).toList();
        log.debug("Found {} active habits for userId={}", habits.size(), userId);
        return habits;
    }

    @Transactional(readOnly = true)
    public HabitResponse getHabit(Long userId, Long habitId) {
        log.debug("Fetching habitId={} for userId={}", habitId, userId);
        return toResponse(findOwned(userId, habitId));
    }

    public HabitResponse updateHabit(Long userId, Long habitId, HabitRequest req) {
        log.info("Updating habitId={} for userId={} with name='{}'", habitId, userId, req.name());
        Habit habit = findOwned(userId, habitId);
        habit.setName(req.name());
        habit.setDescription(req.description());
        habit.setTargetFrequency(req.targetFrequency());
//        habit.setFrequencyType(req.frequencyType());
        log.info("Habit id={} updated successfully", habitId);
        return toResponse(habit);   // dirty checking saves automatically
    }

//    public void deleteHabit(Long userId, Long habitId) {
//        Habit habit = findOwned(userId, habitId);
//        habit.setArchived(true);    // soft delete — keeps logs for analytics
//    }

    // ─────────────────────────────────────────
    //  LOGGING
    // ─────────────────────────────────────────

    public HabitLogResponse logHabit(Long userId, Long habitId, HabitLogRequest req) {
        log.info("Logging habit habitId={} for userId={} on date={}", habitId, userId, req.logDate());
        Habit habit = findOwned(userId, habitId);

        if (habitLogRepo.existsByHabitIdAndLogDate(habitId, req.logDate())) {
            log.warn("Duplicate habit log attempt for habitId={} on date={} by userId={}",
                    habitId, req.logDate(), userId);
            throw new DuplicateHabitLogException(
                    "Habit already logged for " + req.logDate());
        }

        HabitLog habitLog = new HabitLog();
        habitLog.setHabit(habit);
        habitLog.setLogDate(req.logDate());
        habitLog.setCompletedAt(Instant.now());
        HabitLog saved = habitLogRepo.save(habitLog);
        log.info("Habit log created with id={} for habitId={} on date={}", saved.getId(), habitId, req.logDate());
        return toLogResponse(saved);
    }

    public List<HabitLogResponse> getLogs(Long userId, Long habitId,
                                          LocalDate from, LocalDate to) {
        findOwned(userId, habitId);   // ownership check
        LocalDate resolvedFrom = from != null ? from : LocalDate.now().minusDays(30);
        LocalDate resolvedTo   = to   != null ? to   : LocalDate.now();
        log.debug("Fetching logs for habitId={} userId={} between {} and {}",
                habitId, userId, resolvedFrom, resolvedTo);
        List<HabitLogResponse> logs = habitLogRepo
                .findByHabitIdAndLogDateBetweenOrderByLogDateAsc(habitId, resolvedFrom, resolvedTo)
                .stream().map(this::toLogResponse).toList();
        log.debug("Found {} logs for habitId={}", logs.size(), habitId);
        return logs;
    }

    public void deleteLog(Long userId, Long habitId, Long logId) {
        log.info("Deleting logId={} for habitId={} userId={}", logId, habitId, userId);
        findOwned(userId, habitId);
        HabitLog habitLog = habitLogRepo.findByIdAndHabitId(logId, habitId)
                .orElseThrow(() -> {
                    log.warn("Log id={} not found for habitId={}", logId, habitId);
                    return new ResourceNotFoundException("Log not found");
                });
        habitLogRepo.delete(habitLog);
        log.info("Log id={} deleted successfully", logId);
    }

    // ─────────────────────────────────────────
    //  STREAK  (the 🔥 number on your dashboard)
    // ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public HabitStreakResponse getStreak(Long userId, Long habitId) {
        log.debug("Calculating streak for habitId={} userId={}", habitId, userId);
        Habit habit = findOwned(userId, habitId);

        // fetch last 365 days — enough for any realistic streak
        List<LocalDate> completedDates = habitLogRepo
                .findByHabitIdAndLogDateBetweenOrderByLogDateAsc(
                        habitId,
                        LocalDate.now().minusYears(1),
                        LocalDate.now())
                .stream()
                .filter(HabitLog::isCompleted)
                .map(HabitLog::getLogDate)
                .toList();

        int currentStreak = calculateCurrentStreak(completedDates);
        int longestStreak = calculateLongestStreak(completedDates);
        LocalDate lastCompleted = completedDates.isEmpty()
                ? null : completedDates.getLast();

        log.debug("Streak result for habitId={}: current={}, longest={}, lastCompleted={}",
                habitId, currentStreak, longestStreak, lastCompleted);

        return new HabitStreakResponse(
                habitId, habit.getName(), currentStreak, longestStreak, lastCompleted);
    }

    private int calculateCurrentStreak(List<LocalDate> sortedDates) {
        if (sortedDates.isEmpty()) return 0;
        int streak = 0;
        LocalDate cursor = LocalDate.now();

        // allow today OR yesterday as the starting point
        // (user may not have logged today yet)
        if (!sortedDates.contains(cursor) && !sortedDates.contains(cursor.minusDays(1))) {
            return 0;
        }
        if (!sortedDates.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }

        while (sortedDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private int calculateLongestStreak(List<LocalDate> sortedDates) {
        if (sortedDates.isEmpty()) return 0;
        int longest = 1, current = 1;
        for (int i = 1; i < sortedDates.size(); i++) {
            if (sortedDates.get(i).equals(sortedDates.get(i - 1).plusDays(1))) {
                current++;
                longest = Math.max(longest, current);
            } else {
                current = 1;
            }
        }
        return longest;
    }

    // ─────────────────────────────────────────
    //  SUMMARY
    // ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public HabitSummaryResponse getSummary(Long userId, Long habitId,
                                           LocalDate from, LocalDate to) {
        log.debug("Generating summary for habitId={} userId={}", habitId, userId);
        Habit habit = findOwned(userId, habitId);
        LocalDate resolvedFrom = from != null ? from : LocalDate.now().minusDays(30);
        LocalDate resolvedTo   = to   != null ? to   : LocalDate.now();

        List<HabitLog> logs = habitLogRepo
                .findByHabitIdAndLogDateBetweenOrderByLogDateAsc(
                        habitId, resolvedFrom, resolvedTo);

        long totalDays = ChronoUnit.DAYS.between(resolvedFrom, resolvedTo) + 1;
        long completed = logs.stream().filter(HabitLog::isCompleted).count();
        double rate = totalDays > 0 ? (double) completed / totalDays : 0.0;

        log.debug("Summary for habitId={}: completed={}/{} days, rate={:.2f}",
                habitId, completed, totalDays, rate);

        return new HabitSummaryResponse(
                habitId, habit.getName(), (int) completed, rate, resolvedFrom, resolvedTo);
    }

    // ─────────────────────────────────────────
    //  WEEKLY OVERVIEW  (dashboard endpoint)
    // ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public HabitWeeklyOverviewResponse getWeeklyOverview(Long userId) {
        log.info("Building weekly habit overview for userId={}", userId);
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);   // rolling 7-day window

        List<Habit> habits = habitRepo.findByUserIdAndArchivedFalse(userId);
        log.debug("Found {} active habits for userId={} in weekly overview", habits.size(), userId);

        // fetch all logs for this user in one query — avoids N+1
        List<HabitLog> weekLogs = habitLogRepo
                .findCompletedByUserIdAndDateRange(userId, weekStart, today);
        log.debug("Found {} completed habit logs for userId={} in weekly window", weekLogs.size(), userId);

        // group by habitId for quick lookup
        Map<Long, List<HabitLog>> logsByHabit = weekLogs.stream()
                .collect(Collectors.groupingBy(l -> l.getHabit().getId()));

        List<HabitDashboardItem> items = habits.stream().map(habit -> {
            List<HabitLog> myLogs = logsByHabit.getOrDefault(habit.getId(), List.of());
            Set<LocalDate> completedDates = myLogs.stream()
                    .map(HabitLog::getLogDate).collect(Collectors.toSet());

            boolean completedToday = completedDates.contains(today);
            int streak = calculateCurrentStreak(
                    completedDates.stream().sorted().toList());
            double rate = completedDates.size() / 7.0;

            return new HabitDashboardItem(
                    habit.getId(), habit.getName(), habit.getEmoji(),
                    completedToday, streak, rate);
        }).toList();

        long completedToday = items.stream().filter(HabitDashboardItem::completedToday).count();
        double overall = habits.isEmpty() ? 0.0 :
                items.stream().mapToDouble(HabitDashboardItem::weeklyCompletionRate).average().orElse(0.0);

        log.debug("Weekly overview for userId={}: completedToday={}/{}, overallRate={:.2f}",
                userId, completedToday, habits.size(), overall);

        return new HabitWeeklyOverviewResponse(
                items, overall, (int) completedToday, habits.size());
    }

    // ─────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────

    private Habit findOwned(Long userId, Long habitId) {
        log.debug("Looking up habitId={} owned by userId={}", habitId, userId);
        return habitRepo.findByIdAndUserId(habitId, userId)
                .orElseThrow(() -> {
                    log.warn("HabitId={} not found or not owned by userId={}", habitId, userId);
                    return new ResourceNotFoundException("Habit not found or access denied");
                });
    }

    private HabitResponse toResponse(Habit h) {
        return new HabitResponse(h.getId(), h.getName(), h.getDescription(),
                h.getTargetFrequency(), h.getFrequencyType(), h.getCreatedAt());
    }

    private HabitLogResponse toLogResponse(HabitLog l) {
        return new HabitLogResponse(l.getId(), l.getHabit().getId(),
                l.getLogDate(), l.isCompleted(), l.getNote());
    }
}