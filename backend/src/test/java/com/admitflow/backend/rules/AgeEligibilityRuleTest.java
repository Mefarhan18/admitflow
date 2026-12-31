package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AgeEligibilityRuleTest {

    private final AgeEligibilityRule rule =
            new AgeEligibilityRule();

    @Test
    void shouldRejectBscNursingApplicantUnder17AtCutoffDate() {

        RuleResult result = rule.evaluate(
                LocalDate.of(2011, 1, 31), 2027);

        assertEquals(RuleStatus.FAIL, result.status());

        assertEquals(
                "Applicant must be at least 17 years old on 31 December of the admission year.",
                result.reason()
        );
    }

    @Test
    void shouldPassApplicantExactly17AtCutoffDate() {

        RuleResult result = rule.evaluate(
                LocalDate.of(2010, 12, 31), 2027);

        assertEquals(RuleStatus.PASS, result.status());
    }

    @Test
    void shouldRejectApplicantOneDayUnder17() {

        RuleResult result = rule.evaluate(
                LocalDate.of(2011, 1, 1), 2027);

        assertEquals(RuleStatus.FAIL, result.status());
    }

    @Test
    void shouldPassApplicantOlderThan17() {

        RuleResult result = rule.evaluate(
                LocalDate.of(2009, 6, 15), 2027);

        assertEquals(RuleStatus.PASS, result.status());
    }

    @Test
    void shouldReturnPendingWhenDateOfBirthIsMissing() {

        RuleResult result = rule.evaluate(null, 2027);

        assertEquals(RuleStatus.PENDING, result.status());
        assertEquals("Date of birth is required.", result.reason());
    }
}