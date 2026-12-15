package balletnet.models;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain model representing a timestamped syllabus completion snapshot for a course group
 * (mapped to the append-only {@code syllabus_progress} table).
 */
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

    /**
     * Constructs a {@code SyllabusProgress} snapshot and computes its overall completion percentage.
     *
     * @param progressID        the unique progress record identifier
     * @param barrePercentage   coverage percentage for Barre Work (0-100)
     * @param centrePercentage  coverage percentage for Port de Bras &amp; Centre (0-100)
     * @param allegroPercentage coverage percentage for Allegro &amp; Pirouettes (0-100)
     * @param pointePercentage  coverage percentage for Pointe Work (0-100)
     * @param dailyLog          internal instructor notes (not visible to students)
     * @param loggedAt          the timestamp when the snapshot was logged
     * @param courseGroup       the associated {@link CourseGroup}
     * @param teacher           the {@link Teacher} who recorded the snapshot (may be {@code null} for initial seed)
     */
    public SyllabusProgress(int progressID, int barrePercentage, int centrePercentage,
                            int allegroPercentage, int pointePercentage,
                            String dailyLog, LocalDateTime loggedAt, CourseGroup courseGroup, Teacher teacher) {
        this.progressID = progressID;
        this.barrePercentage = barrePercentage;
        this.centrePercentage = centrePercentage;
        this.allegroPercentage = allegroPercentage;
        this.pointePercentage = pointePercentage;
        this.dailyLog = dailyLog;
        this.loggedAt = loggedAt;
        this.courseGroup = courseGroup;
        this.teacher = teacher;

        this.completionPercentage = calculateCompletion();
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

    /**
     * Calculates the arithmetic mean completion percentage across all four syllabus modules.
     *
     * @return overall completion percentage (0.0-100.0)
     */
    public double calculateCompletion() {
        return (getBarrePercentage() + getCentrePercentage() + getAllegroPercentage() + getPointePercentage()) / 4.0;
    }

    /**
     * Selects the most recent {@code SyllabusProgress} entry from a list based on {@link #loggedAt}.
     *
     * @param history list of syllabus progress snapshots
     * @return the most recent record, or {@code null} if {@code history} is {@code null} or empty
     */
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