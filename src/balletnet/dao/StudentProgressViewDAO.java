package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

/**
 * DAO για τη σελίδα "View Syllabus & Personal Progress" της μαθήτριας.
 * Όλα τα queries είναι ανά μαθήτρια (studentID) και ανά τμήμα (groupID).
 * Η πρόοδος της ύλης του τμήματος διαβάζεται από το υπάρχον SyllabusProgressDAO.
 */
public class StudentProgressViewDAO {

    /** Μία γραμμή του "Αναλυτικού Ημερολογίου Παρουσιών". */
    public static class AttendanceRecord {
        private final LocalDate sessionDate;
        private final boolean substitution;
        private final boolean present;

        public AttendanceRecord(LocalDate sessionDate, boolean substitution, boolean present) {
            this.sessionDate = sessionDate;
            this.substitution = substitution;
            this.present = present;
        }

        public LocalDate getSessionDate() { return sessionDate; }
        public boolean isSubstitution() { return substitution; }
        public boolean isPresent() { return present; }
    }

    /**
     * Το ιστορικό αξιολογήσεων της μαθήτριας στο τμήμα, πιο πρόσφατη πρώτη.
     * Το στοιχείο 0 της λίστας είναι η τελευταία αξιολόγηση.
     */
    public List<StudentProgress> getProgressHistoryByStudent(Student student, CourseGroup courseGroup) throws Exception {
        List<StudentProgress> history = new ArrayList<>();
        if (student == null || courseGroup == null) {
            return history;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sql = "SELECT sp.progress_id, sp.evaluated_at, sp.readiness_level, sp.is_exam_ready, " +
                "sp.personal_comments, sp.teacher_id, t.specialization, " +
                "u.user_id, u.username, u.first_name, u.last_name, u.email " +
                "FROM student_progress sp " +
                "LEFT JOIN teachers t ON t.teacher_id = sp.teacher_id " +
                "LEFT JOIN users u ON u.user_id = t.user_id " +
                "WHERE sp.student_id = ? AND sp.group_id = ? " +
                "ORDER BY sp.evaluated_at DESC, sp.progress_id DESC; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, student.getStudentID());
            stmt.setInt(2, courseGroup.getGroupID());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Teacher teacher = null;
                if (rs.getObject("teacher_id") != null && rs.getObject("user_id") != null) {
                    teacher = new Teacher(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            null, // δεν διαβάζουμε ποτέ τον κωδικό της διδάσκουσας
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email"),
                            rs.getInt("teacher_id"),
                            rs.getString("specialization"));
                }

                Timestamp ts = rs.getTimestamp("evaluated_at");
                LocalDateTime evaluatedAt = (ts != null) ? ts.toLocalDateTime() : null;

                history.add(new StudentProgress(
                        rs.getInt("progress_id"),
                        evaluatedAt,
                        rs.getString("readiness_level"),
                        rs.getBoolean("is_exam_ready"),
                        rs.getString("personal_comments"),
                        student,
                        courseGroup,
                        teacher));
            }

            rs.close();
            stmt.close();

            return history;

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Παρουσίες της μαθήτριας στο τμήμα: {attended, total}.
     * Μετράνε μόνο οι συνεδρίες από την ημερομηνία εγγραφής και μετά
     * (ίδιος κανόνας με το CompletedSessionDAO).
     */
    public int[] getAttendanceSummary(int studentID, int groupID) throws Exception {
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sql = "SELECT COUNT(cs.completed_session_id) AS total, " +
                "COUNT(sa.student_id) AS attended " +
                "FROM student_enrollments se " +
                "LEFT JOIN completed_sessions cs " +
                "ON cs.group_id = se.group_id " +
                "AND se.enrollment_date <= DATE(cs.session_date) " +
                "LEFT JOIN session_attendance sa " +
                "ON sa.completed_session_id = cs.completed_session_id " +
                "AND sa.student_id = se.student_id " +
                "WHERE se.student_id = ? AND se.group_id = ?; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, studentID);
            stmt.setInt(2, groupID);
            ResultSet rs = stmt.executeQuery();

            int attended = 0;
            int total = 0;
            if (rs.next()) {
                attended = rs.getInt("attended");
                total = rs.getInt("total");
            }

            rs.close();
            stmt.close();

            return new int[] { attended, total };

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Αναλυτικό ημερολόγιο παρουσιών (πιο πρόσφατη συνεδρία πρώτη):
     * για κάθε ολοκληρωμένη συνεδρία από την ημερομηνία εγγραφής, αν ήταν παρούσα.
     */
    public List<AttendanceRecord> getAttendanceHistory(int studentID, int groupID) throws Exception {
        List<AttendanceRecord> records = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sql = "SELECT cs.session_date, cs.is_substitution, " +
                "(sa.student_id IS NOT NULL) AS present " +
                "FROM student_enrollments se " +
                "INNER JOIN completed_sessions cs " +
                "ON cs.group_id = se.group_id " +
                "AND se.enrollment_date <= DATE(cs.session_date) " +
                "LEFT JOIN session_attendance sa " +
                "ON sa.completed_session_id = cs.completed_session_id " +
                "AND sa.student_id = se.student_id " +
                "WHERE se.student_id = ? AND se.group_id = ? " +
                "ORDER BY cs.session_date DESC; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, studentID);
            stmt.setInt(2, groupID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(new AttendanceRecord(
                        rs.getDate("session_date").toLocalDate(),
                        rs.getBoolean("is_substitution"),
                        rs.getBoolean("present")));
            }

            rs.close();
            stmt.close();

            return records;

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Η επόμενη προγραμματισμένη εξέταση του τμήματος (null αν δεν υπάρχει).
     *
     * ΠΡΟΣΟΧΗ: το ExamSessionDAO είναι ακόμα in-memory (στατική λίστα), και από εκεί
     * διαβάζει και η γραμματεία. Έτσι η μαθήτρια βλέπει ό,τι ορίζει η γραμματεία.
     * Όταν το ExamSessionDAO περάσει σε SQL, αλλάζει μόνο αυτή η μέθοδος.
     */
    public ExamSession getUpcomingExam(int groupID) {
        LocalDate today = LocalDate.now();
        ExamSessionDAO examSessionDAO = new ExamSessionDAO();

        // Η getAllExamSessions() επιστρέφει τη λίστα ταξινομημένη ανά ημερομηνία και ώρα.
        for (ExamSession exam : examSessionDAO.getAllExamSessions()) {
            if (exam.getCourseGroup() != null
                    && exam.getCourseGroup().getGroupID() == groupID
                    && exam.getExamDate() != null
                    && !exam.getExamDate().isBefore(today)) {
                return exam;
            }
        }
        return null;
    }
}
