package balletnet.controllers;

import java.io.IOException;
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

public class ManageScheduleServlet extends SecretaryBaseServlet {

    private static final long serialVersionUID = 1L;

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

        for (CourseGroup group : courseGroupDAO.getCourseGroups()) {
            try {
                completedByGroup.put(group.getGroupID(), completedSessionDAO.getCompletedSessionsByCourseGroup(group.getGroupID()));
            } catch (Exception e) {
                e.printStackTrace();
            }
            studentsByGroup.put(group.getGroupID(), group.getStudents());
        }

        request.setAttribute("schedule_data", true);
        request.setAttribute("sessions", sessions);
        request.setAttribute("completedByGroup", completedByGroup);
        request.setAttribute("studentsByGroup", studentsByGroup);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/manage_schedule.jsp").forward(request, response);
    }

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
                String timeSlot = request.getParameter("timeSlot");
                String roomName = request.getParameter("roomName");
                if (dayOfWeek == null || dayOfWeek.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()
                        || timeSlot == null || !timeSlot.contains("-")) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                String[] times = timeSlot.split("-");
                if (times.length != 2) {
                    response.sendRedirect(ctx + "/schedule?error=invalid_input");
                    return;
                }

                LocalTime startTime = LocalTime.parse(times[0].trim());
                LocalTime endTime = LocalTime.parse(times[1].trim());
                int groupID = Integer.parseInt(request.getParameter("groupID"));
                int teacherID = Integer.parseInt(request.getParameter("teacherID"));
                boolean isSub = (request.getParameter("isSubstitution") != null);

                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                Teacher teacher = userDAO.getTeacherById(teacherID);

                boolean ok = scheduledSessionDAO.addSession(
                        dayOfWeek.trim(), startTime, endTime, roomName.trim(), isSub, group, teacher
                );
                response.sendRedirect(ctx + "/schedule?" + (ok ? "success=session_added" : "error=room_conflict"));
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
}
