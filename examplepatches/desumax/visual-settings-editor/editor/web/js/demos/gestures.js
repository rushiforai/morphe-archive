"use strict";
// Demos: gestures and behaviours.
import "./engine.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { motion } from "../motion.js";
import {
  A,
  I,
  V,
  clock,
  entryLabel,
  esc,
  ghosts,
  hintFailed,
  hintOk,
  isHideKey,
  selected,
  slid,
  state,
} from "../core.js";
import { glassCss, playerGlass } from "../scenes/nav.js";
import { fading } from "../scenes/sections.js";
import { DEVICE_VOLUME_LEVELS, VE } from "../stories/version.js";
import {
  DEMO_TRANSIENT,
  LOOP_MS,
  dEvery,
  dT,
  demoOnGhost,
  demoStep,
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
} from "./engine.js";
import { stageHold } from "../list-menu.js";

const DEMOS = {
  morphe_tap_to_seek(on) {
    const seek = $("seek"); if (!seek) return;
    const st = $("stage").getBoundingClientRect(), r = seek.getBoundingClientRect();
    const pct = [72, 30, 55, 88, 12][demoStep % 5];
    tapAt(r.left - st.left + r.width * pct / 100, r.top - st.top + r.height / 2); onDemoStop(() => setSeek(17));
    if (on) { dT(() => setSeek(pct), 120); label(`Tap on seekbar: jumps to ${fmt(18 * 60 + 42, pct)}`); }
    else { label("Tap on seekbar: nothing happens. Stock YouTube needs a drag.", true); dT(() => nothing7(900), 200); }
  },
  morphe_slide_to_seek(on) {
    const f = finger(); if (!f) return; const W = $("stage").clientWidth;
    place(f, W * .3, 90); f.classList.add("hold"); onDemoStop(() => setSeek(17));
    if (on) {
      // every loop starts from the resting point, so the seekbar moves each time, in step with the finger
      const moving = [$("played"), $("knob"), $("knobRing")].filter(Boolean);
      moving.forEach(e => { keepRest(e, "transition"); e.style.transition = "none"; }); setSeek(17); void $("stage").offsetWidth;
      label("Press and hold the video, then slide: seeks");
      dT(() => { place(f, W * .7, 90, 700); moving.forEach(e => e.style.transition = "width .7s var(--ease), left .7s var(--ease)"); setSeek(60); }, 250);
      dT(() => moving.forEach(e => toRest(e, "transition")), 1000); onDemoStop(() => moving.forEach(e => toRest(e, "transition")));
    }
    else { label("Press and hold the video: plays at 2x speed (stock)", true); showPill("2x ▸▸"); }
    hideF(f, 1150);
  },
  morphe_disable_precise_seeking_gesture(disabled) {
    const film = $("film"), f = finger(); if (!film || !f) return; const st = $("stage");
    place(f, st.clientWidth * .42, st.clientHeight - 40);
    dT(() => place(f, st.clientWidth * .42, st.clientHeight - 110, 450), 120);
    // the thumbnails rise into place one after another, then fade out together
    const cards = [...film.children], ease = "cubic-bezier(.2,.8,.2,1)";
    if (!disabled) {
      dT(() => { film.style.display = "flex"; cards.forEach((c, i) => c.animate([{ opacity: 0, transform: "translateY(10px) scale(.92)" }, { opacity: 1, transform: "none" }], { duration: 320, delay: Math.abs(i - 2) * 45, easing: ease, fill: "backwards" })); }, 430);
      dT(() => film.animate([{ opacity: 1 }, { opacity: 0, transform: "translateY(4px)" }], { duration: 220, easing: ease, fill: "forwards" }), 1050);
      label("Pull up on the seekbar: precise seeking opens");
    } else {
      // a gesture that is off has no hint: "Pull up for precise seeking" beside "Nothing happens" contradicted itself
      const hint = document.querySelector('#stage [data-k="morphe_hide_player_gesture_hints"]');
      if (hint) { const was = hint.style.visibility; hint.style.visibility = "hidden"; onDemoStop(() => { hint.style.visibility = was; }); }
      label("Pull up on the seekbar: precise seeking stays off", true); dT(() => nothing7(700), 500);
    }
    const close = () => { film.style.display = "none"; film.getAnimations().forEach(a => a.cancel()); };
    dT(close, 1290); hideF(f, 1150); onDemoStop(close);
  },
  morphe_swipe_left_zone(v) { swipeDemo("left", v); },
  morphe_swipe_right_zone(v) { swipeDemo("right", v); },
  // the overlay style (and its opacity and text size) is shared by every swipe zone: alternate sides
  morphe_swipe_overlay_style() {
    const side = ["left", "right", "top"][demoStep % (V("morphe_swipe_top_zone") && V("morphe_swipe_top_zone") !== "OFF" ? 3 : 2)];
    const v = V("morphe_swipe_" + side + "_zone");
    swipeDemo(side, v && v !== "OFF" ? v : side === "left" ? "BRIGHTNESS" : side === "right" ? "VOLUME" : "SPEED", "Shared by every zone · ");
  },
  morphe_swipe_top_zone(v) { swipeDemo("top", v); },
  // the overlay shows the way it is set up, and stays for the timeout after the finger lifts; the loop
  // waits for it, so a long timeout plays out in full
  morphe_swipe_overlay_timeout() {
    const ms = Math.max(0, Math.min(5000, Number(V("morphe_swipe_overlay_timeout")) || 0)), every = Math.ceil((1300 + ms) / LOOP_MS);
    if (demoStep % every) return;
    const side = ["left", "right", "top"].find(x => { const v = V("morphe_swipe_" + x + "_zone"); return v && v !== "OFF"; }) || "left";
    const v = V("morphe_swipe_" + side + "_zone");
    swipeDemo(side, v && v !== "OFF" ? v : "BRIGHTNESS", "", false, ms);
    dT(() => label(`Finger lifted: the overlay stays ${ms} ms`, false, ms + 200), 1050);
  },
  morphe_swipe_speed_step() { swipeDemo(speedSide(), "SPEED", "", false, 100, true); dT(() => label(`Speed changes in ${(SPEED_STEPS[V("morphe_swipe_speed_step")] || .05).toFixed(2)}x steps`), 1000); },
  morphe_swipe_speed_sensitivity() { swipeDemo(speedSide(), "SPEED", "", false, 100, true); dT(() => label(`Sensitivity ${V("morphe_swipe_speed_sensitivity")}: this swipe reaches ${speedAt(1)}x`), 1000); },
  morphe_swipe_overlay_background_opacity() { stillHud(); },
  morphe_swipe_text_overlay_size() { stillHud(); },
  morphe_swipe_overlay_progress_volume_color() { swipeDemo("right", "VOLUME"); },
  morphe_swipe_overlay_progress_brightness_color() { swipeDemo("left", "BRIGHTNESS"); },
  morphe_swipe_overlay_progress_speed_color() { swipeDemo("right", "SPEED"); },
  morphe_swipe_zone_width() { swipeZones(1400, true); label(`Left and right zones: ${V("morphe_swipe_zone_width")}% of the width each`, false, 1400); },
  morphe_swipe_seek(on) {
    const f = finger(); if (!f) return; const W = $("stage").clientWidth;
    place(f, W * .35, 80); dT(() => place(f, W * .7, 80, 650), 150);
    if (on) { { const t = seekJump(); label(`Swipe sideways in fullscreen: +${t}, release to seek`); showPill(`+${t}  ▸▸`); } } else { label("Swipe sideways: does nothing (stock)", true); dT(() => nothing7(800), 300); }
    hideF(f, 1100);
  },
  morphe_disable_shorts_double_tap_to_like(disabled) {
    const W = $("stage").clientWidth;
    tapAt(W * .45, 170); dT(() => tapAt(W * .45, 170), 180);
    const h = $("heart");
    // the like itself shows where it lands: the Like button turns on (filled, popping), then the next round
    // starts unliked ("the like button doesn't get triggered"); 12K stays 12K, as YouTube rounds
    const lb = document.querySelector('#stage [data-k="morphe_hide_shorts_like_button"]'), lbtn = lb && lb.querySelector(".pbtn");
    const unlike = () => { if (lbtn) lbtn.classList.remove("liked7"); };
    if (!disabled && h) {
      dT(() => { h.style.transform = "translate(-50%,-50%) scale(1)"; }, 260); dT(() => { h.style.transform = "translate(-50%,-50%) scale(0)"; }, 900);
      dT(() => { if (lbtn) lbtn.classList.add("liked7"); }, 300);
      dT(unlike, 1380); onDemoStop(unlike); label("Double-tap: likes the Short (stock)");
    }
    else { label("Double-tap: does nothing, no accidental likes", true); dT(() => nothing7(800), 300); }
  },
  morphe_disable_like_subscribe_glow(disabled) {
    // YouTube's glow, from descriptions of the real thing rather than a guess: "a quick zip
    // of red/orange/yellow around the Subscribe button" that "lasts just a second or two" (Tubefilter, Sep
    // 2023; 9to5Google: "a splash of color ... for a couple of seconds"). Morphe removes it as the element
    // "animated_button_border". So: a warm arc, yellow at its head through orange to red at its tail, runs
    // once around each button's border, fading in and out at the ends. It takes as long as the message
    // pill's flash (900 ms), so cause and glow read as one event. Drawn on the button's own edge: an outer
    // glow is cut off by the scrolling action bar.
    const parts = [...document.querySelectorAll("#stage .likechip, #stage .mtile[data-glow], #stage .subbtn")];
    showPill("\u201CLike and subscribe!\u201D", 1300);
    if (!parts.length || disabled) { label("Creator says \"hit like\": no glow", true); return; }
    const N = 60, arc = a => `conic-gradient(from ${a}deg, rgba(255,0,51,0) 0deg, #ff0033 70deg, #ff7a00 125deg, #ffd21f 165deg, rgba(255,210,31,0) 180deg, rgba(255,0,51,0) 360deg)`;
    const frames = Array.from({ length: N + 1 }, (_, i) => ({ background: arc(-90 + 360 * i / N), opacity: i < 6 ? i / 6 : i > N - 8 ? (N - i) / 8 : 1 }));
    parts.forEach(e => {
      const keep = e.style.position; e.style.position = "relative";
      const g = document.createElement("i");
      g.style.cssText = "position:absolute;inset:0;border-radius:inherit;pointer-events:none;padding:2px;-webkit-mask:linear-gradient(#000 0 0) content-box exclude,linear-gradient(#000 0 0);mask:linear-gradient(#000 0 0) content-box exclude,linear-gradient(#000 0 0);opacity:0";
      e.appendChild(g);
      const a = g.animate(frames, { duration: 900, easing: "linear" });
      const end = () => { g.remove(); e.style.position = keep; };
      a.onfinish = end; onDemoStop(end);
    });
    label("Creator says \"hit like\": the buttons glow (stock)");
  },
  morphe_stable_caption_blocks(on) {
    const line = $("capLine"); if (!line) return;
    const words = "the pancake needs to rest for one minute".split(" ");
    if (on) { line.textContent = words.join(" "); line.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 250 }); label("Stable blocks: whole sentence at once"); }
    else { let i = 0; line.textContent = ""; const t = dEvery(() => { if (!document.body.contains(line) || i >= words.length) { clearInterval(t); return; } line.textContent += (i ? " " : "") + words[i++]; }, 120); label("Word by word: text shifts as spoken (stock)"); }
  },
  morphe_niconico_comments(on) { label(on ? "Comments fly across the video" : "Flying comments are off", !on); },
};
const argb = (v, fallback) => { const m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(String(v || "")); if (!m) return fallback; const a = m[1] ? parseInt(m[1], 16) / 255 : 1; const n = parseInt(m[2], 16); return `rgba(${n >> 16},${(n >> 8) & 255},${n & 255},${a.toFixed(2)})`; };
function swipeZones(ms = 900, labels = false) {
  const st = $("stage").firstElementChild; if (!st) return;
  // a timed preview (ms) fades in and out completely (the loop flashed on and off, and the
  // fade out was cut short by the next play); a zone still fading out finishes its fade under the new one
  st.querySelectorAll(".zones").forEach(z => { if (!ms) { z.remove(); return; } zoneOut(z); });
  const zw = slid("morphe_swipe_zone_width");
  const th = slid("morphe_swipe_speed_zone_height");
  const act = side => V("morphe_swipe_" + side + "_zone");
  const name = side => { const v = act(side); return !v || v === "OFF" ? "Off" : entryLabel("morphe_swipe_" + side + "_zone", v); };
  const top = act("top") && act("top") !== "OFF";
  const lab = side => labels ? `<b>${side[0].toUpperCase() + side.slice(1)}<small>${esc(name(side))}</small></b>` : "";
  const z = document.createElement("div"); z.className = "zones" + (labels ? " lab" : "");
  z.innerHTML = `<i class="${act("left") === "OFF" ? "zoff" : ""}" style="left:0;width:${zw}%">${lab("left")}</i><i class="${act("right") === "OFF" ? "zoff" : ""}" style="right:0;width:${zw}%">${lab("right")}</i>${top || labels ? `<i class="${top ? "" : "zoff"}" style="left:0;right:0;top:0;bottom:auto;height:${th}%">${lab("top")}</i>` : ""}`;
  if (ms) z.classList.add("out"); // starts clear, then fades in
  st.appendChild(z);
  if (ms) { void z.offsetWidth; z.classList.remove("out"); }
  // a live change (dragging a zone slider) slides the zones from their last size instead of snapping
  const prev = swipeZones.last; swipeZones.last = { zw, th };
  if (!ms && prev && (prev.zw !== zw || prev.th !== th)) {
    const [l, r, t] = z.querySelectorAll(":scope > i");
    const set = (w, h) => { if (l) l.style.width = w + "%"; if (r) r.style.width = w + "%"; if (t) t.style.height = h + "%"; }; // the top zone spans the full width (SwipeZonesController.getTop)
    set(prev.zw, prev.th); void z.offsetWidth; z.classList.add("slide"); set(zw, th);
  }
  if (ms) dT(() => zoneOut(z), ms);
}
const ZONE_FADE_MS = 600; // the same as .zones' opacity transition in preview.css
// fades a zone layer out and takes it away once the fade is over; a plain timer, not the demo clock, so
// a demo starting again never cancels the removal and leaves a half faded layer behind
function zoneOut(z) { if (z._out) return; z._out = true; z.classList.add("out"); motion.transition(z, "opacity", ZONE_FADE_MS).then(() => z.remove()); } // gone once faded out (motion.js)
// The zone preview's flash (faster, and dimming, never fading out completely): the zones
// stay on the player and brighten twice a loop, ZONE_PULSE ms each, dimming to .zones.dim between
const ZONE_PULSE = 380;
function zonePulse() {
  const st = $("stage").firstElementChild; if (!st) return;
  let z = st.querySelector(".zones.pulse");
  if (!z) { swipeZones(0, true); z = st.querySelector(".zones"); if (!z) return; z.classList.add("pulse", "dim"); void z.offsetWidth; }
  const on = () => z.classList.remove("dim"), off = () => z.classList.add("dim");
  on(); dT(off, ZONE_PULSE); dT(on, ZONE_PULSE * 2); dT(off, ZONE_PULSE * 3);
}
// still: the overlay stays up, half full and without a finger, so a slider for its look (opacity,
// text size) can be dragged while watching it change
// hold: how long the overlay stays after the finger lifts (the "Swipe overlay timeout" demo passes the
// setting; the other demos keep it short so they fit their loop)
function swipeDemo(side, action, prefix = "", still = false, hold = 100, real = false) {
  const st = $("stage"), f = finger(), hud = $("hud"); if (!f || !hud) return;
  const zw = slid("morphe_swipe_zone_width") / 100;
  const W = st.clientWidth, H = st.firstElementChild.clientHeight, x = side === "top" ? W * .5 : side === "left" ? W * zw / 2 : W * (1 - zw / 2);
  if (!still) {
    swipeZones();
    if (side === "top") { place(f, W * .35, H * .12); dT(() => place(f, W * .65, H * .12, 800), 120); }
    else { place(f, x, H * .75); dT(() => place(f, x, H * .25, 800), 120); }
  }
  const sideName = side === "top" ? "Top" : side === "left" ? "Left" : "Right";
  if (!action || action === "OFF") { label(`${sideName} swipe: does nothing (off)`, true); hud.style.display = "none"; if (!still) dT(() => nothing7(800), 300); }
  else {
    const ic = action === "VOLUME" ? "vol" : action === "BRIGHTNESS" ? "bright" : "speed";
    const style = state.morphe_swipe_overlay_style || "HORIZONTAL";
    // SwipeControlsOverlayLayout: speed always shows on the horizontal bar (or the ring), never a vertical one
    const circ = style.startsWith("CIRCULAR"), vert = style.startsWith("VERTICAL") && action !== "SPEED", min = style.includes("MINIMAL");
    const bgA = slid("morphe_swipe_overlay_background_opacity") / 100;
    const gl = playerGlass(`rgba(0,0,0,${bgA})`, { part: "swipe_overlay" }), back = gl ? glassCss(gl) : `background:rgba(0,0,0,${bgA});`; // (Glass player controls draws this overlay too)
    const col = argb(V(action === "VOLUME" ? "morphe_swipe_overlay_progress_volume_color" : action === "BRIGHTNESS" ? "morphe_swipe_overlay_progress_brightness_color" : "morphe_swipe_overlay_progress_speed_color"), "#fff");
    const ts = slid("morphe_swipe_text_overlay_size") * .8;
    const txt = `<span class="hv" style="font-size:${ts}px;font-weight:600;color:#fff;font-variant-numeric:tabular-nums;white-space:nowrap">${action === "SPEED" ? "1.00" : "20"}</span>`;
    let inner;
    // The minimal styles are Morphe's own reductions: the ring keeps a larger icon and loses its number,
    // the horizontal and vertical ones keep icon and number and lose the bar.
    if (circ) inner = `<div style="width:64px;height:64px;border-radius:50%;background:conic-gradient(${col} var(--p,0%),rgba(255,255,255,.25) 0);display:grid;place-items:center"><div style="width:52px;height:52px;border-radius:50%;${back}display:grid;place-items:center">${min ? `<span style="display:grid;transform:scale(1.5)">${I(ic)}</span>` : I(ic) + txt}</div></div>`;
    else if (min) inner = `<div style="display:${vert ? "grid" : "flex"};justify-items:center;align-items:center;gap:${vert ? 6 : 8}px;${back}padding:8px ${vert ? 8 : 12}px;border-radius:${vert ? 14 : 18}px">${I(ic)}${txt}</div>`;
    else if (vert) inner = `<div style="display:grid;justify-items:center;gap:6px;${back}padding:8px;border-radius:14px">${I(ic)}<div style="width:6px;height:80px;background:rgba(255,255,255,.25);border-radius:3px;position:relative"><div style="position:absolute;bottom:0;left:0;right:0;height:var(--p,0%);background:${col};border-radius:3px"></div></div>${txt}</div>`;
    else inner = `<div style="display:flex;align-items:center;gap:8px;${back}padding:8px 12px;border-radius:18px">${I(ic)}<div style="width:110px;height:5px;background:rgba(255,255,255,.25);border-radius:3px;position:relative"><div style="position:absolute;left:0;top:0;bottom:0;width:var(--p,0%);background:${col};border-radius:3px"></div></div>${txt}</div>`;
    hud.innerHTML = inner; hud.style.display = "block";
    // where Morphe lays each bar out: the vertical one by what it shows (brightness at the right edge, volume at the
    // left), the horizontal one 20 dp from the top unless the style is "minimal - center", the ring in the middle
    if (vert) { const r = action === "BRIGHTNESS"; hud.style.left = r ? "auto" : "14px"; hud.style.right = r ? "14px" : "auto"; hud.style.top = "50%"; hud.style.transform = "translateY(-50%)"; }
    else if (!circ && style !== "HORIZONTAL_MINIMAL_CENTER") { hud.style.left = "50%"; hud.style.right = "auto"; hud.style.top = "12px"; hud.style.transform = "translateX(-50%)"; }
    else { hud.style.left = "50%"; hud.style.right = "auto"; hud.style.top = "50%"; hud.style.transform = "translate(-50%,-50%)"; }
    // the bar follows the finger frame by frame: it reads where the finger actually is on its way,
    // so the fill and the number move exactly with it instead of stepping on a timer of their own
    const hv = hud.querySelector(".hv"), a0 = side === "top" ? W * .35 : H * .75, a1 = side === "top" ? W * .65 : H * .25;
    const show = fr0 => {
      // the threshold: the first stretch of the swipe changes nothing
      const dead = swipeDead(), fr = Math.max(0, (fr0 - dead) / (1 - dead));
      const [frac, txt] = action === "VOLUME" ? volAt(fr) : action === "BRIGHTNESS" ? brightAt(fr) : real ? [speedFill(fr), speedAt(fr)] : speedToMax(fr);
      hud.style.setProperty("--p", (frac * 100).toFixed(2) + "%");
      if (hv) hv.textContent = txt;
    };
    if (still) { show(.6); hud.style.transition = "none"; hud.style.opacity = "1"; return; }
    show(0);
    hud.style.transition = "opacity 160ms var(--ease)"; hud.style.opacity = "0"; requestAnimationFrame(() => { hud.style.opacity = "1"; });
    const t0 = performance.now();
    const t = dEvery(() => {
      const cur = parseFloat(getComputedStyle(f)[side === "top" ? "left" : "top"]);
      show(Math.max(0, Math.min(1, (cur - a0) / (a1 - a0))));
      if (performance.now() - t0 > 1000) clearInterval(t);
    }, 16);
    label(`${prefix}${sideName} swipe: ${entryLabel("morphe_swipe_" + side + "_zone", action) || action.toLowerCase()}`);
    dT(() => { hud.style.opacity = "0"; }, 1050 + hold);
    dT(() => { hud.style.display = "none"; hud.style.opacity = ""; }, 1220 + hold);
  }
  hideF(f, 1050);
}
// the speed a swipe reaches: it moves in "Speed step" steps, and a higher "Speed swipe sensitivity"
// needs more swiping per step, so the same swipe covers fewer steps (as in Morphe)
const SPEED_STEPS = { STEP_005: .05, STEP_010: .1, STEP_025: .25 };
// Morphe moves one step per "Speed swipe sensitivity" dp of finger travel (ScrollDistanceHelper); the demo's
// swipe covers half the fullscreen player's height, about 205 dp on the phone (411 dp wide)
const SPEED_SWIPE_DP = 205;
function speedNum(fr) {
  const step = SPEED_STEPS[V("morphe_swipe_speed_step")] || .05, sens = slid("morphe_swipe_speed_sensitivity");
  const n = Math.floor(fr * SPEED_SWIPE_DP / sens + 1e-6); // ticks this swipe covers
  return Math.min(8, 1 + n * step);
}
// written as Morphe writes it on the bar (formatSpeedStringX(speed, 2, false)): two decimals and no "x", so the
// number keeps its width and the pill does not jump sideways on every step (the Speed animation was broken)
const speedAt = fr => speedNum(fr).toFixed(2);
// the speed bar as Morphe fills it (SwipeControlsOverlayLayout.showSpeedFeedbackView): where the speed sits between
// 0.25x and 8x, so a less sensitive swipe fills less of it (Speed swipe sensitivity changed nothing in
// the animation; the bar went from a fifth to nine tenths whatever the speed)
const speedFill = fr => Math.max(0, Math.min(1, (speedNum(fr) - .25) / (8 - .25)));
// Every other swipe story (a zone set to Speed, the colours, the shared settings) swipes on up to 8x, so the bar fills
// to its end like the volume and brightness ones ("the animation must reach 8x...to reach the bar, like
// on the others"); still in "Speed step" steps. Only Speed step and Speed swipe sensitivity keep Morphe's distance
// per step (swipeDemo real), since how far the swipe gets is what they show.
function speedToMax(fr) {
  const step = SPEED_STEPS[V("morphe_swipe_speed_step")] || .05, v = Math.min(8, 1 + Math.floor(fr * 7 / step + 1e-6) * step);
  return [Math.max(0, Math.min(1, (v - .25) / (8 - .25))), v.toFixed(2)];
}
// Volume and brightness follow their settings the same way: "Volume steps" splits the bar into that
// many steps, a higher volume or brightness sensitivity needs more swiping per step, and "Swipe magnitude
// threshold" is a dead stretch at the start of every swipe. Each returns [bar fill 0-1, shown value].
const VOL_STEPS = { STEPS_5: 5, STEPS_10: 10, STEPS_15: 15, STEPS_20: 20, STEPS_30: 30, STEPS_50: 50 };
const volSteps = () => VOL_STEPS[V("morphe_swipe_volume_steps")] || DEVICE_VOLUME_LEVELS; // device default: the phone's own levels (stories/version.js)
function volAt(fr) {
  const steps = volSteps(), dist = slid("morphe_swipe_volume_distance"), start = Math.round(steps * .2);
  const n = Math.min(steps, start + Math.floor(fr * (steps - start) * (10 / dist) + 1e-6)); return [n / steps, VE("morphe_volume_boost") ? Math.round(n / steps * 100) + "%" : String(n)]; // Morphe shows the step alone ("4"), or a percentage once Volume boost allows more than 100
}
// a story's swipe, part 0 to 1 of the way: half the level's range, or as far as a long Swipe volume distance needs for one step
const volSwipe = part => volAt(part * Math.max(.5, slid("morphe_swipe_volume_distance") / 10 / (volSteps() - Math.round(volSteps() * .2))));
function brightAt(fr) { const sens = slid("morphe_swipe_brightness_sensitivity"), p = Math.min(100, Math.round(20 + 80 * fr / sens)); return [p / 100, p + (String(V("morphe_swipe_overlay_style")).startsWith("VERTICAL") ? "" : "%")]; } // the vertical bar has no room for the sign (as in Morphe)
const swipeDead = () => Math.max(0, Math.min(.6, (Number(V("morphe_swipe_threshold")) || 0) / 300));
// "Seek swipe sensitivity" (100 by default) scales how far a sideways swipe seeks
const seekJump = () => { const s = Math.max(0, Math.round(90 * slid("morphe_swipe_seek_sensitivity") / 100)); return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`; };
const speedSide = () => ["left", "right", "top"].find(x => V("morphe_swipe_" + x + "_zone") === "SPEED") || "right";
// the overlay's look, held still on the first zone that has a gesture; dragging its slider redraws it live
function stillHud() {
  const side = ["left", "right", "top"].find(x => { const v = V("morphe_swipe_" + x + "_zone"); return v && v !== "OFF"; }) || "left";
  const v = V("morphe_swipe_" + side + "_zone");
  swipeDemo(side, v && v !== "OFF" ? v : "BRIGHTNESS", "", true);
}
// redrawn on every step of a slider or keystroke in a number box, so the preview follows the value live
const LIVE_HUD = {
  morphe_swipe_overlay_background_opacity: stillHud, morphe_swipe_text_overlay_size: stillHud,
  morphe_swipe_zone_width: () => swipeZones(0, true), morphe_swipe_speed_zone_height: () => swipeZones(0, true),
  // a progress colour while it is picked: the overlay stays up, half full, in that colour (colorLive, press.js)
  morphe_swipe_overlay_progress_volume_color: () => swipeDemo("right", "VOLUME", "", true),
  morphe_swipe_overlay_progress_brightness_color: () => swipeDemo("left", "BRIGHTNESS", "", true),
  morphe_swipe_overlay_progress_speed_color: () => swipeDemo("right", "SPEED", "", true),
};
function startDemo(k) {
  stopDemo();
  const fn = DEMOS[k]; if (!fn) return;
  setDemoStep(0);
  // the clock drops these as soon as another demo starts, so a stale loop can't stop the new one
  const run = () => {
    if (selected !== k) return stopDemo();
    setDemoOnGhost(DEMO_TRANSIENT.has(k) && (ghosts.has(k) || fading.has(k)));
    // previewed while hidden: play the story of the element being there (a hide key's "shown" value is false)
    if (!hintOk(k, V(k))) return stopDemo(); // a value without a story: shown plainly (core.js)
    try { fn(demoOnGhost ? !isHideKey(k) : V(k)); } catch (err) { hintFailed(k, err); return stopDemo(); }
    setDemoStep(demoStep + 1);
  };
  // at once, in this same turn (the finger came late and flickered); while a hidden part is
  // still folding away the preview is about to be redrawn, and the redraw starts the demo (stageHold)
  if (!stageHold) run();
  clock.every("demo", LOOP_MS, run);
}
const isAnimated = k => { const a = A[k]; return !!a && (a.kind === "gesture" || a.kind === "behaviour" || a.kind === "scenario" || !!DEMOS[k]); };
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { DEMOS, LIVE_HUD, isAnimated, startDemo, swipeZones, volAt, volSteps, volSwipe, zonePulse };
expose({
  DEMOS: () => DEMOS,
  LIVE_HUD: () => LIVE_HUD,
  SPEED_STEPS: () => SPEED_STEPS,
  SPEED_SWIPE_DP: () => SPEED_SWIPE_DP,
  VOL_STEPS: () => VOL_STEPS,
  ZONE_FADE_MS: () => ZONE_FADE_MS,
  ZONE_PULSE: () => ZONE_PULSE,
  argb: () => argb,
  brightAt: () => brightAt,
  isAnimated: () => isAnimated,
  seekJump: () => seekJump,
  speedAt: () => speedAt,
  speedFill: () => speedFill,
  speedNum: () => speedNum,
  speedSide: () => speedSide,
  speedToMax: () => speedToMax,
  startDemo: () => startDemo,
  stillHud: () => stillHud,
  swipeDead: () => swipeDead,
  swipeDemo: () => swipeDemo,
  swipeZones: () => swipeZones,
  volAt: () => volAt,
  volSteps: () => volSteps,
  volSwipe: () => volSwipe,
  zoneOut: () => zoneOut,
  zonePulse: () => zonePulse,
});
