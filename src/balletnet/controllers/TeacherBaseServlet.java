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

public abstract class TeacherBaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    protected static final String APP_BASE = "/BalletNet/WebContent";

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