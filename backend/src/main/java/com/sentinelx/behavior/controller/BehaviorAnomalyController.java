package com.sentinelx.behavior.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sentinelx.behavior.dto.BehaviorAnomalyResponse;
import com.sentinelx.behavior.service.BehaviorAnomalyQueryService;

@RestController
@RequestMapping("/api/v1/behavior/anomalies")
public class BehaviorAnomalyController {
    private final BehaviorAnomalyQueryService anomalies;

    public BehaviorAnomalyController(BehaviorAnomalyQueryService anomalies) {
        this.anomalies = anomalies;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public Page<BehaviorAnomalyResponse> latest(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return anomalies.latest(page, size);
    }
}
