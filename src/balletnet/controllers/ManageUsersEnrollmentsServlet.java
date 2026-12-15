package balletnet.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import balletnet.dao.CourseGroupDAO;
import balletnet.dao.EnrollmentDAO;
import balletnet.dao.UserDAO;
import balletnet.models.CourseGroup;
import balletnet.models.Enrollment;
import balletnet.models.Secretary;
import balletnet.models.Student;
import balletnet.models.Teacher;

/**
 * Secretary controller servlet for managing user accounts, student enrollments,
 * and teacher group assignments (mapped to {@code /users-enrollments}).
 * Applies the Post-Redirect-Get (PRG) pattern on all administrative mutations.
 */
public class ManageUsersEnrollmentsServlet extends SecretaryBaseServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Loads students, teachers, active enrollments, and teacher group assignments,
     * then forwards to {@code manage_users_enrollments.jsp}.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Secretary secretary = requireSecretary(request, response, true);
        if (secretary == null) {
            return;
        }

        populateCommonSecretaryAttributes(request);

        UserDAO userDAO = new UserDAO();
        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();

        try {
            List<Student> students = userDAO.getStudents();
            List<Teacher> teachers = userDAO.getTeachers();

            Map<Integer, List<Enrollment>> enrollmentsByStudent = new HashMap<>();
            for (Student st : students) {
                enrollmentsByStudent.put(st.getStudentID(), enrollmentDAO.getEnrollmentsByStudent(st.getStudentID()));
            }

            Map<Integer, List<CourseGroup>> groupsByTeacher = new HashMap<>();
            for (Teacher t : teachers) {
                groupsByTeacher.put(t.getTeacherID(), courseGroupDAO.getCourseGroupsByTeacher(t));
            }

            request.setAttribute("users_data", true);
            request.setAttribute("students", students);
            request.setAttribute("teachers", teachers);
            request.setAttribute("enrollmentsByStudent", enrollmentsByStudent);
            request.setAttribute("groupsByTeacher", groupsByTeacher);
        } catch (Exception e) {
            throw new ServletException(e);
        }

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/manage_users_enrollments.jsp").forward(request, response);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * Handles account creation, student enrollments/unenrollments, and teacher group
     * assignments ({@code createUser}, {@code assignGroup}, {@code removeAssignment}).
     *
     * @param request  the HTTP servlet request containing the action parameters
     * @param response the HTTP servlet response
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Secretary secretary = requireSecretary(request, response, false);
        if (secretary == null) {
            return;
        }

        String action = request.getParameter("action");
        String ctx = request.getContextPath();

        UserDAO userDAO = new UserDAO();
        CourseGroupDAO courseGroupDAO = new CourseGroupDAO();
        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

        try {
            if ("createUser".equals(action)) {
                String role = request.getParameter("role");
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                String email = request.getParameter("email");

                if (isBlank(role) || isBlank(firstName) || isBlank(lastName)
                        || isBlank(username) || isBlank(password) || isBlank(email)) {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                    return;
                }

                if (userDAO.usernameOrEmailExists(username, email)) {
                    response.sendRedirect(ctx + "/users-enrollments?error=duplicate_user");
                    return;
                }

                if ("STUDENT".equals(role)) {
                    int age = Integer.parseInt(request.getParameter("age"));
                    if (age <= 0 || age > 120) {
                        response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                        return;
                    }
                    userDAO.createStudent(firstName, lastName, username, password, email, age);
                } else if ("TEACHER".equals(role)) {
                    String specialization = request.getParameter("specialization");
                    if (isBlank(specialization)) {
                        response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                        return;
                    }
                    userDAO.createTeacher(firstName, lastName, username, password, email, specialization);
                } else {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                    return;
                }
                response.sendRedirect(ctx + "/users-enrollments?success=user_created");
                return;

            } else if ("assignGroup".equals(action)) {
                String userKey = request.getParameter("userKey"); // μορφή "STUDENT:1" ή "TEACHER:2"
                if (isBlank(userKey) || !userKey.contains(":")) {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                    return;
                }
                String[] parts = userKey.split(":");
                if (parts.length != 2) {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                    return;
                }
                String userType = parts[0];
                int entityID = Integer.parseInt(parts[1]);
                int groupID = Integer.parseInt(request.getParameter("groupID"));
                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);
                if (group == null) {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                    return;
                }

                if ("STUDENT".equals(userType)) {
                    Student st = userDAO.getStudentById(entityID);
                    if (st == null) {
                        response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                        return;
                    }
                    if (!group.hasAvailableCapacity()) {
                        response.sendRedirect(ctx + "/users-enrollments?error=capacity_full");
                        return;
                    }
                    boolean ok = enrollmentDAO.enrollStudent(st, group, LocalDate.now());
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=student_enrolled" : "error=already_enrolled"));
                } else if ("TEACHER".equals(userType)) {
                    Teacher t = userDAO.getTeacherById(entityID);
                    if (t == null) {
                        response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                        return;
                    }
                    boolean ok = courseGroupDAO.assignTeacherToGroup(t, group);
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=teacher_assigned" : "error=already_assigned"));
                } else {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                }
                return;

            } else if ("removeAssignment".equals(action)) {
                String userType = request.getParameter("userType");
                int entityID = Integer.parseInt(request.getParameter("entityID"));
                int groupID = Integer.parseInt(request.getParameter("groupID"));

                if ("STUDENT".equals(userType)) {
                    boolean ok = enrollmentDAO.unenrollStudent(entityID, groupID);
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=student_unenrolled" : "error=invalid_input"));
                } else if ("TEACHER".equals(userType)) {
                    boolean ok = courseGroupDAO.removeTeacherFromGroup(entityID, groupID);
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=teacher_removed" : "error=invalid_input"));
                } else {
                    response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
                }
                return;
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/users-enrollments?error=invalid_input");
            return;
        }

        response.sendRedirect(ctx + "/users-enrollments");
    }
}
