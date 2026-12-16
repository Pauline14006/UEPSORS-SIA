-- =====================================================================
-- UEP SORS: practice queries for the defense (run in MySQL Workbench)
-- Database: uep_sors on XAMPP's MySQL server (MariaDB 10.4), loaded with
-- schema.sql and then sample-data.sql.
-- Each query says who runs it, what it shows, and the expected result on a
-- freshly loaded database. The numbers match Section 11 of the paper.
-- Queries E4 to E6 change data inside a transaction and end with ROLLBACK,
-- so the database is the same after they run.
-- =====================================================================

USE uep_sors;

-- ---------- Ashlly: simple SELECTs ----------
-- A1. Every organization and its category, A to Z (13 rows)
SELECT name, category FROM organizations ORDER BY name;

-- A2. Upcoming events, soonest first (4 rows)
SELECT title, location, event_date FROM events ORDER BY event_date;

-- ---------- Pauline: counts and reports ----------
-- P1. Applications per organization, most first (JOIN + GROUP BY; 6 rows, Balangaw first with 5)
SELECT o.name AS organization, COUNT(a.id) AS applications
FROM organizations o JOIN applications a ON a.organization_id = o.id
GROUP BY o.name ORDER BY applications DESC, o.name;

-- P2. Applications per status (4 rows: 7 pending, 6 approved, 4 rejected, 3 withdrawn)
SELECT status, COUNT(*) AS applications FROM applications GROUP BY status ORDER BY applications DESC, status;

-- P3. Students who applied to more than one organization (HAVING; 8 rows)
SELECT u.full_name, COUNT(*) AS applications
FROM applications a JOIN users u ON u.id = a.user_id
GROUP BY u.full_name HAVING COUNT(*) > 1 ORDER BY u.full_name;

-- P4. Organizations with no applications yet (LEFT JOIN ... IS NULL; 7 rows)
SELECT o.name FROM organizations o LEFT JOIN applications a ON a.organization_id = o.id
WHERE a.id IS NULL ORDER BY o.name;

-- ---------- Princess: security and audit ----------
-- S1. Accounts per role (4 rows: 25 students, 12 PIOs, 1 Editor-in-Chief, 1 administrator)
SELECT role, COUNT(*) AS accounts FROM users GROUP BY role ORDER BY accounts DESC, role;

-- S2. Passwords are stored only as bcrypt hashes (every one starts with $2a$ and is 60 characters long)
SELECT email, LEFT(password, 7) AS hash_start, LENGTH(password) AS hash_length
FROM users WHERE role = 'ADMIN' OR email = 'student2@uep.edu.ph';

-- S3. Each organization's officer account (the roster joined to users; 13 rows)
SELECT o.name AS organization, oo.position, u.full_name
FROM organization_officers oo
JOIN users u ON u.id = oo.user_id
JOIN organizations o ON o.id = oo.organization_id
WHERE oo.position IN ('PIO', 'Editor-in-Chief') ORDER BY o.name;

-- S4. The latest audit log entries, newest first (5 rows)
SELECT event_type, entity_type, entity_id, details, created_at FROM audit_logs ORDER BY created_at DESC LIMIT 5;

-- ---------- Mariel: joins and the rules that reject bad data ----------
-- M1. The newest applications with student and organization names (3-table JOIN; 3NF: names come from users)
SELECT u.full_name AS student, u.program, o.name AS organization, a.status, a.submitted_at
FROM applications a
JOIN users u ON u.id = a.user_id
JOIN organizations o ON o.id = a.organization_id
ORDER BY a.submitted_at DESC, a.id LIMIT 5;

-- M2. Age is not stored; it is worked out from birth_date (10 rows)
SELECT full_name, birth_date, TIMESTAMPDIFF(YEAR, birth_date, CURDATE()) AS age
FROM users WHERE student_id LIKE '2501%' ORDER BY birth_date;

-- M3. FOREIGN KEY: an application to an organization that does not exist is rejected (fk_applications_organization)
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
VALUES (2, 9999, '09171234567', 'Testing the foreign key', 'PENDING', CURRENT_TIMESTAMP);

-- M4. UNIQUE: a second application from the same student to the same organization is rejected (uk_applications_user_org)
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
SELECT user_id, organization_id, '09171234567', 'Applying twice', 'PENDING', CURRENT_TIMESTAMP
FROM applications WHERE status = 'PENDING' ORDER BY id LIMIT 1;

-- M5. CHECK: year level 9 is rejected (chk_users_year_level); so is an approved application with no review time (chk_applications_review)
UPDATE users SET year_level = 9 WHERE email = 'student2@uep.edu.ph';
UPDATE applications SET status = 'APPROVED' WHERE status = 'PENDING';

-- ---------- Extras (any member): subquery, view, and changes that succeed ----------
-- E1. Organizations accepting applications right now (an active period that has started and not ended; 11 rows)
SELECT o.name, o.category, rp.end_date AS closes_on
FROM organizations o JOIN registration_periods rp ON rp.organization_id = o.id
WHERE rp.is_active = TRUE AND CURRENT_TIMESTAMP BETWEEN rp.start_date AND rp.end_date
ORDER BY o.name;

-- E2. Subquery: students who are already members of an organization (an APPROVED application; 6 rows)
SELECT student_id, full_name, program FROM users
WHERE id IN (SELECT user_id FROM applications WHERE status = 'APPROVED')
ORDER BY full_name;

-- E3. VIEW: the application list a PIO sees, with names read through the foreign keys (7 pending rows)
CREATE OR REPLACE VIEW v_application_details AS
SELECT a.id AS application_id, u.student_id, u.full_name AS student, u.program, u.year_level,
       o.name AS organization, a.status, a.submitted_at, r.full_name AS reviewed_by, a.review_notes
FROM applications a
JOIN users u ON u.id = a.user_id
JOIN organizations o ON o.id = a.organization_id
LEFT JOIN users r ON r.id = a.reviewed_by;

SELECT application_id, student, organization, submitted_at FROM v_application_details
WHERE status = 'PENDING' ORDER BY submitted_at;

-- E4. INSERT that succeeds: Test Student applies to Red Cross Youth (registration open) (1 row added, then undone)
START TRANSACTION;
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, skills, status, submitted_at)
VALUES (2, 4, '09181112222', 'I want to help in disaster response.', 'First aid', 'PENDING', CURRENT_TIMESTAMP);
SELECT a.id, u.full_name, o.name AS organization, a.status
FROM applications a JOIN users u ON u.id = a.user_id JOIN organizations o ON o.id = a.organization_id
WHERE a.user_id = 2;
ROLLBACK;

-- E5. UPDATE that succeeds: Balangaw's PIO approves application 1 with a review time and notes (1 row changed, then undone)
START TRANSACTION;
UPDATE applications
SET status = 'APPROVED', reviewed_at = CURRENT_TIMESTAMP, reviewed_by = 5, review_notes = 'Welcome to Balangaw!'
WHERE id = 1 AND status = 'PENDING';
SELECT application_id, student, organization, status, reviewed_by, review_notes FROM v_application_details WHERE application_id = 1;
ROLLBACK;

-- E6. DELETE: used one-time codes can be deleted (2 rows), but an organization that still has applications cannot (fk_applications_organization)
START TRANSACTION;
DELETE FROM otp_codes WHERE is_used = TRUE;
SELECT id, email, type, is_used FROM otp_codes;
ROLLBACK;
DELETE FROM organizations WHERE name = 'Balangaw';
