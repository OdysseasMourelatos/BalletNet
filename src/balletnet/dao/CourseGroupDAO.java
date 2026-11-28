package balletnet.dao;

import java.util.ArrayList;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.Teacher;

public class CourseGroupDAO {
    private static final List<CourseGroup> courseGroups = new ArrayList<>();

    static {
        courseGroups.add(new CourseGroup(1, "Intermediate Foundation (RAD)", 12, new ArrayList<>(), new ArrayList<>()));
        courseGroups.add(new CourseGroup(2, "Grade 3 Ballet (RAD)", 15, new ArrayList<>(), new ArrayList<>()));

        UserDAO userDAO = new UserDAO();
        List<Student> students = userDAO.getStudents();
        List<Teacher> teachers = userDAO.getTeachers();

        int studentIndex = 0;
        for (Student student : students) {
            if (studentIndex < 10) {
                courseGroups.get(0).getStudents().add(student);
            } else {
                courseGroups.get(1).getStudents().add(student);
            }
            studentIndex++;
        }

        courseGroups.get(0).getTeachers().add(teachers.get(0));
        courseGroups.get(1).getTeachers().add(teachers.get(0));
        courseGroups.get(0).getTeachers().add(teachers.get(2));

        courseGroups.add(new CourseGroup(3, "Pre-Primary in Dance (RAD)", 10, new ArrayList<>(), new ArrayList<>()));
        courseGroups.get(2).getTeachers().add(teachers.get(2));

        // Κοινή μαθήτρια (students.get(0)) και στο 2ο τμήμα
        courseGroups.get(1).getStudents().add(students.get(0));
    }

    public List<CourseGroup> getCourseGroups() {
        return courseGroups;
    }
}