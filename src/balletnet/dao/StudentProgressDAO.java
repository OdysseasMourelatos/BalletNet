package balletnet.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressDAO {
    
    public Map<Integer, List<StudentProgress>> getStudentsHistoryProgressByCourseGroup(CourseGroup courseGroup) {
        Map<Integer, List<StudentProgress>> historyStudentsProgress = new HashMap<>();
        if (courseGroup == null) {
            return historyStudentsProgress;
        }

        for (StudentProgress studentProgress : studentsProgress) {
            if (studentProgress.getCourseGroup() != null &&
                studentProgress.getStudent() != null &&
                studentProgress.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {

                int studentId = studentProgress.getStudent().getStudentID();
                historyStudentsProgress
                    .computeIfAbsent(studentId, k -> new ArrayList<>())
                    .add(studentProgress);
            }
        }

        for (List<StudentProgress> list : historyStudentsProgress.values()) {
            list.sort(Comparator.comparing(StudentProgress::getEvaluatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        return historyStudentsProgress;
    }

    public Map<Integer, StudentProgress> getStudentsLatestProgressByCourseGroup(Map<Integer, List<StudentProgress>> history) {
        Map<Integer, StudentProgress> latestStudentsProgress = new HashMap<>();
        if (history == null) {
            return latestStudentsProgress;
        }

        for (Map.Entry<Integer, List<StudentProgress>> entry : history.entrySet()) {
            List<StudentProgress> list = entry.getValue();
            if (list != null && !list.isEmpty()) {
                latestStudentsProgress.put(entry.getKey(), list.get(0));
            }
        }
    
        return latestStudentsProgress;
    }

    public int getNumberOfStudentsReadyForExam(Map<Integer, StudentProgress> studentsLatestProgress) {
        int totalReady = 0;
        if (studentsLatestProgress == null) {
            return totalReady;
        }
        for (StudentProgress sp : studentsLatestProgress.values()) {
            if (sp != null && sp.isExamReady()) {
                totalReady++;
            }
        }
        return totalReady;
    }

    public boolean addStudentProgress(String readinessLevel, String personalComments, boolean isExamReady,
                                      Student student, CourseGroup courseGroup, Teacher teacher) {
        if (student == null || courseGroup == null || teacher == null) {
            return false;
        }

        String cleanLevel = (readinessLevel != null) ? readinessLevel.trim() : "";
        String cleanComments = (personalComments != null) ? personalComments.trim() : "";

        if (cleanLevel.isEmpty()) {
            return false;
        }

        StudentProgress latest = getStudentsLatestProgressByCourseGroup(courseGroup)
                .get(student.getStudentID());

        if (latest != null) {
            String latestLevel = (latest.getReadinessLevel() != null) ? latest.getReadinessLevel().trim() : "";
            String latestComments = (latest.getPersonalComments() != null) ? latest.getPersonalComments().trim() : "";

            boolean isUnchanged = latestLevel.equals(cleanLevel)
                    && latest.isExamReady() == isExamReady
                    && latestComments.equals(cleanComments);

            if (isUnchanged) {
                return false;
            }
        }

        StudentProgress progress = new StudentProgress(
            progressCounter++,
            LocalDateTime.now(),
            cleanLevel,
            isExamReady,
            cleanComments,
            student,
            courseGroup,
            teacher
        );
        studentsProgress.add(progress);
        return true;
    }
}