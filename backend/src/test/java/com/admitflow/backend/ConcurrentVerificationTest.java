package com.admitflow.backend;

import com.admitflow.backend.service.ApplicationService;
import com.admitflow.backend.service.ApplicationVerificationService;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
class ConcurrentVerificationTest {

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

    @RepeatedTest(5)
    void onlyOneOfTwoStaffCanVerify() throws Exception {
        Long institutionId = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) VALUES (?, ?) RETURNING id",
                Long.class, "Test College", "C-" + UUID.randomUUID());
        Long cycleId = jdbc.queryForObject(
                "INSERT INTO admission_cycles (institution_id, name, start_date, end_date) " +
                "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, institutionId, "2027",
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 8, 31));
        Long courseId = jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) VALUES (?, ?, ?) RETURNING id",
                Long.class, institutionId, "B.Sc Nursing", "BSC");

        // Invented applicant, not real data
        Long applicationId = applicationService.submit(institutionId, cycleId, courseId,
                "MANAGEMENT", "Test Applicant", LocalDate.of(2008, 1, 15), "9000000000");

        // Both threads wait here, then start together
        CountDownLatch start = new CountDownLatch(1);

        Callable<Boolean> verify = () -> {
            start.await();
            try {
                verificationService.verify(institutionId, applicationId);
                return true;
            } catch (ResponseStatusException e) {
                assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
                return false;
            }
        };

        ExecutorService staff = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> results = List.of(staff.submit(verify), staff.submit(verify));
            start.countDown();

            int successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) {
                    successes++;
                }
            }

            assertEquals(1, successes);
            assertEquals("VERIFIED", jdbc.queryForObject(
                    "SELECT status FROM applications WHERE id = ?",
                    String.class, applicationId));
        } finally {
            staff.shutdownNow();
        }
    }
}
