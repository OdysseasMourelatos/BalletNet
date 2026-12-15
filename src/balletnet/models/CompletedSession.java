package balletnet.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain model representing an actual conducted class session and its attendance roster
 * (mapped to the {@code completed_sessions} and {@code session_attendance} tables).
 */
public class CompletedSession {
    private int completedSessionID;
    private LocalDate sessionDate;
    private boolean isSubstitution;

    private CourseGroup courseGroup;
    private ScheduledSession scheduledSession;
    private List<Student> presentStudents;

    /**
     * Constructs a {@code CompletedSession} record.
     *
     * @param completedSessionID the unique completed session identifier
     * @param sessionDate        the date on which the class was held
     * @param isSubstitution     {@code true} if taught by a substitute instructor
     * @param courseGroup        the associated {@link CourseGroup}
     * @param scheduledSession   the optional originating {@link ScheduledSession}
     * @param presentStudents    the list of students marked present (initialized empty if {@code null})
     */
    public CompletedSession(int completedSessionID, LocalDate sessionDate, boolean isSubstitution,
                            CourseGroup courseGroup, ScheduledSession scheduledSession,
                            List<Student> presentStudents) {
        this.completedSessionID = completedSessionID;
        this.sessionDate = sessionDate;
        this.isSubstitution = isSubstitution;
        this.courseGroup = courseGroup;
        this.scheduledSession = scheduledSession;
        this.presentStudents = (presentStudents != null) ? presentStudents : new ArrayList<>();
    }

    public int getCompletedSessionID() {
        return completedSessionID;
    }

    public void setCompletedSessionID(int completedSessionID) {
        this.completedSessionID = completedSessionID;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public boolean isSubstitution() {
        return isSubstitution;
    }

    public void setSubstitution(boolean isSubstitution) {
        this.isSubstitution = isSubstitution;
    }

    public CourseGroup getCourseGroup() {
        return courseGroup;
    }

    public void setCourseGroup(CourseGroup courseGroup) {
        this.courseGroup = courseGroup;
    }

    public ScheduledSession getScheduledSession() {
        return scheduledSession;
    }

    public void setScheduledSession(ScheduledSession scheduledSession) {
        this.scheduledSession = scheduledSession;
    }

    public List<Student> getPresentStudents() {
        return presentStudents;
    }

    public void setPresentStudents(List<Student> presentStudents) {
        this.presentStudents = presentStudents;
    }

    /**
     * Returns the total number of students marked present in this session.
     *
     * @return count of present students
     */
    public int getPresentCount() {
        return (this.presentStudents != null) ? this.presentStudents.size() : 0;
    }
}