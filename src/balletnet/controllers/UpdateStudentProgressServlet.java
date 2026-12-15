package balletnet.controllers;

import java.io.*;
import java.util.List;
import java.util.Map;
import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CompletedSessionDAO;
import balletnet.dao.CourseGroupDAO;
import balletnet.dao.StudentProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.Student;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class UpdateStudentProgressServlet extends TeacherBaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Teacher teacher = requireTeacher(request, response, true);
        if (teacher == null) return;

        try {
            CourseGroup currentGroup = populateCommonTeacherAttributes(request, teacher);
            if (redirectIfMissingGroupID(request, response, currentGroup)) return;

            StudentProgressDAO studentProgressDAO = new StudentProgressDAO();
            Map<Integer, List<StudentProgress>> studentsHistoryProgress = studentProgressDAO.getStudentsHistoryProgressByCourseGroup(currentGroup);
            Map<Integer, StudentProgress> studentsLatestProgress = studentProgressDAO.getStudentsLatestProgressByCourseGroup(studentsHistoryProgress);
            int totalStudentsReady = studentProgressDAO.getNumberOfStudentsReadyForExam(studentsLatestProgress);

            CompletedSessionDAO completedSessionDAO = new CompletedSessionDAO();
            Map<Integer, List<Integer>> attendedAndTotalSessions = completedSessionDAO.getAttendedAndTotalSessionsOfStudents(currentGroup);

            request.setAttribute("totalStudentsReady", totalStudentsReady);
            request.setAttribute("studentsHistoryProgress", studentsHistoryProgress);
            request.setAttribute("studentsLatestProgress", studentsLatestProgress);
            request.setAttribute("attendedAndTotalSessions", attendedAndTotalSessions);
            request.setAttribute("student_data", true);

            request.getRequestDispatcher(APP_BASE + "/dashboard_refined/update_student_progress.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Teacher teacher = requireTeacher(request, response, true);
        if (teacher == null) return;

        String grID = request.getParameter("groupID");
        String stID = request.getParameter("studentID");
        
        String readinessLevel = request.getParameter("readinessLevel");
        String isER = request.getParameter("isExamReady");
        String personalComments = request.getParameter("personalComments");

        int groupID, studentID;
        boolean isExamReady = (isER != null);

        try {
            groupID = Integer.parseInt(grID);
            studentID = Integer.parseInt(stID);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/student-progress");
            return;
        }

        try {
            CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
            CourseGroup courseGroup = courseGroupDAO.getCourseGroupByGroupID(groupID);
            Student student = courseGroupDAO.getStudentByStudentID(studentID, courseGroup);

            if (courseGroup != null && student != null && courseGroupDAO.checkTeacherGroup(teacher, groupID) && courseGroup.getActiveEnrollmentsCount() > 0) {
                StudentProgressDAO studentProgressDAO = new StudentProgressDAO();
                boolean update = studentProgressDAO.addStudentProgress(readinessLevel, personalComments, isExamReady, student, courseGroup, teacher);
                if (update) {
                    response.sendRedirect(request.getContextPath() + "/student-progress?groupID=" + grID + "&studentID=" + studentID + "&success=true");
                } else {
                    response.sendRedirect(request.getContextPath() + "/student-progress?groupID=" + grID + "&studentID=" + studentID + "&success=false");
                }
            }
            else {
                response.sendRedirect(request.getContextPath() + "/student-progress?groupID=" + grID + "&studentID=" + studentID);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}