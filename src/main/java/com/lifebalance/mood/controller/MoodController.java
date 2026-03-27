package com.lifebalance.mood.controller;

import com.lifebalance.mood.dto.TodayMoodDTO;
import com.lifebalance.mood.service.MoodService;
import com.lifebalance.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/mood")
@RequiredArgsConstructor
public class MoodController {

    private final MoodService moodService;

    // GET /api/mood/today-mood
    // matches Angular: this.http.get(`${baseUrl}/today-mood`)
    @GetMapping("/today-mood")
    public ResponseEntity<TodayMoodDTO> getTodayMood(
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("GET today-mood for email={}", principal.getEmail());

        TodayMoodDTO dto = moodService.getTodayMoodByEmail(principal.getEmail());

        // return 204 if no mood logged yet — frontend handles null gracefully
        if (dto == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(dto);
    }

    // POST /api/mood/today-mood
    // matches Angular: this.http.post(`${baseUrl}/today-mood`, mood)
    // inserts if id is null, updates if id is present
    @PostMapping("/today-mood")
    public ResponseEntity<TodayMoodDTO> setTodayMood(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody TodayMoodDTO moodDTO) {

        log.info("POST today-mood for email={}, id={}",
                principal.getEmail(), moodDTO.getId());

        TodayMoodDTO saved = moodService.setTodayMood(moodDTO, principal.getEmail());

        return ResponseEntity.ok(saved);
    }
}