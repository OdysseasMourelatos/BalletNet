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

public class ExamSessionServlet extends SecretaryBaseServlet {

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

        for (CourseGroup group : courseGroupDAO.getCourseGroups()) {
            readyCountsByGroup.put(group.getGroupID(), studentProgressDAO.getNumberOfStudentsReadyForExam(group));
            totalCountsByGroup.put(group.getGroupID(), group.getActiveEnrollmentsCount());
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
                int groupID = Integer.parseInt(request.getParameter("groupID"));
                LocalDate examDate = LocalDate.parse(request.getParameter("examDate"));
                String[] times = request.getParameter("timeSlot").split("-");
                LocalTime startTime = LocalTime.parse(times[0].trim());
                LocalTime endTime = LocalTime.parse(times[1].trim());
                String roomName = request.getParameter("roomName");

                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                boolean ok = examSessionDAO.addExamSession(examBody, examDate, startTime, endTime, roomName, group);
                response.sendRedirect(ctx + "/exam-sessions?" + (ok ? "success=exam_added" : "error=exam_conflict"));
                return;

            } else if ("toggleStatus".equals(action)) {
                int examID = Integer.parseInt(request.getParameter("examID"));
                examSessionDAO.toggleExamStatus(examID);
                response.sendRedirect(ctx + "/exam-sessions?success=status_updated");
                return;

            } else if ("deleteExam".equals(action)) {
                int examID = Integer.parseInt(request.getParameter("examID"));
                examSessionDAO.deleteExamSession(examID);
                response.sendRedirect(ctx + "/exam-sessions?success=exam_deleted");
                return;
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/exam-sessions?error=invalid_input");
            return;
        }

        response.sendRedirect(ctx + "/exam-sessions");
    }
}
