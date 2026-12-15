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
// What each demo does, by type. A bug or a wish that applies to one type ("should also play while the
// element is only previewed") is fixed once, for the whole type, in startDemo / the shared helpers.
//   transient  the setting's own element appears during a gesture and goes again (a hint, a thumbnail,
//              a sheet). When your settings hide it, the selected element is previewed as a ghost and the
//              demo still spawns and removes it, on the ghost, so you see what you are hiding.
//   gesture    a finger does something and the result shows (seek, swipe, double-tap, tap and hold);
//              the element it acts on comes from NEEDS when your settings hide it.
//   toast      a confirmation pill appears (remember speed / quality).
//   motion     an element already on screen changes over time (countdown, glow, captions, nav width).
//   overlay    guides drawn over the player (swipe zones and their style, size and colours).
// Comparisons (Off / On side by side) are not demos: they live in stories/ (scen(), stories/kit.js).
const DEMO_TYPES = {
  transient: "hide_player_gesture_hints hide_shorts_gesture_hints hide_shorts_paused_overlay_buttons seekbar_thumbnail_preview sb_create_new_segment sb_create_new_segment_step sb_voting_button",
  gesture: "tap_to_seek slide_to_seek disable_precise_seeking_gesture swipe_seek disable_shorts_double_tap_to_like swap_save_and_queue_actions",
  toast: "remember_playback_speed_last_selected_toast remember_video_quality_last_selected_toast",
  motion: "exit_fullscreen disable_like_subscribe_glow stable_caption_blocks niconico_comments",
  overlay: "swipe_left_zone swipe_right_zone swipe_top_zone swipe_overlay_style swipe_overlay_background_opacity swipe_text_overlay_size swipe_overlay_progress_volume_color swipe_overlay_progress_brightness_color swipe_overlay_progress_speed_color swipe_zone_width swipe_overlay_timeout swipe_speed_step swipe_speed_sensitivity swipe_zone_preview swipe_speed_zone_height",
};
const DEMO_TYPE = {};
Object.entries(DEMO_TYPES).forEach(([t, ks]) => ks.split(" ").forEach(k => { DEMO_TYPE["morphe_" + k] = t; }));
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
export { LOOP_MS, demoStep, setDemoStep, DEMO_TYPE, demoOnGhost, setDemoOnGhost, fadeC, dT, dEvery, onDemoStop,
  stopDemo, label, finger, keepRest, toRest, fadeBack, fadeBackStop, place, hideF, tapAt, fmt, setSeek, showPill,
  nothing7 };
expose({ LOOP_MS: () => LOOP_MS, demoStep: () => demoStep, setDemoStep: () => setDemoStep, DEMO_TYPES: () => DEMO_TYPES,
  DEMO_TYPE: () => DEMO_TYPE, demoOnGhost: () => demoOnGhost, setDemoOnGhost: () => setDemoOnGhost, fadeC: () => fadeC,
  dT: () => dT, dEvery: () => dEvery, demoUndo: () => demoUndo, onDemoStop: () => onDemoStop, stopDemo: () => stopDemo,
  showSceneLabel: () => showSceneLabel, label: () => label, finger: () => finger, keepRest: () => keepRest,
  toRest: () => toRest, FADE_BACK: () => FADE_BACK, fadeBack: () => fadeBack, fadeBackStop: () => fadeBackStop,
  place: () => place, hideF: () => hideF, tapAt: () => tapAt, fmt: () => fmt, setSeek: () => setSeek,
  showPill: () => showPill, PILL_PARTS: () => PILL_PARTS, placePill: () => placePill, nothing7: () => nothing7 },
  { demoStep: v => (demoStep = v), setDemoStep: v => (setDemoStep = v), demoOnGhost: v => (demoOnGhost = v),
  setDemoOnGhost: v => (setDemoOnGhost = v), fadeC: v => (fadeC = v), stopDemo: v => (stopDemo = v),
  label: v => (label = v), finger: v => (finger = v), keepRest: v => (keepRest = v), toRest: v => (toRest = v),
  fadeBack: v => (fadeBack = v), fadeBackStop: v => (fadeBackStop = v), place: v => (place = v),
  hideF: v => (hideF = v), tapAt: v => (tapAt = v), fmt: v => (fmt = v), setSeek: v => (setSeek = v),
  showPill: v => (showPill = v), placePill: v => (placePill = v) });
