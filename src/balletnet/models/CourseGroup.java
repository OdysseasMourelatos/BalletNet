package balletnet.models;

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
        this.students = students;
        this.teachers = teachers;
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

    public List<Teacher> getTeachers() {
        return teachers;
    }

}