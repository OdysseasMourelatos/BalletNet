package balletnet.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressDAO {
    private static final List<StudentProgress> studentsProgress = new ArrayList<>();

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> courseGroups = courseGroupDAO.getCourseGroups();

        int progressCounter = 1;
        LocalDateTime recentEvaluationDate = LocalDateTime.now();
        LocalDateTime earlierEvaluationDate = recentEvaluationDate.minusDays(7); // πριν 7 ημέρες

        for (CourseGroup group : courseGroups) {
            List<Student> students = group.getStudents();
            List<Teacher> teachers = group.getTeachers();
            Teacher primaryTeacher = !teachers.isEmpty() ? teachers.get(0) : null;
            Teacher secondaryTeacher = teachers.size() > 1 ? teachers.get(1) : primaryTeacher;

            int indexInGroup = 0;
            for (Student student : students) {
                String readinessLevel = "Υπό εξέλιξη";
                String personalComments = "";
                boolean isExamReady = false;
                LocalDateTime evaluationDate = recentEvaluationDate;
                Teacher evaluator = primaryTeacher;
                boolean isEvaluated = true;

                if (group.getGroupID() == 1) {
                    // Intermediate Foundation (RAD) - 10 μαθήτριες (5/10 Exam Ready, 1 χωρίς αξιολόγηση)
                    switch (indexInGroup) {
                        case 0: // Μαρία Γεωργίου (#STU-01) - Παλαιότερη εγγραφή ιστορικού
                            studentsProgress.add(new StudentProgress(
                                progressCounter++,
                                earlierEvaluationDate,
                                "Υπό εξέλιξη",
                                false,
                                "Πολύ καλή πρόοδος στη μπάρα, να δουλευτεί η σταθερότητα στο κέντρο.",
                                student,
                                group,
                                primaryTeacher
                            ));
                            // Τρέχουσα (πιο πρόσφατη) αξιολόγηση
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Εξαιρετική τοποθέτηση κορμού, έτοιμη για την εξέταση.";
                            isExamReady = true;
                            break;
                        case 1: // Ιωάννα Παπαδοπούλου - Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται σταθερότητα στις στροφές και επιπλέον εξάσκηση στο allegro.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 2: // Χριστίνα Οικονόμου
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Άψογη τεχνική σε pirouettes και pointe work, έτοιμη για συμμετοχή στις εξετάσεις.";
                            isExamReady = true;
                            break;
                        case 3:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πολύ καλή μουσικότητα και ακρίβεια στις ασκήσεις μπάρας.";
                            isExamReady = true;
                            break;
                        case 4: // Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται ενδυνάμωση στους αστραγάλους για ασφαλή στήριξη στις pointe.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 5:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Σταθερές ισορροπίες στο fondu και εξαιρετική έκφραση στο adagio.";
                            isExamReady = true;
                            break;
                        case 6:
                            readinessLevel = "Αρχάρια";
                            personalComments = "Πολλές απουσίες (κάτω από το όριο), απαιτείται αναπλήρωση βασικής ύλης.";
                            isExamReady = false;
                            break;
                        case 7: // Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Συνεχής πρόοδος, να δοθεί έμφαση στην ταχύτητα του petit allegro.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 8:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πλήρης ετοιμότητα και συνέπεια στην παρακολούθηση της ύλης.";
                            isExamReady = true;
                            break;
                        case 9: // Νέα μαθήτρια - Δεν έχει αξιολογηθεί ακόμα
                            isEvaluated = false;
                            break;
                    }
                } else if (group.getGroupID() == 2) {
                    // Grade 3 Ballet (RAD) - 7 μαθήτριες (3/7 Exam Ready, 1 χωρίς αξιολόγηση)
                    switch (indexInGroup) {
                        case 0:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Σωστή στάση σώματος και καθαρό battement tendu.";
                            isExamReady = true;
                            break;
                        case 1:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πολύ καλός ρυθμός και ευλυγισία, έτοιμη για την εξέταση.";
                            isExamReady = true;
                            break;
                        case 2:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται επανάληψη στις βασικές ασκήσεις κέντρου.";
                            isExamReady = false;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 3:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Εξαιρετική παρουσία και πειθαρχία στην τάξη.";
                            isExamReady = true;
                            break;
                        case 4:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Αρκετές απουσίες, να εντατικοποιηθεί η εξάσκηση στα άλματα.";
                            isExamReady = false;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 5:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Βελτιώνεται σταθερά, χρειάζεται λίγο χρόνο ακόμα για τεχνική ωριμότητα.";
                            isExamReady = false;
                            break;
                        case 6: // Νέα μαθήτρια - Δεν έχει αξιολογηθεί ακόμα
                            isEvaluated = false;
                            break;
                        case 7: // Μαρία Γεωργίου (κοινή μαθήτρια από group 1)
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Εξαιρετική στο Intermediate, στο Grade 3 χρειάζεται εξοικείωση με τη χορογραφία.";
                            isExamReady = false;
                            break;
                    }
                }

                if (isEvaluated) {
                    studentsProgress.add(new StudentProgress(
                        progressCounter++,
                        evaluationDate,
                        readinessLevel,
                        isExamReady,
                        personalComments,
                        student,
                        group,
                        evaluator
                    ));
                }

                indexInGroup++;
            }
        }
    }

    public List<StudentProgress> getStudentsProgress() {
        return studentsProgress;
    }

    public List<StudentProgress> findHistoryForStudent(Student student, CourseGroup courseGroup) {
        List<StudentProgress> stProgress = new ArrayList<>();
        
        if (student == null || courseGroup == null) {
            return stProgress;
        }

        for (StudentProgress studentProgress : studentsProgress) {
            if (studentProgress.getStudent().getStudentID() == student.getStudentID() && studentProgress.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {
                stProgress.add(studentProgress);
            }
        }

        stProgress.sort(
            Comparator.comparing(StudentProgress::getEvaluatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        return stProgress;
    }

     public List<StudentProgress> getStudentsHistoryProgressByCourseGroup(CourseGroup courseGroup) {
        List<StudentProgress> courseStudentsProgress = new ArrayList<>();
        if (courseGroup == null) {
            return courseStudentsProgress;
        }
        for (StudentProgress studentProgress : studentsProgress) {
            if (studentProgress.getCourseGroup() != null &&
                studentProgress.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {
                courseStudentsProgress.add(studentProgress);
            }
        }
        return courseStudentsProgress;
    }

    public List<StudentProgress> getStudentsLatestProgressByCourseGroup(CourseGroup courseGroup) {
        List<StudentProgress> courseStudentsProgress = new ArrayList<>();
        if (courseGroup == null) {
            return courseStudentsProgress;
        }

        List<Student> students = courseGroup.getStudents();
        if (students != null && !students.isEmpty()) {
            for (Student student : students) {
                StudentProgress latest = StudentProgress.getLatest(findHistoryForStudent(student, courseGroup));
                if (latest != null) {
                    courseStudentsProgress.add(latest);
                }
            }
        }
        return courseStudentsProgress;
    }

    public StudentProgress findLatestForStudent(Student student, CourseGroup courseGroup) {
        List<StudentProgress> history = findHistoryForStudent(student, courseGroup);
        if (history == null || history.isEmpty()) {
            return null;
        }
        return history.get(0);
    }

    public int getNumberOfStudentsReadyForExam(CourseGroup courseGroup) {
        int totalReady = 0;
        if (courseGroup == null) {
            return totalReady;
        }
        for (StudentProgress sp : getStudentsLatestProgressByCourseGroup(courseGroup)) {
            if (sp.isExamReady()) {
                totalReady++;
            }
        }
        return totalReady;
    }
}