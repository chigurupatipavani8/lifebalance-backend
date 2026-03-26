package com.lifebalance.mood.service;

import com.lifebalance.mood.dto.TodayMoodDTO;

public interface MoodService {

    TodayMoodDTO getTodayMood(Long userId);

    TodayMoodDTO setTodayMood(TodayMoodDTO moodDTO, String email);

    TodayMoodDTO getTodayMoodByEmail(String email);

}