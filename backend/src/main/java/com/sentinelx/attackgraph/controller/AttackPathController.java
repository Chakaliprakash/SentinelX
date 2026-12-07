package com.sentinelx.attackgraph.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.attackgraph.dto.AttackPathResponse;
import com.sentinelx.attackgraph.service.AttackPathQueryService;

@RestController
@RequestMapping("/api/v1/attack-paths")
public class AttackPathController {
    private final AttackPathQueryService attackPaths;

    public AttackPathController(AttackPathQueryService attackPaths) {
        this.attackPaths = attackPaths;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public AttackPathResponse analyze(
            @RequestParam Long applicationId,
            @RequestParam String actorId,
            @RequestParam(required = false) String targetEndpoint) {
        return attackPaths.analyze(applicationId, actorId, targetEndpoint);
    }
}
