package com.admitflow.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationVerificationService {

    private static final Logger log =
            LoggerFactory.getLogger(ApplicationVerificationService.class);

    private final JdbcTemplate jdbc;

    public ApplicationVerificationService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void verify(Long institutionId, Long applicationId) {

        // Changes the row only if nobody has verified it yet
        int updated = jdbc.update(
                "UPDATE applications SET status = 'VERIFIED' " +
                "WHERE id = ? AND institution_id = ? AND status = 'SUBMITTED'",
                applicationId, institutionId);

        if (updated == 0) {
            Integer found = jdbc.queryForObject(
                    "SELECT count(*) FROM applications WHERE id = ? AND institution_id = ?",
                    Integer.class, applicationId, institutionId);
            if (found == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found.");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This application has already been processed.");
        }

        // Only IDs in logs, never personal data
        log.info("Application {} verified", applicationId);
    }
}
