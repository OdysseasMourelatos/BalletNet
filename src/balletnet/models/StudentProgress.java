package balletnet.models;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain model representing a timestamped individual technical evaluation for a student
 * within a course group (mapped to the append-only {@code student_progress} table).
 */
public class StudentProgress {
    private int progressID;
    private LocalDateTime evaluatedAt;
    private String readinessLevel;
    private boolean isExamReady;
    private String personalComments;

    private Student student;
    private CourseGroup courseGroup;
    private Teacher teacher;

    /**
     * Constructs a {@code StudentProgress} evaluation record.
     *
     * @param progressID       the unique evaluation identifier
     * @param evaluatedAt      the timestamp when the evaluation was submitted
     * @param readinessLevel   technical readiness label (e.g. {@code Προχωρημένη}, {@code Υπό εξέλιξη})
     * @param isExamReady      {@code true} if the student is certified ready for certification exams
     * @param personalComments personalized instructor feedback
     * @param student          the evaluated {@link Student}
     * @param courseGroup      the {@link CourseGroup} context
     * @param teacher          the evaluating {@link Teacher}
     */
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

    /**
     * Selects the most recent {@code StudentProgress} entry from a list based on {@link #evaluatedAt}.
     *
     * @param history list of student evaluation records
     * @return the latest evaluation record, or {@code null} if {@code history} is {@code null} or empty
     */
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