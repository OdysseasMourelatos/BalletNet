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