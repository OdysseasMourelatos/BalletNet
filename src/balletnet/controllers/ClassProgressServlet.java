package balletnet.controllers;

import java.io.*;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.ScheduledSessionDAO;
import balletnet.dao.SyllabusProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

public class ClassProgressServlet extends HttpServlet {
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

        SyllabusProgressDAO syllabusProgressDAO = new SyllabusProgressDAO();
        List<SyllabusProgress> syllabusHistory = (currentGroup != null)
                                                ? syllabusProgressDAO.getSyllabusHistoryByCourseGroup(currentGroup)
                                                : Collections.emptyList();
        SyllabusProgress latestSyllabusProgress = SyllabusProgress.getLatest(syllabusHistory);

        int groupStudentsCount = (currentGroup != null) ? currentGroup.getActiveEnrollmentsCount() : 0;

        ScheduledSessionDAO scheduledSessionDAO = new ScheduledSessionDAO();
        Set<String> rooms = scheduledSessionDAO.getRoomsByTeacher(teacher);

        request.setAttribute("teacherGroups", groups);
        request.setAttribute("totalStudents", (teacherStudents != null) ? teacherStudents.size() : 0);
        request.setAttribute("groupStudentsCount", groupStudentsCount);
        request.setAttribute("rooms", rooms);
        request.setAttribute("syllabusHistory", syllabusHistory);
        request.setAttribute("latestSyllabusProgress", latestSyllabusProgress);
        request.setAttribute("course_data", true);

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/update_class_progress.jsp").forward(request, response);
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
        String barrePct = request.getParameter("barrePct");
        String centrePct = request.getParameter("centrePct");
        String allegroPct = request.getParameter("allegroPct");
        String pointePct = request.getParameter("pointePct");
        String dailyLog = request.getParameter("dailyLog");
        
        int groupID, bP, cP, aP, pP;

        try {
            groupID = Integer.parseInt(grID);
            bP = Integer.parseInt(barrePct);
            cP = Integer.parseInt(centrePct);
            aP = Integer.parseInt(allegroPct);
            pP = Integer.parseInt(pointePct);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/class-progress");
            return;
        }

        Teacher teacher = (Teacher) session.getAttribute("user");

        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        CourseGroup courseGroup = courseGroupDAO.getCourseGroupByGroupID(groupID);

        if (courseGroup != null && courseGroupDAO.checkTeacherGroup(teacher, groupID) && courseGroup.getActiveEnrollmentsCount() > 0) {
            boolean update = teacher.updateClassProgress(courseGroup, bP, cP, aP, pP, dailyLog);
            if (update) {
                response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID + "&success=1");
            } else {
                response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID + "&success=0");
            }
            
        } else {
            response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID);
        }
    }
}