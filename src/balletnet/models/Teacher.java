package balletnet.models;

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
    
    //Teacher methods as defined in the class diagram
    public void updateClassProgress(CourseGroup courseGroup, double barreProgress, double centreProgress, double allegroProgress, double pointeProgress, String dailyLog) {
        Syllabus syllabus = courseGroup.getSyllabus();
        
        syllabus.updateClassProgress(barreProgress, centreProgress, allegroProgress, pointeProgress);
        syllabus.updateDailyLog(dailyLog);
    }

    public void updatePersonalStudentProgress(StudentProgress studentProgress, String readinessLevel, String personalComments, boolean isExamReady) {
        studentProgress.updatePersonalEvaluation(readinessLevel, personalComments, isExamReady, this);
    }
}
