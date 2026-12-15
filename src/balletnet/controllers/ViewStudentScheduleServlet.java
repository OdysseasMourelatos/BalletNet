package balletnet.controllers;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import balletnet.dao.StudentProgressViewDAO;
import balletnet.dao.StudentScheduleDAO;
import balletnet.models.CourseGroup;
import balletnet.models.ScheduledSession;
import balletnet.models.Student;

/**
 * Student controller servlet displaying the authenticated student's weekly timetable,
 * enrolled groups, and overall attendance metrics (mapped to {@code /view-student-schedule}).
 */
public class ViewStudentScheduleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String APP_BASE = "/BalletNet/WebContent";

    /**
     * Loads the student's active groups, weekly sessions, total weekly hours, and
     * cumulative attendance statistics, then forwards to {@code view_student_schedule.jsp}.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Student student = requireStudent(request, response);
        if (student == null) return;

        try {
            StudentScheduleDAO scheduleDAO = new StudentScheduleDAO();
            StudentProgressViewDAO progressDAO = new StudentProgressViewDAO();

            List<CourseGroup> studentGroups = scheduleDAO.getCourseGroupsByStudent(student.getStudentID());
            List<ScheduledSession> studentSessions = scheduleDAO.getSessionsByStudent(student.getStudentID());

            int weeklyLessons = studentSessions.size();
            long weeklyMinutes = 0;
            for (ScheduledSession s : studentSessions) {
                if (s.getStartTime() != null && s.getEndTime() != null) {
                    weeklyMinutes += Duration.between(s.getStartTime(), s.getEndTime()).toMinutes();
                }
            }

            int attendedSessions = 0;
            int totalSessions = 0;
            for (CourseGroup g : studentGroups) {
                int[] summary = progressDAO.getAttendanceSummary(student.getStudentID(), g.getGroupID());
                attendedSessions += summary[0];
                totalSessions += summary[1];
            }

            request.setAttribute("studentGroups", studentGroups);
            request.setAttribute("studentSessions", studentSessions);
            request.setAttribute("weeklyLessons", weeklyLessons);
            request.setAttribute("weeklyMinutes", (int) weeklyMinutes);
            request.setAttribute("attendedSessions", attendedSessions);
            request.setAttribute("totalSessions", totalSessions);
            request.setAttribute("schedule_data", true);

            request.getRequestDispatcher(APP_BASE + "/dashboard_refined/view_student_schedule.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private Student requireStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object user = (session != null) ? session.getAttribute("user") : null;

        if (user == null) {
            request.setAttribute("message", "login_required");
            request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            return null;
        }

        if (!(user instanceof Student)) {
            request.setAttribute("message", "forbidden_role");
            request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            return null;
        }

        return (Student) user;
    }
}
