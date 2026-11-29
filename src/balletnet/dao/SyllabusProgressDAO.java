package balletnet.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

public class SyllabusProgressDAO {
    private static final List<SyllabusProgress> syllabusHistory = new ArrayList<>();

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();
        LocalDateTime now = LocalDateTime.now();

        // Group 1: Intermediate Foundation (RAD) - με 2 εγγραφές ιστορικού
        CourseGroup group1 = groups.get(0);
        Teacher teacher1 = group1.getTeachers().get(0);
        syllabusHistory.add(new SyllabusProgress(
            1, 65, 50, 45, 30,
            "Εισαγωγή στα échappés sur les pointes.",
            now.minusDays(7), group1, teacher1
        ));
        syllabusHistory.add(new SyllabusProgress(
            2, 75, 60, 50, 40,
            "Ιδιαίτερη έμφαση στο échappé sur les pointes και στις ισορροπίες στο fondu.",
            now, group1, teacher1
        ));

        // Group 2: Grade 3 Ballet (RAD)
        CourseGroup group2 = groups.get(1);
        syllabusHistory.add(new SyllabusProgress(
            3, 35, 40, 20, 0,
            "Επανάληψη βασικών ασκήσεων μπάρας και προετοιμασία.",
            now, group2, group2.getTeachers().get(0)
        ));

        // Group 3: Pre-Primary in Dance (RAD) - αρχικό seed 0%
        CourseGroup group3 = groups.get(2);
        syllabusHistory.add(new SyllabusProgress(
            4, 0, 0, 0, 0,
            "",
            now, group3, group3.getTeachers().get(0)
        ));
    }

    public List<SyllabusProgress> getSyllabusHistory() {
        return syllabusHistory;
    }

    public List<SyllabusProgress> getSyllabusHistoryByCourseGroup(CourseGroup courseGroup) {
        List<SyllabusProgress> courseSyllabusHistory = new ArrayList<>();
        
        for (SyllabusProgress record : syllabusHistory) {
            if (record.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {
                courseSyllabusHistory.add(record);
            }
        }

        return courseSyllabusHistory;
    }
}