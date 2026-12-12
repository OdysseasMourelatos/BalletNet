package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import balletnet.models.CourseGroup;
import balletnet.models.Enrollment;
import balletnet.models.Student;
import java.text.Collator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EnrollmentDAO {

    private static final List<Enrollment> enrollments = new ArrayList<>();

    public Map<Integer, LocalDate> getEnrollmentDatesByCourseGroup(CourseGroup courseGroup) throws Exception {

        Map<Integer, LocalDate> enrollmentDates = new HashMap<>();
        if (courseGroup == null) {
            return enrollmentDates;
        }
		DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT student_id, enrollment_date FROM student_enrollments WHERE group_id=?;";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setInt(1, courseGroup.getGroupID());

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) { 
                Date sqlDate = rs.getDate("enrollment_date");
                if (sqlDate != null) {
                    enrollmentDates.put(rs.getInt("student_id"), sqlDate.toLocalDate());
                }
            }
            rs.close();
            stmt.close();

            return enrollmentDates;

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            // Close the connection
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }       
	}

    public List<Enrollment> getEnrollmentsByStudent(int studentID) {
        List<Enrollment> result = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getStudent() != null && e.getStudent().getStudentID() == studentID) {
                result.add(e);
            }
        }
        return result;
    }

    public boolean enrollStudent(Student student, CourseGroup group, LocalDate enrollmentDate) {
        if (student == null || group == null || enrollmentDate == null || !group.hasAvailableCapacity()) {
            return false;
        }
        for (Enrollment e : enrollments) {
            if (e != null && e.getStudent() != null && e.getCourseGroup() != null
                    && e.getStudent().getStudentID() == student.getStudentID()
                    && e.getCourseGroup().getGroupID() == group.getGroupID()) {
                return false;
            }
        }
        enrollments.add(new Enrollment(student, group, enrollmentDate));
        if (group.getStudents().stream().noneMatch(s -> s != null && s.getStudentID() == student.getStudentID())) {
            group.getStudents().add(student);
            Collator greekCollator = Collator.getInstance(new Locale("el", "GR"));
            Comparator<Student> byName = Comparator
                    .comparing(Student::getFirstName, Comparator.nullsLast(greekCollator))
                    .thenComparing(Student::getLastName, Comparator.nullsLast(greekCollator));
            group.getStudents().sort(byName);
        }
        return true;
    }

    public boolean unenrollStudent(int studentID, int groupID) {
        boolean removed = enrollments.removeIf(e
                -> e.getStudent() != null && e.getStudent().getStudentID() == studentID
                && e.getCourseGroup() != null && e.getCourseGroup().getGroupID() == groupID
        );
        if (removed) {
            try {
                CourseGroup group = new CourseGroupDAO().getCourseGroupByGroupID(groupID);
                if (group != null) {
                    group.getStudents().removeIf(s -> s.getStudentID() == studentID);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return removed;
    }
}
