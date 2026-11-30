<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Unhandled JSP exceptions are forwarded internally to this common error page. --%>
<%@ page import="balletnet.models.User, balletnet.models.Teacher, balletnet.models.Student, java.time.LocalDateTime, balletnet.models.StudentProgress, balletnet.models.CourseGroup, java.util.List, java.util.Set, java.util.Map" %>
<%@ page errorPage="../error.jsp" %>

<%
if (session.getAttribute("user") == null) {
	request.setAttribute("message", "login_required");
%>
	<jsp:forward page="../login_form.jsp"/>
<%
	return;
}

User user = (User) session.getAttribute("user");
if (!(user instanceof Teacher)) {
    request.setAttribute("message", "forbidden_role");
%>
	<jsp:forward page="../login_form.jsp"/>
<%
}

Teacher teacher = (Teacher) user;

if (request.getAttribute("student_data") == null) {
	response.sendRedirect(request.getContextPath() + "/student-progress");
	return;
}

CourseGroup currentGroup = (CourseGroup) request.getAttribute("currentGroup");
List<CourseGroup> groups = (List<CourseGroup>) request.getAttribute("teacherGroups");
Integer totalStudents = (Integer) request.getAttribute("totalStudents");
Integer groupStudentsCount = (Integer) request.getAttribute("groupStudentsCount");
Set<String> roomsSet = (Set<String>) request.getAttribute("rooms");
Integer teacherGroupsSize = (groups != null) ? groups.size() : 0;

//Current Student View
Integer currentStudentID;
try {
    currentStudentID = Integer.parseInt(request.getParameter("studentID"));
} catch (Exception e) {
    currentStudentID = null;
}

Integer totalStudentsReady = (Integer) request.getAttribute("totalStudentsReady");
Map<Integer, List<StudentProgress>> studentsHistoryProgress = (Map<Integer, List<StudentProgress>>) request.getAttribute("studentsHistoryProgress");
Map<Integer, StudentProgress> studentsLatestProgress = (Map<Integer, StudentProgress>) request.getAttribute("studentsLatestProgress");

Map<Integer, List<Integer>> attendedAndTotalSessions = (Map<Integer, List<Integer>>) request.getAttribute("attendedAndTotalSessions");

String roomsFormatted = "Χωρίς ανάθεση αίθουσας";
if (roomsSet != null && !roomsSet.isEmpty()) {
    List<String> formattedList = new java.util.ArrayList<String>();
    for (String r : roomsSet) {
        int parenIdx = r.indexOf(" (");
        if (parenIdx != -1) {
            formattedList.add("<strong>" + r.substring(0, parenIdx) + "</strong>" + r.substring(parenIdx));
        } else {
            formattedList.add("<strong>" + r + "</strong>");
        }
    }
    roomsFormatted = String.join(", ", formattedList);
}
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <%@ include file="../includes/header.jsp" %>
    <title>Update Student Progress - Ballet Net</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/BalletNet/WebContent/css/teacher.css">
</head>

<body>

    <%@ include file="../includes/teacher_details.jsp" %>
            <%
            if (teacherGroupsSize == 0) {
            %>
                <%@ include file="../includes/teacher_no_classes.jsp" %>

            <% } else { %>
            <div class="card-body p-4 p-md-5">

                <!-- Tabs ανάμεσα στις δύο σελίδες της Δασκάλας -->
                <ul class="nav nav-pills pill-tabs gap-2 mb-4" id="teacherNav">
                    <li class="nav-item">
                        <a class="nav-link" href="<%=request.getContextPath()%>/class-progress">
                            <i class="bi bi-journal-check me-2"></i>Πρόοδος ύλης τμήματος (Update Class Progress)
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="<%=request.getContextPath()%>/student-progress">
                            <i class="bi bi-people-fill me-2"></i>Αξιολόγηση μαθητριών (Update Personal Student Progress)
                        </a>
                    </li>
                </ul>

                <!-- ΠΕΡΙΕΧΟΜΕΝΟ: UPDATE PERSONAL STUDENT PROGRESS -->

                <!-- ΕΠΙΠΕΔΟ 1: ΛΙΣΤΑ ΜΑΘΗΤΡΙΩΝ ΤΜΗΜΑΤΟΣ (currentStudentID == null)    -->
                <%
                if (currentStudentID == null) {
                %>
                <div id="studentsListView">
                    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
                        <div>
                            <h4 class="fw-bold mb-1 text-ballet">Αξιολόγηση μαθητριών & ετοιμότητα εξετάσεων</h4>
                            <p class="text-muted small mb-0">Επιλέξτε μαθήτρια για αναλυτική αξιολόγηση και προβολή ιστορικού προόδου.</p>
                        </div>
                        <span class="badge bg-light text-dark border px-3 py-2 rounded-pill shadow-sm">
                            <i class="bi bi-patch-check text-success me-1"></i>
                            <strong id="readyCount"><%= totalStudentsReady %></strong> / <%= groupStudentsCount %> έτοιμες
                        </span>
                    </div>

                    <%
                    List<Student> groupStudents = (currentGroup != null) ? currentGroup.getStudents() : null;
                    if (groupStudents == null || groupStudents.isEmpty()) {
                    %>
                    <div class="alert alert-light border d-flex align-items-center rounded-3 py-3 px-4 mt-3 mb-0 shadow-sm" role="alert">
                        <i class="bi bi-info-circle-fill text-ballet me-3 fs-5"></i>
                        <span class="text-muted fw-medium">Δεν υπάρχουν εγγεγραμμένοι μαθητές στο συγκεκριμένο τμήμα.</span>
                    </div>
                    <%
                    } else {
                    %>
                    <div class="table-responsive border rounded-3">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th class="ps-3">Μαθήτρια</th>
                                    <th>Παρουσίες</th>
                                    <th class="text-center">Τεχνική επάρκεια</th>
                                    <th class="text-center">Ετοιμότητα εξετάσεων</th>
                                    <th class="text-center">Ενέργεια</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                                int counter = 0;
                                for (Student st : groupStudents) {
                                    counter++;
                                    int rawStudentID = st.getStudentID();
                                    StudentProgress stProgress = (studentsLatestProgress != null) ? studentsLatestProgress.get(rawStudentID) : null;

                                    String studentID = st.getFormattedStudentCode();
                                    String fullName = st.getFullName();
                                    String initials = st.getInitials();

                                    List<Integer> data = (attendedAndTotalSessions != null) ? attendedAndTotalSessions.get(rawStudentID) : null;
                                    int attended = (data != null && data.size() > 0 && data.get(0) != null) ? data.get(0) : 0;
                                    int total = (data != null && data.size() > 1 && data.get(1) != null) ? data.get(1) : 0;

                                    boolean hasSessions = (total > 0);
                                    int attendanceRate = hasSessions ? (int) Math.round((attended * 100.0) / total) : 0;

                                    String bg = "bg-success";
                                    String textColor = "text-success";
                                    if (attendanceRate <= 50) {
                                        bg = "bg-danger";
                                        textColor = "text-danger";
                                    } else if (attendanceRate <= 75) {
                                        bg = "bg-warning";
                                        textColor = "text-warning-emphasis";
                                    }

                                    String readinessLevel = (stProgress != null) ? stProgress.getReadinessLevel() : null;
                                    boolean isAssessed = (readinessLevel != null && !readinessLevel.isEmpty());
                                    String badgeColor = "primary";
                                    if ("Αρχάρια".equals(readinessLevel)) {
                                        badgeColor = "danger";
                                    } else if ("Υπό εξέλιξη".equals(readinessLevel)) {
                                        badgeColor = "secondary";
                                    }

                                    boolean isExamReady = (stProgress != null) && stProgress.isExamReady();
                                    String textOutput = isExamReady ? "Exam Ready" : "Pending Review";
                                    String textClass = isExamReady ? "bg-success-subtle text-success border border-success-subtle" : 
                                                                    "bg-secondary-subtle text-secondary border border-secondary-subtle";
                                    String textEmoji = isExamReady ? "bi-check-circle-fill me-1" : "bi-hourglass-split me-1";
                                %>
                                    <tr>
                                        <td class="ps-3">
                                            <div class="d-flex align-items-center gap-3">
                                                <div class="student-avatar rounded-circle d-flex align-items-center justify-content-center fw-bold"><%= initials %></div>
                                                <div>
                                                    <div class="fw-bold"><%= fullName %></div>
                                                    <span class="text-muted small">ID: <%= studentID %></span>
                                                </div>
                                            </div>
                                        </td>
                                        <td>
                                        <% if (hasSessions) { %>
                                            <div class="d-flex align-items-center gap-2">
                                                <div class="progress attendance-bar">
                                                    <div class="progress-bar <%= bg %>" <%= "style=\"width: " + attendanceRate + "%;\"" %>></div>
                                                </div>
                                                <span class="small fw-semibold <%= textColor %>"><%= attended %>/<%= total %> (<%= attendanceRate %>%)</span>
                                            </div>
                                        <% } else { %>
                                            <span class="text-center text-muted">—</span>
                                        <% } %>
                                        </td>
                                        <td class="text-center">
                                            <% if (isAssessed) { %>
                                                <span id="badgeLevel_<%= studentID %>" class="badge rounded-pill bg-<%= badgeColor %>-subtle text-<%= badgeColor %> border border-<%= badgeColor %>-subtle px-3 py-2"><%= readinessLevel %></span>
                                            <% } else { %>
                                                <span id="badgeLevel_<%= studentID %>" class="text-muted">—</span>
                                            <% } %>
                                        </td>
                                        <td class="student-ready-cell text-center">
                                            <span class="badge rounded-pill <%= textClass %> px-3 py-2">
                                                <i class="bi <%= textEmoji %>"></i><%= textOutput %>
                                            </span>
                                        </td>
                                        <td class="text-center">
                                            <a href="<%=request.getContextPath()%>/student-progress?groupID=<%= currentGroup.getGroupID() %>&studentID=<%= rawStudentID %>" 
                                            class="btn btn-outline-ballet btn-sm rounded-pill px-3 fw-semibold">
                                                <i class="bi bi-pencil-square me-1"></i> Αξιολόγηση
                                            </a>
                                        </td>
                                    </tr>
                                <%
                                }
                                %>
                            </tbody>
                        </table>
                    </div>
                    <%
                    }
                    %>
                    <% String success = request.getParameter("success");
                    if (success != null) { %>
                        <div id="alertTab2" class="alert alert-success d-flex align-items-center rounded-3 py-2 px-3 mt-4 mb-0 border-0 shadow-sm" role="alert">
                            <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                            <span>
                                Η ατομική αξιολόγηση και η λίστα ετοιμότητας εξετάσεων ενημερώθηκαν!
                            </span>
                        </div>
                    <% } %>
                </div>
                <!-- ΕΠΙΠΕΔΟ 2: ΚΑΡΤΕΛΑ & ΙΣΤΟΡΙΚΟ ΜΑΘΗΤΡΙΑΣ (currentStudentID != null) -->
                <% 
                } else {
                    boolean found = false;
                    for (Student st: currentGroup.getStudents()) {
                        if (st.getStudentID() == currentStudentID) {
                            found = true;
                            StudentProgress stProgress = (studentsLatestProgress != null) ? studentsLatestProgress.get(currentStudentID) : null;

                            String studentID = st.getFormattedStudentCode();
                            String fullName = st.getFullName();
                            String initials = st.getInitials();

                            List<Integer> data = (attendedAndTotalSessions != null) ? attendedAndTotalSessions.get(currentStudentID) : null;
                            int attended = (data != null && data.size() > 0 && data.get(0) != null) ? data.get(0) : 0;
                            int total = (data != null && data.size() > 1 && data.get(1) != null) ? data.get(1) : 0;

                            boolean hasSessions = (total > 0);
                            int attendanceRate = hasSessions ? (int) Math.round((attended * 100.0) / total) : 0;
                            
                            String textColor = "text-success";
                            if (attendanceRate <= 50) {
                                textColor = "text-danger";
                            } else if (attendanceRate <= 75) {
                                textColor = "text-warning-emphasis";
                            }

                            boolean isExamReady = (stProgress != null) && stProgress.isExamReady();
                                    String textOutput = isExamReady ? "Exam Ready" : "Pending Review";
                                    String textClass = isExamReady ? "bg-success-subtle text-success border border-success-subtle" : 
                                                                    "bg-secondary-subtle text-secondary border border-secondary-subtle";
                                    String textEmoji = isExamReady ? "bi-check-circle-fill me-1" : "bi-hourglass-split me-1";
                            %>
                            <div id="studentDetailView">
                                <!-- Επικεφαλίδα με κουμπί Back -->
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 pb-3 mb-4 border-bottom">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold shadow-sm" id="detailStudentInitials" style="width: 52px; height: 52px; font-size: 1.2rem;">
                                            <%= initials %>
                                        </div>
                                        <div>
                                            <div class="d-flex align-items-center gap-2">
                                                <h4 class="fw-bold mb-0 text-ballet" id="detailStudentName"><%= fullName %></h4>
                                                <span class="badge bg-light text-dark border rounded-pill" id="detailStudentCode"><%= studentID %></span>
                                            </div>
                                            <span class="text-muted small">
                                                <i class="bi bi-calendar-check me-1 text-ballet"></i>Παρουσίες (από ημ/νία εγγραφής): 
                                                <% if (hasSessions) { %>
                                                    <strong id="detailStudentAttendance" class="<%= textColor %>"><%= attended %> από <%= total %> μαθήματα (<%= attendanceRate %>%)</strong>
                                                <% } else { %>
                                                    <strong id="detailStudentAttendance" class="text-muted">Δεν υπάρχουν καταγεγραμμένα μαθήματα</strong>
                                                <% } %>
                                            </span>
                                        </div>
                                    </div>
                                    <a href="<%=request.getContextPath()%>/student-progress?groupID=<%= currentGroup.getGroupID() %>" 
                                                class="btn btn-outline-secondary rounded-pill px-3 fw-semibold">
                                                <i class="bi bi-arrow-left me-1"></i> Επιστροφή στη λίστα μαθητριών
                                    </a>
                                </div>
                            </div>

                            <!-- Φόρμα Καταχώρισης Αξιολόγησης -->
                            <form id="studentEvaluationForm" class="mb-5">
                                <div class="row g-4 mb-3">
                                    <div class="col-md-6">
                                        <label for="detailStudentLevelSelect" class="form-label fw-semibold">Τεχνική επάρκεια (readinessLevel)</label>
                                        <select class="form-select rounded-3 fw-semibold" id="detailStudentLevelSelect">
                                            <option value="Αρχάρια">Αρχάρια</option>
                                            <option value="Υπό εξέλιξη">Υπό εξέλιξη</option>
                                            <option value="Προχωρημένη">Προχωρημένη</option>
                                        </select>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold d-block">Ετοιμότητα εξετάσεων RAD (isExamReady)</label>
                                        <div class="form-check form-switch mt-2">
                                            <input class="form-check-input" type="checkbox" role="switch" id="detailExamReadySwitch" onchange="updateDetailSwitchLabel(this)">
                                            <label class="form-check-label fw-semibold text-success" for="detailExamReadySwitch" id="detailExamReadyLabel">
                                                Exam Ready (Επιλέξιμη για εξετάσεις)
                                            </label>
                                        </div>
                                    </div>
                                </div>

                                <div class="mb-4">
                                    <label for="detailStudentNotes" class="form-label fw-semibold">Προσωπικές παρατηρήσεις διδάσκουσας (personalComments)</label>
                                    <textarea class="form-control rounded-3" id="detailStudentNotes" rows="3" placeholder="Καταγράψτε παρατηρήσεις τεχνικής, μουσικότητας ή σημεία προς βελτίωση..."></textarea>
                                </div>

                                <div id="detailAlertBox" class="alert alert-success d-none align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm" role="alert">
                                    <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                                    <span>Η αξιολόγηση αποθηκεύτηκε στο ιστορικό της μαθήτριας!</span>
                                </div>

                                <div class="d-flex flex-wrap gap-2">
                                    <button type="button" class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm">
                                        <i class="bi bi-cloud-arrow-up me-1"></i> Αποθήκευση αξιολόγησης
                                    </button>
                                    <button type="button" class="btn btn-light border rounded-pill px-4 fw-semibold">
                                        Ακύρωση
                                    </button>
                                </div>
                            </form>

                            <!-- Ιστορικό Ατομικών Αξιολογήσεων Μαθήτριας -->
                            <div class="border-top pt-4">
                                <h6 class="fw-bold text-ballet mb-3">
                                    <i class="bi bi-clock-history me-2"></i>Ιστορικό Ατομικών Αξιολογήσεων (StudentProgress)
                                </h6>
                                <div class="table-responsive border rounded-3">
                                    <table class="table table-hover align-middle mb-0 small">
                                        <thead class="table-light">
                                            <tr>
                                                <th class="ps-3">Ημερομηνία (evaluatedAt)</th>
                                                <th class="text-center">Διδάσκουσα</th>
                                                <th class="text-center">Επάρκεια</th>
                                                <th class="text-center">Ετοιμότητα</th>
                                                <th>Σχόλια (personalComments)</th>
                                            </tr>
                                        </thead>
                                        <tbody id="detailHistoryTableBody">
                                            <% 
                                            if (studentsHistoryProgress == null || studentsHistoryProgress.isEmpty()) {
                                            %>
                                                <tr>
                                                    <td colspan="4" class="text-center text-muted py-4">
                                                        <i class="bi bi-clock-history me-1"></i> Δεν υπάρχει ακόμη καταχωρημένο ιστορικό ύλης για το συγκεκριμένο τμήμα.
                                                    </td>
                                                </tr>
                                            <%
                                            } else {
                                                List<StudentProgress> studentHistory = studentsHistoryProgress.get(currentStudentID);
                                                if (studentHistory == null || studentHistory.isEmpty()) {
                                                %>
                                                <tr>
                                                    <td colspan="5" class="text-center text-muted py-4">
                                                        <i class="bi bi-clock-history me-1"></i> Δεν υπάρχει ακόμη καταχωρημένο ιστορικό προόδου για τη συγκεκριμένη μαθήτρια.
                                                    </td>
                                                </tr>
                                                <%
                                                } else {
                                                    java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                                                    for (StudentProgress sp : studentHistory) {
                                                        String spTeacher = (sp.getTeacher() != null)
                                                                ? sp.getTeacher().getFirstName() + " " + sp.getTeacher().getLastName()
                                                                : "—";
                                                        String spPersonalComments = (sp.getPersonalComments() != null && !sp.getPersonalComments().trim().isEmpty())
                                                                ? sp.getPersonalComments()
                                                                : "—";
                                                        String readinessLevel = (stProgress != null) ? stProgress.getReadinessLevel() : null;
                                                        boolean isAssessed = (readinessLevel != null && !readinessLevel.isEmpty());
                                                        String badgeColor = "primary";
                                                        if ("Αρχάρια".equals(readinessLevel)) {
                                                            badgeColor = "danger";
                                                        } else if ("Υπό εξέλιξη".equals(readinessLevel)) {
                                                            badgeColor = "secondary";
                                                        }
                                                %>
                                                    <tr>
                                                        <td class="ps-3 fw-semibold text-nowrap"><%= (sp.getEvaluatedAt() != null) ? sp.getEvaluatedAt().format(dtf) : "-" %></td>
                                                        <td class="text-center"><%= spTeacher %></td>
                                                        <td class="text-center">
                                                            <span class="badge rounded-pill bg-<%= badgeColor %>-subtle text-<%= badgeColor %> border border-<%= badgeColor %>-subtle px-3 py-2"><%= readinessLevel %></span>
                                                        </td>
                                                        <td class="text-center">
                                                            <span class="badge rounded-pill <%= textClass %> px-3 py-2">
                                                                <i class="bi <%= textEmoji %>"></i><%= textOutput %>
                                                            </span>
                                                        </td>
                                                        <td class="text-muted"><%= spPersonalComments %></td>
                                                    </tr>
                                                <%
                                                    }
                                                }
                                            }
                                            %>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                     <%
                        break;
                        }
                    } if (!found) { 
                    %>
                        <div class="alert alert-light border d-flex flex-wrap justify-content-between align-items-center gap-3 rounded-3 py-3 px-4 mt-3 mb-0 shadow-sm" role="alert">
                            <div class="d-flex align-items-center">
                                <i class="bi bi-exclamation-circle-fill text-ballet me-3 fs-5"></i>
                                <span class="text-muted fw-medium">Η επιλεγμένη μαθήτρια δεν βρέθηκε στο συγκεκριμένο τμήμα.</span>
                            </div>
                            <a href="<%=request.getContextPath()%>/student-progress?groupID=<%= currentGroup.getGroupID() %>" 
                            class="btn btn-outline-secondary btn-sm rounded-pill px-3 fw-semibold">
                                <i class="bi bi-arrow-left me-1"></i> Επιστροφή στη λίστα μαθητριών
                            </a>
                        </div>
                    <% 
                    }
                } 
            } 
            %>
            </div>
        </div>
    </div>

    <!-- Student Detail Modal -->
    <div class="modal fade" id="studentDetailModal" tabindex="-1"
        data-teacher-name="<%= teacher.getFirstName() + " " + teacher.getLastName() %>"
        aria-labelledby="studentDetailModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="studentDetailModalLabel">Καρτέλα προόδου μαθήτριας</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="d-flex align-items-center mb-3">
                        <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold me-3" style="width: 50px; height: 50px; font-size: 1.2rem;">
                            <i class="bi bi-person"></i>
                        </div>
                        <div>
                            <h5 class="fw-bold mb-0" id="modalStudentName">—</h5>
                            <span class="text-muted small" id="modalStudentId">ID: —</span>
                        </div>
                    </div>
                    <ul class="list-group list-group-flush small mb-3">
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted">Παρουσίες μαθήτριας:</span>
                            <strong id="modalStudentAttendance">—</strong>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                        <span class="text-muted">Τεχνική επάρκεια:</span>
                        <select class="form-select form-select-sm w-auto rounded-3 fw-semibold" id="modalStudentLevelSelect">
                            <option value="" disabled selected>Επιλέξτε επίπεδο...</option>
                            <option value="Αρχάρια">Αρχάρια</option>
                            <option value="Υπό εξέλιξη">Υπό εξέλιξη</option>
                            <option value="Προχωρημένη">Προχωρημένη</option>
                        </select>
                    </li>
                    </ul>

                    <div class="mb-3">
                        <label for="modalStudentNotes" class="form-label fw-semibold small text-muted">
                            Προσωπικές παρατηρήσεις διδάσκουσας:
                            <span class="fw-normal text-muted ms-1" id="modalEvalMeta"></span>
                        </label>
                        <textarea class="form-control rounded-3 small" id="modalStudentNotes" rows="3" placeholder="Καταχωρίστε τεχνικές παρατηρήσεις..."></textarea>
                    </div>

                    <div class="d-grid">
                        <button type="button" class="btn btn-ballet rounded-pill fw-semibold" onclick="applyStudentModalChanges()">
                            Εφαρμογή αλλαγών
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap Bundle JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        let activeStudentId = null;
        const modifiedStudents = new Set();
        const loggedInTeacherName = document.getElementById('studentDetailModal').dataset.teacherName;

        function toggleReadyLabel(checkbox) {
            const label = checkbox.nextElementSibling;
            if (checkbox.checked) {
                label.innerText = 'Exam Ready';
                label.className = 'form-check-label fw-semibold text-success';
            } else {
                label.innerText = 'Pending Review';
                label.className = 'form-check-label text-muted';
            }
            updateReadyCount();
            showStagingAlert(checkbox.value);
        }

        function updateReadyCount() {
            const checked = document.querySelectorAll('.form-switch input:checked').length;
            document.getElementById('readyCount').innerText = checked;
        }

        function openStudentModal(btn) {
            activeStudentId = btn.dataset.studentId;
            document.getElementById('modalStudentName').innerText = btn.dataset.studentName;
            document.getElementById('modalStudentId').innerText = 'ID: #' + activeStudentId;
            document.getElementById('modalStudentAttendance').innerText = btn.dataset.attendance;
            document.getElementById('modalEvalMeta').innerText = btn.dataset.evalMeta || '';

            const currentLevel = document.getElementById('hiddenLevel_' + activeStudentId).value;
            const currentNotes = document.getElementById('hiddenNotes_' + activeStudentId).value;

            const levelSelect = document.getElementById('modalStudentLevelSelect');
            if (levelSelect) {
                levelSelect.value = currentLevel;
            }

            document.getElementById('modalStudentNotes').value = currentNotes;
            bootstrap.Modal.getOrCreateInstance(document.getElementById('studentDetailModal')).show();
        }

        function applyStudentModalChanges() {
            if (!activeStudentId) return;

            const levelSelect = document.getElementById('modalStudentLevelSelect');
            const selectedLevel = levelSelect.value;
            const enteredNotes = document.getElementById('modalStudentNotes').value;

            // Αν η μαθήτρια δεν έχει αξιολογηθεί ακόμα, απαιτείται επιλογή επιπέδου
            if (!selectedLevel) {
                levelSelect.focus();
                return;
            }

            // 1. Ενημέρωση των hidden inputs της φόρμας
            document.getElementById('hiddenLevel_' + activeStudentId).value = selectedLevel;
            document.getElementById('hiddenNotes_' + activeStudentId).value = enteredNotes;

            // 2. Ζωντανή ενημέρωση του badge «Τεχνική επάρκεια» στον πίνακα (μετατρέπει και το «—» σε κανονικό badge)
            const badge = document.getElementById('badgeLevel_' + activeStudentId);
            if (badge) {
                let badgeColor = 'primary';
                if (selectedLevel === 'Αρχάρια') {
                    badgeColor = 'danger';
                } else if (selectedLevel === 'Υπό εξέλιξη') {
                    badgeColor = 'secondary';
                }
                badge.innerText = selectedLevel;
                badge.className = 'badge rounded-pill bg-' + badgeColor + '-subtle text-' + badgeColor + ' border border-' + badgeColor + '-subtle px-3 py-2';
            }

            // 3. Ενημέρωση των μεταδεδομένων (συνδεδεμένη διδάσκουσα + σημερινή ημερομηνία) στο κουμπί της γραμμής
            const today = new Date();
            const formattedDate = String(today.getDate()).padStart(2, '0') + '/'
                                + String(today.getMonth() + 1).padStart(2, '0') + '/'
                                + today.getFullYear();
            const editBtn = document.getElementById('editBtn_' + activeStudentId);
            if (editBtn) {
                editBtn.dataset.evalMeta = '(' + loggedInTeacherName + ' • ' + formattedDate + ')';
            }

            // 4. Εμφάνιση/ανανέωση του μηνύματος προσωρινής αποθήκευσης
            showStagingAlert(activeStudentId);

            // 5. Κλείσιμο του modal
            const modalEl = document.getElementById('studentDetailModal');
            const modalInstance = bootstrap.Modal.getInstance(modalEl);
            if (modalInstance) {
                modalInstance.hide();
            }
        }

        function showStagingAlert(studentId) {
            if (studentId) {
                modifiedStudents.add(studentId);
            }

            const stagingAlert = document.getElementById('stagingAlert');
            const stagingText = document.getElementById('stagingAlertText');
            if (!stagingAlert || !stagingText) return;

            const count = modifiedStudents.size;
            const label = (count === 1) ? '1 μαθήτρια' : count + ' μαθήτριες';
            stagingText.innerHTML = 'Αποθηκεύτηκαν προσωρινά αλλαγές για <strong>' + label + '</strong>. Πατήστε <strong>«Οριστικοποίηση αξιολόγησης»</strong> για οριστική καταχώριση στη βάση.';

            stagingAlert.classList.remove('d-none');
            stagingAlert.classList.add('d-flex');

            // Διακριτικό οπτικό refresh σε κάθε νέα αλλαγή
            stagingAlert.style.transition = 'none';
            stagingAlert.style.opacity = '0.35';
            requestAnimationFrame(() => {
                stagingAlert.style.transition = 'opacity 0.35s ease';
                stagingAlert.style.opacity = '1';
            });
        }

        // Αυτόματη απόκρυψη του alert επιτυχίας μετά από 5 δευτερόλεπτα
        window.addEventListener('DOMContentLoaded', () => {
            const alertBox = document.getElementById('alertTab2');
            if (alertBox) {
                setTimeout(() => {
                    alertBox.style.transition = 'opacity 0.6s ease';
                    alertBox.style.opacity = '0';
                    setTimeout(() => alertBox.remove(), 600);
                }, 5000);
            }
        });
    </script>
</body>

</html>