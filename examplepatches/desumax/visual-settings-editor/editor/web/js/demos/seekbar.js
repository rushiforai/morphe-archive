"use strict";
// Demos: the seekbar.
import "./gestures.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { I, clock, def } from "../core.js";
import { at, device, fingerTo, miniVideo, scen, situation } from "../stories/kit.js";
import {
  dT,
  demoStep,
  fadeBack,
  fadeBackStop,
  fadeC,
  finger,
  fmt,
  hideF,
  keepRest,
  label,
  onDemoStop,
  place,
  setSeek,
  showPill,
  tapAt,
  toRest,
} from "./engine.js";
import { DEMOS } from "./gestures.js";

// ------------------------------------------------------------------ seekbar: more animations
def("seekbar", "style", "custom_seekbar_thumb custom_seekbar_thumb_scale_type");
Object.assign(DEMOS, {
  morphe_seekbar_thumbnail_preview(on) {
    const seek = $("seek"), f = finger(), bub = $("thumbBubble"); if (!seek || !f) return;
    const st = $("stage").getBoundingClientRect(), r = seek.getBoundingClientRect();
    const pr = bub && bub.offsetParent ? bub.offsetParent.getBoundingClientRect() : st;
    const y = r.top - st.top + r.height / 2, p0 = 17, p1 = 70, total = 18 * 60 + 42;
    const xAt = pct => r.left + r.width * pct / 100;
    const played = $("played"), knob = $("knob"), ring = $("knobRing"), tl = bub && bub.querySelector(".time");
    fadeBackStop([played, knob, ring]);
    [played, knob, ring].forEach(e => { if (e) { keepRest(e, "transition"); e.style.transition = "none"; } });
    if (bub) { bub.classList.add("dragging"); bub.style.opacity = on ? "1" : "0"; }
    const frame = pct => {
      setSeek(pct); place(f, xAt(pct) - st.left, y);
      if (bub) { const half = 50, x = Math.min(Math.max(xAt(pct) - pr.left, half + 4), pr.width - half - 4); bub.style.left = x + "px"; }
      if (tl) tl.textContent = fmt(total, pct);
    };
    // the bubble's resting place is an inline left of its own: clearing it dropped the bubble to the left edge,
    // half outside the preview, between two rounds ("starts with the thumbnail clipped")
    keepRest(bub, "left");
    const reset = () => { if (bub) { bub.classList.remove("dragging"); toRest(bub, "left"); bub.style.opacity = ""; } if (tl) tl.textContent = "7:51"; [played, knob, ring].forEach(e => toRest(e, "transition")); setSeek(p0); };
    onDemoStop(reset);
    frame(p0); f.classList.add("hold");
    const t0 = performance.now() + 40, dur = 1000, tok = clock.run("demo");
    const step = now => {
      if (!clock.alive("demo", tok) || !document.body.contains(seek)) return;
      const t = Math.min(1, Math.max(0, (now - t0) / dur)), e = t < .5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
      frame(p0 + (p1 - p0) * e);
      if (t < 1) requestAnimationFrame(step);
      // (the fade out and back in end by about 1.4 s, inside the 1.5 s round, so the next drag starts clean)
      else dT(() => { f.classList.remove("show", "hold"); fadeBack([played, knob, ring], reset); }, 120);
    };
    requestAnimationFrame(step);
    label(on ? "Drag the seekbar: a thumbnail follows your finger" : "Drag the seekbar: no thumbnail, only the time", !on);
  },
  // Watch later button: a tap, then a tap and hold; which one saves and which opens the queue options swaps
  morphe_swap_save_and_queue_actions(swapped) {
    const btn = [...document.querySelectorAll('#stage [data-k="morphe_save_to_watch_later_button"]')].find(e => e.getClientRects().length); if (!btn) return;
    // the player scene has no finger of its own: add one
    if (!finger()) { const v = $("stage").firstElementChild; if (!v) return; v.insertAdjacentHTML("beforeend", `<div class="finger">${I("gesture")}</div>`); }
    const f = finger();
    const st = $("stage").getBoundingClientRect(), r = btn.getBoundingClientRect(), x = r.left - st.left + r.width / 2, y = r.top - st.top + r.height / 2;
    const hold = demoStep % 2 === 1, queue = hold !== swapped;
    if (hold) { place(f, x, y); f.classList.add("hold"); dT(() => f.classList.remove("hold"), 650); hideF(f, 900); } else tapAt(x, y);
    dT(() => showPill(queue ? "Queue: Play next · Add to queue" : "Saved to Watch later", 900), hold ? 600 : 150);
    label(`${hold ? "Tap and hold" : "Tap"}: ${queue ? "queue options" : "saves to Watch later"}`, false);
  },
  // every hint the setting hides, one gesture per round (only the first one showed): pull up
  // on the seekbar, slide back down to cancel, hold the video for 2x
  // the Shorts "Swipe up" tip: it appears over a Short, the arrow nudging up, and goes again
  morphe_hide_shorts_gesture_hints(hidden) {
    const hint = document.querySelector('#stage [data-k="morphe_hide_shorts_gesture_hints"]'); if (!hint) return;
    fadeC(hint, false); dT(() => fadeC(hint, !hidden), 40); dT(() => fadeC(hint, false), 1250);
    onDemoStop(() => hint.classList.remove("dz", "dzt"));
  },
  // a tap pauses the Short: the pause sign shows and, unless hidden, the paused overlay's buttons with it;
  // a second tap plays it again and both go
  morphe_hide_shorts_paused_overlay_buttons(hidden) {
    const st = $("stage"), W = st.clientWidth, H = st.clientHeight, ov = document.querySelector('#stage [data-k="morphe_hide_shorts_paused_overlay_buttons"]'), host = $("shortsStage");
    if (!ov || !host) return;
    fadeC(ov, false); tapAt(W * .45, H * .29);
    // (one sign for every round: a new one each round piled up, and only the first eight were taken away, onDemoStop)
    const sign = host.querySelector(".psign7") || host.appendChild(Object.assign(document.createElement("div"), { className: "psign7", innerHTML: I("play") }));
    dT(() => { sign.classList.add("on"); fadeC(ov, !hidden); }, 160);
    dT(() => tapAt(W * .45, H * .29), 1050);
    dT(() => { sign.classList.remove("on"); fadeC(ov, false); }, 1200);
    onDemoStop(() => { sign.remove(); ov.classList.remove("dz", "dzt"); });
  },
  morphe_hide_player_gesture_hints(hidden) {
    const f = finger(); if (!f) return; const st = $("stage"), W = st.clientWidth, H = st.clientHeight;
    const hint = document.querySelector('#stage [data-k="morphe_hide_player_gesture_hints"]'), pill = hint && hint.querySelector(".toastin");
    if (pill && !pill.dataset.first) pill.dataset.first = pill.textContent;
    const say = (txt, ms, lab) => dT(() => { if (pill) pill.textContent = txt; if (hint) fadeC(hint, !hidden); label(hidden ? `${lab}: no hint appears` : `${lab}: "${txt}"`, hidden); }, ms);
    if (hint) fadeC(hint, false);
    const step = demoStep % 3;
    // every one of these is a press that stays down, so the finger shows its hold circle for all three
    f.classList.add("hold");
    if (step === 0) { place(f, W * .42, H - 16); dT(() => place(f, W * .42, H - 90, 500), 120); say("Pull up for precise seeking", 320, "Pull up on the seekbar"); }
    else if (step === 1) { place(f, W * .42, H - 90); dT(() => place(f, W * .42, H - 26, 420), 120); say("Release to cancel", 360, "Slide back down"); }
    else { place(f, W * .7, H * .42); say("2x", 300, "Hold the video"); }
    dT(() => fadeC(hint, false), 1250); hideF(f, 1250);
    onDemoStop(() => { if (hint) hint.classList.remove("dz", "dzt"); if (pill && pill.dataset.first) { pill.textContent = pill.dataset.first; delete pill.dataset.first; } });
  },
});
const liveDev = (rew) => `${miniVideo(5)}<span style="position:absolute;left:8px;top:7px;font-size:8px;font-weight:700;background:#cc0000;padding:1px 4px;border-radius:2px">LIVE</span><div class="msk" style="position:absolute;left:8%;right:8%;bottom:16%;height:3px;background:rgba(255,255,255,.3)"><div class="buf" style="position:absolute;left:${rew}%;right:0;top:0;bottom:0;background:rgba(255,255,255,.35)"></div><div class="mp" style="position:absolute;left:0;top:0;bottom:0;width:100%;background:#ff0033;transition:width .9s var(--ease)"></div></div>`;
scen("seekbar", "live_stream_dvr", (box, on) => {
  situation("A live stream that blocks rewinding"); // no blue line
  box.innerHTML = device("land", liveDev(on ? 0 : 96));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mp = dev.querySelector(".mp"); const W = dev.clientWidth, H = dev.clientHeight;
  at(150, () => fingerTo(f, W * .9, H * .84)); at(450, () => { fingerTo(f, W * .35, H * .84, 900); if (on) mp.style.width = "35%"; });
  at(1400, () => dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">${on ? "−1:12:40 · rewinding" : "This stream can't be rewound"}</div>`));
  return on ? "You can drag back on any live stream" : "Rewinding is blocked on this stream (stock)";
});
scen("seekbar", "expand_live_stream_dvr_duration", (box, on) => {
  situation("Dragging back on a long live stream");
  box.innerHTML = device("land", liveDev(on ? 0 : 70));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mp = dev.querySelector(".mp"); const W = dev.clientWidth, H = dev.clientHeight;
  at(150, () => fingerTo(f, W * .9, H * .84)); at(450, () => { fingerTo(f, W * .1, H * .84, 1000); mp.style.width = on ? "3%" : "70%"; });
  at(1500, () => dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">${on ? "−3 days · stream start" : "Stops at −4:00:00"}</div>`));
  return on ? "Rewind up to 7 days back" : "Rewind stops after a few hours (stock)";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ liveDev: () => liveDev });
