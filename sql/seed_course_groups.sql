-- 1. ΕΚΠΑΙΔΕΥΤΙΚΑ ΤΜΗΜΑΤΑ (COURSE_GROUPS)
INSERT INTO course_groups (level, capacity) VALUES
('Intermediate Foundation (RAD)', 12), -- group_id = 1
('Grade 3 Ballet (RAD)', 15),          -- group_id = 2
('Pre-Primary in Dance (RAD)', 10);    -- group_id = 3

-- 2. ΑΝΑΘΕΣΕΙΣ ΔΙΔΑΣΚΑΛΙΑΣ (TEACHER_COURSE_GROUPS)
INSERT INTO teacher_course_groups (teacher_id, group_id) VALUES
(1, 1), -- Ελένη Κυριακίδου -> Intermediate Foundation
(1, 2), -- Ελένη Κυριακίδου -> Grade 3 Ballet
(3, 1), -- Άννα Καρά -> Intermediate Foundation
(3, 3); -- Άννα Καρά -> Pre-Primary in Dance

-- 3. ΕΓΓΡΑΦΕΣ ΜΑΘΗΤΡΙΩΝ (STUDENT_ENROLLMENTS)
INSERT INTO student_enrollments (student_id, group_id, enrollment_date) VALUES
-- Group 1: Intermediate Foundation (Μαθήτριες 1 έως 10)
(1, 1, '2026-11-01'),
(2, 1, '2026-11-01'),
(3, 1, '2026-11-01'),
(4, 1, '2026-11-01'),
(5, 1, '2026-11-01'),
(6, 1, '2026-11-01'),
(7, 1, '2026-11-01'),
(8, 1, '2026-11-01'),
(9, 1, '2026-11-01'),
(10, 1, '2026-11-20'),

-- Group 2: Grade 3 Ballet (Μαθήτριες 11 έως 17 + κοινή μαθήτρια 1)
(11, 2, '2026-11-01'),
(12, 2, '2026-11-01'),
(13, 2, '2026-11-01'),
(14, 2, '2026-11-01'),
(15, 2, '2026-11-01'),
(16, 2, '2026-11-01'),
(17, 2, '2026-11-25'),
(1, 2, '2026-11-01');