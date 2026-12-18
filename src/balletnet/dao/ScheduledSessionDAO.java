package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Teacher;

/**
 * Data Access Object (DAO) for managing weekly scheduled class sessions
 * (mapped to the {@code scheduled_sessions} table).
 */
public class ScheduledSessionDAO {

    /**
     * Retrieves all scheduled class sessions from the database, ordered chronologically
     * by Greek day of the week (Monday through Sunday) and start time.
     *
     * @return a list of all {@link ScheduledSession} records; empty list on failure
     */
    public List<ScheduledSession> getAllSessions() {
        List<ScheduledSession> result = new ArrayList<>();
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT ss.session_id, ss.day_of_week, ss.start_time, ss.end_time, ss.room_name, ss.is_substitution, " +
                "cg.group_id, cg.level, cg.capacity, " +
                "t.teacher_id, t.specialization, " +
                "u.user_id, u.username, u.password, u.first_name, u.last_name, u.email " +
                "FROM scheduled_sessions ss " +
                "INNER JOIN course_groups cg ON cg.group_id = ss.group_id " +
                "INNER JOIN teachers t ON t.teacher_id = ss.teacher_id " +
                "INNER JOIN users u ON u.user_id = t.user_id " +
                "ORDER BY FIELD(ss.day_of_week, 'Δευτέρα', 'Τρίτη', 'Τετάρτη', 'Πέμπτη', 'Παρασκευή', 'Σάββατο', 'Κυριακή'), ss.start_time;";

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
                Teacher teacher = new Teacher(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getInt("teacher_id"),
                        rs.getString("specialization")
                );
                Time stTime = rs.getTime("start_time");
                Time enTime = rs.getTime("end_time");
                result.add(new ScheduledSession(
                        rs.getInt("session_id"),
                        rs.getString("day_of_week"),
                        (stTime != null) ? stTime.toLocalTime() : null,
                        (enTime != null) ? enTime.toLocalTime() : null,
                        rs.getString("room_name"),
                        rs.getBoolean("is_substitution"),
                        group,
                        teacher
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
     * Retrieves all distinct non-blank room names assigned to a given teacher's scheduled sessions.
     *
     * @param teacher the teacher whose assigned rooms are queried
     * @return a sorted {@link Set} of room names; empty set if {@code teacher} is {@code null}
     * @throws Exception if a database access error occurs
     */
    public Set<String> getRoomsByTeacher(Teacher teacher) throws Exception {
        Set<String> rooms = new java.util.TreeSet<>();

        if (teacher == null) {
            return rooms;
        }
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = "SELECT DISTINCT room_name " +
                "FROM scheduled_sessions " +
                "WHERE teacher_id = ? " +
                "ORDER BY room_name ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setInt(1, teacher.getTeacherID());

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String room = rs.getString("room_name");
                if (room != null && !room.trim().isEmpty()) {
                    rooms.add(room);
                }
            }

            rs.close();
            stmt.close();

            return rooms;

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
     * Finds a scheduled session by its {@code sessionID}.
     *
     * @param sessionID the session's ID
     * @return the matching {@link ScheduledSession}, or {@code null} if not found
     */
    public ScheduledSession getSessionById(int sessionID) {
        for (ScheduledSession s : getAllSessions()) {
            if (s.getSessionID() == sessionID) {
                return s;
            }
        }
        return null;
    }

    /**
     * Checks whether a given room is free of overlapping sessions on the specified day and time window.
     *
     * @param roomName  the room name to check
     * @param dayOfWeek the day of the week
     * @param startTime the proposed start time
     * @param endTime   the proposed end time
     * @return {@code true} if no overlapping session exists; {@code false} otherwise or on invalid input
     */
    public boolean checkRoomAvailability(String roomName, String dayOfWeek, LocalTime startTime, LocalTime endTime) {
        return checkRoomAvailability(roomName, dayOfWeek, startTime, endTime, -1);
    }

    /**
     * Checks whether a given room is free of overlapping sessions on the specified day and time window,
     * optionally excluding an existing session ID (used during updates).
     *
     * @param roomName         the room name to check
     * @param dayOfWeek        the day of the week
     * @param startTime        the proposed start time
     * @param endTime          the proposed end time
     * @param excludeSessionID the session ID to exclude from conflict checking, or {@code -1} to check all
     * @return {@code true} if no overlapping session exists; {@code false} otherwise or on invalid input
     */
    public boolean checkRoomAvailability(String roomName, String dayOfWeek, LocalTime startTime, LocalTime endTime, int excludeSessionID) {
        if (roomName == null || dayOfWeek == null || startTime == null || endTime == null) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT COUNT(*) FROM scheduled_sessions " +
                "WHERE room_name = ? AND day_of_week = ? AND start_time < ? AND end_time > ? " +
                (excludeSessionID > 0 ? "AND session_id <> ?;" : ";");

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, roomName.trim());
            stmt.setString(2, dayOfWeek.trim());
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setTime(4, Time.valueOf(startTime));
            if (excludeSessionID > 0) {
                stmt.setInt(5, excludeSessionID);
            }
            ResultSet rs = stmt.executeQuery();
            boolean available = true;
            if (rs.next()) {
                available = rs.getInt(1) == 0;
            }
            rs.close();
            stmt.close();
            return available;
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
     * Checks whether a given teacher is free of overlapping sessions on the specified day and time window.
     *
     * @param teacherID the teacher's ID
     * @param dayOfWeek the day of the week
     * @param startTime the proposed start time
     * @param endTime   the proposed end time
     * @return {@code true} if the teacher has no overlapping session; {@code false} otherwise or on invalid input
     */
    public boolean checkTeacherAvailability(int teacherID, String dayOfWeek, LocalTime startTime, LocalTime endTime) {
        return checkTeacherAvailability(teacherID, dayOfWeek, startTime, endTime, -1);
    }

    /**
     * Checks whether a given teacher is free of overlapping sessions on the specified day and time window,
     * optionally excluding an existing session ID (used during updates).
     *
     * @param teacherID        the teacher's ID
     * @param dayOfWeek        the day of the week
     * @param startTime        the proposed start time
     * @param endTime          the proposed end time
     * @param excludeSessionID the session ID to exclude from conflict checking, or {@code -1} to check all
     * @return {@code true} if the teacher has no overlapping session; {@code false} otherwise or on invalid input
     */
    public boolean checkTeacherAvailability(int teacherID, String dayOfWeek, LocalTime startTime, LocalTime endTime, int excludeSessionID) {
        if (teacherID <= 0 || dayOfWeek == null || startTime == null || endTime == null) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT COUNT(*) FROM scheduled_sessions " +
                "WHERE teacher_id = ? AND day_of_week = ? AND start_time < ? AND end_time > ? " +
                (excludeSessionID > 0 ? "AND session_id <> ?;" : ";");

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, teacherID);
            stmt.setString(2, dayOfWeek.trim());
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setTime(4, Time.valueOf(startTime));
            if (excludeSessionID > 0) {
                stmt.setInt(5, excludeSessionID);
            }
            ResultSet rs = stmt.executeQuery();
            boolean available = true;
            if (rs.next()) {
                available = rs.getInt(1) == 0;
            }
            rs.close();
            stmt.close();
            return available;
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
     * Inserts a new weekly scheduled session after validating parameters and checking room and teacher availability.
     *
     * @param dayOfWeek      the day of the week
     * @param startTime      the session start time
     * @param endTime        the session end time (must be after {@code startTime})
     * @param roomName       the assigned room name
     * @param isSubstitution whether the session is marked as a teacher substitution
     * @param courseGroup    the course group attending the session
     * @param teacher        the teacher leading the session
     * @return {@code true} if the session was inserted; {@code false} if validation fails, a conflict exists, or an error occurs
     */
    public boolean addSession(String dayOfWeek, LocalTime startTime, LocalTime endTime,
            String roomName, boolean isSubstitution, CourseGroup courseGroup, Teacher teacher) {
        if (courseGroup == null || teacher == null || startTime == null || endTime == null
                || dayOfWeek == null || roomName == null || !endTime.isAfter(startTime)) {
            return false;
        }
        if (!checkRoomAvailability(roomName, dayOfWeek, startTime, endTime)) {
            return false;
        }
        if (!checkTeacherAvailability(teacher.getTeacherID(), dayOfWeek, startTime, endTime)) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "INSERT INTO scheduled_sessions " +
                "(day_of_week, start_time, end_time, room_name, is_substitution, group_id, teacher_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, dayOfWeek.trim());
            stmt.setTime(2, Time.valueOf(startTime));
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setString(4, roomName.trim());
            stmt.setBoolean(5, isSubstitution);
            stmt.setInt(6, courseGroup.getGroupID());
            stmt.setInt(7, teacher.getTeacherID());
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

    /**
     * Updates an existing weekly scheduled session after validating parameters and checking
     * room and teacher availability while excluding the session itself.
     *
     * @param sessionID      the ID of the session to update
     * @param dayOfWeek      the updated day of the week
     * @param startTime      the updated start time
     * @param endTime        the updated end time (must be after {@code startTime})
     * @param roomName       the updated room name
     * @param isSubstitution whether the session is marked as a teacher substitution
     * @param courseGroup    the updated course group
     * @param teacher        the updated teacher
     * @return {@code true} if the session was updated; {@code false} if validation fails, a conflict exists, or an error occurs
     */
    public boolean updateSession(int sessionID, String dayOfWeek, LocalTime startTime, LocalTime endTime,
            String roomName, boolean isSubstitution, CourseGroup courseGroup, Teacher teacher) {
        if (sessionID <= 0 || courseGroup == null || teacher == null || startTime == null || endTime == null
                || dayOfWeek == null || roomName == null || !endTime.isAfter(startTime)) {
            return false;
        }
        if (!checkRoomAvailability(roomName, dayOfWeek, startTime, endTime, sessionID)) {
            return false;
        }
        if (!checkTeacherAvailability(teacher.getTeacherID(), dayOfWeek, startTime, endTime, sessionID)) {
            return false;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "UPDATE scheduled_sessions " +
                "SET day_of_week = ?, start_time = ?, end_time = ?, room_name = ?, " +
                "is_substitution = ?, group_id = ?, teacher_id = ? " +
                "WHERE session_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, dayOfWeek.trim());
            stmt.setTime(2, Time.valueOf(startTime));
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setString(4, roomName.trim());
            stmt.setBoolean(5, isSubstitution);
            stmt.setInt(6, courseGroup.getGroupID());
            stmt.setInt(7, teacher.getTeacherID());
            stmt.setInt(8, sessionID);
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

    /**
     * Toggles the substitution status of a scheduled session. When enabling substitution, assigns
     * {@code substituteTeacher} if provided; when disabling, restores the course group's primary assigned teacher.
     *
     * @param sessionID         the ID of the session to update
     * @param substituteTeacher the substitute teacher to assign when enabling substitution (optional)
     * @return {@code true} if the session was updated; {@code false} otherwise
     */
    public boolean toggleSubstitution(int sessionID, Teacher substituteTeacher) {
        ScheduledSession s = getSessionById(sessionID);
        if (s == null) {
            return false;
        }
        boolean nextSubstitution = !s.isSubstitution();
        int nextTeacherId = (s.getTeacher() != null) ? s.getTeacher().getTeacherID() : 0;

        if (nextSubstitution) {
            if (substituteTeacher != null) {
                nextTeacherId = substituteTeacher.getTeacherID();
            }
        } else if (s.getCourseGroup() != null) {
            try {
                CourseGroup fullGroup = new CourseGroupDAO().getCourseGroupByGroupID(s.getCourseGroup().getGroupID());
                if (fullGroup != null && fullGroup.getTeachers() != null && !fullGroup.getTeachers().isEmpty()) {
                    nextTeacherId = fullGroup.getTeachers().get(0).getTeacherID();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (nextTeacherId <= 0) {
            return false;
        }

        DatabaseConnection db = null;
        Connection con = null;
        String sql = "UPDATE scheduled_sessions SET is_substitution = ?, teacher_id = ? WHERE session_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setBoolean(1, nextSubstitution);
            stmt.setInt(2, nextTeacherId);
            stmt.setInt(3, sessionID);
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

    /**
     * Deletes a scheduled session from the database by its {@code sessionID}.
     *
     * @param sessionID the ID of the session to delete
     * @return {@code true} if a row was deleted; {@code false} otherwise
     */
    public boolean deleteSession(int sessionID) {
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "DELETE FROM scheduled_sessions WHERE session_id = ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, sessionID);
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
