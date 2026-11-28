package balletnet.models;

import java.util.ArrayList;
import java.util.List;

public class CourseGroup {
    private int groupID;
    private String level;
    private int capacity;

    private List<Student> students;
    private List<Teacher> teachers;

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

    // CourseGroup Methods defined in Class Diagram
    public int getActiveEnrollmentsCount() {
        return (this.students != null) ? this.students.size() : 0;
    }

    public boolean hasAvailableCapacity() {
        return getActiveEnrollmentsCount() < this.capacity;
    }
}