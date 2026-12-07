package com.sentinelx.behavior.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.behavior.model.BehaviorAnomaly;

public interface BehaviorAnomalyRepository extends JpaRepository<BehaviorAnomaly, Long> {
    boolean existsByApplicationIdAndActorIdAndBucketStart(
            Long applicationId, String actorId, Instant bucketStart);

    Page<BehaviorAnomaly> findAllByOrderByDetectedAtDesc(Pageable pageable);

    Optional<BehaviorAnomaly> findFirstByApplicationIdAndActorIdOrderByDetectedAtDesc(
            Long applicationId, String actorId);
}
