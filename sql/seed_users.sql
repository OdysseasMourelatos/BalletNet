-- 1. ΧΡΗΣΤΕΣ (USERS) - Σύνολο 22 εγγραφές
INSERT INTO users (username, password, email, first_name, last_name, role) VALUES
-- Γραμματεία (2)
('salexiou', '1111', 'secretariat@balletarts.gr', 'Σοφία', 'Αλεξίου', 'SECRETARY'),
('nkostopoulou', '1112', 'niki.kost@balletarts.gr', 'Νίκη', 'Κωστοπούλου', 'SECRETARY'),

-- Δασκάλες (3)
('ekyriakidou', '2222', 'eleni.kyr@balletarts.gr', 'Ελένη', 'Κυριακίδου', 'TEACHER'),
('ddimitriou', '2223', 'despina.dim@balletarts.gr', 'Δέσποινα', 'Δημητρίου', 'TEACHER'),
('akara', '2224', 'anna.kara@balletarts.gr', 'Άννα', 'Καρά', 'TEACHER'),

-- Επώνυμες Μαθήτριες (3)
('mgeorgiou', '3333', 'maria.georgiou@balletarts.gr', 'Μαρία', 'Γεωργίου', 'STUDENT'),
('ipapadopoulou', '3334', 'ioanna.pap@balletarts.gr', 'Ιωάννα', 'Παπαδοπούλου', 'STUDENT'),
('coikonomou', '3335', 'christina.oik@balletarts.gr', 'Χριστίνα', 'Οικονόμου', 'STUDENT'),

-- Υπόλοιπες 14 Μαθήτριες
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

-- 2. ΓΡΑΜΜΑΤΕΙΑ (SECRETARIES)
INSERT INTO secretaries (user_id)
SELECT user_id FROM users WHERE role = 'SECRETARY' ORDER BY user_id;

-- 3. ΔΑΣΚΑΛΕΣ (TEACHERS)
INSERT INTO teachers (user_id, specialization) VALUES
((SELECT user_id FROM users WHERE username = 'ekyriakidou'), 'RAD Classical Ballet'),
((SELECT user_id FROM users WHERE username = 'ddimitriou'), 'Vaganova & Contemporary Ballet'),
((SELECT user_id FROM users WHERE username = 'akara'), 'RAD Repertoire & Pointe Work');

-- 4. ΜΑΘΗΤΡΙΕΣ (STUDENTS) - STU-01 έως STU-17
INSERT INTO students (user_id, age) VALUES
((SELECT user_id FROM users WHERE username = 'mgeorgiou'), 17),
((SELECT user_id FROM users WHERE username = 'ipapadopoulou'), 16),
((SELECT user_id FROM users WHERE username = 'coikonomou'), 16),
((SELECT user_id FROM users WHERE username = 'student4'), 15),
((SELECT user_id FROM users WHERE username = 'student5'), 16),
((SELECT user_id FROM users WHERE username = 'student6'), 17),
((SELECT user_id FROM users WHERE username = 'student7'), 15),
((SELECT user_id FROM users WHERE username = 'student8'), 16),
((SELECT user_id FROM users WHERE username = 'student9'), 17),
((SELECT user_id FROM users WHERE username = 'student10'), 15),
((SELECT user_id FROM users WHERE username = 'student11'), 16),
((SELECT user_id FROM users WHERE username = 'student12'), 17),
((SELECT user_id FROM users WHERE username = 'student13'), 15),
((SELECT user_id FROM users WHERE username = 'student14'), 16),
((SELECT user_id FROM users WHERE username = 'student15'), 17),
((SELECT user_id FROM users WHERE username = 'student16'), 15),
((SELECT user_id FROM users WHERE username = 'student17'), 16);