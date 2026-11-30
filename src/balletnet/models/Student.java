package balletnet.models;

public class Student extends User {
    private int studentID;
    private int age;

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

    public String getFormattedStudentCode() {
        return String.format("#STU-%02d", this.studentID);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        return "" + firstName.charAt(0) + lastName.charAt(0);
    }
}
