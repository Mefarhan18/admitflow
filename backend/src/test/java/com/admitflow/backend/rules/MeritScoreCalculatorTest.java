package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class MeritScoreCalculatorTest {
    private final MeritScoreCalculator calculator = new MeritScoreCalculator();

    @Test
    void shouldCalculateWeightedMeritScore() {
        BigDecimal result = calculator.calculate(new BigDecimal("80"), new BigDecimal("90"));
        assertEquals(0, new BigDecimal("83").compareTo(result));
    }

    @Test
    void shouldApplyCorrectPcbWeight() {
        BigDecimal result = calculator.calculate(new BigDecimal("100"), BigDecimal.ZERO);
        assertEquals(0, new BigDecimal("70").compareTo(result));
    }

    @Test
    void shouldApplyCorrectInterviewWeight() {
        BigDecimal result = calculator.calculate(BigDecimal.ZERO, new BigDecimal("100"));
        assertEquals(0, new BigDecimal("30").compareTo(result));
    }

    @Test
    void shouldCalculateMaximumMeritScore() {
        BigDecimal result = calculator.calculate(new BigDecimal("100"), new BigDecimal("100"));
        assertEquals(0, new BigDecimal("100").compareTo(result));
    }

    @Test
    void shouldCalculateMinimumMeritScore() {
        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculate(BigDecimal.ZERO, BigDecimal.ZERO)));
    }

    @Test
    void shouldRejectInvalidPercentage() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new BigDecimal("101"), new BigDecimal("80")));
    }

    @Test
    void shouldRejectMissingScore() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new BigDecimal("80"), null));
    }
}