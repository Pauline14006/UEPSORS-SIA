-- =====================================================================
-- UEP SORS: practice queries for the defense (run in the H2 console)
-- Each query says who runs it, what it shows, and the expected result on a
-- freshly reset database. Dates shift with the day the database was reset.
-- =====================================================================

-- ---------- Ashlly: simple SELECTs ----------
-- A1. Every organization and its category, A to Z (13 rows)
SELECT name, category FROM organizations ORDER BY name;

-- A2. Upcoming events, soonest first (4 rows)
SELECT title, location, event_date FROM events ORDER BY event_date;

-- ---------- Pauline: counts and reports ----------
-- P1. Applications per organization, most first (JOIN + GROUP BY)
SELECT o.name AS organization, COUNT(a.id) AS applications
FROM organizations o JOIN applications a ON a.organization_id = o.id
GROUP BY o.name ORDER BY applications DESC, o.name;

-- P2. Applications per status
SELECT status, COUNT(*) AS applications FROM applications GROUP BY status ORDER BY applications DESC;

-- P3. Students who applied to more than one organization (HAVING)
SELECT u.full_name, COUNT(*) AS applications
FROM applications a JOIN users u ON u.id = a.user_id
GROUP BY u.full_name HAVING COUNT(*) > 1 ORDER BY u.full_name;

-- P4. Organizations with no applications yet (LEFT JOIN ... IS NULL)
SELECT o.name FROM organizations o LEFT JOIN applications a ON a.organization_id = o.id
WHERE a.id IS NULL ORDER BY o.name;

-- ---------- Princess: security and audit ----------
-- S1. Accounts per role
SELECT role, COUNT(*) AS accounts FROM users GROUP BY role ORDER BY accounts DESC;

-- S2. Passwords are stored only as bcrypt hashes (every one starts with $2a$)
SELECT email, LEFT(password, 7) AS hash_start, LENGTH(password) AS hash_length
FROM users WHERE role = 'ADMIN' OR email = 'student2@uep.edu.ph';

-- S3. Each organization's officer account (the roster joined to users)
SELECT o.name AS organization, oo.position, u.full_name
FROM organization_officers oo
JOIN users u ON u.id = oo.user_id
JOIN organizations o ON o.id = oo.organization_id
WHERE oo.position IN ('PIO', 'Editor-in-Chief') ORDER BY o.name;

-- S4. The latest audit log entries (empty on a fresh database; after the live demo approval it shows APPLICATION_APPROVED)
SELECT event_type, entity_type, entity_id, details, created_at FROM audit_logs ORDER BY created_at DESC LIMIT 5;

-- ---------- Mariel: joins and the rules that reject bad data ----------
-- M1. The newest applications with student and organization names (3-table JOIN; 3NF: names come from users)
SELECT u.full_name AS student, u.program, o.name AS organization, a.status, a.submitted_at
FROM applications a
JOIN users u ON u.id = a.user_id
JOIN organizations o ON o.id = a.organization_id
ORDER BY a.submitted_at DESC LIMIT 5;

-- M2. Age is not stored; it is worked out from birth_date
SELECT full_name, birth_date, FLOOR(DATEDIFF('DAY', birth_date, CURRENT_DATE) / 365.25) AS age
FROM users WHERE student_id LIKE '2501%' ORDER BY birth_date;

-- M3. FOREIGN KEY: an application to an organization that does not exist is rejected (fk_applications_organization)
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
VALUES (1, 9999, '09171234567', 'Testing the foreign key', 'PENDING', CURRENT_TIMESTAMP);

-- M4. UNIQUE: a second application from the same student to the same organization is rejected (uk_applications_user_org)
INSERT INTO applications (user_id, organization_id, contact_number, reason_for_joining, status, submitted_at)
SELECT user_id, organization_id, '09171234567', 'Applying twice', 'PENDING', CURRENT_TIMESTAMP
FROM applications WHERE status = 'PENDING' LIMIT 1;

-- M5. CHECK: year level 9 is rejected (chk_users_year_level); so is an approved application with no review time (chk_applications_review)
UPDATE users SET year_level = 9 WHERE email = 'student2@uep.edu.ph';
UPDATE applications SET status = 'APPROVED' WHERE status = 'PENDING';
