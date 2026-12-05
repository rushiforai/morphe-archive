"use strict";
// Stories: haptics, player buttons, loop, Shorts autoplay, chapter skip, speed on hold.
import "./kit.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, ART } from "../core.js";
import { SCN_HOLD, scen, footPill, device, playerArea, rotate, scStretch, situation, buzz, later, at, KEEP, fingerTo,
  tapF, miniSeek, miniTime, miniVideo, haptic } from "./kit.js";
import { keepPillIn, flash7 } from "./fullscreen.js";
import { ico7 } from "./kit-more.js";

scen("seekbar", "disable_haptic_feedback_chapters", haptic("Crossing a chapter", { run(dev, f, b) {
  // the finger drags the seekbar; at each chapter mark the thumb sticks for a moment (as in the app)
  // and the phone vibrates the instant the thumb reaches the mark
  const W = dev.clientWidth, H = dev.clientHeight, y = H * .84 - 2, X = m => W * (.08 + .84 * m), mp = dev.querySelector(".mp");
  const stops = [.30, .45, .62, .80, .92]; let t = 300;
  at(100, () => { fingerTo(f, X(stops[0]), y); mp.style.width = "30%"; });
  for (let i = 1; i < stops.length; i++) {
    const dur = Math.round(1700 * (stops[i] - stops[i - 1]));
    at(t, () => { fingerTo(f, X(stops[i]), y, dur * scStretch); mp.style.transition = `width ${dur * scStretch}ms linear`; mp.style.width = stops[i] * 100 + "%"; });
    t += dur;
    if (i < stops.length - 1) { at(t, b); t += 420; }
  }
} }));

scen("seekbar", "disable_haptic_feedback_precise_seeking", haptic("Entering precise seeking", { run(dev, f, b) {
  // hold the seekbar and pull up: the thumbnail strip opens right above the seekbar, under the finger,
  // and sliding sideways scrubs through it
  const W = dev.clientWidth, H = dev.clientHeight, y0 = H * .84 - 2;
  at(100, () => { fingerTo(f, W * .4, y0); f.classList.add("hold"); });
  at(450, () => fingerTo(f, W * .4, H * .6, 500));
  at(950, () => { b(); dev.insertAdjacentHTML("beforeend", `<div class="ps7" style="position:absolute;left:4%;right:4%;bottom:25%;height:28%;overflow:hidden;border-radius:2px;opacity:0;transform:translateY(6px);transition:opacity .25s,transform .25s"><div class="ps7s" style="position:absolute;left:0;top:0;bottom:0;display:flex;gap:2px;transition:transform 1.2s var(--ease)">${[1, 2, 3, 4, 5, 6, 7, 0].map(i => `<div style="height:100%;aspect-ratio:16/9;background:${ART[i]}"></div>`).join("")}</div><i style="position:absolute;left:calc(50% - 1px);top:0;bottom:0;width:2px;background:#fff"></i></div>`); requestAnimationFrame(() => { const s = dev.querySelector(".ps7"); if (s) { s.style.opacity = 1; s.style.transform = "none"; } }); });
  at(1500, () => { fingerTo(f, W * .62, H * .6, 1200 * scStretch); const s = dev.querySelector(".ps7s"); if (s) { s.style.transitionDuration = 1200 * scStretch + "ms"; s.style.transform = "translateX(-30%)"; } });
  at(2900, () => f.classList.remove("hold"));
} }));
scen("seekbar", "disable_haptic_feedback_seek_undo", haptic("", { run(dev, f, b) {
  const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => fingerTo(f, W * .3, H * .84)); at(300, () => { fingerTo(f, W * .7, H * .84, 700); dev.querySelector(".mp").style.width = "70%"; });
  at(1100, () => fingerTo(f, W * .7, H * .2, 500)); at(1600, () => { b(); dev.querySelector(".mp").style.width = "30%"; dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">Release to cancel</div>`); });
} }));
scen("seekbar", "disable_haptic_feedback_tap_and_hold", haptic("", { run(dev, f, b) {
  const W = dev.clientWidth, H = dev.clientHeight;
  at(150, () => { fingerTo(f, W * .55, H * .45); f.classList.add("hold"); }); at(800, () => { b(); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">2x ▸▸</div>`); });
  at(2000, () => f.classList.remove("hold"));
} }));
scen("seekbar", "disable_haptic_feedback_zoom", haptic("Pinch to zoom snaps to fill", { letterbox: true, run(dev, f, b) {
  // the video starts with black bars at the sides; two fingers spread it, and it snaps to fill the screen
  const W = dev.clientWidth, H = dev.clientHeight, v = dev.querySelector(".mv7");
  const f2 = f.cloneNode(true); f2.removeAttribute("id"); dev.appendChild(f2);
  at(150, () => { fingerTo(f, W * .44, H * .42); fingerTo(f2, W * .56, H * .58); });
  at(400, () => { fingerTo(f, W * .3, H * .3, 600 * scStretch); fingerTo(f2, W * .7, H * .7, 600 * scStretch); v.style.transition = `left ${600 * scStretch}ms, right ${600 * scStretch}ms, top ${600 * scStretch}ms, bottom ${600 * scStretch}ms`; v.style.left = v.style.right = "6%"; v.style.top = v.style.bottom = "-5%"; });
  // the snap: the last stretch jumps to the edges quickly
  at(1050, () => { fingerTo(f, W * .24, H * .24, 160); fingerTo(f2, W * .76, H * .76, 160); v.style.transition = "left 160ms cubic-bezier(.3,1.4,.5,1), right 160ms cubic-bezier(.3,1.4,.5,1), top 160ms, bottom 160ms"; v.style.left = v.style.right = "0"; v.style.top = v.style.bottom = "-12%"; });
  at(1210, () => { b(); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">Zoomed to fill</div>`); });
  at(2000, () => { f.classList.remove("show"); f2.classList.remove("show"); });
} }));

// SwipeControlsOverlayLayout.onEnterSwipeSession: one buzz when a swipe starts, from the hold that engages it
// (PressToSwipeController.onLongPress, "Press to swipe"); the level steps themselves never buzz
// the level bar starts right of the buzz pill (left 7, 26 wide), so the two never overlap (Max, Nov 29)
scen("fullscreen", "swipe_haptic_feedback", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(6)}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  dev.insertAdjacentHTML("beforeend", `<div class="lvl7" style="position:absolute;left:40px;top:18%;bottom:18%;width:6px;display:grid;grid-template-rows:repeat(4,1fr);gap:2px;opacity:0;transition:opacity .2s">${[3, 2, 1, 0].map(i => `<i data-s="${i}" style="position:relative;border-radius:2px;background:#ffffff33;transition:background .15s"></i>`).join("")}</div>`);
  at(100, () => { fingerTo(f, W * .82, H * .8); f.classList.add("hold"); });
  at(700, () => { buzz(dev, on); dev.querySelector(".lvl7").style.opacity = 1; });
  at(900, () => { f.classList.remove("hold"); fingerTo(f, W * .82, H * .2, 1200); });
  [1100, 1400, 1700, 2000].forEach((t, i) => at(t, () => { dev.querySelector(`.lvl7 [data-s="${i}"]`).style.background = "#fff"; }));
  at(2300, () => f.classList.remove("show"));
  return "";
});
// Where a component really sits in the live preview, as fractions of its video frame, so a
// scenario draws its button in the same place. Measured before the canvas covers the stage;
// the fallback is used when the component is not on screen (switched off or in the tray).
function anchor(k, fx, fy) {
  const el = [...document.querySelectorAll(`#stage [data-k="${k}"]`)].find(e => e.offsetParent && !e.classList.contains("intray"));
  const frame = el && el.closest(".video");
  if (!el || !frame) return [fx, fy];
  const r = el.getBoundingClientRect(), b = frame.getBoundingClientRect();
  if (!r.width || !b.width) return [fx, fy];
  return [(r.left + r.width / 2 - b.left) / b.width, (r.top + r.height / 2 - b.top) / b.height];
}
const at_ = (fx, fy, size) => `position:absolute;left:calc(${(fx * 100).toFixed(1)}% - ${size / 2}px);top:calc(${(fy * 100).toFixed(1)}% - ${size / 2}px);width:${size}px;height:${size}px`;
scen("player", "fullscreen_video_scale_button_fullscreen_only", (box, on) => {
  const [fx, fy] = anchor("morphe_fullscreen_video_scale_button", .78, .86);
  const btn = `<div class="scb" style="${at_(fx, fy, 18)};border-radius:5px;background:rgba(0,0,0,.45);display:grid;place-items:center;transition:opacity .4s var(--ease)">${I("crop", "ico", 'style="width:13px;height:13px"')}</div>`;
  box.innerHTML = device("port", playerArea(0, btn));
  const dev = box.querySelector(".dev"), b = box.querySelector(".scb");
  // Start in the new state: with the option on, the portrait player never shows the button.
  // No sentences under the phones (FOOT_OFF): the phones get that room and the button says it.
  b.style.opacity = on ? "0" : "1";
  at(1300, () => { rotate(dev, "land"); b.style.opacity = "1"; flash7(b); });
  // the loop ends as it began
  at(2500, () => { rotate(dev, "port"); b.style.opacity = on ? "0" : "1"; });
  return "";
});
scen("player", "copy_video_link_with_timestamp_button", (box, on) => {
  // The "Copy video link" button: a tap copies the plain link, or with this option the link with the
  // time it was paused at. Each side shows the button, the tap, and the link that was copied.
  let [fx, fy] = anchor("morphe_copy_video_link_button", .8, .2);
  box.innerHTML = device("land", `${miniVideo(0)}<div class="cpb" style="${at_(fx, fy, 22)};display:grid;place-items:center;border-radius:50%;background:rgba(0,0,0,.45);transition:transform .2s,background .2s">${I("link", "ico", 'style="width:14px;height:14px"')}</div>${miniSeek(17)}${miniTime("3:12 / 18:42")}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), btn = dev.querySelector(".cpb"); const W = dev.clientWidth, H = dev.clientHeight;
  // the button sits above the seekbar, never on it, as in YouTube's player (Max, round 5: "the link icon continues to
  // be on the seekbar"; the big preview's button row is under its seekbar, so its height alone put the button on the bar)
  { const bar = dev.querySelector(".msk"), top = bar.offsetTop - 4 - 22; if (btn.offsetTop + 22 > bar.offsetTop - 4) { btn.style.top = top + "px"; fy = (top + 11) / H; } }
  const plain = "youtu.be/cAb1n", timed = "youtu.be/cAb1n?t=192";
  // two lines (Max, Nov 25: three reached down over the time and the seekbar), placed above them; the link stays
  // whole on its line (the engine's text check: "?t=192" broke onto a line of its own)
  const toast = link => { dev.querySelectorAll(".toastin").forEach(e => e.remove()); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:34%">Link copied<br><b style="font-weight:500;color:#9cd1ff;white-space:nowrap">${link}</b></div>`); keepPillIn(dev.lastElementChild); };
  const press = on => { btn.style.transform = on ? "scale(.88)" : ""; btn.style.background = on ? "rgba(62,166,255,.55)" : "rgba(0,0,0,.45)"; };
  const fade = () => dev.querySelectorAll(".toastin").forEach(e => { e.style.transition = "opacity .3s"; e.style.opacity = 0; });
  // the button is seen before the hand comes, and the hand lifts after the tap (Max, round 4: "What is the finger icon
  // even pressing": it landed on the button at once and stayed on it, so the button was never seen)
  at(0, KEEP); at(450, () => fingerTo(f, W * fx, H * fy));
  at(800, () => { tapF(f); press(true); }); at(1000, () => { press(false); toast(on ? timed : plain); f.classList.remove("show"); });
  // only the tap (Max, Nov 25: with the hold shown too, each side's pill took the other side's link in
  // turn, so the link with the time jumped left and right as the story looped): each side keeps its link
  at(3600, fade);
  return "";
});
SCN_HOLD.morphe_copy_video_link_with_timestamp_button = 4200;
scen("player", "loop_video", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(2)}${miniTime("0:00 / 0:42", "lv7")}${miniSeek(55)}`);
  const dev = box.querySelector(".dev"); const mp = dev.querySelector(".mp"), t = dev.querySelector(".lv7");
  const runClock = (from, to, ms) => { const t0 = performance.now(); const tick = () => { const p = Math.min(1, (performance.now() - t0) / (ms * scStretch)); const s = Math.round(from + (to - from) * p); const tx = `0:${String(s).padStart(2, "0")} / 0:42`; if (t.isConnected && t.textContent !== tx) t.textContent = tx; /* only when the second changes */ if (p < 1 && t.isConnected) requestAnimationFrame(tick); }; tick(); };
  situation("The video reaches its end");
  at(100, () => { mp.style.transition = `width ${1000 * scStretch}ms linear`; mp.style.width = "100%"; runClock(23, 42, 1000); });
  at(1150, () => {
    if (on) { mp.style.transition = "none"; mp.style.width = "0%"; t.textContent = "0:00 / 0:42"; dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:30%">⟲ Replaying</div>`); }
    else dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;inset:0;background:rgba(0,0,0,.65);display:grid;place-content:center;gap:4px;justify-items:center;font-size:10px"><span style="color:#aaa;font-size:8px">Up next in 3</span><b style="font-weight:500">Night train to Bodø</b></div>`);
  });
  // with the option on, the same video really plays again from the start
  at(1500, () => { if (!on) return; situation("…and plays again from the start"); dev.querySelectorAll(".toastin").forEach(e => { e.style.transition = "opacity .3s"; e.style.opacity = 0; }); void mp.offsetWidth; mp.style.transition = `width ${2200 * scStretch}ms linear`; mp.style.width = "48%"; runClock(0, 20, 2200); });
  return on ? "At the end the video starts again and keeps playing" : "At the end YouTube moves on to the next video";
});
SCN_HOLD.morphe_loop_video = 3800;
scen("shorts", "shorts_autoplay", (box, on) => {
  situation("A Short is ending");
  box.innerHTML = device("port", `<div class="sh" style="position:absolute;left:0;right:0;top:0;height:200%;transition:transform .5s var(--ease)"><div style="height:50%;background:${ART[5]}"></div><div style="height:50%;background:${ART[7]}"></div></div>${miniSeek(70)}`);
  const dev = box.querySelector(".dev"); const mp = dev.querySelector(".mp");
  at(100, () => { mp.style.width = "100%"; });
  // Off: the same Short plays again from the start (Morphe: "Advances to the next Short automatically instead of repeating
  // the current one"), shown by the Short itself, not a small "Repeats" pill (Max, round 8: too small, and it read as if
  // the option repeated): the loop sign large in the middle, the progress line back at the start and running again
  at(1100, () => { mp.style.transition = "none"; mp.style.width = "0%"; if (on) { dev.querySelector(".sh").style.transform = "translateY(-50%)"; return; }
    dev.insertAdjacentHTML("beforeend", `<div class="lp7" style="position:absolute;left:50%;top:42%;translate:-50% -50%;width:34px;height:34px;border-radius:50%;background:rgba(0,0,0,.6);display:grid;place-items:center;animation:pop .25s var(--ease);transition:opacity .4s">${ico7("loop", 22, "#fff")}</div>`);
    void mp.offsetWidth; mp.style.transition = `width ${2400 * scStretch}ms linear`; mp.style.width = "60%";
    later(() => { const l = dev.querySelector(".lp7"); if (l) l.style.opacity = 0; }, 1100); });
  return footPill(on ? "When a Short ends, the next one starts" : "When a Short ends, it repeats");
});
// DisableDoubleTapActionsPatch: the TWO-finger double tap skips to the next chapter; disabled, it seeks by the
// double tap length like a one-finger double tap
scen("seekbar", "disable_chapter_skip_double_tap", (box, disabled) => {
  box.innerHTML = device("land", `${miniVideo(3)}${miniSeek(30, [45, 70])}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  const f2 = f.cloneNode(true); f2.removeAttribute("id"); dev.appendChild(f2);
  // YouTube's two-finger double tap (Morphe's summary: "which may be accidentally triggered with one finger"): one
  // finger on each side of the screen, each tapping twice (Max, Nov 29; round 5: "if morphe says it's two fingers then
  // restore the finger icon per side of the display")
  at(100, () => { fingerTo(f, W * .14, H * .46); fingerTo(f2, W * .86, H * .46); });
  at(350, () => { tapF(f); tapF(f2); }); at(550, () => { tapF(f); tapF(f2); });
  at(700, () => { dev.querySelector(".mp").style.width = disabled ? "35%" : "45%"; dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">${disabled ? "+10 seconds" : "Next chapter ▸"}</div>`); });
  at(1500, () => { f.classList.remove("show"); f2.classList.remove("show"); });
  return "";
});
// CustomPlaybackSpeedPatch: 0 turns tap and hold speed off (the hold does nothing)
scen("seekbar", "speed_tap_and_hold", (box, v) => {
  box.innerHTML = device("land", `${miniVideo(4)}${miniSeek(30)}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight, sp = Number(v) || 0;
  at(150, () => { fingerTo(f, W * .5, H * .45); f.classList.add("hold"); });
  // both sides hold for the same time, so the faster speed covers proportionally more of the video
  at(600, () => { const mp = dev.querySelector(".mp"); mp.style.transition = `width ${1.4 * scStretch}s linear`; mp.style.width = (sp ? Math.min(95, 30 + 11 * sp) : 41) + "%"; if (sp) dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8px">${sp}x ▸▸</div>`); });
  at(2000, () => f.classList.remove("hold"));
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ anchor: () => anchor, at_: () => at_ },
  { anchor: v => (anchor = v) });
