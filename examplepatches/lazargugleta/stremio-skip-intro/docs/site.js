'use strict';

const byId = id => document.getElementById(id);
const tabs = [...document.querySelectorAll('[data-os]')];
const systems = { win: 'Windows', mac: 'macOS', android: 'Android', linux: 'Linux' };
const ua = navigator.userAgent;
const device = /Android/.test(ua) ? 'android' : /iPhone|iPad|iPod/.test(ua) ? ''
  : /Windows/.test(ua) ? 'win' : /Macintosh/.test(ua) && navigator.maxTouchPoints < 2 ? 'mac'
  : /Linux/.test(ua) ? 'linux' : '';

function selectTab(id) {
  for (const tab of tabs) {
    const active = tab.dataset.os === id;
    tab.tabIndex = active ? 0 : -1;
    tab.setAttribute('aria-selected', String(active));
    byId(tab.dataset.os).hidden = !active;
  }
}

function showTarget(initial) {
  const id = location.hash.slice(1);
  if (tabs.some(tab => tab.dataset.os === id)) {
    selectTab(id);
    // The browser scrolls to the fragment after deferred scripts have run.
    const showTabs = () => byId('install').scrollIntoView({ behavior: 'instant' });
    if (initial) window.addEventListener('load', () => requestAnimationFrame(showTabs), { once: true });
    else showTabs();
  } else {
    if (initial) selectTab(device || 'win');
    const target = byId(id);
    const details = target?.closest('details');
    if (details) {
      details.open = true;
      target.scrollIntoView();
    }
  }
}

document.querySelector('.os').setAttribute('role', 'tablist');
tabs.forEach((tab, index) => {
  const id = tab.dataset.os;
  tab.setAttribute('role', 'tab');
  tab.setAttribute('aria-controls', id);
  byId(id).setAttribute('role', 'tabpanel');
  byId(id).tabIndex = 0;
  tab.addEventListener('click', event => {
    if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    event.preventDefault();
    selectTab(id);
    history.replaceState(null, '', '#' + id);
  });
  tab.addEventListener('keydown', event => {
    const to = { ArrowRight: index + 1, ArrowDown: index + 1, ArrowLeft: index - 1, ArrowUp: index - 1, Home: 0, End: tabs.length - 1 }[event.key];
    if (typeof to !== 'number') return;
    event.preventDefault();
    const next = tabs[(to + tabs.length) % tabs.length];
    next.focus();
    next.click();
  });
});
if (device) {
  byId('start').querySelector('span').textContent = 'Install for ' + systems[device];
  byId('start').addEventListener('click', () => selectTab(device));
}
showTarget(true);
window.addEventListener('hashchange', () => showTarget(false));

for (const button of document.querySelectorAll('button[data-copy]')) {
  const code = byId(button.dataset.copy);
  const label = button.querySelector('span');
  const icon = button.querySelector('use');
  const original = label.textContent;
  let timer;
  label.setAttribute('aria-live', 'polite');
  button.addEventListener('click', async () => {
    clearTimeout(timer);
    try {
      await navigator.clipboard.writeText(code.textContent);
      label.textContent = 'Copied';
      icon.setAttribute('href', '#ic-check');
    } catch {
      const range = document.createRange();
      range.selectNodeContents(code);
      const selection = getSelection();
      selection.removeAllRanges();
      selection.addRange(range);
      label.textContent = 'Copy selection';
    }
    timer = setTimeout(() => {
      label.textContent = original;
      icon.setAttribute('href', '#ic-copy');
    }, 2200);
  });
}

// A cross-origin link can display the script as text instead of saving it.
const plugin = byId('plugin');
plugin.addEventListener('click', async event => {
  if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
  event.preventDefault();
  try {
    const response = await fetch(plugin.href, { credentials: 'omit', referrerPolicy: 'no-referrer' });
    if (!response.ok) throw new Error('Download failed');
    const file = document.createElement('a');
    file.href = URL.createObjectURL(await response.blob());
    file.download = plugin.download;
    file.click();
    setTimeout(() => URL.revokeObjectURL(file.href), 30000);
  } catch {
    location.assign(plugin.href);
  }
});

// The demo has its own timeline. It never opens Stremio or reads the viewer's library.
const player = byId('player');
const timeline = byId('timeline');
const play = byId('play');
const skip = byId('skip');
const undo = byId('undo');
const next = byId('next');
const hint = byId('hint');
const duration = Number(timeline.max);
let interval, episode = 3;
let beforeSkip, undoTimer;

function clock(t) {
  const two = n => String(n).padStart(2, '0');
  return two(Math.floor(t / 60)) + ':' + two(t % 60);
}

function buttonLabel(button, text, icon) {
  button.title = text;
  button.setAttribute('aria-label', text);
  button.querySelector('use').setAttribute('href', '#ic-' + icon);
}

function pause() {
  clearInterval(interval);
  interval = null;
  buttonLabel(play, 'Play demo', 'play');
}

function clearUndo() {
  clearTimeout(undoTimer);
  if (document.activeElement === undo) (skip.hidden ? byId('replay') : skip).focus({ preventScroll: true });
  undo.hidden = true;
}

function seek(t, message) {
  if (message) clearUndo();
  const end = t < 12 ? 12 : t < 105 ? 105 : t >= 1320 ? duration : 0;
  const start = t < 12 ? 0 : t < 105 ? 12 : 1320;
  if (t >= duration) pause();
  timeline.value = t;
  timeline.style.setProperty('--progress', (100 * t / duration) + '%');
  byId('time').textContent = clock(t);
  timeline.setAttribute('aria-valuetext', clock(t) + ' of 24:00');
  player.classList.toggle('jumped', t >= 105 && t < 1320);
  skip.hidden = !end || t === duration;
  next.hidden = t < 1320;
  const label = t < 12 ? 'Skip Recap' : t < 105 ? 'Skip Intro' : 'Skip Credits';
  if (label !== skip.textContent) skip.textContent = label;
  if (!skip.hidden) skip.style.setProperty('--fill', (100 * (t - start) / (end - start)) + '%');
  if (message) hint.textContent = message;
  else if (t === duration) hint.textContent = 'End of episode. Try the next one.';
  else if (t === 12 || t === 105 || t === 1320) hint.textContent = t === 12 ? 'The intro starts here.' :
    t === 105 ? 'The story starts here.' : 'Skip the credits or play the next episode.';
}

skip.addEventListener('click', event => {
  const t = timeline.valueAsNumber;
  if (t < 12) seek(12, 'Recap skipped. The intro starts at 00:12.');
  else if (t < 105) seek(105, 'Intro skipped to 01:45. Undo is available for five seconds.');
  else seek(duration, 'Credits skipped. Play the next episode.');
  if (t < 105) {
    beforeSkip = t;
    undo.hidden = false;
    undoTimer = setTimeout(clearUndo, 5000);
    if (!event.detail) undo.focus();
  } else if (!event.detail) next.focus();
});
undo.addEventListener('click', event => {
  seek(beforeSkip, 'Back to ' + clock(beforeSkip) + '.');
  if (!event.detail) skip.focus();
});
next.addEventListener('click', event => {
  player.querySelector('.episode small').textContent = 'S1 E' + (++episode);
  seek(0, 'Episode ' + episode + ' starts with a recap.');
  if (!event.detail) skip.focus();
});
byId('replay').addEventListener('click', () => {
  pause();
  seek(30, 'Try the Skip Intro button again.');
});
play.addEventListener('click', () => {
  if (interval) return pause();
  if (timeline.valueAsNumber === duration) seek(0, 'Replay the recap, opening and credits.');
  buttonLabel(play, 'Pause demo', 'pause');
  interval = setInterval(() => seek(timeline.valueAsNumber + 1), 1000);
});
timeline.addEventListener('input', () => {
  const t = timeline.valueAsNumber;
  seek(t, t < 12 ? 'Try skipping the recap.' : t < 105 ? 'Try skipping the intro.' :
    t < 1320 ? 'The story starts at 01:45. Credits start at 22:00.' : 'Try the next episode.');
});
const expand = byId('expand');
expand.hidden = !document.fullscreenEnabled;
expand.addEventListener('click', async () => {
  try {
    if (document.fullscreenElement) await document.exitFullscreen();
    else await player.requestFullscreen();
  } catch {
    hint.textContent = 'Full screen is unavailable in this browser.';
  }
});
document.addEventListener('fullscreenchange', () => {
  if (document.fullscreenElement) buttonLabel(expand, 'Exit full screen', 'close');
  else buttonLabel(expand, 'Full screen', 'expand');
});
document.addEventListener('visibilitychange', () => { if (document.hidden) pause(); });
seek(timeline.valueAsNumber);
