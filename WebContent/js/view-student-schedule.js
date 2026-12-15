'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const printBtn = document.getElementById('printSchedule');
    if (printBtn) {
        printBtn.addEventListener('click', () => window.print());
    }

    const daySelect = document.getElementById('daySelect');
    const classSelect = document.getElementById('classSelect');

    // Χωρίς εγγραφή δεν υπάρχουν φίλτρα ούτε κάρτες
    if (daySelect && classSelect) {
        const scheduleRows = [...document.querySelectorAll('#scheduleWrapper article')];
        const scheduleWrapper = document.getElementById('scheduleWrapper');
        const emptySchedule = document.getElementById('emptySchedule');
        const scheduleCount = document.getElementById('scheduleCount');
        const resetFiltersBtn = document.getElementById('resetFilters');

        function filterSchedule() {
            let count = 0;

            scheduleRows.forEach(row => {
                const classMatch = classSelect.value === 'all' || row.dataset.class === classSelect.value;
                const dayMatch = daySelect.value === 'all' || row.dataset.day === daySelect.value;
                const visible = classMatch && dayMatch;
                row.classList.toggle('d-none', !visible);
                if (visible) count++;
            });

            const useTwoCols = (count === 2 || count === 4);
            scheduleRows.forEach(row => {
                if (!row.classList.contains('d-none')) {
                    row.classList.toggle('col-lg-6', useTwoCols);
                    row.classList.toggle('col-lg-4', !useTwoCols);
                }
            });

            scheduleWrapper.classList.toggle('d-none', count === 0);
            emptySchedule.classList.toggle('d-none', count !== 0);
            scheduleCount.textContent = count === 1 ? '1 μάθημα' : (count + ' μαθήματα');
        }

        daySelect.addEventListener('change', filterSchedule);
        classSelect.addEventListener('change', filterSchedule);

        if (resetFiltersBtn) {
            resetFiltersBtn.addEventListener('click', () => {
                daySelect.value = 'all';
                filterSchedule();
                daySelect.focus();
            });
        }

        filterSchedule();
    }
});