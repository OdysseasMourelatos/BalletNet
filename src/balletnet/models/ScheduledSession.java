package balletnet.models;

import java.time.LocalTime;

/**
 * Domain model representing a weekly scheduled class session
 * (mapped to the {@code scheduled_sessions} table).
 */
public class ScheduledSession {
    private int sessionID;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomName;
    private boolean isSubstitution;

    private CourseGroup courseGroup;
    private Teacher teacher;

    /**
     * Constructs a {@code ScheduledSession} instance.
     *
     * @param sessionID      the unique scheduled session identifier
     * @param dayOfWeek      the Greek day of week (e.g. {@code Δευτέρα})
     * @param startTime      the session start time
     * @param endTime        the session end time
     * @param roomName       the assigned studio room name
     * @param isSubstitution {@code true} if the session is covered by a substitute teacher
     * @param courseGroup    the associated {@link CourseGroup}
     * @param teacher        the assigned {@link Teacher}
     */
    public ScheduledSession(int sessionID, String dayOfWeek, LocalTime startTime, LocalTime endTime,
                            String roomName, boolean isSubstitution, CourseGroup courseGroup, Teacher teacher) {
        this.sessionID = sessionID;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomName = roomName;
        this.isSubstitution = isSubstitution;
        this.courseGroup = courseGroup;
        this.teacher = teacher;
    }

    public int getSessionID() {
        return sessionID;
    }

    public void setSessionID(int sessionID) {
        this.sessionID = sessionID;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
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

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }
}