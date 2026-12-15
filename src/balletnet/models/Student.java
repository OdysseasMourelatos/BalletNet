package balletnet.models;

/**
 * Domain model representing an enrolled dance student (mapped to the {@code students} table).
 */
public class Student extends User {
    private int studentID;
    private int age;

    /**
     * Constructs a {@code Student} user instance.
     *
     * @param userID    the base user identifier
     * @param username  the login username
     * @param password  the account password
     * @param firstName the student's first name
     * @param lastName  the student's last name
     * @param email     the student's email address
     * @param studentID the unique student identifier
     * @param age       the student's age in years
     */
    public Student(int userID, String username, String password, String firstName, String lastName, String email, int studentID, int age) {
        super(userID, username, password, firstName, lastName, email, Role.STUDENT);
        this.studentID = studentID;
        this.age = age;
    }

    public int getStudentID() { 
        return studentID; 
    }

    public void setStudentID(int studentID) {
        this.studentID = studentID; 
    }

    public int getAge() {
        return age; 
    }

    public void setAge(int age) { 
        this.age = age; 
    }

    /**
     * Returns the formatted student code (e.g. {@code #STU-01}).
     *
     * @return formatted student code string
     */
    public String getFormattedStudentCode() {
        return String.format("#STU-%02d", this.studentID);
    }
}
