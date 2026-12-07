package com.sentinelx.detection.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.service.AuditLogService;
import com.sentinelx.detection.dto.DetectionRuleRequest;
import com.sentinelx.detection.dto.DetectionRuleResponse;
import com.sentinelx.detection.model.DetectionRule;
import com.sentinelx.detection.repository.DetectionRuleRepository;

@Service
public class DetectionRuleService {
    private final DetectionRuleRepository rules;
    private final AuditLogService audit;

    public DetectionRuleService(DetectionRuleRepository rules, AuditLogService audit) {
        this.rules = rules;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<DetectionRuleResponse> list() {
        return rules.findAllByOrderByNameAsc().stream()
                .map(DetectionRuleResponse::from)
                .toList();
    }

    @Transactional
    public DetectionRuleResponse create(DetectionRuleRequest request, String actorEmail) {
        String code = request.ruleCode().trim().toUpperCase(Locale.ROOT);
        if (rules.existsByRuleCode(code)) {
            throw new IllegalArgumentException("A detection rule with this code already exists");
        }

        DetectionRule rule = new DetectionRule(
                code, request.name().trim(), normalize(request.eventType()),
                normalizeOptional(request.correlationEventType()),
                request.matchField(), request.thresholdCount(), request.windowSeconds(),
                request.severity(), request.enabled());
        DetectionRule saved = rules.save(rule);
        audit.record(actorEmail, "DETECTION_RULE_CREATED", "DETECTION_RULE", saved.getId(), code);
        return DetectionRuleResponse.from(saved);
    }

    @Transactional
    public DetectionRuleResponse update(long id, DetectionRuleRequest request, String actorEmail) {
        DetectionRule rule = rules.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Detection rule not found"));
        String requestedCode = request.ruleCode().trim().toUpperCase(Locale.ROOT);
        if (!rule.getRuleCode().equals(requestedCode) && rules.existsByRuleCode(requestedCode)) {
            throw new IllegalArgumentException("A detection rule with this code already exists");
        }

        rule.update(requestedCode, request.name().trim(), normalize(request.eventType()),
                normalizeOptional(request.correlationEventType()), request.matchField(),
                request.thresholdCount(), request.windowSeconds(), request.severity(),
                request.enabled());
        audit.record(actorEmail, "DETECTION_RULE_UPDATED", "DETECTION_RULE", id, requestedCode);
        return DetectionRuleResponse.from(rule);
    }

    private String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : normalize(value);
    }
}
