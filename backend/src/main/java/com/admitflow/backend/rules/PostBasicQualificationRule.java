package com.admitflow.backend.rules;

public class PostBasicQualificationRule {
    public RuleResult evaluate(Boolean hasGnmDiploma, Boolean hasNursingRegistration) {
        if (Boolean.FALSE.equals(hasGnmDiploma)) {
            return new RuleResult(RuleStatus.FAIL, "GNM diploma is required.");
        }
        if (Boolean.FALSE.equals(hasNursingRegistration)) {
            return new RuleResult(RuleStatus.FAIL, "Nursing registration is required.");
        }
        if (hasGnmDiploma == null || hasNursingRegistration == null) {
            return new RuleResult(RuleStatus.PENDING, "Qualification verification is incomplete.");
        }
        return new RuleResult(RuleStatus.PASS, "Post Basic B.Sc. qualification requirements satisfied.");
    }
}