'use strict';

const TOTAL_TICKS = 44;
let totalWindowSeconds = 30 * 24 * 3600;
let remainingSeconds = 0;
let currentPercentage = 0;
let initialPercentDefault = 0;
let hasActiveExams = false;
let customCountdownMode = false;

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
    const emptyBanner = document.getElementById('countdownEmptyBanner');

    if (!hasActiveExams && !customCountdownMode) {
        if (digitsRow) digitsRow.classList.add('d-none');
        toggleBanner(zeroBanner, false);
        toggleBanner(emptyBanner, true);
        if (currentPercentage !== 0) {
            currentPercentage = 0;
            renderCountdownTicks(0);
        }
        return;
    }

    toggleBanner(emptyBanner, false);

    if (remainingSeconds <= 0) {
        if (digitsRow) digitsRow.classList.add('d-none');
        toggleBanner(zeroBanner, true);
        if (currentPercentage !== 100) {
            currentPercentage = 100;
            renderCountdownTicks(100);
        }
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

function applyCustomCountdown() {
    const parsedDays = parseInt(document.getElementById('cdDaysInput').value, 10);
    const daysVal = isNaN(parsedDays) ? 0 : Math.max(0, parsedDays);
    const parsedPct = parseInt(document.getElementById('cdPctInput').value, 10);
    const fallbackPct = initialPercentDefault > 0 ? initialPercentDefault : 50;
    const pctVal = Math.min(100, Math.max(1, isNaN(parsedPct) ? fallbackPct : parsedPct));

    remainingSeconds = (daysVal === 0) ? 0 : (daysVal * 86400) + (3 * 3600) + (11 * 60);
    currentPercentage = (daysVal === 0) ? 100 : pctVal;
    customCountdownMode = true;
    renderCountdownTicks(currentPercentage);
    updateTimerDisplay();
}

function filterByRoom() {
    const selectEl = document.getElementById('studioRoomSelect');
    if (!selectEl) return;
    const selectedRoom = selectEl.value;
    document.querySelectorAll('#examTableBody tr[data-room]').forEach(row => {
        row.style.display = (selectedRoom === 'ALL' || row.getAttribute('data-room') === selectedRoom) ? '' : 'none';
    });
}

window.addEventListener('DOMContentLoaded', () => {
    loadExamPageData();
    renderCountdownTicks(currentPercentage);
    updateTimerDisplay();
    setInterval(updateTimerDisplay, 1000);

    const okBox = document.getElementById('serverSuccessAlert');
    if (okBox) {
        setTimeout(() => {
            okBox.style.transition = 'opacity 0.6s ease';
            okBox.style.opacity = '0';
            setTimeout(() => okBox.remove(), 600);
        }, 4500);
    }
});
