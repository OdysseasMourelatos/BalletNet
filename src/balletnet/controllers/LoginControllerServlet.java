package balletnet.controllers;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

import balletnet.dao.UserDAO;
import balletnet.models.*;

/**
 * Authentication controller servlet handling user login (mapped to {@code /login}).
 * Validates credentials via {@link UserDAO}, initializes the {@link HttpSession},
 * and redirects each user to their role-specific landing controller (RBAC).
 */
public class LoginControllerServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String APP_BASE = "/BalletNet/WebContent";

    /**
     * Redirects GET requests to the login form page.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(APP_BASE + "/login_form.jsp");
    }

    /**
     * Authenticates submitted credentials and redirects the user to their role dashboard,
     * or forwards back to {@code login_form.jsp} with an error message on failure.
     *
     * @param request  the HTTP servlet request containing {@code username} and {@code password}
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username != null) {
            username = username.trim();
        }

        try {
            UserDAO userDao = new UserDAO();
            User user = userDao.authenticate(username, password);

            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            Role role = user.getRole();
            String contextPath = request.getContextPath();

            if (role == Role.SECRETARY) {
                response.sendRedirect(contextPath + "/schedule");
            } else if (role == Role.TEACHER) {
                response.sendRedirect(contextPath + "/class-progress");
            } else if (role == Role.STUDENT) {
                response.sendRedirect(contextPath + "/view-student-schedule");
            } else {
                throw new Exception("Unknown role");
            }
            
             } catch (Exception e) {
                request.setAttribute("message", "auth_failed");
                RequestDispatcher dispatcher = getServletContext().getNamedDispatcher("LoginFormPage");
                dispatcher.forward(request, response);
            }
    }
}
