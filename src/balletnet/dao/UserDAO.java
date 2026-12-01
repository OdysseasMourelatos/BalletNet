package balletnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.*;

/**
 * UserService provides all the necessary methods related to users.
 *  
 * @version 1.0
 */
public class UserDAO {

    /**
     * This method returns a List with all Users
     * 
     * @return List<User>
     */
    public List<User> getUsers() throws Exception {
        List<User> users = new ArrayList<>();
        users.addAll(getSecretaries());
        users.addAll(getTeachers());
        users.addAll(getStudents());
        return users;
    }

    /**
	 * This method is used to authenticate a user.     
	 * 
	 * @param username, String the username
	 * @param password, String the password
	 * @return User, the User Object 
	 * @throws Exception, if the credentials are not valid or an error occurs.
	 */
    public User authenticate(String username, String password) throws Exception {

		for (User user: users) {

			if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
				return user; // credentials are valid, so return the User object
			}

		}
		//credentials are Wrong, so throw an error
		throw new Exception("Wrong username or password");

    } // End of authenticate

    /**
     * This method returns a List with all Secretaries
     * 
     * @return List<Secretary>
     */
    public List<Secretary> getSecretaries() throws Exception {
        List<Secretary> secretaries = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        // Define the query
        String sql = "SELECT * FROM users INNER JOIN secretaries ON users.user_id = secretaries.user_id;";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {                               
                secretaries.add(new Secretary(rs.getInt("user_id"), 
									rs.getString("username"), 
									rs.getString("password"), 
									rs.getString("first_name"), 
									rs.getString("last_name"),
                                    rs.getString("email"),
                                    rs.getInt("secretary_id")));
            }

            rs.close();
            stmt.close();

            return secretaries;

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

    /**
     * This method returns a List with all Teachers
     * 
     * @return List<Teacher>
     */
    public List<Teacher> getTeachers() throws Exception {
        List<Teacher> teachers = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        // Define the query
        String sql = "SELECT * FROM users INNER JOIN teachers ON users.user_id = teachers.user_id;";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {                               
                teachers.add(new Teacher(rs.getInt("user_id"), 
									rs.getString("username"), 
									rs.getString("password"), 
									rs.getString("first_name"), 
									rs.getString("last_name"),
                                    rs.getString("email"),
                                    rs.getInt("teacher_id"),
                                    rs.getString("specialization")));
            }

            rs.close();
            stmt.close();

            return teachers;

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

    /**
     * This method returns a List with all Students
     * 
     * @return List<Student>
     */
    public List<Student> getStudents() throws Exception {
        List<Student> students = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        // Define the query
        String sql = "SELECT * FROM users INNER JOIN students ON users.user_id = students.user_id;";

        try {
            con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {                               
                students.add(new Student(rs.getInt("user_id"), 
									rs.getString("username"), 
									rs.getString("password"), 
									rs.getString("first_name"), 
									rs.getString("last_name"),
                                    rs.getString("email"),
                                    rs.getInt("student_id"),
                                    rs.getInt("age")));
            }

            rs.close();
            stmt.close();

            return students;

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

} //End of class