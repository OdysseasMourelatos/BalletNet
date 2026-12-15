package balletnet.models;

/**
 * Domain model representing a dance instructor (mapped to the {@code teachers} table).
 */
public class Teacher extends User {

    private int teacherID;
    private String specialization;

    /**
     * Constructs a {@code Teacher} user instance.
     *
     * @param userID         the base user identifier
     * @param username       the login username
     * @param password       the account password
     * @param firstName      the teacher's first name
     * @param lastName       the teacher's last name
     * @param email          the teacher's email address
     * @param teacherID      the unique teacher identifier
     * @param specialization the teacher's dance specialization or certification
     */
    public Teacher(int userID, String username, String password, String firstName, String lastName, String email, int teacherID, String specialization) {
        super(userID, username, password, firstName, lastName, email, Role.TEACHER);
        this.teacherID = teacherID;
        this.specialization = specialization;
    }

    public int getTeacherID() { 
        return teacherID; 
    }

    public void setTeacherID(int teacherID) {
        this.teacherID = teacherID; 
    }

    public String getSpecialization() {
        return specialization; 
    }

    public void setSpecialization(String specialization) { 
        this.specialization = specialization; 
    }

    /**
     * Returns the formatted teacher code (e.g. {@code #TEA-01}).
     *
     * @return formatted teacher code string
     */
    public String getFormattedTeacherCode() {
        return String.format("#TEA-%02d", this.teacherID);
    }
}
