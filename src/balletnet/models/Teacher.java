package balletnet.models;

import balletnet.dao.StudentProgressDAO;
import balletnet.dao.SyllabusProgressDAO;

public class Teacher extends User {

    private int teacherID;
    private String specialization;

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

    public String getFormattedTeacherCode() {
        return String.format("#TEA-%02d", this.teacherID);
    }

    //Teacher Methods defined in Class Diagram
    public boolean updateClassProgress(CourseGroup courseGroup, int barrePercentage, int centrePercentage, int allegroPercentage, int pointePercentage, String dailyLog) throws Exception{
        SyllabusProgressDAO syllabusProgressDAO = new SyllabusProgressDAO();
        return syllabusProgressDAO.addSyllabusProgress(barrePercentage, centrePercentage, allegroPercentage, pointePercentage, dailyLog, courseGroup, this);
    }

    public boolean updatePersonalStudentProgress(String readinessLevel, String personalComments, boolean isExamReady, Student student, CourseGroup courseGroup) throws Exception{
        StudentProgressDAO studentProgressDAO = new StudentProgressDAO();
        return studentProgressDAO.addStudentProgress(readinessLevel, personalComments, isExamReady, student, courseGroup, this);
    }
}
