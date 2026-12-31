package com.admitflow.backend.rules;

import java.util.Comparator;

public class MeritTieBreaker implements Comparator<MeritCandidate> {
    @Override
    public int compare(MeritCandidate first, MeritCandidate second) {
        int result = second.meritScore().compareTo(first.meritScore());
        if (result != 0) {
            return result;
        }
        result = second.pcbPercentage().compareTo(first.pcbPercentage());
        if (result != 0) {
            return result;
        }
        result = second.englishMarks().compareTo(first.englishMarks());
        if (result != 0) {
            return result;
        }
        return first.dateOfBirth().compareTo(second.dateOfBirth());
    }
}