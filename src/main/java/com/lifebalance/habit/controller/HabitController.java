package com.lifebalance.habit.controller;

import com.lifebalance.habit.dto.*;
import com.lifebalance.habit.service.HabitService;
import com.lifebalance.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@Slf4j
@RestController
@RequestMapping("/habits")
@RequiredArgsConstructor
public class HabitController {

    private final HabitService habitService;

    // ── CRUD ──

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HabitResponse create(@AuthenticationPrincipal UserPrincipal user,
                                @Valid @RequestBody HabitRequest req) {
        return habitService.createHabit(user.getId(), req);
    }

    @GetMapping
    public List<HabitResponse> getAll(@AuthenticationPrincipal UserPrincipal user) {
        return habitService.getAllHabits(user.getId());
    }

    @GetMapping("/{id}")
    public HabitResponse getOne(@AuthenticationPrincipal UserPrincipal user,
                                @PathVariable Long id) {
        return habitService.getHabit(user.getId(), id);
    }

    @PutMapping("/{id}")
    public HabitResponse update(@AuthenticationPrincipal UserPrincipal user,
                                @PathVariable Long id,
                                @Valid @RequestBody HabitRequest req) {
        return habitService.updateHabit(user.getId(), id, req);
    }

//    @DeleteMapping("/{id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void delete(@AuthenticationPrincipal UserPrincipal user,
//                       @PathVariable Long id) {
//        habitService.deleteHabit(user.getId(), id);
//    }

    // ── LOGS ─

    @PostMapping("/{habitId}/logs")
    @ResponseStatus(HttpStatus.CREATED)
    public HabitLogResponse logHabit(@AuthenticationPrincipal UserPrincipal user,
                                     @PathVariable Long habitId,
                                     @Valid @RequestBody HabitLogRequest req) {
        return habitService.logHabit(user.getId(), habitId, req);
    }

    @GetMapping("/{habitId}/logs")
    public List<HabitLogResponse> getLogs(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long habitId,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate to) {
        return habitService.getLogs(user.getId(), habitId, from, to);
    }

    @DeleteMapping("/{habitId}/logs/{logId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLog(@AuthenticationPrincipal UserPrincipal user,
                          @PathVariable Long habitId,
                          @PathVariable Long logId) {
        habitService.deleteLog(user.getId(), habitId, logId);
    }

    // ── STATS ──

    @GetMapping("/{id}/streak")
    public HabitStreakResponse getStreak(@AuthenticationPrincipal UserPrincipal user,
                                         @PathVariable Long id) {
        return habitService.getStreak(user.getId(), id);
    }

    @GetMapping("/{id}/summary")
    public HabitSummaryResponse getSummary(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate to) {
        return habitService.getSummary(user.getId(), id, from, to);
    }

    @GetMapping("/weekly-overview")
    public HabitWeeklyOverviewResponse getWeeklyOverview(
            @AuthenticationPrincipal UserPrincipal user) {
        return habitService.getWeeklyOverview(user.getId());
    }
}
