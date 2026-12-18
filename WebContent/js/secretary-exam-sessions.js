'use strict';

const TOTAL_TICKS = 44;
let totalWindowSeconds = 30 * 24 * 3600;
let remainingSeconds = 0;
let currentPercentage = 0;
let initialPercentDefault = 0;
let hasActiveExams = false;
let hasPendingExams = false;
let customCountdownMode = false;

const CELEBRATION_COLORS = ['#8b5a83', '#e5c1df', '#d4af37'];
const CELEBRATION_DURATION_MS = 1500;
let hasCelebrated = false;

function prefersReducedMotion() {
    return Boolean(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
}

function flashClass(el, className, durationMs) {
    if (!el) return;
    el.classList.remove(className);
    void el.offsetWidth; // restart CSS animations
    el.classList.add(className);
    setTimeout(() => el.classList.remove(className), durationMs);
}

function drawSparkle(ctx, size) {
    const inner = size * 0.28;
    ctx.beginPath();
    for (let i = 0; i < 8; i++) {
        const r = i % 2 === 0 ? size : inner;
        const a = (Math.PI / 4) * i - Math.PI / 2;
        const x = Math.cos(a) * r;
        const y = Math.sin(a) * r;
        if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
    }
    ctx.closePath();
    ctx.fill();
}

function launchConfetti(card, originEl) {
    const cardRect = card.getBoundingClientRect();
    if (cardRect.width === 0 || cardRect.height === 0) return;

    const canvas = document.createElement('canvas');
    canvas.className = 'exam-confetti-canvas';
    canvas.setAttribute('aria-hidden', 'true');
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.round(cardRect.width * dpr);
    canvas.height = Math.round(cardRect.height * dpr);
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.scale(dpr, dpr);
    card.appendChild(canvas);

    const o = originEl.getBoundingClientRect();
    const originX = o.left - cardRect.left;
    const originY = o.top - cardRect.top + o.height / 2;
    const isMobile = window.matchMedia('(max-width: 767.98px)').matches;
    const count = isMobile ? 55 : 110;
    const shapes = ['rect', 'circle', 'spark', 'spark'];

    const particles = Array.from({ length: count }, () => {
        const angle = -Math.PI / 2 + (Math.random() - 0.5) * 2.3;
        const speed = 260 + Math.random() * 420;
        return {
            x: originX + Math.random() * o.width,
            y: originY,
            vx: Math.cos(angle) * speed,
            vy: Math.sin(angle) * speed,
            size: 3 + Math.random() * 4,
            rot: Math.random() * Math.PI * 2,
            spin: (Math.random() - 0.5) * 12,
            life: 0.9 + Math.random() * 0.6,
            color: CELEBRATION_COLORS[Math.floor(Math.random() * CELEBRATION_COLORS.length)],
            shape: shapes[Math.floor(Math.random() * shapes.length)]
        };
    });

    let last = null;
    let elapsed = 0;

    function frame(ts) {
        if (last === null) last = ts;
        const dt = Math.min((ts - last) / 1000, 0.05);
        last = ts;
        elapsed += dt;

        ctx.clearRect(0, 0, cardRect.width, cardRect.height);

        for (const p of particles) {
            const age = elapsed / p.life;
            if (age >= 1) continue;
            p.vy += 900 * dt;
            const drag = Math.pow(0.3, dt);
            p.vx *= drag;
            p.vy *= drag;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rot += p.spin * dt;

            ctx.save();
            ctx.globalAlpha = age < 0.6 ? 1 : Math.max(0, (1 - age) / 0.4);
            ctx.translate(p.x, p.y);
            ctx.rotate(p.rot);
            ctx.fillStyle = p.color;
            if (p.shape === 'rect') {
                ctx.fillRect(-p.size, -p.size / 2, p.size * 2, p.size);
            } else if (p.shape === 'circle') {
                ctx.beginPath();
                ctx.arc(0, 0, p.size * 0.6, 0, Math.PI * 2);
                ctx.fill();
            } else {
                drawSparkle(ctx, p.size * 1.3);
            }
            ctx.restore();
        }

        if (elapsed * 1000 < CELEBRATION_DURATION_MS) {
            requestAnimationFrame(frame);
        } else {
            canvas.remove();
        }
    }

    requestAnimationFrame(frame);
}

function playExamCelebration() {
    if (hasCelebrated) return;
    hasCelebrated = true;
    if (prefersReducedMotion()) return;

    const card = document.querySelector('.exam-countdown-card');
    const banner = document.getElementById('countdownZeroBanner');
    const ticks = document.getElementById('countdownTicksContainer');
    if (!card || !banner) return;

    requestAnimationFrame(() => {
        flashClass(card, 'is-celebrating', 4800);
        flashClass(ticks, 'is-wave', 2200);
        launchConfetti(card, banner);
    });
}

function loadExamPageData() {
    const dataEl = document.getElementById('examPageData');
    if (!dataEl) return;
    try {
        const parsed = JSON.parse(dataEl.textContent);
        totalWindowSeconds = Number(parsed.totalWindowSeconds) || (30 * 24 * 3600);
        remainingSeconds = Math.max(0, Number(parsed.initialRemainingSeconds) || 0);
        currentPercentage = Math.min(100, Math.max(0, Number(parsed.initialPercent) || 0));
        initialPercentDefault = currentPercentage;
        hasActiveExams = Boolean(parsed.hasActiveExams);
        hasPendingExams = Boolean(parsed.hasPendingExams);
    } catch (err) {
        console.error('Failed to parse examPageData JSON:', err);
    }
}

function renderCountdownTicks(percent) {
    const container = document.getElementById('countdownTicksContainer');
    const badge = document.getElementById('countdownPercentBadge');
    if (!container) return;
    container.innerHTML = '';
    const filledCount = Math.round((percent / 100) * TOTAL_TICKS);
    for (let i = 0; i < TOTAL_TICKS; i++) {
        const tick = document.createElement('div');
        tick.className = 'countdown-tick' + (i < filledCount ? ' filled' : '');
        tick.style.setProperty('--tick-i', i);
        container.appendChild(tick);
    }
    if (badge) {
        badge.innerText = percent + '%';
    }
}

function computeAutoPercent(remSec) {
    if (totalWindowSeconds <= 0) return 100;
    return Math.min(100, Math.max(0, Math.round(((totalWindowSeconds - remSec) / totalWindowSeconds) * 100)));
}

function toggleBanner(el, visible) {
    if (!el) return;
    el.classList.toggle('d-none', !visible);
    el.classList.toggle('d-flex', visible);
}

function updateTimerDisplay() {
    const digitsRow = document.getElementById('countdownDigitsRow');
    const zeroBanner = document.getElementById('countdownZeroBanner');
    const pendingBanner = document.getElementById('countdownPendingBanner');
    const emptyBanner = document.getElementById('countdownEmptyBanner');

    if (!hasActiveExams && !customCountdownMode) {
        if (digitsRow) digitsRow.classList.add('d-none');
        toggleBanner(zeroBanner, false);
        toggleBanner(pendingBanner, hasPendingExams);
        toggleBanner(emptyBanner, !hasPendingExams);
        if (currentPercentage !== 0) {
            currentPercentage = 0;
            renderCountdownTicks(0);
        }
        return;
    }

    toggleBanner(pendingBanner, false);
    toggleBanner(emptyBanner, false);

    if (remainingSeconds <= 0) {
        if (digitsRow) digitsRow.classList.add('d-none');
        toggleBanner(zeroBanner, true);
        if (currentPercentage !== 100) {
            currentPercentage = 100;
            renderCountdownTicks(100);
        }
        playExamCelebration();
        return;
    }

    if (digitsRow) digitsRow.classList.remove('d-none');
    toggleBanner(zeroBanner, false);

    const d = Math.floor(remainingSeconds / 86400);
    const h = Math.floor((remainingSeconds % 86400) / 3600);
    const m = Math.floor((remainingSeconds % 3600) / 60);
    const s = remainingSeconds % 60;

    document.getElementById('cdDays').innerText = String(d).padStart(2, '0');
    document.getElementById('cdHours').innerText = String(h).padStart(2, '0');
    document.getElementById('cdMinutes').innerText = String(m).padStart(2, '0');
    document.getElementById('cdSeconds').innerText = String(s).padStart(2, '0');

    remainingSeconds--;

    if (!customCountdownMode) {
        const autoPct = computeAutoPercent(remainingSeconds);
        if (autoPct !== currentPercentage) {
            currentPercentage = autoPct;
            renderCountdownTicks(currentPercentage);
        }
    }
}

function filterByRoom() {
    const selectEl = document.getElementById('studioRoomSelect');
    if (!selectEl) return;
    const selectedRoom = selectEl.value;
    document.querySelectorAll('#examTableBody tr[data-room]').forEach(row => {
        row.style.display = (selectedRoom === 'ALL' || row.getAttribute('data-room') === selectedRoom) ? '' : 'none';
    });
}

function initEditExamModal() {
    document.querySelectorAll('.edit-exam-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const idEl = document.getElementById('editExamIdInput');
            const dateEl = document.getElementById('editExamDateInput');
            const startEl = document.getElementById('editExamStartTimeInput');
            const endEl = document.getElementById('editExamEndTimeInput');
            const roomEl = document.getElementById('editExamRoomInput');
            const statusEl = document.getElementById('editExamStatusInput');

            if (idEl) idEl.value = btn.dataset.examId || '';
            if (dateEl) dateEl.value = btn.dataset.date || '';
            if (startEl) startEl.value = btn.dataset.start || '';
            if (endEl) endEl.value = btn.dataset.end || '';
            if (roomEl) roomEl.value = btn.dataset.room || '';
            if (statusEl) statusEl.value = btn.dataset.status || '';
        });
    });
}

window.addEventListener('DOMContentLoaded', () => {
    loadExamPageData();
    renderCountdownTicks(currentPercentage);
    updateTimerDisplay();
    setInterval(updateTimerDisplay, 1000);
    initEditExamModal();

    const okBox = document.getElementById('serverSuccessAlert');
    if (okBox) {
        setTimeout(() => {
            okBox.style.transition = 'opacity 0.6s ease';
            okBox.style.opacity = '0';
            setTimeout(() => okBox.remove(), 600);
        }, 4500);
    }
});