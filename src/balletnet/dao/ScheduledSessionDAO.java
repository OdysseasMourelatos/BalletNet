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
        DatabaseConnection db = null;
        Connection con = null;
        String sql = "SELECT COUNT(*) FROM scheduled_sessions " +
                "WHERE room_name = ? AND day_of_week = ? AND start_time < ? AND end_time > ?;";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, roomName.trim());
            stmt.setString(2, dayOfWeek.trim());
            stmt.setTime(3, Time.valueOf(endTime));
            stmt.setTime(4, Time.valueOf(startTime));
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

    public boolean addSession(String dayOfWeek, LocalTime startTime, LocalTime endTime,
            String roomName, boolean isSubstitution, CourseGroup courseGroup, Teacher teacher) {
        if (courseGroup == null || teacher == null || startTime == null || endTime == null
                || dayOfWeek == null || roomName == null || !endTime.isAfter(startTime)) {
            return false;
        }
        if (!checkRoomAvailability(roomName, dayOfWeek, startTime, endTime)) {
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
