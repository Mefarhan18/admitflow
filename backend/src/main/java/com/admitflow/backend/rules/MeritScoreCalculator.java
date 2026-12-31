package com.admitflow.backend.rules;

import java.math.BigDecimal;

public class MeritScoreCalculator {
    private static final BigDecimal PCB_WEIGHT = new BigDecimal("0.70");
    private static final BigDecimal INTERVIEW_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal MAX_SCORE = new BigDecimal("100");

    public BigDecimal calculate(BigDecimal pcbPercentage, BigDecimal interviewScore) {
        validateScore(pcbPercentage, "PCB percentage");
        validateScore(interviewScore, "Interview score");
        return pcbPercentage.multiply(PCB_WEIGHT)
                .add(interviewScore.multiply(INTERVIEW_WEIGHT));
    }

    private void validateScore(BigDecimal score, String field) {
        if (score == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(MAX_SCORE) > 0) {
            throw new IllegalArgumentException(field + " must be between 0 and 100.");
        }
    }
}