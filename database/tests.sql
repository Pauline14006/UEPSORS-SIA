-- =====================================================================
-- UEP SORS: database test cases (Section 12 of the paper)
-- Run in MySQL Workbench on uep_sors after schema.sql and sample-data.sql.
-- Each test says what it checks and the expected result. Tests that would
-- change data run inside a transaction and end with ROLLBACK.
-- In Workbench, turn on "Continue on SQL Script Error" (Query menu) so the
-- script goes on after the statements that are meant to fail.
-- =====================================================================

USE uep_sors;

-- DB-01. The schema creates all 9 tables. Expected: 9
SELECT COUNT(*) AS tables_created FROM information_schema.tables WHERE table_schema = 'uep_sors' AND table_type = 'BASE TABLE';

-- DB-02. The sample data loads into every table. Expected: 13, 39, 26, 13, 20, 4, 12, 3, 5
SELECT (SELECT COUNT(*) FROM organizations) AS orgs, (SELECT COUNT(*) FROM users) AS users,
       (SELECT COUNT(*) FROM organization_officers) AS officers, (SELECT COUNT(*) FROM registration_periods) AS periods,
       (SELECT COUNT(*) FROM applications) AS apps, (SELECT COUNT(*) FROM events) AS events,
       (SELECT COUNT(*) FROM articles) AS articles, (SELECT COUNT(*) FROM otp_codes) AS otps,
       (SELECT COUNT(*) FROM audit_logs) AS audits;

-- DB-03. A second account with an email already in use. Expected: rejected by uk_users_email
INSERT INTO users (full_name, student_id, birth_date, program, year_level, email, password, role, is_verified, created_at, updated_at)
VALUES ('Copy Student', '259999', '2005-01-01', 'BSIT', 1, 'student2@uep.edu.ph', 'x', 'STUDENT', FALSE, NOW(), NOW());

-- DB-04. A second account with a student ID already in use. Expected: rejected by uk_users_student_id
INSERT INTO users (full_name, student_id, birth_date, program, year_level, email, password, role, is_verified, created_at, updated_at)
VALUES ('Copy Student', '240126', '2005-01-01', 'BSIT', 1, 'copy@uep.edu.ph', 'x', 'STUDENT', FALSE, NOW(), NOW());

-- DB-05. An account with a role that does not exist. Expected: rejected by chk_users_role
INSERT INTO users (full_name, student_id, birth_date, program, year_level, email, password, role, is_verified, created_at, updated_at)
VALUES ('Role Test', '259998', '2005-01-01', 'BSIT', 1, 'role@uep.edu.ph', 'x', 'SUPERUSER', FALSE, NOW(), NOW());

-- DB-06. A student account with no birth date. Expected: rejected by chk_users_student_details
INSERT INTO users (full_name, student_id, program, year_level, email, password, role, is_verified, created_at, updated_at)
VALUES ('No Birthday', '259997', 'BSIT', 1, 'nobday@uep.edu.ph', 'x', 'STUDENT', FALSE, NOW(), NOW());

-- DB-07. An administrator account with no student details. Expected: accepted (1 row), then undone
START TRANSACTION;
INSERT INTO users (full_name, email, password, role, is_verified, created_at, updated_at)
VALUES ('Second Administrator', 'admin2@uep.edu.ph', 'x', 'ADMIN', TRUE, NOW(), NOW());
SELECT full_name, student_id, role FROM users WHERE email = 'admin2@uep.edu.ph';
ROLLBACK;

-- DB-08. A year level outside 1 to 6. Expected: rejected by chk_users_year_level
UPDATE users SET year_level = 7 WHERE student_id = '250101';

-- DB-09. An organization category outside the four allowed. Expected: rejected by chk_organizations_category
INSERT INTO organizations (name, category, created_at, updated_at) VALUES ('UEP Chess Club', 'Sports', NOW(), NOW());

-- DB-10. A second organization with the same name. Expected: rejected by uk_organizations_name
INSERT INTO organizations (name, category, created_at, updated_at) VALUES ('Balangaw', 'Non-Academic', NOW(), NOW());

-- DB-11. A registration period that ends before it starts. Expected: rejected by chk_periods_dates
INSERT INTO registration_periods (organization_id, start_date, end_date, is_active, created_at, updated_at)
VALUES (1, '2027-01-31 00:00:00', '2027-01-01 00:00:00', TRUE, NOW(), NOW());

-- DB-12. An application for an organization that does not exist. Expected: rejected by fk_applications_organization
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
VALUES (2, 9999, '09171234567', 'Test', 'PENDING', NOW());

-- DB-13. A second application from the same student to the same organization. Expected: rejected by uk_applications_user_org
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
VALUES (3, 1, '09171234567', 'Applying twice', 'PENDING', NOW());

-- DB-14. An application status that does not exist. Expected: rejected by chk_applications_status
UPDATE applications SET status = 'ACCEPTED' WHERE id = 1;

-- DB-15. Approving an application without a review time. Expected: rejected by chk_applications_review
UPDATE applications SET status = 'APPROVED' WHERE id = 1;

-- DB-16. The same student listed twice as an officer of one organization. Expected: rejected by uk_officers_user_org
INSERT INTO organization_officers (user_id, organization_id, position, date_elected, created_at)
VALUES (5, 1, 'Secretary', '2026-07-15', NOW());

-- DB-17. An article category outside the four allowed. Expected: rejected by chk_articles_category
INSERT INTO articles (organization_id, author_id, title, category, created_at, updated_at)
VALUES (13, 4, 'Test', 'Opinion', NOW(), NOW());

-- DB-18. A one-time code of an unknown type. Expected: rejected by chk_otp_codes_type
INSERT INTO otp_codes (email, code, type, expires_at, is_used, created_at)
VALUES ('student@uep.edu.ph', '123456', 'RESET', NOW(), FALSE, NOW());

-- DB-19. Deleting an organization that still has applications. Expected: refused by fk_applications_organization
DELETE FROM organizations WHERE id = 1;

-- DB-20. Deleting a user who still has applications. Expected: refused by fk_applications_user
DELETE FROM users WHERE id = 3;

-- DB-21. A valid application with review, then read back through the joins. Expected: accepted, names come from users and organizations
START TRANSACTION;
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at, reviewed_at, reviewed_by, review_notes)
VALUES (2, 4, '09181112222', 'I want to help.', 'APPROVED', '2026-12-15 09:00:00', '2026-12-16 14:00:00', 6, 'Welcome!');
SELECT u.full_name AS student, o.name AS organization, a.status, r.full_name AS reviewed_by
FROM applications a JOIN users u ON u.id = a.user_id JOIN organizations o ON o.id = a.organization_id
JOIN users r ON r.id = a.reviewed_by WHERE a.user_id = 2;
ROLLBACK;

-- DB-22. Nothing above changed the data. Expected: still 20 applications and 39 users
SELECT (SELECT COUNT(*) FROM applications) AS applications, (SELECT COUNT(*) FROM users) AS users;
