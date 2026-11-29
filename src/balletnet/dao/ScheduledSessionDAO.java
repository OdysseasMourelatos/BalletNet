package balletnet.dao;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Teacher;

public class ScheduledSessionDAO {

    private static final List<ScheduledSession> sessions = new ArrayList<>();

    static {
        UserDAO userDAO = new UserDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        List<Teacher> teachers = userDAO.getTeachers();
        List<CourseGroup> groups = courseGroupDAO.getCourseGroups();

        Teacher kyriakidou = teachers.get(0); // Ελένη Κυριακίδου
        Teacher dimitriou  = teachers.get(1); // Δέσποινα Δημητρίου
        Teacher kara       = teachers.get(2); // Άννα Καρά

        CourseGroup intermediateFoundation = groups.get(0); // Intermediate Foundation (RAD)
        CourseGroup grade3Ballet           = groups.get(1); // Grade 3 Ballet (RAD)
        CourseGroup prePrimary             = groups.get(2); // Pre-Primary in Dance (RAD)

        // Δευτέρα - Intermediate Foundation (Κυριακίδου)
        sessions.add(new ScheduledSession(
                101, "Δευτέρα", LocalTime.of(17, 0), LocalTime.of(18, 30),
                "Room 1 (Studio A)", false, intermediateFoundation, kyriakidou
        ));

        // Τετάρτη - Intermediate Foundation (Κυριακίδου)
        sessions.add(new ScheduledSession(
                102, "Τετάρτη", LocalTime.of(17, 0), LocalTime.of(18, 30),
                "Room 1 (Studio A)", false, intermediateFoundation, kyriakidou
        ));

        // Τετάρτη - Grade 3 Ballet (αναπλήρωση από Καρά)
        sessions.add(new ScheduledSession(
                103, "Τετάρτη", LocalTime.of(18, 30), LocalTime.of(20, 0),
                "Room 2 (Studio B)", true, grade3Ballet, kara
        ));

        // Παρασκευή - Grade 3 Ballet (Κυριακίδου)
        sessions.add(new ScheduledSession(
                104, "Παρασκευή", LocalTime.of(17, 0), LocalTime.of(18, 30),
                "Room 2 (Studio B)", false, grade3Ballet, kyriakidou
        ));

        // Σάββατο - Pre-Primary in Dance (Καρά)
        sessions.add(new ScheduledSession(
                105, "Σάββατο", LocalTime.of(10, 30), LocalTime.of(11, 30),
                "Room 1 (Studio A)", false, prePrimary, kara
        ));
    }

    public List<ScheduledSession> getAllSessions() {
        return sessions;
    }

    public List<ScheduledSession> getSessionsByTeacher(Teacher teacher) {
        List<ScheduledSession> result = new ArrayList<>();
        if (teacher == null) {
            return result;
        }
        for (ScheduledSession s : sessions) {
            if (s.getTeacher() != null && s.getTeacher().getTeacherID() == teacher.getTeacherID()) {
                result.add(s);
            }
        }
        return result;
    }

    public Set<String> getRoomsByTeacher(Teacher teacher) {
        Set<String> rooms = new java.util.TreeSet<>();
        for (ScheduledSession s : getSessionsByTeacher(teacher)) {
            if (s.getRoomName() != null && !s.getRoomName().trim().isEmpty()) {
                rooms.add(s.getRoomName());
            }
        }
        return rooms;
    }
}