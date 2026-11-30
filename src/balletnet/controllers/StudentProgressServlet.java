package balletnet.controllers;

import java.io.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CompletedSessionDAO;
import balletnet.dao.StudentProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressServlet extends TeacherBaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Teacher teacher = requireTeacher(request, response, true);
        if (teacher == null) return;

        CourseGroup currentGroup = populateCommonTeacherAttributes(request, teacher);

        StudentProgressDAO studentProgressDAO = new StudentProgressDAO();
        Map<Integer, List<StudentProgress>> studentsHistoryProgress = studentProgressDAO.getStudentsHistoryProgressByCourseGroup(currentGroup);
        Map<Integer, StudentProgress> studentsLatestProgress = studentProgressDAO.getStudentsLatestProgressByCourseGroup(currentGroup);
        int totalStudentsReady = studentProgressDAO.getNumberOfStudentsReadyForExam(currentGroup);

        CompletedSessionDAO completedSessionDAO = new CompletedSessionDAO();
        Map<Integer, List<Integer>> attendedAndTotalSessions = completedSessionDAO.getAttendedAndTotalSessionsOfStudents(currentGroup);

        request.setAttribute("totalStudentsReady", totalStudentsReady);
        request.setAttribute("studentsHistoryProgress", studentsHistoryProgress);
        request.setAttribute("studentsLatestProgress", studentsLatestProgress);
        request.setAttribute("attendedAndTotalSessions", attendedAndTotalSessions);
        request.setAttribute("student_data", true);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/update_student_progress.jsp").forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        if (session == null || session.getAttribute("user") == null || !(session.getAttribute("user") instanceof Teacher)) {
            response.sendRedirect(request.getContextPath() + "/BalletNet/WebContent/login_form.jsp?message=login_required");
            return;
        }

        String grID = request.getParameter("groupID");
        String studentID = request.getParameter("studentID");
        response.sendRedirect(request.getContextPath() + "/student-progress?groupID=" + grID + "&studentID=" + studentID + "&success=false");
    }

        /*

        Teacher teacher = (Teacher) session.getAttribute("user");

        String groupID = request.getParameter("groupID");
        String [] studentsIDs = request.getParameterValues("studentIDs");
        String [] studentsReady = request.getParameterValues("areExamReady");

        StudentProgressDAO studentProgressDAO = new StudentProgressDAO();
        
        Set<String> readySet = new HashSet<>();
        if (studentsReady != null) {
            Collections.addAll(readySet, studentsReady);
        }

        if (studentsIDs != null) {
            for (String studentID : studentsIDs) {
                String readinessLevel = request.getParameter("readinessLevel_" + studentID);
                String personalComments = request.getParameter("personalComments_" + studentID);

                // Αν η μαθήτρια δεν έχει αξιολογηθεί ακόμα και δεν επιλέχθηκε επίπεδο, κρατάμε το null
                if (readinessLevel == null || readinessLevel.trim().isEmpty()) {
                    continue;
                }

                if (personalComments == null) {
                    personalComments = "";
                }

                boolean isExamReady = readySet.contains(studentID);
                StudentProgress studentProgress = studentProgressDAO.getStudentProgressByStudentAndGroup(studentID, groupID);

                if (studentProgress != null) {
                    teacher.updatePersonalStudentProgress(studentProgress, readinessLevel, personalComments, isExamReady);
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/BalletNet/WebContent/dashboard_refined/update_student_progress.jsp?groupID=" + groupID + "&success=true");
    */
}