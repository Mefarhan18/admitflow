package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdmissionCompletionGuardTest {
    private final AdmissionCompletionGuard guard = new AdmissionCompletionGuard();

    @Test
    void shouldAllowWhenEligibilityPasses() {
        assertTrue(guard.canComplete(new RuleResult(RuleStatus.PASS, "Eligible")));
    }

    @Test
    void shouldBlockWhenEligibilityFails() {
        assertFalse(guard.canComplete(new RuleResult(RuleStatus.FAIL, "Not eligible")));
    }

    @Test
    void shouldBlockWhenEligibilityIsPending() {
        assertFalse(guard.canComplete(new RuleResult(RuleStatus.PENDING, "Verification required")));
    }

    @Test
    void shouldBlockWhenEligibilityResultIsMissing() {
        assertFalse(guard.canComplete(null));
    }

    @Test
    void shouldBlockWhenEligibilityStatusIsMissing() {
        assertFalse(guard.canComplete(new RuleResult(null, "Unknown")));
    }
}