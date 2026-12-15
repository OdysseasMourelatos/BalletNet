package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

/**
 * Data Access Object (DAO) for managing syllabus coverage logs per course group
 * (mapped to the {@code syllabus_progress} table).
 */
public class SyllabusProgressDAO {

    /**
     * Retrieves the chronological history of syllabus progress entries for a given course group,
     * ordered from the most recent log entry to the oldest (index 0 holds the latest snapshot).
     *
     * @param courseGroup the course group whose syllabus progress history is queried
     * @return a descending list of {@link SyllabusProgress} entries; empty list if {@code courseGroup} is {@code null}
     * @throws Exception if a database access error occurs
     */
    public List<SyllabusProgress> getSyllabusHistoryByCourseGroup(CourseGroup courseGroup) throws Exception {
        List<SyllabusProgress> courseSyllabusHistory = new ArrayList<>();

        if (courseGroup == null) {
            return courseSyllabusHistory;
        }

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        String sql = "SELECT * FROM syllabus_progress sp " +
                "LEFT JOIN teachers t ON sp.teacher_id = t.teacher_id " +
                "LEFT JOIN users u ON t.user_id = u.user_id " +
                "WHERE group_id = ? ORDER BY logged_at DESC; ";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setInt(1, courseGroup.getGroupID());

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Teacher teacher = null;
                if (rs.getObject("teacher_id") != null) {
                    teacher = new Teacher(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        null,
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getInt("teacher_id"),
                        rs.getString("specialization")
                    );
                }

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

    /**
     * Records a new syllabus progress snapshot for a course group and computes the overall
     * {@code completion_percentage} as the average of the four syllabus sections.
     * Skips insertion and returns {@code false} if all four percentages and the daily log
     * are identical to the group's immediately preceding snapshot.
     *
     * @param barrePercentage   completion percentage for Barre work
     * @param centrePercentage  completion percentage for Centre work
     * @param allegroPercentage completion percentage for Allegro work
     * @param pointePercentage  completion percentage for Pointe work
     * @param dailyLog          optional notes describing what was covered in class
     * @param courseGroup       the course group being updated
     * @param teacher           the teacher logging the update
     * @return {@code true} if a new progress record was inserted; {@code false} if unchanged
     * @throws Exception if a database access error occurs
     */
    public boolean addSyllabusProgress(int barrePercentage, int centrePercentage, int allegroPercentage,
                                   int pointePercentage, String dailyLog, CourseGroup courseGroup, Teacher teacher) throws Exception {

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

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        String sql = "INSERT INTO syllabus_progress (group_id, teacher_id, barre_percentage, centre_percentage, allegro_percentage, pointe_percentage, completion_percentage, daily_log, logged_at)"
                            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";
        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);
            double completionPercentage = (barrePercentage + centrePercentage + allegroPercentage + pointePercentage) / 4.0;
            stmt.setInt(1, courseGroup.getGroupID());
            stmt.setInt(2, teacher.getTeacherID());
            stmt.setInt(3, barrePercentage);
            stmt.setInt(4, centrePercentage);
            stmt.setInt(5, allegroPercentage);
            stmt.setInt(6, pointePercentage);
            stmt.setDouble(7, completionPercentage);
            stmt.setString(8, cleanLog);
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));

            // Execute the update.
            stmt.executeUpdate();

            // Close PreparedStatement
            stmt.close();

            return true;

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        } finally {
            // Close the connection
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}