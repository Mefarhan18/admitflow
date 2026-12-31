package com.admitflow.backend.rules;

import java.util.Map;
import java.util.Set;

public class EligibilityEvaluationEngine {
    public RuleResult evaluate(Set<String> requiredRules, Map<String, RuleResult> results) {
        if (requiredRules == null || requiredRules.isEmpty() || results == null) {
            return new RuleResult(RuleStatus.PENDING, "Required eligibility checks are incomplete.");
        }
        boolean hasPending = false;
        for (String rule : requiredRules.stream().sorted().toList()) {
            RuleResult result = results.get(rule);
            if (result == null || result.status() == null || result.status() == RuleStatus.PENDING) {
                hasPending = true;
                continue;
            }
            if (result.status() == RuleStatus.FAIL) {
                return new RuleResult(RuleStatus.FAIL, rule + ": " + result.reason());
            }
        }
        if (hasPending) {
            return new RuleResult(RuleStatus.PENDING, "Eligibility verification is incomplete.");
        }
        return new RuleResult(RuleStatus.PASS, "All required eligibility checks passed.");
    }
}