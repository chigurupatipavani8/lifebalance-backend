package com.lifebalance.user.entity;

import com.lifebalance.common.entity.BaseEntity;
import com.lifebalance.journal.entity.Journal;
import com.lifebalance.mood.entity.MoodLog;
import com.lifebalance.task.entity.Task;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    private String password;

    private String name;

    @OneToMany(mappedBy = "user")
    private List<MoodLog> moodLogs;

    @OneToMany(mappedBy = "user")
    private List<Task> tasks;

    @OneToMany(mappedBy = "user")
    private List<Journal> journals;
}