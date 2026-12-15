package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Teacher;

/**
 * Data Access Object (DAO) for the student's "View Personal Schedule" page.
 * Queries MySQL via JDBC to retrieve the course groups a student is enrolled in
 * along with their weekly scheduled sessions.
 */
public class StudentScheduleDAO {

    /**
     * Retrieves all course groups in which the given student is enrolled, populated with their assigned teachers.
     * The {@code students} list on each {@link CourseGroup} is left empty as it is not needed in this view.
     *
     * @param studentID the student's ID
     * @return a list of {@link CourseGroup} objects ordered by {@code group_id}
     * @throws Exception if a database access error occurs
     */
    public List<CourseGroup> getCourseGroupsByStudent(int studentID) throws Exception {
        List<CourseGroup> groups = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sqlGroups = "SELECT cg.group_id, cg.level, cg.capacity " +
                "FROM student_enrollments se " +
                "INNER JOIN course_groups cg ON cg.group_id = se.group_id " +
                "WHERE se.student_id = ? " +
                "ORDER BY cg.group_id; ";

        String sqlTeachers = "SELECT u.user_id, u.username, u.first_name, u.last_name, u.email, " +
                "t.teacher_id, t.specialization " +
                "FROM teacher_course_groups tcg " +
                "INNER JOIN teachers t ON t.teacher_id = tcg.teacher_id " +
                "INNER JOIN users u ON u.user_id = t.user_id " +
                "WHERE tcg.group_id = ? ";

        try {
            con = db.getConnection();

            PreparedStatement stmtGroups = con.prepareStatement(sqlGroups);
            stmtGroups.setInt(1, studentID);
            ResultSet rsGroups = stmtGroups.executeQuery();

            while (rsGroups.next()) {
                int groupID = rsGroups.getInt("group_id");

                List<Teacher> teachers = new ArrayList<>();
                PreparedStatement stmtTeachers = con.prepareStatement(sqlTeachers);
                stmtTeachers.setInt(1, groupID);
                ResultSet rsTeachers = stmtTeachers.executeQuery();
                while (rsTeachers.next()) {
                    teachers.add(buildTeacher(rsTeachers));
                }
                rsTeachers.close();
                stmtTeachers.close();

                groups.add(new CourseGroup(groupID,
                        rsGroups.getString("level"),
                        rsGroups.getInt("capacity"),
                        new ArrayList<>(),
                        teachers));
            }

            rsGroups.close();
            stmtGroups.close();

            return groups;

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
     * Retrieves the weekly class schedule across all course groups in which the student is enrolled,
     * ordered chronologically by Greek day of the week (Monday through Sunday) and start time.
     *
     * @param studentID the student's ID
     * @return a list of {@link ScheduledSession} entries for the student
     * @throws Exception if a database access error occurs
     */
    public List<ScheduledSession> getSessionsByStudent(int studentID) throws Exception {
        List<ScheduledSession> sessions = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sql = "SELECT ss.session_id, ss.day_of_week, ss.start_time, ss.end_time, " +
                "ss.room_name, ss.is_substitution, " +
                "cg.group_id, cg.level, cg.capacity, " +
                "u.user_id, u.username, u.first_name, u.last_name, u.email, " +
                "t.teacher_id, t.specialization " +
                "FROM student_enrollments se " +
                "INNER JOIN scheduled_sessions ss ON ss.group_id = se.group_id " +
                "INNER JOIN course_groups cg ON cg.group_id = ss.group_id " +
                "INNER JOIN teachers t ON t.teacher_id = ss.teacher_id " +
                "INNER JOIN users u ON u.user_id = t.user_id " +
                "WHERE se.student_id = ? " +
                "ORDER BY FIELD(ss.day_of_week, 'Δευτέρα', 'Τρίτη', 'Τετάρτη', 'Πέμπτη', " +
                "'Παρασκευή', 'Σάββατο', 'Κυριακή'), ss.start_time; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, studentID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CourseGroup group = new CourseGroup(
                        rs.getInt("group_id"),
                        rs.getString("level"),
                        rs.getInt("capacity"),
                        new ArrayList<>(),
                        new ArrayList<>());

                Teacher teacher = buildTeacher(rs);

                Time start = rs.getTime("start_time");
                Time end = rs.getTime("end_time");
                LocalTime startTime = (start != null) ? start.toLocalTime() : null;
                LocalTime endTime = (end != null) ? end.toLocalTime() : null;

                sessions.add(new ScheduledSession(
                        rs.getInt("session_id"),
                        rs.getString("day_of_week"),
                        startTime,
                        endTime,
                        rs.getString("room_name"),
                        rs.getBoolean("is_substitution"),
                        group,
                        teacher));
            }

            rs.close();
            stmt.close();

            return sessions;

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
     * Maps a {@link ResultSet} row to a {@link Teacher} domain object without loading the password hash.
     */
    private Teacher buildTeacher(ResultSet rs) throws Exception {
        return new Teacher(
                rs.getInt("user_id"),
                rs.getString("username"),
                null,
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getInt("teacher_id"),
                rs.getString("specialization"));
    }
}