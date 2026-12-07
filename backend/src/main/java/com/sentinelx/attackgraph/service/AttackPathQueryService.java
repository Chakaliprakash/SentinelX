package com.sentinelx.attackgraph.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.attackgraph.dto.AttackPathResponse;
import com.sentinelx.attackgraph.repository.AttackPathEventRepository;
import com.sentinelx.ingestion.model.SecurityEvent;

@Service
public class AttackPathQueryService {
    private final AttackPathEventRepository events;
    private final AttackPathAnalyzer analyzer;

    public AttackPathQueryService(AttackPathEventRepository events,
                                  AttackPathAnalyzer analyzer) {
        this.events = events;
        this.analyzer = analyzer;
    }

    @Transactional(readOnly = true)
    public AttackPathResponse analyze(Long applicationId, String actorId,
                                      String targetEndpoint) {
        if (applicationId == null || applicationId < 1) {
            throw new IllegalArgumentException("applicationId must be positive");
        }
        if (actorId == null || actorId.isBlank() || actorId.length() > 120) {
            throw new IllegalArgumentException("actorId is required and must be at most 120 characters");
        }
        if (targetEndpoint != null && targetEndpoint.length() > 255) {
            throw new IllegalArgumentException("targetEndpoint must be at most 255 characters");
        }

        List<SecurityEvent> history = events
                .findTop500ByApplicationIdAndActorIdOrderByOccurredAtAsc(applicationId, actorId);
        return analyzer.analyze(applicationId, actorId, targetEndpoint, history);
    }
}
