package balletnet.dao;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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

        // Αλφαβητική ταξινόμηση μαθητριών ανά τμήμα
        Collator greekCollator = Collator.getInstance(new Locale("el", "GR"));
        Comparator<Student> byName = Comparator
            .comparing(Student::getFirstName, greekCollator)
            .thenComparing(Student::getLastName, greekCollator);

        for (CourseGroup group : courseGroups) {
            group.getStudents().sort(byName);
        }
    }

    public List<CourseGroup> getCourseGroups() {
        return courseGroups;
    }

    public List<CourseGroup> getCourseGroupsByTeacher(Teacher teacher) {
        List<CourseGroup> groups = new ArrayList<>();
        for (CourseGroup courseGroup: courseGroups) {
            List<Teacher> teachers = courseGroup.getTeachers();
            for (Teacher t: teachers) {
                if (t.getTeacherID() == teacher.getTeacherID()) {
                    groups.add(courseGroup);
                    break;
                }
            }
        }
        return groups;
    }

    public Set<Integer> getStudentsByTeacher(Teacher teacher) {
        List<CourseGroup> groups = getCourseGroupsByTeacher(teacher);
        Set<Integer> uniqueStudentIds = new java.util.HashSet<>();
        if (groups != null && !groups.isEmpty()) {
            for (CourseGroup g : groups) {
                if (g.getStudents() != null) {
                    for (Student s : g.getStudents()) {
                        uniqueStudentIds.add(s.getStudentID());
                    }
                }
            }
        }
        return uniqueStudentIds;
    }

    public CourseGroup getCourseGroupByGroupID(int groupID) {
        for (CourseGroup group: getCourseGroups()) {
            if (group.getGroupID() == groupID) {
                return group;
            }
        }
        return null;
    }

    public boolean checkTeacherGroup(Teacher teacher, int groupID) {
        if (teacher == null) {
            return false;
        }
        List<CourseGroup> teacherGroups = getCourseGroupsByTeacher(teacher);
        if (teacherGroups != null) {
            for (CourseGroup g : teacherGroups) {
                if (g.getGroupID() == groupID) {
                    return true;
                }
            }
        }
        return false;
    }

    public Student getStudentByStudentID(int studentID, CourseGroup courseGroup) {
        if (courseGroup == null || courseGroup.getStudents() == null) {
            return null;
        }
        for (Student student : courseGroup.getStudents()) {
            if (student != null && studentID == student.getStudentID()) {
                return student;
            }
        }
        return null;
    }
}