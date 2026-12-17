'use strict';

function prefersReducedMotion() {
    return Boolean(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
}

function observeOnce(el, callback, threshold) {
    if (!el) return;
    if (!('IntersectionObserver' in window)) {
        callback(el);
        return;
    }
    const observer = new IntersectionObserver((entries) => {
        for (const entry of entries) {
            if (entry.isIntersecting) {
                observer.unobserve(entry.target);
                callback(entry.target);
            }
        }
    }, { threshold: threshold ?? 0.2 });
    observer.observe(el);
}

document.addEventListener('DOMContentLoaded', () => {
    const reduced = prefersReducedMotion();

    // 1. Επιλογέας τμήματος φοίτησης (groupID — όπως το περιμένει το ViewStudentProgressServlet)
    const groupSelect = document.getElementById('progressGroupSelect');
    if (groupSelect) {
        groupSelect.addEventListener('change', () => {
            const baseUrl = groupSelect.dataset.baseUrl || '';
            if (baseUrl && groupSelect.value) {
                window.location.href = `${baseUrl}?groupID=${encodeURIComponent(groupSelect.value)}`;
            }
        });
    }

    // 2. Μπάρες & νούμερα προόδου ύλης — ακριβώς το ίδιο 550ms ease-out cubic εφέ με τη διδάσκουσα
    const progressBars = Array.from(document.querySelectorAll('.syllabus-progress-bar .progress-bar[data-width]'));
    if (progressBars.length > 0) {
        const items = progressBars.map((bar) => {
            const raw = Number(bar.dataset.width);
            const target = Number.isFinite(raw) ? Math.max(0, Math.min(100, raw)) : 0;
            // Βρίσκει το <span> με το ποσοστό μέσα στην ίδια κάρτα
            const card = bar.closest('.border.rounded-3');
            const label = card ? card.querySelector('.d-flex .text-ballet.fw-bold') : null;
            return { bar, target, label, origText: label ? label.textContent : `${target}%` };
        });

        const totalEl = document.querySelector('.syllabus-summary-bar strong');
        const totalOrigText = totalEl ? totalEl.textContent : '';
        const totalTarget = totalEl ? (parseFloat(totalOrigText) || 0) : 0;

        if (reduced) {
            items.forEach(({ bar, target, label, origText }) => {
                bar.style.width = `${target}%`;
                if (label) label.textContent = origText;
            });
            if (totalEl) totalEl.textContent = totalOrigText;
        } else {
            const DURATION_MS = 550;
            const stopEvents = ['pointerdown', 'touchstart', 'keydown'];
            let frameId = null;
            let start = null;

            function finish() {
                if (frameId === null) return;
                cancelAnimationFrame(frameId);
                frameId = null;
                items.forEach(({ bar, target, label, origText }) => {
                    bar.style.width = `${target}%`;
                    if (label) label.textContent = origText;
                });
                if (totalEl) totalEl.textContent = totalOrigText;
                stopEvents.forEach((type) => document.removeEventListener(type, finish, true));
                window.removeEventListener('beforeunload', finish, true);
                window.removeEventListener('beforeprint', finish);
            }

            function paintNumbers(eased) {
                items.forEach(({ label, target }) => {
                    if (label) label.textContent = `${Math.round(target * eased)}%`;
                });
                if (totalEl) {
                    totalEl.textContent = `${Math.round(totalTarget * eased)}%`;
                }
            }

            function frame(ts) {
                if (start === null) start = ts;
                const t = Math.min((ts - start) / DURATION_MS, 1);
                const eased = 1 - Math.pow(1 - t, 3);
                if (t < 1) {
                    items.forEach(({ bar, target }) => {
                        bar.style.width = `${target * eased}%`;
                    });
                    paintNumbers(eased);
                    frameId = requestAnimationFrame(frame);
                } else {
                    finish();
                }
            }

            stopEvents.forEach((type) => document.addEventListener(type, finish, true));
            window.addEventListener('beforeunload', finish, true);
            window.addEventListener('beforeprint', finish);

            items.forEach(({ bar }) => {
                bar.style.transition = 'none'; // για να μην παλεύει το CSS transition με το requestAnimationFrame
                bar.style.width = '0%';
            });
            paintNumbers(0);
            frameId = requestAnimationFrame(frame);
        }
    }

    // 3. Badge "Exam Ready" (one-shot λάμψη όταν μπει στο viewport)
    document.querySelectorAll('.exam-ready-badge').forEach((badge) => {
        if (reduced) return;
        observeOnce(badge, () => {
            badge.classList.add('is-celebrating');
            setTimeout(() => badge.classList.remove('is-celebrating'), 1400);
        }, 0.35);
    });

    // 4. Live Digital Countdown & Exam Day Zero Celebration
    const ticksContainer = document.getElementById('studentTicksContainer');
    if (!ticksContainer) return;

    const countdownCard = ticksContainer.closest('.exam-countdown-card');
    const zeroBanner = document.getElementById('countdownZeroBanner');
    const pctBadge = countdownCard ? countdownCard.querySelector('.countdown-pct-badge') : null;
    const daysEl = document.getElementById('sCdDays');
    const hoursEl = document.getElementById('sCdHours');
    const minsEl = document.getElementById('sCdMinutes');
    const secsEl = document.getElementById('sCdSeconds');

    const TOTAL_TICKS = 44;
    const initialRemaining = Math.max(0, parseInt(ticksContainer.dataset.remainingSeconds, 10) || 0);
    const initialPct = Math.max(0, Math.min(100, parseInt(ticksContainer.dataset.countdownPct, 10) || 0));

    function renderDigits(totalSecs) {
        const s = Math.max(0, Math.floor(totalSecs));
        const d = Math.floor(s / 86400);
        const h = Math.floor((s % 86400) / 3600);
        const m = Math.floor((s % 3600) / 60);
        const sec = s % 60;
        if (daysEl) daysEl.textContent = String(d).padStart(2, '0');
        if (hoursEl) hoursEl.textContent = String(h).padStart(2, '0');
        if (minsEl) minsEl.textContent = String(m).padStart(2, '0');
        if (secsEl) secsEl.textContent = String(sec).padStart(2, '0');
    }

    function buildTicks(pct) {
        const filledCount = Math.round((pct / 100) * TOTAL_TICKS);
        const frag = document.createDocumentFragment();
        for (let i = 0; i < TOTAL_TICKS; i++) {
            const tick = document.createElement('div');
            tick.className = 'countdown-tick' + (i < filledCount ? ' filled' : '');
            tick.style.setProperty('--tick-i', String(i));
            frag.appendChild(tick);
        }
        ticksContainer.innerHTML = '';
        ticksContainer.appendChild(frag);
    }

    let celebrated = false;
    function celebrateExamDay() {
        if (celebrated) return;
        celebrated = true;

        if (zeroBanner) {
            zeroBanner.classList.remove('d-none');
        }
        if (pctBadge) {
            pctBadge.textContent = '100%';
        }
        ticksContainer.querySelectorAll('.countdown-tick').forEach((tick, i) => {
            tick.classList.add('filled');
            tick.style.setProperty('--tick-i', String(i));
        });

        if (reduced || !countdownCard) return;

        countdownCard.classList.remove('is-celebrating');
        ticksContainer.classList.remove('is-wave');
        void countdownCard.offsetWidth;
        countdownCard.classList.add('is-celebrating');
        ticksContainer.classList.add('is-wave');

        setTimeout(() => {
            countdownCard.classList.remove('is-celebrating');
            ticksContainer.classList.remove('is-wave');
        }, 2200);
    }

    buildTicks(initialRemaining <= 0 ? 100 : initialPct);
    renderDigits(initialRemaining);

    if (initialRemaining <= 0) {
        observeOnce(countdownCard || ticksContainer, celebrateExamDay, 0.35);
    } else {
        const targetTimeMs = Date.now() + initialRemaining * 1000;
        const timerId = setInterval(() => {
            const left = Math.max(0, Math.ceil((targetTimeMs - Date.now()) / 1000));
            renderDigits(left);
            if (left <= 0) {
                clearInterval(timerId);
                celebrateExamDay();
            }
        }, 1000);
    }
});