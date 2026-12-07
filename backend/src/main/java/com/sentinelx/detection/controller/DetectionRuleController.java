package com.sentinelx.detection.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.detection.dto.DetectionRuleRequest;
import com.sentinelx.detection.dto.DetectionRuleResponse;
import com.sentinelx.detection.service.DetectionRuleService;

@RestController
@RequestMapping("/api/v1/detection-rules")
public class DetectionRuleController {
    private final DetectionRuleService rules;

    public DetectionRuleController(DetectionRuleService rules) {
        this.rules = rules;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public List<DetectionRuleResponse> list() {
        return rules.list();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DetectionRuleResponse create(@Valid @RequestBody DetectionRuleRequest request,
                                        Authentication authentication) {
        return rules.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DetectionRuleResponse update(@PathVariable long id,
                                        @Valid @RequestBody DetectionRuleRequest request,
                                        Authentication authentication) {
        return rules.update(id, request, authentication.getName());
    }
}
