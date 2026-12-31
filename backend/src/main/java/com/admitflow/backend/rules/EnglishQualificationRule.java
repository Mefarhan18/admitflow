package com.admitflow.backend.rules;

public class EnglishQualificationRule {
    public RuleResult evaluate(Boolean englishPassed) {
        if (englishPassed == null) {
            return new RuleResult(RuleStatus.PENDING, "English qualification is required.");
        }
        if (!englishPassed) {
            return new RuleResult(RuleStatus.FAIL, "Applicant must pass English.");
        }
        return new RuleResult(RuleStatus.PASS, "English qualification satisfied.");
    }
}