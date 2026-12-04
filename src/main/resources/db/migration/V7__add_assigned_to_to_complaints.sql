ALTER TABLE complaints
    ADD COLUMN assigned_to BIGINT NULL;

ALTER TABLE complaints
    ADD CONSTRAINT fk_complaints_assigned_to
        FOREIGN KEY (assigned_to)
            REFERENCES users(id);
