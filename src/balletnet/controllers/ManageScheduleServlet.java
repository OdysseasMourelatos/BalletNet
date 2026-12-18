package balletnet.controllers;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import balletnet.dao.CompletedSessionDAO;
import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.dao.UserDAO;
import balletnet.models.CompletedSession;
import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Secretary;
import balletnet.models.Student;
import balletnet.models.Teacher;

/**
 * Secretary controller servlet for weekly schedule management and session attendance
 * recording (mapped to {@code /schedule}).
 * Follows the Post-Redirect-Get (PRG) pattern for all write operations.
 */
public class ManageScheduleServlet extends SecretaryBaseServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Loads the weekly timetable, completed session history, and group student rosters,
     * then forwards to {@code manage_schedule.jsp}.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Secretary secretary = requireSecretary(request, response, true);
        if (secretary == null) {
            return;
        }

        populateCommonSecretaryAttributes(request);

        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        CompletedSessionDAO completedSessionDAO = new CompletedSessionDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        List<ScheduledSession> sessions = scheduledSessionDAO.getAllSessions();
        Map<Integer, List<CompletedSession>> completedByGroup = new HashMap<>();
        Map<Integer, List<Student>> studentsByGroup = new HashMap<>();

        try {
            for (CourseGroup group : courseGroupDAO.getCourseGroups()) {
                completedByGroup.put(group.getGroupID(), completedSessionDAO.getCompletedSessionsByCourseGroup(group.getGroupID()));
                studentsByGroup.put(group.getGroupID(), group.getStudents());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("schedule_data", true);
        request.setAttribute("sessions", sessions);
        request.setAttribute("completedByGroup", completedByGroup);
        request.setAttribute("studentsByGroup", studentsByGroup);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/manage_schedule.jsp").forward(request, response);
    }

    /**
     * Handles schedule and attendance mutations ({@code addSession}, {@code editSession},
     * {@code toggleSubstitution}, {@code deleteSession}, and {@code recordAttendance})
     * and redirects back to {@code /schedule}.
     *
     * @param request  the HTTP servlet request containing the action parameters
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Secretary secretary = requireSecretary(request, response, false);
        if (secretary == null) {
            return;
        }

        String action = request.getParameter("action");
        String ctx = request.getContextPath();

        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        CompletedSessionDAO completedSessionDAO = new CompletedSessionDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        UserDAO userDAO = new UserDAO();

        try {
                        if ("addSession".equals(action)) {
                String dayOfWeek = request.getParameter("dayOfWeek");
                String startTimeParam = request.getParameter("startTime");
                String endTimeParam = request.getParameter("endTime");
                String roomName = request.getParameter("roomName");
                if (dayOfWeek == null || dayOfWeek.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()
                        || startTimeParam == null || startTimeParam.trim().isEmpty()
                        || endTimeParam == null || endTimeParam.trim().isEmpty()) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                LocalTime startTime = LocalTime.parse(startTimeParam.trim());
                LocalTime endTime = LocalTime.parse(endTimeParam.trim());
                if (!endTime.isAfter(startTime)) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_time");
                    return;
                }

                int groupID = Integer.parseInt(request.getParameter("groupID"));
                int teacherID = Integer.parseInt(request.getParameter("teacherID"));
                boolean isSub = (request.getParameter("isSubstitution") != null);

                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                Teacher teacher = userDAO.getTeacherById(teacherID);
                if (group == null || teacher == null) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                String cleanDay = dayOfWeek.trim();
                String cleanRoom = roomName.trim();
                if (!scheduledSessionDAO.checkRoomAvailability(cleanRoom, cleanDay, startTime, endTime)) {
                    response.sendRedirect(ctx + "/schedule?error=room_conflict");
                    return;
                }
                if (!scheduledSessionDAO.checkTeacherAvailability(teacher.getTeacherID(), cleanDay, startTime, endTime)) {
                    response.sendRedirect(ctx + "/schedule?error=teacher_conflict");
                    return;
                }

                boolean ok = scheduledSessionDAO.addSession(
                        cleanDay, startTime, endTime, cleanRoom, isSub, group, teacher
                );
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=session_added" : "error=room_conflict"));
                return;

            } else if ("editSession".equals(action)) {
                int sessionID = Integer.parseInt(request.getParameter("sessionID"));
                if (sessionID <= 0 || scheduledSessionDAO.getSessionById(sessionID) == null) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                String dayOfWeek = request.getParameter("dayOfWeek");
                String startTimeParam = request.getParameter("startTime");
                String endTimeParam = request.getParameter("endTime");
                String roomName = request.getParameter("roomName");
                if (dayOfWeek == null || dayOfWeek.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()
                        || startTimeParam == null || startTimeParam.trim().isEmpty()
                        || endTimeParam == null || endTimeParam.trim().isEmpty()) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                LocalTime startTime = LocalTime.parse(startTimeParam.trim());
                LocalTime endTime = LocalTime.parse(endTimeParam.trim());
                if (!endTime.isAfter(startTime)) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_time");
                    return;
                }

                int groupID = Integer.parseInt(request.getParameter("groupID"));
                int teacherID = Integer.parseInt(request.getParameter("teacherID"));
                boolean isSub = (request.getParameter("isSubstitution") != null);

                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                Teacher teacher = userDAO.getTeacherById(teacherID);
                if (group == null || teacher == null) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                String cleanDay = dayOfWeek.trim();
                String cleanRoom = roomName.trim();
                if (!scheduledSessionDAO.checkRoomAvailability(cleanRoom, cleanDay, startTime, endTime, sessionID)) {
                    response.sendRedirect(ctx + "/schedule?error=room_conflict");
                    return;
                }
                if (!scheduledSessionDAO.checkTeacherAvailability(teacher.getTeacherID(), cleanDay, startTime, endTime, sessionID)) {
                    response.sendRedirect(ctx + "/schedule?error=teacher_conflict");
                    return;
                }

                boolean ok = scheduledSessionDAO.updateSession(
                        sessionID, cleanDay, startTime, endTime, cleanRoom, isSub, group, teacher
                );
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=session_updated" : "error=invalid_input"));
                return;

            } else if ("toggleSubstitution".equals(action)) {
                int sessionID = Integer.parseInt(request.getParameter("sessionID"));
                ScheduledSession current = scheduledSessionDAO.getSessionById(sessionID);
                if (current == null) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                List<Teacher> teachers = userDAO.getTeachers();
                Teacher currentTeacher = current.getTeacher();
                Teacher substituteTeacher = null;
                if (teachers != null) {
                    if (teachers.size() > 2 && (currentTeacher == null
                            || teachers.get(2).getTeacherID() != currentTeacher.getTeacherID())) {
                        substituteTeacher = teachers.get(2);
                    } else {
                        for (Teacher t : teachers) {
                            if (t != null && (currentTeacher == null || t.getTeacherID() != currentTeacher.getTeacherID())) {
                                substituteTeacher = t;
                                break;
                            }
                        }
                    }
                }

                boolean ok = scheduledSessionDAO.toggleSubstitution(sessionID, substituteTeacher);
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=sub_updated" : "error=invalid_input"));
                return;

            } else if ("deleteSession".equals(action)) {
                int sessionID = Integer.parseInt(request.getParameter("sessionID"));
                boolean ok = scheduledSessionDAO.deleteSession(sessionID);
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=session_deleted" : "error=invalid_input"));
                return;

            } else if ("recordAttendance".equals(action)) {
                int groupID = Integer.parseInt(request.getParameter("groupID"));
                String sessionIdParam = request.getParameter("sessionID");
                String editIdParam = request.getParameter("editCompletedSessionID");

                ScheduledSession sched = (sessionIdParam != null && !sessionIdParam.isEmpty())
                        ? scheduledSessionDAO.getSessionById(Integer.parseInt(sessionIdParam)) : null;
                Integer editId = (editIdParam != null && !editIdParam.isEmpty())
                        ? Integer.parseInt(editIdParam) : null;

                LocalDate sessionDate = LocalDate.parse(request.getParameter("sessionDate"));
                if (sessionDate.isAfter(LocalDate.now())) {
                    response.sendRedirect(ctx + "/schedule?error=future_date");
                    return;
                }
                if (sched != null && sched.getDayOfWeek() != null && !sched.getDayOfWeek().trim().isEmpty()) {
                    String dateGreekDay = toGreekDayOfWeek(sessionDate.getDayOfWeek());
                    if (!sched.getDayOfWeek().trim().equalsIgnoreCase(dateGreekDay)) {
                        response.sendRedirect(ctx + "/schedule?error=day_mismatch");
                        return;
                    }
                }

                boolean isSub = (request.getParameter("isSubstitution") != null);

                String[] presentIdsRaw = request.getParameterValues("presentStudentIDs");
                List<Student> presentStudents = new ArrayList<>();
                if (presentIdsRaw != null) {
                    for (String idStr : presentIdsRaw) {
                        Student st = userDAO.getStudentById(Integer.parseInt(idStr));
                        if (st != null) {
                            presentStudents.add(st);
                        }
                    }
                }

                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                if (group == null || group.getActiveEnrollmentsCount() == 0) {
                    response.sendRedirect(ctx + "/schedule?error=no_students");
                    return;
                }
                boolean ok = completedSessionDAO.recordOrUpdateCompletedSession(
                        group, sched, sessionDate, isSub, presentStudents, editId
                );
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=attendance_saved" : "error=duplicate_attendance"));
                return;
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/schedule?error=invalid_input");
            return;
        }

        response.sendRedirect(ctx + "/schedule");
    }

    /**
     * Maps a {@link DayOfWeek} enum value to its Greek weekday label used in {@code scheduled_sessions}.
     *
     * @param dow the day of the week
     * @return the corresponding Greek weekday string
     */
    private static String toGreekDayOfWeek(DayOfWeek dow) {
        if (dow == null) {
            return "";
        }
        switch (dow) {
            case MONDAY: return "Δευτέρα";
            case TUESDAY: return "Τρίτη";
            case WEDNESDAY: return "Τετάρτη";
            case THURSDAY: return "Πέμπτη";
            case FRIDAY: return "Παρασκευή";
            case SATURDAY: return "Σάββατο";
            case SUNDAY: return "Κυριακή";
            default: return "";
        }
    }
}
