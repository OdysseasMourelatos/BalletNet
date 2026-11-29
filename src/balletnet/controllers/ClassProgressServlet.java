package balletnet.controllers;

import java.io.*;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.SyllabusProgressDAO;
import balletnet.models.CourseGroup;
import balletnet.models.SyllabusProgress;
import balletnet.models.Teacher;

public class ClassProgressServlet extends TeacherBaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Teacher teacher = requireTeacher(request, response, true);
        if (teacher == null) return;

        CourseGroup currentGroup = populateCommonTeacherAttributes(request, teacher);

        SyllabusProgressDAO syllabusProgressDAO = new SyllabusProgressDAO();
        List<SyllabusProgress> syllabusHistory = (currentGroup != null)
                ? syllabusProgressDAO.getSyllabusHistoryByCourseGroup(currentGroup)
                : Collections.emptyList();
        SyllabusProgress latestSyllabusProgress = SyllabusProgress.getLatest(syllabusHistory);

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