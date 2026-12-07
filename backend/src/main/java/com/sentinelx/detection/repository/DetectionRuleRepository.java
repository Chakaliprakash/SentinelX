package com.sentinelx.detection.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.detection.model.DetectionRule;

public interface DetectionRuleRepository extends JpaRepository<DetectionRule, Long> {
    List<DetectionRule> findAllByEnabledTrueAndEventTypeIgnoreCase(String eventType);
    List<DetectionRule> findAllByOrderByNameAsc();
    boolean existsByRuleCode(String ruleCode);
}
