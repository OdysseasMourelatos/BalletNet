<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Unhandled JSP exceptions are forwarded internally to this common error page. --%>
<%@ page import="balletnet.models.User, balletnet.models.Teacher, balletnet.models.Student, java.time.LocalDateTime, balletnet.models.StudentProgress, balletnet.models.CourseGroup, java.util.List, java.util.Set, java.util.Map" %>
<%@ page errorPage="../error.jsp" %>

<%!
    private String getAttendanceColorClass(int rate, boolean isBackground) {
        if (rate <= 50) return isBackground ? "bg-danger" : "text-danger";
        if (rate <= 75) return isBackground ? "bg-warning" : "text-warning-emphasis";
        return isBackground ? "bg-success" : "text-success";
    }

    private String getReadinessBadgeColor(String level) {
        if ("Αρχάρια".equals(level)) return "danger";
        if ("Υπό εξέλιξη".equals(level)) return "secondary";
        return "primary";
    }
%>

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

// Current Student View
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

java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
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
                <ul class="nav nav-pills nav-justified pill-tabs gap-2 gap-md-3 mb-4" id="teacherNav">
                    <li class="nav-item">
                        <a class="nav-link" href="<%=request.getContextPath()%>/class-progress">
                            <i class="bi bi-journal-check me-1 me-md-2"></i>Πρόοδος ύλης τμήματος<span class="d-none d-md-inline"> (Update Class Progress)</span>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="<%=request.getContextPath()%>/student-progress">
                            <i class="bi bi-people-fill me-1 me-md-2"></i>Αξιολόγηση μαθητριών<span class="d-none d-md-inline"> (Update Personal Student Progress)</span>
                        </a>
                    </li>
                </ul>

                <!-- ΠΕΡΙΕΧΟΜΕΝΟ: UPDATE PERSONAL STUDENT PROGRESS -->

                <!-- ΕΠΙΠΕΔΟ 1: ΛΙΣΤΑ ΜΑΘΗΤΡΙΩΝ ΤΜΗΜΑΤΟΣ (currentStudentID == null) -->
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
                    <div class="table-responsive border rounded-3 student-table-wrap">
                        <table class="table table-hover align-middle mb-0 student-list-table">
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
                                for (Student st : groupStudents) {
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
                                    String bg = getAttendanceColorClass(attendanceRate, true);
                                    String textColor = getAttendanceColorClass(attendanceRate, false);

                                    String readinessLevel = (stProgress != null) ? stProgress.getReadinessLevel() : null;
                                    boolean isAssessed = (readinessLevel != null && !readinessLevel.isEmpty());
                                    String badgeColor = getReadinessBadgeColor(readinessLevel);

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
                </div>

                <!-- ΕΠΙΠΕΔΟ 2: ΚΑΡΤΕΛΑ & ΙΣΤΟΡΙΚΟ ΜΑΘΗΤΡΙΑΣ (currentStudentID != null) -->
                <% 
                } else {
                    Student selectedStudent = null;
                    if (currentGroup != null && currentGroup.getStudents() != null) {
                        for (Student st : currentGroup.getStudents()) {
                            if (st.getStudentID() == currentStudentID) {
                                selectedStudent = st;
                                break;
                            }
                        }
                    }

                    if (selectedStudent == null) {
                %>
                    <div class="alert alert-light border d-flex flex-wrap justify-content-between align-items-center gap-3 rounded-3 py-3 px-4 mt-3 mb-0 shadow-sm" role="alert">
                        <div class="d-flex align-items-center">
                            <i class="bi bi-exclamation-circle-fill text-ballet me-3 fs-5"></i>
                            <span class="text-muted fw-medium">Η επιλεγμένη μαθήτρια δεν βρέθηκε στο συγκεκριμένο τμήμα.</span>
                        </div>
                        <a href="<%=request.getContextPath()%>/student-progress?groupID=<%= (currentGroup != null) ? currentGroup.getGroupID() : "" %>" 
                        class="btn btn-outline-secondary btn-sm rounded-pill px-3 fw-semibold">
                            <i class="bi bi-arrow-left me-1"></i> Επιστροφή στη λίστα μαθητριών
                        </a>
                    </div>
                    <%
                    } else {
                        StudentProgress stProgress = (studentsLatestProgress != null) ? studentsLatestProgress.get(currentStudentID) : null;

                        String studentID = selectedStudent.getFormattedStudentCode();
                        String fullName = selectedStudent.getFullName();
                        String initials = selectedStudent.getInitials();

                        List<Integer> data = (attendedAndTotalSessions != null) ? attendedAndTotalSessions.get(currentStudentID) : null;
                        int attended = (data != null && data.size() > 0 && data.get(0) != null) ? data.get(0) : 0;
                        int total = (data != null && data.size() > 1 && data.get(1) != null) ? data.get(1) : 0;

                        boolean hasSessions = (total > 0);
                        int attendanceRate = hasSessions ? (int) Math.round((attended * 100.0) / total) : 0;
                        String textColor = getAttendanceColorClass(attendanceRate, false);

                        String currentReadiness = (stProgress != null && stProgress.getReadinessLevel() != null) ? stProgress.getReadinessLevel() : "";
                        boolean isExamReady = (stProgress != null) && stProgress.isExamReady();
                        String currentComments = (stProgress != null && stProgress.getPersonalComments() != null) ? stProgress.getPersonalComments() : "";
                    %>
                        <div id="studentDetailView" class="student-detail-banner">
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
                                        <span class="text-muted small d-inline-block mt-1">
                                            <i class="bi bi-calendar-check me-1 text-ballet"></i>Παρουσίες<span class="d-none d-md-inline"> (από ημ/νία εγγραφής)</span>:
                                            <% if (hasSessions) { %>
                                                <strong id="detailStudentAttendance" class="<%= textColor %>">
                                                    <span class="d-none d-md-inline"><%= attended %> από <%= total %> μαθήματα (<%= attendanceRate %>%)</span>
                                                    <span class="d-md-none"><%= attended %>/<%= total %> μαθήματα (<%= attendanceRate %>%)</span>
                                                </strong>
                                            <% } else { %>
                                                <strong id="detailStudentAttendance" class="text-muted">
                                                    <span class="d-none d-md-inline">Δεν υπάρχουν καταγεγραμμένα μαθήματα</span>
                                                    <span class="d-md-none">Χωρίς μαθήματα</span>
                                                </strong>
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
                        <form id="studentEvaluationForm" action="<%=request.getContextPath()%>/student-progress" method="POST" class="mb-5 eval-form-box">
                            <input type="hidden" name="groupID" value="<%= (currentGroup != null) ? currentGroup.getGroupID() : "" %>">
                            <input type="hidden" name="studentID" value="<%= (currentStudentID != null) ? currentStudentID : "" %>">
                            <div class="row g-4 mb-3">
                                <div class="col-md-6">
                                    <label for="detailStudentLevelSelect" class="form-label fw-semibold">
                                        <i class="bi bi-award text-ballet me-1"></i>Τεχνική επάρκεια<span class="d-none d-md-inline"> (readinessLevel)</span>
                                    </label>
                                    <select class="form-select rounded-3 fw-semibold" id="detailStudentLevelSelect" name="readinessLevel" required>
                                        <option value="" disabled <%= currentReadiness.isEmpty() ? "selected" : "" %>>Επιλέξτε επίπεδο...</option>
                                        <option value="Αρχάρια" <%= "Αρχάρια".equals(currentReadiness) ? "selected" : "" %>>Αρχάρια</option>
                                        <option value="Υπό εξέλιξη" <%= "Υπό εξέλιξη".equals(currentReadiness) ? "selected" : "" %>>Υπό εξέλιξη</option>
                                        <option value="Προχωρημένη" <%= "Προχωρημένη".equals(currentReadiness) ? "selected" : "" %>>Προχωρημένη</option>
                                    </select>
                                </div>

                                <div class="col-md-6">
                                    <label class="form-label fw-semibold d-block">
                                        <i class="bi bi-patch-check text-ballet me-1"></i>Ετοιμότητα εξετάσεων RAD<span class="d-none d-md-inline"> (isExamReady)</span>
                                    </label>
                                    <div class="form-check form-switch mt-2">
                                        <input class="form-check-input" type="checkbox" role="switch" id="detailExamReadySwitch" name="isExamReady"
                                            <%= isExamReady ? "checked" : "" %> onchange="updateDetailSwitchLabel(this)">
                                        <label class="form-check-label fw-semibold <%= isExamReady ? "text-success" : "text-muted" %>" for="detailExamReadySwitch" id="detailExamReadyLabel">
                                            <%= isExamReady ? "Exam Ready" : "Pending Review" %><span class="d-none d-md-inline"> <%= isExamReady ? "(Επιλέξιμη για εξετάσεις)" : "(Σε αναμονή)" %></span>
                                        </label>
                                    </div>
                                </div>
                            </div>

                            <div class="mb-4">
                                <label for="detailStudentNotes" class="form-label fw-semibold">
                                    <i class="bi bi-chat-left-text text-ballet me-1"></i>Προσωπικές παρατηρήσεις διδάσκουσας<span class="d-none d-md-inline"> (personalComments)</span>
                                </label>
                                <textarea class="form-control rounded-3" id="detailStudentNotes" name="personalComments" rows="3" placeholder="Καταγράψτε παρατηρήσεις τεχνικής, μουσικότητας ή σημεία προς βελτίωση..."><%= currentComments %></textarea>
                            </div>
                            <%
                            String successParam = request.getParameter("success");
                            if ("true".equals(successParam)) {
                            %>
                                <div id="detailAlertBox" class="alert alert-success d-flex align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm" role="alert">
                                    <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                                    <span>Η αξιολόγηση αποθηκεύτηκε στο ιστορικό της μαθήτριας!</span>
                                </div>
                            <%
                            } else if ("false".equals(successParam)) {
                            %>
                                <div id="detailAlertBox" class="alert alert-info d-flex align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm" role="alert">
                                    <i class="bi bi-info-circle-fill me-2 fs-5"></i>
                                    <span>Δεν εντοπίστηκαν αλλαγές στην αξιολόγηση της μαθήτριας.</span>
                                </div>
                            <%
                            }
                            %>
                            <div class="d-flex flex-wrap gap-2 mobile-full-actions">
                                <button type="submit" class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm">
                                    <i class="bi bi-cloud-arrow-up me-1"></i> Αποθήκευση<span class="d-none d-md-inline"> αξιολόγησης</span>
                                </button>
                                <a href="<%=request.getContextPath()%>/student-progress?groupID=<%= currentGroup.getGroupID() %>" 
                                class="btn btn-light border rounded-pill px-4 fw-semibold">
                                    Ακύρωση
                                </a>
                            </div>
                        </form>

                        <!-- Ιστορικό Ατομικών Αξιολογήσεων Μαθήτριας -->
                        <div class="border-top pt-4">
                            <h6 class="fw-bold text-ballet mb-3">
                                <i class="bi bi-clock-history me-2"></i>Ιστορικό Ατομικών Αξιολογήσεων<span class="d-none d-md-inline"> (StudentProgress)</span>
                            </h6>
                            <div class="table-responsive border rounded-3 history-table-wrap">
                                <table class="table table-hover align-middle mb-0 small history-table">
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
                                        List<StudentProgress> studentHistory = (studentsHistoryProgress != null) ? studentsHistoryProgress.get(currentStudentID) : null;
                                        if (studentHistory == null || studentHistory.isEmpty()) {
                                        %>
                                            <tr>
                                                <td colspan="5" class="text-center text-muted py-4">
                                                    <i class="bi bi-clock-history me-1"></i> Δεν υπάρχει ακόμη καταχωρημένο ιστορικό προόδου για τη συγκεκριμένη μαθήτρια.
                                                </td>
                                            </tr>
                                        <%
                                        } else {
                                            for (StudentProgress sp : studentHistory) {
                                                String spTeacher = (sp.getTeacher() != null)
                                                        ? sp.getTeacher().getFullName()
                                                        : "—";
                                                String spPersonalComments = (sp.getPersonalComments() != null && !sp.getPersonalComments().trim().isEmpty())
                                                        ? sp.getPersonalComments()
                                                        : "—";
                                                String spLevel = sp.getReadinessLevel();
                                                boolean spAssessed = (spLevel != null && !spLevel.isEmpty());
                                                String spBadgeColor = getReadinessBadgeColor(spLevel);

                                                boolean spReady = sp.isExamReady();
                                                String spReadyText = spReady ? "Exam Ready" : "Pending Review";
                                                String spReadyClass = spReady ? "bg-success-subtle text-success border border-success-subtle"
                                                                              : "bg-secondary-subtle text-secondary border border-secondary-subtle";
                                                String spReadyIcon = spReady ? "bi-check-circle-fill me-1" : "bi-hourglass-split me-1";
                                        %>
                                            <tr>
                                                <td class="ps-3 fw-semibold text-nowrap"><%= (sp.getEvaluatedAt() != null) ? sp.getEvaluatedAt().format(dtf) : "-" %></td>
                                                <td class="text-center"><%= spTeacher %></td>
                                                <td class="text-center">
                                                    <% if (spAssessed) { %>
                                                        <span class="badge rounded-pill bg-<%= spBadgeColor %>-subtle text-<%= spBadgeColor %> border border-<%= spBadgeColor %>-subtle px-3 py-2"><%= spLevel %></span>
                                                    <% } else { %>
                                                        <span class="text-muted">—</span>
                                                    <% } %>
                                                </td>
                                                <td class="text-center">
                                                    <span class="badge rounded-pill <%= spReadyClass %> px-3 py-2">
                                                        <i class="bi <%= spReadyIcon %>"></i><%= spReadyText %>
                                                    </span>
                                                </td>
                                                <td class="text-muted comments-col"><%= spPersonalComments %></td>
                                            </tr>
                                        <%
                                            }
                                        }
                                        %>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                <%
                    }
                } 
            } 
            %>
            </div>
        </div>
    </div>

    <!-- Bootstrap Bundle JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        function updateDetailSwitchLabel(checkbox) {
            const label = document.getElementById('detailExamReadyLabel');
            if (!label) return;

            if (checkbox.checked) {
                label.innerHTML = 'Exam Ready<span class="d-none d-md-inline"> (Επιλέξιμη για εξετάσεις)</span>';
                label.className = 'form-check-label fw-semibold text-success';
            } else {
                label.innerHTML = 'Pending Review<span class="d-none d-md-inline"> (Σε αναμονή)</span>';
                label.className = 'form-check-label fw-semibold text-muted';
            }
        }

        // Παρακολούθηση μη αποθηκευμένων αλλαγών στη φόρμα αξιολόγησης (Επίπεδο 2)
        const evalForm = document.getElementById('studentEvaluationForm');
        const levelSelectEl = document.getElementById('detailStudentLevelSelect');
        const examSwitchEl = document.getElementById('detailExamReadySwitch');
        const notesEl = document.getElementById('detailStudentNotes');

        if (evalForm && levelSelectEl && examSwitchEl && notesEl) {
            const initialState = {
                level: levelSelectEl.value,
                examReady: examSwitchEl.checked,
                notes: notesEl.value
            };
            let isSubmitting = false;

            function hasUnsavedChanges() {
                if (isSubmitting) return false;
                return levelSelectEl.value !== initialState.level ||
                       examSwitchEl.checked !== initialState.examReady ||
                       notesEl.value !== initialState.notes;
            }

            evalForm.addEventListener('submit', () => {
                isSubmitting = true;
            });

            window.addEventListener('beforeunload', (e) => {
                if (hasUnsavedChanges()) {
                    e.preventDefault();
                    e.returnValue = '';
                }
            });
        }

        // Αυτόματη απόκρυψη του alert επιτυχίας μετά από 5 δευτερόλεπτα
        window.addEventListener('DOMContentLoaded', () => {
            const alertBox = document.getElementById('detailAlertBox');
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