package com.lifebalance.mood.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodayMoodDTO {

    private Long id; // optional field

    private MoodItemDTO moods;

    private Integer energyLevel;

    private Integer stressLevel;

    private Float sleepHours;

    private Float workHours;
}