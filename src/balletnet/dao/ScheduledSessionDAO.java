package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Set;

import balletnet.models.Teacher;

public class ScheduledSessionDAO {

    public Set<String> getRoomsByTeacher(Teacher teacher) throws Exception {
        Set<String> rooms = new java.util.TreeSet<>();

        if (teacher == null) {
            return rooms;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = """
            SELECT DISTINCT room_name 
            FROM scheduled_sessions 
            WHERE teacher_id = ?
            ORDER BY room_name
        """;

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
}