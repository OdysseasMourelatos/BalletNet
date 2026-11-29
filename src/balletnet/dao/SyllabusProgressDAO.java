package balletnet.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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

        // Group 1: Intermediate Foundation (RAD) - με καταχωρήσεις και από τις 2 δασκάλες
        CourseGroup group1 = groups.get(0);
        Teacher teacher1 = group1.getTeachers().get(0);
        Teacher teacher2 = (group1.getTeachers().size() > 1) ? group1.getTeachers().get(1) : teacher1;

        syllabusHistory.add(new SyllabusProgress(
            1, 65, 50, 45, 30,
            "Εισαγωγή στα échappés sur les pointes.",
            now.minusDays(7), group1, teacher1
        ));
        syllabusHistory.add(new SyllabusProgress(
            2, 70, 55, 48, 35,
            "Επανάληψη adagio στο κέντρο και έλεγχος ευθυγράμμισης.",
            now.minusDays(3), group1, teacher2
        ));
        syllabusHistory.add(new SyllabusProgress(
            3, 75, 60, 50, 40,
            "Ιδιαίτερη έμφαση στο échappé sur les pointes και στις ισορροπίες στο fondu.",
            now, group1, teacher1
        ));

        // Group 2: Grade 3 Ballet (RAD)
        CourseGroup group2 = groups.get(1);
        syllabusHistory.add(new SyllabusProgress(
            4, 35, 40, 20, 0,
            "Επανάληψη βασικών ασκήσεων μπάρας και προετοιμασία.",
            now, group2, group2.getTeachers().get(0)
        ));

        // Group 3: Pre-Primary in Dance (RAD) - χωρίς εγγραφές (δεν έχει ξεκινήσει)
    }

    public List<SyllabusProgress> getSyllabusHistory() {
        return syllabusHistory;
    }

    public List<SyllabusProgress> getSyllabusHistoryByCourseGroup(CourseGroup courseGroup) {
        List<SyllabusProgress> courseSyllabusHistory = new ArrayList<>();
        if (courseGroup == null) {
            return courseSyllabusHistory;
        }
        
        for (SyllabusProgress record : syllabusHistory) {
            if (record.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {
                courseSyllabusHistory.add(record);
            }
        }

        courseSyllabusHistory.sort(
            Comparator.comparing(SyllabusProgress::getLoggedAt, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        return courseSyllabusHistory;
    }

    private static int nextId = 5;

    public boolean addSyllabusProgress(int barrePercentage, int centrePercentage, int allegroPercentage,
                                   int pointePercentage, String dailyLog, CourseGroup courseGroup, Teacher teacher) {
    
        String cleanLog = (dailyLog != null) ? dailyLog.trim() : "";
        SyllabusProgress latest = SyllabusProgress.getLatest(getSyllabusHistoryByCourseGroup(courseGroup));

        if (latest != null) {
            String latestLog = (latest.getDailyLog() != null) ? latest.getDailyLog().trim() : "";
            
            boolean isUnchanged = latest.getBarrePercentage() == barrePercentage
                            && latest.getCentrePercentage() == centrePercentage
                            && latest.getAllegroPercentage() == allegroPercentage
                            && latest.getPointePercentage() == pointePercentage
                            && latestLog.equals(cleanLog);

            if (isUnchanged) {
                return false;
            }
        }

        SyllabusProgress progress = new SyllabusProgress(
            nextId++,
            barrePercentage,
            centrePercentage,
            allegroPercentage,
            pointePercentage,
            cleanLog,
            LocalDateTime.now(),
            courseGroup,
            teacher
        );
        syllabusHistory.add(progress);
        return true;
    }
}