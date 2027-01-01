package com.admitflow.backend;

import com.admitflow.backend.service.ApplicationService;
import com.admitflow.backend.service.ApplicationService.DuplicateApplicationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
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
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Testcontainers
class ApplicationDuplicateConcurrencyTest {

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

    private record College(Long id, Long cycleId, Long courseId) {}

    private College createCollege() {
        Long id = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) VALUES (?, ?) RETURNING id",
                Long.class, "Test College", "D-" + UUID.randomUUID());
        Long cycleId = jdbc.queryForObject(
                "INSERT INTO admission_cycles (institution_id, name, start_date, end_date) " +
                "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, id, "2027",
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 8, 31));
        Long courseId = jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) VALUES (?, ?, ?) RETURNING id",
                Long.class, id, "B.Sc Nursing", "BSC");
        return new College(id, cycleId, courseId);
    }

    // Invented applicant, not real data
    private Long submit(Long institutionId, Long cycleId, Long courseId) {
        return applicationService.submit(institutionId, cycleId, courseId, "MANAGEMENT",
                "Test Applicant", LocalDate.of(2008, 1, 15), "9000000000");
    }

    private int count(String table, Long institutionId) {
        return jdbc.queryForObject(
                "SELECT count(*) FROM " + table + " WHERE institution_id = ?",
                Integer.class, institutionId);
    }

    @Test
    void concurrentDuplicateSubmissionsSaveOnlyOne() throws Exception {
        College college = createCollege();
        CountDownLatch start = new CountDownLatch(1);

        Callable<Boolean> task = () -> {
            start.await();
            try {
                submit(college.id(), college.cycleId(), college.courseId());
                return true;
            } catch (DuplicateApplicationException e) {
                return false;
            }
        };

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> results = List.of(pool.submit(task), pool.submit(task));
            start.countDown();

            int successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) {
                    successes++;
                }
            }

            assertEquals(1, successes);
            assertEquals(1, count("applications", college.id()));
            assertEquals(1, count("applicants", college.id()));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void cannotApplyUsingAnotherInstitutionsCourse() {
        College a = createCollege();
        College b = createCollege();

        assertThrows(DataIntegrityViolationException.class,
                () -> submit(a.id(), a.cycleId(), b.courseId()));

        assertEquals(0, count("applications", a.id()));
        assertEquals(0, count("applications", b.id()));
    }

    @Test
    void sameStudentCanApplyAtTwoInstitutions() {
        College a = createCollege();
        College b = createCollege();

        submit(a.id(), a.cycleId(), a.courseId());
        submit(b.id(), b.cycleId(), b.courseId());

        assertEquals(1, count("applications", a.id()));
        assertEquals(1, count("applications", b.id()));
    }
}
