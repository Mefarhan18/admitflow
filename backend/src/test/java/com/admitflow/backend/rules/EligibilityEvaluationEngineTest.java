package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class EligibilityEvaluationEngineTest {
    private final EligibilityEvaluationEngine engine = new EligibilityEvaluationEngine();
    private final RuleResult pass = new RuleResult(RuleStatus.PASS, "Satisfied");
    private final RuleResult fail = new RuleResult(RuleStatus.FAIL, "Not satisfied");
    private final RuleResult pending = new RuleResult(RuleStatus.PENDING, "Verification required");
    private final Set<String> required = Set.of("AGE", "MARKS");

    @Test
    void shouldPassWhenAllRequiredRulesPass() {
        assertEquals(RuleStatus.PASS, engine.evaluate(required, Map.of("AGE", pass, "MARKS", pass)).status());
    }

    @Test
    void shouldFailWhenAnyRequiredRuleFails() {
        assertEquals(RuleStatus.FAIL, engine.evaluate(required, Map.of("AGE", fail, "MARKS", pass)).status());
    }

    @Test
    void shouldReturnPendingWhenAnyRequiredRuleIsPending() {
        assertEquals(RuleStatus.PENDING, engine.evaluate(required, Map.of("AGE", pass, "MARKS", pending)).status());
    }

    @Test
    void shouldReturnPendingWhenRequiredRuleIsMissing() {
        assertEquals(RuleStatus.PENDING, engine.evaluate(required, Map.of("AGE", pass)).status());
    }

    @Test
    void shouldPrioritizeFailureOverMissingResult() {
        assertEquals(RuleStatus.FAIL, engine.evaluate(required, Map.of("AGE", fail)).status());
    }

    @Test
    void shouldNotPassWithoutRequiredRules() {
        assertEquals(RuleStatus.PENDING, engine.evaluate(Set.of(), Map.of()).status());
    }

    @Test
    void shouldIgnoreNonApplicableRules() {
        assertEquals(RuleStatus.PASS, engine.evaluate(required, Map.of("AGE", pass, "MARKS", pass, "NRI", fail)).status());
    }
}