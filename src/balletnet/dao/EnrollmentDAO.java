package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import balletnet.models.CourseGroup;
import balletnet.models.Enrollment;
import balletnet.models.Student;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object (DAO) for managing student enrollments in course groups
 * (mapped to the {@code student_enrollments} table).
 */
public class EnrollmentDAO {

    /**
     * Retrieves a map of {@code student_id} to {@code enrollment_date} for all students
     * currently enrolled in the specified course group.
     *
     * @param courseGroup the course group whose enrollment dates are queried
     * @return a map keyed by {@code studentID} with their corresponding {@link LocalDate} enrollment date;
     *         empty map if {@code courseGroup} is {@code null}
     * @throws Exception if a database access error occurs
     */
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

    /**
     * Retrieves all course group enrollments for a specific student, ordered by {@code group_id}.
     *
     * @param studentID the student's ID
     * @return a list of {@link Enrollment} records for the student
     */
    public List<Enrollment> getEnrollmentsByStudent(int studentID) {
        List<Enrollment> result = new ArrayList<>();
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT cg.group_id, cg.level, cg.capacity, se.enrollment_date " +
                "FROM student_enrollments se " +
                "INNER JOIN course_groups cg ON cg.group_id = se.group_id " +
                "WHERE se.student_id = ? " +
                "ORDER BY cg.group_id;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, studentID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CourseGroup group = new CourseGroup(
                        rs.getInt("group_id"),
                        rs.getString("level"),
                        rs.getInt("capacity"),
                        null,
                        null
                );
                Date sqlDate = rs.getDate("enrollment_date");
                LocalDate enrollmentDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                result.add(new Enrollment(null, group, enrollmentDate));
            }
            rs.close();
            stmt.close();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        return result;
    }

    /**
     * Enrolls a student in a course group with the specified enrollment date,
     * after verifying available group capacity and ensuring no duplicate enrollment exists.
     *
     * @param student        the student to enroll
     * @param group          the target course group
     * @param enrollmentDate the effective date of enrollment
     * @return {@code true} if the enrollment was inserted; {@code false} if validation fails, the group is full, or already enrolled
     */
    public boolean enrollStudent(Student student, CourseGroup group, LocalDate enrollmentDate) {
        if (student == null || group == null || enrollmentDate == null || !group.hasAvailableCapacity()) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String checkSql = "SELECT COUNT(*) FROM student_enrollments WHERE student_id = ? AND group_id = ?;";
        String insertSql = "INSERT INTO student_enrollments (student_id, group_id, enrollment_date) VALUES (?, ?, ?);";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();

            PreparedStatement checkStmt = con.prepareStatement(checkSql);
            checkStmt.setInt(1, student.getStudentID());
            checkStmt.setInt(2, group.getGroupID());
            ResultSet rs = checkStmt.executeQuery();
            boolean exists = rs.next() && rs.getInt(1) > 0;
            rs.close();
            checkStmt.close();

            if (exists) {
                return false;
            }

            PreparedStatement insertStmt = con.prepareStatement(insertSql);
            insertStmt.setInt(1, student.getStudentID());
            insertStmt.setInt(2, group.getGroupID());
            insertStmt.setDate(3, Date.valueOf(enrollmentDate));
            int rows = insertStmt.executeUpdate();
            insertStmt.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Removes a student's enrollment from a specified course group.
     *
     * @param studentID the student's ID
     * @param groupID   the course group's ID
     * @return {@code true} if the enrollment record was deleted; {@code false} otherwise
     */
    public boolean unenrollStudent(int studentID, int groupID) {
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "DELETE FROM student_enrollments WHERE student_id = ? AND group_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, studentID);
            stmt.setInt(2, groupID);
            int rows = stmt.executeUpdate();
            stmt.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
