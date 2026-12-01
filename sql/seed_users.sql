-- 1. ΧΡΗΣΤΕΣ (USERS) - Σύνολο 22 εγγραφές
INSERT INTO users (username, password, email, first_name, last_name, role) VALUES
-- Γραμματεία (2) -> user_id 1-2
('salexiou', '1111', 'secretariat@balletarts.gr', 'Σοφία', 'Αλεξίου', 'SECRETARY'),
('nkostopoulou', '1112', 'niki.kost@balletarts.gr', 'Νίκη', 'Κωστοπούλου', 'SECRETARY'),

-- Δασκάλες (3) -> user_id 3-5
('ekyriakidou', '2222', 'eleni.kyr@balletarts.gr', 'Ελένη', 'Κυριακίδου', 'TEACHER'),
('ddimitriou', '2223', 'despina.dim@balletarts.gr', 'Δέσποινα', 'Δημητρίου', 'TEACHER'),
('akara', '2224', 'anna.kara@balletarts.gr', 'Άννα', 'Καρά', 'TEACHER'),

-- Επώνυμες Μαθήτριες (3) -> user_id 6-8
('mgeorgiou', '3333', 'maria.georgiou@balletarts.gr', 'Μαρία', 'Γεωργίου', 'STUDENT'),
('ipapadopoulou', '3334', 'ioanna.pap@balletarts.gr', 'Ιωάννα', 'Παπαδοπούλου', 'STUDENT'),
('coikonomou', '3335', 'christina.oik@balletarts.gr', 'Χριστίνα', 'Οικονόμου', 'STUDENT'),

-- Υπόλοιπες 14 Μαθήτριες -> user_id 9-22
('student4', '3333', 'student4@balletarts.gr', 'Άννα', 'Βασιλείου', 'STUDENT'),
('student5', '3333', 'student5@balletarts.gr', 'Κατερίνα', 'Δημοπούλου', 'STUDENT'),
('student6', '3333', 'student6@balletarts.gr', 'Ευαγγελία', 'Νικολάου', 'STUDENT'),
('student7', '3333', 'student7@balletarts.gr', 'Δανάη', 'Σταματίου', 'STUDENT'),
('student8', '3333', 'student8@balletarts.gr', 'Μελίνα', 'Μακρή', 'STUDENT'),
('student9', '3333', 'student9@balletarts.gr', 'Νεφέλη', 'Αθανασιάδη', 'STUDENT'),
('student10', '3333', 'student10@balletarts.gr', 'Αλεξάνδρα', 'Αντωνίου', 'STUDENT'),
('student11', '3333', 'student11@balletarts.gr', 'Λυδία', 'Κωνσταντίνου', 'STUDENT'),
('student12', '3333', 'student12@balletarts.gr', 'Ηλιάνα', 'Παναγοπούλου', 'STUDENT'),
('student13', '3333', 'student13@balletarts.gr', 'Βασιλική', 'Μιχαηλίδη', 'STUDENT'),
('student14', '3333', 'student14@balletarts.gr', 'Κωνσταντίνα', 'Θεοδώρου', 'STUDENT'),
('student15', '3333', 'student15@balletarts.gr', 'Ζωή', 'Σπυροπούλου', 'STUDENT'),
('student16', '3333', 'student16@balletarts.gr', 'Μαρίνα', 'Ράπτη', 'STUDENT'),
('student17', '3333', 'student17@balletarts.gr', 'Άρτεμις', 'Καρρά', 'STUDENT');

-- 2. ΓΡΑΜΜΑΤΕΙΑ (SECRETARIES) -> secretary_id 1-2
INSERT INTO secretaries (user_id) VALUES
(1),
(2);

-- 3. ΔΑΣΚΑΛΕΣ (TEACHERS) -> teacher_id 1-3
INSERT INTO teachers (user_id, specialization) VALUES
(3, 'RAD Classical Ballet'),
(4, 'Vaganova & Contemporary Ballet'),
(5, 'RAD Repertoire & Pointe Work');

-- 4. ΜΑΘΗΤΡΙΕΣ (STUDENTS) -> student_id 1-17
INSERT INTO students (user_id, age) VALUES
(6, 17),
(7, 16),
(8, 16),
(9, 15),
(10, 16),
(11, 17),
(12, 15),
(13, 16),
(14, 17),
(15, 15),
(16, 16),
(17, 17),
(18, 15),
(19, 16),
(20, 17),
(21, 15),
(22, 16);