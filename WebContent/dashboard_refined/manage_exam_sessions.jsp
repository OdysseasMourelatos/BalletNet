<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="balletnet.models.*, java.util.*, java.time.LocalDate, java.time.LocalDateTime, java.time.Duration, java.time.format.DateTimeFormatter" %>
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

    if (request.getAttribute("exam_data") == null) {
        response.sendRedirect(request.getContextPath() + "/exam-sessions");
        return;
    }

    String activeSecPage = "exams";
    String ctx = request.getContextPath();

    List<ExamSession> examSessions = (List<ExamSession>) request.getAttribute("examSessions");
    List<CourseGroup> allGroups = (List<CourseGroup>) request.getAttribute("allGroups");
    Map<Integer, Integer> readyCountsByGroup = (Map<Integer, Integer>) request.getAttribute("readyCountsByGroup");
    Map<Integer, Integer> totalCountsByGroup = (Map<Integer, Integer>) request.getAttribute("totalCountsByGroup");

    boolean hasGroups = (allGroups != null && !allGroups.isEmpty());

    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
    String todayIso = LocalDate.now().toString();

    /* Υπολογισμός αντίστροφης μέτρησης μόνο για επιβεβαιωμένες ("Προγραμματισμένη") εξετάσεις */
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime nextExamStart = null;
    boolean hasScheduledExams = false;
    boolean hasPendingExams = false;
    String rangeText = "Δεν υπάρχουν προγραμματισμένες εξετάσεις";
    if (examSessions != null && !examSessions.isEmpty()) {
        ExamSession first = examSessions.get(0);
        ExamSession last = examSessions.get(examSessions.size() - 1);
        if (first != null && first.getExamDate() != null && last != null && last.getExamDate() != null) {
            rangeText = first.getExamDate().format(dateFmt) + " → " + last.getExamDate().format(dateFmt);
        }
        for (ExamSession ex : examSessions) {
            if (ex == null || ex.getExamDate() == null || ex.getStartTime() == null) continue;
            String st = ex.getStatus();
            if ("Προγραμματισμένη".equals(st)) {
                hasScheduledExams = true;
                LocalDateTime candidate = LocalDateTime.of(ex.getExamDate(), ex.getStartTime());
                if (candidate.isAfter(now) && nextExamStart == null) {
                    nextExamStart = candidate;
                }
            } else if ("Αναμονή Εξεταστή".equals(st) || "Εκκρεμεί".equals(st)) {
                hasPendingExams = true;
            }
        }
    }
    long initialRemainingSeconds = (nextExamStart != null)
            ? Math.max(0, Duration.between(now, nextExamStart).getSeconds())
            : 0;
    long totalWindowSeconds = Math.max(30L * 24L * 3600L, initialRemainingSeconds);
    int initialPercent;
    if (!hasScheduledExams) {
        initialPercent = 0;
    } else if (initialRemainingSeconds == 0) {
        initialPercent = 100;
    } else {
        initialPercent = (int) Math.min(100, Math.max(0, Math.round(((totalWindowSeconds - initialRemainingSeconds) * 100.0) / totalWindowSeconds)));
    }

    String successParam = request.getParameter("success");
    String errorParam = request.getParameter("error");
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <%@ include file="../includes/header.jsp" %>
    <title>Manage Exam Sessions - Ballet Net</title>
    <link rel="stylesheet" href="<%= ctx %>/BalletNet/WebContent/css/secretary.css">
</head>

<body>

    <%@ include file="../includes/secretary_details.jsp" %>

            <!-- ΠΕΡΙΕΧΟΜΕΝΟ: MANAGE EXAM SESSIONS -->
            <div>
                <!-- COUNTDOWN WIDGET -->
                <div class="exam-countdown-card mb-4">
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                        <div>
                            <div class="d-flex align-items-center gap-2 mb-1">
                                <span style="font-size: 1.4rem;">📚</span>
                                <h5 class="fw-bold mb-0 text-dark"
                                    style="font-family: 'Montserrat', sans-serif; letter-spacing: -0.01em;">
                                    Εξεταστική Περίοδος — RAD / ISTD
                                </h5>
                            </div>
                            <div class="countdown-date-range">
                                <%= escHtml(rangeText) %>
                            </div>
                        </div>

                        <div class="d-flex align-items-center gap-2">
                            <span class="countdown-pct-badge" id="countdownPercentBadge"><%= initialPercent %>%</span>
                        </div>
                    </div>

                    <%
                        boolean showDigits = hasScheduledExams && initialRemainingSeconds > 0;
                        boolean showZeroBanner = hasScheduledExams && initialRemainingSeconds == 0;
                        boolean showPendingBanner = !hasScheduledExams && hasPendingExams;
                        boolean showEmptyBanner = !hasScheduledExams && !hasPendingExams;
                    %>

                    <!-- Live Digital Timer -->
                    <div class="countdown-digits-row <%= showDigits ? "" : "d-none" %>" id="countdownDigitsRow">
                        <div class="countdown-unit">
                            <span class="countdown-num" id="cdDays">00</span>
                            <span class="countdown-lbl">D</span>
                        </div>
                        <span class="countdown-sep">:</span>
                        <div class="countdown-unit">
                            <span class="countdown-num" id="cdHours">00</span>
                            <span class="countdown-lbl">HR</span>
                        </div>
                        <span class="countdown-sep">:</span>
                        <div class="countdown-unit">
                            <span class="countdown-num" id="cdMinutes">00</span>
                            <span class="countdown-lbl">MIN</span>
                        </div>
                        <span class="countdown-sep">:</span>
                        <div class="countdown-unit">
                            <span class="countdown-num" id="cdSeconds">00</span>
                            <span class="countdown-lbl">S</span>
                        </div>
                    </div>

                    <!-- Exam Day Banner (when an active scheduled exam countdown reaches 00) -->
                    <div id="countdownZeroBanner"
                        class="<%= showZeroBanner ? "d-flex" : "d-none" %> align-items-center gap-2 my-3 px-3 py-2 rounded-3 countdown-zero-banner fw-semibold">
                        <i class="bi bi-stars fs-5"></i>
                        <span>Η εξέταση είναι εδώ! Καλή επιτυχία στις υποψήφιες!</span>
                    </div>

                    <!-- Pending Examiner Banner (when exams exist only in Αναμονή Εξεταστή) -->
                    <div id="countdownPendingBanner"
                        class="<%= showPendingBanner ? "d-flex" : "d-none" %> align-items-center gap-2 my-3 px-3 py-2 rounded-3 bg-warning-subtle text-warning-emphasis border border-warning-subtle fw-medium small">
                        <i class="bi bi-hourglass-split fs-5"></i>
                        <span>Υπάρχουν εξετάσεις σε <strong>Αναμονή Εξεταστή</strong>. Η αντίστροφη μέτρηση θα ξεκινήσει μόλις οριστικοποιηθούν ως «Προγραμματισμένες».</span>
                    </div>

                    <!-- Empty State Banner (when no active exams are scheduled) -->
                    <div id="countdownEmptyBanner"
                        class="<%= showEmptyBanner ? "d-flex" : "d-none" %> align-items-center gap-2 my-3 px-3 py-2 rounded-3 bg-light text-muted border fw-medium small">
                        <i class="bi bi-calendar-x fs-5 text-ballet"></i>
                        <span>Δεν υπάρχουν ενεργές προγραμματισμένες εξετάσεις. Προγραμματίστε μια νέα εξεταστική συνεδρία για να ξεκινήσει η αντίστροφη μέτρηση.</span>
                    </div>

                    <!-- Segmented Vertical Tick Bar -->
                    <div class="countdown-ticks" id="countdownTicksContainer"
                        aria-label="Πρόοδος προετοιμασίας εξεταστικής περιόδου">
                    </div>
                </div>

                <!-- Header & Action Button -->
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-3">
                    <div>
                        <h4 class="fw-bold mb-1 text-ballet">Προγραμματισμένες Εξεταστικές Συνεδρίες</h4>
                        <p class="text-muted small mb-0">
                            Οργανώστε τις επίσημες εξετάσεις πιστοποίησης RAD &amp; ISTD ανά τμήμα και αίθουσα.
                        </p>
                    </div>
                    <button type="button" class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm"
                        data-bs-toggle="modal" data-bs-target="#addExamModal">
                        <i class="bi bi-calendar-plus me-1"></i> + Προγραμματισμός Νέας Εξέτασης
                    </button>
                </div>

                <!-- Alerts -->
                <%
                    if (errorParam != null) {
                        String errMsg = "Μη έγκυρα στοιχεία εξεταστικής συνεδρίας.";
                        if ("exam_conflict".equals(errorParam)) {
                            errMsg = "<strong>Σύγκρουση Αίθουσας:</strong> Υπάρχει ήδη τακτικό μάθημα ή άλλη προγραμματισμένη εξεταστική στην ίδια αίθουσα την ίδια ημέρα και ώρα! Μεταφέρετε το μάθημα ή επιλέξτε άλλο στούντιο.";
                        } else if ("invalid_input".equals(errorParam)) {
                            errMsg = "<strong>Μη έγκυρα στοιχεία:</strong> Παρακαλούμε ελέγξτε τα πεδία της φόρμας (ημερομηνία, ώρα, τμήμα και αίθουσα) και δοκιμάστε ξανά.";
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

                <%
                    if (successParam != null) {
                        String okMsg = "Οι εξεταστικές συνεδρίες ενημερώθηκαν επιτυχώς!";
                        if ("exam_added".equals(successParam)) {
                            okMsg = "Η εξεταστική συνεδρία αποθηκεύτηκε και είναι πλέον ορατή στις μαθήτριες με ένδειξη Exam Ready!";
                        } else if ("exam_updated".equals(successParam)) {
                            okMsg = "Η εξεταστική συνεδρία ενημερώθηκε επιτυχώς!";
                        } else if ("status_updated".equals(successParam)) {
                            okMsg = "Η κατάσταση της εξεταστικής συνεδρίας (status) ενημερώθηκε!";
                        } else if ("exam_deleted".equals(successParam)) {
                            okMsg = "Η εξεταστική συνεδρία ακυρώθηκε και αφαιρέθηκε.";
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

                <!-- Exam Sessions Table -->
                <div class="table-responsive border rounded-3 sec-table-wrap">
                    <table class="table table-hover align-middle mb-0 sec-card-table sec-exams-table" id="examSessionsTable">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Κωδικός</th>
                                <th>Φορέας</th>
                                <th>Τμήμα</th>
                                <th>Ημερομηνία &amp; Ώρα</th>
                                <th>Αίθουσα</th>
                                <th>Υποψήφιες</th>
                                <th>Κατάσταση</th>
                                <th class="text-center">Ενέργεια</th>
                            </tr>
                        </thead>
                        <tbody id="examTableBody">
                            <%
                                if (examSessions == null || examSessions.isEmpty()) {
                            %>
                                <tr>
                                    <td colspan="8" class="text-center text-muted py-4">
                                        Δεν υπάρχουν προγραμματισμένες εξεταστικές συνεδρίες.
                                    </td>
                                </tr>
                            <%
                                } else {
                                    for (ExamSession ex : examSessions) {
                                        if (ex == null) continue;

                                        CourseGroup grp = ex.getCourseGroup();
                                        int groupID = (grp != null) ? grp.getGroupID() : 0;
                                        String rawLevel = (grp != null && grp.getLevel() != null) ? grp.getLevel() : "—";
                                        String groupName = rawLevel.replaceAll("\\s*\\(.*\\)", "").trim();

                                        String roomName = (ex.getRoomName() != null) ? ex.getRoomName() : "";
                                        boolean isRoom1 = roomName.startsWith("Room 1");
                                        String roomKey = isRoom1 ? "Room 1" : (roomName.startsWith("Room 2") ? "Room 2" : roomName);
                                        String roomBadgeClass = isRoom1 ? "room-badge-1" : "room-badge-2";

                                        String examBody = (ex.getExamBody() != null) ? ex.getExamBody() : "RAD";
                                        String bodyBadgeClass = "ISTD".equalsIgnoreCase(examBody) ? "bg-secondary" : "bg-ballet";

                                        int readyCnt = (readyCountsByGroup != null) ? readyCountsByGroup.getOrDefault(groupID, 0) : 0;
                                        int totalCnt = (totalCountsByGroup != null) ? totalCountsByGroup.getOrDefault(groupID, 0) : 0;

                                        String status = (ex.getStatus() != null) ? ex.getStatus() : "Προγραμματισμένη";
                                        String selectTheme = "bg-primary-subtle text-primary border-primary-subtle";
                                        if ("Ολοκληρωμένη".equals(status)) {
                                            selectTheme = "bg-success-subtle text-success border-success-subtle";
                                        } else if (status.contains("Αναμονή") || "Εκκρεμεί".equals(status)) {
                                            selectTheme = "bg-warning-subtle text-warning-emphasis border-warning-subtle";
                                        }

                                        String examDateStr = (ex.getExamDate() != null) ? ex.getExamDate().format(dateFmt) : "—";
                                        String startTimeStr = (ex.getStartTime() != null) ? ex.getStartTime().format(timeFmt) : "--:--";
                                        String endTimeStr = (ex.getEndTime() != null) ? ex.getEndTime().format(timeFmt) : "--:--";
                                        String examCode = "#EX-" + ex.getExamID();
                            %>
                                <tr data-room="<%= escHtml(roomKey) %>">
                                    <td class="ps-3 text-muted small fw-semibold"><%= escHtml(examCode) %></td>
                                    <td>
                                        <span class="badge <%= bodyBadgeClass %> px-2 py-1"><%= escHtml(examBody) %></span>
                                    </td>
                                    <td class="fw-bold"><%= escHtml(groupName) %></td>
                                    <td>
                                        <div class="fw-semibold"><%= escHtml(examDateStr) %></div>
                                        <span class="text-muted small">
                                            <i class="bi bi-clock me-1"></i><%= escHtml(startTimeStr) %> - <%= escHtml(endTimeStr) %>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill <%= roomBadgeClass %> px-3 py-2"><%= escHtml(roomName) %></span>
                                    </td>
                                    <td>
                                        <% if (readyCnt == 0) { %>
                                            <span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle rounded-pill px-3 py-1"
                                                title="Δεν υπάρχουν ακόμη επιλέξιμες υποψήφιες (isExamReady = true) για αυτό το τμήμα">
                                                <i class="bi bi-exclamation-triangle-fill me-1"></i>0 / <%= totalCnt %> (Χωρίς επιλέξιμες)
                                            </span>
                                        <% } else { %>
                                            <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-1">
                                                <i class="bi bi-people-fill me-1"></i><%= readyCnt %> / <%= totalCnt %> Έτοιμες
                                            </span>
                                        <% } %>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill border px-3 py-2 fw-semibold <%= selectTheme %>">
                                            <%= escHtml(status) %>
                                        </span>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <button type="button"
                                            class="btn btn-outline-primary btn-sm rounded-circle me-1 edit-exam-btn"
                                            data-bs-toggle="modal"
                                            data-bs-target="#editExamModal"
                                            data-exam-id="<%= ex.getExamID() %>"
                                            data-date="<%= (ex.getExamDate() != null) ? ex.getExamDate().toString() : todayIso %>"
                                            data-start="<%= startTimeStr %>"
                                            data-end="<%= endTimeStr %>"
                                            data-room="<%= escHtml(roomName) %>"
                                            data-status="<%= escHtml(status) %>"
                                            title="Επεξεργασία Εξέτασης">
                                            <i class="bi bi-pencil"></i>
                                        </button>
                                        <form action="<%= ctx %>/exam-sessions" method="POST" class="d-inline"
                                            data-exam-code="<%= escHtml(examCode) %>"
                                            onsubmit="return confirm('Θέλετε σίγουρα να ακυρώσετε την εξέταση ' + this.dataset.examCode + ';');">
                                            <input type="hidden" name="action" value="deleteExam">
                                            <input type="hidden" name="examID" value="<%= ex.getExamID() %>">
                                            <button type="submit" class="btn btn-outline-danger btn-sm rounded-circle"
                                                title="Ακύρωση Εξέτασης">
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

                <div class="mt-3 small text-muted">
                    <i class="bi bi-diagram-3 text-ballet me-1"></i>
                    Οι εξετάσεις που καταχωρούνται εδώ εμφανίζονται αυτόματα στην καρτέλα των μαθητριών που έχουν
                    αξιολογηθεί ως έτοιμες για εξετάσεις.
                </div>
            </div>

        </div> <!-- /card-body (opened in secretary_details.jsp) -->
    </div> <!-- /card (opened in secretary_details.jsp) -->
</div> <!-- /container (opened in secretary_details.jsp) -->

    <!-- MODAL 1: Προγραμματισμός Νέας Εξέτασης (ExamSession) -->
    <div class="modal fade" id="addExamModal" tabindex="-1" aria-labelledby="addExamModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="addExamModalLabel">Προγραμματισμός Εξέτασης</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form action="<%= ctx %>/exam-sessions" method="POST">
                        <input type="hidden" name="action" value="addExam">

                        <div class="row g-3 mb-3">
                            <div class="col-sm-5">
                                <label for="examBodyInput" class="form-label small fw-semibold text-muted">Φορέας</label>
                                <select class="form-select rounded-3" id="examBodyInput" name="examBody" required>
                                    <option value="RAD">RAD (Royal Academy)</option>
                                    <option value="ISTD">ISTD (Imperial Society)</option>
                                </select>
                            </div>
                            <div class="col-sm-7">
                                <label for="examGroupInput" class="form-label small fw-semibold text-muted">Τμήμα</label>
                                <select class="form-select rounded-3" id="examGroupInput" name="groupID" <%= hasGroups ? "required" : "disabled" %>>
                                    <%
                                        if (!hasGroups) {
                                    %>
                                        <option value="">Δεν υπάρχουν διαθέσιμα τμήματα</option>
                                    <%
                                        } else {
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
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="examDateInput" class="form-label small fw-semibold text-muted">Ημερομηνία</label>
                                <input type="date" class="form-control rounded-3" id="examDateInput" name="examDate"
                                    value="<%= todayIso %>" min="<%= todayIso %>" required>
                            </div>
                            <div class="col-sm-6">
                                <div class="row g-2">
                                    <div class="col-6">
                                        <label for="examStartTimeInput" class="form-label small fw-semibold text-muted">Έναρξη</label>
                                        <input type="time" class="form-control rounded-3" id="examStartTimeInput" name="startTime"
                                            value="13:00" required>
                                    </div>
                                    <div class="col-6">
                                        <label for="examEndTimeInput" class="form-label small fw-semibold text-muted">Λήξη</label>
                                        <input type="time" class="form-control rounded-3" id="examEndTimeInput" name="endTime"
                                            value="15:00" required>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="examRoomInput" class="form-label small fw-semibold text-muted">Αίθουσα Διεξαγωγής</label>
                            <select class="form-select rounded-3" id="examRoomInput" name="roomName" required>
                                <option value="Room 1 (Studio A)">Room 1 (Studio A)</option>
                                <option value="Room 2 (Studio B)">Room 2 (Studio B)</option>
                            </select>
                        </div>

                        <div class="d-grid">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2" <%= hasGroups ? "" : "disabled" %>>
                                <i class="bi bi-calendar-check me-1"></i> Αποθήκευση Εξεταστικής
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL 2: Επεξεργασία Εξέτασης (ExamSession) -->
    <div class="modal fade" id="editExamModal" tabindex="-1" aria-labelledby="editExamModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold text-ballet" id="editExamModalLabel">Επεξεργασία Εξέτασης</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form action="<%= ctx %>/exam-sessions" method="POST">
                        <input type="hidden" name="action" value="editExam">
                        <input type="hidden" name="examID" id="editExamIdInput">

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="editExamDateInput" class="form-label small fw-semibold text-muted">Ημερομηνία</label>
                                <input type="date" class="form-control rounded-3" id="editExamDateInput" name="examDate"
                                    min="<%= todayIso %>" required>
                            </div>
                            <div class="col-sm-6">
                                <div class="row g-2">
                                    <div class="col-6">
                                        <label for="editExamStartTimeInput" class="form-label small fw-semibold text-muted">Έναρξη</label>
                                        <input type="time" class="form-control rounded-3" id="editExamStartTimeInput" name="startTime" required>
                                    </div>
                                    <div class="col-6">
                                        <label for="editExamEndTimeInput" class="form-label small fw-semibold text-muted">Λήξη</label>
                                        <input type="time" class="form-control rounded-3" id="editExamEndTimeInput" name="endTime" required>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="editExamRoomInput" class="form-label small fw-semibold text-muted">Αίθουσα Διεξαγωγής</label>
                            <select class="form-select rounded-3" id="editExamRoomInput" name="roomName" required>
                                <option value="Room 1 (Studio A)">Room 1 (Studio A)</option>
                                <option value="Room 2 (Studio B)">Room 2 (Studio B)</option>
                            </select>
                        </div>

                        <div class="mb-4">
                            <label for="editExamStatusInput" class="form-label small fw-semibold text-muted">Κατάσταση</label>
                            <select class="form-select rounded-3" id="editExamStatusInput" name="status" required>
                                <option value="Αναμονή Εξεταστή">⏳ Αναμονή Εξεταστή</option>
                                <option value="Προγραμματισμένη">📅 Προγραμματισμένη</option>
                                <option value="Ολοκληρωμένη">✅ Ολοκληρωμένη</option>
                            </select>
                        </div>

                        <div class="d-grid">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2">
                                <i class="bi bi-check-lg me-1"></i> Αποθήκευση Αλλαγών
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script id="examPageData" type="application/json">
        {
            "totalWindowSeconds": <%= totalWindowSeconds %>,
            "initialRemainingSeconds": <%= initialRemainingSeconds %>,
            "initialPercent": <%= initialPercent %>,
            "hasActiveExams": <%= hasScheduledExams %>,
            "hasPendingExams": <%= hasPendingExams %>
        }
    </script>
    <script src="<%= ctx %>/BalletNet/WebContent/js/secretary-exam-sessions.js"></script>
</body>

</html>