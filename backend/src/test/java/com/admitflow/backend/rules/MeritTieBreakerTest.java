package com.admitflow.backend.rules;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class MeritTieBreakerTest {
    private final MeritTieBreaker comparator = new MeritTieBreaker();

    private MeritCandidate candidate(String merit, String pcb, String english, int birthYear) {
        return new MeritCandidate(new BigDecimal(merit), new BigDecimal(pcb), new BigDecimal(english), LocalDate.of(birthYear, 1, 1));
    }

    @Test
    void shouldPreferHigherMeritScore() {
        assertTrue(comparator.compare(candidate("85", "80", "70", 2008), candidate("84", "90", "90", 2007)) < 0);
    }

    @Test
    void shouldPreferHigherPcbWhenMeritIsEqual() {
        assertTrue(comparator.compare(candidate("85", "90", "70", 2008), candidate("85", "80", "90", 2007)) < 0);
    }

    @Test
    void shouldPreferHigherEnglishWhenMeritAndPcbAreEqual() {
        assertTrue(comparator.compare(candidate("85", "90", "80", 2008), candidate("85", "90", "70", 2007)) < 0);
    }

    @Test
    void shouldPreferOlderApplicantWhenMarksAreEqual() {
        assertTrue(comparator.compare(candidate("85", "90", "80", 2007), candidate("85", "90", "80", 2008)) < 0);
    }

    @Test
    void shouldReturnEqualWhenAllCriteriaMatch() {
        assertEquals(0, comparator.compare(candidate("85", "90", "80", 2007), candidate("85", "90", "80", 2007)));
    }
}