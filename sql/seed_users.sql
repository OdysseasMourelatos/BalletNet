-- 1. ΧΡΗΣΤΕΣ (USERS) - Σύνολο 23 εγγραφές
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

-- Υπόλοιπες 15 Μαθήτριες -> user_id 9-23
('avasileiou', '3336', 'anna.vasileiou@gmail.com', 'Άννα', 'Βασιλείου', 'STUDENT'),
('kdimopoulou', '3337', 'katerina.dimopoulou@gmail.com', 'Κατερίνα', 'Δημοπούλου', 'STUDENT'),
('enikolaou', '3338', 'evangelia.nikolaou@yahoo.gr', 'Ευαγγελία', 'Νικολάου', 'STUDENT'),
('dstamatiou', '3339', 'danai.stamatiou@gmail.com', 'Δανάη', 'Σταματίου', 'STUDENT'),
('mmakri', '3340', 'melina.makri@gmail.com', 'Μελίνα', 'Μακρή', 'STUDENT'),
('nathanasiadi', '3341', 'nefeli.athanasiadi@hotmail.com', 'Νεφέλη', 'Αθανασιάδη', 'STUDENT'),
('aantoniou', '3342', 'alexandra.antoniou@gmail.com', 'Αλεξάνδρα', 'Αντωνίου', 'STUDENT'),
('lkonstantinou', '3343', 'lydia.konstantinou@gmail.com', 'Λυδία', 'Κωνσταντίνου', 'STUDENT'),
('ipanagopoulou', '3344', 'iliana.panagopoulou@yahoo.gr', 'Ηλιάνα', 'Παναγοπούλου', 'STUDENT'),
('vmichailidi', '3345', 'vasiliki.michailidi@gmail.com', 'Βασιλική', 'Μιχαηλίδη', 'STUDENT'),
('ktheodorou', '3346', 'konstantina.theodorou@outlook.com', 'Κωνσταντίνα', 'Θεοδώρου', 'STUDENT'),
('zspyropoulou', '3347', 'zoe.spyropoulou@hotmail.com', 'Ζωή', 'Σπυροπούλου', 'STUDENT'),
('mrapti', '3348', 'marina.rapti@gmail.com', 'Μαρίνα', 'Ράπτη', 'STUDENT'),
('akarra', '3349', 'artemis.karra@gmail.com', 'Άρτεμις', 'Καρρά', 'STUDENT'),
('esavvidou', '3350', 'eleni.savvidou@gmail.com', 'Ελένη', 'Σαββίδου', 'STUDENT');

-- 2. ΓΡΑΜΜΑΤΕΙΑ (SECRETARIES) -> secretary_id 1-2
INSERT INTO secretaries (user_id) VALUES
(1),
(2);

-- 3. ΔΑΣΚΑΛΕΣ (TEACHERS) -> teacher_id 1-3
INSERT INTO teachers (user_id, specialization) VALUES
(3, 'RAD Classical Ballet'),
(4, 'Vaganova & Contemporary Ballet'),
(5, 'RAD Repertoire & Pointe Work');

-- 4. ΜΑΘΗΤΡΙΕΣ (STUDENTS) -> student_id 1-18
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
(22, 16),
(23, 16);