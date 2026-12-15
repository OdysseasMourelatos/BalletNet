package balletnet.controllers;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import balletnet.dao.StudentProgressViewDAO;
import balletnet.dao.StudentScheduleDAO;
import balletnet.dao.SyllabusProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.ExamSession;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.SyllabusProgress;

/**
 * Student controller servlet displaying group syllabus progress (excluding internal
 * teacher daily logs), personal evaluation history, attendance log, and upcoming exam
 * details when exam-ready (mapped to {@code /view-student-progress}).
 */
public class ViewStudentProgressServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String APP_BASE = "/BalletNet/WebContent";

    /**
     * Loads syllabus coverage, student evaluations, attendance history, and upcoming exam
     * details for the selected enrolled course group, then forwards to
     * {@code view_student_progress.jsp}.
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
            SyllabusProgressDAO syllabusDAO = new SyllabusProgressDAO();

            List<CourseGroup> studentGroups = scheduleDAO.getCourseGroupsByStudent(student.getStudentID());
            CourseGroup currentGroup = selectGroup(request.getParameter("groupID"), studentGroups);

            request.setAttribute("studentGroups", studentGroups);
            request.setAttribute("currentGroup", currentGroup);

            if (currentGroup != null) {
                List<SyllabusProgress> syllabusHistory = syllabusDAO.getSyllabusHistoryByCourseGroup(currentGroup);
                for (SyllabusProgress sp : syllabusHistory) {
                    sp.setDailyLog(null);
                }
                SyllabusProgress latestSyllabus = SyllabusProgress.getLatest(syllabusHistory);

                List<StudentProgress> progressHistory = progressDAO.getProgressHistoryByStudent(student, currentGroup);
                StudentProgress latestProgress = progressHistory.isEmpty() ? null : progressHistory.get(0);

                int[] attendance = progressDAO.getAttendanceSummary(student.getStudentID(), currentGroup.getGroupID());
                List<StudentProgressViewDAO.AttendanceRecord> attendanceHistory =
                        progressDAO.getAttendanceHistory(student.getStudentID(), currentGroup.getGroupID());

                ExamSession upcomingExam = progressDAO.getUpcomingExam(currentGroup.getGroupID());

                request.setAttribute("latestSyllabusProgress", latestSyllabus);
                request.setAttribute("studentProgressHistory", progressHistory);
                request.setAttribute("latestStudentProgress", latestProgress);
                request.setAttribute("attendedSessions", attendance[0]);
                request.setAttribute("totalSessions", attendance[1]);
                request.setAttribute("attendanceHistory", attendanceHistory);
                request.setAttribute("upcomingExam", upcomingExam);
            }

            request.setAttribute("progress_data", true);

            request.getRequestDispatcher(APP_BASE + "/dashboard_refined/view_student_progress.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private CourseGroup selectGroup(String groupParam, List<CourseGroup> studentGroups) {
        if (studentGroups == null || studentGroups.isEmpty()) {
            return null;
        }
        if (groupParam != null && !groupParam.trim().isEmpty()) {
            try {
                int requested = Integer.parseInt(groupParam.trim());
                for (CourseGroup g : studentGroups) {
                    if (g.getGroupID() == requested) {
                        return g;
                    }
                }
            } catch (NumberFormatException e) {
                // αγνοείται: επιστρέφεται το πρώτο τμήμα
            }
        }
        return studentGroups.get(0);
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
