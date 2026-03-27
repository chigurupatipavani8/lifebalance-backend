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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class MoodServiceImpl implements MoodService {

    private final MoodLogRepository moodLogRepository;
    private final UserRepository userRepository;


    @Override
    public TodayMoodDTO getTodayMood(Long userId) {
        log.info("Fetching today's mood for userId={}", userId);

        MoodLog moodLog = moodLogRepository
                .findByUserIdAndMoodDate(userId, LocalDate.now())
                .orElse(null);

        if (moodLog == null) {
            log.warn("No mood log found for userId={} on date={}", userId, LocalDate.now());
            return null;
        }

        TodayMoodDTO dto = new TodayMoodDTO();

        MoodItemDTO moodItem = new MoodItemDTO();
        moodItem.setName(moodLog.getMoodName());
        moodItem.setHappiness(moodLog.getHappiness());

        dto.setMoods(moodItem);
        dto.setEnergyLevel(moodLog.getEnergyLevel());
        dto.setStressLevel(moodLog.getStressLevel());

        log.debug("Returning mood for userId={}: mood={}, energy={}, stress={}",
                userId, moodLog.getMoodName(), moodLog.getEnergyLevel(), moodLog.getStressLevel());

        return dto;
    }

    @Override
    @Transactional
    public TodayMoodDTO setTodayMood(TodayMoodDTO moodDTO, String email) {
        log.info("Setting today's mood for email={}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("User not found for email={}", email);
                    return new RuntimeException("User not found");
                });

        boolean isUpdate = moodDTO.getId() != null;
        log.debug("Mood log id={} provided, treating as {}", moodDTO.getId(), isUpdate ? "update" : "new entry");

        MoodLog moodLog = isUpdate
                ? moodLogRepository
                .findByIdAndMoodDate(moodDTO.getId(), LocalDate.now())
                .orElseGet(() -> {
                    log.warn("MoodLog not found for id={} on date={}, creating new entry",
                            moodDTO.getId(), LocalDate.now());
                    return new MoodLog();
                })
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

        MoodLog savedMoodLog = moodLogRepository.save(moodLog);
        moodDTO.setId(savedMoodLog.getId());

        log.info("Mood log saved successfully with id={} for email={}", savedMoodLog.getId(), email);

        return moodDTO;
    }

    public TodayMoodDTO getTodayMoodByEmail(String email) {
        log.info("Fetching today's mood for email={}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("User not found for email={}", email);
                    return new RuntimeException("User not found");
                });

        MoodLog moodLog = moodLogRepository
                .findFirstByUserIdAndMoodDateOrderByCreatedAtDesc(user.getId(), LocalDate.now())
                .orElse(null);

        if (moodLog == null) {
            log.warn("No mood log found for userId={} on date={}", user.getId(), LocalDate.now());
            return null;
        }

        TodayMoodDTO dto = new TodayMoodDTO();
        dto.setId(moodLog.getId());
        dto.setWorkHours(moodLog.getWorkHours());
        dto.setEnergyLevel(moodLog.getEnergyLevel());
        dto.setStressLevel(moodLog.getStressLevel());
        dto.setSleepHours(moodLog.getSleepHours());
        dto.setWorkHours(moodLog.getWorkHours());

        log.debug("Returning mood for email={}: id={}, energy={}, stress={}",
                email, moodLog.getId(), moodLog.getEnergyLevel(), moodLog.getStressLevel());

        return dto;
    }
}