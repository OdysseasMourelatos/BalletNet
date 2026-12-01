-- 1. Υπερκλάση Χρηστών (User)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role ENUM('SECRETARY', 'TEACHER', 'STUDENT') NOT NULL
);

-- 2. Εξειδικευμένοι Ρόλοι (Joined-Table Inheritance 1:1)
CREATE TABLE secretaries (
    secretary_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    CONSTRAINT fk_sec_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    age INT NOT NULL,
    CONSTRAINT fk_stud_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE teachers (
    teacher_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    CONSTRAINT fk_teach_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Εκπαιδευτικά Τμήματα (CourseGroup)
CREATE TABLE course_groups (
    group_id INT AUTO_INCREMENT PRIMARY KEY,
    level VARCHAR(100) NOT NULL,
    capacity INT NOT NULL
);

-- 4. Συσχετίσεις Εγγραφών & Αναθέσεων Διδασκαλίας (M:N)

-- Association Class: Enrollment (Student <-> CourseGroup)
CREATE TABLE student_enrollments (
    student_id INT NOT NULL,
    group_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    PRIMARY KEY (student_id, group_id),
    CONSTRAINT fk_enr_stud FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_enr_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE
);

-- Association: teaches (Teacher 0..* <-> 0..* CourseGroup)
CREATE TABLE teacher_course_groups (
    teacher_id INT NOT NULL,
    group_id INT NOT NULL,
    PRIMARY KEY (teacher_id, group_id),
    CONSTRAINT fk_tcg_teach FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE,
    CONSTRAINT fk_tcg_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE
);

-- 5. Ωρολόγιο Πρόγραμμα (ScheduledSession — Composition με CourseGroup)
CREATE TABLE scheduled_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    teacher_id INT NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room_name VARCHAR(50) NOT NULL,
    is_substitution BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_sess_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_sess_teach FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE RESTRICT
);

-- 6. Πραγματοποιηθείσες Συνεδρίες & Παρουσίες (CompletedSession & M:N)
CREATE TABLE completed_sessions (
    completed_session_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    session_id INT DEFAULT NULL,
    session_date DATE NOT NULL,
    is_substitution BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uq_group_session_date (group_id, session_date),
    CONSTRAINT fk_csess_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_csess_sched FOREIGN KEY (session_id) REFERENCES scheduled_sessions(session_id) ON DELETE SET NULL
);

-- Join Table: attends_session (Student 0..* <-> 0..* CompletedSession)
CREATE TABLE session_attendance (
    completed_session_id INT NOT NULL,
    student_id INT NOT NULL,
    PRIMARY KEY (completed_session_id, student_id),
    CONSTRAINT fk_att_csess FOREIGN KEY (completed_session_id) REFERENCES completed_sessions(completed_session_id) ON DELETE CASCADE,
    CONSTRAINT fk_att_stud FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- 7. Εξεταστικές Περίοδοι (ExamSession)
CREATE TABLE exam_sessions (
    exam_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    exam_body VARCHAR(50) NOT NULL,
    exam_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room_name VARCHAR(50) NOT NULL,
    status VARCHAR(40) NOT NULL,
    CONSTRAINT fk_ex_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE
);

-- 8. Ιστορικό Διδακτέας Ύλης Τμήματος (SyllabusProgress — Append-Only)
CREATE TABLE syllabus_progress (
    progress_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    teacher_id INT DEFAULT NULL,
    barre_percentage INT NOT NULL DEFAULT 0,
    centre_percentage INT NOT NULL DEFAULT 0,
    allegro_percentage INT NOT NULL DEFAULT 0,
    pointe_percentage INT NOT NULL DEFAULT 0,
    completion_percentage DOUBLE NOT NULL DEFAULT 0.0,
    daily_log TEXT,
    logged_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sylp_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_sylp_teach FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE SET NULL
);

-- 9. Ιστορικό Ατομικής Αξιολόγησης Μαθήτριας (StudentProgress — Append-Only)
CREATE TABLE student_progress (
    progress_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    group_id INT NOT NULL,
    teacher_id INT NOT NULL,
    evaluated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    readiness_level VARCHAR(50) NOT NULL,
    is_exam_ready BOOLEAN NOT NULL DEFAULT FALSE,
    personal_comments TEXT,
    CONSTRAINT fk_prg_stud FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_prg_grp FOREIGN KEY (group_id) REFERENCES course_groups(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_prg_teach FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE RESTRICT
);