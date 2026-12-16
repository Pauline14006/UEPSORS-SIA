-- =====================================================================
-- UEP Student Organization Registration System (UEP SORS)
-- Database schema: 9 tables in Third Normal Form (3NF)
--
-- Standard SQL. Runs on MySQL 8.0.16 or later (the first MySQL version that enforces CHECK
-- constraints), on MariaDB 10.2 or later (the MySQL server bundled with XAMPP), and on H2.
-- Date-time columns are DATETIME(6), not TIMESTAMP: XAMPP's MariaDB gives TIMESTAMP columns
-- hidden defaults and auto-update rules, which DATETIME does not have.
--
-- To load it in MySQL Workbench or the XAMPP shell:
--   CREATE DATABASE uep_sors CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   USE uep_sors;   then run this file, then sample-data.sql.
-- Tables are created parents first, so every foreign key points to a table that exists.
-- No ON DELETE rule is given, so the database refuses to delete a row that others still point to.
--
-- Naming: pk_ primary key, fk_<table>_<target> foreign key, uk_ unique, chk_ check rule.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. organizations: the student organizations. Parent of five tables.
-- ---------------------------------------------------------------------
CREATE TABLE organizations (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(255) NOT NULL,
    description  TEXT,
    category     VARCHAR(20)  NOT NULL,
    logo_url     VARCHAR(500),
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6) NOT NULL,
    CONSTRAINT pk_organizations PRIMARY KEY (id),
    CONSTRAINT uk_organizations_name UNIQUE (name),
    CONSTRAINT chk_organizations_category
        CHECK (category IN ('Academic', 'Non-Academic', 'Civic', 'Publication'))
);

-- ---------------------------------------------------------------------
-- 2. users: every account. All accounts except the administrator belong to a
--    student, so the student details are required on them (chk_users_student_details).
--    Age is not stored; it is worked out from birth_date.
--    organization_id: the organization this account may manage (PIO or Editor-in-Chief).
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    full_name        VARCHAR(255) NOT NULL,
    student_id       VARCHAR(20),
    birth_date       DATE,
    program          VARCHAR(150),
    year_level       INTEGER,
    email            VARCHAR(255) NOT NULL,
    password         VARCHAR(255) NOT NULL,           -- bcrypt hash, never the plain password
    role             VARCHAR(20)  NOT NULL,
    is_verified      BOOLEAN      NOT NULL,
    is_demo_account  BOOLEAN      DEFAULT FALSE NOT NULL,
    organization_id  BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_student_id UNIQUE (student_id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('STUDENT', 'ADMIN', 'PIO', 'EDITOR_IN_CHIEF', 'GUEST')),
    CONSTRAINT chk_users_year_level CHECK (year_level BETWEEN 1 AND 6),
    CONSTRAINT chk_users_student_details CHECK (role = 'ADMIN' OR (student_id IS NOT NULL
        AND birth_date IS NOT NULL AND program IS NOT NULL AND year_level IS NOT NULL)),
    CONSTRAINT fk_users_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

-- ---------------------------------------------------------------------
-- 3. organization_officers: who holds which position in which organization (the roster).
--    One row per officer (1NF). A student holds at most one position per organization.
-- ---------------------------------------------------------------------
CREATE TABLE organization_officers (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,
    organization_id  BIGINT       NOT NULL,
    position         VARCHAR(100) NOT NULL,
    date_elected     DATE         NOT NULL,
    created_at       DATETIME(6) NOT NULL,
    CONSTRAINT pk_organization_officers PRIMARY KEY (id),
    CONSTRAINT uk_officers_user_org UNIQUE (user_id, organization_id),
    CONSTRAINT fk_officers_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_officers_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

-- ---------------------------------------------------------------------
-- 4. registration_periods: when each organization accepts applications.
-- ---------------------------------------------------------------------
CREATE TABLE registration_periods (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    organization_id  BIGINT       NOT NULL,
    start_date       DATETIME(6) NOT NULL,
    end_date         DATETIME(6) NOT NULL,
    is_active        BOOLEAN      NOT NULL,
    description      VARCHAR(500),
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6) NOT NULL,
    CONSTRAINT pk_registration_periods PRIMARY KEY (id),
    CONSTRAINT chk_periods_dates CHECK (end_date > start_date),
    CONSTRAINT fk_periods_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

-- ---------------------------------------------------------------------
-- 5. applications: one student's application to one organization.
--    3NF: the student's name, email and program are NOT copied here; they are read
--    from users through user_id. One row per student and organization.
-- ---------------------------------------------------------------------
CREATE TABLE applications (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    user_id              BIGINT       NOT NULL,
    organization_id      BIGINT       NOT NULL,
    contact_number       VARCHAR(20)  NOT NULL,
    reason_for_joining   TEXT         NOT NULL,
    skills               TEXT,
    previous_experience  TEXT,
    facebook_link        VARCHAR(500),
    status               VARCHAR(20)  NOT NULL,
    submitted_at         DATETIME(6) NOT NULL,
    reviewed_at          DATETIME(6),
    reviewed_by          BIGINT,
    review_notes         VARCHAR(500),
    CONSTRAINT pk_applications PRIMARY KEY (id),
    CONSTRAINT uk_applications_user_org UNIQUE (user_id, organization_id),
    CONSTRAINT chk_applications_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN')),
    CONSTRAINT chk_applications_review CHECK (
           (status = 'PENDING' AND reviewed_at IS NULL AND reviewed_by IS NULL)
        OR (status IN ('APPROVED', 'REJECTED') AND reviewed_at IS NOT NULL)
        OR status = 'WITHDRAWN'),
    CONSTRAINT fk_applications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_applications_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_applications_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id)
);

-- ---------------------------------------------------------------------
-- 6. events: activities posted by an organization (organization_id NULL = campus-wide).
-- ---------------------------------------------------------------------
CREATE TABLE events (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    organization_id  BIGINT,
    title            VARCHAR(255) NOT NULL,
    description      TEXT,
    location         VARCHAR(255),
    event_date       DATETIME(6),
    created_at       DATETIME(6) NOT NULL,
    CONSTRAINT pk_events PRIMARY KEY (id),
    CONSTRAINT fk_events_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

-- ---------------------------------------------------------------------
-- 7. articles: news stories (organization_id NULL = campus-wide news).
--    published_at: when the story first came out; source_url: link to the original post.
-- ---------------------------------------------------------------------
CREATE TABLE articles (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    organization_id  BIGINT,
    author_id        BIGINT,
    title            VARCHAR(255) NOT NULL,
    content          TEXT,
    category         VARCHAR(20)  NOT NULL,
    image_url        VARCHAR(500),
    source_url       VARCHAR(500),
    published_at     DATETIME(6) DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6) NOT NULL,
    CONSTRAINT pk_articles PRIMARY KEY (id),
    CONSTRAINT chk_articles_category CHECK (category IN ('News', 'Event', 'Achievement', 'Announcement')),
    CONSTRAINT fk_articles_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_articles_author FOREIGN KEY (author_id) REFERENCES users (id)
);

-- ---------------------------------------------------------------------
-- 8. otp_codes: one-time login and sign-up codes. Linked by email, not by a foreign
--    key, because a sign-up code is sent before the account is verified.
-- ---------------------------------------------------------------------
CREATE TABLE otp_codes (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    email       VARCHAR(255) NOT NULL,
    code        VARCHAR(6)   NOT NULL,
    type        VARCHAR(10)  NOT NULL,
    expires_at  DATETIME(6) NOT NULL,
    is_used     BOOLEAN      NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    CONSTRAINT pk_otp_codes PRIMARY KEY (id),
    CONSTRAINT chk_otp_codes_type CHECK (type IN ('LOGIN', 'REGISTER'))
);

-- ---------------------------------------------------------------------
-- 9. audit_logs: who did what and when (personal data masked in details).
-- ---------------------------------------------------------------------
CREATE TABLE audit_logs (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    event_type     VARCHAR(50)   NOT NULL,
    entity_type    VARCHAR(50)   NOT NULL,
    entity_id      BIGINT,
    actor_user_id  BIGINT,
    details        VARCHAR(1000),
    created_at     DATETIME(6)  NOT NULL,
    CONSTRAINT pk_audit_logs PRIMARY KEY (id),
    CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_user_id) REFERENCES users (id)
);
