package com.lifebalance.mood.entity;

import com.lifebalance.common.entity.BaseEntity;
import com.lifebalance.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "daily_moods")
@Getter
@Setter
public class MoodLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String moodName;

    private Integer happiness;

    private Integer energyLevel;

    private Integer stressLevel;

    private Float sleepHours;

    private Float workHours;

    private LocalDate moodDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
