<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Unhandled JSP exceptions are forwarded internally to this common error page. --%>
<%@ page import="balletnet.models.User, balletnet.models.Teacher, balletnet.models.SyllabusProgress, balletnet.models.CourseGroup, java.util.List, java.util.Set" %>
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

if (request.getAttribute("course_data") == null) {
	response.sendRedirect(request.getContextPath() + "/class-progress");
	return;
}

CourseGroup currentGroup = (CourseGroup) request.getAttribute("currentGroup");
List<CourseGroup> groups = (List<CourseGroup>) request.getAttribute("teacherGroups");
Integer totalStudents = (Integer) request.getAttribute("totalStudents");
Integer groupStudentsCount = (Integer) request.getAttribute("groupStudentsCount");
Set<String> roomsSet = (Set<String>) request.getAttribute("rooms");
Integer teacherGroupsSize = (groups != null) ? groups.size() : 0;

List<SyllabusProgress> syllabusHistory = (List<SyllabusProgress>) request.getAttribute("syllabusHistory");
SyllabusProgress latestSyllabusProgress = (SyllabusProgress) request.getAttribute("latestSyllabusProgress");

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

int barrePct = (latestSyllabusProgress != null) ? (int) latestSyllabusProgress.getBarrePercentage() : 0;
int centrePct = (latestSyllabusProgress != null) ? (int) latestSyllabusProgress.getCentrePercentage() : 0;
int allegroPct = (latestSyllabusProgress != null) ? (int) latestSyllabusProgress.getAllegroPercentage() : 0;
int pointePct = (latestSyllabusProgress != null) ? (int) latestSyllabusProgress.getPointePercentage() : 0;
int overallPct = (latestSyllabusProgress != null) ? (int) Math.round(latestSyllabusProgress.calculateCompletion()) : 0;
String latestDailyLog = (latestSyllabusProgress != null && latestSyllabusProgress.getDailyLog() != null)
        ? latestSyllabusProgress.getDailyLog() : "";
%>

<!DOCTYPE html>
<html lang="el">

<head>
    <%@ include file="../includes/header.jsp" %>
    <title>Update Class Progress - Ballet Net</title>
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
                        <a class="nav-link active" href="<%=request.getContextPath()%>/class-progress">
                            <i class="bi bi-journal-check me-1 me-md-2"></i>Πρόοδος ύλης τμήματος<span class="d-none d-md-inline"> (Update Class Progress)</span>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<%=request.getContextPath()%>/student-progress">
                            <i class="bi bi-people-fill me-1 me-md-2"></i>Αξιολόγηση μαθητριών<span class="d-none d-md-inline"> (Update Personal Student Progress)</span>
                        </a>
                    </li>
                </ul>

                <!-- ΠΕΡΙΕΧΟΜΕΝΟ: UPDATE CLASS PROGRESS -->
                <div>
                    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
                        <div>
                            <%
                            String rawLevel = (currentGroup != null) ? currentGroup.getLevel() : "Intermediate Foundation";
                            String displayLevel = rawLevel.replaceAll("\\s*\\(.*\\)", "").trim();
                            %>

                            <h4 class="fw-bold mb-1 text-ballet">Διδακτέα ύλη: <%= displayLevel %></h4>
                            <p class="text-muted small mb-0">Ενημερώστε το ποσοστό κάλυψης ανά ενότητα της επίσημης ύλης RAD.</p>
                        </div>
                        <div class="d-flex flex-wrap align-items-center gap-2 syllabus-summary-bar">
                            <span class="badge bg-light text-dark border px-3 py-2 rounded-pill fs-6 shadow-sm">
                                Συνολική κάλυψη: <strong class="text-ballet ms-1" id="overallProgress"><%= overallPct %>%</strong>
                            </span>
                            <button type="button" class="btn btn-outline-ballet btn-sm rounded-pill px-3 fw-semibold shadow-sm"
                                data-bs-toggle="modal" data-bs-target="#syllabusHistoryModal">
                                <i class="bi bi-clock-history me-1"></i> Ιστορικό<span class="d-none d-md-inline"> Ύλης Τμήματος</span>
                            </button>
                        </div>
                    </div>

                    <%
                        boolean hasStudents = (groupStudentsCount != null && groupStudentsCount > 0);
                        String disabledAttr = hasStudents ? "" : "disabled";
                    %>

                    <% if (!hasStudents) { %>
                        <div class="alert alert-light border d-flex align-items-center rounded-3 py-3 px-4 mb-4 shadow-sm" role="alert">
                            <i class="bi bi-info-circle-fill text-ballet me-3 fs-5"></i>
                            <span class="text-muted fw-medium">Δεν υπάρχουν εγγεγραμμένοι μαθητές στο συγκεκριμένο τμήμα. Δεν είναι δυνατή η μεταβολή της προόδου ύλης.</span>
                        </div>
                    <% } %>

                    <form id="classProgressForm" action="<%=request.getContextPath()%>/class-progress" method="POST" class="m-0">
                        <input type="hidden" name="groupID" value="<%= (currentGroup != null) ? currentGroup.getGroupID() : "" %>">
                        <div class="row g-4 mb-4">
                            <div class="col-md-6">
                                <div class="d-flex justify-content-between mb-1">
                                    <label for="barreRange" class="form-label fw-semibold mb-0">1. Barre Work <span class="text-muted fw-normal small d-block">Pliés, Battements</span></label>
                                    <span class="fw-bold text-ballet" id="valBarre"><%= barrePct %></span>
                                </div>
                                <input type="range" <%= disabledAttr %> name="barrePct" class="syllabus-slider" min="0" max="100" value="<%= barrePct %>" id="barreRange">
                            </div>

                            <div class="col-md-6">
                                <div class="d-flex justify-content-between mb-1">
                                    <label for="centreRange" class="form-label fw-semibold mb-0">2. Port de Bras & Centre <span class="text-muted fw-normal small d-block">Κέντρο & ισορροπίες</span></label>
                                    <span class="fw-bold text-ballet" id="valCentre"><%= centrePct %></span>
                                </div>
                                <input type="range" <%= disabledAttr %> name="centrePct" class="syllabus-slider" min="0" max="100" value="<%= centrePct %>" id="centreRange">
                            </div>

                            <div class="col-md-6">
                                <div class="d-flex justify-content-between mb-1">
                                    <label for="allegroRange" class="form-label fw-semibold mb-0">3. Allegro & Pirouettes <span class="text-muted fw-normal small d-block">Άλματα, στροφές & enchaînements</span></label>
                                    <span class="fw-bold text-ballet" id="valAllegro"><%= allegroPct %></span>
                                </div>
                                <input type="range" <%= disabledAttr %> name="allegroPct" class="syllabus-slider" min="0" max="100" value="<%= allegroPct %>" id="allegroRange">
                            </div>

                            <div class="col-md-6">
                                <div class="d-flex justify-content-between mb-1">
                                    <label for="pointeRange" class="form-label fw-semibold mb-0">4. Pointe Work <span class="text-muted fw-normal small d-block">Εισαγωγή στις πουέντ</span></label>
                                    <span class="fw-bold text-ballet" id="valPointe"><%= pointePct %></span>
                                </div>
                                <input type="range" <%= disabledAttr %> name="pointePct" class="syllabus-slider" min="0" max="100" value="<%= pointePct %>" id="pointeRange">
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="classNotes" class="form-label fw-semibold">
                                <i class="bi bi-journal-text text-ballet me-1"></i>Ημερολόγιο διδασκαλίας / παρατηρήσεις τμήματος
                            </label>
                            <textarea <%= disabledAttr %> class="form-control rounded-3" id="classNotes" name="dailyLog" rows="3" placeholder="π.χ. Ιδιαίτερη έμφαση στο échappé sur les pointes και στις ισορροπίες στο fondu."><%= latestDailyLog %></textarea>
                        </div>

                        <%
                        String successParam = request.getParameter("success");
                        if ("true".equals(successParam)) {
                        %>
                            <div id="alertTab1" class="alert alert-success d-flex align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm" role="alert">
                                <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                                <span>Η πρόοδος της διδακτέας ύλης αποθηκεύτηκε επιτυχώς!</span>
                            </div>
                        <%
                        } else if ("false".equals(successParam)) {
                        %>
                            <div id="alertTab1" class="alert alert-info d-flex align-items-center rounded-3 py-2 px-3 mb-3 border-0 shadow-sm" role="alert">
                                <i class="bi bi-info-circle-fill me-2 fs-5"></i>
                                <span>Δεν εντοπίστηκαν αλλαγές στην πρόοδο της ύλης.</span>
                            </div>
                        <%
                        }
                        %>

                        <button type="submit" <%= disabledAttr %> class="btn btn-ballet rounded-pill px-4 fw-semibold shadow-sm">
                            <i class="bi bi-cloud-arrow-up me-1"></i> Αποθήκευση προόδου ύλης
                        </button>
                    </form>
                </div>
            <% } %>
            </div>
        </div>
    </div>

    <!-- MODAL: Ιστορικό Ύλης Τμήματος (View Class Progress History) -->
    <div class="modal fade" id="syllabusHistoryModal" tabindex="-1" aria-labelledby="syllabusHistoryModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-0 pb-0">
                    <div>
                        <h5 class="modal-title fw-bold text-ballet" id="syllabusHistoryModalLabel">
                            <i class="bi bi-clock-history me-2"></i>Ιστορικό Ύλης Τμήματος
                        </h5>
                        <p class="text-muted small mb-0" id="syllabusHistorySubtitle"><%= (currentGroup != null) ? currentGroup.getLevel() : "" %></p>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="table-responsive border rounded-3 history-table-wrap">
                        <table class="table table-hover align-middle mb-0 small history-table">
                            <thead class="table-light">
                                <tr>
                                    <th class="ps-3">Ημερομηνία (loggedAt)</th>
                                    <th class="text-center">Διδάσκουσα</th>
                                    <th class="text-center">Συνολική Κάλυψη</th>
                                    <th>Σημειώσεις Διδασκαλίας (dailyLog)</th>
                                </tr>
                            </thead>
                            <tbody id="syllabusHistoryTableBody">
                                <% 
                                if (syllabusHistory == null || syllabusHistory.isEmpty()) {
                                %>
                                    <tr>
                                        <td colspan="4" class="text-center text-muted py-4">
                                            <i class="bi bi-clock-history me-1"></i> Δεν υπάρχει ακόμη καταχωρημένο ιστορικό ύλης για το συγκεκριμένο τμήμα.
                                        </td>
                                    </tr>
                                <%
                                } else {
                                    java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                                    for (SyllabusProgress sp : syllabusHistory) {
                                        String spTeacher = (sp.getTeacher() != null)
                                                ? sp.getTeacher().getFullName()
                                                : "—";
                                        String spNotes = (sp.getDailyLog() != null && !sp.getDailyLog().trim().isEmpty())
                                                ? sp.getDailyLog()
                                                : "—";
                                %>
                                    <tr>
                                        <td class="ps-3 fw-semibold text-nowrap"><%= (sp.getLoggedAt() != null) ? sp.getLoggedAt().format(dtf) : "-" %></td>
                                        <td class="text-center"><%= spTeacher %></td>
                                        <td class="text-center"><span class="badge bg-ballet rounded-pill"><%= Math.round(sp.getCompletionPercentage()) %>%</span></td>
                                        <td class="text-muted comments-col"><%= spNotes %></td>
                                    </tr>
                                <%
                                    }
                                }
                                %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap Bundle JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        // Sliders με δυναμικό μωβ γέμισμα
        const sliders = ['barre:valBarre', 'centre:valCentre', 'allegro:valAllegro', 'pointe:valPointe'].map(pair => {
            const [name, valId] = pair.split(':');
            return { el: document.getElementById(name + 'Range'), val: document.getElementById(valId) };
        });

        const classNotesEl = document.getElementById('classNotes');
        const progressForm = document.getElementById('classProgressForm');

        const initialState = {
            values: sliders.map(s => s.el ? s.el.value : '0'),
            notes: classNotesEl ? classNotesEl.value : ''
        };
        let isSubmitting = false;

        function hasUnsavedChanges() {
            if (isSubmitting) return false;
            const slidersChanged = sliders.some((s, idx) => s.el && s.el.value !== initialState.values[idx]);
            const notesChanged = classNotesEl && classNotesEl.value !== initialState.notes;
            return slidersChanged || notesChanged;
        }

        function updateSlider(s) {
            if (!s.el) return;
            const v = s.el.value;
            s.val.innerText = v + '%';
            s.el.style.background = 'linear-gradient(to right, #8B5A83 ' + v + '%, #dee2e6 ' + v + '%)';
            calculateOverall();
        }

        function calculateOverall() {
            const total = sliders.reduce((sum, s) => sum + (s.el ? parseInt(s.el.value) : 0), 0);
            document.getElementById('overallProgress').innerText = Math.round(total / sliders.length) + '%';
        }

        sliders.forEach(s => {
            if (s.el) {
                updateSlider(s);

                let valueBeforeTouch = s.el.value;
                let touchStartX = 0;
                let touchStartY = 0;
                let isVerticalScroll = false;

                s.el.addEventListener('touchstart', (e) => {
                    valueBeforeTouch = s.el.value;
                    isVerticalScroll = false;
                    if (e.touches && e.touches.length > 0) {
                        touchStartX = e.touches[0].clientX;
                        touchStartY = e.touches[0].clientY;
                    }
                }, { passive: true });

                s.el.addEventListener('touchmove', (e) => {
                    if (e.touches && e.touches.length > 0) {
                        const dx = Math.abs(e.touches[0].clientX - touchStartX);
                        const dy = Math.abs(e.touches[0].clientY - touchStartY);
                        if (dy > dx && dy > 6) {
                            isVerticalScroll = true;
                            s.el.value = valueBeforeTouch;
                            updateSlider(s);
                        }
                    }
                }, { passive: true });

                s.el.addEventListener('input', () => {
                    if (isVerticalScroll) {
                        s.el.value = valueBeforeTouch;
                    }
                    updateSlider(s);
                });
            }
        });

        if (progressForm) {
            progressForm.addEventListener('submit', () => {
                isSubmitting = true;
            });
        }

        window.addEventListener('beforeunload', (e) => {
            if (hasUnsavedChanges()) {
                e.preventDefault();
                e.returnValue = '';
            }
        });

        window.addEventListener('DOMContentLoaded', () => {
            const alertBox = document.getElementById('alertTab1');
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