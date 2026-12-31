package com.admitflow.backend.rules;

import java.time.LocalDate;

public class AgeEligibilityRule {

    private static final int MINIMUM_AGE = 17;

    public RuleResult evaluate(
            LocalDate dateOfBirth,
            int admissionYear) {

        if (dateOfBirth == null) {
            return new RuleResult(
                    RuleStatus.PENDING,
                    "Date of birth is required."
            );
        }

        LocalDate cutoffDate =
                LocalDate.of(admissionYear, 12, 31);

        LocalDate latestEligibleBirthDate =
                cutoffDate.minusYears(MINIMUM_AGE);

        if (dateOfBirth.isAfter(latestEligibleBirthDate)) {
            return new RuleResult(
                    RuleStatus.FAIL,
                    "Applicant must be at least 17 years old on 31 December of the admission year."
            );
        }

        return new RuleResult(
                RuleStatus.PASS,
                "Minimum age requirement satisfied."
        );
    }
}