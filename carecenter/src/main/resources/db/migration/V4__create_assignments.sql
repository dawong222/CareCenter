CREATE TABLE assignments (
    id                  BIGSERIAL       PRIMARY KEY,
    caregiver_id        BIGINT          NOT NULL REFERENCES caregivers(id),
    mother_id           BIGINT          NOT NULL REFERENCES mothers(id),
    start_date          DATE            NOT NULL,
    end_date            DATE            NOT NULL,
    default_start_time  TIME            NOT NULL,
    default_end_time    TIME            NOT NULL,
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_min_days CHECK (end_date - start_date + 1 >= 5),
    CONSTRAINT chk_time_order CHECK (default_end_time > default_start_time)
);
