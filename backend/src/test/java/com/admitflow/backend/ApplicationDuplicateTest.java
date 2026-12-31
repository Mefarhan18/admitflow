package com.admitflow.backend;

import com.admitflow.backend.service.ApplicationService;
import com.admitflow.backend.service.ApplicationService.DuplicateApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Testcontainers
class ApplicationDuplicateTest {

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
    private JdbcTemplate jdbc;

    private Long institutionId;
    private Long cycleId;
    private Long bscId;
    private Long gnmId;

    @BeforeEach
    void setupTestData() {
        institutionId = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) VALUES (?, ?) RETURNING id",
                Long.class, "Test College", "T-" + UUID.randomUUID());

        cycleId = jdbc.queryForObject(
                "INSERT INTO admission_cycles (institution_id, name, start_date, end_date) " +
                "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, institutionId, "2027",
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 8, 31));

        bscId = insertCourse("B.Sc Nursing", "BSC");
        gnmId = insertCourse("GNM", "GNM");
    }

    private Long insertCourse(String name, String code) {
        return jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) VALUES (?, ?, ?) RETURNING id",
                Long.class, institutionId, name, code);
    }

    // Invented applicant, not real data
    private Long submit(Long courseId, String quota) {
        return applicationService.submit(institutionId, cycleId, courseId, quota,
                "Test Applicant", LocalDate.of(2008, 1, 15), "9000000000");
    }

    private int applicationCount() {
        return jdbc.queryForObject(
                "SELECT count(*) FROM applications WHERE institution_id = ?",
                Integer.class, institutionId);
    }

    @Test
    void sameApplicationTwiceIsRejectedWithClearMessage() {
        submit(bscId, "MANAGEMENT");

        DuplicateApplicationException error = assertThrows(
                DuplicateApplicationException.class,
                () -> submit(bscId, "MANAGEMENT"));

        assertEquals(ApplicationService.DUPLICATE_MESSAGE, error.getMessage());
        assertEquals(1, applicationCount());
    }

    @Test
    void differentQuotaForSameCourseIsStillDuplicate() {
        submit(bscId, "MANAGEMENT");

        assertThrows(DuplicateApplicationException.class,
                () -> submit(bscId, "NRI"));

        assertEquals(1, applicationCount());
    }

    @Test
    void differentCourseIsAccepted() {
        submit(bscId, "MANAGEMENT");
        submit(gnmId, "MANAGEMENT");

        assertEquals(2, applicationCount());
    }
}
