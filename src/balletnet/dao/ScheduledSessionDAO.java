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

public class ScheduledSessionDAO {

    private static final List<ScheduledSession> sessions = new ArrayList<>();
    private static int nextSessionId = 106;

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
        return sessions;
    }

    public List<ScheduledSession> getSessionsByTeacher(Teacher teacher) {
        List<ScheduledSession> result = new ArrayList<>();
        if (teacher == null) {
            return result;
        }
        for (ScheduledSession s : sessions) {
            if (s.getTeacher() != null && s.getTeacher().getTeacherID() == teacher.getTeacherID()) {
                result.add(s);
            }
        }
        return result;
    }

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

    public ScheduledSession getSessionById(int sessionID) {
        for (ScheduledSession s : getAllSessions()) {
            if (s.getSessionID() == sessionID) {
                return s;
            }
        }
        return null;
    }

    public boolean checkRoomAvailability(String roomName, String dayOfWeek, LocalTime startTime, LocalTime endTime) {
        if (roomName == null || dayOfWeek == null || startTime == null || endTime == null) {
            return false;
        }
        for (ScheduledSession s : sessions) {
            if (s.getRoomName().equalsIgnoreCase(roomName.trim())
                    && s.getDayOfWeek().equalsIgnoreCase(dayOfWeek.trim())) {
                boolean overlaps = startTime.isBefore(s.getEndTime()) && endTime.isAfter(s.getStartTime());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean addSession(String dayOfWeek, LocalTime startTime, LocalTime endTime,
            String roomName, boolean isSubstitution, CourseGroup courseGroup, Teacher teacher) {
        if (courseGroup == null || teacher == null || !endTime.isAfter(startTime)) {
            return false;
        }
        if (!checkRoomAvailability(roomName, dayOfWeek, startTime, endTime)) {
            return false;
        }
        sessions.add(new ScheduledSession(
                nextSessionId++, dayOfWeek, startTime, endTime, roomName, isSubstitution, courseGroup, teacher
        ));
        return true;
    }

    public boolean toggleSubstitution(int sessionID, Teacher substituteTeacher) {
        ScheduledSession s = getSessionById(sessionID);
        if (s == null) {
            return false;
        }
        if (s.isSubstitution()) {
            s.setSubstitution(false);
            if (s.getCourseGroup() != null && !s.getCourseGroup().getTeachers().isEmpty()) {
                s.setTeacher(s.getCourseGroup().getTeachers().get(0));
            }
        } else {
            s.setSubstitution(true);
            if (substituteTeacher != null) {
                s.setTeacher(substituteTeacher);
            }
        }
        return true;
    }

    public boolean deleteSession(int sessionID) {
        return sessions.removeIf(s -> s.getSessionID() == sessionID);
    }
}
