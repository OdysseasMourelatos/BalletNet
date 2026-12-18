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
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;

/**
 * Data Access Object (DAO) for managing scheduled examination sessions
 * (mapped to the {@code exam_sessions} table).
 */
public class ExamSessionDAO {

    /**
     * Converts a {@link DayOfWeek} enum value to its corresponding Greek day name.
     *
     * @param dow the day of the week
     * @return the Greek day name, or an empty string if {@code dow} is {@code null}
     */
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

    /**
     * Determines the next lifecycle status for an examination session.
     *
     * @param current the current status string
     * @return the next status in the workflow cycle
     */
    private static String nextStatus(String current) {
        if ("Αναμονή Εξεταστή".equals(current) || "Εκκρεμεί".equals(current)) {
            return "Προγραμματισμένη";
        } else if ("Προγραμματισμένη".equals(current)) {
            return "Ολοκληρωμένη";
        } else {
            return "Αναμονή Εξεταστή";
        }
    }

    /**
     * Retrieves all examination sessions from the database, ordered chronologically
     * by exam date and start time ascending.
     *
     * @return a list of all {@link ExamSession} records; empty list on failure
     */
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

        return result;
    }

    /**
     * Checks whether a given room is free of overlapping exam sessions on the specified date
     * as well as overlapping regular weekly classes on that day of the week.
     *
     * @param roomName  the room name to check
     * @param examDate  the proposed examination date
     * @param startTime the proposed start time
     * @param endTime   the proposed end time
     * @return {@code true} if no exam or weekly class conflict exists; {@code false} otherwise or on invalid input
     */
    public boolean checkExamRoomAvailability(String roomName, LocalDate examDate, LocalTime startTime, LocalTime endTime) {
        return checkExamRoomAvailability(roomName, examDate, startTime, endTime, null);
    }

    /**
     * Checks whether a given room is free of overlapping exam sessions on the specified date
     * as well as overlapping regular weekly classes on that day of the week, optionally
     * excluding an existing exam session (useful when editing a session).
     *
     * @param roomName      the room name to check
     * @param examDate      the proposed examination date
     * @param startTime     the proposed start time
     * @param endTime       the proposed end time
     * @param excludeExamID the ID of an existing exam session to exclude from conflict checks, or {@code null}
     * @return {@code true} if no exam or weekly class conflict exists; {@code false} otherwise or on invalid input
     */
    public boolean checkExamRoomAvailability(String roomName, LocalDate examDate, LocalTime startTime, LocalTime endTime,
            Integer excludeExamID) {
        if (roomName == null || roomName.trim().isEmpty() || examDate == null || startTime == null || endTime == null) {
            return false;
        }
        String cleanRoom = roomName.trim();
        String greekDay = toGreekDayOfWeek(examDate.getDayOfWeek());

        DatabaseConnection db = null;
        Connection con = null;
        String sqlExamConflict = "SELECT 1 FROM exam_sessions " +
                "WHERE LOWER(TRIM(room_name)) = LOWER(?) AND exam_date = ? " +
                "AND start_time < ? AND end_time > ?" +
                (excludeExamID != null ? " AND exam_id <> ?" : "") +
                " LIMIT 1;";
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
            if (excludeExamID != null) {
                stmtEx.setInt(5, excludeExamID);
            }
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

        return false;
    }

    /**
     * Inserts a new scheduled examination session with initial status {@code "Προγραμματισμένη"}
     * after validating parameters and checking room availability.
     *
     * @param examBody    the examining board or organization
     * @param examDate    the examination date
     * @param startTime   the start time
     * @param endTime     the end time (must be after {@code startTime})
     * @param roomName    the assigned room name
     * @param courseGroup the course group taking the examination
     * @return {@code true} if the exam session was inserted; {@code false} if validation fails, room is occupied, or an error occurs
     */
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

        return false;
    }

    /**
     * Updates the date, time range, room, and status of an existing examination session
     * after validating inputs and checking room availability (excluding the session itself).
     *
     * @param examID    the ID of the examination session to update
     * @param examDate  the updated examination date
     * @param startTime the updated start time
     * @param endTime   the updated end time (must be after {@code startTime})
     * @param roomName  the updated room name
     * @param newStatus the target status ({@code "Αναμονή Εξεταστή"}, {@code "Προγραμματισμένη"}, or {@code "Ολοκληρωμένη"})
     * @return {@code true} if the exam session was updated; {@code false} if validation fails, room is occupied, or an error occurs
     */
    public boolean updateExamSession(int examID, LocalDate examDate, LocalTime startTime, LocalTime endTime,
            String roomName, String newStatus) {
        if (roomName == null || roomName.trim().isEmpty()
                || examDate == null || startTime == null || endTime == null
                || !endTime.isAfter(startTime)) {
            return false;
        }
        if (!"Αναμονή Εξεταστή".equals(newStatus)
                && !"Προγραμματισμένη".equals(newStatus)
                && !"Ολοκληρωμένη".equals(newStatus)) {
            return false;
        }
        String cleanRoom = roomName.trim();
        if (!checkExamRoomAvailability(cleanRoom, examDate, startTime, endTime, examID)) {
            return false;
        }

        DatabaseConnection db = null;
        Connection con = null;
        String sql = "UPDATE exam_sessions " +
                "SET exam_date = ?, start_time = ?, end_time = ?, room_name = ?, status = ? " +
                "WHERE exam_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(examDate));
            stmt.setTime(2, Time.valueOf(startTime));
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setString(4, cleanRoom);
            stmt.setString(5, newStatus);
            stmt.setInt(6, examID);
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

        return false;
    }

    /**
     * Explicitly updates the status of an examination session.
     *
     * @param examID    the ID of the examination session to update
     * @param newStatus the target status ({@code "Αναμονή Εξεταστή"}, {@code "Προγραμματισμένη"}, or {@code "Ολοκληρωμένη"})
     * @return {@code true} if the status was updated; {@code false} otherwise
     */
    public boolean updateExamStatus(int examID, String newStatus) {
        if (!"Αναμονή Εξεταστή".equals(newStatus)
                && !"Προγραμματισμένη".equals(newStatus)
                && !"Ολοκληρωμένη".equals(newStatus)) {
            return false;
        }

        DatabaseConnection db = null;
        Connection con = null;
        String sql = "UPDATE exam_sessions SET status = ? WHERE exam_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, newStatus);
            stmt.setInt(2, examID);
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

        return false;
    }

    /**
     * Advances the status of an examination session to the next state in its lifecycle.
     *
     * @param examID the ID of the examination session to update
     * @return {@code true} if the status was updated; {@code false} otherwise
     */
    public boolean toggleExamStatus(int examID) {
        DatabaseConnection db = null;
        Connection con = null;
        String selectSql = "SELECT status FROM exam_sessions WHERE exam_id = ?;";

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

            return updateExamStatus(examID, nextStatus(currentStatus));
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

        return false;
    }

    /**
     * Deletes an examination session from the database by its {@code examID}.
     *
     * @param examID the ID of the examination session to delete
     * @return {@code true} if a row was deleted; {@code false} otherwise
     */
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

        return false;
    }
}
