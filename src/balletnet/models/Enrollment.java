package balletnet.models;

import java.time.LocalDate;
import java.util.List;

public class Enrollment {
    private Student student;
    private CourseGroup courseGroup;
    private LocalDate enrollmentDate;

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