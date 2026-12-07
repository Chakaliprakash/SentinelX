package com.sentinelx.ingestion.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.ingestion.model.SecurityEvent;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {
    Optional<SecurityEvent> findByApplicationIdAndIdempotencyKey(Long applicationId, String idempotencyKey);
    Page<SecurityEvent> findAllByOrderByOccurredAtDesc(Pageable pageable);
    Page<SecurityEvent> findByActorIdOrderByOccurredAtDesc(String actorId, Pageable pageable);

    long countByApplicationIdAndEventTypeAndSourceIpAndOccurredAtAfterAndOccurredAtLessThanEqual(
            Long applicationId, String eventType, String sourceIp, Instant after, Instant through);

    long countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
            Long applicationId, String eventType, String actorId, Instant after, Instant through);
}
