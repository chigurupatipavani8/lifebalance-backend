package com.lifebalance.ai.repository;

import com.lifebalance.ai.entity.UserAiContext;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAiContextRepository extends JpaRepository<UserAiContext, Long> {
    Optional<UserAiContext> findByUserId(Long userId);
}
