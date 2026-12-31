package com.admitflow.backend.rules;
import java.math.BigDecimal;

public class AcademicMarksRule {
    private static final BigDecimal BSC_MINIMUM = new BigDecimal("45");
    private static final BigDecimal GNM_MINIMUM = new BigDecimal("40");
    private static final BigDecimal MAXIMUM = new BigDecimal("100");

    public RuleResult evaluateBscPcb(BigDecimal percentage) {
        return evaluate(percentage, BSC_MINIMUM, "PCB");
    }

    public RuleResult evaluateGnmQualifyingExam(BigDecimal percentage) {
        return evaluate(percentage, GNM_MINIMUM, "Qualifying examination");
    }

    private RuleResult evaluate(BigDecimal percentage, BigDecimal minimum, String exam) {
        if (percentage == null) {
            return new RuleResult(RuleStatus.PENDING, exam + " marks are required.");
        }
        if (percentage.compareTo(BigDecimal.ZERO) < 0 || percentage.compareTo(MAXIMUM) > 0) {
            return new RuleResult(RuleStatus.FAIL, "Invalid percentage.");
        }
        if (percentage.compareTo(minimum) < 0) {
            return new RuleResult(RuleStatus.FAIL, exam + " marks must be at least " + minimum + "%.");
        }
        return new RuleResult(RuleStatus.PASS, exam + " marks requirement satisfied.");
    }
}