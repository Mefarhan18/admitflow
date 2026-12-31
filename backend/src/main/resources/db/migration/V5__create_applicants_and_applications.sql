CREATE TABLE applicants (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    date_of_birth DATE NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_applicants_institution
        FOREIGN KEY (institution_id) REFERENCES institutions(id),
    CONSTRAINT uq_applicants_institution_id
        UNIQUE (institution_id, id)
);

CREATE TABLE applications (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT NOT NULL,
    cycle_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    quota VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_applications_applicant
        FOREIGN KEY (institution_id, applicant_id) REFERENCES applicants(institution_id, id),
    CONSTRAINT fk_applications_course
        FOREIGN KEY (institution_id, course_id) REFERENCES courses(institution_id, id),
    CONSTRAINT fk_applications_cycle
        FOREIGN KEY (institution_id, cycle_id) REFERENCES admission_cycles(institution_id, id)
);
