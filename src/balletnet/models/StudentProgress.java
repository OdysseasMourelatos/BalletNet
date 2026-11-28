package balletnet.models;

import java.time.LocalDateTime;
import java.util.List;

public class StudentProgress {
    private int progressID;
    private LocalDateTime evaluatedAt;
    private String readinessLevel;
    private boolean isExamReady;
    private String personalComments;

    private Student student;
    private CourseGroup courseGroup;
    private Teacher teacher;

    public StudentProgress(int progressID, LocalDateTime evaluatedAt, String readinessLevel,
                           boolean isExamReady, String personalComments,
                           Student student, CourseGroup courseGroup, Teacher teacher) {
        this.progressID = progressID;
        this.evaluatedAt = evaluatedAt;
        this.readinessLevel = readinessLevel;
        this.isExamReady = isExamReady;
        this.personalComments = personalComments;
        this.student = student;
        this.courseGroup = courseGroup;
        this.teacher = teacher;
    }

    public int getProgressID() {
        return progressID;
    }

    public void setProgressID(int progressID) {
        this.progressID = progressID;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    public String getReadinessLevel() {
        return readinessLevel;
    }

    public void setReadinessLevel(String readinessLevel) {
        this.readinessLevel = readinessLevel;
    }

    public boolean isExamReady() {
        return isExamReady;
    }

    public void setExamReady(boolean isExamReady) {
        this.isExamReady = isExamReady;
    }

    public String getPersonalComments() {
        return personalComments;
    }

    public void setPersonalComments(String personalComments) {
        this.personalComments = personalComments;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public CourseGroup getCourseGroup() {
        return courseGroup;
    }

    public void setCourseGroup(CourseGroup courseGroup) {
        this.courseGroup = courseGroup;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    // StudentProgress Methods defined in Class Diagram
    public static StudentProgress getLatest(List<StudentProgress> history) {
        if (history == null || history.isEmpty()) {
            return null;
        }
        StudentProgress latest = history.get(0);
        for (StudentProgress record : history) {
            if (record.getEvaluatedAt() != null &&
                (latest.getEvaluatedAt() == null || record.getEvaluatedAt().isAfter(latest.getEvaluatedAt()))) {
                latest = record;
            }
        }
        return latest;
    }
}