package balletnet.controllers;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.models.CourseGroup;
import balletnet.models.Teacher;

/**
 * Abstract base servlet providing shared RBAC session checks, active course-group
 * resolution, and common dashboard attributes for Teacher controllers.
 */
public abstract class TeacherBaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    protected static final String APP_BASE = "/BalletNet/WebContent";

    /**
     * Verifies that the active session belongs to an authenticated {@link Teacher}.
     * Forwards or redirects to {@code login_form.jsp} if authorization fails.
     *
     * @param request       the HTTP servlet request
     * @param response      the HTTP servlet response
     * @param forwardOnFail {@code true} to forward on failure, {@code false} to redirect
     * @return the authenticated {@link Teacher}, or {@code null} if access was denied
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    protected Teacher requireTeacher(HttpServletRequest request, HttpServletResponse response, boolean forwardOnFail)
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

        if (!(user instanceof Teacher)) {
            if (forwardOnFail) {
                request.setAttribute("message", "forbidden_role");
                request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + APP_BASE + "/login_form.jsp?message=forbidden_role");
            }
            return null;
        }

        return (Teacher) user;
    }

    /**
     * Resolves the currently selected {@link CourseGroup} for the teacher and populates
     * shared request attributes (assigned groups, total unique students, and rooms).
     *
     * @param request the HTTP servlet request to populate
     * @param teacher the authenticated {@link Teacher}
     * @return the active {@link CourseGroup}, or {@code null} if the teacher has no assigned groups
     * @throws Exception if a database error occurs
     */
    protected CourseGroup populateCommonTeacherAttributes(HttpServletRequest request, Teacher teacher) throws Exception {
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();

        List<CourseGroup> groups = courseGroupDAO.getCourseGroupsByTeacher(teacher);
        Set<Integer> teacherStudents = courseGroupDAO.getStudentsByTeacher(teacher);
        Set<String> rooms = scheduledSessionDAO.getRoomsByTeacher(teacher);

        CourseGroup currentGroup = null;

        if (groups != null && !groups.isEmpty()) {
            int groupID = -1;
            String groupParam = request.getParameter("groupID");

            if (groupParam != null && !groupParam.trim().isEmpty()) {
                try {
                    groupID = Integer.parseInt(groupParam.trim());
                } catch (NumberFormatException e) {
                    groupID = -1;
                }
            }

            if (groupID != -1 && courseGroupDAO.checkTeacherGroup(teacher, groupID)) {
                currentGroup = courseGroupDAO.getCourseGroupByGroupID(groupID);
            } else {
                currentGroup = courseGroupDAO.getCourseGroupByGroupID(groups.get(0).getGroupID());
            }

            request.setAttribute("currentGroup", currentGroup);
        }

        int groupStudentsCount = (currentGroup != null) ? currentGroup.getActiveEnrollmentsCount() : 0;

        request.setAttribute("teacherGroups", groups);
        request.setAttribute("totalStudents", (teacherStudents != null) ? teacherStudents.size() : 0);
        request.setAttribute("groupStudentsCount", groupStudentsCount);
        request.setAttribute("rooms", rooms);

        return currentGroup;
    }


    /**
     * Redirects to the same URI with the resolved {@code groupID} query parameter when omitted.
     *
     * @param request      the HTTP servlet request
     * @param response     the HTTP servlet response
     * @param currentGroup the resolved active {@link CourseGroup}
     * @return {@code true} if a redirect was issued, {@code false} otherwise
     * @throws IOException if an I/O error occurs
     */
    protected boolean redirectIfMissingGroupID(HttpServletRequest request, HttpServletResponse response, CourseGroup currentGroup)
        throws IOException {
        if (currentGroup == null) return false;

        String groupParam = request.getParameter("groupID");
        if (groupParam == null || groupParam.trim().isEmpty()) {
            String existingQuery = request.getQueryString();
            String targetUrl = request.getRequestURI() + "?groupID=" + currentGroup.getGroupID()
                    + (existingQuery != null && !existingQuery.isEmpty() ? "&" + existingQuery : "");
            response.sendRedirect(targetUrl);
            return true;
        }
        return false;
    }

}