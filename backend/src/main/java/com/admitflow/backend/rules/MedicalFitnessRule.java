package com.admitflow.backend.rules;

public class MedicalFitnessRule {
    public RuleResult evaluate(Boolean medicallyFit) {
        if (medicallyFit == null) {
            return new RuleResult(RuleStatus.PENDING, "Medical fitness verification is required.");
        }
        if (!medicallyFit) {
            return new RuleResult(RuleStatus.FAIL, "Applicant is declared medically unfit.");
        }
        return new RuleResult(RuleStatus.PASS, "Medical fitness requirement satisfied.");
    }
}