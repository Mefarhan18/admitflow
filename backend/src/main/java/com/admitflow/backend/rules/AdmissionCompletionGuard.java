package com.admitflow.backend.rules;

public class AdmissionCompletionGuard {
    public boolean canComplete(RuleResult eligibilityResult) {
        return eligibilityResult != null && eligibilityResult.status() == RuleStatus.PASS;
    }
}