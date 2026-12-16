'use strict';

const CELEBRATION_COLORS = ['#8b5a83', '#e5c1df', '#d4af37'];
const CELEBRATION_DURATION_MS = 1500;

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

/* One-shot sparkle/confetti burst (1.5s) from originEl, drawn on a fixed, click-through
   canvas so it never affects layout and is not clipped by cards. */
function launchBurst(originEl) {
    if (!originEl) return;
    const o = originEl.getBoundingClientRect();
    const vw = window.innerWidth;
    const vh = window.innerHeight;
    if (o.width === 0 || o.bottom < 0 || o.top > vh) return;

    const canvas = document.createElement('canvas');
    canvas.className = 'celebration-canvas';
    canvas.setAttribute('aria-hidden', 'true');
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.round(vw * dpr);
    canvas.height = Math.round(vh * dpr);
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.scale(dpr, dpr);
    document.body.appendChild(canvas);

    const isMobile = window.matchMedia('(max-width: 767.98px)').matches;
    const count = isMobile ? 55 : 100;
    const shapes = ['rect', 'circle', 'spark', 'spark'];
    const oy = o.top + o.height / 2;

    const particles = Array.from({ length: count }, () => {
        const angle = -Math.PI / 2 + (Math.random() - 0.5) * 2.6;
        const speed = 240 + Math.random() * 400;
        return {
            x: o.left + Math.random() * o.width,
            y: oy,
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
        ctx.clearRect(0, 0, vw, vh);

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

function playReadyCelebration(switchEl, labelEl) {
    if (prefersReducedMotion() || !switchEl) return;
    const wrap = switchEl.closest('.form-switch') || switchEl;
    setTimeout(() => {
        flashClass(wrap, 'ready-celebrate', 2800);
        launchBurst(labelEl || wrap);
    }, 250);
}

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
    document.querySelectorAll('.student-ready-cell .badge.bg-success-subtle').forEach((badge, i) => {
        badge.style.setProperty('--ready-i', Math.min(i, 12));
    });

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

    if (alertBox && alertBox.classList.contains('alert-success') && examSwitchEl && examSwitchEl.checked) {
        playReadyCelebration(examSwitchEl, document.getElementById('detailExamReadyLabel'));
    }
});