<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Unhandled JSP exceptions are forwarded internally to this common error page. --%>
<%@ page import="balletnet.models.User, balletnet.models.Student, balletnet.models.CourseGroup, balletnet.models.Teacher, balletnet.models.StudentProgress, balletnet.models.SyllabusProgress, balletnet.models.ExamSession, balletnet.dao.StudentProgressViewDAO, java.time.Duration, java.time.LocalDate, java.time.LocalDateTime, java.time.format.DateTimeFormatter, java.util.List" %>
<%@ page errorPage="../error.jsp" %>

<%!
    private static final String[] GREEK_MONTHS = {
        "Ιανουαρίου", "Φεβρουαρίου", "Μαρτίου", "Απριλίου", "Μαΐου", "Ιουνίου",
        "Ιουλίου", "Αυγούστου", "Σεπτεμβρίου", "Οκτωβρίου", "Νοεμβρίου", "Δεκεμβρίου"
    };

    // Προστασία από HTML injection στα δεδομένα που έρχονται από τη βάση (π.χ. σχόλια διδάσκουσας)
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // π.χ. 18 Νοεμβρίου 2026
    private String greekDate(LocalDate d) {
        if (d == null) return "—";
        return d.getDayOfMonth() + " " + GREEK_MONTHS[d.getMonthValue() - 1] + " " + d.getYear();
    }

    private String attendanceColorClass(int rate) {
        if (rate <= 50) return "text-danger";
        if (rate <= 75) return "text-warning-emphasis";
        return "text-success";
    }

    // Χρώμα badge επάρκειας (ίδιος κανόνας με τη σελίδα της διδάσκουσας)
    private String readinessColor(String level) {
        if ("Αρχάρια".equals(level)) return "danger";
        if ("Υπό εξέλιξη".equals(level)) return "secondary";
        return "primary";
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

// ---- Η σελίδα ανοίγει ΜΟΝΟ μέσω του StudentOwnProgressServlet ----
if (request.getAttribute("progress_data") == null) {
    response.sendRedirect(request.getContextPath() + "/my-progress");
    return;
}

Student student = (Student) user;

List<CourseGroup> studentGroups = (List<CourseGroup>) request.getAttribute("studentGroups");
CourseGroup currentGroup = (CourseGroup) request.getAttribute("currentGroup");
SyllabusProgress latestSyllabus = (SyllabusProgress) request.getAttribute("latestSyllabusProgress");
List<StudentProgress> progressHistory = (List<StudentProgress>) request.getAttribute("studentProgressHistory");
StudentProgress latestProgress = (StudentProgress) request.getAttribute("latestStudentProgress");
Integer attendedSessions = (Integer) request.getAttribute("attendedSessions");
Integer totalSessions = (Integer) request.getAttribute("totalSessions");
List<StudentProgressViewDAO.AttendanceRecord> attendanceHistory =
        (List<StudentProgressViewDAO.AttendanceRecord>) request.getAttribute("attendanceHistory");
ExamSession upcomingExam = (ExamSession) request.getAttribute("upcomingExam");

if (studentGroups == null) studentGroups = new java.util.ArrayList<CourseGroup>();
if (progressHistory == null) progressHistory = new java.util.ArrayList<StudentProgress>();
if (attendanceHistory == null) attendanceHistory = new java.util.ArrayList<StudentProgressViewDAO.AttendanceRecord>();
if (attendedSessions == null) attendedSessions = 0;
if (totalSessions == null) totalSessions = 0;

String ctx = request.getContextPath();
String assets = ctx + "/BalletNet/WebContent";
DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

// ---- Παρουσίες ----
int attendancePct = (totalSessions > 0) ? (int) Math.round(attendedSessions * 100.0 / totalSessions) : 0;
String attendanceText = (totalSessions > 0)
        ? attendedSessions + " / " + totalSessions + " (" + attendancePct + "%)"
        : "— (0 συνεδρίες)";
String attendanceClass = (totalSessions > 0) ? attendanceColorClass(attendancePct) : "text-muted";

// ---- Πρόοδος ύλης ----
int pctBarre = (latestSyllabus != null) ? latestSyllabus.getBarrePercentage() : 0;
int pctCentre = (latestSyllabus != null) ? latestSyllabus.getCentrePercentage() : 0;
int pctAllegro = (latestSyllabus != null) ? latestSyllabus.getAllegroPercentage() : 0;
int pctPointe = (latestSyllabus != null) ? latestSyllabus.getPointePercentage() : 0;
int pctTotal = (latestSyllabus != null) ? (int) Math.round(latestSyllabus.getCompletionPercentage()) : 0;
String syllabusSubtitle = (currentGroup != null ? esc(currentGroup.getLevel()) : "")
        + ((latestSyllabus != null && latestSyllabus.getLoggedAt() != null)
            ? " · Τελευταία ενημέρωση: " + greekDate(latestSyllabus.getLoggedAt().toLocalDate())
            : " · Δεν έχει καταγραφεί ακόμη πρόοδος ύλης");

// ---- Εξέταση / αντίστροφη μέτρηση ----
boolean examReady = (latestProgress != null && latestProgress.isExamReady());
boolean showCountdown = (examReady && upcomingExam != null);
long remainingSeconds = 0;
int countdownPct = 0;
String countdownRange = "";
if (showCountdown) {
    LocalDateTime target = (upcomingExam.getStartTime() != null)
            ? upcomingExam.getExamDate().atTime(upcomingExam.getStartTime())
            : upcomingExam.getExamDate().atStartOfDay();
    LocalDateTime now = LocalDateTime.now();
    remainingSeconds = Math.max(0, Duration.between(now, target).getSeconds());

    // Πρόοδος: από την ημέρα που κρίθηκε "έτοιμη" μέχρι την ημέρα της εξέτασης
    LocalDateTime readySince = (latestProgress.getEvaluatedAt() != null) ? latestProgress.getEvaluatedAt() : now;
    long totalWindow = Duration.between(readySince, target).getSeconds();
    if (totalWindow > 0) {
        countdownPct = (int) Math.round((totalWindow - remainingSeconds) * 100.0 / totalWindow);
        countdownPct = Math.max(0, Math.min(100, countdownPct));
    } else {
        countdownPct = 100;
    }
    countdownRange = greekDate(readySince.toLocalDate()) + " &rarr; " + greekDate(upcomingExam.getExamDate());
}
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>View Student Progress - Ballet Net</title>

    <link rel="icon" type="image/png" href="<%= assets %>/photos/BalletArts.png">

    <!-- Bootstrap 5.3 CSS & Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@500;600;700&family=Montserrat:wght@400;500;600&family=Playfair+Display:ital,wght@0,600;0,700;1,600&display=swap" rel="stylesheet">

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
                Για αλλαγή των στοιχείων ή των τμημάτων σου, επικοινώνησε με τη Γραμματεία.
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
                                <span class="stat-chip"><i class="bi bi-mortarboard me-1 text-ballet"></i>Ενεργά Τμήματα: <strong><%= studentGroups.size() %></strong></span>
                                <% if (currentGroup != null) { %>
                                <span class="stat-chip"><i class="bi bi-check2-circle me-1 text-ballet"></i>Παρουσίες τμήματος: <strong class="<%= attendanceClass %>"><%= totalSessions > 0 ? attendedSessions + "/" + totalSessions + " (" + attendancePct + "%)" : "—" %></strong></span>
                                <% } %>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card-body p-4 p-md-5">

                <!-- Navigation Tabs ανάμεσα σε Πρόγραμμα και Ύλη -->
                <ul class="nav nav-pills pill-tabs gap-2 mb-4 d-print-none">
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/student-schedule">
                            <i class="bi bi-calendar3 me-2"></i>Εβδομαδιαίο Πρόγραμμα (View Personal Schedule)
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="<%= ctx %>/my-progress">
                            <i class="bi bi-journal-check me-2"></i>Ύλη, Πρόοδος &amp; Εξετάσεις (View Syllabus &amp; Personal Progress)
                        </a>
                    </li>
                </ul>

                <% if (currentGroup == null) { %>
                <!-- Καμία εγγραφή -->
                <div class="text-center p-4 border rounded-3">
                    <i class="bi bi-journal-x fs-2 text-ballet" aria-hidden="true"></i>
                    <h5 class="mt-3">Δεν είσαι εγγεγραμμένη σε κάποιο τμήμα</h5>
                    <p class="small text-muted mb-0">Για να εμφανιστεί η πρόοδός σου, επικοινώνησε με τη Γραμματεία.</p>
                </div>
                <% } else { %>

                <!-- Επιλογέας Ενεργού Τμήματος (M:N CourseGroup Selector) -->
                <div class="bg-light border rounded-3 p-3 mb-4 d-print-none">
                    <div class="row align-items-center g-2">
                        <div class="col-md-5">
                            <label for="progressGroupSelect" class="form-label fw-bold text-ballet mb-0">
                                <i class="bi bi-mortarboard me-1"></i>Επιλογή Τμήματος Φοίτησης:
                            </label>
                            <span class="d-block small text-muted">Προβολή ύλης, παρουσιών, αξιολόγησης και εξετάσεων ανά τμήμα</span>
                        </div>
                        <div class="col-md-7">
                            <select id="progressGroupSelect" class="form-select rounded-3 fw-semibold">
                                <% for (CourseGroup g : studentGroups) { %>
                                <option value="<%= g.getGroupID() %>"<%= (g.getGroupID() == currentGroup.getGroupID()) ? " selected" : "" %>><%= esc(g.getLevel()) %></option>
                                <% } %>
                            </select>
                        </div>
                    </div>
                </div>

                <!-- Syllabus Progress Section -->
                <section class="mb-5">
                    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
                        <div>
                            <h4 class="fw-bold mb-1 text-ballet">Πρόοδος Ύλης Τμήματος</h4>
                            <p class="text-muted small mb-0"><%= syllabusSubtitle %></p>
                        </div>
                        <span class="badge bg-light text-dark border px-3 py-2 rounded-pill fs-6 shadow-sm">
                            Συνολική κάλυψη: <strong class="text-ballet ms-1"><%= pctTotal %>%</strong>
                        </span>
                    </div>

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <div class="border rounded-3 p-3 h-100 bg-white">
                                <div class="d-flex justify-content-between gap-2 mb-1">
                                    <span class="fw-bold">1. Barre Work</span>
                                    <span class="text-ballet fw-bold"><%= pctBarre %>%</span>
                                </div>
                                <p class="small text-muted mb-2">Pliés, Battements</p>
                                <div class="progress" style="height: 8px;">
                                    <div class="progress-bar bg-ballet" style="width: <%= pctBarre %>%"></div>
                                </div>
                            </div>
                        </div>

                        <div class="col-12 col-md-6">
                            <div class="border rounded-3 p-3 h-100 bg-white">
                                <div class="d-flex justify-content-between gap-2 mb-1">
                                    <span class="fw-bold">2. Port de Bras &amp; Centre</span>
                                    <span class="text-ballet fw-bold"><%= pctCentre %>%</span>
                                </div>
                                <p class="small text-muted mb-2">Port de Bras, κέντρο &amp; ισορροπίες</p>
                                <div class="progress" style="height: 8px;">
                                    <div class="progress-bar bg-ballet" style="width: <%= pctCentre %>%"></div>
                                </div>
                            </div>
                        </div>

                        <div class="col-12 col-md-6">
                            <div class="border rounded-3 p-3 h-100 bg-white">
                                <div class="d-flex justify-content-between gap-2 mb-1">
                                    <span class="fw-bold">3. Allegro &amp; Pirouettes</span>
                                    <span class="text-ballet fw-bold"><%= pctAllegro %>%</span>
                                </div>
                                <p class="small text-muted mb-2">Άλματα, στροφές &amp; enchaînements</p>
                                <div class="progress" style="height: 8px;">
                                    <div class="progress-bar bg-ballet" style="width: <%= pctAllegro %>%"></div>
                                </div>
                            </div>
                        </div>

                        <div class="col-12 col-md-6">
                            <div class="border rounded-3 p-3 h-100 bg-white">
                                <div class="d-flex justify-content-between gap-2 mb-1">
                                    <span class="fw-bold">4. Pointe Work</span>
                                    <span class="text-ballet fw-bold"><%= pctPointe %>%</span>
                                </div>
                                <p class="small text-muted mb-2">Εισαγωγή στις πουέντ</p>
                                <div class="progress" style="height: 8px;">
                                    <div class="progress-bar bg-ballet" style="width: <%= pctPointe %>%"></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- Personal Progress Section -->
                <section class="mb-5">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                        <h4 class="fw-bold mb-0 text-ballet">Η Προσωπική μου Πρόοδος</h4>
                        <div class="d-flex flex-wrap gap-2 d-print-none">
                            <button type="button" class="btn btn-sm btn-outline-ballet rounded-pill px-3" data-bs-toggle="modal" data-bs-target="#evaluationHistoryModal">
                                <i class="bi bi-clock-history me-1"></i>Ιστορικό Αξιολογήσεων
                            </button>
                            <button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-3" data-bs-toggle="modal" data-bs-target="#attendanceHistoryModal">
                                <i class="bi bi-calendar2-week me-1"></i>Αναλυτικό Ιστορικό Παρουσιών
                            </button>
                        </div>
                    </div>

                    <div class="bg-light border rounded-3 p-4">
                        <% if (latestProgress == null) { %>
                        <p class="mb-0 text-muted">
                            <i class="bi bi-info-circle text-ballet me-2"></i>Δεν έχει καταγραφεί ακόμη αξιολόγηση από τη διδάσκουσα για αυτό το τμήμα.
                        </p>
                        <% } else {
                            String rc = readinessColor(latestProgress.getReadinessLevel());
                        %>
                        <div class="row g-3">
                            <div class="col-sm-6 col-md-3">
                                <span class="text-muted small d-block">Τεχνική επάρκεια</span>
                                <span class="badge rounded-pill bg-<%= rc %>-subtle text-<%= rc %> border border-<%= rc %>-subtle px-3 py-2 mt-1"><%= esc(latestProgress.getReadinessLevel()) %></span>
                            </div>
                            <div class="col-sm-6 col-md-3">
                                <span class="text-muted small d-block">Παρουσίες Τμήματος</span>
                                <strong class="fs-5 <%= attendanceClass %>"><%= attendanceText %></strong>
                            </div>
                            <div class="col-sm-6 col-md-3">
                                <span class="text-muted small d-block">Διδάσκουσα</span>
                                <span class="fw-semibold"><%= (latestProgress.getTeacher() != null) ? esc(latestProgress.getTeacher().getFullName()) : "—" %></span>
                            </div>
                            <div class="col-sm-6 col-md-3">
                                <span class="text-muted small d-block">Ημερομηνία αξιολόγησης</span>
                                <span class="text-muted"><%= (latestProgress.getEvaluatedAt() != null) ? greekDate(latestProgress.getEvaluatedAt().toLocalDate()) : "—" %></span>
                            </div>
                            <div class="col-12 mt-3 pt-3 border-top">
                                <span class="text-muted small d-block mb-1">Σχόλιο καθοδήγησης διδάσκουσας:</span>
                                <% String lc = latestProgress.getPersonalComments(); %>
                                <p class="mb-0 fw-semibold text-dark"><%= (lc != null && !lc.trim().isEmpty()) ? "«" + esc(lc) + "»" : "—" %></p>
                            </div>
                        </div>
                        <% } %>
                    </div>
                </section>

                <!-- Upcoming Exams & Status Section («extend») -->
                <section>
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h4 class="fw-bold mb-0 text-ballet">Επερχόμενες Εξετάσεις &amp; Κατάσταση (View Upcoming Exams &amp; Status)</h4>
                    </div>

                    <div id="examStatus" aria-live="polite">
                        <% if (!examReady) { %>
                        <!-- Pending state (isExamReady == false) -->
                        <div class="bg-light border rounded-3 p-4">
                            <h5 class="fw-bold mb-1">Σε εκπαιδευτική προετοιμασία</h5>
                            <p class="text-muted small mb-0">
                                Οι πληροφορίες για την επόμενη εξεταστική περίοδο του επιλεγμένου τμήματος θα ενεργοποιηθούν κατόπιν ολοκλήρωσης της αξιολόγησης ετοιμότητας από τη διδάσκουσα.
                            </p>
                        </div>
                        <% } else if (upcomingExam == null) { %>
                        <!-- Έτοιμη, αλλά δεν υπάρχει ακόμη προγραμματισμένη εξέταση -->
                        <div class="exam-alert-card border rounded-3 p-4">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span class="badge bg-ballet px-3 py-2 rounded-pill">Exam Ready</span>
                            </div>
                            <h5 class="fw-bold mb-1">Έχεις κριθεί έτοιμη για εξέταση</h5>
                            <p class="text-muted small mb-0">
                                Δεν έχει προγραμματιστεί ακόμη εξεταστική ημερομηνία για το τμήμα σου. Η Γραμματεία θα σε ενημερώσει μόλις οριστεί.
                            </p>
                        </div>
                        <% } else { %>
                        <!-- Ready state με Countdown Widget (isExamReady == true) -->
                        <div class="exam-alert-card border rounded-3 p-4">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span class="badge bg-ballet px-3 py-2 rounded-pill">Exam Ready</span>
                                <span class="text-muted small fw-semibold">Κωδ. Εξέτασης: <strong>#EX-<%= upcomingExam.getExamID() %></strong></span>
                            </div>

                            <!-- Live Digital Countdown Widget -->
                            <div class="exam-countdown-card mb-4">
                                <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                                    <div>
                                        <div class="d-flex align-items-center gap-2 mb-1">
                                            <span style="font-size: 1.3rem;">📚</span>
                                            <h5 class="fw-bold mb-0 text-dark">
                                                Εξέταση <%= esc(upcomingExam.getExamBody()) %> — Αντίστροφη Μέτρηση
                                            </h5>
                                        </div>
                                        <div class="countdown-date-range">
                                            <%= countdownRange %>
                                        </div>
                                    </div>
                                    <span class="countdown-pct-badge"><%= countdownPct %>%</span>
                                </div>

                                <!-- Timer Digits -->
                                <div class="countdown-digits-row">
                                    <div class="countdown-unit">
                                        <span class="countdown-num" id="sCdDays">00</span>
                                        <span class="countdown-lbl">D</span>
                                    </div>
                                    <span class="countdown-sep">:</span>
                                    <div class="countdown-unit">
                                        <span class="countdown-num" id="sCdHours">00</span>
                                        <span class="countdown-lbl">HR</span>
                                    </div>
                                    <span class="countdown-sep">:</span>
                                    <div class="countdown-unit">
                                        <span class="countdown-num" id="sCdMinutes">00</span>
                                        <span class="countdown-lbl">MIN</span>
                                    </div>
                                    <span class="countdown-sep">:</span>
                                    <div class="countdown-unit">
                                        <span class="countdown-num" id="sCdSeconds">00</span>
                                        <span class="countdown-lbl">S</span>
                                    </div>
                                </div>

                                <!-- Segmented Tick Bar -->
                                <div class="countdown-ticks" id="studentTicksContainer" aria-label="Πρόοδος προετοιμασίας εξεταστικής περιόδου"></div>
                            </div>

                            <h4 class="fw-bold mb-1">Εξέταση <%= esc(upcomingExam.getExamBody()) %></h4>
                            <p class="text-muted small mb-3">Συγχαρητήρια! Έχεις κριθεί έτοιμη να συμμετάσχεις στην εξεταστική περίοδο.</p>

                            <div class="row g-2 mb-3 small">
                                <div class="col-sm-6"><strong>Ημερομηνία &amp; Ώρα:</strong>
                                    <%= greekDate(upcomingExam.getExamDate()) %><%
                                    if (upcomingExam.getStartTime() != null) { %> (<%= upcomingExam.getStartTime().format(timeFmt) %><%
                                        if (upcomingExam.getEndTime() != null) { %> – <%= upcomingExam.getEndTime().format(timeFmt) %><% } %>)<% } %>
                                </div>
                                <div class="col-sm-6"><strong>Επίπεδο:</strong> <%= esc(currentGroup.getLevel()) %></div>
                                <div class="col-sm-6"><strong>Αίθουσα:</strong> <%= esc(upcomingExam.getRoomName()) %></div>
                                <div class="col-sm-6"><strong>Κωδικός Μαθήτριας:</strong> <%= esc(student.getFormattedStudentCode()) %></div>
                                <div class="col-sm-6"><strong>Κατάσταση:</strong> <%= esc(upcomingExam.getStatus()) %></div>
                            </div>

                            <div class="p-2 bg-white rounded-2 border small text-muted">
                                <i class="bi bi-info-circle me-1 text-ballet"></i>
                                <strong>Οδηγίες:</strong> Προσέλευση 30' νωρίτερα με επίσημο ballet uniform και μαλλιά σε αυστηρό κότσο.
                            </div>
                        </div>
                        <% } %>
                    </div>
                </section>

                <% } %>
            </div>
        </div>
    </main>

    <!-- Modal 1: Ιστορικό Αξιολογήσεων (evaluationHistory) -->
    <div class="modal fade" id="evaluationHistoryModal" tabindex="-1" aria-labelledby="evaluationHistoryModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header bg-light">
                    <h5 class="modal-title fw-bold text-ballet" id="evaluationHistoryModalLabel">
                        <i class="bi bi-clock-history me-2"></i>Διαχρονικό Ιστορικό Αξιολογήσεων
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <p class="small text-muted mb-3">Τμήμα: <%= (currentGroup != null) ? esc(currentGroup.getLevel()) : "—" %> · Ταξινόμηση: Πιο πρόσφατη πρώτα</p>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle small mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Ημερομηνία</th>
                                    <th>Διδάσκουσα</th>
                                    <th>Επίπεδο Επάρκειας</th>
                                    <th>Παρατηρήσεις Τεχνικής</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (progressHistory.isEmpty()) { %>
                                <tr>
                                    <td colspan="4" class="text-center text-muted py-3">Δεν έχουν καταγραφεί ακόμη αξιολογήσεις.</td>
                                </tr>
                                <% } else {
                                    for (StudentProgress sp : progressHistory) {
                                        String rc2 = readinessColor(sp.getReadinessLevel()); %>
                                <tr>
                                    <td class="fw-semibold text-nowrap"><%= (sp.getEvaluatedAt() != null) ? greekDate(sp.getEvaluatedAt().toLocalDate()) : "—" %></td>
                                    <td><%= (sp.getTeacher() != null) ? esc(sp.getTeacher().getFullName()) : "—" %></td>
                                    <td><span class="badge rounded-pill bg-<%= rc2 %>-subtle text-<%= rc2 %> border border-<%= rc2 %>-subtle"><%= esc(sp.getReadinessLevel()) %></span></td>
                                    <td><%= esc(sp.getPersonalComments()) %></td>
                                </tr>
                                <%  }
                                } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal 2: Αναλυτικό Ιστορικό Παρουσιών (attendanceHistory) -->
    <div class="modal fade" id="attendanceHistoryModal" tabindex="-1" aria-labelledby="attendanceHistoryModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header bg-light">
                    <h5 class="modal-title fw-bold text-ballet" id="attendanceHistoryModalLabel">
                        <i class="bi bi-calendar2-week me-2"></i>Αναλυτικό Ημερολόγιο Παρουσιών
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <p class="small text-muted mb-3">Τμήμα: <%= (currentGroup != null) ? esc(currentGroup.getLevel()) : "—" %> · Συνεδρίες από την ημερομηνία εγγραφής</p>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle small mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Ημερομηνία Συνεδρίας</th>
                                    <th>Τύπος Μαθήματος</th>
                                    <th>Κατάσταση Παρουσίας</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (attendanceHistory.isEmpty()) { %>
                                <tr>
                                    <td colspan="3" class="text-center text-muted py-3">Δεν έχουν καταγραφεί ακόμη πραγματοποιηθείσες συνεδρίες μετά την ημερομηνία εγγραφής.</td>
                                </tr>
                                <% } else {
                                    for (StudentProgressViewDAO.AttendanceRecord ar : attendanceHistory) { %>
                                <tr>
                                    <td class="fw-semibold"><%= greekDate(ar.getSessionDate()) %></td>
                                    <td>
                                        <% if (ar.isSubstitution()) { %>
                                        <span class="badge rounded-pill bg-warning-subtle text-warning-emphasis border border-warning-subtle">Αναπλήρωση</span>
                                        <% } else { %>
                                        <span class="badge rounded-pill bg-light text-dark border">Τακτικό</span>
                                        <% } %>
                                    </td>
                                    <td>
                                        <% if (ar.isPresent()) { %>
                                        <span class="text-success fw-semibold"><i class="bi bi-check-circle-fill me-1"></i>Παρούσα</span>
                                        <% } else { %>
                                        <span class="text-danger fw-semibold"><i class="bi bi-x-circle-fill me-1"></i>Απούσα</span>
                                        <% } %>
                                    </td>
                                </tr>
                                <%  }
                                } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        'use strict';

        // Αλλαγή τμήματος: ξαναφορτώνει τη σελίδα μέσω του servlet με το νέο groupID
        const groupSelect = document.getElementById('progressGroupSelect');
        if (groupSelect) {
            groupSelect.addEventListener('change', () => {
                window.location.href = '<%= ctx %>/my-progress?groupID=' + encodeURIComponent(groupSelect.value);
            });
        }

        <% if (showCountdown) { %>
        // Countdown Timer: τα δευτερόλεπτα που απομένουν υπολογίζονται από τον server
        const TOTAL_TICKS = 44;
        let remainingSeconds = <%= remainingSeconds %>;

        function renderStudentTicks(percent) {
            const container = document.getElementById('studentTicksContainer');
            if (!container) return;
            container.innerHTML = '';
            const filledCount = Math.round((percent / 100) * TOTAL_TICKS);
            for (let i = 0; i < TOTAL_TICKS; i++) {
                const tick = document.createElement('div');
                tick.className = 'countdown-tick' + (i < filledCount ? ' filled' : '');
                container.appendChild(tick);
            }
        }

        function renderStudentTimer() {
            const d = Math.floor(remainingSeconds / 86400);
            const h = Math.floor((remainingSeconds % 86400) / 3600);
            const m = Math.floor((remainingSeconds % 3600) / 60);
            const s = remainingSeconds % 60;

            document.getElementById('sCdDays').innerText = String(d).padStart(2, '0');
            document.getElementById('sCdHours').innerText = String(h).padStart(2, '0');
            document.getElementById('sCdMinutes').innerText = String(m).padStart(2, '0');
            document.getElementById('sCdSeconds').innerText = String(s).padStart(2, '0');
        }

        function updateStudentTimer() {
            if (remainingSeconds > 0) remainingSeconds--;
            renderStudentTimer();
        }

        renderStudentTicks(<%= countdownPct %>);
        renderStudentTimer();
        setInterval(updateStudentTimer, 1000);
        <% } %>
    </script>
</body>

</html>
