<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="balletnet.models.*, java.util.*, java.time.LocalDate, java.time.format.DateTimeFormatter" %>
<%@ page errorPage="../error.jsp" %>

<%!
    private static String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>

<%
    if (session.getAttribute("user") == null) {
        request.setAttribute("message", "login_required");
%>
        <jsp:forward page="../login_form.jsp" />
<%
        return;
    }

    User user = (User) session.getAttribute("user");
    if (!(user instanceof Secretary)) {
        request.setAttribute("message", "forbidden_role");
%>
        <jsp:forward page="../login_form.jsp" />
<%
        return;
    }

    Secretary secretary = (Secretary) user;

    if (request.getAttribute("users_data") == null) {
        response.sendRedirect(request.getContextPath() + "/users-enrollments");
        return;
    }

    String activeSecPage = "users";
    String ctx = request.getContextPath();

    List<CourseGroup> allGroups = (List<CourseGroup>) request.getAttribute("allGroups");
    List<Student> students = (List<Student>) request.getAttribute("students");
    List<Teacher> teachers = (List<Teacher>) request.getAttribute("teachers");
    Map<Integer, List<Enrollment>> enrollmentsByStudent =
            (Map<Integer, List<Enrollment>>) request.getAttribute("enrollmentsByStudent");
    Map<Integer, List<CourseGroup>> groupsByTeacher =
            (Map<Integer, List<CourseGroup>>) request.getAttribute("groupsByTeacher");

    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String todayIso = LocalDate.now().toString();
    String successParam = request.getParameter("success");
    String errorParam = request.getParameter("error");
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <%@ include file="../includes/header.jsp" %>
    <title>Manage Users &amp; Enrollments - Ballet Net</title>
    <link rel="stylesheet" href="<%= ctx %>/BalletNet/WebContent/css/secretary.css">
</head>

<body>

    <%@ include file="../includes/secretary_details.jsp" %>

            <!-- ΠΕΡΙΕΧΟΜΕΝΟ: MANAGE USERS & ENROLLMENTS -->
            <div>
                <!-- Header & Primary Actions -->
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-3">
                    <div>
                        <h4 class="fw-bold mb-1 text-ballet">Μητρώο Χρηστών, Εγγραφών &amp; Αναθέσεων</h4>
                        <p class="text-muted small mb-0">
                            Δημιουργήστε λογαριασμούς μαθητριών και διδασκουσών, εγγράψτε μαθήτριες σε τμήματα με
                            έλεγχο χωρητικότητας και διαχειριστείτε τις αναθέσεις διδασκόντων.
                        </p>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <button type="button" class="btn btn-outline-ballet rounded-pill px-3 fw-semibold shadow-sm"
                            onclick="openAssignModal(null)">
                            <i class="bi bi-link-45deg me-1"></i> Εγγραφή / Ανάθεση σε Τμήμα
                        </button>
                        <button type="button" class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm"
                            data-bs-toggle="modal" data-bs-target="#createUserModal" onclick="resetCreateUserForm()">
                            <i class="bi bi-person-plus-fill me-1"></i> + Δημιουργία Χρήστη
                        </button>
                    </div>
                </div>

                <!-- Server-side Error Alerts -->
                <%
                    if (errorParam != null) {
                        String errMsg = "Προέκυψε σφάλμα κατά την επικύρωση των στοιχείων.";
                        if ("duplicate_user".equals(errorParam)) {
                            errMsg = "<strong>Διπλότυπος Χρήστης:</strong> Το όνομα χρήστη (username) ή το email χρησιμοποιείται ήδη.";
                        } else if ("capacity_full".equals(errorParam)) {
                            errMsg = "<strong>Πλήρες Τμήμα:</strong> Το επιλεγμένο τμήμα έχει συμπληρώσει τη μέγιστη χωρητικότητά του (capacity).";
                        } else if ("already_enrolled".equals(errorParam)) {
                            errMsg = "Η επιλεγμένη μαθήτρια είναι ήδη εγγεγραμμένη σε αυτό το τμήμα.";
                        } else if ("already_assigned".equals(errorParam)) {
                            errMsg = "Η επιλεγμένη διδάσκουσα είναι ήδη ανατεθειμένη σε αυτό το τμήμα.";
                        } else if ("invalid_input".equals(errorParam)) {
                            errMsg = "<strong>Μη έγκυρα στοιχεία:</strong> Παρακαλούμε ελέγξτε τα πεδία της φόρμας και δοκιμάστε ξανά.";
                        }
                %>
                    <div class="alert alert-danger d-flex align-items-center justify-content-between rounded-3 py-2 px-3 mb-3 border-0 shadow-sm"
                        role="alert">
                        <div class="d-flex align-items-center">
                            <i class="bi bi-exclamation-octagon-fill me-2 fs-5"></i>
                            <span><%= errMsg %></span>
                        </div>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                <%
                    }
                %>

                <!-- Server-side Success Alerts -->
                <%
                    if (successParam != null) {
                        String okMsg = "Η ενέργεια ολοκληρώθηκε επιτυχώς!";
                        if ("user_created".equals(successParam)) {
                            okMsg = "Ο νέος λογαριασμός χρήστη δημιουργήθηκε επιτυχώς!";
                        } else if ("student_enrolled".equals(successParam)) {
                            okMsg = "Η μαθήτρια εγγράφηκε επιτυχώς στο τμήμα!";
                        } else if ("teacher_assigned".equals(successParam)) {
                            okMsg = "Η διδάσκουσα ανατέθηκε επιτυχώς στο τμήμα!";
                        } else if ("student_unenrolled".equals(successParam)) {
                            okMsg = "Η μαθήτρια αποεγγράφηκε από το τμήμα (το ιστορικό αξιολογήσεων διατηρήθηκε).";
                        } else if ("teacher_removed".equals(successParam)) {
                            okMsg = "Η ανάθεση της διδάσκουσας αφαιρέθηκε από το τμήμα.";
                        }
                %>
                    <div id="serverSuccessAlert"
                        class="alert alert-success d-flex align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm"
                        role="alert">
                        <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                        <span><%= okMsg %></span>
                    </div>
                <%
                    }
                %>

                <!-- Επισκόπηση Εκπαιδευτικών Τμημάτων & Χωρητικότητας -->
                <div class="mb-4">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <h6 class="fw-bold text-muted small text-uppercase mb-0">
                            <i class="bi bi-collection me-1 text-ballet"></i>Ενεργά Εκπαιδευτικά Τμήματα &amp; Πληρότητα (CourseGroup)
                        </h6>
                        <span class="text-muted small">Αυτόματος έλεγχος χωρητικότητας (<code>capacity</code>)</span>
                    </div>
                    <div class="row g-3">
                        <%
                            if (allGroups != null) {
                                for (CourseGroup g : allGroups) {
                                    if (g == null) continue;

                                    int count = g.getActiveEnrollmentsCount();
                                    int cap = g.getCapacity();
                                    int pct = (cap > 0) ? Math.min(100, (int) Math.round((count * 100.0) / cap)) : 0;
                                    boolean isFull = !g.hasAvailableCapacity();

                                    String rawLevel = (g.getLevel() != null) ? g.getLevel() : "—";
                                    String cleanLevel = rawLevel.replaceAll("\\s*\\(.*\\)", "").trim();
                                    String bodyTag = rawLevel.contains("ISTD") ? "ISTD" : "RAD";
                                    String bodyBadgeClass = "ISTD".equals(bodyTag) ? "bg-secondary" : "bg-ballet";
                                    String barClass = isFull ? "bg-danger" : (pct >= 75 ? "bg-warning" : "bg-success");
                                    String countBadgeClass = isFull
                                            ? "bg-danger-subtle text-danger border-danger-subtle"
                                            : "bg-success-subtle text-success border-success-subtle";

                                    List<String> tNames = new ArrayList<String>();
                                    if (g.getTeachers() != null) {
                                        for (Teacher t : g.getTeachers()) {
                                            if (t != null) tNames.add(t.getFullName());
                                        }
                                    }
                                    String teachersStr = tNames.isEmpty() ? "Χωρίς μόνιμη ανάθεση" : String.join(", ", tNames);
                        %>
                            <div class="col-12 col-md-6 col-xl-4">
                                <div class="border rounded-3 p-3 h-100 bg-white d-flex flex-column justify-content-between shadow-sm">
                                    <div>
                                        <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
                                            <span class="badge <%= bodyBadgeClass %>" style="font-size: 0.7rem;"><%= bodyTag %></span>
                                            <span class="badge rounded-pill border <%= countBadgeClass %>" style="font-size: 0.75rem;">
                                                <%= count %> / <%= cap %> θέσεις
                                            </span>
                                        </div>
                                        <div class="fw-bold text-dark mb-1"><%= escHtml(cleanLevel) %></div>
                                        <div class="progress mb-2" style="height: 6px;">
                                            <div class="progress-bar <%= barClass %>" style="width: <%= pct %>%;"></div>
                                        </div>
                                        <div class="small text-muted">
                                            <i class="bi bi-person-badge me-1 text-ballet"></i>
                                            <%= escHtml(teachersStr) %>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        <%
                                }
                            }
                        %>
                    </div>
                </div>

                <!-- Search & Group Filter Bar -->
                <div class="row g-3 align-items-end mb-3">
                    <div class="col-md-7">
                        <label for="userSearchInput" class="form-label small fw-semibold text-muted mb-1">
                            <i class="bi bi-search me-1 text-ballet"></i>Αναζήτηση χρήστη
                        </label>
                        <input type="text" class="form-control rounded-3" id="userSearchInput"
                            placeholder="Αναζήτηση με ονοματεπώνυμο, username, email ή κωδικό..."
                            oninput="filterUsersTable()">
                    </div>
                    <div class="col-md-5">
                        <label for="groupFilterSelect" class="form-label small fw-semibold text-muted mb-1">
                            <i class="bi bi-mortarboard me-1 text-ballet"></i>Φίλτρο τμήματος (CourseGroup)
                        </label>
                        <select class="form-select rounded-3" id="groupFilterSelect" onchange="filterUsersTable()">
                            <option value="ALL" selected>Όλα τα τμήματα</option>
                            <%
                                if (allGroups != null) {
                                    for (CourseGroup g : allGroups) {
                                        if (g == null) continue;
                            %>
                                <option value="<%= g.getGroupID() %>"><%= escHtml(g.getLevel()) %></option>
                            <%
                                    }
                                }
                            %>
                            <option value="UNASSIGNED">Χωρίς εγγραφή / ανάθεση</option>
                        </select>
                    </div>
                </div>

                <!-- Users & Enrollments Registry Table -->
                <div class="table-responsive border rounded-3 mb-4 sec-table-wrap">
                    <table class="table table-hover align-middle mb-0 sec-card-table sec-users-table" id="usersRegistryTable">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Κωδικός</th>
                                <th>Χρήστης (User)</th>
                                <th>Ρόλος (role)</th>
                                <th>Στοιχεία Προφίλ</th>
                                <th>Ενεργά Τμήματα (Enrollment / Assignment)</th>
                                <th class="text-center">Ενέργειες</th>
                            </tr>
                        </thead>
                        <tbody id="usersTableBody">
                            <!-- Διδάσκουσες (Teachers) -->
                            <%
                                if (teachers != null) {
                                    for (Teacher t : teachers) {
                                        if (t == null) continue;
                                        List<CourseGroup> tGroups = (groupsByTeacher != null) ? groupsByTeacher.get(t.getTeacherID()) : null;
                                        StringBuilder grpIdsAttr = new StringBuilder();
                                        if (tGroups != null) {
                                            for (CourseGroup g : tGroups) {
                                                if (g == null) continue;
                                                if (grpIdsAttr.length() > 0) grpIdsAttr.append(",");
                                                grpIdsAttr.append(g.getGroupID());
                                            }
                                        }
                                        String searchStr = (t.getFormattedTeacherCode() + " " + t.getFullName() + " " + t.getUsername() + " " + t.getEmail()).toLowerCase();
                            %>
                                <tr data-role="TEACHER"
                                    data-groups="<%= grpIdsAttr.toString() %>"
                                    data-search="<%= escHtml(searchStr) %>">
                                    <td class="ps-3 text-muted small fw-semibold text-nowrap"><%= escHtml(t.getFormattedTeacherCode()) %></td>
                                    <td>
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="student-avatar rounded-circle d-flex align-items-center justify-content-center fw-bold flex-shrink-0">
                                                <%= escHtml(t.getInitials()) %>
                                            </div>
                                            <div>
                                                <div class="fw-bold"><%= escHtml(t.getFullName()) %></div>
                                                <div class="text-muted small">
                                                    <code>@<%= escHtml(t.getUsername()) %></code> · <%= escHtml(t.getEmail()) %>
                                                </div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill bg-ballet px-3 py-2">
                                            <i class="bi bi-award me-1"></i>Teacher
                                        </span>
                                    </td>
                                    <td>
                                        <span class="small fw-semibold"><%= escHtml(t.getSpecialization()) %></span>
                                    </td>
                                    <td>
                                        <%
                                            if (tGroups == null || tGroups.isEmpty()) {
                                        %>
                                            <span class="text-muted small fst-italic">Χωρίς μόνιμη ανάθεση (διαθέσιμη για αναπληρώσεις)</span>
                                        <%
                                            } else {
                                                for (CourseGroup g : tGroups) {
                                                    if (g == null) continue;
                                                    String rawLvl = (g.getLevel() != null) ? g.getLevel() : "—";
                                                    String cleanLvl = rawLvl.replaceAll("\\s*\\(.*\\)", "").trim();
                                        %>
                                            <span class="badge rounded-pill bg-light text-dark border px-2 py-2 me-1 mb-1 d-inline-flex align-items-center gap-1">
                                                <span class="fw-semibold"><%= escHtml(cleanLvl) %></span>
                                                <button type="button" class="btn-close ms-1" style="font-size: 0.55rem;"
                                                    title="Αφαίρεση ανάθεσης τμήματος"
                                                    data-user-type="TEACHER"
                                                    data-entity-id="<%= t.getTeacherID() %>"
                                                    data-group-id="<%= g.getGroupID() %>"
                                                    data-full-name="<%= escHtml(t.getFullName()) %>"
                                                    data-group-name="<%= escHtml(cleanLvl) %>"
                                                    onclick="requestRemovalFromBtn(this)"></button>
                                            </span>
                                        <%
                                                }
                                            }
                                        %>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <button type="button" class="btn btn-outline-ballet btn-sm rounded-pill px-3 fw-semibold"
                                            onclick="openAssignModal('TEACHER:<%= t.getTeacherID() %>')">
                                            <i class="bi bi-plus-lg me-1"></i>Ανάθεση
                                        </button>
                                    </td>
                                </tr>
                            <%
                                    }
                                }
                            %>

                            <!-- Μαθήτριες (Students) -->
                            <%
                                if (students != null) {
                                    for (Student st : students) {
                                        if (st == null) continue;
                                        List<Enrollment> stEnr = (enrollmentsByStudent != null) ? enrollmentsByStudent.get(st.getStudentID()) : null;
                                        StringBuilder grpIdsAttr = new StringBuilder();
                                        if (stEnr != null) {
                                            for (Enrollment e : stEnr) {
                                                if (e != null && e.getCourseGroup() != null) {
                                                    if (grpIdsAttr.length() > 0) grpIdsAttr.append(",");
                                                    grpIdsAttr.append(e.getCourseGroup().getGroupID());
                                                }
                                            }
                                        }
                                        String searchStr = (st.getFormattedStudentCode() + " " + st.getFullName() + " " + st.getUsername() + " " + st.getEmail()).toLowerCase();
                            %>
                                <tr data-role="STUDENT"
                                    data-groups="<%= grpIdsAttr.toString() %>"
                                    data-search="<%= escHtml(searchStr) %>">
                                    <td class="ps-3 text-muted small fw-semibold text-nowrap"><%= escHtml(st.getFormattedStudentCode()) %></td>
                                    <td>
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="student-avatar rounded-circle d-flex align-items-center justify-content-center fw-bold flex-shrink-0">
                                                <%= escHtml(st.getInitials()) %>
                                            </div>
                                            <div>
                                                <div class="fw-bold"><%= escHtml(st.getFullName()) %></div>
                                                <div class="text-muted small">
                                                    <code>@<%= escHtml(st.getUsername()) %></code> · <%= escHtml(st.getEmail()) %>
                                                </div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill bg-primary-subtle text-primary border border-primary-subtle px-3 py-2">
                                            <i class="bi bi-mortarboard me-1"></i>Student
                                        </span>
                                    </td>
                                    <td>
                                        <span class="small fw-semibold">Ηλικία: <%= st.getAge() %> ετών</span>
                                    </td>
                                    <td>
                                        <%
                                            if (stEnr == null || stEnr.isEmpty()) {
                                        %>
                                            <span class="text-muted small fst-italic">Καμία ενεργή εγγραφή</span>
                                        <%
                                            } else {
                                                for (Enrollment e : stEnr) {
                                                    if (e == null) continue;
                                                    CourseGroup g = e.getCourseGroup();
                                                    if (g == null) continue;
                                                    String rawLvl = (g.getLevel() != null) ? g.getLevel() : "—";
                                                    String cleanLvl = rawLvl.replaceAll("\\s*\\(.*\\)", "").trim();
                                                    String enrDateStr = (e.getEnrollmentDate() != null) ? e.getEnrollmentDate().format(dateFmt) : "—";
                                        %>
                                            <span class="badge rounded-pill bg-light text-dark border px-2 py-2 me-1 mb-1 d-inline-flex align-items-center gap-1">
                                                <span class="fw-semibold"><%= escHtml(cleanLvl) %></span>
                                                <span class="text-muted" style="font-size: 0.7rem;">(από <%= escHtml(enrDateStr) %>)</span>
                                                <button type="button" class="btn-close ms-1" style="font-size: 0.55rem;"
                                                    title="Αποεγγραφή από το τμήμα"
                                                    data-user-type="STUDENT"
                                                    data-entity-id="<%= st.getStudentID() %>"
                                                    data-group-id="<%= g.getGroupID() %>"
                                                    data-full-name="<%= escHtml(st.getFullName()) %>"
                                                    data-group-name="<%= escHtml(cleanLvl) %>"
                                                    onclick="requestRemovalFromBtn(this)"></button>
                                            </span>
                                        <%
                                                }
                                            }
                                        %>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <button type="button" class="btn btn-outline-ballet btn-sm rounded-pill px-3 fw-semibold"
                                            onclick="openAssignModal('STUDENT:<%= st.getStudentID() %>')">
                                            <i class="bi bi-plus-lg me-1"></i>Εγγραφή
                                        </button>
                                    </td>
                                </tr>
                            <%
                                    }
                                }
                            %>
                        </tbody>
                    </table>
                </div>

                <div id="emptyFilterRow" class="alert alert-light border text-center text-muted small d-none mb-4">
                    <i class="bi bi-people fs-5 d-block mb-1 text-ballet"></i>
                    Δεν βρέθηκαν χρήστες με τα επιλεγμένα κριτήρια.
                </div>

                <!-- Policy Info Box -->
                <div class="d-flex flex-wrap justify-content-between align-items-center bg-light p-3 rounded-3 border">
                    <div class="small text-muted">
                        <i class="bi bi-info-circle text-ballet me-1"></i>
                        Κατά την αποεγγραφή μαθήτριας (<strong>Unenroll Student</strong>) αφαιρείται η εγγραφή
                        (<code>Enrollment</code>), ενώ το ιστορικό αξιολογήσεων (<code>StudentProgress</code>) και οι
                        διεξαχθείσες συνεδρίες (<code>CompletedSession</code>) διατηρούνται ακέραια.
                    </div>
                </div>
            </div>

        </div> <!-- /card-body (opened in secretary_details.jsp) -->
    </div> <!-- /card (opened in secretary_details.jsp) -->
</div> <!-- /container (opened in secretary_details.jsp) -->

    <!-- MODAL 1: Δημιουργία Νέου Χρήστη (Create User Account) -->
    <div class="modal fade" id="createUserModal" tabindex="-1" aria-labelledby="createUserModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="createUserModalLabel">
                        <i class="bi bi-person-plus-fill me-2"></i>Δημιουργία Νέου Χρήστη
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form id="createUserForm" action="<%= ctx %>/users-enrollments" method="POST">
                        <input type="hidden" name="action" value="createUser">

                        <div class="mb-3">
                            <label for="newUserRole" class="form-label small fw-semibold text-muted">Ρόλος Χρήστη (role)</label>
                            <select class="form-select rounded-3 fw-semibold" id="newUserRole" name="role"
                                onchange="toggleRoleSpecificFields()" required>
                                <option value="STUDENT" selected>Μαθήτρια (Student)</option>
                                <option value="TEACHER">Διδακτικό Προσωπικό (Teacher)</option>
                            </select>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="newUserFirstName" class="form-label small fw-semibold text-muted">Όνομα (firstName)</label>
                                <input type="text" class="form-control rounded-3" id="newUserFirstName" name="firstName"
                                    placeholder="π.χ. Ελένη" required>
                            </div>
                            <div class="col-sm-6">
                                <label for="newUserLastName" class="form-label small fw-semibold text-muted">Επώνυμο (lastName)</label>
                                <input type="text" class="form-control rounded-3" id="newUserLastName" name="lastName"
                                    placeholder="π.χ. Ανδρέου" required>
                            </div>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="newUserUsername" class="form-label small fw-semibold text-muted">Όνομα Χρήστη (username)</label>
                                <input type="text" class="form-control rounded-3" id="newUserUsername" name="username"
                                    placeholder="π.χ. eandreou" required>
                            </div>
                            <div class="col-sm-6">
                                <label for="newUserPassword" class="form-label small fw-semibold text-muted">Κωδικός (password)</label>
                                <input type="password" class="form-control rounded-3" id="newUserPassword" name="password"
                                    placeholder="Ελάχιστο 4 χαρακτήρες" minlength="4" required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="newUserEmail" class="form-label small fw-semibold text-muted">Email</label>
                            <input type="email" class="form-control rounded-3" id="newUserEmail" name="email"
                                placeholder="π.χ. eleni.and@balletarts.gr" required>
                        </div>

                        <div class="mb-3" id="studentAgeGroup">
                            <label for="newStudentAge" class="form-label small fw-semibold text-muted">Ηλικία Μαθήτριας (age)</label>
                            <input type="number" class="form-control rounded-3" id="newStudentAge" name="age" min="4" max="80"
                                value="14" required>
                        </div>

                        <div class="mb-3 d-none" id="teacherSpecGroup">
                            <label for="newTeacherSpec" class="form-label small fw-semibold text-muted">
                                Ειδικότητα / Πιστοποίηση (specialization)
                            </label>
                            <input type="text" class="form-control rounded-3" id="newTeacherSpec" name="specialization"
                                placeholder="π.χ. RAD Classical Ballet">
                        </div>

                        <div class="d-grid mt-4">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2">
                                <i class="bi bi-person-check-fill me-1"></i> Δημιουργία Χρήστη
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL 2: Εγγραφή Μαθήτριας / Ανάθεση Διδάσκουσας σε Τμήμα -->
    <div class="modal fade" id="assignGroupModal" tabindex="-1" aria-labelledby="assignGroupModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="assignGroupModalLabel">
                        <i class="bi bi-link-45deg me-2"></i>Εγγραφή / Ανάθεση σε Τμήμα
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form action="<%= ctx %>/users-enrollments" method="POST">
                        <input type="hidden" name="action" value="assignGroup">

                        <div class="mb-3">
                            <label for="assignUserSelect" class="form-label small fw-semibold text-muted">
                                Επιλογή Χρήστη (Student / Teacher)
                            </label>
                            <select class="form-select rounded-3 fw-semibold" id="assignUserSelect" name="userKey"
                                onchange="updateAssignModalContext()" required>
                                <optgroup label="Μαθήτριες (Students)">
                                    <%
                                        if (students != null) {
                                            for (Student st : students) {
                                                if (st == null) continue;
                                    %>
                                        <option value="STUDENT:<%= st.getStudentID() %>">
                                            <%= escHtml(st.getFullName()) %> (<%= escHtml(st.getFormattedStudentCode()) %>)
                                        </option>
                                    <%
                                            }
                                        }
                                    %>
                                </optgroup>
                                <optgroup label="Διδακτικό Προσωπικό (Teachers)">
                                    <%
                                        if (teachers != null) {
                                            for (Teacher t : teachers) {
                                                if (t == null) continue;
                                    %>
                                        <option value="TEACHER:<%= t.getTeacherID() %>">
                                            <%= escHtml(t.getFullName()) %> (<%= escHtml(t.getFormattedTeacherCode()) %>)
                                        </option>
                                    <%
                                            }
                                        }
                                    %>
                                </optgroup>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="assignGroupSelect" class="form-label small fw-semibold text-muted">
                                Εκπαιδευτικό Τμήμα (CourseGroup)
                            </label>
                            <select class="form-select rounded-3" id="assignGroupSelect" name="groupID" required>
                                <%
                                    if (allGroups != null) {
                                        for (CourseGroup g : allGroups) {
                                            if (g == null) continue;
                                            String fullTag = g.hasAvailableCapacity() ? "" : " — ΠΛΗΡΕΣ";
                                %>
                                    <option value="<%= g.getGroupID() %>">
                                        <%= escHtml(g.getLevel()) %> · <%= g.getActiveEnrollmentsCount() %>/<%= g.getCapacity() %> θέσεις<%= fullTag %>
                                    </option>
                                <%
                                        }
                                    }
                                %>
                            </select>
                        </div>

                        <div class="mb-4" id="enrollmentDatePreviewBox">
                            <label for="assignEnrollmentDate" class="form-label small fw-semibold text-muted">
                                Ημερομηνία Εγγραφής (enrollmentDate)
                            </label>
                            <input type="date" class="form-control rounded-3 bg-light" id="assignEnrollmentDate"
                                value="<%= todayIso %>" readonly>
                            <div class="form-text small">
                                Ορίζεται αυτόματα από το σύστημα για τον δυναμικό υπολογισμό παρουσιών
                                (<code>sessionDate &gt;= enrollmentDate</code>).
                            </div>
                        </div>

                        <div class="d-grid">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2" id="assignSubmitBtn">
                                <i class="bi bi-check2-circle me-1"></i> Εγγραφή Μαθήτριας σε Τμήμα
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL 3: Επιβεβαίωση Αποεγγραφής / Αφαίρεσης Ανάθεσης -->
    <div class="modal fade" id="confirmUnenrollModal" tabindex="-1" aria-labelledby="confirmUnenrollModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-danger" id="confirmUnenrollModalLabel">
                        <i class="bi bi-person-dash-fill me-2"></i>Επιβεβαίωση Αφαίρεσης
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <p class="mb-2 fw-semibold" id="unenrollConfirmMessage">
                        Είστε βέβαιη ότι θέλετε να προχωρήσετε σε αφαίρεση;
                    </p>
                    <div id="unenrollStudentNote" class="bg-light border rounded-3 p-3 small text-muted mb-4">
                        <i class="bi bi-shield-check text-ballet me-1"></i>
                        Το ιστορικό αξιολογήσεων (<code>StudentProgress</code>) και οι πραγματοποιηθείσες συνεδρίες
                        (<code>CompletedSession</code>) διατηρούνται ακέραια.
                    </div>
                    <form action="<%= ctx %>/users-enrollments" method="POST" class="d-flex justify-content-end gap-2">
                        <input type="hidden" name="action" value="removeAssignment">
                        <input type="hidden" name="userType" id="removeUserType">
                        <input type="hidden" name="entityID" id="removeEntityID">
                        <input type="hidden" name="groupID" id="removeGroupID">
                        <button type="button" class="btn btn-outline-secondary rounded-pill px-3" data-bs-dismiss="modal">Ακύρωση</button>
                        <button type="submit" class="btn btn-danger rounded-pill px-4 fw-semibold">
                            <i class="bi bi-trash me-1"></i> Επιβεβαίωση Αφαίρεσης
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        function escapeHtml(str) {
            if (str === null || str === undefined) return '';
            return String(str)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
        }

        function filterUsersTable() {
            const roleFilter = document.getElementById('roleFilterSelect').value;
            const groupFilter = document.getElementById('groupFilterSelect').value;
            const query = document.getElementById('userSearchInput').value.trim().toLowerCase();

            let visibleCount = 0;
            document.querySelectorAll('#usersTableBody tr').forEach(row => {
                const rowRole = row.getAttribute('data-role');
                const rowGroupsRaw = row.getAttribute('data-groups') || '';
                const rowGroups = rowGroupsRaw ? rowGroupsRaw.split(',') : [];
                const rowSearch = row.getAttribute('data-search') || '';

                let visible = true;
                if (roleFilter !== 'ALL' && rowRole !== roleFilter) visible = false;
                if (groupFilter === 'UNASSIGNED') {
                    if (rowGroups.length > 0) visible = false;
                } else if (groupFilter !== 'ALL') {
                    if (!rowGroups.includes(groupFilter)) visible = false;
                }
                if (query && !rowSearch.includes(query)) visible = false;

                row.style.display = visible ? '' : 'none';
                if (visible) visibleCount++;
            });

            document.getElementById('emptyFilterRow').classList.toggle('d-none', visibleCount > 0);
        }

        function toggleRoleSpecificFields() {
            const role = document.getElementById('newUserRole').value;
            const ageBox = document.getElementById('studentAgeGroup');
            const specBox = document.getElementById('teacherSpecGroup');
            const ageInput = document.getElementById('newStudentAge');
            const specInput = document.getElementById('newTeacherSpec');

            if (role === 'STUDENT') {
                ageBox.classList.remove('d-none');
                specBox.classList.add('d-none');
                ageInput.required = true;
                specInput.required = false;
            } else {
                ageBox.classList.add('d-none');
                specBox.classList.remove('d-none');
                ageInput.required = false;
                specInput.required = true;
            }
        }

        function resetCreateUserForm() {
            document.getElementById('createUserForm').reset();
            document.getElementById('newUserRole').value = 'STUDENT';
            document.getElementById('newStudentAge').value = '14';
            toggleRoleSpecificFields();
        }

        function openAssignModal(preselectedKey) {
            const select = document.getElementById('assignUserSelect');
            if (preselectedKey) select.value = preselectedKey;
            updateAssignModalContext();
            bootstrap.Modal.getOrCreateInstance(document.getElementById('assignGroupModal')).show();
        }

        function updateAssignModalContext() {
            const val = document.getElementById('assignUserSelect').value || '';
            const isStudent = val.startsWith('STUDENT:');
            document.getElementById('enrollmentDatePreviewBox').classList.toggle('d-none', !isStudent);
            document.getElementById('assignSubmitBtn').innerHTML = isStudent
                ? '<i class="bi bi-check2-circle me-1"></i> Εγγραφή Μαθήτριας σε Τμήμα'
                : '<i class="bi bi-check2-circle me-1"></i> Ανάθεση Διδάσκουσας σε Τμήμα';
        }

        function requestRemovalFromBtn(btn) {
            requestRemoval(
                btn.dataset.userType,
                btn.dataset.entityId,
                btn.dataset.groupId,
                btn.dataset.fullName || '',
                btn.dataset.groupName || ''
            );
        }

        function requestRemoval(userType, entityID, groupID, fullName, groupName) {
            document.getElementById('removeUserType').value = userType;
            document.getElementById('removeEntityID').value = entityID;
            document.getElementById('removeGroupID').value = groupID;

            const msgEl = document.getElementById('unenrollConfirmMessage');
            const noteEl = document.getElementById('unenrollStudentNote');
            const safeName = escapeHtml(fullName);
            const safeGroup = escapeHtml(groupName);

            if (userType === 'STUDENT') {
                msgEl.innerHTML = 'Θέλετε να αποεγγράψετε τη μαθήτρια <strong>' + safeName + '</strong> από το τμήμα <strong>' + safeGroup + '</strong>;';
                noteEl.classList.remove('d-none');
            } else {
                msgEl.innerHTML = 'Θέλετε να αφαιρέσετε την ανάθεση της διδάσκουσας <strong>' + safeName + '</strong> από το τμήμα <strong>' + safeGroup + '</strong>;';
                noteEl.classList.add('d-none');
            }
            bootstrap.Modal.getOrCreateInstance(document.getElementById('confirmUnenrollModal')).show();
        }

        window.addEventListener('DOMContentLoaded', () => {
            const okBox = document.getElementById('serverSuccessAlert');
            if (okBox) {
                setTimeout(() => {
                    okBox.style.transition = 'opacity 0.6s ease';
                    okBox.style.opacity = '0';
                    setTimeout(() => okBox.remove(), 600);
                }, 4500);
            }
        });
    </script>
</body>

</html>
