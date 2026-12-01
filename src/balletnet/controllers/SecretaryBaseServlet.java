package balletnet.controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ExamSessionDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.dao.UserDAO;
import balletnet.models.Secretary;

public abstract class SecretaryBaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    protected static final String APP_BASE = "/BalletNet/WebContent";

    protected Secretary requireSecretary(HttpServletRequest request, HttpServletResponse response, boolean forwardOnFail)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null || !(session.getAttribute("user") instanceof Secretary)) {
            if (forwardOnFail) {
                request.setAttribute("message", "login_required");
                request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + APP_BASE + "/login_form.jsp?message=login_required");
            }
            return null;
        }
        return (Secretary) session.getAttribute("user");
    }

    protected void populateCommonSecretaryAttributes(HttpServletRequest request) {
        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        ExamSessionDAO examSessionDAO = new ExamSessionDAO();
        UserDAO userDAO = new UserDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        request.setAttribute("sessionsCount", scheduledSessionDAO.getAllSessions().size());
        request.setAttribute("examsCount", examSessionDAO.getAllExamSessions().size());
        request.setAttribute("studentsCount", userDAO.getStudents().size());
        request.setAttribute("teachersCount", userDAO.getTeachers().size());
        request.setAttribute("groupsCount", courseGroupDAO.getCourseGroups().size());
        request.setAttribute("allGroups", courseGroupDAO.getCourseGroups());
        request.setAttribute("allTeachers", userDAO.getTeachers());
    }
}
