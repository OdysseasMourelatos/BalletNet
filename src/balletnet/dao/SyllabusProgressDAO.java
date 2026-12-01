package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.Secretary;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

public class SyllabusProgressDAO {

    public List<SyllabusProgress> getSyllabusHistoryByCourseGroup(CourseGroup courseGroup) throws Exception {
        List<SyllabusProgress> courseSyllabusHistory = new ArrayList<>();

        if (courseGroup == null) {
            return courseSyllabusHistory;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = """
            SELECT * FROM syllabus_progress sp 
            LEFT JOIN teachers t ON sp.teacher_id = t.teacher_id 
            LEFT JOIN users u ON t.user_id = u.user_id 
            WHERE group_id = 1 ORDER BY logged_at DESC;
        """;

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {       
                Teacher teacher = new Teacher(rs.getInt("user_id"), 
									rs.getString("username"), 
									rs.getString("password"), 
									rs.getString("first_name"), 
									rs.getString("last_name"),
                                    rs.getString("email"),
                                    rs.getInt("teacher_id"),
                                    rs.getString("specialization"));

                Timestamp ts = rs.getTimestamp("logged_at");
                LocalDateTime loggedAt = (ts != null) ? ts.toLocalDateTime() : null;

                courseSyllabusHistory.add(new SyllabusProgress(rs.getInt("progress_id"), 
									rs.getInt("barre_percentage"), 
									rs.getInt("centre_percentage"), 
									rs.getInt("allegro_percentage"), 
									rs.getInt("pointe_percentage"),
                                    rs.getString("daily_log"),
                                    loggedAt,
                                    courseGroup,
                                    teacher));
            }

            rs.close();
            stmt.close();

            return courseSyllabusHistory;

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

    public boolean addSyllabusProgress(int barrePercentage, int centrePercentage, int allegroPercentage,
                                   int pointePercentage, String dailyLog, CourseGroup courseGroup, Teacher teacher) {
    
        String cleanLog = (dailyLog != null) ? dailyLog.trim() : "";
        SyllabusProgress latest = SyllabusProgress.getLatest(getSyllabusHistoryByCourseGroup(courseGroup));

        if (latest != null) {
            String latestLog = (latest.getDailyLog() != null) ? latest.getDailyLog().trim() : "";
            
            boolean isUnchanged = latest.getBarrePercentage() == barrePercentage
                            && latest.getCentrePercentage() == centrePercentage
                            && latest.getAllegroPercentage() == allegroPercentage
                            && latest.getPointePercentage() == pointePercentage
                            && latestLog.equals(cleanLog);

            if (isUnchanged) {
                return false;
            }
        }

        SyllabusProgress progress = new SyllabusProgress(
            nextId++,
            barrePercentage,
            centrePercentage,
            allegroPercentage,
            pointePercentage,
            cleanLog,
            LocalDateTime.now(),
            courseGroup,
            teacher
        );
        syllabusHistory.add(progress);
        return true;
    }
}