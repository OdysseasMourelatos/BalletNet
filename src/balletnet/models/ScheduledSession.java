package balletnet.models;

import java.time.LocalTime;

public class ScheduledSession {
    private int sessionID;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomName;
    private boolean isSubstitution;

    private CourseGroup courseGroup;
    private Teacher teacher;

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