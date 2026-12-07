package com.sentinelx.attackgraph.dto;

import java.util.List;

public record AttackPathResponse(
        Long applicationId,
        String actorId,
        String targetEndpoint,
        List<AttackGraphNode> nodes,
        List<AttackGraphEdge> edges,
        List<String> shortestPath,
        String explanation
) {}
