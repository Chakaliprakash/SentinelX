package com.sentinelx.detection.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DetectionRuleTest {
    @Test
    void updatesTheRuleConfigurationWithoutReplacingItsIdentity() {
        DetectionRule rule = new DetectionRule("LOGIN_BURST", "Login burst",
                "LOGIN_FAILED", null, "SOURCE_IP", 5, 300, "HIGH", true);

        rule.update("LOGIN_BURST", "Tighter login burst", "LOGIN_FAILED",
                null, "SOURCE_IP", 3, 180, "CRITICAL", false);

        assertEquals("LOGIN_BURST", rule.getRuleCode());
        assertEquals("Tighter login burst", rule.getName());
        assertEquals(3, rule.getThresholdCount());
        assertEquals(180, rule.getWindowSeconds());
        assertEquals("CRITICAL", rule.getSeverity());
        assertFalse(rule.isEnabled());
    }
}
