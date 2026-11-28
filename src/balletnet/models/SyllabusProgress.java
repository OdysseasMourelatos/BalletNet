package balletnet.models;

import java.time.LocalDateTime;

public class SyllabusProgress {
    private int progressID;
    private double barreProgress;
    private double centreProgress;
    private double allegroProgress;
    private double pointeProgress;
    private double completionPercentage;
    private String dailyLog;
    private LocalDateTime loggedAt;

    private CourseGroup courseGroup;
    private Teacher teacher;

    public SyllabusProgress(int progressID,  double barreProgress, double centreProgress, double allegroProgress, double pointeProgress, double completionPercentage, String dailyLog, String groupID, LocalDateTime loggedAt, CourseGroup courseGroup, Teacher teacher) {
        this.progressID = progressID;
        this.barreProgress = barreProgress;
        this.centreProgress = centreProgress;
        this.allegroProgress = allegroProgress;
        this.pointeProgress = pointeProgress;
        this.completionPercentage = completionPercentage;
        this.dailyLog = dailyLog;
        this.loggedAt = loggedAt;
        this.courseGroup = courseGroup;
        this.teacher = teacher;
    }

    public int getProgressID() {
        return progressID;
    }

    public void getProgressID(int progressID) {
        this.progressID = progressID;
    }

    public double getBarreProgress() {
        return barreProgress;
    }

    public void setBarreProgress(double barreProgress) {
        this.barreProgress = barreProgress;
    }

    public double getCentreProgress() {
        return centreProgress;
    }

    public void setCentreProgress(double centreProgress) {
        this.centreProgress = centreProgress;
    }

    public double getAllegroProgress() {
        return allegroProgress;
    }

    public void setAllegroProgress(double allegroProgress) {
        this.allegroProgress = allegroProgress;
    }

    public double getPointeProgress() {
        return pointeProgress;
    }

    public void setPointeProgress(double pointeProgress) {
        this.pointeProgress = pointeProgress;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public String getDailyLog() {
        return dailyLog;
    }

    public void setDailyLog(String dailyLog) {
        this.dailyLog = dailyLog;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public void setEvaluatedAt(LocalDateTime loggedAt) {
        this.loggedAt = loggedAt;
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

    //SyllabusProgress Methods defined in Class Diagram
    public double calculateCompletion() {
        return (getBarreProgress() + getCentreProgress() + getAllegroProgress() + getPointeProgress()) / 4;
    }


}