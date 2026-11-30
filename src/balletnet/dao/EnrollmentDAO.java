package balletnet.dao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import balletnet.models.CourseGroup;
import balletnet.models.Enrollment;
import balletnet.models.Student;

public class EnrollmentDAO {

    private static final List<Enrollment> enrollments = new ArrayList<>();

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();

        LocalDate termStart = LocalDate.of(2026, 11, 1);

        // Group 1: Intermediate Foundation (10 μαθήτριες)
        CourseGroup group1 = groups.get(0);
        for (Student st : group1.getStudents()) {
            // Η #STU-10 (studentID == 10) γράφτηκε πρόσφατα (20/11/2026 -> πρόλαβε τα 2 τελευταία μαθήματα)
            LocalDate enrDate = (st.getStudentID() == 10) ? LocalDate.of(2026, 11, 20) : termStart;
            enrollments.add(new Enrollment(st, group1, enrDate));
        }

        // Group 2: Grade 3 Ballet (8 μαθήτριες)
        CourseGroup group2 = groups.get(1);
        for (Student st : group2.getStudents()) {
            // Η 7η νέα μαθήτρια του Group 2 (studentID == 17) γράφτηκε πρόσφατα (25/11/2026 -> πρόλαβε το τελευταίο μάθημα)
            LocalDate enrDate = (st.getStudentID() == 17) ? LocalDate.of(2026, 11, 25) : termStart;
            enrollments.add(new Enrollment(st, group2, enrDate));
        }

        // Group 3: Pre-Primary in Dance (όσες μαθήτριες είναι γραμμένες, αν υπάρχουν)
        CourseGroup group3 = groups.get(2);
        if (group3.getStudents() != null) {
            for (Student st : group3.getStudents()) {
                enrollments.add(new Enrollment(st, group3, termStart));
            }
        }
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollments;
    }

    public Map<Integer, LocalDate> getEnrollmentDatesByCourseGroup(CourseGroup courseGroup) {
        Map<Integer, LocalDate> enrollmentDates = new HashMap<>();
        if (courseGroup == null) {
            return enrollmentDates;
        }
        for (Enrollment e : enrollments) {
            if (e.getCourseGroup() != null &&
                e.getStudent() != null &&
                e.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {
                enrollmentDates.put(e.getStudent().getStudentID(), e.getEnrollmentDate());
            }
        }
        return enrollmentDates;
    }
}