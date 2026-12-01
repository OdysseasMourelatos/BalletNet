package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.Teacher;

public class CourseGroupDAO {
    
    public List<CourseGroup> getCourseGroupsByTeacher(Teacher teacher) {
        List<CourseGroup> groups = new ArrayList<>();
        for (CourseGroup courseGroup: courseGroups) {
            List<Teacher> teachers = courseGroup.getTeachers();
            for (Teacher t: teachers) {
                if (t.getTeacherID() == teacher.getTeacherID()) {
                    groups.add(courseGroup);
                    break;
                }
            }
        }
        return groups;
    }

    public Set<Integer> getStudentsByTeacher(Teacher teacher) throws Exception{
        Set<Integer> uniqueStudentIds = new HashSet<>();
        
        if (teacher == null) return uniqueStudentIds;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = """
                SELECT DISTINCT student_id
                FROM teacher_course_groups
                INNER JOIN student_enrollments 
                    ON teacher_course_groups.group_id = student_enrollments.group_id
                WHERE teacher_id = ?;
        """;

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

    public CourseGroup getCourseGroupByGroupID(int groupID) {
        for (CourseGroup group: getCourseGroups()) {
            if (group.getGroupID() == groupID) {
                return group;
            }
        }
        return null;
    }

    public boolean checkTeacherGroup(Teacher teacher, int groupID) throws Exception {
        if (teacher == null || groupID <= 0) {
            return false;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = """
                SELECT 1
                FROM teacher_course_groups
                WHERE teacher_id = ? AND group_id = ?
                LIMIT 1
        """;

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
}