'use strict';

let rosterByGroup = {};
let completedByGroup = {};
let recipientEmails = [];
let activeGroupId = null;

function loadSchedulePageData() {
    const dataEl = document.getElementById('schedulePageData');
    if (!dataEl) return;
    try {
        const parsed = JSON.parse(dataEl.textContent);
        rosterByGroup = parsed.rosterByGroup || {};
        completedByGroup = parsed.completedByGroup || {};
        recipientEmails = parsed.emails || [];
    } catch (err) {
        console.error('Failed to parse schedulePageData JSON:', err);
    }
}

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

function initEditSessionModal() {
    document.querySelectorAll('.edit-session-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const idEl = document.getElementById('editSessionIdInput');
            const dayEl = document.getElementById('editSessionDay');
            const timeEl = document.getElementById('editSessionTime');
            const roomEl = document.getElementById('editSessionRoom');
            const groupEl = document.getElementById('editSessionGroup');
            const teacherEl = document.getElementById('editSessionTeacher');
            const isSubEl = document.getElementById('editSessionIsSub');

            if (idEl) idEl.value = btn.dataset.sessionId || '';
            if (dayEl) dayEl.value = btn.dataset.day || '';
            if (roomEl) roomEl.value = btn.dataset.room || '';
            if (groupEl) groupEl.value = btn.dataset.groupId || '';
            if (teacherEl) teacherEl.value = btn.dataset.teacherId || '';
            if (isSubEl) isSubEl.checked = btn.dataset.isSub === 'true';

            if (timeEl) {
                const slot = btn.dataset.time || '';
                if (slot && !Array.from(timeEl.options).some(opt => opt.value === slot)) {
                    const extraOpt = document.createElement('option');
                    extraOpt.value = slot;
                    extraOpt.textContent = slot.replace('-', ' - ');
                    timeEl.appendChild(extraOpt);
                }
                timeEl.value = slot;
            }
        });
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

function buildScheduleEmailBody() {
    const rows = document.querySelectorAll('#scheduleTableBody tr[data-room]');
    if (rows.length === 0) {
        return 'Αγαπητές δασκάλες και μαθήτριες,\n\nΔεν υπάρχουν αυτή τη στιγμή προγραμματισμένα μαθήματα.\n\nΜε εκτίμηση,\nΗ Γραμματεία της Σχολής BalletNet';
    }

    const lines = [];
    rows.forEach(row => {
        const cells = row.querySelectorAll('td');
        if (cells.length < 6) return;
        const day = cells[1].querySelector('div')?.innerText.trim() || '';
        const time = cells[1].querySelector('span')?.innerText.trim() || '';
        const room = cells[2].innerText.trim();
        const group = cells[3].querySelector('div')?.innerText.trim() || '';
        const teacher = cells[4].innerText.trim();
        lines.push(`• ${day} (${time}) | ${room} | Τμήμα: ${group} | Διδάσκουσα: ${teacher}`);
    });

    return 'Αγαπητές δασκάλες και μαθήτριες,\n\n' +
        'Σας ενημερώνουμε για το εβδομαδιαίο ωρολόγιο πρόγραμμα της σχολής μας:\n\n' +
        lines.join('\n') +
        '\n\nΓια οποιαδήποτε διευκρίνιση, επικοινωνήστε με τη γραμματεία.\n\nΜε εκτίμηση,\nΗ Γραμματεία της Σχολής BalletNet';
}

function triggerBroadcastNotification() {
    const box = document.getElementById('broadcastAlert');
    const msgSpan = box ? box.querySelector('span') : null;

    const subject = 'Ενημέρωση Ωρολογίου Προγράμματος Σχολής - BalletNet';
    const body = buildScheduleEmailBody();
    const bcc = recipientEmails.join(',');

    const mailtoUrl = `mailto:?bcc=${encodeURIComponent(bcc)}&subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;

    if (msgSpan) {
        msgSpan.innerText = recipientEmails.length > 0
            ? `Άνοιξε το email υπενθύμισης με ${recipientEmails.length} παραλήπτες (δασκάλες & μαθήτριες) σε κρυφή κοινοποίηση!`
            : 'Άνοιξε το πρόγραμμα email με προσυμπληρωμένο το εβδομαδιαίο ωρολόγιο πρόγραμμα!';
    }

    if (box) {
        box.classList.replace('d-none', 'd-flex');
        setTimeout(() => box.classList.replace('d-flex', 'd-none'), 5000);
    }

    window.location.href = mailtoUrl;
}

window.addEventListener('DOMContentLoaded', () => {
    loadSchedulePageData();
    initEditSessionModal();

    const okBox = document.getElementById('serverSuccessAlert');
    if (okBox) {
        setTimeout(() => {
            okBox.style.transition = 'opacity 0.6s ease';
            okBox.style.opacity = '0';
            setTimeout(() => okBox.remove(), 600);
        }, 4500);
    }
});
