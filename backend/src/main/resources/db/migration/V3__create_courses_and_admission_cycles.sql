CREATE TABLE courses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_courses_institution
        FOREIGN KEY (institution_id) REFERENCES institutions(id),

    CONSTRAINT uq_courses_institution_code
        UNIQUE (institution_id, code),

    CONSTRAINT uq_courses_institution_id
        UNIQUE (institution_id, id)
);

CREATE TABLE admission_cycles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cycles_institution
        FOREIGN KEY (institution_id) REFERENCES institutions(id),

    CONSTRAINT uq_cycles_institution_name
        UNIQUE (institution_id, name),

    CONSTRAINT uq_cycles_institution_id
        UNIQUE (institution_id, id),

    CONSTRAINT chk_cycle_dates
        CHECK (end_date >= start_date)
);