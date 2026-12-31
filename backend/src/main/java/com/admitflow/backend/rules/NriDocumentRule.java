package com.admitflow.backend.rules;

public class NriDocumentRule {
    public RuleResult evaluate(Boolean passport, Boolean visa, Boolean residenceDocument, Boolean sponsorshipLetter) {
        if (Boolean.FALSE.equals(passport)) {
            return new RuleResult(RuleStatus.FAIL, "Sponsor passport is required.");
        }
        if (Boolean.FALSE.equals(sponsorshipLetter)) {
            return new RuleResult(RuleStatus.FAIL, "Sponsorship letter is required.");
        }
        if (Boolean.FALSE.equals(visa) && Boolean.FALSE.equals(residenceDocument)) {
            return new RuleResult(RuleStatus.FAIL, "Visa or residence document is required.");
        }
        boolean validResidenceEvidence = Boolean.TRUE.equals(visa) || Boolean.TRUE.equals(residenceDocument);
        if (passport == null || sponsorshipLetter == null || !validResidenceEvidence) {
            return new RuleResult(RuleStatus.PENDING, "NRI document verification is incomplete.");
        }
        return new RuleResult(RuleStatus.PASS, "NRI document requirements satisfied.");
    }
}