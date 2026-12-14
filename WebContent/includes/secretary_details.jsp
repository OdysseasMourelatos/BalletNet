<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <% String secFullName=secretary.getFullName(); String secInitials=secretary.getInitials(); String
        secEmail=secretary.getEmail(); String secCode=secretary.getFormattedSecretaryCode(); Integer
        sessionsCountAttr=(Integer) request.getAttribute("sessionsCount"); Integer examsCountAttr=(Integer)
        request.getAttribute("examsCount"); Integer studentsCountAttr=(Integer) request.getAttribute("studentsCount");
        Integer teachersCountAttr=(Integer) request.getAttribute("teachersCount"); Integer groupsCountAttr=(Integer)
        request.getAttribute("groupsCount"); int displaySessions=(sessionsCountAttr !=null) ? sessionsCountAttr : 0; int
        displayExams=(examsCountAttr !=null) ? examsCountAttr : 0; int displayStudents=(studentsCountAttr !=null) ?
        studentsCountAttr : 0; int displayTeachers=(teachersCountAttr !=null) ? teachersCountAttr : 0; int
        displayGroups=(groupsCountAttr !=null) ? groupsCountAttr : 0; %>

        <!-- Responsive Navbar -->
        <nav class="navbar navbar-light bg-light mb-4 shadow-sm py-2">
            <div class="container-fluid px-3 px-md-5 d-flex justify-content-between align-items-center flex-nowrap">
                <a class="navbar-brand fs-3 fs-md-2 fw-bold d-flex align-items-center text-ballet m-0"
                    href="<%=request.getContextPath()%>/BalletNet/WebContent/home.jsp">
                    <img src="<%=request.getContextPath()%>/BalletNet/WebContent/photos/BalletArts.png"
                        alt="Ballet Arts Logo" height="48" class="me-2 me-md-3">
                    Ballet Net
                </a>

                <div class="d-flex align-items-center gap-2">
                    <!-- Profile Trigger -->
                    <button type="button" class="profile-trigger d-flex align-items-center" data-bs-toggle="offcanvas"
                        data-bs-target="#profileOffcanvas" aria-controls="profileOffcanvas" title="Προβολή προφίλ">
                        <div class="d-none d-md-block text-end me-2">
                            <span class="d-block fw-bold text-dark lh-sm">
                                <%= secFullName %>
                            </span>
                            <span class="badge bg-ballet px-2 py-1" style="font-size: 0.75rem;">Secretary &amp; Operations</span>
                        </div>
                        <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold shadow-sm"
                            style="width: 44px; height: 44px; font-size: 1.1rem;">
                            <%= secInitials %>
                        </div>
                    </button>

                    <!-- Κουμπί Εξόδου -->
                    <a href="<%=request.getContextPath()%>/BalletNet/WebContent/logout.jsp"
                        class="btn btn-outline-danger rounded-pill px-3 py-1 fw-semibold ms-1" title="Αποσύνδεση">
                        <i class="bi bi-box-arrow-right me-md-1"></i> <span class="d-none d-sm-inline">Έξοδος</span>
                    </a>
                </div>
            </div>
        </nav>

        <!-- Profile Offcanvas -->
        <div class="offcanvas offcanvas-end" tabindex="-1" id="profileOffcanvas"
            aria-labelledby="profileOffcanvasLabel">
            <div class="offcanvas-header">
                <h5 class="offcanvas-title fw-bold text-ballet" id="profileOffcanvasLabel">Προφίλ Γραμματείας</h5>
                <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
            </div>
            <div class="offcanvas-body">
                <div class="text-center mb-4">
                    <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center mx-auto mb-3 fw-bold avatar-lg">
                        <%= secInitials %>
                    </div>
                    <h5 class="fw-bold mb-1">
                        <%= secFullName %>
                    </h5>
                    <p class="text-muted small mb-0">
                        <%= secEmail %>
                    </p>
                </div>

                <ul class="list-group list-group-flush small">
                    <li class="list-group-item px-0 d-flex align-items-center">
                        <i class="bi bi-building-gear text-ballet fs-5 me-3"></i>
                        <div>
                            <span class="text-muted d-block">Ρόλος Συστήματος</span>
                            <span class="fw-semibold">Διοικητική Οργάνωση &amp; Πρόγραμμα</span>
                        </div>
                    </li>
                    <li class="list-group-item px-0 d-flex align-items-center">
                        <i class="bi bi-door-open text-ballet fs-5 me-3"></i>
                        <div>
                            <span class="text-muted d-block">Εποπτεία Αιθουσών</span>
                            <span class="fw-semibold">Room 1 (Studio A), Room 2 (Studio B)</span>
                        </div>
                    </li>
                    <li class="list-group-item px-0 d-flex align-items-center">
                        <i class="bi bi-award text-ballet fs-5 me-3"></i>
                        <div>
                            <span class="text-muted d-block">Εξεταστικοί Φορείς</span>
                            <span class="fw-semibold">RAD &amp; ISTD Certified Center</span>
                        </div>
                    </li>
                    <li class="list-group-item px-0 d-flex align-items-center">
                        <i class="bi bi-shield-check text-ballet fs-5 me-3"></i>
                        <div>
                            <span class="text-muted d-block">Κωδικός Γραμματείας</span>
                            <span class="fw-semibold">
                                <%= secCode %>
                            </span>
                        </div>
                    </li>
                </ul>
            </div>
        </div>

        <!-- Main Workspace -->
        <div class="container mb-5">
            <div class="card border-0 shadow-sm rounded-4 overflow-hidden">

                <!-- Profile band -->
                <div class="profile-band p-4 p-md-4">
                    <div class="d-flex flex-column flex-lg-row align-items-lg-center gap-4">

                        <div class="d-flex align-items-center gap-3 flex-grow-1">
                            <div class="bg-ballet rounded-circle text-white d-flex align-items-center justify-content-center fw-bold flex-shrink-0 avatar-lg">
                                <%= secInitials %>
                            </div>
                            <div>
                                <h4 class="fw-bold mb-1" style="font-family: 'Playfair Display', serif;">
                                    <%= secFullName %>
                                </h4>
                                <div class="d-flex flex-wrap gap-2 mt-2">
                                    <% if ("users".equals(activeSecPage)) { %>
                                        <span class="stat-chip"><i class="bi bi-people me-1 text-ballet"></i><strong>
                                                <%= displayStudents %>
                                            </strong> Μαθήτριες</span>
                                        <span class="stat-chip"><i class="bi bi-person-badge me-1 text-ballet"></i><strong>
                                                <%= displayTeachers %>
                                            </strong> Διδάσκουσες</span>
                                        <span class="stat-chip"><i class="bi bi-collection me-1 text-ballet"></i><strong>
                                                <%= displayGroups %>
                                            </strong> Ενεργά Τμήματα</span>
                                    <% } else { %>
                                        <span class="stat-chip"><i class="bi bi-door-open me-1 text-ballet"></i><strong>2</strong>
                                            Αίθουσες (Studio A &amp; B)</span>
                                        <span class="stat-chip"><i class="bi bi-calendar-week me-1 text-ballet"></i><strong>
                                                <%= displaySessions %>
                                            </strong> Ενεργές ώρες</span>
                                        <span class="stat-chip"><i class="bi bi-patch-check me-1 text-ballet"></i><strong>
                                                <%= displayExams %>
                                            </strong> Εξεταστικές συνεδρίες</span>
                                    <% } %>
                                </div>
                            </div>
                        </div>

                        <!-- Φίλτρο (Αίθουσα ή Ρόλος) -->
                        <div class="flex-shrink-0 group-selector-wrap" style="min-width: 260px;">
                            <% if ("users".equals(activeSecPage)) { %>
                                <label for="roleFilterSelect" class="form-label small fw-semibold text-muted mb-1">
                                    <i class="bi bi-funnel me-1 text-ballet"></i>Προβολή ρόλου
                                </label>
                                <select class="form-select rounded-pill fw-semibold border-secondary-subtle"
                                    id="roleFilterSelect" onchange="filterUsersTable()">
                                    <option value="ALL" selected>Όλοι οι χρήστες (Μαθήτριες &amp; Διδάσκουσες)</option>
                                    <option value="STUDENT">Μαθήτριες (Student)</option>
                                    <option value="TEACHER">Διδακτικό Προσωπικό (Teacher)</option>
                                </select>
                            <% } else { %>
                                <label for="studioRoomSelect" class="form-label small fw-semibold text-muted mb-1">
                                    <i class="bi bi-funnel me-1 text-ballet"></i>Προβολή αίθουσας
                                </label>
                                <select class="form-select rounded-pill fw-semibold border-secondary-subtle"
                                    id="studioRoomSelect" onchange="filterByRoom()">
                                    <option value="ALL" selected>Όλες οι αίθουσες (Room 1 &amp; Room 2)</option>
                                    <option value="Room 1">Room 1 (Studio A - Classical)</option>
                                    <option value="Room 2">Room 2 (Studio B - Contemporary/ISTD)</option>
                                </select>
                            <% } %>
                        </div>
                    </div>
                </div>

                <div class="card-body p-4 p-md-5">

                    <!-- Navigation Pills ανάμεσα στις 3 σελίδες της Γραμματείας -->
                    <div class="pill-tabs-carousel d-print-none" id="secretaryNavWrapper">
                        <ul class="nav nav-pills nav-justified pill-tabs gap-2 gap-md-3 mb-4" id="secretaryNav">
                            <li class="nav-item">
                                <a class="nav-link rounded-pill <%= "schedule".equals(activeSecPage) ? "active" : "" %>" href="<%= ctx %>/schedule">
                                    <i class="bi bi-calendar3 me-2"></i>Διαχείριση ωρολογίου προγράμματος
                                </a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link rounded-pill <%= "exams".equals(activeSecPage) ? "active" : "" %>" href="<%= ctx %>/exam-sessions">
                                    <i class="bi bi-award me-2"></i>Διαχείριση εξεταστικών περιόδων
                                </a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link rounded-pill <%= "users".equals(activeSecPage) ? "active" : "" %>" href="<%= ctx %>/users-enrollments">
                                    <i class="bi bi-people-fill me-2"></i>Διαχείριση χρηστών &amp; εγγραφών
                                </a>
                            </li>
                        </ul>
                        <button type="button" class="btn pill-tab-toggle d-md-none" id="toggleSecretaryTabsBtn"
                            aria-expanded="false" aria-controls="secretaryNav"
                            title="Εμφάνιση όλων των ενοτήτων" aria-label="Εμφάνιση όλων των ενοτήτων">
                            <i class="bi bi-chevron-down"></i>
                        </button>
                    </div>

                    <script>
                        (function () {
                            const wrapper = document.getElementById('secretaryNavWrapper');
                            const toggleBtn = document.getElementById('toggleSecretaryTabsBtn');
                            if (!wrapper || !toggleBtn) return;

                            toggleBtn.addEventListener('click', function () {
                                const expanded = wrapper.classList.toggle('is-expanded');
                                toggleBtn.setAttribute('aria-expanded', String(expanded));
                            });
                        })();
                    </script>

