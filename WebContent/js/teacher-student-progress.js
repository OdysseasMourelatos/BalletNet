'use strict';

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

document.addEventListener('DOMContentLoaded', () => {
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

    const alertBox = document.getElementById('detailAlertBox');
    if (alertBox) {
        setTimeout(() => {
            alertBox.style.transition = 'opacity 0.6s ease';
            alertBox.style.opacity = '0';
            setTimeout(() => alertBox.remove(), 600);
        }, 5000);
    }
});