CREATE TABLE care_records (
    id          BIGSERIAL PRIMARY KEY,
    assignment_id BIGINT NOT NULL REFERENCES assignments(id),
    record_type VARCHAR(20) NOT NULL,
    recorded_at TIMESTAMP NOT NULL,
    amount_ml   INTEGER,
    diaper_type VARCHAR(10),
    memo        VARCHAR(500),
    created_at  TIMESTAMP NOT NULL,
    CONSTRAINT chk_feeding_no_diaper CHECK (record_type <> 'FEEDING' OR diaper_type IS NULL),
    CONSTRAINT chk_diaper_no_amount  CHECK (record_type <> 'DIAPER'  OR amount_ml IS NULL),
    CONSTRAINT chk_diaper_type_required CHECK (record_type <> 'DIAPER' OR diaper_type IS NOT NULL)
);
