'use strict';

document.addEventListener('DOMContentLoaded', () => {
    // 1. Εφαρμογή πλάτους στα syllabus progress bars χωρίς inline JSP σε CSS
    document.querySelectorAll('.syllabus-progress-bar .progress-bar[data-width]').forEach((bar) => {
        bar.style.width = `${bar.dataset.width}%`;
    });

    // 2. Αλλαγή τμήματος: ξαναφορτώνει τη σελίδα μέσω του servlet με το νέο groupID
    const groupSelect = document.getElementById('progressGroupSelect');
    if (groupSelect) {
        groupSelect.addEventListener('change', () => {
            const baseUrl = groupSelect.dataset.baseUrl;
            if (baseUrl) {
                window.location.href = `${baseUrl}?groupID=${encodeURIComponent(groupSelect.value)}`;
            }
        });
    }

    // 3. Countdown Timer εξετάσεων (υπάρχει στο DOM μόνο όταν showCountdown == true)
    const ticksContainer = document.getElementById('studentTicksContainer');
    if (ticksContainer) {
        const TOTAL_TICKS = 44;
        const countdownPct = Number(ticksContainer.dataset.countdownPct) || 0;
        let remainingSeconds = Math.max(0, Number(ticksContainer.dataset.remainingSeconds) || 0);

        const elDays = document.getElementById('sCdDays');
        const elHours = document.getElementById('sCdHours');
        const elMinutes = document.getElementById('sCdMinutes');
        const elSeconds = document.getElementById('sCdSeconds');

        function renderStudentTicks(percent) {
            ticksContainer.innerHTML = '';
            const filledCount = Math.round((percent / 100) * TOTAL_TICKS);
            for (let i = 0; i < TOTAL_TICKS; i++) {
                const tick = document.createElement('div');
                tick.className = 'countdown-tick' + (i < filledCount ? ' filled' : '');
                ticksContainer.appendChild(tick);
            }
        }

        function renderStudentTimer() {
            if (!elDays || !elHours || !elMinutes || !elSeconds) return;

            const d = Math.floor(remainingSeconds / 86400);
            const h = Math.floor((remainingSeconds % 86400) / 3600);
            const m = Math.floor((remainingSeconds % 3600) / 60);
            const s = remainingSeconds % 60;

            elDays.textContent = String(d).padStart(2, '0');
            elHours.textContent = String(h).padStart(2, '0');
            elMinutes.textContent = String(m).padStart(2, '0');
            elSeconds.textContent = String(s).padStart(2, '0');
        }

        function updateStudentTimer() {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                renderStudentTimer();
            } else {
                clearInterval(timerId);
            }
        }

        renderStudentTicks(countdownPct);
        renderStudentTimer();
        const timerId = setInterval(updateStudentTimer, 1000);
    }
});
