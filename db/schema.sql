-- Script tạo bảng cho PostgreSQL (tương đương những gì Hibernate ddl-auto=update tự tạo)
-- Chạy:  psql -U postgres -d job_db -f db/schema.sql

CREATE TABLE IF NOT EXISTS company (
    id           BIGSERIAL PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    address      VARCHAR(255) NOT NULL,
    website      VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS job (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255)     NOT NULL,
    description  VARCHAR(255)     NOT NULL,
    minimum_wage DOUBLE PRECISION NOT NULL,
    maximum_wage DOUBLE PRECISION NOT NULL,
    address      VARCHAR(255)     NOT NULL,
    job_status   VARCHAR(255)     NOT NULL CHECK (job_status IN ('OPEN', 'CLOSED')),
    company_id   BIGINT REFERENCES company (id)
);

CREATE TABLE IF NOT EXISTS application (
    id        BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email     VARCHAR(255) NOT NULL,
    cv_link   VARCHAR(255) NOT NULL,
    post_time TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS job_application (
    id             BIGSERIAL PRIMARY KEY,
    job_id         BIGINT REFERENCES job (id),
    application_id BIGINT REFERENCES application (id)
);

CREATE INDEX IF NOT EXISTS idx_job_status ON job (job_status);
CREATE INDEX IF NOT EXISTS idx_job_application_job ON job_application (job_id);
