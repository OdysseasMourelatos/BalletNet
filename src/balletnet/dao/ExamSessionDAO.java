package balletnet.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;

public class ExamSessionDAO {

    private static final List<ExamSession> examSessions = new ArrayList<>();
    private static int nextExamId = 204;

    static {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();

        CourseGroup intermediateFoundation = groups.get(0); // Group 1
        CourseGroup grade3Ballet = groups.get(1); // Group 2
        CourseGroup prePrimary = groups.get(2); // Group 3

        examSessions.add(new ExamSession(
                201, "RAD", LocalDate.of(2026, 12, 14),
                LocalTime.of(10, 0), LocalTime.of(12, 0),
                "Room 1 (Studio A)", "Προγραμματισμένη", intermediateFoundation
        ));

        examSessions.add(new ExamSession(
                202, "RAD", LocalDate.of(2026, 12, 16),
                LocalTime.of(11, 0), LocalTime.of(13, 0),
                "Room 1 (Studio A)", "Προγραμματισμένη", grade3Ballet
        ));

        examSessions.add(new ExamSession(
                203, "RAD", LocalDate.of(2026, 12, 19),
                LocalTime.of(14, 0), LocalTime.of(16, 0),
                "Room 2 (Studio B)", "Αναμονή Εξεταστή", prePrimary
        ));
    }

    public List<ExamSession> getAllExamSessions() {
        examSessions.sort(
                Comparator.comparing(ExamSession::getExamDate)
                        .thenComparing(ExamSession::getStartTime)
        );
        return examSessions;
    }

    public boolean checkExamRoomAvailability(String roomName, LocalDate examDate, LocalTime startTime, LocalTime endTime) {
        if (roomName == null || roomName.trim().isEmpty() || examDate == null || startTime == null || endTime == null) {
            return false;
        }
        String cleanRoom = roomName.trim();
        for (ExamSession ex : examSessions) {
            if (ex != null && ex.getRoomName() != null && ex.getExamDate() != null
                    && ex.getStartTime() != null && ex.getEndTime() != null
                    && ex.getRoomName().trim().equalsIgnoreCase(cleanRoom)
                    && ex.getExamDate().equals(examDate)) {
                boolean overlaps = startTime.isBefore(ex.getEndTime()) && endTime.isAfter(ex.getStartTime());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean addExamSession(String examBody, LocalDate examDate, LocalTime startTime, LocalTime endTime,
            String roomName, CourseGroup courseGroup) {
        if (examBody == null || examBody.trim().isEmpty()
                || roomName == null || roomName.trim().isEmpty()
                || examDate == null || startTime == null || endTime == null
                || courseGroup == null || !endTime.isAfter(startTime)) {
            return false;
        }
        String cleanBody = examBody.trim();
        String cleanRoom = roomName.trim();
        if (!checkExamRoomAvailability(cleanRoom, examDate, startTime, endTime)) {
            return false;
        }
        examSessions.add(new ExamSession(
                nextExamId++, cleanBody, examDate, startTime, endTime, cleanRoom, "Προγραμματισμένη", courseGroup
        ));
        return true;
    }

    public boolean toggleExamStatus(int examID) {
        for (ExamSession ex : examSessions) {
            if (ex.getExamID() == examID) {
                String current = ex.getStatus();
                if ("Προγραμματισμένη".equals(current)) {
                    ex.setStatus("Αναμονή Εξεταστή");
                } else if ("Αναμονή Εξεταστή".equals(current) || "Εκκρεμεί".equals(current)) {
                    ex.setStatus("Ολοκληρωμένη");
                } else {
                    ex.setStatus("Προγραμματισμένη");
                }
                return true;
            }
        }
        return false;
    }

    public boolean deleteExamSession(int examID) {
        return examSessions.removeIf(ex -> ex.getExamID() == examID);
    }
}
