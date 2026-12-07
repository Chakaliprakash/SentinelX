package com.sentinelx.ingestion.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.ingestion.model.SecurityEvent;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {
    Page<SecurityEvent> findAllByOrderByOccurredAtDesc(Pageable pageable);
    Page<SecurityEvent> findByActorIdOrderByOccurredAtDesc(String actorId, Pageable pageable);
}