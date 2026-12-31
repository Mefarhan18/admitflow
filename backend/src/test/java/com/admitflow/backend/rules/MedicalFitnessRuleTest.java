package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MedicalFitnessRuleTest {
    private final MedicalFitnessRule rule = new MedicalFitnessRule();

    @Test
    void shouldPassWhenApplicantIsMedicallyFit() {
        assertEquals(RuleStatus.PASS, rule.evaluate(true).status());
    }

    @Test
    void shouldFailWhenApplicantIsMedicallyUnfit() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(false).status());
    }

    @Test
    void shouldReturnPendingWhenMedicalFitnessIsNotVerified() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(null).status());
    }
}