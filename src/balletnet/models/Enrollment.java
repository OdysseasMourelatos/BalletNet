package balletnet.models;

import java.time.LocalDate;

/**
 * Association domain model linking a {@link Student} to a {@link CourseGroup}
 * with an enrollment start date (mapped to the {@code student_enrollments} table).
 */
public class Enrollment {
    private Student student;
    private CourseGroup courseGroup;
    private LocalDate enrollmentDate;

    /**
     * Constructs an {@code Enrollment} record.
     *
     * @param student        the enrolled student
     * @param courseGroup    the course group
     * @param enrollmentDate the date on which the student enrolled
     */
    public Enrollment(Student student, CourseGroup courseGroup, LocalDate enrollmentDate) {
        this.student = student;
        this.courseGroup = courseGroup;
        this.enrollmentDate = enrollmentDate;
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

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }
}