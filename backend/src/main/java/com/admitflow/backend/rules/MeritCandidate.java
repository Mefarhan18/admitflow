package com.admitflow.backend.rules;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeritCandidate(BigDecimal meritScore, BigDecimal pcbPercentage, BigDecimal englishMarks, LocalDate dateOfBirth) {}