package balletnet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import balletnet.models.CourseGroup;

public class EnrollmentDAO {

    public Map<Integer, LocalDate> getEnrollmentDatesByCourseGroup(CourseGroup courseGroup) throws Exception {

        Map<Integer, LocalDate> enrollmentDates = new HashMap<>();
        if (courseGroup == null) {
            return enrollmentDates;
        }

		DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT student_id, enrollment_date FROM student_enrollments WHERE group_id=?;";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setInt(1, courseGroup.getGroupID());

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) { 
                Date sqlDate = rs.getDate("enrollment_date");
                if (sqlDate != null) {
                    enrollmentDates.put(rs.getInt("student_id"), sqlDate.toLocalDate());
                }
            }
            rs.close();
            stmt.close();

            return enrollmentDates;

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