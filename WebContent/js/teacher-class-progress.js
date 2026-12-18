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
function launchBurst(originEl, isSmall = false) {
    if (!originEl || prefersReducedMotion()) return;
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
    const baseCount = isMobile ? 55 : 100;
    const count = isSmall ? Math.round(baseCount * 0.45) : baseCount;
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

function badgeOf(overallEl) {
    return overallEl.closest('.badge') || overallEl;
}

function playOverallCelebration(overallEl) {
    if (prefersReducedMotion()) return;
    const badge = badgeOf(overallEl);
    setTimeout(() => {
        flashClass(badge, 'overall-celebrate', 4600);
        launchBurst(badge, false);
    }, 250);
}

function glowOverallBadge(overallEl) {
    if (prefersReducedMotion()) return;
    flashClass(badgeOf(overallEl), 'overall-glow', 1100);
}

document.addEventListener('DOMContentLoaded', () => {
    const sliders = ['barre:valBarre', 'centre:valCentre', 'allegro:valAllegro', 'pointe:valPointe'].map(pair => {
        const [name, valId] = pair.split(':');
        return {
            el: document.getElementById(name + 'Range'),
            val: document.getElementById(valId),
            lastVal: null
        };
    });

    const classNotesEl = document.getElementById('classNotes');
    const progressForm = document.getElementById('classProgressForm');

    const initialState = {
        values: sliders.map(s => s.el ? s.el.value : '0'),
        notes: classNotesEl ? classNotesEl.value : ''
    };
    let isSubmitting = false;
    let lastOverall = null;

    function hasUnsavedChanges() {
        if (isSubmitting) return false;
        const slidersChanged = sliders.some((s, idx) => s.el && s.el.value !== initialState.values[idx]);
        const notesChanged = classNotesEl && classNotesEl.value !== initialState.notes;
        return slidersChanged || notesChanged;
    }

    function calculateOverall() {
        const overallEl = document.getElementById('overallProgress');
        if (!overallEl) return;
        const total = sliders.reduce((sum, s) => sum + (s.el ? parseInt(s.el.value, 10) : 0), 0);
        const pct = Math.round(total / sliders.length);
        overallEl.innerText = pct + '%';

        // Κομφετί + λάμψη όταν το σύνολο φτάνει στο 100%
        if (lastOverall !== null && lastOverall < 100 && pct === 100) {
            glowOverallBadge(overallEl);
            launchBurst(badgeOf(overallEl), false);
        }
        lastOverall = pct;
    }

    function updateSlider(s) {
        if (!s.el) return;
        const v = parseInt(s.el.value, 10);
        s.val.innerText = v + '%';
        s.el.style.background = 'linear-gradient(to right, #8B5A83 ' + v + '%, #dee2e6 ' + v + '%)';

        // Μικρό κομφετί όταν το συγκεκριμένο slider φτάνει στο 100%
        if (s.lastVal !== null && s.lastVal < 100 && v === 100) {
            launchBurst(s.val || s.el, true);
        }
        s.lastVal = v;

        calculateOverall();
    }

    sliders.forEach(s => {
        if (!s.el) return;
        updateSlider(s);

        let valueBeforeTouch = s.el.value;
        let touchStartX = 0;
        let touchStartY = 0;
        let isVerticalScroll = false;

        s.el.addEventListener('touchstart', (e) => {
            valueBeforeTouch = s.el.value;
            isVerticalScroll = false;
            if (e.touches && e.touches.length > 0) {
                touchStartX = e.touches[0].clientX;
                touchStartY = e.touches[0].clientY;
            }
        }, { passive: true });

        s.el.addEventListener('touchmove', (e) => {
            if (e.touches && e.touches.length > 0) {
                const dx = Math.abs(e.touches[0].clientX - touchStartX);
                const dy = Math.abs(e.touches[0].clientY - touchStartY);
                if (dy > dx && dy > 6) {
                    isVerticalScroll = true;
                    s.el.value = valueBeforeTouch;
                    updateSlider(s);
                }
            }
        }, { passive: true });

        s.el.addEventListener('input', () => {
            if (isVerticalScroll) {
                s.el.value = valueBeforeTouch;
            }
            updateSlider(s);
        });
    });

    if (progressForm) {
        progressForm.addEventListener('submit', () => {
            isSubmitting = true;
        });
    }

    window.addEventListener('beforeunload', (e) => {
        if (hasUnsavedChanges()) {
            e.preventDefault();
            e.returnValue = '';
        }
    });

    const alertBox = document.getElementById('alertTab1');
    if (alertBox) {
        setTimeout(() => {
            alertBox.style.transition = 'opacity 0.6s ease';
            alertBox.style.opacity = '0';
            setTimeout(() => alertBox.remove(), 600);
        }, 5000);
    }

    const overallEl = document.getElementById('overallProgress');
    if (alertBox && alertBox.classList.contains('alert-success') && overallEl &&
        overallEl.textContent.trim() === '100%') {
        playOverallCelebration(overallEl);
    }
});

document.addEventListener('DOMContentLoaded', () => {
    if (prefersReducedMotion()) return;

    const sliders = ['barre', 'centre', 'allegro', 'pointe']
        .map((name) => document.getElementById(`${name}Range`))
        .filter(Boolean)
        .map((el) => ({ el, target: Number(el.value), step: el.getAttribute('step') }));
    if (!sliders.length) return;

    // Ποσοστά σε κείμενο: κρατάμε τα αρχικά για να επανέλθουν ακριβώς
    const labels = sliders.map(({ el }) =>
        document.getElementById(`val${el.id[0].toUpperCase()}${el.id.slice(1).replace('Range', '')}`));
    const overallEl = document.getElementById('overallProgress');
    const texts = [...labels, overallEl].filter(Boolean).map((el) => ({ el, text: el.textContent }));

    const DURATION_MS = 550;
    const stopEvents = ['pointerdown', 'touchstart', 'keydown'];
    let frameId = null;
    let start = null;

    // Μόνο οπτική αλλαγή: δεν καλείται η calculateOverall, άρα δεν ενεργοποιείται η λάμψη του 100%
    function paint(el, value) {
        el.value = value;
        el.style.background = `linear-gradient(to right, #8B5A83 ${value}%, #dee2e6 ${value}%)`;
    }

    // Επαναφέρει ακριβώς τις αποθηκευμένες τιμές (στο τέλος ή με την πρώτη ενέργεια)
    function finish() {
        if (frameId === null) return;
        cancelAnimationFrame(frameId);
        frameId = null;
        sliders.forEach(({ el, target, step }) => {
            if (step === null) el.removeAttribute('step'); else el.setAttribute('step', step);
            paint(el, target);
        });
        texts.forEach(({ el, text }) => { el.textContent = text; });
        stopEvents.forEach((type) => document.removeEventListener(type, finish, true));
        window.removeEventListener('beforeunload', finish, true);
        window.removeEventListener('beforeprint', finish);
    }

    function paintNumbers(eased) {
        sliders.forEach(({ target }, i) => {
            if (labels[i]) labels[i].textContent = `${Math.round(target * eased)}%`;
        });
        if (overallEl) {
            const average = sliders.reduce((sum, { target }) => sum + target, 0) / sliders.length;
            overallEl.textContent = `${Math.round(average * eased)}%`;
        }
    }

    function frame(ts) {
        if (start === null) start = ts;
        const t = Math.min((ts - start) / DURATION_MS, 1);
        const eased = 1 - Math.pow(1 - t, 3);
        if (t < 1) {
            sliders.forEach(({ el, target }) => paint(el, target * eased));
            paintNumbers(eased);
            frameId = requestAnimationFrame(frame);
        } else {
            finish();
        }
    }

    stopEvents.forEach((type) => document.addEventListener(type, finish, true));
    window.addEventListener('beforeunload', finish, true);
    window.addEventListener('beforeprint', finish);

    sliders.forEach(({ el }) => {
        el.setAttribute('step', 'any'); // ομαλή κίνηση ακόμη κι αν το slider έχει βήμα 5 ή 10
        paint(el, 0);
    });
    paintNumbers(0);
    frameId = requestAnimationFrame(frame);
});