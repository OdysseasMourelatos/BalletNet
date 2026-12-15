package balletnet.controllers;

import java.io.*;
import java.util.Collections;
import java.util.List;

import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.SyllabusProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

public class UpdateClassProgressServlet extends TeacherBaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Teacher teacher = requireTeacher(request, response, true);
        if (teacher == null) return;

        try {
            CourseGroup currentGroup = populateCommonTeacherAttributes(request, teacher);
            if (redirectIfMissingGroupID(request, response, currentGroup)) return;
            
            SyllabusProgressDAO syllabusProgressDAO = new SyllabusProgressDAO();
            List<SyllabusProgress> syllabusHistory = (currentGroup != null)
                    ? syllabusProgressDAO.getSyllabusHistoryByCourseGroup(currentGroup)
                    : Collections.emptyList();
            SyllabusProgress latestSyllabusProgress = SyllabusProgress.getLatest(syllabusHistory);

            request.setAttribute("syllabusHistory", syllabusHistory);
            request.setAttribute("latestSyllabusProgress", latestSyllabusProgress);
            request.setAttribute("course_data", true);

            request.getRequestDispatcher(APP_BASE + "/dashboard_refined/update_class_progress.jsp").forward(request, response);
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

        try {
            CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
            CourseGroup courseGroup = courseGroupDAO.getCourseGroupByGroupID(groupID);

            if (courseGroup != null && courseGroupDAO.checkTeacherGroup(teacher, groupID) && courseGroup.getActiveEnrollmentsCount() > 0) {
                SyllabusProgressDAO syllabusProgressDAO = new SyllabusProgressDAO();
                boolean update = syllabusProgressDAO.addSyllabusProgress(bP, cP, aP, pP, dailyLog, courseGroup, teacher);
                if (update) {
                    response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID + "&success=true");
                } else {
                    response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID + "&success=false");
                }
            } else {
                response.sendRedirect(request.getContextPath() + "/class-progress?groupID=" + groupID);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}