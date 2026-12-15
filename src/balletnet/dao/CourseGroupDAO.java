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

public class CourseGroupDAO {

    private static final List<CourseGroup> courseGroups = new ArrayList<>();

    public List<CourseGroup> getCourseGroups() {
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
            e.printStackTrace();
            return courseGroups;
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
            try {
                CourseGroup fullGroup = getCourseGroupByGroupID(groupId);
                if (fullGroup != null) {
                    groups.add(fullGroup);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return groups.isEmpty() ? courseGroups : groups;
    }

    public List<CourseGroup> getCourseGroupsByTeacher(Teacher teacher) throws Exception{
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

    public Set<Integer> getStudentsByTeacher(Teacher teacher) throws Exception{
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

    public CourseGroup getCourseGroupByGroupID(int groupID) throws Exception {
        if (groupID <= 0) return null;

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sqlGroup = "SELECT level, capacity " +
                "FROM course_groups " +
                "WHERE group_id = ? " +
                "LIMIT 1; ";

        String sqlStudents = "SELECT u.user_id, u.username, u.password, u.first_name, u.last_name, u.email, " +
                "s.student_id, s.age " +
                "FROM student_enrollments se " +
                "INNER JOIN students s ON s.student_id = se.student_id " +
                "INNER JOIN users u ON u.user_id = s.user_id " +
                "WHERE se.group_id = ? " +
                "ORDER BY first_name; ";

        String sqlTeachers = "SELECT u.user_id, u.username, u.password, u.first_name, u.last_name, u.email, " +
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
                        rsStudents.getString("password"),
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
                        rsTeachers.getString("password"),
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

    public boolean assignTeacherToGroup(Teacher teacher, CourseGroup group) {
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

    public boolean removeTeacherFromGroup(int teacherID, int groupID) {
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
