package com.admitflow.backend.rules;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class InterviewScoreCalculator {
    private static final BigDecimal MAX_SCORE = new BigDecimal("100");
    public BigDecimal calculateAverage(List<BigDecimal> scores) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("Interview scores are required.");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal score : scores) {
            if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(MAX_SCORE) > 0) {
                throw new IllegalArgumentException("Interview score must be between 0 and 100.");
            }
            total = total.add(score);
        }
        return total.divide(BigDecimal.valueOf(scores.size()), MathContext.DECIMAL128);
    }
}