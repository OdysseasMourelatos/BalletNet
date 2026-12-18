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
                String roomName = request.getParameter("roomName");
                String examDateParam = request.getParameter("examDate");
                String startTimeParam = request.getParameter("startTime");
                String endTimeParam = request.getParameter("endTime");

                if (examBody == null || examBody.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()
                        || examDateParam == null || examDateParam.trim().isEmpty()
                        || startTimeParam == null || startTimeParam.trim().isEmpty()
                        || endTimeParam == null || endTimeParam.trim().isEmpty()) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                int groupID = Integer.parseInt(request.getParameter("groupID"));
                LocalDate examDate = LocalDate.parse(examDateParam.trim());
                LocalTime startTime = LocalTime.parse(startTimeParam.trim());
                LocalTime endTime = LocalTime.parse(endTimeParam.trim());
                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);

                if (group == null || examDate.isBefore(LocalDate.now()) || !endTime.isAfter(startTime)) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                boolean ok = examSessionDAO.addExamSession(
                        examBody.trim(), examDate, startTime, endTime, roomName.trim(), group
                );
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=exam_added" : "error=exam_conflict"));
                return;

            } else if ("editExam".equals(action)) {
                String examDateParam = request.getParameter("examDate");
                String startTimeParam = request.getParameter("startTime");
                String endTimeParam = request.getParameter("endTime");
                String roomName = request.getParameter("roomName");
                String newStatus = request.getParameter("status");

                if (examDateParam == null || examDateParam.trim().isEmpty()
                        || startTimeParam == null || startTimeParam.trim().isEmpty()
                        || endTimeParam == null || endTimeParam.trim().isEmpty()
                        || roomName == null || roomName.trim().isEmpty()) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                int examID = Integer.parseInt(request.getParameter("examID"));
                LocalDate examDate = LocalDate.parse(examDateParam.trim());
                LocalTime startTime = LocalTime.parse(startTimeParam.trim());
                LocalTime endTime = LocalTime.parse(endTimeParam.trim());

                if (examDate.isBefore(LocalDate.now()) || !endTime.isAfter(startTime)) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }
                if (!"Αναμονή Εξεταστή".equals(newStatus)
                        && !"Προγραμματισμένη".equals(newStatus)
                        && !"Ολοκληρωμένη".equals(newStatus)) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }

                boolean ok = examSessionDAO.updateExamSession(
                        examID, examDate, startTime, endTime, roomName.trim(), newStatus
                );
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=exam_updated" : "error=exam_conflict"));
                return;

            } else if ("setStatus".equals(action)) {
                int examID = Integer.parseInt(request.getParameter("examID"));
                String newStatus = request.getParameter("status");
                if (!"Αναμονή Εξεταστή".equals(newStatus)
                        && !"Προγραμματισμένη".equals(newStatus)
                        && !"Ολοκληρωμένη".equals(newStatus)) {
                    response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
                    return;
                }
                boolean ok = examSessionDAO.updateExamStatus(examID, newStatus);
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=status_updated" : "error=invalid_input"));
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
