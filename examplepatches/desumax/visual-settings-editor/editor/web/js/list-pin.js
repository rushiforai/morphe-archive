"use strict";
// The setting that unlocks the ones below it stays in view while it is off (Max, Dec 28): a tab's main switch (Niconico
// comments), or a card whose locked sub-settings are open.
// ---- Held under the preview
// The card is sticky, and as the list goes up under it, it gives up its description: what shows of it ends where the next
// card begins (--pd: px given up), so nothing is laid out again and nothing jumps on the way to its title and switch. Once
// it is on, it slides away under the preview (pin.k, 1 to 0).
import "./list-lock.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { section, state, isHideKey } from "./core.js";
import { KIDS, mainSwitch } from "./stories/members.js";
import { listQuiet } from "./list.js";
import { lockedByParent, peekPar } from "./list-render.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { searching } from "./list-search.js";
import { layoutPos } from "./layout.js";
const PIN_MS = 340, PIN_WAIT = 420; // (the wait: its switch glides and is seen on first)
let pin = null; // { el: what is held, row, key, k, S: where it is held, H: its height, C: what stays of it, near, raf, t }
const pinWants = () => {
  if (searching) return null;
  const m = mainSwitch(), k = m ? (!!state[m] === isHideKey(m) ? m : null) : peekPar && KIDS[peekPar]?.filter(lockedByParent).length > 1 ? peekPar : null;
  const row = k && $("list").querySelector(`:is(.row.mainsw, .unit > .row)[data-row="${CSS.escape(k)}"]`);
  return row ? { row, key: k, el: m ? row.parentElement : row } : null;
};
const pinTwoCols = () => $("content").offsetWidth >= 600 && !$("content").classList.contains("stacked"); // (the preview is beside the list)
// how much of the list's top it covers, for what is scrolled to
const pinRoom = () => pin && pin.k && !pin.off ? pin.C : 0;
const pinSet = (p, vars) => listQuiet(() => { for (const n in vars) if (p[n] !== vars[n]) p.el.style.setProperty(n, p[n] = vars[n]); });
const pinBox = p => (p.el === p.row ? p.row.parentElement : $("list")).getBoundingClientRect();
function pinSize() {
  const p = pin; if (!p || !p.row.isConnected) return;
  const ttl = p.row.querySelector(".ttl"), side = p.row.querySelector(":scope > .side");
  // where it is in its box while nothing holds it
  listQuiet(() => { p.el.style.position = "static"; p.y0 = p.el.getBoundingClientRect().top - (parseFloat(p["--py"]) || 0) - pinBox(p).top; p.el.style.position = ""; });
  let y = 0; for (let e = ttl; e && e !== p.row; e = e.offsetParent) y += e.offsetTop;
  p.S = pinTwoCols() ? 0 : $("stick").getBoundingClientRect().height; p.H = p.row.offsetHeight;
  p.C = Math.min(p.H, Math.max(ttl.offsetHeight + 24, (side?.offsetHeight || 0) + 12));
  pinSet(p, { "--pin-top": p.S.toFixed(2) + "px", "--pin-dt": ((p.C - ttl.offsetHeight) / 2 - y).toFixed(2) + "px", "--pin-x": (layoutPos(p.row, $("phone"))?.x || 0).toFixed(2) + "px" });
  pinPaint();
}
function pinPaint() {
  const p = pin; if (!p || !p.H || !p.el.isConnected) return;
  const top = $("scroller").getBoundingClientRect().top, box = pinBox(p);
  const gone = Math.max(0, p.S - (box.top - top) - p.y0), room = p.H - p.C, end = box.bottom - top;
  if (p.near === null) p.near = gone < p.H; // on its way in or out: to its own place while that is in view, else just out of view
  const d = Math.min(gone, room) * (p.near ? p.k : 1), out = p.near ? Math.min(gone, p.H) : p.C;
  // (a card's sub-settings end: the browser takes it along a whole card too early)
  const last = p.el === p.row ? Math.max(0, Math.min(p.S, end - p.C) - Math.min(p.S, end - p.H)) : 0;
  if (p.held !== gone > 0) { p.held = gone > 0; listQuiet(() => p.el.classList.toggle("held", p.held)); } // (only then does it hide what is under it)
  pinSet(p, { "--pd": d.toFixed(2) + "px", "--pp": room ? (d / room).toFixed(3) : "0", "--py": (last - (1 - p.k) * out).toFixed(2) + "px" });
}
function pinDrop() {
  const p = pin; if (!p) return; pin = null; cancelAnimationFrame(p.raf); clearTimeout(p.t); pinRO?.disconnect();
  listQuiet(() => { p.el.classList.remove("pinned", "held"); ["--pin-top", "--pin-dt", "--pd", "--pp", "--py", "--pin-x"].forEach(n => p.el.style.removeProperty(n)); });
}
function pinTo(goal, wait = 0) {
  const p = pin; cancelAnimationFrame(p.raf); clearTimeout(p.t); p.off = !goal;
  if (p.k === goal && goal) return;
  const go = () => {
    if (GLIDE_REDUCED.matches) { p.k = goal; if (goal) pinPaint(); else pinDrop(); return; }
    const k0 = p.k, t0 = performance.now(); if (k0 === 0 || k0 === 1) p.near = null;
    const step = now => {
      if (pin !== p) return;
      const x = Math.min(1, Math.max(0, (now - t0) / PIN_MS)), e = x < .5 ? 4 * x ** 3 : 1 - (2 - 2 * x) ** 3 / 2;
      p.k = k0 + (goal - k0) * e; pinPaint();
      if (x < 1) p.raf = requestAnimationFrame(step); else if (!goal) pinDrop();
    };
    p.raf = requestAnimationFrame(step);
  };
  if (wait) p.t = setTimeout(go, wait); else go();
}
const pinRO = window.ResizeObserver ? new ResizeObserver(() => pinSize()) : null;
// after every draw of the list: the card held is the one that is wanted now, drawn new or not
function pinSync() {
  const w = pinWants(), old = pin;
  if (!w) {
    if (!old) return;
    // turned on: its card is still there, drawn new
    const row = old.sec === section && !searching && $("list").querySelector(`:is(.row.mainsw, .unit > .row)[data-row="${CSS.escape(old.key)}"]`);
    if (!row) { pinDrop(); return; }
    if (row !== old.row) pinTake({ row, key: old.key, el: old.el === old.row ? row : row.parentElement });
    if (!old.off) pinTo(0, PIN_WAIT);
    return;
  }
  const same = old && old.key === w.key && old.sec === section, there = lastPin === section;
  if (!same) { pinDrop(); pin = { ...w, sec: section, k: there ? 0 : 1, near: null }; }
  if (!same || old.row !== w.row || old.el !== w.el) pinTake(w);
  if (pin.k !== 1 || pin.off) pinTo(1);
}
let lastPin = null; // the tab the list showed when it was last drawn: held at once on a tab just opened, slid in on one in view
function pinTake(w) {
  const p = pin; if (p.el !== w.el) listQuiet(() => p.el.classList.remove("pinned", "held"));
  Object.assign(p, w); ["--pin-top", "--pin-dt", "--pd", "--pp", "--py", "--pin-x", "held"].forEach(n => delete p[n]);
  listQuiet(() => p.el.classList.add("pinned")); pinSize();
  if (pinRO) { pinRO.disconnect(); [p.row, $("stick"), $("content")].forEach(e => pinRO.observe(e)); }
}
const pinList = $("list");
function pinDrawn() { if ($("list") !== pinList) return; /* a tab drawn ahead, out of sight (ready.js) */ pinSync(); lastPin = searching ? null : section; }
$("scroller").addEventListener("scroll", () => pinPaint(), { passive: true });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { pin, pinRoom, pinPaint, pinDrawn };
expose({ PIN_MS: () => PIN_MS, PIN_WAIT: () => PIN_WAIT, pin: () => pin, pinWants: () => pinWants,
  pinTwoCols: () => pinTwoCols, pinRoom: () => pinRoom, pinSet: () => pinSet, pinBox: () => pinBox,
  pinSize: () => pinSize, pinPaint: () => pinPaint, pinDrop: () => pinDrop, pinTo: () => pinTo, pinRO: () => pinRO,
  pinSync: () => pinSync, lastPin: () => lastPin, pinTake: () => pinTake, pinList: () => pinList,
  pinDrawn: () => pinDrawn },
  { pin: v => (pin = v), pinSize: v => (pinSize = v), pinPaint: v => (pinPaint = v), pinDrop: v => (pinDrop = v),
  pinTo: v => (pinTo = v), pinSync: v => (pinSync = v), lastPin: v => (lastPin = v), pinTake: v => (pinTake = v),
  pinDrawn: v => (pinDrawn = v) });
