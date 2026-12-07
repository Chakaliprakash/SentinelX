package com.sentinelx.risk.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.risk.dto.RiskAssessmentResponse;
import com.sentinelx.risk.service.RiskAssessmentService;

@RestController
@RequestMapping("/api/v1/risk")
public class RiskAssessmentController {
    private final RiskAssessmentService assessments;

    public RiskAssessmentController(RiskAssessmentService assessments) {
        this.assessments = assessments;
    }

    @GetMapping("/actors/{actorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public RiskAssessmentResponse assess(@RequestParam Long applicationId,
                                         @PathVariable String actorId) {
        return assessments.assess(applicationId, actorId);
    }
}
