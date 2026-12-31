package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NriDocumentRuleTest {
    private final NriDocumentRule rule = new NriDocumentRule();

    @Test
    void shouldPassWithVisa() {
        assertEquals(RuleStatus.PASS, rule.evaluate(true, true, false, true).status());
    }

    @Test
    void shouldPassWithResidenceDocument() {
        assertEquals(RuleStatus.PASS, rule.evaluate(true, false, true, true).status());
    }

    @Test
    void shouldFailWithoutPassport() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(false, true, false, true).status());
    }

    @Test
    void shouldFailWithoutVisaAndResidenceDocument() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(true, false, false, true).status());
    }

    @Test
    void shouldFailWithoutSponsorshipLetter() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(true, true, false, false).status());
    }

    @Test
    void shouldReturnPendingWhenPassportIsUnverified() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(null, true, false, true).status());
    }

    @Test
    void shouldReturnPendingWhenVisaVerificationIsIncomplete() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(true, null, false, true).status());
    }

    @Test
    void shouldReturnPendingWhenSponsorshipLetterIsUnverified() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(true, true, false, null).status());
    }
}