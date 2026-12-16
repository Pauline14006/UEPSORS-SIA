-- =====================================================================
-- UEP SORS: sample data for the 9-table schema (run schema.sql first)
--
-- The same demo data the web system inserts on first start (DataInitializer.java),
-- with fixed dates around the reference day 15 December 2026:
--   13 organizations, 39 user accounts, 26 officer records, 13 registration periods,
--   20 applications in every status, 4 events, 12 news articles,
--   plus sample one-time codes and audit log rows that the system writes while in use.
-- Passwords are bcrypt hashes: Admin@1234, Student@1234, Editor@1234 and Pio@12345.
-- Rows are inserted parents first, with explicit ids, so every foreign key already exists.
-- =====================================================================

SET NAMES utf8mb4;

-- 1. organizations
INSERT INTO organizations (id, name, description, category, logo_url, created_at, updated_at) VALUES
  (1, 'Balangaw', 'UEP Main’s first recognized LGBTQIA+ student organization.', 'Non-Academic', 'imgs/balangaw.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (2, 'University Performing Arts Organization (UPAO)', 'Promotes arts and culture through theater, dance and music.', 'Non-Academic', 'imgs/upao.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (3, 'Campus Ministry Organization (CMO)', 'Faith-based student organization.', 'Non-Academic', 'imgs/cmo.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (4, 'Red Cross Youth', 'Humanitarian and civic service organization.', 'Civic', 'imgs/redcross.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (5, 'Eagle Scout Organization of Northern Samar (ESANAS)', 'Scouting and leadership organization.', 'Civic', 'imgs/esans.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (6, 'Bayanihan Youth For Peace', 'Peace advocacy organization.', 'Civic', 'imgs/bayanihan.png', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (7, 'Upsilon Phi Sigma', 'Academic fraternity.', 'Academic', 'imgs/upsilon.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (8, 'CFC-Youth for Christ', 'Christian youth organization.', 'Civic', 'imgs/cfc.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (9, 'Leyte Samar Student Organization (LEYSAM)', 'Regional student organization.', 'Non-Academic', 'imgs/leysam.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (10, 'Sinag ng Hilaga', 'Cultural organization.', 'Non-Academic', 'imgs/sanag.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (11, 'Kappa Nu Gamma', 'Academic sorority.', 'Academic', 'imgs/kappa.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (12, 'Physical Education Student Association (PESA)', 'PE student organization.', 'Academic', 'imgs/pesa.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (13, 'The Pillar', 'The official student publication of UEP Main.', 'Publication', 'imgs/pillar.jpg', '2026-12-15 09:00:00', '2026-12-15 09:00:00');

-- 2. users (organization_id: the organization a PIO or Editor-in-Chief manages)
INSERT INTO users (id, full_name, student_id, birth_date, program, year_level, email, password, role, is_verified, is_demo_account, organization_id, created_at, updated_at) VALUES
  (1, 'System Administrator', NULL, NULL, NULL, NULL, 'admin@uep.edu.ph', '$2a$10$494CfaDTlyUcyBTL5TwoKe/NktF7UEQzcYCiZqoagKjrzEk6xyNaq', 'ADMIN', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (2, 'Test Student', '240123', '2004-10-26', 'Bachelor of Science in Information Technology', 3, 'student@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, FALSE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (3, 'Ana Dimaculangan', '240126', '2004-03-23', 'Bachelor of Science in Information Technology', 3, 'student2@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (4, 'Juan Dela Cruz', '240127', '2004-07-23', 'Bachelor of Science in Development Communication', 3, 'editorinchief@uep.edu.ph', '$2a$10$9mO4PSFplG6.qXq9c0L/vuh4I56D6K1hcyhI8/crSyArUZ06ZRs5G', 'EDITOR_IN_CHIEF', TRUE, TRUE, 13, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (5, 'Maria Santos', '240124', '2004-07-19', 'Bachelor of Science in Information Technology', 3, 'pio@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, FALSE, 1, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (6, 'Mark Lopez', '240125', '2004-04-16', 'Bachelor of Science in Information Technology', 3, 'pio.redcross@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 4, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (7, 'Bea Flores', '240128', '2004-04-20', 'Bachelor of Science in Information Technology', 3, 'pio.upao@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 2, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (8, 'Joshua Garcia', '240129', '2004-04-20', 'Bachelor of Science in Information Technology', 3, 'pio.cmo@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 3, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (9, 'Kyla Ramirez', '240130', '2004-04-16', 'Bachelor of Science in Information Technology', 3, 'pio.esanas@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 5, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (10, 'Miguel Navarro', '240131', '2004-03-19', 'Bachelor of Science in Information Technology', 3, 'pio.bayanihan@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 6, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (11, 'Rafael Lim', '240132', '2004-08-20', 'Bachelor of Science in Information Technology', 3, 'pio.upsilon@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 7, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (12, 'Daniel Santiago', '240133', '2004-08-08', 'Bachelor of Science in Information Technology', 3, 'pio.cfc@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 8, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (13, 'Camille Ocampo', '240134', '2004-05-25', 'Bachelor of Science in Information Technology', 3, 'pio.leysam@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 9, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (14, 'Andrea Salazar', '240135', '2004-06-02', 'Bachelor of Science in Information Technology', 3, 'pio.sinag@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 10, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (15, 'Bianca Rivera', '240136', '2004-10-06', 'Bachelor of Science in Information Technology', 3, 'pio.kappa@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 11, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (16, 'Jerome Pascual', '240137', '2004-04-12', 'Bachelor of Science in Information Technology', 3, 'pio.pesa@uep.edu.ph', '$2a$10$aTuIVdto67zDePs3vMVTUeXQ.u8MZRkmBH.FXUCL9Z0t9Ge3H0Lpe', 'PIO', TRUE, TRUE, 12, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (17, 'Ana Reyes', '230001', '2004-09-09', 'Bachelor of Science in Information Technology', 3, 'ana.reyes@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (18, 'Carlo Mendoza', '230002', '2004-06-26', 'Bachelor of Science in Information Technology', 3, 'carlo.mendoza@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (19, 'Rose Bautista', '230003', '2004-11-15', 'Bachelor of Science in Information Technology', 3, 'rose.bautista@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (20, 'Jose Ramos', '230004', '2004-08-28', 'Bachelor of Science in Information Technology', 3, 'jose.ramos@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (21, 'Liza Cruz', '230005', '2004-09-25', 'Bachelor of Science in Information Technology', 3, 'liza.cruz@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (22, 'Ryan Tan', '230006', '2004-08-12', 'Bachelor of Science in Information Technology', 3, 'ryan.tan@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (23, 'Grace Villanueva', '230007', '2004-06-22', 'Bachelor of Science in Information Technology', 3, 'grace.villanueva@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (24, 'Paolo Mercado', '230008', '2004-05-17', 'Bachelor of Science in Information Technology', 3, 'paolo.mercado@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (25, 'Nina Castillo', '230009', '2004-06-26', 'Bachelor of Science in Information Technology', 3, 'nina.castillo@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (26, 'Sophia dela Rosa', '230010', '2004-12-12', 'Bachelor of Science in Information Technology', 3, 'sophia.dela.rosa@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (27, 'Marco Aquino', '230011', '2004-06-18', 'Bachelor of Science in Information Technology', 3, 'marco.aquino@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (28, 'Kim Bernardo', '230012', '2004-05-01', 'Bachelor of Science in Information Technology', 3, 'kim.bernardo@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (29, 'Ella Fernandez', '230013', '2004-12-16', 'Bachelor of Science in Information Technology', 3, 'ella.fernandez@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (30, 'Angelica Bautista', '250101', '2006-02-14', 'Bachelor of Science in Nursing', 2, 'angelica.bautista@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (31, 'Christian Dela Paz', '250102', '2005-07-03', 'Bachelor of Science in Information Technology', 3, 'christian.dela.paz@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (32, 'Jasmine Villareal', '250103', '2007-05-21', 'Bachelor of Science in Development Communication', 1, 'jasmine.villareal@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (33, 'Mark Anthony Sabado', '250104', '2004-11-09', 'Bachelor of Science in Civil Engineering', 4, 'mark.anthony.sabado@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (34, 'Rhea Mae Lagrimas', '250105', '2006-01-30', 'Bachelor of Science in Accountancy', 2, 'rhea.mae.lagrimas@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (35, 'John Carlo Abenoja', '250106', '2005-09-12', 'Bachelor of Science in Criminology', 3, 'john.carlo.abenoja@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (36, 'Kristine Joy Pacheco', '250107', '2007-03-08', 'Bachelor of Secondary Education major in English', 1, 'kristine.joy.pacheco@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (37, 'Nathaniel Ebuen', '250108', '2006-08-25', 'Bachelor of Science in Biology', 2, 'nathaniel.ebuen@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (38, 'Shaira Mae Tan', '250109', '2004-04-17', 'Bachelor of Elementary Education', 4, 'shaira.mae.tan@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (39, 'Vincent Lagdameo', '250110', '2005-12-02', 'Bachelor of Secondary Education major in Mathematics', 3, 'vincent.lagdameo@uep.edu.ph', '$2a$10$c7SE/pMdCItMHUaKsrHuW.UbMl.2VKvl.7XJvbnxWCyJQBrcVU2b2', 'STUDENT', TRUE, TRUE, NULL, '2026-12-15 09:00:00', '2026-12-15 09:00:00');

-- 3. organization_officers (one officer account per organization, plus presidents and a vice president)
INSERT INTO organization_officers (id, user_id, organization_id, position, date_elected, created_at) VALUES
  (1, 5, 1, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (2, 28, 1, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (3, 7, 2, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (4, 17, 2, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (5, 18, 2, 'Vice President', '2026-07-15', '2026-12-15 09:00:00'),
  (6, 8, 3, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (7, 19, 3, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (8, 6, 4, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (9, 29, 4, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (10, 9, 5, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (11, 20, 5, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (12, 10, 6, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (13, 21, 6, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (14, 11, 7, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (15, 22, 7, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (16, 12, 8, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (17, 23, 8, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (18, 13, 9, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (19, 24, 9, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (20, 14, 10, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (21, 25, 10, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (22, 15, 11, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (23, 26, 11, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (24, 16, 12, 'PIO', '2026-07-15', '2026-12-15 09:00:00'),
  (25, 27, 12, 'President', '2026-07-15', '2026-12-15 09:00:00'),
  (26, 4, 13, 'Editor-in-Chief', '2026-07-15', '2026-12-15 09:00:00');

-- 4. registration_periods (Kappa Nu Gamma closed, PESA opens soon, all others open)
INSERT INTO registration_periods (id, organization_id, start_date, end_date, is_active, description, created_at, updated_at) VALUES
  (1, 1, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (2, 2, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (3, 3, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (4, 4, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (5, 5, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (6, 6, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (7, 7, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (8, 8, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (9, 9, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (10, 10, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (11, 11, '2026-10-16 09:00:00', '2026-12-05 09:00:00', TRUE, 'Recruitment closed', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (12, 12, '2026-12-29 09:00:00', '2027-01-29 09:00:00', TRUE, 'Recruitment opens soon', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (13, 13, '2026-11-15 09:00:00', '2027-02-13 09:00:00', TRUE, 'Semester recruitment', '2026-12-15 09:00:00', '2026-12-15 09:00:00');

-- 5. applications (approved and rejected ones were reviewed two days after submission by the organization's officer account)
INSERT INTO applications (id, user_id, organization_id, contact_number, reason_for_joining, skills, previous_experience, facebook_link, status, submitted_at, reviewed_at, reviewed_by, review_notes) VALUES
  (1, 3, 1, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-12 09:00:00', NULL, NULL, NULL),
  (2, 3, 2, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-11-25 09:00:00', '2026-11-27 14:00:00', 7, 'Welcome to UPAO!'),
  (3, 3, 4, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'REJECTED', '2026-11-27 09:00:00', '2026-11-29 14:00:00', 6, 'Slots for this semester are full.'),
  (4, 30, 1, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-13 09:00:00', NULL, NULL, NULL),
  (5, 30, 4, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-11-30 09:00:00', '2026-12-02 14:00:00', 6, 'Welcome to Red Cross Youth!'),
  (6, 31, 13, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-11 09:00:00', NULL, NULL, NULL),
  (7, 31, 2, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'REJECTED', '2026-12-03 09:00:00', '2026-12-05 14:00:00', 7, 'Please attend the audition first.'),
  (8, 32, 13, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-12-01 09:00:00', '2026-12-03 14:00:00', 4, 'Welcome to The Pillar!'),
  (9, 32, 1, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'WITHDRAWN', '2026-12-05 09:00:00', NULL, NULL, NULL),
  (10, 33, 4, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-14 09:00:00', NULL, NULL, NULL),
  (11, 34, 8, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-11-29 09:00:00', '2026-12-01 14:00:00', 12, 'Welcome to CFC-Youth for Christ!'),
  (12, 34, 3, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-10 09:00:00', NULL, NULL, NULL),
  (13, 35, 4, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'REJECTED', '2026-12-04 09:00:00', '2026-12-06 14:00:00', 6, 'Please complete the first aid orientation first.'),
  (14, 36, 2, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-09 09:00:00', NULL, NULL, NULL),
  (15, 36, 1, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-12-02 09:00:00', '2026-12-04 14:00:00', 5, 'Welcome to Balangaw!'),
  (16, 37, 3, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'WITHDRAWN', '2026-12-06 09:00:00', NULL, NULL, NULL),
  (17, 38, 1, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'PENDING', '2026-12-13 09:00:00', NULL, NULL, NULL),
  (18, 38, 2, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'APPROVED', '2026-11-28 09:00:00', '2026-11-30 14:00:00', 7, 'Welcome to UPAO!'),
  (19, 39, 8, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'REJECTED', '2026-12-07 09:00:00', '2026-12-09 14:00:00', 12, 'Slots for this semester are full.'),
  (20, 39, 13, '09171234567', 'I want to develop my skills and serve the UEP community.', 'Writing, photography and event planning.', NULL, NULL, 'WITHDRAWN', '2026-12-08 09:00:00', NULL, NULL, NULL);

-- 6. events (organization_id NULL = campus-wide)
INSERT INTO events (id, organization_id, title, description, location, event_date, created_at) VALUES
  (1, NULL, 'Org Fair 2026', 'Meet every UEP organization in one place.', 'UEP Gymnasium', '2026-12-20 13:00:00', '2026-12-15 09:00:00'),
  (2, 13, 'The Pillar Writing Workshop', 'Basic news writing for new contributors.', 'CAC Room 204', '2026-12-24 13:00:00', '2026-12-15 09:00:00'),
  (3, 1, 'Balangaw General Assembly', 'Meeting for members and new applicants.', 'UEP Hostel Function Hall', '2026-12-27 13:00:00', '2026-12-15 09:00:00'),
  (4, 4, 'Blood Letting Drive', 'Annual blood donation drive.', 'UEP Medical Center', '2026-12-31 13:00:00', '2026-12-15 09:00:00');

-- 7. articles (stories first posted on the organizations' official Facebook pages; author = the Editor-in-Chief account)
INSERT INTO articles (id, organization_id, author_id, title, content, category, image_url, source_url, published_at, created_at, updated_at) VALUES
  (1, 13, 4, 'USC, CSC PIOs joins 4th Pagsubay: A Journalism Skills Training', 'During the culmination of the event, PIOs bagged the third placer in Editorial Writing with its piece titled "Deferral of UEPAA: Benefit in Disguise," highlighting its stance with the postponement of this year''s UEPAA Games.

The 4th Pagsubay: A Journalism Skills Training gathered Public Information Officers (PIOs) from the University Student Council (USC) and College Student Councils (CSC) across the UEP Main Campus. The training was designed to sharpen the communication and journalism skills of student leaders tasked with disseminating information to the broader student body.

Participants engaged in workshops covering news writing, feature writing, editorial writing, and social media communication. Resource speakers from the field of journalism and campus publications shared their expertise and practical tips for effective student reporting.

The event also served as a platform for PIOs to network with their counterparts from different colleges, fostering collaboration and a shared commitment to transparent and accurate student communications.

The success of the 4th Pagsubay reflects the USC and CSC''s ongoing dedication to building the capacity of student leaders and ensuring that UEP students remain well-informed about campus affairs and events.', 'Event', 'imgs/news/pagsubay-2025.jpg', NULL, '2025-10-30 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (2, 13, 4, 'Kasaysayan sa UEP: 400+ estudyante nakilahok sa ''Walkout Against Corruption''', 'Nobyembre 17, 2025 — Isang makasaysayang Walkout Against Corruption ang dinaluhan ng higit 400 UEPians, sa pangunguna ng The Pillar at University Student Council (USC). Ang aktibidad ay idinaos kasabay ng pagkomemora sa International Students'' Day, ganap na 2:50 ng hapon.

Ang ganitong kilos-protesta ay sinusuportahan ng Commission on Higher Education (CHED) dahil layon nitong ipagtanggol ang karapatan ng mga estudyante na ipahayag ang kanilang panawagan laban sa lumalalang korapsyon. Ipinapakita rin nito ang mahalagang papel ng kabataan bilang kritikal na tinig sa pagsusulong ng pananagutan at reporma sa lipunan.

Dinaluhan din ito ng mga student-led organizations ng unibersidad kabilang ang UEP Balangaw, IGOR, College Student Councils (CSC), University Performing Arts Organization (UPAO), College Societies, College Publications, at ibang miyembro ng Association of the Recognized Campus Organization, Sororities and Fraternities (Arcosaf).

Halos dalawang oras na naantala ang pagsisimula ng aktibidad matapos hanapin ng mga security guards ang letter of approval mula sa administrasyon. Sa kabila nito, nagpatuloy ang martsa mula Lover''s Lane patungong CVM hanggang UEP Hostel, na siyang itinakdang kompromisong ruta para pahintulutan ng administrasyon ang aktibidad.

Pagdating sa UEP Hostel, idinaos ang pormal na programa kung saan iba''t ibang kinatawan ng mga organisasyon ang nagbahagi ng kanilang saloobin at panawagan, binigyang-diin kung ano ang malawakang epekto ng korapsyon sa kabataan, lipunan, at edukasyon.

Napansin rin ang presensya ng mga umano''y intels sa venue habang nagaganap ang programa na kumukuha ng videos at litrato, habang nakasakay sa walang plakang mga motorsiklo. Nasiguro naman ng mga organizers na matagumpay at mapayapang natapos ang mobilisasyon dahil sa itinakdang protocols na pinangunahan ng marshalls at security committee.

Sa pamamagitan ng pagtitipon, naging malinaw ang mensahe ng mga UEPians: hindi man sila may kapangyarihang pulitikal, hindi rin sila mananatiling tahimik sa harap ng katiwalian at pang-aabuso.

Muling ipinakita ng kabataan na sila ang unang tututol, unang maniningil, at unang lalaban sa anumang anyo ng korapsyon—sa kampus man o sa lipunan.', 'News', 'imgs/news/walkout-2025.jpg', NULL, '2025-11-17 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (3, 1, 4, 'UEP BALANGAW attends KATADUNGAN 2025 — Leadership in Motion: From Principles to Practice', 'The University Student Council (USC) of the University of Eastern Philippines proudly concluded Katungdanan 2025 Leadership in Motion: From Principles to Practice on October 25–26, 2025, held at the UEP White Beach Pavilion, Catarman, Northern Samar.

The event served as a vital platform for nurturing the next generation of student leaders. The training was an uplifting blend of insightful sessions and collaborative activities, leaving student leaders with excitement and armed with practical knowledge.

UEP Balangaw is proud that members had the distinct privilege of participating in this enriching leadership training. We are confident that the knowledge, skills, and connections gained will significantly contribute to our organization''s mission and impact. We eagerly anticipate applying these lessons within our community, fostering a culture of leadership, collaboration, and innovation.

Inspired with Robin Sharma''s words, "Leadership is not about a title or a designation, it''s about impact, influence, and inspiration."', 'Event', 'imgs/news/katadungan-2025.jpg', NULL, '2025-11-04 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (4, 1, 4, 'Two Years Later, and We Are Still Waiting', 'On October 25, 2024, representatives of UEP Balangaw, APCOM Foundation, Glamorousa Group Organization, met with University President Dr. Cherry I. Ultra to discuss concerns and proposed initiatives concerning gender inclusivity and equality at the University of Eastern Philippines.

The discussion covered several important matters: the allocation of Gender and Development (GAD) funding for gender equality initiatives; support from APCOM Foundation and Glamorousa for student advocates through an inclusive education workshop; the establishment of LGBTQIA+-inclusive comfort rooms in every college and building; and the review of existing university policies, particularly those concerning mandatory haircuts and restrictions on cross-dressing.

Other matters were also raised, including the status of anti-discrimination policies being reviewed by local government units, the proposed policy allowing students to choose their uniforms, and the celebration of Pride Month. The need for further dialogues with relevant university bodies was also emphasized as part of the process of addressing these concerns.

These were not minor matter, it concerned students’ dignity, freedom of expression, safety, equal treatment, and their right to participate in university life without discrimination.

Now, it is 2026. What has actually happened to these discussions?

What became of the policy review concerning mandatory haircuts and cross-dressing restrictions? Has there been meaningful progress toward a uniform policy that respects students’ gender expression? What happened to the proposed Pride Month initiatives and the inclusive education workshop? And what concrete steps has the University taken to strengthen its anti-discrimination measures?

We recognize that institutional reforms require consultation, coordination, and proper processes. But two years after that meeting, students deserve more than the assurance that these matters are still being discussed. They deserve transparency on what has been accomplished, what remains pending, and what concrete steps the University intends to take.

Dialogue without action is not progress. Representation without institutional change is not equality.

More importantly, it is high time for the University to revisit and revise its University Code and Student Handbook, last updated in 2018. These governing documents must reflect the evolving realities of higher education and the diversity of the student population. SOGIESC inclusion must be institutionalized as a fundamental principle of student welfare, dignity, equality, and protection—not as a provision intended solely for LGBTQIA+ students, but as a framework that recognizes and respects every student’s identity, expression, and individuality. We need clear, comprehensive, and enforceable policies that prevent discrimination, uphold equal treatment, and ensure that no student is excluded or disadvantaged because of their SOGIESC. Inclusivity must not depend on individual discretion or administrative goodwill; it must be embedded in the University’s policies, systems, and everyday practices.

UEP Balangaw has never been short of voices, advocacy, or willingness to engage. We have continuously worked to build spaces, networks, and platforms where LGBTQIA+ concerns are heard and represented. But the responsibility to create an inclusive university does not rest on student organizations alone. The administration has an institutional responsibility to act, to provide updates, and to ensure that the concerns raised by its students are not left unresolved.

We are not asking for special treatment. We are demanding equal rights, equal protection, and a university where no student has to compromise their dignity just to belong.

Two years have passed. The concerns remain neglected. The questions remain unanswered.

UEP Administration, we have already opened the conversation. Now, where is the action?

Inclusivity cannot remain a promise in a publication or a talking point in a meeting. It must become a reality in the university we all call home.

Layout by Prescilla Bianes and Jushua Morillo', 'News', 'imgs/news/balangaw-two-years-later-2026.jpg', 'https://www.facebook.com/share/p/1Eg4JPADBm/', '2026-12-08 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (5, 1, 4, 'UEPAA 2026: LARO NG LAHI – MARIA WENT TO TOWN', 'Practice your very own pasarela, showcase your colorful dress, and race your way to the grandest victory!

Let us bring color and excitement to UEP with your stunning outfits and grandest moves as we play the one and only Maria Went to Town, one of the featured non-athletic competitions of UEPAA 2026!

📅 Date: November 4,, 2026

⏰ Time: 3:00 PM – 5:00 PM

📍 Venue: CAC Grounds

MECHANICS

1. Each unit shall consist of ten (10) participants.

2. Each team must prepare the following materials: duster or dress, headscarf or bandanna, hat, lipstick, bag or basket, and umbrella.

3. At the signal of the game facilitator, the first participant shall wear all the required accessories.

4. After wearing all the accessories, the participant must run or walk to the designated turning point, go around the marker, and return to the starting line.

5. Upon returning, the participant must remove all the accessories and pass them to the next teammate.

6. The next participant must repeat the same process until all team members have completed the relay.

7. The first team to complete all rounds correctly shall be declared the winner.

FOR REGISTRATION AND INQUIRIES:

Aldreix Gaspan

UEP Balangaw Chairperson

Let our creativity, moves, outfits, sportsmanship, and teamwork shine as we celebrate the grandest UEPAA together as one united community of UEPIANS!

FORGING PATHS, WINNING TOGETHER.

ONE GOAL, ONE UEPAA! 🏆', 'Announcement', 'imgs/news/balangaw-maria-went-to-town-2026.jpg', 'https://www.facebook.com/share/p/1JAN431rub/', '2026-10-30 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (6, 1, 4, 'EveryWANT a Bisexual!', 'September 23, 2026—We celebrate a part of our vibrant community and the very people who identify themselves as one—World Bisexual Visibility Day.

In the contemporary society that we are in, stereotypes and discrimination continue to arise surrounding bisexuality; hence, this day is imperative to provide and spread awareness, promote understanding that bisexuality is not enforced but a higher calling, and remind ourselves that empathy and kindness doesn''t cost us anything to deprive them of our genuine respect, love, acceptance.

Today, we embrace one true self and celebrate individuality free from prejudice and discrimination. So, let us be the way in creating safe spaces for every bisexual where they can express their authentic self, where they can be seen, and appreciated.

Let us spread love regardless of our sexual identity kaya...

Puso, Puso Ulit at Puso pa rin!', 'News', 'imgs/news/balangaw-bisexual-visibility-2026.jpg', 'https://www.facebook.com/share/p/19haMLCJty/', '2026-09-23 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (7, 1, 4, 'UEP Balangaw Denounces Red-Tagging of Founder, Defends Student Activism and Academic Freedom', 'UEP Balangaw strongly condemns the alleged red-tagging of our founder, Norwen Balleta, during the Youth Forum for Peace held at the University of Eastern Philippines on December 4, 2026. The public attribution of affiliations and ideologies to individuals without substantiated evidence is a serious matter that threatens their dignity, credibility, and personal safety.

We take particular offense at the attempt to associate student activism and progressive organizations with armed movements. Being critical of social issues, standing against injustices, and advocating for meaningful change are not acts of terrorism. These are legitimate expressions of democratic participation and the exercise of fundamental freedoms.

The university must remain a space where students are encouraged to think critically, express their convictions, and engage in meaningful discussions without fear of intimidation or persecution. Forums intended to promote peace should foster understanding and dialogue, not become platforms for labeling, vilifying, or silencing individuals and organizations.

UEP Balangaw stands firmly with our founder, Norwen Balleta, and all individuals and organizations subjected to red-tagging. We will not allow intimidation to undermine the importance of student participation and the pursuit of social justice.

Genuine peace cannot exist without freedom, and democracy cannot flourish through fear. Stop red-tagging! Defend student rights. Uphold academic freedom.', 'News', 'imgs/news/balangaw-red-tagging-statement-2026.jpg', 'https://www.facebook.com/share/p/1JYB8jxo1X/', '2026-12-04 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (8, 1, 4, 'Happy International Lesbian Day!', 'To every lesbian making your mark across every industry and workplace: your loud, proud presence transforms professional spaces for the better. By leading with authenticity and resilience, you break barriers and inspire everyone around you.

Your stories deserve to be heard. Your presence deserves to be seen. And your identity deserves to be celebrated. Keep shining, thriving, and owning your space! 🫶🏻🏳️‍🌈', 'News', 'imgs/news/balangaw-lesbian-day-2026.jpg', 'https://www.facebook.com/share/p/1G5CKyTupc/', '2026-10-08 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (9, 4, 4, 'HAPPY INTERNATIONAL VOLUNTEERS DAY 2026', 'A little kindness can bring a big smile. Every act of compassion, no matter how small, makes a meaningful difference.

In celebration of International Volunteers Day, the Philippine Red Cross – Northern Samar Chapter conducted a gift-giving and cheering activity for pediatric patients at the Northern Samar Provincial Hospital, bringing smiles, joy, and hope to our young patients.

This activity reminds us that every contribution matters, every effort counts, and every act of volunteerism creates a lasting impact.

Our heartfelt gratitude goes to all our dedicated volunteers, staff, and valued stakeholders whose generosity, time, and support made this meaningful activity possible.

Together, we continue to spread kindness, inspire hope, and serve humanity.

Volunteers are the heart of humanity. Every contribution matters!', 'Event', 'imgs/news/redcross-volunteers-day-2026.jpg', 'https://www.facebook.com/share/p/1CWVyCed9W/', '2026-12-05 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (10, 4, 4, 'EMERGENCY RESPONSE | UEP Zone 2, Catarman, Northern Samar', 'The Philippine Red Cross – Northern Samar Chapter (PRC-NSC) responded to an emergency call this morning at UEP Zone 2, Catarman, Northern Samar.

Upon arrival, the response team attended to a patient who sustained two puncture wounds on the lower right side of the jaw. The team immediately provided appropriate wound care and bleeding control to manage the patient''s condition. After administering initial care, the patient was transported to the Northern Samar Provincial Hospital (NSPH) for further medical evaluation and treatment.

The Philippine Red Cross – Northern Samar Chapter remains committed to delivering timely, compassionate, and quality humanitarian services to those in need.

"Always First, Always Ready, Always There"', 'News', 'imgs/news/redcross-emergency-response-2026.jpg', 'https://www.facebook.com/share/p/1A6CrcLTpM/', '2026-11-18 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (11, 4, 4, 'WORLD DAY OF REMEMBRANCE FOR ROAD TRAFFIC VICTIMS 2026', 'The Philippine Red Cross joins the global observance of the World Day of Remembrance for Road Traffic Victims 2026, honoring the lives lost in road crashes and remembering the families and communities whose lives have been deeply affected by these tragedies.

This observance is more than a time to remember those we have lost. It is also a call to reflect on the importance of road safety, recognize our responsibility as road users, and take meaningful action to prevent future road crashes.

As we commemorate this day, let us carry its message beyond remembrance and into our everyday actions.

REMEMBER the lives lost and the families left behind.

REFLECT on the importance of responsible road use.

ACT by making safer choices and promoting road safety awareness.

SAVE LIVES by prioritizing safety and protecting every life on the road.

Road crashes can change lives in an instant, but responsible actions can make a difference. Together, let us build safer roads and create communities where everyone can travel safely and arrive home.

Remember, Reflect, Act, Save Lives🤍❤‍🩹', 'News', 'imgs/news/redcross-road-victims-day-2026.jpg', 'https://www.facebook.com/share/p/1DViRuLbDW/', '2026-11-15 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00'),
  (12, 4, 4, 'Standard First Aid with BLS CPR and AED Training', 'Standard First Aid with BLS CPR and AED Training course on November 17-20, 2026 from 8:00am to 5:00pm.

Don''t wait for an emergency to happen before learning how to help!

📌 REGISTER NOW!

❤️ Be a Lifesaver.

🩹 Be a First Aider.

🙌 You can make a difference!

Because every second counts, and every life matters.', 'Announcement', 'imgs/news/redcross-first-aid-training-2026.jpg', 'https://www.facebook.com/share/p/1FygUt6FrM/', '2026-11-11 08:00:00', '2026-12-15 09:00:00', '2026-12-15 09:00:00');

-- 8. otp_codes (linked to users by email; a used code and two unused ones)
INSERT INTO otp_codes (id, email, code, type, expires_at, is_used, created_at) VALUES
  (1, 'student@uep.edu.ph', '482913', 'REGISTER', '2026-12-15 09:05:00', TRUE, '2026-12-15 09:00:00'),
  (2, 'student@uep.edu.ph', '730562', 'LOGIN', '2026-12-15 10:05:00', TRUE, '2026-12-15 10:00:00'),
  (3, 'newstudent@uep.edu.ph', '159047', 'REGISTER', '2026-12-15 11:05:00', FALSE, '2026-12-15 11:00:00');

-- 9. audit_logs (written by the system on every review and account change; personal data masked)
INSERT INTO audit_logs (id, event_type, entity_type, entity_id, actor_user_id, details, created_at) VALUES
  (1, 'OFFICER_ACCOUNT_CREATED', 'USER', 1, 1, 'Created PIO account p***@uep.edu.ph for Balangaw', '2026-07-15 10:00:00'),
  (2, 'APPLICATION_APPROVED', 'APPLICATION', 2, 7, 'Application #2 to University Performing Arts Organization (UPAO) set to APPROVED. Notes: Welcome to UPAO!', '2026-11-27 14:00:00'),
  (3, 'APPLICATION_REJECTED', 'APPLICATION', 3, 6, 'Application #3 to Red Cross Youth set to REJECTED. Notes: Slots for this semester are full.', '2026-11-29 14:00:00'),
  (4, 'PROFILE_UPDATED', 'USER', 3, 3, 'Changed program, year level', '2026-12-14 16:20:00'),
  (5, 'PASSWORD_CHANGED', 'USER', 2, 2, 'Changed their password', '2026-12-15 08:45:00');
