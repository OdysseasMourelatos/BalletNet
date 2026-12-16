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
    }, { threshold: threshold ?? 0.25 });
    observer.observe(el);
}

document.addEventListener('DOMContentLoaded', () => {
    const reduced = prefersReducedMotion();

    // 1. Επιλογέας τμήματος φοίτησης
    const groupSelect = document.getElementById('progressGroupSelect');
    if (groupSelect) {
        groupSelect.addEventListener('change', () => {
            const baseUrl = groupSelect.dataset.baseUrl || '';
            if (baseUrl && groupSelect.value) {
                window.location.href = `${baseUrl}?groupId=${encodeURIComponent(groupSelect.value)}`;
            }
        });
    }

    // 2. Μπάρες προόδου ύλης (γεμίζουν ομαλά όταν φανούν στην οθόνη)
    document.querySelectorAll('.syllabus-progress-bar .progress-bar[data-width]').forEach((bar) => {
        const raw = Number(bar.dataset.width);
        const pct = Number.isFinite(raw) ? Math.max(0, Math.min(100, raw)) : 0;
        if (reduced) {
            bar.style.width = `${pct}%`;
        } else {
            observeOnce(bar, () => {
                bar.style.width = `${pct}%`;
            }, 0.2);
        }
    });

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