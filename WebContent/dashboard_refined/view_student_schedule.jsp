<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Unhandled JSP exceptions are forwarded internally to this common error page. --%>
<%@ page import="balletnet.models.User, balletnet.models.Student, balletnet.models.CourseGroup, balletnet.models.Teacher, balletnet.models.ScheduledSession, java.time.format.DateTimeFormatter, java.util.List, java.util.Locale" %>
<%@ page errorPage="../error.jsp" %>

<%!
    // Προστασία από HTML injection στα δεδομένα που έρχονται από τη βάση
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // Ημέρα (όπως είναι αποθηκευμένη στη βάση) -> αριθμός ημέρας της JavaScript (Κυριακή = 0)
    private String dayIndex(String day) {
        if ("Δευτέρα".equals(day)) return "1";
        if ("Τρίτη".equals(day)) return "2";
        if ("Τετάρτη".equals(day)) return "3";
        if ("Πέμπτη".equals(day)) return "4";
        if ("Παρασκευή".equals(day)) return "5";
        if ("Σάββατο".equals(day)) return "6";
        if ("Κυριακή".equals(day)) return "0";
        return "-1";
    }

    private String attendanceColorClass(int rate) {
        if (rate <= 50) return "text-danger";
        if (rate <= 75) return "text-warning-emphasis";
        return "text-success";
    }
%>

<%
// ---- Έλεγχος πρόσβασης (RBAC): μόνο συνδεδεμένη μαθήτρια ----
if (session.getAttribute("user") == null) {
    request.setAttribute("message", "login_required");
%>
    <jsp:forward page="../login_form.jsp"/>
<%
    return;
}

User user = (User) session.getAttribute("user");
if (!(user instanceof Student)) {
    request.setAttribute("message", "forbidden_role");
%>
    <jsp:forward page="../login_form.jsp"/>
<%
    return;
}

// ---- Η σελίδα ανοίγει ΜΟΝΟ μέσω του StudentScheduleServlet ----
if (request.getAttribute("schedule_data") == null) {
    response.sendRedirect(request.getContextPath() + "/student-schedule");
    return;
}

Student student = (Student) user;

List<CourseGroup> studentGroups = (List<CourseGroup>) request.getAttribute("studentGroups");
List<ScheduledSession> studentSessions = (List<ScheduledSession>) request.getAttribute("studentSessions");
Integer weeklyLessons = (Integer) request.getAttribute("weeklyLessons");
Integer weeklyMinutes = (Integer) request.getAttribute("weeklyMinutes");
Integer attendedSessions = (Integer) request.getAttribute("attendedSessions");
Integer totalSessions = (Integer) request.getAttribute("totalSessions");

if (studentGroups == null) studentGroups = new java.util.ArrayList<CourseGroup>();
if (studentSessions == null) studentSessions = new java.util.ArrayList<ScheduledSession>();
if (weeklyLessons == null) weeklyLessons = 0;
if (weeklyMinutes == null) weeklyMinutes = 0;
if (attendedSessions == null) attendedSessions = 0;
if (totalSessions == null) totalSessions = 0;

String ctx = request.getContextPath();
String assets = ctx + "/BalletNet/WebContent";
DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

// Ώρες/εβδομάδα με ελληνικό δεκαδικό διαχωριστικό (π.χ. 4,5)
double weeklyHours = weeklyMinutes / 60.0;
String weeklyHoursText = (weeklyMinutes % 60 == 0)
        ? String.valueOf(weeklyMinutes / 60)
        : String.format(new Locale("el", "GR"), "%.1f", weeklyHours);

int attendancePct = (totalSessions > 0) ? (int) Math.round(attendedSessions * 100.0 / totalSessions) : 0;
String attendanceText = (totalSessions > 0)
        ? attendedSessions + "/" + totalSessions + " (" + attendancePct + "%)"
        : "—";

String groupsLabel;
if (studentGroups.size() == 1) {
    groupsLabel = esc(studentGroups.get(0).getLevel());
} else {
    groupsLabel = String.valueOf(studentGroups.size());
}
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>View Student Schedule - Ballet Net</title>

    <link rel="icon" type="image/png" href="<%= assets %>/photos/BalletArts.png">

    <!-- Bootstrap 5.3 CSS & Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@400;500;600&family=Playfair+Display:ital,wght@0,600;0,700;1,600&display=swap" rel="stylesheet">

    <!-- Custom CSS -->
    <link rel="stylesheet" type="text/css" href="<%= assets %>/css/background_style.css">
</head>

<body>

    <!-- Responsive Navbar -->
    <nav class="navbar d-print-none navbar-light bg-light mb-4 shadow-sm py-2">
        <div class="container-fluid px-3 px-md-5 d-flex justify-content-between align-items-center flex-nowrap">
            <a class="navbar-brand fs-3 fs-md-2 fw-bold d-flex align-items-center text-ballet m-0" href="<%= assets %>/home.jsp">
                <img src="<%= assets %>/photos/BalletArts.png" alt="Ballet Arts Logo" height="48" class="me-2 me-md-3">
                Ballet Net
            </a>

            <div class="d-flex align-items-center gap-2">
                <!-- Profile Trigger -->
                <button type="button" class="profile-trigger d-flex align-items-center" data-bs-toggle="offcanvas"
                    data-bs-target="#profileOffcanvas" aria-controls="profileOffcanvas" title="Προβολή προφίλ">
                    <div class="d-none d-md-block text-end me-2">
                        <span class="d-block fw-bold text-dark lh-sm"><%= esc(student.getFullName()) %></span>
                        <span class="badge bg-ballet px-2 py-1" style="font-size: 0.75rem;">Μαθήτρια · RAD</span>
                    </div>
                    <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold shadow-sm"
                        style="width: 44px; height: 44px; font-size: 1.1rem;">
                        <%= esc(student.getInitials()) %>
                    </div>
                </button>

                <!-- Κουμπί Εξόδου -->
                <a href="<%= assets %>/logout.jsp" class="btn btn-outline-danger rounded-pill px-3 py-1 fw-semibold ms-1"
                    title="Αποσύνδεση">
                    <i class="bi bi-box-arrow-right me-md-1"></i> <span class="d-none d-sm-inline">Έξοδος</span>
                </a>
            </div>
        </div>
    </nav>

    <!-- Profile Offcanvas -->
    <div class="offcanvas offcanvas-end" tabindex="-1" id="profileOffcanvas" aria-labelledby="profileOffcanvasLabel">
        <div class="offcanvas-header">
            <h5 class="offcanvas-title fw-bold text-ballet" id="profileOffcanvasLabel">Το προφίλ μου</h5>
            <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
        </div>
        <div class="offcanvas-body">
            <div class="text-center mb-4">
                <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center mx-auto mb-3 fw-bold avatar-lg">
                    <%= esc(student.getInitials()) %>
                </div>
                <h5 class="fw-bold mb-1"><%= esc(student.getFullName()) %></h5>
                <p class="text-muted small mb-0"><%= esc(student.getEmail()) %></p>
            </div>

            <ul class="list-group list-group-flush small">
                <li class="list-group-item px-0 d-flex align-items-start">
                    <i class="bi bi-mortarboard text-ballet fs-5 me-3"></i>
                    <div>
                        <span class="text-muted d-block"><%= studentGroups.size() == 1 ? "Τμήμα Φοίτησης" : "Ενεργά Τμήματα Φοίτησης" %></span>
                        <% if (studentGroups.isEmpty()) { %>
                        <span class="fw-semibold d-block">—</span>
                        <% } else {
                            int n = 1;
                            for (CourseGroup g : studentGroups) { %>
                        <span class="fw-semibold d-block"><%= studentGroups.size() > 1 ? (n++ + ". ") : "" %><%= esc(g.getLevel()) %></span>
                        <%  }
                        } %>
                    </div>
                </li>
                <%
                // Διδάσκουσες όλων των τμημάτων της μαθήτριας (χωρίς διπλότυπα)
                java.util.LinkedHashSet<String> teacherNames = new java.util.LinkedHashSet<String>();
                for (CourseGroup g : studentGroups) {
                    if (g.getTeachers() != null) {
                        for (Teacher t : g.getTeachers()) {
                            teacherNames.add(t.getFullName());
                        }
                    }
                }
                if (!teacherNames.isEmpty()) {
                %>
                <li class="list-group-item px-0 d-flex align-items-center">
                    <i class="bi bi-person-badge text-ballet fs-5 me-3"></i>
                    <div>
                        <span class="text-muted d-block"><%= teacherNames.size() == 1 ? "Διδάσκουσα" : "Διδάσκουσες" %></span>
                        <% for (String tn : teacherNames) { %>
                        <span class="fw-semibold d-block"><%= esc(tn) %></span>
                        <% } %>
                    </div>
                </li>
                <% } %>
                <li class="list-group-item px-0 d-flex align-items-center">
                    <i class="bi bi-calendar-check text-ballet fs-5 me-3"></i>
                    <div>
                        <span class="text-muted d-block">Ακαδημαϊκό Έτος</span>
                        <span class="fw-semibold">2026–2027</span>
                    </div>
                </li>
                <li class="list-group-item px-0 d-flex align-items-center">
                    <i class="bi bi-check2-circle text-ballet fs-5 me-3"></i>
                    <div>
                        <span class="text-muted d-block">Κατάσταση Εγγραφής</span>
                        <% if (studentGroups.isEmpty()) { %>
                        <span class="badge text-bg-secondary">Χωρίς ενεργή εγγραφή</span>
                        <% } else { %>
                        <span class="badge text-bg-success">Ενεργή<%= studentGroups.size() > 1 ? " (" + studentGroups.size() + " τμήματα)" : "" %></span>
                        <% } %>
                    </div>
                </li>
            </ul>

            <p class="small text-muted border-top pt-3 mt-4">
                Για αλλαγή των στοιχείων ή του τμήματός σου, επικοινώνησε με τη Γραμματεία.
            </p>
        </div>
    </div>

    <!-- Main Workspace -->
    <main class="container mb-5">
        <div class="card border-0 shadow-sm rounded-4 overflow-hidden">

            <!-- Profile band -->
            <div class="profile-band p-4 p-md-4">
                <div class="d-flex flex-column flex-lg-row align-items-lg-center gap-4">
                    <div class="d-flex align-items-center gap-3 flex-grow-1">
                        <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold flex-shrink-0 avatar-lg">
                            <%= esc(student.getInitials()) %>
                        </div>
                        <div>
                            <h4 class="fw-bold mb-1" style="font-family: 'Playfair Display', serif;"><%= esc(student.getFullName()) %></h4>
                            <div class="d-flex flex-wrap gap-2 mt-2">
                                <% if (studentGroups.size() == 1) { %>
                                <span class="stat-chip"><i class="bi bi-mortarboard me-1 text-ballet"></i>Τμήμα: <strong><%= groupsLabel %></strong></span>
                                <% } else { %>
                                <span class="stat-chip"><i class="bi bi-mortarboard me-1 text-ballet"></i>Ενεργά Τμήματα: <strong><%= groupsLabel %></strong></span>
                                <% } %>
                                <span class="stat-chip"><i class="bi bi-calendar-week me-1 text-ballet"></i><strong><%= weeklyLessons %></strong> μαθήματα / εβδομάδα</span>
                                <span class="stat-chip"><i class="bi bi-clock me-1 text-ballet"></i><strong><%= weeklyHoursText %></strong> ώρες</span>
                                <span class="stat-chip"><i class="bi bi-check2-circle me-1 text-ballet"></i>Παρουσίες: <strong class="<%= totalSessions > 0 ? attendanceColorClass(attendancePct) : "" %>"><%= attendanceText %></strong></span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card-body p-4 p-md-5">

                <!-- Navigation Tabs -->
                <ul class="nav nav-pills pill-tabs gap-2 mb-4 d-print-none">
                    <li class="nav-item">
                        <a class="nav-link active" href="<%= ctx %>/student-schedule">
                            <i class="bi bi-calendar3 me-2"></i>Εβδομαδιαίο Πρόγραμμα (View Personal Schedule)
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/my-progress">
                            <i class="bi bi-journal-check me-2"></i>Ύλη, Πρόοδος &amp; Εξετάσεις (View Syllabus &amp; Personal Progress)
                        </a>
                    </li>
                </ul>

                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                    <div>
                        <h4 class="fw-bold mb-1 text-ballet">Εβδομαδιαίο Ωρολόγιο Πρόγραμμα</h4>
                        <p class="small text-muted mb-0">Σταθερές ώρες μαθημάτων · Ακαδημαϊκό έτος 2026–2027</p>
                    </div>
                    <button type="button" id="printSchedule" class="d-print-none btn btn-outline-ballet rounded-pill px-3">
                        <i class="bi bi-printer me-2" aria-hidden="true"></i>Εκτύπωση
                    </button>
                </div>

                <% if (studentGroups.isEmpty()) { %>
                <!-- Καμία εγγραφή -->
                <div class="text-center p-4 border rounded-3">
                    <i class="bi bi-calendar2-x fs-2 text-ballet" aria-hidden="true"></i>
                    <h5 class="mt-3">Δεν είσαι εγγεγραμμένη σε κάποιο τμήμα</h5>
                    <p class="small text-muted mb-0">Για να εμφανιστεί το πρόγραμμά σου, επικοινώνησε με τη Γραμματεία.</p>
                </div>
                <% } else { %>

                <!-- Filters -->
                <div class="row g-3 align-items-end mb-4 d-print-none" id="scheduleFilters">
                    <div class="col-md-7">
                        <label class="form-label small fw-semibold text-muted" for="classSelect">Το τμήμα μου</label>
                        <select id="classSelect" class="form-select rounded-3">
                            <% for (CourseGroup g : studentGroups) { %>
                            <option value="<%= g.getGroupID() %>"><%= esc(g.getLevel()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-5">
                        <label class="form-label small fw-semibold text-muted" for="daySelect">Ημέρα</label>
                        <select id="daySelect" class="form-select rounded-3">
                            <option value="all">Όλες οι ημέρες</option>
                            <option value="1">Δευτέρα</option>
                            <option value="2">Τρίτη</option>
                            <option value="3">Τετάρτη</option>
                            <option value="4">Πέμπτη</option>
                            <option value="5">Παρασκευή</option>
                            <option value="6">Σάββατο</option>
                            <option value="0">Κυριακή</option>
                        </select>
                    </div>
                </div>

                <p class="small text-muted" id="scheduleCount" role="status" aria-live="polite"><%= weeklyLessons %> μαθήματα</p>

                <!-- Cards -->
                <div class="row g-3" id="scheduleWrapper">
                    <% for (ScheduledSession s : studentSessions) {
                        CourseGroup sg = s.getCourseGroup();
                        String levelText = (sg != null) ? esc(sg.getLevel()) : "";
                        String timeText = ((s.getStartTime() != null) ? s.getStartTime().format(timeFmt) : "--:--")
                                + " – " + ((s.getEndTime() != null) ? s.getEndTime().format(timeFmt) : "--:--");
                    %>
                    <article class="col-12 col-lg-4" data-day="<%= dayIndex(s.getDayOfWeek()) %>" data-class="<%= (sg != null) ? sg.getGroupID() : 0 %>">
                        <div class="card h-100 border rounded-4 shadow-sm">
                            <div class="card-header bg-light border-bottom p-3">
                                <h5 class="text-ballet fw-bold mb-0"><%= esc(s.getDayOfWeek()) %></h5>
                            </div>
                            <div class="card-body p-4">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="text-ballet fw-bold fs-5 mb-0"><i class="bi bi-clock me-2"></i><%= timeText %></span>
                                    <% if (s.isSubstitution()) { %>
                                    <span class="badge rounded-pill bg-warning-subtle text-warning-emphasis border border-warning-subtle px-2 py-1 small">
                                        <i class="bi bi-arrow-repeat me-1"></i>Αναπλήρωση
                                    </span>
                                    <% } else { %>
                                    <span class="badge rounded-pill bg-success-subtle text-success border border-success-subtle px-2 py-1 small">
                                        <i class="bi bi-check2 me-1"></i>Τακτικό
                                    </span>
                                    <% } %>
                                </div>
                                <h5 class="fw-bold mb-1">Classical Ballet Technique</h5>
                                <span class="badge bg-ballet mb-3" style="font-size: 0.75rem;"><%= levelText %></span>
                                <ul class="list-unstyled small text-muted mb-0">
                                    <li class="mb-1"><strong>Αίθουσα:</strong> <%= esc(s.getRoomName()) %></li>
                                    <li><strong>Διδάσκουσα:</strong> <%= (s.getTeacher() != null) ? esc(s.getTeacher().getFullName()) : "—" %></li>
                                </ul>
                            </div>
                        </div>
                    </article>
                    <% } %>
                </div>

                <!-- Empty State -->
                <div id="emptySchedule" class="text-center p-4 border rounded-3 d-none">
                    <i class="bi bi-calendar2-check fs-2 text-ballet" aria-hidden="true"></i>
                    <h5 class="mt-3">Δεν υπάρχει προγραμματισμένο μάθημα</h5>
                    <p class="small text-muted mb-3">Για την ημέρα που επέλεξες δεν εμφανίζονται μαθήματα του τμήματός σου.</p>
                    <button type="button" class="btn btn-outline-ballet rounded-pill" id="resetFilters">
                        Προβολή όλων των ημερών
                    </button>
                </div>

                <% } %>

                <div class="bg-light border rounded-3 p-3 mt-4">
                    <p class="small mb-0 text-muted">
                        <i class="bi bi-info-circle text-ballet me-2"></i>
                        Για αλλαγές στο πρόγραμμα ή αναπληρώσεις, ενημερώνεσαι από τη Γραμματεία.
                    </p>
                </div>
            </div>
        </div>
    </main>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        'use strict';

        document.getElementById('printSchedule').addEventListener('click', () => window.print());

        const daySelect = document.getElementById('daySelect');
        const classSelect = document.getElementById('classSelect');

        // Χωρίς εγγραφή δεν υπάρχουν φίλτρα ούτε κάρτες
        if (daySelect && classSelect) {
            const scheduleRows = [...document.querySelectorAll('#scheduleWrapper article')];

            function filterSchedule() {
                let count = 0;

                scheduleRows.forEach(row => {
                    const visible = row.dataset.class === classSelect.value &&
                        (daySelect.value === 'all' || row.dataset.day === daySelect.value);
                    row.classList.toggle('d-none', !visible);
                    if (visible) count++;
                });

                document.getElementById('scheduleWrapper').classList.toggle('d-none', count === 0);
                document.getElementById('emptySchedule').classList.toggle('d-none', count !== 0);
                document.getElementById('scheduleCount').textContent = count === 1 ? '1 μάθημα' : `${count} μαθήματα`;
            }

            daySelect.addEventListener('change', filterSchedule);
            classSelect.addEventListener('change', filterSchedule);

            document.getElementById('resetFilters').addEventListener('click', () => {
                daySelect.value = 'all';
                filterSchedule();
                daySelect.focus();
            });

            filterSchedule();
        }
    </script>
</body>

</html>
