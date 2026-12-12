package balletnet.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import balletnet.models.CompletedSession;
import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Student;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompletedSessionDAO {

    private static final List<CompletedSession> completedSessions = new ArrayList<>();
    private static int nextCompletedSessionId = 2001;

    public List<CompletedSession> getCompletedSessions() {
        return completedSessions;
    }

    public Map<Integer, List<Integer>> getAttendedAndTotalSessionsOfStudents(CourseGroup courseGroup) throws Exception{
        Map<Integer, List<Integer>> attendanceSummary = new HashMap<>();
        
        if (courseGroup == null) {
            return attendanceSummary;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = "SELECT se.student_id, " +
                "COUNT(sa.student_id) AS attended, " +
                "COUNT(cs.completed_session_id) AS total " +
                "FROM student_enrollments se " +
                "LEFT JOIN completed_sessions cs " +
                "ON cs.group_id = se.group_id " +
                "AND se.enrollment_date <= DATE(cs.session_date) " +
                "LEFT JOIN session_attendance sa " +
                "ON sa.completed_session_id = cs.completed_session_id " +
                "AND sa.student_id = se.student_id " +
                "WHERE se.group_id = ? " +
                "GROUP BY se.student_id; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setInt(1, courseGroup.getGroupID());

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                attendanceSummary.put(rs.getInt("student_id"), Arrays.asList(rs.getInt("attended"), rs.getInt("total")));
            }

            rs.close();
            stmt.close();

            return attendanceSummary;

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

    public List<CompletedSession> getCompletedSessionsByCourseGroup(int groupID) {
        List<CompletedSession> result = new ArrayList<>();
        DatabaseConnection db = null;
        Connection con = null;

        String sqlSessions = "SELECT cs.completed_session_id, cs.session_date, cs.is_substitution, " +
                "cg.group_id, cg.level, cg.capacity " +
                "FROM completed_sessions cs " +
                "INNER JOIN course_groups cg ON cg.group_id = cs.group_id " +
                "WHERE cs.group_id = ? " +
                "ORDER BY cs.session_date DESC;";

        String sqlAttendance = "SELECT sa.completed_session_id, " +
                "s.student_id, s.age, u.user_id, u.username, u.password, u.first_name, u.last_name, u.email " +
                "FROM session_attendance sa " +
                "INNER JOIN completed_sessions cs ON cs.completed_session_id = sa.completed_session_id " +
                "INNER JOIN students s ON s.student_id = sa.student_id " +
                "INNER JOIN users u ON u.user_id = s.user_id " +
                "WHERE cs.group_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();

            Map<Integer, List<Student>> presentBySession = new HashMap<>();
            PreparedStatement stmtAtt = con.prepareStatement(sqlAttendance);
            stmtAtt.setInt(1, groupID);
            ResultSet rsAtt = stmtAtt.executeQuery();
            while (rsAtt.next()) {
                int csId = rsAtt.getInt("completed_session_id");
                Student st = new Student(
                        rsAtt.getInt("user_id"),
                        rsAtt.getString("username"),
                        rsAtt.getString("password"),
                        rsAtt.getString("first_name"),
                        rsAtt.getString("last_name"),
                        rsAtt.getString("email"),
                        rsAtt.getInt("student_id"),
                        rsAtt.getInt("age")
                );
                presentBySession.computeIfAbsent(csId, k -> new ArrayList<>()).add(st);
            }
            rsAtt.close();
            stmtAtt.close();

            PreparedStatement stmtSess = con.prepareStatement(sqlSessions);
            stmtSess.setInt(1, groupID);
            ResultSet rsSess = stmtSess.executeQuery();
            while (rsSess.next()) {
                int csId = rsSess.getInt("completed_session_id");
                CourseGroup group = new CourseGroup(
                        rsSess.getInt("group_id"),
                        rsSess.getString("level"),
                        rsSess.getInt("capacity"),
                        null,
                        null
                );
                Date sqlDate = rsSess.getDate("session_date");
                LocalDate sessionDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                result.add(new CompletedSession(
                        csId,
                        sessionDate,
                        rsSess.getBoolean("is_substitution"),
                        group,
                        null,
                        presentBySession.get(csId)
                ));
            }
            rsSess.close();
            stmtSess.close();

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

        for (CompletedSession cs : completedSessions) {
            if (cs.getCourseGroup() != null && cs.getCourseGroup().getGroupID() == groupID) {
                result.add(cs);
            }
        }
        result.sort((a, b) -> b.getSessionDate().compareTo(a.getSessionDate()));
        return result;
    }

    public boolean recordOrUpdateCompletedSession(CourseGroup group, ScheduledSession scheduledSession,
            LocalDate sessionDate, boolean isSubstitution,
            List<Student> presentStudents, Integer editCompletedSessionID) {
        if (group == null || sessionDate == null) {
            return false;
        }

        for (CompletedSession cs : completedSessions) {
            if (cs.getCourseGroup() != null
                    && cs.getCourseGroup().getGroupID() == group.getGroupID()
                    && cs.getSessionDate().equals(sessionDate)) {
                if (editCompletedSessionID == null || cs.getCompletedSessionID() != editCompletedSessionID) {
                    return false;
                }
            }
        }

        if (editCompletedSessionID != null) {
            for (CompletedSession cs : completedSessions) {
                if (cs.getCompletedSessionID() == editCompletedSessionID) {
                    cs.setSessionDate(sessionDate);
                    cs.setSubstitution(isSubstitution);
                    cs.setPresentStudents(presentStudents != null ? presentStudents : new ArrayList<>());
                    return true;
                }
            }
            return false;
        }

        completedSessions.add(new CompletedSession(
                nextCompletedSessionId++, sessionDate, isSubstitution, group, scheduledSession,
                presentStudents != null ? presentStudents : new ArrayList<>()
        ));
        return true;
    }
}
