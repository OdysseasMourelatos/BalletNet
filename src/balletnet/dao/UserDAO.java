package balletnet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.*;

/**
 * UserDAO provides all the necessary database access methods related to users.
 *
 * @version 1.0
 */
public class UserDAO {

    /**
     * This method returns a List with all Users.
     *
     * @return List&lt;User&gt;
     * @throws Exception if a database access error occurs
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
     * @param username the user's username
     * @param password the user's password
     * @return User the authenticated User object (Secretary, Teacher, or Student)
     * @throws Exception if the credentials are not valid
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
     * This method returns a List with all Secretaries.
     *
     * @return List&lt;Secretary&gt;
     * @throws Exception if a database access error occurs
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
                                    null,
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
     * This method returns a List with all Teachers.
     *
     * @return List&lt;Teacher&gt;
     * @throws Exception if a database access error occurs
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
                                    null,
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
     * This method returns a List with all Students.
     *
     * @return List&lt;Student&gt;
     * @throws Exception if a database access error occurs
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
                                    null,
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

    /**
     * Checks whether a given username or email is already registered (case-insensitive).
     *
     * @param username the username to check
     * @param email    the email address to check
     * @return {@code true} if either value exists or is {@code null}; {@code false} otherwise
     */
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

    /**
     * Creates a new student account across the {@code users} and {@code students} tables
     * within a single database transaction.
     *
     * @param firstName the student's first name
     * @param lastName  the student's last name
     * @param username  the desired unique username
     * @param password  the account password
     * @param email     the desired unique email address
     * @param age       the student's age
     * @return the newly created {@link Student} object, or {@code null} if creation fails or duplicates exist
     */
    public Student createStudent(String firstName, String lastName, String username, String password, String email, int age) {
        if (usernameOrEmailExists(username, email)) {
            return null;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String userSql = "INSERT INTO users (username, password, first_name, last_name, email, role) VALUES (?, ?, ?, ?, ?, 'STUDENT');";
        String studentSql = "INSERT INTO students (user_id, age) VALUES (?, ?);";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            con.setAutoCommit(false);

            PreparedStatement userStmt = con.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, username.trim());
            userStmt.setString(2, password);
            userStmt.setString(3, firstName.trim());
            userStmt.setString(4, lastName.trim());
            userStmt.setString(5, email.trim());
            userStmt.executeUpdate();

            ResultSet userKeys = userStmt.getGeneratedKeys();
            if (!userKeys.next()) {
                userKeys.close();
                userStmt.close();
                con.rollback();
                return null;
            }
            int userId = userKeys.getInt(1);
            userKeys.close();
            userStmt.close();

            PreparedStatement studentStmt = con.prepareStatement(studentSql, Statement.RETURN_GENERATED_KEYS);
            studentStmt.setInt(1, userId);
            studentStmt.setInt(2, age);
            studentStmt.executeUpdate();

            ResultSet studentKeys = studentStmt.getGeneratedKeys();
            if (!studentKeys.next()) {
                studentKeys.close();
                studentStmt.close();
                con.rollback();
                return null;
            }
            int studentId = studentKeys.getInt(1);
            studentKeys.close();
            studentStmt.close();

            con.commit();
            return new Student(userId, username.trim(), password, firstName.trim(), lastName.trim(), email.trim(), studentId, age);
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return null;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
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
     * Creates a new teacher account across the {@code users} and {@code teachers} tables
     * within a single database transaction.
     *
     * @param firstName      the teacher's first name
     * @param lastName       the teacher's last name
     * @param username       the desired unique username
     * @param password       the account password
     * @param email          the desired unique email address
     * @param specialization the teacher's dance specialization
     * @return the newly created {@link Teacher} object, or {@code null} if creation fails or duplicates exist
     */
    public Teacher createTeacher(String firstName, String lastName, String username, String password, String email, String specialization) {
        if (usernameOrEmailExists(username, email)) {
            return null;
        }
        DatabaseConnection db = null;
        Connection con = null;
        String userSql = "INSERT INTO users (username, password, first_name, last_name, email, role) VALUES (?, ?, ?, ?, ?, 'TEACHER');";
        String teacherSql = "INSERT INTO teachers (user_id, specialization) VALUES (?, ?);";

        try {
            db = new DatabaseConnection();
            con = db.getConnection();
            con.setAutoCommit(false);

            PreparedStatement userStmt = con.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, username.trim());
            userStmt.setString(2, password);
            userStmt.setString(3, firstName.trim());
            userStmt.setString(4, lastName.trim());
            userStmt.setString(5, email.trim());
            userStmt.executeUpdate();

            ResultSet userKeys = userStmt.getGeneratedKeys();
            if (!userKeys.next()) {
                userKeys.close();
                userStmt.close();
                con.rollback();
                return null;
            }
            int userId = userKeys.getInt(1);
            userKeys.close();
            userStmt.close();

            PreparedStatement teacherStmt = con.prepareStatement(teacherSql, Statement.RETURN_GENERATED_KEYS);
            teacherStmt.setInt(1, userId);
            teacherStmt.setString(2, specialization.trim());
            teacherStmt.executeUpdate();

            ResultSet teacherKeys = teacherStmt.getGeneratedKeys();
            if (!teacherKeys.next()) {
                teacherKeys.close();
                teacherStmt.close();
                con.rollback();
                return null;
            }
            int teacherId = teacherKeys.getInt(1);
            teacherKeys.close();
            teacherStmt.close();

            con.commit();
            return new Teacher(userId, username.trim(), password, firstName.trim(), lastName.trim(), email.trim(), teacherId, specialization.trim());
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return null;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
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
     * Finds a student by their {@code studentID}.
     *
     * @param studentID the student's ID
     * @return the matching {@link Student}, or {@code null} if not found
     */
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

    /**
     * Finds a teacher by their {@code teacherID}.
     *
     * @param teacherID the teacher's ID
     * @return the matching {@link Teacher}, or {@code null} if not found
     */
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