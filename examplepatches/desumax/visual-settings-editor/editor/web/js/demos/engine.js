"use strict";
// Live demos: the looping animations played on the preview itself for gestures and behaviours (the engine).
import "../stories/section-order.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { clock } from "../core.js";
import { fingerShow } from "../stories/kit.js";
import { flash7 } from "../stories/fullscreen.js";
import { covers } from "./more.js";

// ------------------------------------------------------------------ demos (gesture / behaviour), faster loop
const LOOP_MS = 1500;
let demoStep = 0;
function setDemoStep(v) { return (demoStep = v); } // set from another file
// The settings whose own element appears during a gesture and goes again (a hint, a thumbnail, a sheet).
// When your settings hide it, the selected element is previewed as a ghost and the demo still spawns and
// removes it, on the ghost, so you see what you are hiding. (Off / On comparisons are not demos: stories/.)
const DEMO_TRANSIENT = new Set("hide_player_gesture_hints hide_shorts_gesture_hints hide_shorts_paused_overlay_buttons seekbar_thumbnail_preview sb_create_new_segment sb_create_new_segment_step sb_voting_button".split(" ").map(k => "morphe_" + k));
// true while a transient demo plays on a ghost (its element is hidden by your settings)
let demoOnGhost = false;
function setDemoOnGhost(v) { return (demoOnGhost = v); } // set from another file
// fade a selectable element in or out, also when it is a ghost (whose opacity is otherwise fixed)
function fadeC(el, show) { if (!el) return; el.classList.add("dzt"); el.classList.toggle("dz", !show); }
// Every timer a demo starts runs on the clock's "demo" track, so switching to another setting (or
// toggling this one) cancels what the previous run still had queued, and the finger starts clean:
// no hold ring, seek position or toast from the last demo leaks into the next.
const dT = (fn, ms) => clock.after("demo", ms, fn);
const dEvery = (fn, ms) => clock.every("demo", ms, fn);
// cleanups a demo registers for when it is cut short (another setting selected mid-animation)
const demoUndo = [];
const onDemoStop = fn => { if (demoUndo.length < 8) demoUndo.push(fn); };
function stopDemo() {
  clock.stop("demo");
  // newest first: a demo that repeats notes on every round how things stood, and only its first round saw them
  // untouched (run oldest first, the last word went to a round that had found the demo's own pick or hidden hint)
  demoUndo.splice(0).reverse().forEach(fn => { try { fn(); } catch { /* the scene was redrawn */ } });
  demoOnGhost = false;
  document.querySelectorAll("#stage .finger").forEach(f => { f.style.transition = "none"; f.classList.remove("show", "hold", "tap"); });
  document.querySelectorAll("#stage .toastin.dyn").forEach(n => n.remove()); document.querySelectorAll("#stage .demo-label.dyn").forEach(n => { n.style.opacity = "0"; setTimeout(() => { n.remove(); showSceneLabel(); }, 250); }); }
const showSceneLabel = () => { if (!document.querySelector("#stage .demo-label.dyn")) document.querySelectorAll("#stage .demo-label:not(.dyn)").forEach(n => { n.style.visibility = ""; }); };
// Demos no longer caption themselves (the animation explains itself). Only notes
// that say why nothing shows (force) still appear.
function label(text, bad, ms, force) {
  if (!force) return;
  const st = $("stage");
  st.querySelectorAll(".demo-label.dyn").forEach(n => n.remove());
  st.querySelectorAll(".demo-label:not(.dyn)").forEach(n => { n.style.visibility = "hidden"; }); // the scene's own label would sit right under it
  const d = document.createElement("div");
  d.className = "demo-label dyn" + (bad ? " bad" : "");
  d.textContent = text + (demoOnGhost ? " (hidden)" : "");
  st.firstElementChild?.appendChild(d);
  const top = d.getBoundingClientRect().bottom - (st.firstElementChild || st).getBoundingClientRect().top + 8;
  st.querySelectorAll(".toastin.dyn").forEach(t => { if (parseFloat(t.style.top) < top) t.style.top = top + "px"; }); // a pill shown first moves below
  if (ms) dT(() => { d.style.opacity = "0"; setTimeout(() => { d.remove(); showSceneLabel(); }, 300); }, ms);
}
function finger() { return document.querySelector("#stage .finger"); }
// A part of the stage that a demo moves often has its resting value as an inline style of its own
// (the seekbar's fill and knob, the thumbnail bubble). Clearing the property after the demo dropped that
// value: the bubble sat clipped at the edge, the seekbar lost its glide. keepRest remembers the
// inline value before the demo first writes it; toRest puts it back. Every demo uses these.
function keepRest(el, prop) { if (el && el.dataset["rest_" + prop] === undefined) el.dataset["rest_" + prop] = el.style[prop]; }
function toRest(el, prop) { if (el) el.style[prop] = el.dataset["rest_" + prop] || ""; }
// A part that a demo moved goes back to its start without travelling there: it fades out where it
// is and fades in at its start, like the finger but faster (for every such part).
// `back` puts everything in its starting place; it runs while the parts are invisible.
const FADE_BACK = 110;
// The next round of a demo can begin before the fade has finished: fadeBackStop(els) at the start of a
// round drops the steps still due, so they don't put a transition back onto a part that is now
// following the finger (the thumb lagged behind the finger in Seekbar thumbnails).
function fadeBack(els, back) {
  els = els.filter(Boolean); if (!els.length) return back();
  const tok = {}, mine = () => els.every(e => e._fadeBack === tok);
  els.forEach(e => e._fadeBack = tok);
  const show = () => els.forEach(e => { e._fadeBack = null; e.style.opacity = ""; toRest(e, "transition"); });
  onDemoStop(show);
  els.forEach(e => { keepRest(e, "transition"); e.style.transition = `opacity ${FADE_BACK}ms var(--ease)`; e.style.opacity = "0"; });
  dT(() => {
    if (!mine()) return;
    back(); els.forEach(e => e.style.transition = "none"); void els[0].offsetWidth;
    els.forEach(e => { e.style.transition = `opacity ${FADE_BACK}ms var(--ease)`; e.style.opacity = ""; });
    dT(() => { if (mine()) els.forEach(e => { e._fadeBack = null; toRest(e, "transition"); }); }, FADE_BACK + 20);
  }, FADE_BACK);
}
function fadeBackStop(els) { els.forEach(e => { if (e && e._fadeBack) { e._fadeBack = null; e.style.opacity = ""; } }); }
// Demos give the finger's spot in the preview's coordinates (from #stage's box). The finger is drawn
// inside a part of the scene, often one that scrolls (the watch page), so the spot is turned into that
// part's own coordinates, scroll included: measured while the page still scrolled back to its top, the
// finger otherwise appeared at the very top of the screen and stayed off its target
// (Video action bar layout). Every stage demo places its finger through here.
function place(f, x, y, ms) {
  const p = f.offsetParent, st = $("stage");
  if (p && p !== st && st.contains(p)) { const a = st.getBoundingClientRect(), b = p.getBoundingClientRect(); x += a.left - b.left + p.scrollLeft - p.clientLeft; y += a.top - b.top + p.scrollTop - p.clientTop; }
  fingerShow(f, x, y, ms);
}
function hideF(f, after) { dT(() => { f.classList.remove("show", "hold"); }, after); }
function tapAt(x, y, f = finger()) { if (!f) return; place(f, x, y); f._lifted = true; f.classList.remove("tap"); void f.offsetWidth; f.classList.add("tap"); hideF(f, 520); }
function fmt(total, pct) { const s = Math.round(total * pct / 100); return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`; }
function setSeek(pct) { const p = $("played"); if (p) p.style.width = pct + "%"; ["knob", "knobRing"].forEach(id => { const k = $(id); if (k) k.style.left = pct + "%"; }); }
// A message pill on the live preview: on the screen that is on top (a story's cover, else the preview).
function showPill(text, ms = 1100) {
  const st = covers().pop() || $("stage").firstElementChild; if (!st) return;
  const d = document.createElement("div"); d.className = "toastin dyn"; d.textContent = text; st.appendChild(d);
  placePill(d, st);
  flash7(d); // the same blue double pulse as a changing part in the comparisons, so the eye finds it
  dT(() => d.remove(), ms);
}
// Where a message pill goes: the highest spot inside the preview box where it covers nothing: no
// button, badge, readout or other message, and no text. On a crowded screen every spot covers
// something: then it takes the spot that covers least. It never leaves the box (stepping below one
// part after another used to push it out under the bottom edge, where it was cut off).
const PILL_PARTS = ".toastin, .demo-label, .c, .chip, .badge-txt, .pbtn, .time";
function placePill(d, host) {
  const stage = $("stage"), hr = host.getBoundingClientRect(), vr = stage.getBoundingClientRect(), k = (vr.width / (stage.offsetWidth || 1)) || 1;
  const seen = e => { if (!e.getClientRects().length) return false; const cs = getComputedStyle(e); return cs.visibility !== "hidden" && parseFloat(cs.opacity) > .05; }; // a hidden part is no obstacle
  const boxes = [], area = hr.width * hr.height || 1;
  // Nor is a part with something else drawn over its middle (the centre button under the end screen's
  // cards). The hit test tells: a cover ignores taps, so it is opened to the test while this runs.
  const pe = host.style.pointerEvents; host.style.pointerEvents = "auto";
  const under = (e, q) => { const top = document.elementsFromPoint((q.left + q.right) / 2, (q.top + q.bottom) / 2).find(h => host.contains(h) && h !== d && !d.contains(h)); return !!top && !e.contains(top) && !top.contains(e); };
  host.querySelectorAll(PILL_PARTS).forEach(e => { // only small parts count, not whole panels
    if (e === d || e.contains(d) || !seen(e)) return;
    const q = e.getBoundingClientRect(); if (q.width * q.height <= area * .2 && !under(e, q)) boxes.push([q, 3]);
  });
  host.style.pointerEvents = pe;
  const walk = document.createTreeWalker(host, NodeFilter.SHOW_TEXT), range = document.createRange();
  for (let n = walk.nextNode(); n; n = walk.nextNode()) {
    if (!n.nodeValue.trim() || d.contains(n) || !seen(n.parentElement)) continue;
    range.selectNodeContents(n); const q = range.getBoundingClientRect(); if (q.width > 1 && q.height > 1) boxes.push([q, 1]);
  }
  const first = 14, last = (Math.min(hr.bottom, vr.bottom) - Math.max(hr.top, vr.top)) / k - d.offsetHeight - 12;
  d.style.top = first + "px";
  // measured with the room its pulse takes (it grows by 30% around its middle, plus the ring)
  const a = d.getBoundingClientRect(), gx = a.width * .15 + 3 * k, gy = a.height * .15 + 3 * k;
  let best = first, least = Infinity;
  for (let top = first; top <= Math.max(first, last); top += 4) {
    const dy = (top - first) * k; let cost = 0;
    for (const [q, w] of boxes) {
      const ox = Math.min(a.right + gx, q.right) - Math.max(a.left - gx, q.left), oy = Math.min(a.bottom + dy + gy, q.bottom) - Math.max(a.top + dy - gy, q.top);
      if (ox > 2 && oy > 2) cost += ox * oy * w;
    }
    if (cost < least) { least = cost; best = top; if (!cost) break; }
  }
  d.style.top = best + "px";
}
// A gesture that the setting leaves without effect says so, in the same words as the comparisons
// ("Nothing happens"): a finger moving over a preview where nothing answers looked broken.
const nothing7 = (ms = 1100) => showPill("Nothing happens", ms);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  DEMO_TRANSIENT,
  LOOP_MS,
  dEvery,
  dT,
  demoOnGhost,
  demoStep,
  fadeBack,
  fadeBackStop,
  fadeC,
  finger,
  fmt,
  hideF,
  keepRest,
  label,
  nothing7,
  onDemoStop,
  place,
  setDemoOnGhost,
  setDemoStep,
  setSeek,
  showPill,
  stopDemo,
  tapAt,
  toRest,
};
expose({
  DEMO_TRANSIENT: () => DEMO_TRANSIENT,
  FADE_BACK: () => FADE_BACK,
  LOOP_MS: () => LOOP_MS,
  PILL_PARTS: () => PILL_PARTS,
  dEvery: () => dEvery,
  dT: () => dT,
  demoOnGhost: () => demoOnGhost,
  demoStep: () => demoStep,
  demoUndo: () => demoUndo,
  fadeBack: () => fadeBack,
  fadeBackStop: () => fadeBackStop,
  fadeC: () => fadeC,
  finger: () => finger,
  fmt: () => fmt,
  hideF: () => hideF,
  keepRest: () => keepRest,
  label: () => label,
  nothing7: () => nothing7,
  onDemoStop: () => onDemoStop,
  place: () => place,
  placePill: () => placePill,
  setDemoOnGhost: () => setDemoOnGhost,
  setDemoStep: () => setDemoStep,
  setSeek: () => setSeek,
  showPill: () => showPill,
  showSceneLabel: () => showSceneLabel,
  stopDemo: () => stopDemo,
  tapAt: () => tapAt,
  toRest: () => toRest,
}, { demoOnGhost: v => (demoOnGhost = v), demoStep: v => (demoStep = v), placePill: v => (placePill = v) });
