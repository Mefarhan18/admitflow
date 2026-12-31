package com.admitflow.backend.rules;

public record RuleResult(
        RuleStatus status,
        String reason
) {
}