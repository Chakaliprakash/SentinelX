package com.sentinelx.attackgraph.dto;

import java.time.Instant;

public record AttackGraphEdge(
        String from,
        String to,
        String relationship,
        Long eventId,
        Instant observedAt
) {}
