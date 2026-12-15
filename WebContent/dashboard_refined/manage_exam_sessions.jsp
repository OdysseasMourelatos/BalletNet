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

    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

    /* Υπολογισμός αντίστροφης μέτρησης μέχρι την πλησιέστερη επερχόμενη εξέταση */
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime nextExamStart = null;
    String rangeText = "Δεν υπάρχουν προγραμματισμένες εξετάσεις";
    if (examSessions != null && !examSessions.isEmpty()) {
        ExamSession first = examSessions.get(0);
        ExamSession last = examSessions.get(examSessions.size() - 1);
        if (first != null && first.getExamDate() != null && last != null && last.getExamDate() != null) {
            rangeText = first.getExamDate().format(dateFmt) + " → " + last.getExamDate().format(dateFmt);
        }
        for (ExamSession ex : examSessions) {
            if (ex != null && ex.getExamDate() != null && ex.getStartTime() != null
                    && !"Ολοκληρωμένη".equals(ex.getStatus())) {
                LocalDateTime candidate = LocalDateTime.of(ex.getExamDate(), ex.getStartTime());
                if (candidate.isAfter(now)) {
                    nextExamStart = candidate;
                    break;
                }
            }
        }
    }
    long initialRemainingSeconds = (nextExamStart != null)
            ? Math.max(0, Duration.between(now, nextExamStart).getSeconds())
            : 0;
    long totalWindowSeconds = Math.max(30L * 24L * 3600L, initialRemainingSeconds);
    int initialPercent = (initialRemainingSeconds == 0)
            ? 100
            : (int) Math.min(100, Math.max(0, Math.round(((totalWindowSeconds - initialRemainingSeconds) * 100.0) / totalWindowSeconds)));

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
                            <button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-2 py-1"
                                style="font-size: 0.75rem;" data-bs-toggle="modal"
                                data-bs-target="#configCountdownModal" title="Ρύθμιση προεπισκόπησης countdown">
                                <i class="bi bi-sliders"></i>
                            </button>
                        </div>
                    </div>

                    <!-- Live Digital Timer -->
                    <div class="countdown-digits-row" id="countdownDigitsRow">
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

                    <!-- Exam Day Banner (when countdown reaches 00) -->
                    <div id="countdownZeroBanner"
                        class="d-none align-items-center gap-2 my-3 px-3 py-2 rounded-3 bg-success-subtle text-success border border-success-subtle fw-semibold">
                        <i class="bi bi-stars fs-5"></i>
                        <span>Η εξέταση είναι εδώ! Καλή επιτυχία στις υποψήφιες!</span>
                    </div>

                    <!-- Segmented Vertical Tick Bar -->
                    <div class="countdown-ticks" id="countdownTicksContainer"
                        aria-label="Πρόοδος προετοιμασίας εξεταστικής περιόδου">
                    </div>
                </div>

                <!-- Header & Action Button -->
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-3">
                    <div>
                        <h4 class="fw-bold mb-1 text-ballet">Προγραμματισμένες Εξεταστικές Συνεδρίες (ExamSession)</h4>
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
                            errMsg = "<strong>Σύγκρουση Αίθουσας Εξετάσεων:</strong> Υπάρχει ήδη προγραμματισμένη εξέταση στην ίδια αίθουσα την ίδια ημερομηνία και ώρα!";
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
                                <th>Φορέας (examBody)</th>
                                <th>Τμήμα (CourseGroup)</th>
                                <th>Ημερομηνία &amp; Ώρα</th>
                                <th>Αίθουσα (room)</th>
                                <th>Υποψήφιες (Exam Ready)</th>
                                <th>Κατάσταση (status)</th>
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
                                        String statusBadgeClass = "bg-primary-subtle text-primary border-primary-subtle";
                                        if ("Ολοκληρωμένη".equals(status)) {
                                            statusBadgeClass = "bg-success-subtle text-success border-success-subtle";
                                        } else if ("Εκκρεμεί".equals(status) || status.contains("Αναμονή")) {
                                            statusBadgeClass = "bg-warning-subtle text-warning-emphasis border-warning-subtle";
                                        }

                                        String examDateStr = (ex.getExamDate() != null) ? ex.getExamDate().format(dateFmt) : "—";
                                        String startTimeStr = (ex.getStartTime() != null) ? ex.getStartTime().format(timeFmt) : "--:--";
                                        String endTimeStr = (ex.getEndTime() != null) ? ex.getEndTime().format(timeFmt) : "--:--";
                                        String examCode = "#EX" + "-" + ex.getExamID();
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
                                        <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3 py-1">
                                            <i class="bi bi-people-fill me-1"></i><%= readyCnt %> / <%= totalCnt %> Έτοιμες
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge rounded-pill border <%= statusBadgeClass %> px-3 py-2">
                                            <%= escHtml(status) %>
                                        </span>
                                    </td>
                                    <td class="text-center text-nowrap">
                                        <form action="<%= ctx %>/exam-sessions" method="POST" class="d-inline">
                                            <input type="hidden" name="action" value="toggleStatus">
                                            <input type="hidden" name="examID" value="<%= ex.getExamID() %>">
                                            <button type="submit" class="btn btn-outline-ballet btn-sm rounded-circle me-1"
                                                title="Εναλλαγή Κατάστασης">
                                                <i class="bi bi-check2-square"></i>
                                            </button>
                                        </form>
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
                    Σύνδεση με Περίπτωση Χρήσης <strong>«extend» View Upcoming Exams &amp; Status</strong>: Οι
                    εξετάσεις που καταχωρούνται εδώ εμφανίζονται αυτόματα στην καρτέλα των μαθητριών που έχουν
                    αξιολογηθεί ως <em>Exam Ready</em>.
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
                    <h5 class="modal-title fw-bold text-ballet" id="addExamModalLabel">Προγραμματισμός Εξέτασης (ExamSession)</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <form action="<%= ctx %>/exam-sessions" method="POST">
                        <input type="hidden" name="action" value="addExam">

                        <div class="row g-3 mb-3">
                            <div class="col-sm-5">
                                <label for="examBodyInput" class="form-label small fw-semibold text-muted">Φορέας (examBody)</label>
                                <select class="form-select rounded-3" id="examBodyInput" name="examBody" required>
                                    <option value="RAD">RAD (Royal Academy)</option>
                                    <option value="ISTD">ISTD (Imperial Society)</option>
                                </select>
                            </div>
                            <div class="col-sm-7">
                                <label for="examGroupInput" class="form-label small fw-semibold text-muted">Τμήμα (CourseGroup)</label>
                                <select class="form-select rounded-3" id="examGroupInput" name="groupID" required>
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
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-sm-6">
                                <label for="examDateInput" class="form-label small fw-semibold text-muted">Ημερομηνία (examDate)</label>
                                <input type="date" class="form-control rounded-3" id="examDateInput" name="examDate" value="2026-12-21" required>
                            </div>
                            <div class="col-sm-6">
                                <label for="examTimeInput" class="form-label small fw-semibold text-muted">Ώρα (startTime - endTime)</label>
                                <select class="form-select rounded-3" id="examTimeInput" name="timeSlot" required>
                                    <option value="09:00-11:00">09:00 - 11:00</option>
                                    <option value="10:00-12:00">10:00 - 12:00</option>
                                    <option value="11:00-13:00">11:00 - 13:00</option>
                                    <option value="13:00-15:00" selected>13:00 - 15:00</option>
                                    <option value="14:00-16:00">14:00 - 16:00</option>
                                </select>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="examRoomInput" class="form-label small fw-semibold text-muted">Αίθουσα Διεξαγωγής (roomName)</label>
                            <select class="form-select rounded-3" id="examRoomInput" name="roomName" required>
                                <option value="Room 1 (Studio A)">Room 1 (Studio A)</option>
                                <option value="Room 2 (Studio B)">Room 2 (Studio B)</option>
                            </select>
                        </div>

                        <div class="d-grid">
                            <button type="submit" class="btn btn-ballet rounded-pill fw-semibold py-2">
                                <i class="bi bi-calendar-check me-1"></i> Καταχώρηση Εξεταστικής Συνεδρίας
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL 2: Ρύθμιση Countdown -->
    <div class="modal fade" id="configCountdownModal" tabindex="-1" aria-labelledby="configCountdownModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-sm">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <h6 class="modal-title fw-bold text-ballet" id="configCountdownModalLabel">Ρύθμιση Exam Period</h6>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label for="cdDaysInput" class="form-label small fw-semibold text-muted">Ημέρες μέχρι την εξέταση</label>
                        <input type="number" class="form-control rounded-3" id="cdDaysInput" min="0" max="120" value="<%= (int) (initialRemainingSeconds / 86400) %>">
                    </div>
                    <div class="mb-3">
                        <label for="cdPctInput" class="form-label small fw-semibold text-muted">Ποσοστό περιόδου (%)</label>
                        <input type="number" class="form-control rounded-3" id="cdPctInput" min="1" max="100" value="<%= initialPercent %>">
                    </div>
                    <div class="d-grid">
                        <button type="button" class="btn btn-ballet rounded-pill fw-semibold" data-bs-dismiss="modal"
                            onclick="applyCustomCountdown()">
                            Ενημέρωση Countdown
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        const TOTAL_TICKS = 44;
        const TOTAL_WINDOW_SECONDS = <%= totalWindowSeconds %>;
        let remainingSeconds = <%= initialRemainingSeconds %>;
        let currentPercentage = <%= initialPercent %>;
        let customCountdownMode = false;

        function renderCountdownTicks(percent) {
            const container = document.getElementById('countdownTicksContainer');
            if (!container) return;
            container.innerHTML = '';
            const filledCount = Math.round((percent / 100) * TOTAL_TICKS);
            for (let i = 0; i < TOTAL_TICKS; i++) {
                const tick = document.createElement('div');
                tick.className = 'countdown-tick' + (i < filledCount ? ' filled' : '');
                container.appendChild(tick);
            }
            document.getElementById('countdownPercentBadge').innerText = percent + '%';
        }

        function computeAutoPercent(remSec) {
            if (TOTAL_WINDOW_SECONDS <= 0) return 100;
            return Math.min(100, Math.max(0, Math.round(((TOTAL_WINDOW_SECONDS - remSec) / TOTAL_WINDOW_SECONDS) * 100)));
        }

        function updateTimerDisplay() {
            const digitsRow = document.getElementById('countdownDigitsRow');
            const zeroBanner = document.getElementById('countdownZeroBanner');

            if (remainingSeconds <= 0) {
                if (digitsRow) digitsRow.classList.add('d-none');
                if (zeroBanner) {
                    zeroBanner.classList.remove('d-none');
                    zeroBanner.classList.add('d-flex');
                }
                if (currentPercentage !== 100) {
                    currentPercentage = 100;
                    renderCountdownTicks(100);
                }
                return;
            }

            if (digitsRow) digitsRow.classList.remove('d-none');
            if (zeroBanner) {
                zeroBanner.classList.add('d-none');
                zeroBanner.classList.remove('d-flex');
            }

            const d = Math.floor(remainingSeconds / 86400);
            const h = Math.floor((remainingSeconds % 86400) / 3600);
            const m = Math.floor((remainingSeconds % 3600) / 60);
            const s = remainingSeconds % 60;

            document.getElementById('cdDays').innerText = String(d).padStart(2, '0');
            document.getElementById('cdHours').innerText = String(h).padStart(2, '0');
            document.getElementById('cdMinutes').innerText = String(m).padStart(2, '0');
            document.getElementById('cdSeconds').innerText = String(s).padStart(2, '0');

            remainingSeconds--;

            if (!customCountdownMode) {
                const autoPct = computeAutoPercent(remainingSeconds);
                if (autoPct !== currentPercentage) {
                    currentPercentage = autoPct;
                    renderCountdownTicks(currentPercentage);
                }
            }
        }

        function applyCustomCountdown() {
            const parsedDays = parseInt(document.getElementById('cdDaysInput').value, 10);
            const daysVal = isNaN(parsedDays) ? 0 : Math.max(0, parsedDays);
            const pctVal = Math.min(100, Math.max(1, parseInt(document.getElementById('cdPctInput').value, 10) || <%= initialPercent %>));
            remainingSeconds = (daysVal === 0) ? 0 : (daysVal * 86400) + (3 * 3600) + (11 * 60);
            currentPercentage = (daysVal === 0) ? 100 : pctVal;
            customCountdownMode = true;
            renderCountdownTicks(currentPercentage);
            updateTimerDisplay();
        }

        function filterByRoom() {
            const selectEl = document.getElementById('studioRoomSelect');
            if (!selectEl) return;
            const selectedRoom = selectEl.value;
            document.querySelectorAll('#examTableBody tr[data-room]').forEach(row => {
                row.style.display = (selectedRoom === 'ALL' || row.getAttribute('data-room') === selectedRoom) ? '' : 'none';
            });
        }

        renderCountdownTicks(currentPercentage);
        updateTimerDisplay();
        setInterval(updateTimerDisplay, 1000);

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
