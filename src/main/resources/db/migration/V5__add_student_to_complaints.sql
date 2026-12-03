ALTER TABLE complaints
    ADD COLUMN department_id BIGINT NOT NULL;

ALTER TABLE complaints
    ADD CONSTRAINT fk_complaints_department
        FOREIGN KEY (department_id)
            REFERENCES departments(id);