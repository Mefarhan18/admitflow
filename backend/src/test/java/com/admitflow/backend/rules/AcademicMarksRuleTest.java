package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AcademicMarksRuleTest {

    private final AcademicMarksRule rule =
            new AcademicMarksRule();

    @Test
    void shouldPassBscApplicantWith45PercentPCB() {

        RuleResult result = rule.evaluateBscPcb(
                new BigDecimal("45.00"));

        assertEquals(RuleStatus.PASS, result.status());
    }

    @Test
    void shouldRejectBscApplicantBelow45PercentPCB() {

        RuleResult result = rule.evaluateBscPcb(
                new BigDecimal("44.99"));

        assertEquals(RuleStatus.FAIL, result.status());
    }

    @Test
    void shouldPassGnmApplicantWith40Percent() {

        RuleResult result = rule.evaluateGnmQualifyingExam(
                new BigDecimal("40.00"));

        assertEquals(RuleStatus.PASS, result.status());
    }

    @Test
    void shouldRejectGnmApplicantBelow40Percent() {

        RuleResult result = rule.evaluateGnmQualifyingExam(
                new BigDecimal("39.99"));

        assertEquals(RuleStatus.FAIL, result.status());
    }

    @Test
    void shouldReturnPendingWhenMarksAreMissing() {

        RuleResult result = rule.evaluateBscPcb(null);

        assertEquals(RuleStatus.PENDING, result.status());
    }

    @Test
    void shouldRejectInvalidPercentageAbove100() {

        RuleResult result = rule.evaluateBscPcb(
                new BigDecimal("101"));

        assertEquals(RuleStatus.FAIL, result.status());
    }
}