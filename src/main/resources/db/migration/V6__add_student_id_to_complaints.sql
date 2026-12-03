ALTER TABLE complaints
    ADD COLUMN student_id BIGINT NOT NULL;

ALTER TABLE complaints
    ADD CONSTRAINT fk_complaints_student
        FOREIGN KEY (student_id)
            REFERENCES users(id);