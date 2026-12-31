package com.admitflow.backend.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;

@Service
public class ApplicationService {

    public static final String DUPLICATE_MESSAGE =
            "An application for this course already exists for this applicant.";

    @ResponseStatus(HttpStatus.CONFLICT)
    public static class DuplicateApplicationException extends RuntimeException {
        public DuplicateApplicationException() {
            super(DUPLICATE_MESSAGE);
        }
    }

    private final JdbcTemplate jdbc;

    public ApplicationService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public Long submit(Long institutionId, Long cycleId, Long courseId, String quota,
                       String fullName, LocalDate dateOfBirth, String mobile) {

        // Add the applicant only if not already present
        jdbc.update(
                "INSERT INTO applicants (institution_id, full_name, date_of_birth, mobile) " +
                "VALUES (?, trim(?), ?, ?) ON CONFLICT DO NOTHING",
                institutionId, fullName, dateOfBirth, mobile);

        Long applicantId = jdbc.queryForObject(
                "SELECT id FROM applicants WHERE institution_id = ? " +
                "AND lower(trim(full_name)) = lower(trim(?)) " +
                "AND date_of_birth = ? AND mobile = ?",
                Long.class, institutionId, fullName, dateOfBirth, mobile);

        try {
            return jdbc.queryForObject(
                    "INSERT INTO applications " +
                    "(institution_id, cycle_id, applicant_id, course_id, quota) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING id",
                    Long.class, institutionId, cycleId, applicantId, courseId, quota);
        } catch (DuplicateKeyException e) {
            throw new DuplicateApplicationException();
        }
    }
}
