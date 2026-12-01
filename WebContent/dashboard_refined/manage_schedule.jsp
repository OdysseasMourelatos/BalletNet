<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="balletnet.models.*, java.util.*, java.time.format.DateTimeFormatter" %>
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

    private static String escJs(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", " ")
                .replace("<", "\\u003c")
                .replace(">", "\\u003e");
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

    if (request.getAttribute("schedule_data") == null) {
        response.sendRedirect(request.getContextPath() + "/schedule");
        return;
    }

    String activeSecPage = "schedule";
    String ctx = request.getContextPath();

    List<ScheduledSession> sessions = (List<ScheduledSession>) request.getAttribute("sessions");
    List<CourseGroup> allGroups = (List<CourseGroup>) request.getAttribute("allGroups");
    List<Teacher> allTeachers = (List<Teacher>) request.getAttribute("allTeachers");
    Map<Integer, List<CompletedSession>> completedByGroup =
            (Map<Integer, List<CompletedSession>>) request.getAttribute("completedByGroup");
    Map<Integer, List<Student>> studentsByGroup =
            (Map<Integer, List<Student>>) request.getAttribute("studentsByGroup");

    DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
    String successParam = request.getParameter("success");
    String errorParam = request.getParameter("error");
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <%@ include file="../includes/header.jsp" %>
    <title>Manage Schedule - Ballet Net</title>
    <link rel="stylesheet" href="<%= ctx %>/BalletNet/WebContent/css/secretary.css">
</head>

<body>

    <%@ include file="../includes/secretary_details.jsp" %>

            <!-- ΠΕΡΙΕΧΟΜΕΝΟ: MANAGE SCHEDULE -->
            <div>
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-3">
                    <div>
                        <h4 class="fw-bold mb-1 text-ballet">Εβδομαδιαίο Ωρολόγιο Πρόγραμμα Σχολής</h4>
                        <p class="text-muted small mb-0">
                            Διαχειριστείτε τις ώρες διδασκαλίας ανά αίθουσα, ορίστε αναπληρώσεις και καταχωρίστε
                            παρουσίες με αυτόματο έλεγχο διαθεσιμότητας.
                        </p>
                    </div>
                    <button type="button" class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm"
                        data-bs-toggle="modal" data-bs-target="#addSessionModal">
                        <i class="bi bi-plus-circle me-1"></i> + Προσθήκη Ώρας / Αναπλήρωσης
                    </button>
                </div>

                <!-- Server-side Error Alerts -->
                <%
                    if (errorParam != null) {
                        String errMsg = "Παρουσιάστηκε σφάλμα κατά την επεξεργασία του αιτήματος.";
                        if ("room_conflict".equals(errorParam)) {
                            errMsg = "<strong>Conflict Αίθουσας:</strong> Η επιλεγμένη αίθουσα είναι ήδη κατειλημμένη τη συγκεκριμένη ημέρα και ώρα! Η αποθήκευση ακυρώθηκε.";
                        } else if ("duplicate_attendance".equals(errorParam)) {
                            errMsg = "<strong>Διπλοκαταχώριση Παρουσιών:</strong> Έχει ήδη καταχωριστεί συνεδρία για αυτό το τμήμα στη συγκεκριμένη ημερομηνία.";
                        } else if ("invalid_input".equals(errorParam)) {
                            errMsg = "<strong>Μη έγκυρα στοιχεία:</strong> Παρακαλούμε ελέγξτε τα πεδία της φόρμας και δοκιμάστε ξανά.";
                        }
                %>
                    <div class="alert alert-danger d-flex align-items-center justify-content-between rounded-3 py-2 px-3 mb-3 border-0 shadow-sm"
                        role="alert">
                        <div class="d-flex align-items-center">
                            <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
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
                        String okMsg = "Το ωρολόγιο πρόγραμμα ενημερώθηκε επιτυχώς!";
                        if ("session_added".equals(successParam)) {
                            okMsg = "Η νέα ώρα διδασκαλίας αποθηκεύτηκε επιτυχώς στο ωρολόγιο πρόγραμμα!";
                        } else if ("sub_updated".equals(successParam)) {
                            okMsg = "Η κατάσταση αναπλήρωσης (isSubstitution) ενημερώθηκε επιτυχώς!";
                        } else if ("session_deleted".equals(successParam)) {
                            okMsg = "Η ώρα διδασκαλίας αφαιρέθηκε από το ωρολόγιο πρόγραμμα.";
                        } else if ("attendance_saved".equals(successParam)) {
                            okMsg = "Η πραγματοποιηθείσα συνεδρία και οι παρουσίες καταχωρίστηκαν επιτυχώς!";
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

                <!-- Broadcast Alert -->
                <div id="broadcastAlert"
                    class="alert alert-info d-none align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm"
                    role="alert">
                    <i class="bi bi-bell-fill me-2 fs-5"></i>
                    <span>Εστάλη ειδοποίηση υπενθύμισης ωρολογίου προγράμματος στις δασκάλες και τις μαθήτριες!</span>
                </div>

                <!-- Timetable Table -->
                <div class="table-responsive border rounded-3 mb-4 sec-table-wrap">
                    <table class="table table-hover align-middle mb-0 sec-card-table sec-schedule-table" id="scheduleTable">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Κωδικός</th>
                                <th>Ημέρα &amp; Ώρα</th>
                                <th>Αίθουσα</th>
                                <th>Τμήμα (CourseGroup)</th>
                                <th>Διδάσκουσα (Teacher)</th>
                                <th>Κατάσταση / Τύπος</th>
                                <th class="text-center">Ενέργειες</th>
                            </tr>
                        </thead>
                        <tbody id="scheduleTableBody">
                            <%
                                if (sessions == null || sessions.isEmpty()) {
                            %>
                                <tr>
                                    <td colspan="7" class="text-center text-muted py-4">
                                        Δεν υπάρχουν προγραμματισμένες ώρες διδασκαλίας.
                                    </td>
                                </tr>
                            <%
                                } else {
                                    for (ScheduledSession s : sessions) {
                                        if (s == null) continue;

                                        String startStr = (s.getStartTime() != null) ? s.getStartTime().format(timeFmt) : "--:--";
                                        String endStr = (s.getEndTime() != null) ? s.getEndTime().format(timeFmt) : "--:--";
                                        String timeRange = startStr + " - " + endStr;
                                        String dayOfWeek = (s.getDayOfWeek() != null) ? s.getDayOfWeek() : "—";

                                        String roomName = (s.getRoomName() != null) ? s.getRoomName() : "";
                                        boolean isRoom1 = roomName.startsWith("Room 1");
                                        String roomKey = isRoom1 ? "Room 1" : (roomName.startsWith("Room 2") ? "Room 2" : roomName);
                                        String roomBadgeClass = isRoom1 ? "room-badge-1" : "room-badge-2";

                                        CourseGroup grp = s.getCourseGroup();
                                        int groupID = (grp != null) ? grp.getGroupID() : 0;
                                        String rawLevel = (grp != null && grp.getLevel() != null) ? grp.getLevel() : "—";
                                        boolean isIstd = rawLevel.contains("ISTD");
                                        String bodyTag = isIstd ? "ISTD" : "RAD";
                                        String bodyBadgeClass = isIstd ? "bg-secondary" : "bg-ballet";
                                        String cleanLevel = rawLevel.replaceAll("\\s*\\(.*\\)", "").trim();

                                        Teacher t = s.getTeacher();
                                        String teacherName = (t != null) ? t.getFullName() : "—";
                                        String sessionCode = String.format("#SES-%03d", s.getSessionID());
                                        String subBtnTitle = s.isSubstitution() ? "Επαναφορά σε Τακτικό" : "Ορισμός Αναπλήρωσης";
                            %>
                                <tr data-room="<%= escHtml(roomKey) %>">
                                    <td class="ps-3 text-muted small fw-semibold"><%= escHtml(sessionCode) %></td>
                                    <td>
                                        <div class="fw-bold"><%= escHtml(dayOfWeek) %></div>
                                        <span class="text-muted small"><i class="bi bi-clock me-1"></i><%= escHtml(timeRange) %></span>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill <%= roomBadgeClass %> px-3 py-2">
                                            <%= escHtml(roomName) %>
                                        </span>
                                    </td>
                                    <td>
                                        <div class="fw-semibold"><%= escHtml(cleanLevel) %></div>
                                        <span class="badge <%= bodyBadgeClass %>" style="font-size: 0.7rem;"><%= bodyTag %></span>
                                    </td>
                                    <td>
                                        <%= escHtml(teacherName) %><%= s.isSubstitution() ? " (Αναπλ.)" : "" %>
                                    </td>
                                    <td>
                                        <% if (s.isSubstitution()) { %>
                                            <span class="badge rounded-pill sub-badge px-3 py-2">
                                                <i class="bi bi-arrow-repeat me-1"></i>Αναπλήρωση (isSubstitution)
                                            </span>
                                        <% } else { %>
                                            <span class="badge rounded-pill bg-success-subtle text-success border border-success-subtle px-3 py-2">
                                                <i class="bi bi-check2-circle me-1"></i>Τακτικό Μάθημα
                                            </span>
                                        <% } %>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <button type="button"
                                            class="btn btn-outline-success btn-sm rounded-circle me-1"
                                            data-session-id="<%= s.getSessionID() %>"
                                            data-group-id="<%= groupID %>"
                                            data-session-code="<%= escHtml(sessionCode) %>"
                                            data-group-name="<%= escHtml(cleanLevel) %>"
                                            data-day-time="<%= escHtml(dayOfWeek + " " + timeRange) %>"
                                            onclick="openAttendanceModalFromBtn(this)"
                                            title="Καταχώριση Συνεδρίας &amp; Παρουσιών">
                                            <i class="bi bi-clipboard-check"></i>
                                        </button>

                                        <form action="<%= ctx %>/schedule" method="POST" class="d-inline">
                                            <input type="hidden" name="action" value="toggleSubstitution">
                                            <input type="hidden" name="sessionID" value="<%= s.getSessionID() %>">
                                            <button type="submit"
                                                class="btn btn-outline-ballet btn-sm rounded-circle me-1"
                                                title="<%= escHtml(subBtnTitle) %>">
                                                <i class="bi bi-arrow-repeat"></i>
                                            </button>
                                        </form>

                                        <form action="<%= ctx %>/schedule" method="POST" class="d-inline"
                                            data-session-code="<%= escHtml(sessionCode) %>"
                                            onsubmit="return confirm('Θέλετε σίγουρα να διαγράψετε την ώρα ' + this.dataset.sessionCode + ';');">
                                            <input type="hidden" name="action" value="deleteSession">
                                            <input type="hidden" name="sessionID" value="<%= s.getSessionID() %>">
                                            <button type="submit"
                                                class="btn btn-outline-danger btn-sm rounded-circle"
                                                title="Διαγραφή Ώρας">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            <%
                                    }
                                }
                            %>
                        </tbody>
                    </table>
                </div>

                <div class="d-flex flex-wrap justify-content-between align-items-center bg-light p-3 rounded-3 border">
                    <div class="small text-muted">
                        <i class="bi bi-info-circle text-ballet me-1"></i>
                        Κάθε αλλαγή συγχρονίζεται σε πραγματικό χρόνο με το προσωπικό ημερολόγιο των μαθητών
                        (<strong>View Personal Schedule</strong>).
                    </div>
                    <button type="button"
                        class="btn btn-outline-ballet btn-sm rounded-pill px-3 fw-semibold mt-2 mt-sm-0"
                        onclick="triggerBroadcastNotification()">
                        <i class="bi bi-bell me-1"></i> Αποστολή Υπενθύμισης Προγράμματος
                    </button>
                </div>
            </div>

        </div> <!-- /card-body (opened in secretary_details.jsp) -->
    </div> <!-- /card (opened in secretary_details.jsp) -->
</div> <!-- /container (opened in secretary_details.jsp) -->

    <!-- MODAL 1: Προσθήκη Νέας Ώρας / Αναπλήρωσης (ScheduledSession) -->
    <div class="modal fade" id="addSessionModal" tabindex="-1" aria-labelledby="addSessionModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="addSessionModalLabel">Προσθήκη Ώρας / Αναπλήρωσης</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form action="<%= ctx %>/schedule" method="POST">
                        <input type="hidden" name="action" value="addSession">

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="sessionDay" class="form-label small fw-semibold text-muted">Ημέρα (dayOfWeek)</label>
                                <select class="form-select rounded-3" id="sessionDay" name="dayOfWeek" required>
                                    <option value="Δευτέρα">Δευτέρα</option>
                                    <option value="Τρίτη">Τρίτη</option>
                                    <option value="Τετάρτη">Τετάρτη</option>
                                    <option value="Πέμπτη">Πέμπτη</option>
                                    <option value="Παρασκευή">Παρασκευή</option>
                                    <option value="Σάββατο">Σάββατο</option>
                                </select>
                            </div>
                            <div class="col-sm-6">
                                <label for="sessionTime" class="form-label small fw-semibold text-muted">Ώρα (startTime - endTime)</label>
                                <select class="form-select rounded-3" id="sessionTime" name="timeSlot" required>
                                    <option value="10:30-11:30">10:30 - 11:30</option>
                                    <option value="11:00-12:30">11:00 - 12:30</option>
                                    <option value="16:00-17:00">16:00 - 17:00</option>
                                    <option value="17:00-18:30" selected>17:00 - 18:30</option>
                                    <option value="18:30-20:00">18:30 - 20:00</option>
                                    <option value="20:00-21:30">20:00 - 21:30</option>
                                </select>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="sessionRoom" class="form-label small fw-semibold text-muted">Αίθουσα (checkRoomAvailability)</label>
                            <select class="form-select rounded-3" id="sessionRoom" name="roomName" required>
                                <option value="Room 1 (Studio A)">Room 1 (Studio A)</option>
                                <option value="Room 2 (Studio B)">Room 2 (Studio B)</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="sessionGroup" class="form-label small fw-semibold text-muted">Τμήμα (CourseGroup)</label>
                            <select class="form-select rounded-3" id="sessionGroup" name="groupID" required>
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
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="sessionTeacher" class="form-label small fw-semibold text-muted">Διδάσκουσα (Teacher)</label>
                            <select class="form-select rounded-3" id="sessionTeacher" name="teacherID" required>
                                <%
                                    if (allTeachers != null) {
                                        for (Teacher t : allTeachers) {
                                            if (t == null) continue;
                                %>
                                    <option value="<%= t.getTeacherID() %>">
                                        <%= escHtml(t.getFullName()) %> (<%= escHtml(t.getSpecialization()) %>)
                                    </option>
                                <%
                                        }
                                    }
                                %>
                            </select>
                        </div>

                        <div class="form-check form-switch mb-4">
                            <input class="form-check-input" type="checkbox" role="switch" id="sessionIsSub" name="isSubstitution">
                            <label class="form-check-label fw-semibold" for="sessionIsSub">
                                Ορισμός ως Αναπλήρωση (<code>isSubstitution = true</code>)
                            </label>
                        </div>

                        <div class="d-grid">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2">
                                <i class="bi bi-shield-check me-1"></i> Έλεγχος Διαθεσιμότητας &amp; Αποθήκευση
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL 2: Καταχώριση Συνεδρίας & Παρουσιών (Record Session Attendance) -->
    <div class="modal fade" id="sessionAttendanceModal" tabindex="-1" aria-labelledby="sessionAttendanceModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <div>
                        <h5 class="modal-title fw-bold text-ballet" id="sessionAttendanceModalLabel">
                            <i class="bi bi-clipboard-check me-2"></i>Παρουσιολόγιο Συνεδρίας
                        </h5>
                        <p class="text-muted small mb-0" id="attModalSubtitle">—</p>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>

                <div class="modal-body p-4">
                    <!-- ΕΝΟΤΗΤΑ 1: Καταχώριση / Διόρθωση Συνεδρίας -->
                    <form action="<%= ctx %>/schedule" method="POST" id="recordAttendanceForm">
                        <input type="hidden" name="action" value="recordAttendance">
                        <input type="hidden" name="groupID" id="attGroupID">
                        <input type="hidden" name="sessionID" id="attSessionID">
                        <input type="hidden" name="editCompletedSessionID" id="attEditCompletedID" value="">

                        <div class="bg-light p-3 rounded-3 border mb-4">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span class="fw-bold text-dark small text-uppercase">
                                    <i class="bi bi-plus-circle text-ballet me-1"></i><span id="attFormModeLabel">Νέα Καταχώριση Διεξαγωγής</span>
                                </span>
                                <span class="badge bg-ballet rounded-pill" id="attPresentCounter">0 / 0 παρούσες</span>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-sm-6">
                                    <label for="attSessionDate" class="form-label small fw-semibold text-muted">
                                        Ημερομηνία Διεξαγωγής (sessionDate)
                                    </label>
                                    <input type="date" class="form-control rounded-3" id="attSessionDate" name="sessionDate" required>
                                </div>
                                <div class="col-sm-6 d-flex align-items-end">
                                    <div class="form-check form-switch mb-2">
                                        <input class="form-check-input" type="checkbox" role="switch" id="attIsSub" name="isSubstitution">
                                        <label class="form-check-label small fw-semibold" for="attIsSub">
                                            Έγινε με αναπλήρωση (isSubstitution)
                                        </label>
                                    </div>
                                </div>
                            </div>

                            <label class="form-label small fw-semibold text-muted mb-2">Επιλογή Παρουσών Μαθητριών (Enrollment):</label>
                            <div class="list-group mb-3" id="attStudentsChecklist"></div>

                            <div class="d-flex justify-content-center gap-2">
                                <button type="button" class="btn btn-outline-secondary btn-sm rounded-pill px-3 d-none"
                                    id="attCancelEditBtn" onclick="resetAttendanceForm()">
                                    Ακύρωση Διόρθωσης
                                </button>
                                <button type="submit" class="btn btn-ballet btn-sm rounded-pill px-4 fw-semibold">
                                    <i class="bi bi-check2-circle me-1"></i> Αποθήκευση Συνεδρίας &amp; Παρουσιών
                                </button>
                            </div>
                        </div>
                    </form>

                    <!-- ΕΝΟΤΗΤΑ 2: Ιστορικό Πραγματοποιηθεισών Συνεδριών -->
                    <div>
                        <h6 class="fw-bold text-muted small text-uppercase mb-2">
                            <i class="bi bi-clock-history me-1 text-ballet"></i>Πραγματοποιηθείσες Συνεδρίες Τμήματος (CompletedSession)
                        </h6>
                        <div class="table-responsive border rounded-3">
                            <table class="table table-sm table-hover align-middle mb-0 small">
                                <thead class="table-light">
                                    <tr>
                                        <th class="ps-3">Ημερομηνία</th>
                                        <th>Τύπος</th>
                                        <th>Παρουσίες</th>
                                        <th class="text-center">Διόρθωση</th>
                                    </tr>
                                </thead>
                                <tbody id="completedSessionsTableBody"></tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        const rosterByGroup = {
            <%
                if (studentsByGroup != null) {
                    boolean firstGroup = true;
                    for (Map.Entry<Integer, List<Student>> entry : studentsByGroup.entrySet()) {
                        if (!firstGroup) out.print(",");
                        firstGroup = false;
            %>
                "<%= entry.getKey() %>": [
                    <%
                        List<Student> stList = entry.getValue();
                        if (stList != null) {
                            boolean firstStudent = true;
                            for (Student st : stList) {
                                if (st == null) continue;
                                if (!firstStudent) out.print(",");
                                firstStudent = false;
                    %>
                        {
                            id: <%= st.getStudentID() %>,
                            code: "<%= escJs(st.getFormattedStudentCode()) %>",
                            name: "<%= escJs(st.getFullName()) %>"
                        }
                    <%
                            }
                        }
                    %>
                ]
            <%
                    }
                }
            %>
        };

        const completedByGroup = {
            <%
                if (completedByGroup != null) {
                    boolean firstGroup = true;
                    for (Map.Entry<Integer, List<CompletedSession>> entry : completedByGroup.entrySet()) {
                        if (!firstGroup) out.print(",");
                        firstGroup = false;
            %>
                "<%= entry.getKey() %>": [
                    <%
                        List<CompletedSession> csList = entry.getValue();
                        if (csList != null) {
                            boolean firstCs = true;
                            for (CompletedSession cs : csList) {
                                if (cs == null) continue;
                                if (!firstCs) out.print(",");
                                firstCs = false;
                                String csDateStr = (cs.getSessionDate() != null) ? cs.getSessionDate().toString() : "";
                    %>
                        {
                            id: <%= cs.getCompletedSessionID() %>,
                            date: "<%= escJs(csDateStr) %>",
                            isSub: <%= cs.isSubstitution() %>,
                            presentIds: [
                                <%
                                    List<Student> pres = cs.getPresentStudents();
                                    if (pres != null) {
                                        boolean firstPres = true;
                                        for (Student ps : pres) {
                                            if (ps == null) continue;
                                            if (!firstPres) out.print(",");
                                            firstPres = false;
                                            out.print(ps.getStudentID());
                                        }
                                    }
                                %>
                            ]
                        }
                    <%
                            }
                        }
                    %>
                ]
            <%
                    }
                }
            %>
        };

        let activeGroupId = null;

        function escapeHtml(str) {
            if (str === null || str === undefined) return '';
            return String(str)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
        }

        function filterByRoom() {
            const selectEl = document.getElementById('studioRoomSelect');
            if (!selectEl) return;
            const selectedRoom = selectEl.value;
            document.querySelectorAll('#scheduleTableBody tr[data-room]').forEach(row => {
                row.style.display = (selectedRoom === 'ALL' || row.getAttribute('data-room') === selectedRoom) ? '' : 'none';
            });
        }

        function openAttendanceModalFromBtn(btn) {
            const sessionId = btn.dataset.sessionId;
            const groupId = btn.dataset.groupId;
            const sessionCode = btn.dataset.sessionCode || '';
            const groupName = btn.dataset.groupName || '';
            const dayTime = btn.dataset.dayTime || '';
            openAttendanceModal(sessionId, groupId, sessionCode, groupName, dayTime);
        }

        function openAttendanceModal(sessionId, groupId, sessionCode, groupName, dayTime) {
            activeGroupId = String(groupId);
            document.getElementById('attSessionID').value = sessionId;
            document.getElementById('attGroupID').value = groupId;
            document.getElementById('attModalSubtitle').innerText = sessionCode + ' — ' + groupName + ' (' + dayTime + ')';

            resetAttendanceForm();
            renderCompletedHistory();
            bootstrap.Modal.getOrCreateInstance(document.getElementById('sessionAttendanceModal')).show();
        }

        function renderStudentCheckboxes(selectedIds) {
            const roster = rosterByGroup[activeGroupId] || [];
            const container = document.getElementById('attStudentsChecklist');
            if (roster.length === 0) {
                container.innerHTML = '<div class="list-group-item text-muted small text-center py-3">Δεν υπάρχουν εγγεγραμμένες μαθήτριες στο τμήμα.</div>';
                updatePresentCounter();
                return;
            }
            container.innerHTML = roster.map(st => {
                const isChecked = selectedIds ? selectedIds.includes(st.id) : true;
                return '<label class="list-group-item d-flex justify-content-between align-items-center py-2">' +
                    '<div>' +
                    '<input class="form-check-input me-2 att-student-cb" type="checkbox" name="presentStudentIDs" value="' + Number(st.id) + '" ' + (isChecked ? 'checked' : '') + ' onchange="updatePresentCounter()">' +
                    '<span class="fw-medium">' + escapeHtml(st.name) + '</span>' +
                    '</div>' +
                    '<span class="text-muted small">' + escapeHtml(st.code) + '</span>' +
                    '</label>';
            }).join('');
            updatePresentCounter();
        }

        function updatePresentCounter() {
            const total = document.querySelectorAll('.att-student-cb').length;
            const checked = document.querySelectorAll('.att-student-cb:checked').length;
            document.getElementById('attPresentCounter').innerText = checked + ' / ' + total + ' παρούσες';
        }

        function editCompletedSession(completedId) {
            const list = completedByGroup[activeGroupId] || [];
            const rec = list.find(item => item.id === completedId);
            if (!rec) return;

            document.getElementById('attEditCompletedID').value = rec.id;
            document.getElementById('attFormModeLabel').innerText = 'Διόρθωση Συνεδρίας (' + rec.date + ')';
            document.getElementById('attSessionDate').value = rec.date;
            document.getElementById('attIsSub').checked = rec.isSub;
            document.getElementById('attCancelEditBtn').classList.remove('d-none');
            renderStudentCheckboxes(rec.presentIds);
        }

        function resetAttendanceForm() {
            const today = new Date();
            const localDate = today.getFullYear() + '-' +
                String(today.getMonth() + 1).padStart(2, '0') + '-' +
                String(today.getDate()).padStart(2, '0');

            document.getElementById('attEditCompletedID').value = '';
            document.getElementById('attFormModeLabel').innerText = 'Νέα Καταχώριση Διεξαγωγής';
            document.getElementById('attSessionDate').value = localDate;
            document.getElementById('attIsSub').checked = false;
            document.getElementById('attCancelEditBtn').classList.add('d-none');
            renderStudentCheckboxes(null);
        }

        function renderCompletedHistory() {
            const list = completedByGroup[activeGroupId] || [];
            const totalStudents = (rosterByGroup[activeGroupId] || []).length;
            const tbody = document.getElementById('completedSessionsTableBody');

            if (list.length === 0) {
                tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">Δεν έχουν καταχωριστεί ακόμη συνεδρίες για το τμήμα.</td></tr>';
                return;
            }

            tbody.innerHTML = list.map(item =>
                '<tr>' +
                '<td class="ps-3 fw-semibold">' + escapeHtml(item.date) + '</td>' +
                '<td>' + (item.isSub
                    ? '<span class="badge rounded-pill sub-badge">Αναπλήρωση</span>'
                    : '<span class="badge rounded-pill bg-success-subtle text-success">Τακτικό</span>') + '</td>' +
                '<td><strong>' + item.presentIds.length + '</strong> / ' + totalStudents + ' παρούσες</td>' +
                '<td class="text-center">' +
                '<button type="button" class="btn btn-outline-ballet btn-sm rounded-circle" onclick="editCompletedSession(' + Number(item.id) + ')" title="Διόρθωση παρουσιών">' +
                '<i class="bi bi-pencil"></i>' +
                '</button>' +
                '</td>' +
                '</tr>'
            ).join('');
        }

        function triggerBroadcastNotification() {
            const box = document.getElementById('broadcastAlert');
            box.classList.replace('d-none', 'd-flex');
            setTimeout(() => box.classList.replace('d-flex', 'd-none'), 4000);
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
