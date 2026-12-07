package com.sentinelx.attackgraph.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sentinelx.ingestion.model.SecurityEvent;

public interface AttackPathEventRepository extends JpaRepository<SecurityEvent, Long> {
    List<SecurityEvent> findTop500ByApplicationIdAndActorIdOrderByOccurredAtAsc(
            Long applicationId, String actorId);
}
