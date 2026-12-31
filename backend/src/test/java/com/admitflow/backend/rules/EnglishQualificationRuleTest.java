package com.admitflow.backend.rules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnglishQualificationRuleTest {
    private final EnglishQualificationRule rule = new EnglishQualificationRule();

    @Test
    void shouldPassApplicantWithEnglishQualification() {
        assertEquals(RuleStatus.PASS, rule.evaluate(true).status());
    }
    @Test
    void shouldRejectApplicantWhoFailedEnglish() {
        assertEquals(RuleStatus.FAIL, rule.evaluate(false).status());
    }
    @Test
    void shouldReturnPendingWhenEnglishResultIsMissing() {
        assertEquals(RuleStatus.PENDING, rule.evaluate(null).status());
    }
}