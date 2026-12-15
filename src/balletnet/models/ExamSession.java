package balletnet.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class ExamSession {

    private int examID;
    private String examBody;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomName;
    private String status;
    private CourseGroup courseGroup;

    public ExamSession(int examID, String examBody, LocalDate examDate, LocalTime startTime,
            LocalTime endTime, String roomName, String status, CourseGroup courseGroup) {
        this.examID = examID;
        this.examBody = examBody;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomName = roomName;
        this.status = status;
        this.courseGroup = courseGroup;
    }

    public int getExamID() {
        return examID;
    }

    public void setExamID(int examID) {
        this.examID = examID;
    }

    public String getExamBody() {
        return examBody;
    }

    public void setExamBody(String examBody) {
        this.examBody = examBody;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public CourseGroup getCourseGroup() {
        return courseGroup;
    }

    public void setCourseGroup(CourseGroup courseGroup) {
        this.courseGroup = courseGroup;
    }

    // ExamSession Methods defined in Class Diagram
    public long getDaysRemaining() {
        if (this.examDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), this.examDate);
        return Math.max(0, days);
    }
}