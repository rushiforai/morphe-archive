"use strict";
// Stories: the swipe controls' overlay style settings.
import "./fullscreen.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ART, def } from "../core.js";
import { scen, device, situation, at, fingerTo, miniVideo } from "./kit.js";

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
scen("fullscreen", "swipe_press_to_engage", (box, on) => {
  situation("Fullscreen, right edge");
  box.innerHTML = device("land", miniVideo(6));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => { fingerTo(f, W * .82, H * .8); if (on) f.classList.add("hold"); });
  at(on ? 900 : 300, () => { f.classList.remove("hold"); fingerTo(f, W * .82, H * .2, 800); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">🔊 Volume</div>`); });
  return on ? "Hold first, then swipe: avoids accidental changes" : "Any swipe on the edge changes volume";
});
scen("fullscreen", "volume_boost", (box, on) => {
  situation("Swiping up at full volume");
  box.innerHTML = device("land", `${miniVideo(6)}<div class="vb chg7 toastin" style="top:40%;translate:0 -50%">🔊 100%</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), vb = box.querySelector(".vb"); const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => fingerTo(f, W * .82, H * .7)); at(350, () => fingerTo(f, W * .82, H * .15, 900));
  at(900, () => { vb.textContent = on ? "🔊 Boost 130%" : "🔊 100% (max)"; if (on) vb.style.color = "#ffb74d"; });
  return on ? "Past maximum the volume is boosted" : "Volume stops at maximum";
});
