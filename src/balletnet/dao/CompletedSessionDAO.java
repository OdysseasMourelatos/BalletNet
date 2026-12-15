package balletnet.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import balletnet.models.CompletedSession;
import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Student;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object (DAO) for managing completed class sessions and student attendance records
 * (mapped to the {@code completed_sessions} and {@code session_attendance} tables).
 */
public class CompletedSessionDAO {

    /**
     * Computes the attended and total completed session counts for each enrolled student
     * in the specified course group. Only sessions occurring on or after each student's
     * {@code enrollment_date} are included in the totals.
     *
     * @param courseGroup the course group whose student attendance summary is queried
     * @return a map keyed by {@code studentID} containing a two-element list {@code [attended, total]};
     *         empty map if {@code courseGroup} is {@code null}
     * @throws Exception if a database access error occurs
     */
    public Map<Integer, List<Integer>> getAttendedAndTotalSessionsOfStudents(CourseGroup courseGroup) throws Exception {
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

    /**
     * Retrieves all completed class sessions for a specific course group, ordered by
     * {@code session_date} descending, each populated with its list of present {@link Student}s.
     *
     * @param groupID the course group's ID
     * @return a descending list of {@link CompletedSession} records
     * @throws Exception 
     */
    public List<CompletedSession> getCompletedSessionsByCourseGroup(int groupID) throws Exception {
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
     * Inserts a new completed session or updates an existing one along with its student attendance
     * records within a single database transaction. Prevents future dates and duplicate sessions
     * for the same course group on the same date.
     *
     * @param group                    the course group that held the session
     * @param scheduledSession         the optional linked weekly {@link ScheduledSession}
     * @param sessionDate              the date the session took place (must not be in the future)
     * @param isSubstitution           whether the session was taught by a substitute teacher
     * @param presentStudents          the list of students who attended the session
     * @param editCompletedSessionID   the ID of an existing record to update, or {@code null} to insert a new record
     * @return {@code true} if the session and attendance records were saved; {@code false} if validation fails,
     *         a duplicate date exists, or a database error occurs
     */
    public boolean recordOrUpdateCompletedSession(CourseGroup group, ScheduledSession scheduledSession,
            LocalDate sessionDate, boolean isSubstitution,
            List<Student> presentStudents, Integer editCompletedSessionID) {
        if (group == null || sessionDate == null || sessionDate.isAfter(LocalDate.now())) {
            return false;
        }

        DatabaseConnection db = null;
        Connection con = null;

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            con.setAutoCommit(false);

            String dupSql = (editCompletedSessionID == null)
                    ? "SELECT completed_session_id FROM completed_sessions WHERE group_id = ? AND session_date = ?;"
                    : "SELECT completed_session_id FROM completed_sessions WHERE group_id = ? AND session_date = ? AND completed_session_id <> ?;";
            PreparedStatement dupStmt = con.prepareStatement(dupSql);
            dupStmt.setInt(1, group.getGroupID());
            dupStmt.setDate(2, Date.valueOf(sessionDate));
            if (editCompletedSessionID != null) {
                dupStmt.setInt(3, editCompletedSessionID);
            }
            ResultSet dupRs = dupStmt.executeQuery();
            boolean duplicate = dupRs.next();
            dupRs.close();
            dupStmt.close();

            if (duplicate) {
                con.rollback();
                return false;
            }

            int targetId;
            if (editCompletedSessionID != null) {
                String updateSql = "UPDATE completed_sessions SET session_date = ?, is_substitution = ? WHERE completed_session_id = ? AND group_id = ?;";
                PreparedStatement updateStmt = con.prepareStatement(updateSql);
                updateStmt.setDate(1, Date.valueOf(sessionDate));
                updateStmt.setBoolean(2, isSubstitution);
                updateStmt.setInt(3, editCompletedSessionID);
                updateStmt.setInt(4, group.getGroupID());
                int updated = updateStmt.executeUpdate();
                updateStmt.close();

                if (updated == 0) {
                    con.rollback();
                    return false;
                }

                String delAttSql = "DELETE FROM session_attendance WHERE completed_session_id = ?;";
                PreparedStatement delAttStmt = con.prepareStatement(delAttSql);
                delAttStmt.setInt(1, editCompletedSessionID);
                delAttStmt.executeUpdate();
                delAttStmt.close();

                targetId = editCompletedSessionID;
            } else {
                String insertSql = "INSERT INTO completed_sessions (group_id, session_id, session_date, is_substitution) VALUES (?, ?, ?, ?);";
                PreparedStatement insertStmt = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                insertStmt.setInt(1, group.getGroupID());
                if (scheduledSession != null) {
                    insertStmt.setInt(2, scheduledSession.getSessionID());
                } else {
                    insertStmt.setNull(2, Types.INTEGER);
                }
                insertStmt.setDate(3, Date.valueOf(sessionDate));
                insertStmt.setBoolean(4, isSubstitution);
                insertStmt.executeUpdate();

                ResultSet keys = insertStmt.getGeneratedKeys();
                if (!keys.next()) {
                    keys.close();
                    insertStmt.close();
                    con.rollback();
                    return false;
                }
                targetId = keys.getInt(1);
                keys.close();
                insertStmt.close();
            }

            if (presentStudents != null && !presentStudents.isEmpty()) {
                String attSql = "INSERT INTO session_attendance (completed_session_id, student_id) VALUES (?, ?);";
                PreparedStatement attStmt = con.prepareStatement(attSql);
                Set<Integer> seenStudentIds = new HashSet<>();
                for (Student st : presentStudents) {
                    if (st != null && seenStudentIds.add(st.getStudentID())) {
                        attStmt.setInt(1, targetId);
                        attStmt.setInt(2, st.getStudentID());
                        attStmt.addBatch();
                    }
                }
                attStmt.executeBatch();
                attStmt.close();
            }

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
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
