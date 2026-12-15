package balletnet.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Domain model representing an instructional dance course group
 * (mapped to the {@code course_groups} table).
 */
public class CourseGroup {
    private int groupID;
    private String level;
    private int capacity;

    private List<Student> students;
    private List<Teacher> teachers;

    /**
     * Constructs a {@code CourseGroup} with optional student and teacher rosters.
     *
     * @param groupID  the unique course group identifier
     * @param level    the syllabus level / title (e.g. RAD Intermediate Foundation)
     * @param capacity the maximum number of students allowed in the group
     * @param students the list of enrolled students (initialized empty if {@code null})
     * @param teachers the list of assigned teachers (initialized empty if {@code null})
     */
    public CourseGroup(int groupID, String level, int capacity, List<Student> students, List<Teacher> teachers) {
        this.groupID = groupID;
        this.level = level;
        this.capacity = capacity;
        this.students = (students != null) ? students : new ArrayList<>();
        this.teachers = (teachers != null) ? teachers : new ArrayList<>();
    }

    public int getGroupID() {
        return groupID;
    }

    public void setGroupID(int groupID) {
        this.groupID = groupID;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    public List<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(List<Teacher> teachers) {
        this.teachers = teachers;
    }

    /**
     * Returns the number of currently enrolled students in this course group.
     *
     * @return count of active enrollments
     */
    public int getActiveEnrollmentsCount() {
        return (this.students != null) ? this.students.size() : 0;
    }

    /**
     * Checks whether the group still has open capacity for another student.
     *
     * @return {@code true} if active enrollments are below {@link #capacity}
     */
    public boolean hasAvailableCapacity() {
        return getActiveEnrollmentsCount() < this.capacity;
    }
}