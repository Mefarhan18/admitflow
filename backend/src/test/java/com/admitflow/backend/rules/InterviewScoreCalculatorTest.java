package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class InterviewScoreCalculatorTest {
    private final InterviewScoreCalculator calculator = new InterviewScoreCalculator();

    @Test
    void shouldCalculateAverageOfThreePanelScores() {
        BigDecimal result = calculator.calculateAverage(List.of(new BigDecimal("80"), new BigDecimal("90"), new BigDecimal("85")));
        assertEquals(0, new BigDecimal("85").compareTo(result));
    }

    @Test
    void shouldCalculateAverageOfSinglePanelScore() {
        BigDecimal result = calculator.calculateAverage(List.of(new BigDecimal("75")));
        assertEquals(0, new BigDecimal("75").compareTo(result));
    }

    @Test
    void shouldCalculateDecimalAverage() {
        BigDecimal result = calculator.calculateAverage(List.of(new BigDecimal("80"), new BigDecimal("81")));
        assertEquals(0, new BigDecimal("80.5").compareTo(result));
    }

    @Test
    void shouldRejectEmptyScores() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateAverage(List.of()));
    }

    @Test
    void shouldRejectMissingScores() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateAverage(null));
    }

    @Test
    void shouldRejectScoreAbove100() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateAverage(List.of(new BigDecimal("101"))));
    }

    @Test
    void shouldRejectNegativeScore() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateAverage(List.of(new BigDecimal("-1"))));
    }
}