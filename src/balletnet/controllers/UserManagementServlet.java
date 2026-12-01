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

public class UserManagementServlet extends SecretaryBaseServlet {

    private static final long serialVersionUID = 1L;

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

        request.getRequestDispatcher(APP_BASE + "/dashboard_refined/manage_users_enrollments.jsp").forward(request, response);
    }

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

                if (userDAO.usernameOrEmailExists(username, email)) {
                    response.sendRedirect(ctx + "/users-enrollments?error=duplicate_user");
                    return;
                }

                if ("STUDENT".equals(role)) {
                    int age = Integer.parseInt(request.getParameter("age"));
                    userDAO.createStudent(firstName, lastName, username, password, email, age);
                } else if ("TEACHER".equals(role)) {
                    String specialization = request.getParameter("specialization");
                    userDAO.createTeacher(firstName, lastName, username, password, email, specialization);
                }
                response.sendRedirect(ctx + "/users-enrollments?success=user_created");
                return;

            } else if ("assignGroup".equals(action)) {
                String userKey = request.getParameter("userKey"); // μορφή "STUDENT:1" ή "TEACHER:2"
                String[] parts = userKey.split(":");
                String userType = parts[0];
                int entityID = Integer.parseInt(parts[1]);
                int groupID = Integer.parseInt(request.getParameter("groupID"));
                CourseGroup group = courseGroupDAO.getCourseGroupByGroupID(groupID);

                if ("STUDENT".equals(userType)) {
                    Student st = userDAO.getStudentById(entityID);
                    if (group != null && !group.hasAvailableCapacity()) {
                        response.sendRedirect(ctx + "/users-enrollments?error=capacity_full");
                        return;
                    }
                    boolean ok = enrollmentDAO.enrollStudent(st, group, LocalDate.now());
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=student_enrolled" : "error=already_enrolled"));
                } else {
                    Teacher t = userDAO.getTeacherById(entityID);
                    boolean ok = courseGroupDAO.assignTeacherToGroup(t, group);
                    response.sendRedirect(ctx + "/users-enrollments?" + (ok ? "success=teacher_assigned" : "error=already_assigned"));
                }
                return;

            } else if ("removeAssignment".equals(action)) {
                String userType = request.getParameter("userType");
                int entityID = Integer.parseInt(request.getParameter("entityID"));
                int groupID = Integer.parseInt(request.getParameter("groupID"));

                if ("STUDENT".equals(userType)) {
                    enrollmentDAO.unenrollStudent(entityID, groupID);
                    response.sendRedirect(ctx + "/users-enrollments?success=student_unenrolled");
                } else {
                    courseGroupDAO.removeTeacherFromGroup(entityID, groupID);
                    response.sendRedirect(ctx + "/users-enrollments?success=teacher_removed");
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
