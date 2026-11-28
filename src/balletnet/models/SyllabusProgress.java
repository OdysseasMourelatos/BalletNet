package balletnet.models;

import java.time.LocalDateTime;
import java.util.List;

public class SyllabusProgress {
    private int progressID;
    private int barrePercentage;
    private int centrePercentage;
    private int allegroPercentage;
    private int pointePercentage;
    private double completionPercentage;
    private String dailyLog;
    private LocalDateTime loggedAt;

    private CourseGroup courseGroup;
    private Teacher teacher;

    public SyllabusProgress(int progressID, int barrePercentage, int centrePercentage,
                            int allegroPercentage, int pointePercentage, double completionPercentage,
                            String dailyLog, LocalDateTime loggedAt, CourseGroup courseGroup, Teacher teacher) {
        this.progressID = progressID;
        this.barrePercentage = barrePercentage;
        this.centrePercentage = centrePercentage;
        this.allegroPercentage = allegroPercentage;
        this.pointePercentage = pointePercentage;
        this.completionPercentage = completionPercentage;
        this.dailyLog = dailyLog;
        this.loggedAt = loggedAt;
        this.courseGroup = courseGroup;
        this.teacher = teacher;
    }

    public int getProgressID() {
        return progressID;
    }

    public void setProgressID(int progressID) {
        this.progressID = progressID;
    }

    public int getBarrePercentage() {
        return barrePercentage;
    }

    public void setBarrePercentage(int barrePercentage) {
        this.barrePercentage = barrePercentage;
    }

    public int getCentrePercentage() {
        return centrePercentage;
    }

    public void setCentrePercentage(int centrePercentage) {
        this.centrePercentage = centrePercentage;
    }

    public int getAllegroPercentage() {
        return allegroPercentage;
    }

    public void setAllegroPercentage(int allegroPercentage) {
        this.allegroPercentage = allegroPercentage;
    }

    public int getPointePercentage() {
        return pointePercentage;
    }

    public void setPointePercentage(int pointePercentage) {
        this.pointePercentage = pointePercentage;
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

    public void setLoggedAt(LocalDateTime loggedAt) {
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

    // SyllabusProgress Methods defined in Class Diagram
    public double calculateCompletion() {
        return (getBarrePercentage() + getCentrePercentage() + getAllegroPercentage() + getPointePercentage()) / 4.0;
    }

    public static SyllabusProgress getLatest(List<SyllabusProgress> history) {
        if (history == null || history.isEmpty()) {
            return null;
        }
        SyllabusProgress latest = history.get(0);
        for (SyllabusProgress record : history) {
            if (record.getLoggedAt() != null &&
                (latest.getLoggedAt() == null || record.getLoggedAt().isAfter(latest.getLoggedAt()))) {
                latest = record;
            }
        }
        return latest;
    }
}