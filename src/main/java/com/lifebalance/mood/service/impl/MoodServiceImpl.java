package com.lifebalance.mood.service.impl;

import com.lifebalance.mood.dto.MoodItemDTO;
import com.lifebalance.mood.dto.TodayMoodDTO;
import com.lifebalance.mood.entity.MoodLog;
import com.lifebalance.mood.repository.MoodLogRepository;
import com.lifebalance.mood.service.MoodService;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MoodServiceImpl implements MoodService {

    private final MoodLogRepository moodLogRepository;
    private final UserRepository userRepository;


    @Override
    public TodayMoodDTO getTodayMood(Long userId) {

        MoodLog moodLog = moodLogRepository
                .findByUserIdAndMoodDate(userId, LocalDate.now())
                .orElse(null);

        if (moodLog == null) {
            return null;
        }

        TodayMoodDTO dto = new TodayMoodDTO();

        MoodItemDTO moodItem = new MoodItemDTO();
        moodItem.setName(moodLog.getMoodName());
        moodItem.setHappiness(moodLog.getHappiness());

        dto.setMoods(moodItem);
        dto.setEnergyLevel(moodLog.getEnergyLevel());
        dto.setStressLevel(moodLog.getStressLevel());

        return dto;
    }

    @Override
    @Transactional
    public TodayMoodDTO setTodayMood(TodayMoodDTO moodDTO, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        MoodLog moodLog = (moodDTO.getId() != null)
                ? moodLogRepository
                .findByIdAndMoodDate(moodDTO.getId(), LocalDate.now())
                .orElse(new MoodLog())          // id given but not found → treat as new
                : new MoodLog();

        MoodItemDTO moodItem = moodDTO.getMoods();

        moodLog.setMoodName(moodItem.getName());
        moodLog.setHappiness(moodItem.getHappiness());
        moodLog.setEnergyLevel(moodDTO.getEnergyLevel());
        moodLog.setStressLevel(moodDTO.getStressLevel());
        moodLog.setUser(user);
        moodLog.setMoodDate(LocalDate.now());
        moodLog.setWorkHours(moodDTO.getWorkHours());
        moodLog.setSleepHours(moodDTO.getSleepHours());

        MoodLog moodLog1 = moodLogRepository.save(moodLog);
        moodDTO.setId(moodLog1.getId());
        return moodDTO;
    }

    public TodayMoodDTO getTodayMoodByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        MoodLog moodLog = moodLogRepository
                .findFirstByUserIdAndMoodDateOrderByCreatedAtDesc(user.getId(), LocalDate.now())
                .orElse(null);

        if (moodLog == null) {
            return null;
        }

        TodayMoodDTO dto = new TodayMoodDTO();
        dto.setId(moodLog.getId());
        dto.setWorkHours(moodLog.getWorkHours());
        dto.setEnergyLevel(moodLog.getEnergyLevel());
        dto.setStressLevel(moodLog.getStressLevel());
        dto.setSleepHours(moodLog.getSleepHours());
        dto.setWorkHours(moodLog.getWorkHours());

        return dto;
    }
}