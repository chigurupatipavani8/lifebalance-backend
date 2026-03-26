package com.lifebalance.insight.repository;

import com.lifebalance.ai.enums.InsightType;
import com.lifebalance.insight.entity.Insight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsightRepository extends JpaRepository<Insight, Long> {

    List<Insight> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Insight> findByUserIdAndType(Long userId, InsightType type);
}
