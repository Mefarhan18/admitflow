package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HostelRequirementRuleTest {
    private final HostelRequirementRule rule = new HostelRequirementRule();

    @Test
    void shouldPassFirstYearStudentAcceptingHostel() {
        assertEquals(RuleStatus.PASS, rule.evaluate(1, true).status());
    }

    @Test
    void shouldFailFirstYearStudentRejectingHostel() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(1, false).status());
    }

    @Test
    void shouldReturnPendingWhenHostelAcceptanceIsUnknown() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(1, null).status());
    }

    @Test
    void shouldPassLaterYearStudentWithoutHostel() {
        assertEquals(RuleStatus.PASS, rule.evaluate(2, false).status());
    }

    @Test
    void shouldRejectInvalidAcademicYear() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(0, true).status());
    }
}