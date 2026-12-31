package com.admitflow.backend;

import com.admitflow.backend.service.ApplicationService;
import com.admitflow.backend.service.ApplicationService.DuplicateApplicationException;
import com.admitflow.backend.service.ApplicationVerificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class PersonalDataLogTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ApplicationVerificationService verificationService;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void logsContainNoApplicantNameOrPhone(CapturedOutput output) {
        Long institutionId = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) VALUES (?, ?) RETURNING id",
                Long.class, "Test College", "L-" + UUID.randomUUID());
        Long cycleId = jdbc.queryForObject(
                "INSERT INTO admission_cycles (institution_id, name, start_date, end_date) " +
                "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, institutionId, "2027",
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 8, 31));
        Long courseId = jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) VALUES (?, ?, ?) RETURNING id",
                Long.class, institutionId, "B.Sc Nursing", "BSC");

        // Invented values that are easy to search for
        String name = "Privacy Check Person";
        String phone = "9111122222";
        LocalDate dob = LocalDate.of(2008, 1, 15);

        Long applicationId = applicationService.submit(
                institutionId, cycleId, courseId, "NRI", name, dob, phone);
        assertThrows(DuplicateApplicationException.class, () -> applicationService.submit(
                institutionId, cycleId, courseId, "NRI", name, dob, phone));
        verificationService.verify(institutionId, applicationId);

        assertTrue(output.getAll().contains("verified"));
        assertFalse(output.getAll().contains(name));
        assertFalse(output.getAll().contains(phone));
    }
}
