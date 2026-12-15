'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const sliders = ['barre:valBarre', 'centre:valCentre', 'allegro:valAllegro', 'pointe:valPointe'].map(pair => {
        const [name, valId] = pair.split(':');
        return { el: document.getElementById(name + 'Range'), val: document.getElementById(valId) };
    });

    const classNotesEl = document.getElementById('classNotes');
    const progressForm = document.getElementById('classProgressForm');

    const initialState = {
        values: sliders.map(s => s.el ? s.el.value : '0'),
        notes: classNotesEl ? classNotesEl.value : ''
    };
    let isSubmitting = false;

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
        overallEl.innerText = Math.round(total / sliders.length) + '%';
    }

    function updateSlider(s) {
        if (!s.el) return;
        const v = s.el.value;
        s.val.innerText = v + '%';
        s.el.style.background = 'linear-gradient(to right, #8B5A83 ' + v + '%, #dee2e6 ' + v + '%)';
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
});