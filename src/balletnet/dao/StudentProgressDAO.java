package balletnet.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressDAO {
    private static final List<StudentProgress> studentsProgress = new ArrayList<>();
    private static int progressCounter = 1;
    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> courseGroups = courseGroupDAO.getCourseGroups();

        
        LocalDateTime recentEvaluationDate = LocalDateTime.now();
        LocalDateTime earlierEvaluationDate = recentEvaluationDate.minusDays(7); // πριν 7 ημέρες

        for (CourseGroup group : courseGroups) {
            List<Student> students = group.getStudents();
            List<Teacher> teachers = group.getTeachers();
            Teacher primaryTeacher = !teachers.isEmpty() ? teachers.get(0) : null;
            Teacher secondaryTeacher = teachers.size() > 1 ? teachers.get(1) : primaryTeacher;

            for (Student student : students) {
                String readinessLevel = "Υπό εξέλιξη";
                String personalComments = "";
                boolean isExamReady = false;
                LocalDateTime evaluationDate = recentEvaluationDate;
                Teacher evaluator = primaryTeacher;
                boolean isEvaluated = true;

                int studentId = student.getStudentID();

                if (group.getGroupID() == 1) {
                    // Intermediate Foundation (RAD) - 10 μαθήτριες (5/10 Exam Ready, 1 χωρίς αξιολόγηση)
                    switch (studentId) {
                        case 1: // Μαρία Γεωργίου (#STU-01) - Παλαιότερη εγγραφή ιστορικού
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
                        case 2: // Ιωάννα Παπαδοπούλου (#STU-02) - Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται σταθερότητα στις στροφές και επιπλέον εξάσκηση στο allegro.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 3: // Χριστίνα Οικονόμου (#STU-03)
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Άψογη τεχνική σε pirouettes και pointe work, έτοιμη για συμμετοχή στις εξετάσεις.";
                            isExamReady = true;
                            break;
                        case 4: // Άννα Βασιλείου (#STU-04)
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πολύ καλή μουσικότητα και ακρίβεια στις ασκήσεις μπάρας.";
                            isExamReady = true;
                            break;
                        case 5: // Κατερίνα Δημοπούλου (#STU-05) - Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται ενδυνάμωση στους αστραγάλους για ασφαλή στήριξη στις pointe.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 6: // Ευαγγελία Νικολάου (#STU-06)
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Σταθερές ισορροπίες στο fondu και εξαιρετική έκφραση στο adagio.";
                            isExamReady = true;
                            break;
                        case 7: // Δανάη Σταματίου (#STU-07)
                            readinessLevel = "Αρχάρια";
                            personalComments = "Πολλές απουσίες (κάτω από το όριο), απαιτείται αναπλήρωση βασικής ύλης.";
                            isExamReady = false;
                            break;
                        case 8: // Μελίνα Μακρή (#STU-08) - Αξιολόγηση από 2η καθηγήτρια
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Συνεχής πρόοδος, να δοθεί έμφαση στην ταχύτητα του petit allegro.";
                            isExamReady = false;
                            evaluator = secondaryTeacher;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 9: // Νεφέλη Αθανασιάδη (#STU-09)
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πλήρης ετοιμότητα και συνέπεια στην παρακολούθηση της ύλης.";
                            isExamReady = true;
                            break;
                        case 10: // Αλεξάνδρα Αντωνίου (#STU-10) - Δεν έχει αξιολογηθεί ακόμα
                            isEvaluated = false;
                            break;
                    }
                } else if (group.getGroupID() == 2) {
                    // Grade 3 Ballet (RAD) - 8 μαθήτριες (3/8 Exam Ready, 1 χωρίς αξιολόγηση)
                    switch (studentId) {
                        case 11:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Σωστή στάση σώματος και καθαρό battement tendu.";
                            isExamReady = true;
                            break;
                        case 12:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Πολύ καλός ρυθμός και ευλυγισία, έτοιμη για την εξέταση.";
                            isExamReady = true;
                            break;
                        case 13:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Χρειάζεται επανάληψη στις βασικές ασκήσεις κέντρου.";
                            isExamReady = false;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 14:
                            readinessLevel = "Προχωρημένη";
                            personalComments = "Εξαιρετική παρουσία και πειθαρχία στην τάξη.";
                            isExamReady = true;
                            break;
                        case 15:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Αρκετές απουσίες, να εντατικοποιηθεί η εξάσκηση στα άλματα.";
                            isExamReady = false;
                            evaluationDate = earlierEvaluationDate;
                            break;
                        case 16:
                            readinessLevel = "Υπό εξέλιξη";
                            personalComments = "Βελτιώνεται σταθερά, χρειάζεται λίγο χρόνο ακόμα για τεχνική ωριμότητα.";
                            isExamReady = false;
                            break;
                        case 17: // Νέα μαθήτρια - Δεν έχει αξιολογηθεί ακόμα
                            isEvaluated = false;
                            break;
                        case 1: // Μαρία Γεωργίου (κοινή μαθήτρια από group 1)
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
            }
        }
    }

    public List<StudentProgress> getStudentsProgress() {
        return studentsProgress;
    }

    public Map<Integer, List<StudentProgress>> getStudentsHistoryProgressByCourseGroup(CourseGroup courseGroup) {
        Map<Integer, List<StudentProgress>> historyStudentsProgress = new HashMap<>();
        if (courseGroup == null) {
            return historyStudentsProgress;
        }

        for (StudentProgress studentProgress : studentsProgress) {
            if (studentProgress.getCourseGroup() != null &&
                studentProgress.getStudent() != null &&
                studentProgress.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {

                int studentId = studentProgress.getStudent().getStudentID();
                historyStudentsProgress
                    .computeIfAbsent(studentId, k -> new ArrayList<>())
                    .add(studentProgress);
            }
        }

        for (List<StudentProgress> list : historyStudentsProgress.values()) {
            list.sort(Comparator.comparing(StudentProgress::getEvaluatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        return historyStudentsProgress;
    }

    public Map<Integer, StudentProgress> getStudentsLatestProgressByCourseGroup(CourseGroup courseGroup) {
        Map<Integer, StudentProgress> latestStudentsProgress = new HashMap<>();
        if (courseGroup == null) {
            return latestStudentsProgress;
        }

        Map<Integer, List<StudentProgress>> history = getStudentsHistoryProgressByCourseGroup(courseGroup);
        for (Map.Entry<Integer, List<StudentProgress>> entry : history.entrySet()) {
            latestStudentsProgress.put(entry.getKey(), entry.getValue().get(0));
        }
    
        return latestStudentsProgress;
    }

    public int getNumberOfStudentsReadyForExam(CourseGroup courseGroup) {
        int totalReady = 0;
        if (courseGroup == null) {
            return totalReady;
        }
        for (StudentProgress sp : getStudentsLatestProgressByCourseGroup(courseGroup).values()) {
            if (sp != null && sp.isExamReady()) {
                totalReady++;
            }
        }
        return totalReady;
    }

    public boolean addStudentProgress(String readinessLevel, String personalComments, boolean isExamReady,
                                      Student student, CourseGroup courseGroup, Teacher teacher) {
        if (student == null || courseGroup == null || teacher == null) {
            return false;
        }

        String cleanLevel = (readinessLevel != null) ? readinessLevel.trim() : "";
        String cleanComments = (personalComments != null) ? personalComments.trim() : "";

        if (cleanLevel.isEmpty()) {
            return false;
        }

        StudentProgress latest = getStudentsLatestProgressByCourseGroup(courseGroup)
                .get(student.getStudentID());

        if (latest != null) {
            String latestLevel = (latest.getReadinessLevel() != null) ? latest.getReadinessLevel().trim() : "";
            String latestComments = (latest.getPersonalComments() != null) ? latest.getPersonalComments().trim() : "";

            boolean isUnchanged = latestLevel.equals(cleanLevel)
                    && latest.isExamReady() == isExamReady
                    && latestComments.equals(cleanComments);

            if (isUnchanged) {
                return false;
            }
        }

        StudentProgress progress = new StudentProgress(
            progressCounter++,
            LocalDateTime.now(),
            cleanLevel,
            isExamReady,
            cleanComments,
            student,
            courseGroup,
            teacher
        );
        studentsProgress.add(progress);
        return true;
    }
}