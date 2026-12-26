CREATE TABLE staff_roles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_institution
        FOREIGN KEY (institution_id) REFERENCES institutions(id),

    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES staff_roles(id),

    CONSTRAINT uq_users_institution_email
        UNIQUE (institution_id, email)
);

INSERT INTO staff_roles (name, description)
VALUES
    ('ADMIN', 'Institution administrator'),
    ('ADMISSION_OFFICER', 'Manages student admissions'),
    ('DOCUMENT_VERIFIER', 'Verifies applicant documents');

CREATE INDEX idx_users_institution_id
    ON users(institution_id);