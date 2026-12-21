CREATE TABLE caregivers (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(50)  NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    address    VARCHAR(200),
    status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    hire_date  DATE         NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);
