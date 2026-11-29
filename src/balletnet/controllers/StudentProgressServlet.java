package balletnet.controllers;

import java.io.*;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.dao.StudentProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.StudentProgress;
import balletnet.models.Teacher;

public class StudentProgressServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String APP_BASE = "/BalletNet/WebContent";

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null || !(session.getAttribute("user") instanceof Teacher)) {
            request.setAttribute("message", "login_required");
            request.getRequestDispatcher(APP_BASE + "/login_form.jsp").forward(request, response);
            return;
        }

        Teacher teacher = (Teacher) session.getAttribute("user");

        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        List<CourseGroup> groups = courseGroupDAO.getCourseGroupsByTeacher(teacher);
        Set<Integer> teacherStudents = courseGroupDAO.getStudentsByTeacher(teacher);

        int groupID = -1;
        String groupParam = request.getParameter("groupID");
        CourseGroup currentGroup = null;

        if (groups != null && !groups.isEmpty()) {
            if (groupParam != null && !groupParam.trim().isEmpty()) {
                try {
                    groupID = Integer.parseInt(groupParam.trim());
                } catch (NumberFormatException e) {
                    groupID = -1;
                }
            } else if (session.getAttribute("selectedGroupId") != null) {
                groupID = (Integer) session.getAttribute("selectedGroupId");
            }

            if (courseGroupDAO.checkTeacherGroup(teacher, groupID)) {
                currentGroup = courseGroupDAO.getCourseGroupByGroupID(groupID);
            } else {
                currentGroup = groups.get(0);
                groupID = currentGroup.getGroupID();
            }

            session.setAttribute("selectedGroupId", groupID);
            request.setAttribute("currentGroup", currentGroup);
        }

        StudentProgressDAO studentProgressDAO = new StudentProgressDAO();

        Map<Integer, List<StudentProgress>> studentsHistoryProgress = studentProgressDAO.getStudentsHistoryProgressByCourseGroup(currentGroup);
        Map<Integer, StudentProgress> studentsLatestProgress = studentProgressDAO.getStudentsLatestProgressByCourseGroup(currentGroup);
        
        int totalStudentsReady = studentProgressDAO.getNumberOfStudentsReadyForExam(currentGroup);
        int groupStudentsCount = (currentGroup != null) ? currentGroup.getActiveEnrollmentsCount() : 0;

        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        Set<String> rooms = scheduledSessionDAO.getRoomsByTeacher(teacher);

        request.setAttribute("teacherGroups", groups);
        request.setAttribute("totalStudents", (teacherStudents != null) ? teacherStudents.size() : 0);
        request.setAttribute("totalStudentsReady", totalStudentsReady);
        request.setAttribute("groupStudentsCount", groupStudentsCount);
        request.setAttribute("rooms", rooms);
        request.setAttribute("studentsHistoryProgress", studentsHistoryProgress);
        request.setAttribute("studentsLatestProgress", studentsLatestProgress);
        request.setAttribute("student_data", true);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/update_student_progress.jsp").forward(request, response);

    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        /* 
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        if (session == null || session.getAttribute("user") == null || !(session.getAttribute("user") instanceof Teacher)) {
            response.sendRedirect(request.getContextPath() + "/BalletNet/WebContent/login_form.jsp?message=login_required");
            return;
        }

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
}