package balletnet.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ExamSessionDAO;
import balletnet.dao.StudentProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;
import balletnet.models.Secretary;
import balletnet.models.StudentProgress;

/**
 * Secretary controller servlet for scheduling and managing RAD/ISTD examination sessions
 * (mapped to {@code /exam-sessions}).
 * Computes eligible exam-ready candidate counts per course group and applies PRG on mutations.
 */
public class ManageExamSessionsServlet extends SecretaryBaseServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Loads all scheduled exam sessions and per-group exam-readiness counts,
     * then forwards to {@code manage_exam_sessions.jsp}.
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

        ExamSessionDAO examSessionDAO = new ExamSessionDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        StudentProgressDAO studentProgressDAO = new StudentProgressDAO();

        List<ExamSession> examSessions = examSessionDAO.getAllExamSessions();
        Map<Integer, Integer> readyCountsByGroup = new HashMap<>();
        Map<Integer, Integer> totalCountsByGroup = new HashMap<>();

        try {
            for (CourseGroup group : courseGroupDAO.getCourseGroups()) {
                Map<Integer, StudentProgress> latestProgress = studentProgressDAO.getStudentsLatestProgressByCourseGroup(
                        studentProgressDAO.getStudentsHistoryProgressByCourseGroup(group)
                );
                readyCountsByGroup.put(group.getGroupID(), studentProgressDAO.getNumberOfStudentsReadyForExam(latestProgress));
                totalCountsByGroup.put(group.getGroupID(), group.getActiveEnrollmentsCount());
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }

        request.setAttribute("exam_data", true);
        request.setAttribute("examSessions", examSessions);
        request.setAttribute("readyCountsByGroup", readyCountsByGroup);
        request.setAttribute("totalCountsByGroup", totalCountsByGroup);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/manage_exam_sessions.jsp").forward(request, response);
    }

    /**
     * Handles exam session mutations ({@code addExam}, {@code toggleStatus}, and {@code deleteExam})
     * and redirects back to {@code /exam-sessions}.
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

        ExamSessionDAO examSessionDAO = new ExamSessionDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        try {
            if ("addExam".equals(action)) {
                String examBody = request.getParameter("examBody");
                String timeSlot = request.getParameter("timeSlot");
                String roomName = request.getParameter("roomName");
                if (examBody == null || examBody.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()
                        || timeSlot == null || !timeSlot.contains("-")) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                String[] times = timeSlot.split("-");
                if (times.length != 2) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                int groupID = Integer.parseInt(request.getParameter("groupID"));
                LocalDate examDate = LocalDate.parse(request.getParameter("examDate"));
                LocalTime startTime = LocalTime.parse(times[0].trim());
                LocalTime endTime = LocalTime.parse(times[1].trim());
                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);

                if (group == null || !endTime.isAfter(startTime)) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                boolean ok = examSessionDAO.addExamSession(
                        examBody.trim(), examDate, startTime, endTime, roomName.trim(), group
                );
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=exam_added" : "error=exam_conflict"));
                return;

            } else if ("toggleStatus".equals(action)) {
                int examID = Integer.parseInt(request.getParameter("examID"));
                boolean ok = examSessionDAO.toggleExamStatus(examID);
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=status_updated" : "error=invalid_input"));
                return;

            } else if ("deleteExam".equals(action)) {
                int examID = Integer.parseInt(request.getParameter("examID"));
                boolean ok = examSessionDAO.deleteExamSession(examID);
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=exam_deleted" : "error=invalid_input"));
                return;
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
            return;
        }

        response.sendRedirect(ctx + "/exam-sessions");
    }
}
