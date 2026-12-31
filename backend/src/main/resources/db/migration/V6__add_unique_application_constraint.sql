-- BRD R6: one application per applicant per course (per admission cycle)
ALTER TABLE applications
    ADD CONSTRAINT uq_application_per_course
    UNIQUE (institution_id, cycle_id, applicant_id, course_id);

-- Assumption: same name + DOB + mobile = same applicant
CREATE UNIQUE INDEX uq_applicant_identity
    ON applicants (institution_id, lower(trim(full_name)), date_of_birth, mobile);
