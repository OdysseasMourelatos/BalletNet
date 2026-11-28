package balletnet.controllers;

import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import balletnet.dao.UserDAO;
import balletnet.models.*;

@WebServlet("/loginController")
public class LoginControllerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String APP_BASE = "/BalletNet/WebContent";

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(APP_BASE + "/login_form.jsp");
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        try {
            UserDAO userDao = new UserDAO();
            User user = userDao.authenticate(username, password);
            
            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            Role role = user.getRole();
            String contextPath = request.getContextPath();

            if (role == Role.SECRETARY) {
                response.sendRedirect(contextPath + APP_BASE + "/dashboard_refined/manage_schedule.jsp");
            } else if (role == Role.TEACHER) {
                response.sendRedirect(contextPath + APP_BASE + "/dashboard_refined/update_class_progress.jsp");
            } else if (role == Role.STUDENT) {
                response.sendRedirect(contextPath + APP_BASE + "/dashboard_refined/view_student_schedule.jsp");
            } else {
                throw new Exception("Unknown role");
            }
        
        } catch (Exception e) {
            request.setAttribute("message", "auth_failed");
            RequestDispatcher dispatcher = request.getRequestDispatcher(APP_BASE + "/login_form.jsp");
            dispatcher.forward(request, response);
        }

    }
}