package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostBasicQualificationRuleTest {
    private final PostBasicQualificationRule rule = new PostBasicQualificationRule();

    @Test
    void shouldPassWhenBothQualificationsArePresent() {
        assertEquals(RuleStatus.PASS, rule.evaluate(true, true).status());
    }

    @Test
    void shouldFailWithoutGnmDiploma() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(false, true).status());
    }

    @Test
    void shouldFailWithoutNursingRegistration() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(true, false).status());
    }

    @Test
    void shouldReturnPendingWhenDiplomaIsUnknown() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(null, true).status());
    }

    @Test
    void shouldReturnPendingWhenRegistrationIsUnknown() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(true, null).status());
    }

    @Test
    void shouldFailWhenDiplomaIsAbsentAndRegistrationIsUnknown() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(false, null).status());
    }
}