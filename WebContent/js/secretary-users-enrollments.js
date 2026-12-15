'use strict';

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function filterUsersTable() {
    const roleFilter = document.getElementById('roleFilterSelect').value;
    const groupFilter = document.getElementById('groupFilterSelect').value;
    const query = document.getElementById('userSearchInput').value.trim().toLowerCase();

    let visibleCount = 0;
    document.querySelectorAll('#usersTableBody tr').forEach(row => {
        const rowRole = row.getAttribute('data-role');
        const rowGroupsRaw = row.getAttribute('data-groups') || '';
        const rowGroups = rowGroupsRaw ? rowGroupsRaw.split(',') : [];
        const rowSearch = row.getAttribute('data-search') || '';

        let visible = true;
        if (roleFilter !== 'ALL' && rowRole !== roleFilter) visible = false;
        if (groupFilter === 'UNASSIGNED') {
            if (rowGroups.length > 0) visible = false;
        } else if (groupFilter !== 'ALL') {
            if (!rowGroups.includes(groupFilter)) visible = false;
        }
        if (query && !rowSearch.includes(query)) visible = false;

        row.style.display = visible ? '' : 'none';
        if (visible) visibleCount++;
    });

    document.getElementById('emptyFilterRow').classList.toggle('d-none', visibleCount > 0);
}

function toggleRoleSpecificFields() {
    const role = document.getElementById('newUserRole').value;
    const ageBox = document.getElementById('studentAgeGroup');
    const specBox = document.getElementById('teacherSpecGroup');
    const ageInput = document.getElementById('newStudentAge');
    const specInput = document.getElementById('newTeacherSpec');

    if (role === 'STUDENT') {
        ageBox.classList.remove('d-none');
        specBox.classList.add('d-none');
        ageInput.required = true;
        specInput.required = false;
    } else {
        ageBox.classList.add('d-none');
        specBox.classList.remove('d-none');
        ageInput.required = false;
        specInput.required = true;
    }
}

function resetCreateUserForm() {
    document.getElementById('createUserForm').reset();
    document.getElementById('newUserRole').value = 'STUDENT';
    document.getElementById('newStudentAge').value = '14';
    toggleRoleSpecificFields();
}

function openAssignModal(preselectedKey) {
    const select = document.getElementById('assignUserSelect');
    if (preselectedKey) select.value = preselectedKey;
    updateAssignModalContext();
    bootstrap.Modal.getOrCreateInstance(document.getElementById('assignGroupModal')).show();
}

function updateAssignModalContext() {
    const val = document.getElementById('assignUserSelect').value || '';
    const isStudent = val.startsWith('STUDENT:');
    document.getElementById('enrollmentDatePreviewBox').classList.toggle('d-none', !isStudent);
    document.getElementById('assignSubmitBtn').innerHTML = isStudent
        ? '<i class="bi bi-check2-circle me-1"></i> Εγγραφή Μαθήτριας σε Τμήμα'
        : '<i class="bi bi-check2-circle me-1"></i> Ανάθεση Διδάσκουσας σε Τμήμα';
}

function requestRemovalFromBtn(btn) {
    requestRemoval(
        btn.dataset.userType,
        btn.dataset.entityId,
        btn.dataset.groupId,
        btn.dataset.fullName || '',
        btn.dataset.groupName || ''
    );
}

function requestRemoval(userType, entityID, groupID, fullName, groupName) {
    document.getElementById('removeUserType').value = userType;
    document.getElementById('removeEntityID').value = entityID;
    document.getElementById('removeGroupID').value = groupID;

    const msgEl = document.getElementById('unenrollConfirmMessage');
    const noteEl = document.getElementById('unenrollStudentNote');
    const safeName = escapeHtml(fullName);
    const safeGroup = escapeHtml(groupName);

    if (userType === 'STUDENT') {
        msgEl.innerHTML = 'Θέλετε να αποεγγράψετε τη μαθήτρια <strong>' + safeName + '</strong> από το τμήμα <strong>' + safeGroup + '</strong>;';
        noteEl.classList.remove('d-none');
    } else {
        msgEl.innerHTML = 'Θέλετε να αφαιρέσετε την ανάθεση της διδάσκουσας <strong>' + safeName + '</strong> από το τμήμα <strong>' + safeGroup + '</strong>;';
        noteEl.classList.add('d-none');
    }
    bootstrap.Modal.getOrCreateInstance(document.getElementById('confirmUnenrollModal')).show();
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
