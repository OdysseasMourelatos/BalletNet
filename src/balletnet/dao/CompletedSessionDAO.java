package balletnet.dao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import balletnet.models.CompletedSession;
import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Student;

public class CompletedSessionDAO {

    private static final List<CompletedSession> completedSessions = new ArrayList<>();

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();

        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();
        List<ScheduledSession> scheduledSessions = scheduledSessionDAO.getAllSessions();

        CourseGroup intermediateFoundation = groups.get(0); // Group 1: 10 μαθήτριες
        CourseGroup grade3Ballet           = groups.get(1); // Group 2: 8 μαθήτριες
        CourseGroup prePrimary             = groups.get(2); // Group 3: δεν έχει ξεκινήσει ακόμα

        List<Student> g1Students = intermediateFoundation.getStudents();
        List<Student> g2Students = grade3Ballet.getStudents();

        ScheduledSession monInterm = scheduledSessions.get(0); // 101: Δευτέρα - Intermediate Foundation
        ScheduledSession wedInterm = scheduledSessions.get(1); // 102: Τετάρτη - Intermediate Foundation
        ScheduledSession wedGrade3 = scheduledSessions.get(2); // 103: Τετάρτη - Grade 3 (αναπλήρωση)
        ScheduledSession friGrade3 = scheduledSessions.get(3); // 104: Παρασκευή - Grade 3

        int sessionId = 1001;

        // =========================================================================
        // 1. Intermediate Foundation (RAD) - 10 μαθήτριες, 8 ολοκληρωμένα μαθήματα
        //    - index 0 (Μαρία Γεωργίου): 8/8 (100%)
        //    - index 2 (Χριστίνα Οικονόμου), 3, 5, 8: 7/8 (87.5%)
        //    - index 1 (Ιωάννα Παπαδοπούλου), 4, 7: 6/8 (75%)
        //    - index 6 («Πολλές απουσίες - κάτω από το όριο»): 3/8 (37.5%)
        //    - index 9 (Νέα μαθήτρια - χωρίς αξιολόγηση): 2/8 (25% - γράφτηκε πρόσφατα)
        // =========================================================================
        LocalDate[] g1Dates = {
            LocalDate.of(2026, 11, 2),  // Δευτέρα
            LocalDate.of(2026, 11, 4),  // Τετάρτη
            LocalDate.of(2026, 11, 9),  // Δευτέρα
            LocalDate.of(2026, 11, 11), // Τετάρτη
            LocalDate.of(2026, 11, 16), // Δευτέρα
            LocalDate.of(2026, 11, 18), // Τετάρτη
            LocalDate.of(2026, 11, 23), // Δευτέρα
            LocalDate.of(2026, 11, 25)  // Τετάρτη
        };

        for (int sIdx = 0; sIdx < g1Dates.length; sIdx++) {
            ScheduledSession sched = (sIdx % 2 == 0) ? monInterm : wedInterm;
            List<Student> present = new ArrayList<>();

            for (int i = 0; i < g1Students.size(); i++) {
                boolean attended = true;
                if (i == 6) {
                    // Πολλές απουσίες: παρούσα μόνο στα μαθήματα 0, 2, 5
                    attended = (sIdx == 0 || sIdx == 2 || sIdx == 5);
                } else if (i == 9) {
                    // Νέα μαθήτρια: γράφτηκε στα 2 τελευταία μαθήματα (6, 7)
                    attended = (sIdx >= 6);
                } else if (i == 1 || i == 4 || i == 7) {
                    // 2 απουσίες
                    attended = (sIdx != 1 && sIdx != 4);
                } else if (i == 2 || i == 3 || i == 5 || i == 8) {
                    // 1 απουσία
                    attended = (sIdx != (i % g1Dates.length));
                }

                if (attended) {
                    present.add(g1Students.get(i));
                }
            }

            completedSessions.add(new CompletedSession(
                sessionId++, g1Dates[sIdx], false, intermediateFoundation, sched, present
            ));
        }

        // =========================================================================
        // 2. Grade 3 Ballet (RAD) - 8 μαθήτριες, 6 ολοκληρωμένα μαθήματα
        //    - index 0, 1, 3: 6/6 (100%)
        //    - index 2, 5, 7 (Μαρία Γεωργίου): 5/6 (83.3%)
        //    - index 4 («Αρκετές απουσίες»): 3/6 (50%)
        //    - index 6 (Νέα μαθήτρια - χωρίς αξιολόγηση): 1/6 (16.7%)
        // =========================================================================
        LocalDate[] g2Dates = {
            LocalDate.of(2026, 11, 6),  // Παρασκευή
            LocalDate.of(2026, 11, 11), // Τετάρτη (αναπλήρωση)
            LocalDate.of(2026, 11, 13), // Παρασκευή
            LocalDate.of(2026, 11, 18), // Τετάρτη (αναπλήρωση)
            LocalDate.of(2026, 11, 20), // Παρασκευή
            LocalDate.of(2026, 11, 27)  // Παρασκευή
        };

        for (int sIdx = 0; sIdx < g2Dates.length; sIdx++) {
            boolean isSub = (sIdx == 1 || sIdx == 3);
            ScheduledSession sched = isSub ? wedGrade3 : friGrade3;
            List<Student> present = new ArrayList<>();

            for (int i = 0; i < g2Students.size(); i++) {
                boolean attended = true;
                if (i == 4) {
                    // Αρκετές απουσίες: παρούσα μόνο στα μαθήματα 0, 2, 4
                    attended = (sIdx % 2 == 0);
                } else if (i == 6) {
                    // Νέα μαθήτρια: παρούσα μόνο στο τελευταίο μάθημα (5)
                    attended = (sIdx == 5);
                } else if (i == 2 || i == 5 || i == 7) {
                    // 1 απουσία
                    attended = (sIdx != (i % g2Dates.length));
                }

                if (attended) {
                    present.add(g2Students.get(i));
                }
            }

            completedSessions.add(new CompletedSession(
                sessionId++, g2Dates[sIdx], isSub, grade3Ballet, sched, present
            ));
        }

        // 3. Pre-Primary in Dance (RAD) - χωρίς ολοκληρωμένα μαθήματα ακόμα (όπως και στο SyllabusProgressDAO)
    }

    public List<CompletedSession> getCompletedSessions() {
        return completedSessions;
    }

    public Map<Integer, Integer> getAttendedSessionsOfStudents(CourseGroup courseGroup) {
        Map<Integer, Integer> attendedSessions = new HashMap<>();
        if (courseGroup == null) {
            return attendedSessions;
        }

        if (courseGroup.getStudents() != null) {
            for (Student st : courseGroup.getStudents()) {
                if (st != null) {
                    attendedSessions.put(st.getStudentID(), 0);
                }
            }
        }

        for (CompletedSession completedSession : completedSessions) {
            if (completedSession.getCourseGroup() != null &&
                completedSession.getCourseGroup().getGroupID() == courseGroup.getGroupID()) {

                List<Student> attended = completedSession.getPresentStudents();
                if (attended != null) {
                    for (Student st : attended) {
                        if (st != null) {
                            attendedSessions.merge(st.getStudentID(), 1, Integer::sum);
                        }
                    }
                }
            }
        }

        return attendedSessions;
    }

    public Map<Integer, Integer> getTotalEligibleSessionsOfStudents(CourseGroup courseGroup) {
        Map<Integer, Integer> totalSessionsMap = new HashMap<>();
        if (courseGroup == null) {
            return totalSessionsMap;
        }

        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
        Map<Integer, LocalDate> enrollmentDates = enrollmentDAO.getEnrollmentDatesByCourseGroup(courseGroup);

        for (Integer studentId : enrollmentDates.keySet()) {
            totalSessionsMap.put(studentId, 0);
        }

        for (CompletedSession cs : completedSessions) {
            if (cs.getCourseGroup() != null &&
                cs.getCourseGroup().getGroupID() == courseGroup.getGroupID() &&
                cs.getSessionDate() != null) {

                for (Map.Entry<Integer, LocalDate> entry : enrollmentDates.entrySet()) {
                    LocalDate enrolledAt = entry.getValue();
                    if (enrolledAt == null || !cs.getSessionDate().isBefore(enrolledAt)) {
                        totalSessionsMap.merge(entry.getKey(), 1, Integer::sum);
                    }
                }
            }
        }

        return totalSessionsMap;
    }

    public Map<Integer, List<Integer>> getAttendedAndTotalSessionsOfStudents(CourseGroup courseGroup) {
        Map<Integer, List<Integer>> attendanceSummary = new HashMap<>();
        if (courseGroup == null) {
            return attendanceSummary;
        }

        Map<Integer, Integer> attendedMap = getAttendedSessionsOfStudents(courseGroup);
        Map<Integer, Integer> totalMap = getTotalEligibleSessionsOfStudents(courseGroup);

        if (courseGroup.getStudents() != null) {
            for (Student st : courseGroup.getStudents()) {
                if (st != null) {
                    int studentId = st.getStudentID();
                    int attended = attendedMap.getOrDefault(studentId, 0);
                    int total = totalMap.getOrDefault(studentId, 0);
                    attendanceSummary.put(studentId, java.util.Arrays.asList(attended, total));
                }
            }
        }

        return attendanceSummary;
    }
}