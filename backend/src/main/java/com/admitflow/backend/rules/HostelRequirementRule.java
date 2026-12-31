package com.admitflow.backend.rules;

public class HostelRequirementRule {
    public RuleResult evaluate(int academicYear, Boolean hostelAccepted) {
        if (academicYear < 1) {
            return new RuleResult(RuleStatus.FAIL, "Invalid academic year.");
        }
        if (academicYear > 1) {
            return new RuleResult(RuleStatus.PASS, "First-year hostel requirement is not applicable.");
        }
        if (hostelAccepted == null) {
            return new RuleResult(RuleStatus.PENDING, "Hostel acceptance is required.");
        }
        if (!hostelAccepted) {
            return new RuleResult(RuleStatus.FAIL, "Hostel accommodation is compulsory for first-year students.");
        }
        return new RuleResult(RuleStatus.PASS, "Hostel requirement satisfied.");
    }
}