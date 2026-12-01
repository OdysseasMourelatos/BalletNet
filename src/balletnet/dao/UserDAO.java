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
	 * @param username, String
	 * @param password, String
	 * @return User, the User object
	 * @throws Exception, if the credentials are not valid
	 */
	public User authenticate(String username, String password) throws Exception {

		DatabaseConnection db = new DatabaseConnection();
        Connection con = null;

        // Define the parameterized SELECT query.
        String sql = "SELECT * FROM users WHERE username=? AND password=?;";

        try {
             // Establish a database connection.
            con = db.getConnection();

            // Prepare the parameterized SQL query
            PreparedStatement stmt = con.prepareStatement(sql);

            // Set the parameter values.
            stmt.setString(1, username);
            stmt.setString(2, password);

            // Execute the SELECT query.
            ResultSet rs = stmt.executeQuery();

            // Verify that a matching user exists.
            if (!rs.next()) {
                // Close ResultSet and PreparedStatement
                rs.close();
                stmt.close(); 
                throw new Exception("Wrong username or password");
            }

            // Create the authenticated User object.
            int userId = rs.getInt("user_id");
            String usernameSQL = rs.getString("username");
            String passwordSQL = rs.getString("password");
            String firstName = rs.getString("first_name");
            String lastName = rs.getString("last_name");
            String email = rs.getString("email");
            Role userRole = Role.valueOf(rs.getString("role"));

            rs.close();
            stmt.close();

            User authenticatedUser = null;

            if (userRole == Role.SECRETARY) {
                String sqlSec = "SELECT secretary_id FROM secretaries WHERE user_id = ?;";
                PreparedStatement stmtSec = con.prepareStatement(sqlSec);
                stmtSec.setInt(1, userId);
                ResultSet rsSec = stmtSec.executeQuery();

                if (rsSec.next()) {
                    int secretaryId = rsSec.getInt("secretary_id");
                    authenticatedUser = new Secretary(userId, usernameSQL, passwordSQL, firstName, lastName, email, secretaryId);
                }
                rsSec.close();
                stmtSec.close();

            } else if (userRole == Role.TEACHER) {
                String sqlTeach = "SELECT teacher_id, specialization FROM teachers WHERE user_id = ?;";
                PreparedStatement stmtTeach = con.prepareStatement(sqlTeach);
                stmtTeach.setInt(1, userId);
                ResultSet rsTeach = stmtTeach.executeQuery();

                if (rsTeach.next()) {
                    int teacherId = rsTeach.getInt("teacher_id");
                    String specialization = rsTeach.getString("specialization");
                    authenticatedUser = new Teacher(userId, usernameSQL, passwordSQL, firstName, lastName, email, teacherId, specialization);
                }
                rsTeach.close();
                stmtTeach.close();

            } else if (userRole == Role.STUDENT) {
                String sqlStud = "SELECT student_id, age FROM students WHERE user_id = ?;";
                PreparedStatement stmtStud = con.prepareStatement(sqlStud);
                stmtStud.setInt(1, userId);
                ResultSet rsStud = stmtStud.executeQuery();

                if (rsStud.next()) {
                    int studentId = rsStud.getInt("student_id");
                    int age = rsStud.getInt("age");
                    authenticatedUser = new Student(userId, usernameSQL, passwordSQL, firstName, lastName, email, studentId, age);
                }
                rsStud.close();
                stmtStud.close();
            }

            if (authenticatedUser == null) {
                throw new Exception("User role profile record not found");
            }

            return authenticatedUser;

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
	
	} //End of authenticate

    /**
     * This method returns a List with all Secretaries
     * 
     * @return List<Secretary>
     */
    public List<Secretary> getSecretaries() throws Exception {
        List<Secretary> secretaries = new ArrayList<>();

        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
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
            try {
                db.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }    
	}

    public boolean usernameOrEmailExists(String username, String email) {
        if (username == null || email == null) {
            return true;
        }
        try {
            for (User u : getUsers()) {
                if (u.getUsername().equalsIgnoreCase(username.trim())
                        || u.getEmail().equalsIgnoreCase(email.trim())) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Student createStudent(String firstName, String lastName, String username, String password, String email, int age) {
        if (usernameOrEmailExists(username, email)) {
            return null;
        }
        try {
            List<User> existingUsers = getUsers();
            List<Student> existingStudents = getStudents();
            int nextUserId = existingUsers.stream().mapToInt(User::getUserID).max().orElse(0) + 1;
            int nextStudentId = existingStudents.stream().mapToInt(Student::getStudentID).max().orElse(0) + 1;
            return new Student(nextUserId, username.trim(), password, firstName.trim(), lastName.trim(), email.trim(), nextStudentId, age);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Teacher createTeacher(String firstName, String lastName, String username, String password, String email, String specialization) {
        if (usernameOrEmailExists(username, email)) {
            return null;
        }
        try {
            List<User> existingUsers = getUsers();
            List<Teacher> existingTeachers = getTeachers();
            int nextUserId = existingUsers.stream().mapToInt(User::getUserID).max().orElse(0) + 1;
            int nextTeacherId = existingTeachers.stream().mapToInt(Teacher::getTeacherID).max().orElse(0) + 1;
            return new Teacher(nextUserId, username.trim(), password, firstName.trim(), lastName.trim(), email.trim(), nextTeacherId, specialization.trim());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Student getStudentById(int studentID) {
        try {
            for (Student s : getStudents()) {
                if (s.getStudentID() == studentID) {
                    return s;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Teacher getTeacherById(int teacherID) {
        try {
            for (Teacher t : getTeachers()) {
                if (t.getTeacherID() == teacherID) {
                    return t;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

} //End of class
