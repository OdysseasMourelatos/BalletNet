package balletnet.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;

public class ExamSessionDAO {

    private static final List<ExamSession> examSessions = new ArrayList<>();
    private static int nextExamId = 204;

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();

        if (groups != null && groups.size() >= 3) {
            CourseGroup intermediateFoundation = groups.get(0); // Group 1
            CourseGroup grade3Ballet = groups.get(1); // Group 2
            CourseGroup prePrimary = groups.get(2); // Group 3

            examSessions.add(new ExamSession(
                    201, "RAD", LocalDate.of(2026, 12, 21),
                    LocalTime.of(10, 0), LocalTime.of(12, 0),
                    "Room 1 (Studio A)", "Προγραμματισμένη", intermediateFoundation
            ));

            examSessions.add(new ExamSession(
                    202, "RAD", LocalDate.of(2026, 12, 23),
                    LocalTime.of(11, 0), LocalTime.of(13, 0),
                    "Room 1 (Studio A)", "Προγραμματισμένη", grade3Ballet
            ));

            examSessions.add(new ExamSession(
                    203, "RAD", LocalDate.of(2026, 12, 28),
                    LocalTime.of(14, 0), LocalTime.of(16, 0),
                    "Room 2 (Studio B)", "Αναμονή Εξεταστή", prePrimary
            ));
        }
    }

    private static String toGreekDayOfWeek(DayOfWeek dow) {
        if (dow == null) {
            return "";
        }
        switch (dow) {
            case MONDAY: return "Δευτέρα";
            case TUESDAY: return "Τρίτη";
            case WEDNESDAY: return "Τετάρτη";
            case THURSDAY: return "Πέμπτη";
            case FRIDAY: return "Παρασκευή";
            case SATURDAY: return "Σάββατο";
            case SUNDAY: return "Κυριακή";
            default: return "";
        }
    }

    private static String nextStatus(String current) {
        if ("Προγραμματισμένη".equals(current)) {
            return "Αναμονή Εξεταστή";
        } else if ("Αναμονή Εξεταστή".equals(current) || "Εκκρεμεί".equals(current)) {
            return "Ολοκληρωμένη";
        } else {
            return "Προγραμματισμένη";
        }
    }

    public List<ExamSession> getAllExamSessions() {
        List<ExamSession> result = new ArrayList<>();
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT es.exam_id, es.exam_body, es.exam_date, es.start_time, es.end_time, es.room_name, es.status, " +
                "cg.group_id, cg.level, cg.capacity " +
                "FROM exam_sessions es " +
                "INNER JOIN course_groups cg ON cg.group_id = es.group_id " +
                "ORDER BY es.exam_date ASC, es.start_time ASC;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CourseGroup group = new CourseGroup(
                        rs.getInt("group_id"),
                        rs.getString("level"),
                        rs.getInt("capacity"),
                        null,
                        null
                );
                Date sqlDate = rs.getDate("exam_date");
                Time sqlStart = rs.getTime("start_time");
                Time sqlEnd = rs.getTime("end_time");

                result.add(new ExamSession(
                        rs.getInt("exam_id"),
                        rs.getString("exam_body"),
                        (sqlDate != null) ? sqlDate.toLocalDate() : null,
                        (sqlStart != null) ? sqlStart.toLocalTime() : null,
                        (sqlEnd != null) ? sqlEnd.toLocalTime() : null,
                        rs.getString("room_name"),
                        rs.getString("status"),
                        group
                ));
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

        examSessions.sort(
                Comparator.comparing(ExamSession::getExamDate)
                        .thenComparing(ExamSession::getStartTime)
        );
        return examSessions;
    }

    public boolean checkExamRoomAvailability(String roomName, LocalDate examDate, LocalTime startTime, LocalTime endTime) {
        if (roomName == null || roomName.trim().isEmpty() || examDate == null || startTime == null || endTime == null) {
            return false;
        }
        String cleanRoom = roomName.trim();
        String greekDay = toGreekDayOfWeek(examDate.getDayOfWeek());

        DatabaseConnection db = null;
        Connection con = null;
        String sqlExamConflict = "SELECT 1 FROM exam_sessions " +
                "WHERE LOWER(TRIM(room_name)) = LOWER(?) AND exam_date = ? " +
                "AND start_time < ? AND end_time > ? LIMIT 1;";
        String sqlClassConflict = "SELECT 1 FROM scheduled_sessions " +
                "WHERE LOWER(TRIM(room_name)) = LOWER(?) AND day_of_week = ? " +
                "AND start_time < ? AND end_time > ? LIMIT 1;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();

            PreparedStatement stmtEx = con.prepareStatement(sqlExamConflict);
            stmtEx.setString(1, cleanRoom);
            stmtEx.setDate(2, Date.valueOf(examDate));
            stmtEx.setTime(3, Time.valueOf(endTime));
            stmtEx.setTime(4, Time.valueOf(startTime));
            ResultSet rsEx = stmtEx.executeQuery();
            boolean hasExamConflict = rsEx.next();
            rsEx.close();
            stmtEx.close();
            if (hasExamConflict) {
                return false;
            }

            PreparedStatement stmtClass = con.prepareStatement(sqlClassConflict);
            stmtClass.setString(1, cleanRoom);
            stmtClass.setString(2, greekDay);
            stmtClass.setTime(3, Time.valueOf(endTime));
            stmtClass.setTime(4, Time.valueOf(startTime));
            ResultSet rsClass = stmtClass.executeQuery();
            boolean hasClassConflict = rsClass.next();
            rsClass.close();
            stmtClass.close();
            return !hasClassConflict;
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

        for (ExamSession ex : examSessions) {
            if (ex != null && ex.getRoomName() != null && ex.getExamDate() != null
                    && ex.getStartTime() != null && ex.getEndTime() != null
                    && ex.getRoomName().trim().equalsIgnoreCase(cleanRoom)
                    && ex.getExamDate().equals(examDate)) {
                boolean overlaps = startTime.isBefore(ex.getEndTime()) && endTime.isAfter(ex.getStartTime());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean addExamSession(String examBody, LocalDate examDate, LocalTime startTime, LocalTime endTime,
            String roomName, CourseGroup courseGroup) {
        if (examBody == null || examBody.trim().isEmpty()
                || roomName == null || roomName.trim().isEmpty()
                || examDate == null || startTime == null || endTime == null
                || courseGroup == null || !endTime.isAfter(startTime)) {
            return false;
        }
        String cleanBody = examBody.trim();
        String cleanRoom = roomName.trim();
        if (!checkExamRoomAvailability(cleanRoom, examDate, startTime, endTime)) {
            return false;
        }

        DatabaseConnection db = null;
        Connection con = null;
        String sql = "INSERT INTO exam_sessions (group_id, exam_body, exam_date, start_time, end_time, room_name, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Προγραμματισμένη');";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, courseGroup.getGroupID());
            stmt.setString(2, cleanBody);
            stmt.setDate(3, Date.valueOf(examDate));
            stmt.setTime(4, Time.valueOf(startTime));
            stmt.setTime(5, Time.valueOf(endTime));
            stmt.setString(6, cleanRoom);
            int affected = stmt.executeUpdate();
            stmt.close();
            return affected > 0;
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

        examSessions.add(new ExamSession(
                nextExamId++, cleanBody, examDate, startTime, endTime, cleanRoom, "Προγραμματισμένη", courseGroup
        ));
        return true;
    }

    public boolean toggleExamStatus(int examID) {
        DatabaseConnection db = null;
        Connection con = null;
        String selectSql = "SELECT status FROM exam_sessions WHERE exam_id = ?;";
        String updateSql = "UPDATE exam_sessions SET status = ? WHERE exam_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement selectStmt = con.prepareStatement(selectSql);
            selectStmt.setInt(1, examID);
            ResultSet rs = selectStmt.executeQuery();
            if (!rs.next()) {
                rs.close();
                selectStmt.close();
                return false;
            }
            String currentStatus = rs.getString("status");
            rs.close();
            selectStmt.close();

            String updatedStatus = nextStatus(currentStatus);
            PreparedStatement updateStmt = con.prepareStatement(updateSql);
            updateStmt.setString(1, updatedStatus);
            updateStmt.setInt(2, examID);
            int affected = updateStmt.executeUpdate();
            updateStmt.close();
            return affected > 0;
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

        for (ExamSession ex : examSessions) {
            if (ex.getExamID() == examID) {
                ex.setStatus(nextStatus(ex.getStatus()));
                return true;
            }
        }
        return false;
    }

    public boolean deleteExamSession(int examID) {
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "DELETE FROM exam_sessions WHERE exam_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, examID);
            int affected = stmt.executeUpdate();
            stmt.close();
            return affected > 0;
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

        return examSessions.removeIf(ex -> ex.getExamID() == examID);
    }
}
