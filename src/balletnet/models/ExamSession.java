package balletnet.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Domain model representing a scheduled certification examination session (RAD / ISTD)
 * (mapped to the {@code exam_sessions} table).
 */
public class ExamSession {

    private int examID;
    private String examBody;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomName;
    private String status;
    private CourseGroup courseGroup;

    /**
     * Constructs an {@code ExamSession} instance.
     *
     * @param examID      the unique examination session identifier
     * @param examBody    the examining body (e.g. {@code RAD}, {@code ISTD})
     * @param examDate    the scheduled examination date
     * @param startTime   the examination start time
     * @param endTime     the examination end time
     * @param roomName    the assigned studio room name
     * @param status      the workflow status (e.g. {@code Προγραμματισμένη}, {@code Αναμονή Εξεταστή}, {@code Ολοκληρωμένη})
     * @param courseGroup the target {@link CourseGroup}
     */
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

    /**
     * Calculates the number of days remaining until this examination date.
     *
     * @return non-negative number of days remaining, or {@code 0} if the date is {@code null} or in the past
     */
    public long getDaysRemaining() {
        if (this.examDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), this.examDate);
        return Math.max(0, days);
    }
}