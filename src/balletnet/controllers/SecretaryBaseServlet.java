package balletnet.controllers;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ExamSessionDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.dao.UserDAO;
import balletnet.models.CourseGroup;
import balletnet.models.Secretary;
import balletnet.models.Student;
import balletnet.models.Teacher;

/**
 * Abstract base servlet providing shared RBAC session checks and common dashboard
 * attributes for all Secretary controllers.
 */
public abstract class SecretaryBaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    protected static final String APP_BASE = "/BalletNet/WebContent";

    /**
     * Verifies that the active session belongs to an authenticated {@link Secretary}.
     * Forwards or redirects to {@code login_form.jsp} if authorization fails.
     *
     * @param request       the HTTP servlet request
     * @param response      the HTTP servlet response
     * @param forwardOnFail {@code true} to forward on failure, {@code false} to redirect
     * @return the authenticated {@link Secretary}, or {@code null} if access was denied
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
        protected Secretary requireSecretary(HttpServletRequest request, HttpServletResponse response, boolean forwardOnFail)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object user = (session != null) ? session.getAttribute("user") : null;

        if (user == null) {
            if (forwardOnFail) {
                request.setAttribute("message", "login_required");
                request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + APP_BASE + "/login_form.jsp?message=login_required");
            }
            return null;
        }

        if (!(user instanceof Secretary)) {
            if (forwardOnFail) {
                request.setAttribute("message", "forbidden_role");
                request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + APP_BASE + "/login_form.jsp?message=forbidden_role");
            }
            return null;
        }

        return (Secretary) user;
    }

    /**
     * Populates request attributes shared across Secretary views (summary counts,
     * course groups, and teacher roster).
     *
     * @param request the HTTP servlet request to populate
     * @throws ServletException if a database error occurs while loading attributes
     */
    protected void populateCommonSecretaryAttributes(HttpServletRequest request) throws ServletException {
        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        ExamSessionDAO examSessionDAO = new ExamSessionDAO();
        UserDAO userDAO = new UserDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        try {
            List<Student> students = userDAO.getStudents();
            List<Teacher> teachers = userDAO.getTeachers();
            List<CourseGroup> groups = courseGroupDAO.getCourseGroups();

            request.setAttribute("sessionsCount", scheduledSessionDAO.getAllSessions().size());
            request.setAttribute("examsCount", examSessionDAO.getAllExamSessions().size());
            request.setAttribute("studentsCount", students.size());
            request.setAttribute("teachersCount", teachers.size());
            request.setAttribute("groupsCount", groups.size());
            request.setAttribute("allGroups", groups);
            request.setAttribute("allTeachers", teachers);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
