"use strict";
// Stories: the swipe controls' overlay style settings.
import "./fullscreen.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ART, def } from "../core.js";
import { SCN_HOLD, at, buzz, device, fingerTo, miniVideo, scen, situation } from "./kit.js";
import { volAt, volSteps, volSwipe } from "../demos/gestures.js";

// ------------------------------------------------------------------ swipe controls: overlay style settings feed the swipe demo
def("fullscreen", "style", "swipe_overlay_background_opacity swipe_overlay_progress_volume_color swipe_overlay_progress_brightness_color swipe_overlay_progress_speed_color swipe_text_overlay_size swipe_zone_width");
def("fullscreen", "gesture", "swipe_top_zone");
def("fullscreen", "style", "swipe_zone_preview swipe_speed_zone_height swipe_overlay_timeout swipe_speed_step swipe_speed_sensitivity");
scen("fullscreen", "swipe_change_video", (box, on) => {
  situation("Fullscreen, swipe sideways");
  box.innerHTML = device("land", `<div class="sv" style="position:absolute;inset:0;display:flex;width:200%;transition:transform .45s var(--ease)"><div style="flex:1;background:${ART[6]}"></div><div style="flex:1;background:${ART[2]}"></div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => fingerTo(f, W * .8, H * .5)); at(350, () => fingerTo(f, W * .2, H * .5, 500));
  at(800, () => { if (on) box.querySelector(".sv").style.transform = "translateX(-50%)"; else dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">Nothing happens</div>`); });
  return on ? "Swipe sideways: next video" : "Swipe sideways: nothing (stock)";
});
// SwipeControls PressToSwipeController ("I think is wrong, inspect morphe code"): with press to swipe on,
// a swipe counts only after a long press opens a swipe session (onLongPress -> onEnterSwipeSession, a long-press buzz
// when Enable haptic feedback is on); a plain swipe does nothing. Off (the classic controller): any swipe on the edge
// changes the volume at once. Both phones get the same plain swipe first; On then presses, holds and swipes.
SCN_HOLD.morphe_swipe_press_to_engage = 3400;
scen("fullscreen", "swipe_press_to_engage", (box, on) => {
  box.innerHTML = device("land", miniVideo(6) + `<div class="vl7 toastin" style="top:40%;translate:0 -50%;opacity:0;transition:opacity .2s">🔊 ${volAt(0)[1]}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), vl = dev.querySelector(".vl7"); const W = dev.clientWidth, H = dev.clientHeight;
  const level = (t0, ms) => { for (let i = 0; i <= 5; i++) at(t0 + ms * i / 5, () => { vl.style.opacity = 1; vl.textContent = `🔊 ${volSwipe(i / 5)[1]}`; }); };
  // a plain swipe up the right edge
  at(100, () => fingerTo(f, W * .82, H * .8)); at(250, () => fingerTo(f, W * .82, H * .25, 450));
  if (!on) { level(300, 400); at(1000, () => f.classList.remove("show")); return ""; }
  at(750, () => f.classList.remove("show")); // ignored: nothing changes
  // a press and hold first: the session opens (with the buzz), then the swipe counts
  at(950, () => { fingerTo(f, W * .82, H * .8); f.classList.add("hold"); });
  at(1350, () => buzz(dev, true)); // follows Swipe haptic feedback (kit.js HAPTIC_GATE)
  at(1450, () => fingerTo(f, W * .82, H * .25, 450)); level(1500, 400);
  at(2100, () => f.classList.remove("hold", "show"));
  return "";
});
scen("fullscreen", "volume_boost", (box, on) => {
  situation("Swiping up at full volume");
  // SwipeControlsOverlayLayout.onVolumeChanged: without boost the volume step alone, with it 100% and 25 more per step
  box.innerHTML = device("land", `${miniVideo(6)}<div class="vb chg7 toastin" style="top:40%;translate:0 -50%">🔊 ${on ? "100%" : volSteps()}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), vb = box.querySelector(".vb"); const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => fingerTo(f, W * .82, H * .7)); at(350, () => fingerTo(f, W * .82, H * .15, 900));
  if (on) [125, 150].forEach((p, i) => at(900 + 250 * i, () => { vb.textContent = `🔊 ${p}%`; vb.style.color = "#ffb74d"; }));
  return on ? "Past maximum the volume is boosted" : "Volume stops at maximum";
});
