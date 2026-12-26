package com.admitflow.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CourseTenantIsolationTest {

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
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long institutionA;
    private Long institutionB;
    private Long courseA;
    private Long courseB;

    private String usernameA;
    private String usernameB;
    private String password;

    @BeforeEach
    void setupTestData() {

        String suffix = UUID.randomUUID().toString();

        String codeA = "A-" + suffix;
        String codeB = "B-" + suffix;

        password = UUID.randomUUID().toString();

        String hash = passwordEncoder.encode(password);
        String email = "staff@example.test";

        // Create two fictional institutions
        institutionA = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) " +
                "VALUES (?, ?) RETURNING id",
                Long.class, "Test College A", codeA);

        institutionB = jdbc.queryForObject(
                "INSERT INTO institutions (name, code) " +
                "VALUES (?, ?) RETURNING id",
                Long.class, "Test College B", codeB);

        // Retrieve the ADMIN role from Flyway seed data
        Long roleId = jdbc.queryForObject(
                "SELECT id FROM staff_roles WHERE name = 'ADMIN'",
                Long.class);

        // Create one staff account for each institution
        jdbc.update(
                "INSERT INTO users " +
                "(institution_id, role_id, full_name, email, password_hash) " +
                "VALUES (?, ?, ?, ?, ?)",
                institutionA, roleId, "Staff A", email, hash);

        jdbc.update(
                "INSERT INTO users " +
                "(institution_id, role_id, full_name, email, password_hash) " +
                "VALUES (?, ?, ?, ?, ?)",
                institutionB, roleId, "Staff B", email, hash);

        usernameA = codeA + "|" + email;
        usernameB = codeB + "|" + email;

        // Create one course for each institution
        courseA = jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) " +
                "VALUES (?, ?, ?) RETURNING id",
                Long.class, institutionA, "B.Sc Nursing", "BSC");

        courseB = jdbc.queryForObject(
                "INSERT INTO courses (institution_id, name, code) " +
                "VALUES (?, ?, ?) RETURNING id",
                Long.class, institutionB, "GNM Nursing", "GNM");
    }

    @Test
    void staffCanAccessOwnCourse() throws Exception {

        mockMvc.perform(get("/api/v1/courses/" + courseA)
                        .with(httpBasic(usernameA, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseA.intValue()));

        mockMvc.perform(get("/api/v1/courses/" + courseB)
                        .with(httpBasic(usernameB, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseB.intValue()));
    }

    @Test
    void crossInstitutionAccessReturns404() throws Exception {

        mockMvc.perform(get("/api/v1/courses/" + courseB)
                        .with(httpBasic(usernameA, password)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/courses/" + courseA)
                        .with(httpBasic(usernameB, password)))
                .andExpect(status().isNotFound());
    }

    @Test
    void institutionAOnlySeesOwnCourses() throws Exception {

        mockMvc.perform(get("/api/v1/courses")
                        .with(httpBasic(usernameA, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId")
                        .value(institutionA.intValue()));
    }

    @Test
    void institutionBOnlySeesOwnCourses() throws Exception {

        mockMvc.perform(get("/api/v1/courses")
                        .with(httpBasic(usernameB, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId")
                        .value(institutionB.intValue()));
    }

    @Test
    void nonexistentCourseReturns404() throws Exception {

        mockMvc.perform(get("/api/v1/courses/" + Long.MAX_VALUE)
                        .with(httpBasic(usernameA, password)))
                .andExpect(status().isNotFound());
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {

        mockMvc.perform(get("/api/v1/courses"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidPasswordReturns401() throws Exception {

        mockMvc.perform(get("/api/v1/courses")
                        .with(httpBasic(usernameA, "incorrect-password")))
                .andExpect(status().isUnauthorized());
    }
}