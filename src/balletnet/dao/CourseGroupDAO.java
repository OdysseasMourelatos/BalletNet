package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.Teacher;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data Access Object (DAO) for managing course groups, their enrolled students,
 * and assigned teachers (mapped to {@code course_groups}, {@code student_enrollments},
 * and {@code teacher_course_groups}).
 */
public class CourseGroupDAO {

    /**
     * Retrieves all course groups from the database, each fully populated with its
     * enrolled students and assigned teachers, ordered by {@code group_id}.
     *
     * @return a list of all {@link CourseGroup} objects
     * @throws Exception if a database access error occurs
     */
    public List<CourseGroup> getCourseGroups() throws Exception {
        List<Integer> groupIds = new ArrayList<>();
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT group_id FROM course_groups ORDER BY group_id;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                groupIds.add(rs.getInt("group_id"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        List<CourseGroup> groups = new ArrayList<>();
        for (Integer groupId : groupIds) {
            CourseGroup fullGroup = getCourseGroupByGroupID(groupId);
            if (fullGroup != null) {
                groups.add(fullGroup);
            }
        }
        return groups;
    }

    /**
     * Retrieves the lightweight list of course groups assigned to a specific teacher
     * (without loading each group's full student or teacher lists).
     *
     * @param teacher the teacher whose assigned course groups are queried
     * @return a list of {@link CourseGroup} objects ordered by {@code group_id}; empty list if {@code teacher} is {@code null}
     * @throws Exception if a database access error occurs
     */
    public List<CourseGroup> getCourseGroupsByTeacher(Teacher teacher) throws Exception {
        List<CourseGroup> groups = new ArrayList<>();

        if (teacher == null) return groups;

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT cg.group_id, level, capacity " +
                "FROM course_groups cg " +
                "INNER JOIN teacher_course_groups tcg ON tcg.group_id = cg.group_id " +
                "WHERE teacher_id = ? " +
                "ORDER BY cg.group_id; ";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setInt(1, teacher.getTeacherID());

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                groups.add(new CourseGroup(rs.getInt("group_id"), rs.getString("level"), rs.getInt("capacity"), null, null));
            }
            rs.close();
            stmt.close();

            return groups;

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
     * Retrieves the set of distinct {@code student_id}s enrolled across all course groups
     * taught by the specified teacher.
     *
     * @param teacher the teacher whose students are queried
     * @return a {@link Set} of unique student IDs; empty set if {@code teacher} is {@code null}
     * @throws Exception if a database access error occurs
     */
    public Set<Integer> getStudentsByTeacher(Teacher teacher) throws Exception {
        Set<Integer> uniqueStudentIds = new HashSet<>();

        if (teacher == null) return uniqueStudentIds;

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT DISTINCT student_id " +
                "FROM teacher_course_groups " +
                "INNER JOIN student_enrollments " +
                "ON teacher_course_groups.group_id = student_enrollments.group_id " +
                "WHERE teacher_id = ?; ";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setInt(1, teacher.getTeacherID());

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                uniqueStudentIds.add(rs.getInt("student_id"));
            }
            rs.close();
            stmt.close();

            return uniqueStudentIds;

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
     * Retrieves a single course group by its {@code groupID}, fully populated with
     * its enrolled {@link Student}s (ordered by first name) and assigned {@link Teacher}s.
     *
     * @param groupID the course group's ID
     * @return the populated {@link CourseGroup}, or {@code null} if not found or {@code groupID <= 0}
     * @throws Exception if a database access error occurs
     */
    public CourseGroup getCourseGroupByGroupID(int groupID) throws Exception {
        if (groupID <= 0) return null;

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sqlGroup = "SELECT level, capacity " +
                "FROM course_groups " +
                "WHERE group_id = ? " +
                "LIMIT 1; ";

        String sqlStudents = "SELECT u.user_id, u.username, u.first_name, u.last_name, u.email, " +
                "s.student_id, s.age " +
                "FROM student_enrollments se " +
                "INNER JOIN students s ON s.student_id = se.student_id " +
                "INNER JOIN users u ON u.user_id = s.user_id " +
                "WHERE se.group_id = ? " +
                "ORDER BY first_name; ";

        String sqlTeachers = "SELECT u.user_id, u.username, u.first_name, u.last_name, u.email, " +
                "t.teacher_id, t.specialization " +
                "FROM teacher_course_groups tcg " +
                "INNER JOIN teachers t ON t.teacher_id = tcg.teacher_id " +
                "INNER JOIN users u ON u.user_id = t.user_id " +
                "WHERE tcg.group_id = ? ";

        try {
            con = db.getConnection();

            PreparedStatement stmtGroup = con.prepareStatement(sqlGroup);
            stmtGroup.setInt(1, groupID);
            ResultSet rsGroup = stmtGroup.executeQuery();

            if (!rsGroup.next()) {
                rsGroup.close();
                stmtGroup.close();
                return null;
            }

            String level = rsGroup.getString("level");
            int capacity = rsGroup.getInt("capacity");
            rsGroup.close();
            stmtGroup.close();


            List<Student> students = new ArrayList<>();
            PreparedStatement stmtStudents = con.prepareStatement(sqlStudents);
            stmtStudents.setInt(1, groupID);
            ResultSet rsStudents = stmtStudents.executeQuery();

            while (rsStudents.next()) {
                students.add(new Student(
                        rsStudents.getInt("user_id"),
                        rsStudents.getString("username"),
                        null,
                        rsStudents.getString("first_name"),
                        rsStudents.getString("last_name"),
                        rsStudents.getString("email"),
                        rsStudents.getInt("student_id"),
                        rsStudents.getInt("age")
                ));
            }
            rsStudents.close();
            stmtStudents.close();


            List<Teacher> teachers = new ArrayList<>();
            PreparedStatement stmtTeachers = con.prepareStatement(sqlTeachers);
            stmtTeachers.setInt(1, groupID);
            ResultSet rsTeachers = stmtTeachers.executeQuery();

            while (rsTeachers.next()) {
                teachers.add(new Teacher(
                        rsTeachers.getInt("user_id"),
                        rsTeachers.getString("username"),
                        null,
                        rsTeachers.getString("first_name"),
                        rsTeachers.getString("last_name"),
                        rsTeachers.getString("email"),
                        rsTeachers.getInt("teacher_id"),
                        rsTeachers.getString("specialization")
                ));
            }
            rsTeachers.close();
            stmtTeachers.close();

            return new CourseGroup(groupID, level, capacity, students, teachers);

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
     * Verifies whether a given teacher is assigned to the specified course group.
     *
     * @param teacher the teacher to verify
     * @param groupID the course group's ID
     * @return {@code true} if the assignment exists in {@code teacher_course_groups}; {@code false} otherwise
     * @throws Exception if a database access error occurs
     */
    public boolean checkTeacherGroup(Teacher teacher, int groupID) throws Exception {
        if (teacher == null || groupID <= 0) {
            return false;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT 1 " +
                "FROM teacher_course_groups " +
                "WHERE teacher_id = ? AND group_id = ? " +
                "LIMIT 1; ";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setInt(1, teacher.getTeacherID());
            stmt.setInt(2, groupID);

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            boolean exists = rs.next();
            rs.close();
            stmt.close();
            return exists;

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
     * Searches a loaded {@link CourseGroup}'s student list for a student with the matching {@code studentID}.
     *
     * @param studentID   the student's ID
     * @param courseGroup the course group containing the student list
     * @return the matching {@link Student}, or {@code null} if not found
     */
    public Student getStudentByStudentID(int studentID, CourseGroup courseGroup) {
        if (courseGroup == null || courseGroup.getStudents() == null) {
            return null;
        }
        for (Student student : courseGroup.getStudents()) {
            if (student != null && studentID == student.getStudentID()) {
                return student;
            }
        }
        return null;
    }

    /**
     * Assigns a teacher to a course group in {@code teacher_course_groups},
     * preventing duplicate assignments.
     *
     * @param teacher the teacher to assign
     * @param group   the target course group
     * @return {@code true} if the assignment was inserted; {@code false} if invalid or already assigned
     * @throws Exception if a database access error occurs
     */
    public boolean assignTeacherToGroup(Teacher teacher, CourseGroup group) throws Exception {
        if (teacher == null || group == null) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String checkSql = "SELECT 1 FROM teacher_course_groups WHERE teacher_id = ? AND group_id = ? LIMIT 1;";
        String insertSql = "INSERT INTO teacher_course_groups (teacher_id, group_id) VALUES (?, ?);";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();

            PreparedStatement checkStmt = con.prepareStatement(checkSql);
            checkStmt.setInt(1, teacher.getTeacherID());
            checkStmt.setInt(2, group.getGroupID());
            ResultSet rs = checkStmt.executeQuery();
            boolean exists = rs.next();
            rs.close();
            checkStmt.close();

            if (exists) {
                return false;
            }

            PreparedStatement insertStmt = con.prepareStatement(insertSql);
            insertStmt.setInt(1, teacher.getTeacherID());
            insertStmt.setInt(2, group.getGroupID());
            int rows = insertStmt.executeUpdate();
            insertStmt.close();
            return rows > 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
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
     * Removes a teacher's assignment from a course group in {@code teacher_course_groups}.
     *
     * @param teacherID the teacher's ID
     * @param groupID   the course group's ID
     * @return {@code true} if the assignment row was deleted; {@code false} otherwise
     * @throws Exception if a database access error occurs
     */
    public boolean removeTeacherFromGroup(int teacherID, int groupID) throws Exception {
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "DELETE FROM teacher_course_groups WHERE teacher_id = ? AND group_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, teacherID);
            stmt.setInt(2, groupID);
            int rows = stmt.executeUpdate();
            stmt.close();
            return rows > 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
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
