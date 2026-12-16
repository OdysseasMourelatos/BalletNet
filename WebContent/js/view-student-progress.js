'use strict';

document.addEventListener('DOMContentLoaded', () => {
    // One-shot εφέ: παίζουν μόλις το στοιχείο φανεί στην οθόνη (και όχι αθέατα, χαμηλά στη σελίδα)
    const pendingEffects = new Map();
    const observer = 'IntersectionObserver' in window
        ? new IntersectionObserver((entries) => {
            entries.filter((e) => e.isIntersecting).forEach((e) => runEffect(e.target));
        }, { threshold: 0.6 })
        : null;

    function runEffect(el) {
        const effect = pendingEffects.get(el);
        if (!effect) return;
        pendingEffects.delete(el);
        observer?.unobserve(el);
        effect();
    }

    function playWhenVisible(el, effect) {
        pendingEffects.set(el, effect);
        if (observer) {
            observer.observe(el);
        } else {
            runEffect(el);
        }
    }

    // Στην εκτύπωση όλα εμφανίζονται στην τελική τους κατάσταση
    window.addEventListener('beforeprint', () => [...pendingEffects.keys()].forEach(runEffect));

    // 1. Ομαλό γέμισμα των syllabus progress bars
    document.querySelectorAll('.syllabus-progress-bar').forEach((track) => {
        const bar = track.querySelector('.progress-bar[data-width]');
        if (bar) {
            playWhenVisible(track, () => { bar.style.width = `${bar.dataset.width}%`; });
        }
    });

    // Λάμψη ορόσημου στο badge "Exam Ready"
    const readyBadge = document.querySelector('.exam-ready-badge');
    if (readyBadge) {
        playWhenVisible(readyBadge, () => readyBadge.classList.add('is-celebrating'));
    }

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
                tick.className = 'countdown-tick';
                ticksContainer.appendChild(tick);
            }

            // Τα συμπληρωμένα ticks ανάβουν διαδοχικά (συνολικά ~600ms)
            playWhenVisible(ticksContainer, () => {
                [...ticksContainer.children].slice(0, filledCount).forEach((tick, i) => {
                    tick.style.animationDelay = `${Math.round((i / filledCount) * 350)}ms`;
                    tick.classList.add('filled');
                });
            });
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