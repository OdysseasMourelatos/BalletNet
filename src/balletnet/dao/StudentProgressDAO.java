package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressDAO {
    
    public Map<Integer, List<StudentProgress>> getStudentsHistoryProgressByCourseGroup(CourseGroup courseGroup) throws Exception {
        Map<Integer, List<StudentProgress>> studentsHistoryProgress = new HashMap<>();
        if (courseGroup == null) {
            return studentsHistoryProgress;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = "SELECT * " +
                "FROM student_progress sp " +
                "LEFT JOIN teachers t " +
                "ON sp.teacher_id = t.teacher_id " +
                "LEFT JOIN users u " +
                "ON u.user_id = t.user_id " +
                "WHERE group_id = ? " +
                "ORDER BY student_id, evaluated_at DESC ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setInt(1, courseGroup.getGroupID());

            ResultSet rs = stmt.executeQuery();

            Map<Integer, Student> studentsMap = new HashMap<>();
            if (courseGroup.getStudents() != null) {
                for (Student s : courseGroup.getStudents()) {
                    if (s != null) {
                        studentsMap.put(s.getStudentID(), s);
                    }
                }
            }

            while (rs.next()) {       
                Teacher teacher = null;
                if (rs.getObject("teacher_id") != null) {
                    teacher = new Teacher(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getInt("teacher_id"),
                        rs.getString("specialization")
                    );
                }

                int studentID = rs.getInt("student_id");
                Student student = studentsMap.get(studentID);
                
                Timestamp ts = rs.getTimestamp("evaluated_at");
                LocalDateTime evaluatedAt = (ts != null) ? ts.toLocalDateTime() : null;

                int progressID = rs.getInt("progress_id");
                String readinessLevel = rs.getString("readiness_level");
                boolean isExamReady = rs.getBoolean("is_exam_ready");
                String personalComments = rs.getString("personal_comments");

                StudentProgress progress = new StudentProgress(progressID, evaluatedAt, readinessLevel, isExamReady, personalComments, student, courseGroup, teacher);
                studentsHistoryProgress.computeIfAbsent(studentID, k -> new ArrayList<>()).add(progress);
            }

            rs.close();
            stmt.close();

            return studentsHistoryProgress;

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

    public Map<Integer, StudentProgress> getStudentsLatestProgressByCourseGroup(Map<Integer, List<StudentProgress>> history) {
        Map<Integer, StudentProgress> latestStudentsProgress = new HashMap<>();
        if (history == null) {
            return latestStudentsProgress;
        }

        for (Map.Entry<Integer, List<StudentProgress>> entry : history.entrySet()) {
            List<StudentProgress> list = entry.getValue();
            if (list != null && !list.isEmpty()) {
                latestStudentsProgress.put(entry.getKey(), list.get(0));
            }
        }
    
        return latestStudentsProgress;
    }

    public int getNumberOfStudentsReadyForExam(Map<Integer, StudentProgress> studentsLatestProgress) {
        int totalReady = 0;
        if (studentsLatestProgress == null) {
            return totalReady;
        }
        for (StudentProgress sp : studentsLatestProgress.values()) {
            if (sp != null && sp.isExamReady()) {
                totalReady++;
            }
        }
        return totalReady;
    }

    public boolean addStudentProgress(String readinessLevel, String personalComments, boolean isExamReady,
                                      Student student, CourseGroup courseGroup, Teacher teacher) throws Exception {
        if (student == null || courseGroup == null || teacher == null) {
            return false;
        }

        String cleanLevel = (readinessLevel != null) ? readinessLevel.trim() : "";
        String cleanComments = (personalComments != null) ? personalComments.trim() : "";

        if (cleanLevel.isEmpty()) {
            return false;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = "SELECT readiness_level, is_exam_ready, personal_comments " +
                "FROM student_progress " +
                "WHERE student_id = ? " +
                "AND group_id = ? " +
                "ORDER BY evaluated_at DESC " +
                "LIMIT 1; ";

        try {
             // Establish a database connection.
            con = db.getConnection();

			// Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);
			stmt.setInt(1, student.getStudentID());
			stmt.setInt(2, courseGroup.getGroupID());

			// Execute the update.
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String dbLatestLevel = rs.getString("readiness_level");
                String dbLatestComments = rs.getString("personal_comments");
                boolean dbIsExamReady = rs.getBoolean("is_exam_ready");

                String latestLevel = (dbLatestLevel != null) ? dbLatestLevel.trim() : "";
                String latestComments = (dbLatestComments != null) ? dbLatestComments.trim() : "";

                boolean isUnchanged = latestLevel.equals(cleanLevel)
                        && dbIsExamReady == isExamReady
                        && latestComments.equals(cleanComments);

                if (isUnchanged) {
                    rs.close();
                    stmt.close();
                    return false;
                }
            }

            rs.close();
            stmt.close();

            String sql_insert = "INSERT INTO student_progress (student_id, group_id, teacher_id, readiness_level, is_exam_ready, personal_comments, evaluated_at)"
                            + " VALUES (?, ?, ?, ?, ?, ?, ?);";

			// Prepare the parameterized SQL query
            PreparedStatement stmt_insert = con.prepareStatement(sql_insert);
			stmt_insert.setInt(1, student.getStudentID());
			stmt_insert.setInt(2, courseGroup.getGroupID());
			stmt_insert.setInt(3, teacher.getTeacherID());
            stmt_insert.setString(4, cleanLevel);
            stmt_insert.setBoolean(5, isExamReady);
            stmt_insert.setString(6, cleanComments);
            stmt_insert.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));

			// Execute the update.
            stmt_insert.executeUpdate();

            // Close PreparedStatement 
			stmt_insert.close();

            return true;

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
}