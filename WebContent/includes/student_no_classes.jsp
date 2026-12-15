<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<div class="empty-state text-center py-5 px-3 mx-auto">
    <!-- Εικονίδιο -->
    <div class="es-badge mb-5">
        <i class="bi bi-journal-x" aria-hidden="true"></i>
    </div>

    <!-- Τίτλος & περιγραφή -->
    <h3 class="es-title fw-bold mb-3">Δεν είσαι εγγεγραμμένη σε κάποιο τμήμα</h3>
    <p class="es-text text-muted mb-4">
        Δεν υπάρχουν τμήματα σπουδών καταχωρημένα στο προφίλ σου για την τρέχουσα περίοδο.
        Μόλις η Γραμματεία ολοκληρώσει την εγγραφή σου, θα ενεργοποιηθούν αυτόματα οι παρακάτω λειτουργίες.
    </p>

    <!-- Τι θα ενεργοποιηθεί -->
    <div class="row g-3 mb-4 text-start">
        <div class="col-sm-6">
            <div class="es-feature">
                <span class="es-ico"><i class="bi bi-calendar-week" aria-hidden="true"></i></span>
                <div class="lh-sm">
                    <div class="fw-semibold small">Εβδομαδιαίο Πρόγραμμα</div>
                    <div class="text-muted" style="font-size: .78rem;">Ημέρες, ώρες &amp; αίθουσες</div>
                </div>
                <i class="bi bi-lock-fill es-lock" aria-hidden="true"></i>
            </div>
        </div>
        <div class="col-sm-6">
            <div class="es-feature">
                <span class="es-ico"><i class="bi bi-journal-check" aria-hidden="true"></i></span>
                <div class="lh-sm">
                    <div class="fw-semibold small">Ύλη, Πρόοδος &amp; Εξετάσεις</div>
                    <div class="text-muted" style="font-size: .78rem;">Κάλυψη RAD &amp; αξιολογήσεις</div>
                </div>
                <i class="bi bi-lock-fill es-lock" aria-hidden="true"></i>
            </div>
        </div>
    </div>

    <!-- Κατάσταση λογαριασμού -->
    <div class="d-inline-flex align-items-center gap-2 px-3 py-2 rounded-pill bg-light border border-secondary-subtle small text-muted mb-4 shadow-sm">
        <span class="spinner-grow spinner-grow-sm text-ballet" style="width: .6rem; height: .6rem;" aria-hidden="true"></span>
        <span>Κατάσταση λογαριασμού: <strong class="text-dark">RAD Student</strong> · Αναμονή εγγραφής</span>
    </div>

    <!-- Ενέργειες -->
    <div class="d-flex flex-wrap justify-content-center gap-3 pt-1">
        <a href="mailto:secretariat@balletarts.gr?subject=Εγγραφή%20σε%20Τμήμα%20Σπουδών%20-%20BalletNet"
           class="btn btn-ballet rounded-pill px-4 py-2 fw-semibold shadow-sm d-inline-flex align-items-center gap-2">
            <i class="bi bi-envelope"></i>
            <span>Επικοινωνία με Γραμματεία</span>
        </a>

        <a href="<%= request.getContextPath() + emptyStateRefreshPath %>"
           class="btn btn-outline-secondary rounded-pill px-4 py-2 fw-semibold d-inline-flex align-items-center gap-2">
            <i class="bi bi-arrow-clockwise"></i>
            <span>Ανανέωση δεδομένων</span>
        </a>
    </div>
</div>