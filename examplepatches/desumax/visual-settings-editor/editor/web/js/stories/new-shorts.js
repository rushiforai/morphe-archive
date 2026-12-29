"use strict";
// Stories: Shorts, comments and app look settings of Morphe 2.7 to 2.9.
import "./new-feed.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { P, ART, PREF, slid, V } from "../core.js";
import { PARTS } from "../parts.js";
import { SCN_HOLD, scen, device, scSide, scStretch, at, KEEP, fingerTo, tapF } from "./kit.js";
import { scLive, LIVE_GLIDE_MS, LIVE_GLIDE_EASE, liveGlide } from "./section-order.js";
import { sheet7 } from "../demos/more.js";
import { ico7, item7, tgt7, swipeShort7, shortsNav7, sv7, short7, sheetRows, hidePage } from "./kit-more.js";
import { pickedFiles } from "../list-render.js";

// Show Copy link in the Shorts menu (CopyVideoLinkButton.addFlyoutButton): an item among Morphe's at the top of a Short's menu
hidePage("shorts", "shorts_copy_link_flyout_button", "A Short's menu", () => short7(5) + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.45);z-index:3"></div><div style="position:absolute;left:0;right:0;bottom:0;z-index:4;background:#212121;border-radius:7px 7px 0 0;padding:3px 6px 5px;font-size:6px;display:grid">
  <i style="width:14px;height:2px;border-radius:1px;background:#555;justify-self:center;margin-bottom:2px"></i>${item7("speed", "Playback speed · 1x")}${item7("loop", "Autoplay Shorts · Off")}${tgt7(item7("copy", "Copy link"))}${item7("dl", "Download")}
  <i style="height:1px;background:#3a3a3a;margin:2px 0"></i>${item7("cc", "Captions")}${item7("music", "Audio track")}${item7("flag", "Report")}</div>`, { raw: true, invert: true });

// Shorts liked heart (ShortsCustomLikePatch, ShortsLikePhotoSettings): the picked photo, cut to a heart, takes the place of the red
// heart: the liked one of the action column (112 % of its size by default; its box is the heart itself, the icon has room around
// it: .93) and the big one of a double tap. o: the part a setting changes, the rest as its settings have it. (Until Morphe
// 2.9.0-dev.3 one row opened a studio: its key keeps the story)
const LIKE_FILE = "morphe_shorts_like_photo_file"; // (the photo picked here, for this visit; on the phone Morphe keeps it)
function likePhoto7(box, o = {}) {
  const set = (k, d) => PREF["morphe_shorts_like_photo_" + k] ? V("morphe_shorts_like_photo_" + k) : d;
  const { photo, big, heart, rim, size } = { photo: true, big: set("big_heart", true), heart: set("heart_shape", true), rim: set("rim", false), size: Number(set("size", 112)) || 112, ...o };
  const id = "nsh7" + (scSide ? scSide.i : 0), at0 = "translate(-.091 -.079) scale(.0492)";
  const draw = (s, own, cls = "") => {
    if (!own) return `<svg class="${cls}" viewBox="0 0 24 24" style="width:${s}px;height:${s}px;display:block;fill:#ff0033"><path d="${P.heart}"/></svg>`;
    const w = s * .93 * size / 112;
    // (the rim is 3.2 % of the photo's size, white, around the heart only: ShortsLikePhotoSettings)
    return `<span class="${cls}" style="display:block;position:relative;width:${w}px;height:${w}px;margin:${(s - w) / 2}px"><i style="position:absolute;inset:0;background:${pickedFiles[LIKE_FILE] ? `url('${pickedFiles[LIKE_FILE]}') center` : ART[3]};background-size:cover;${heart ? `clip-path:url(#${id})` : ""}"></i>${heart && rim ? `<svg viewBox="0 0 1 1" style="position:absolute;inset:0;width:100%;height:100%;overflow:visible"><path transform="${at0}" d="${P.heart}" fill="none" stroke="#fff" stroke-width="${s < 20 ? 1.6 : 1}"/></svg>` : ""}</span>`;
  };
  box.innerHTML = device("port", `<svg width="0" height="0" style="position:absolute"><clipPath id="${id}" clipPathUnits="objectBoundingBox"><path transform="${at0}" d="${P.heart}"/></clipPath></svg>` + short7(5));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const like = () => {
    dev.insertAdjacentHTML("beforeend", `<div class="nsb7" data-part="" style="position:absolute;left:42%;top:40%;translate:-50% -50%;z-index:4">${draw(38, photo && big)}</div>`);
    const i = dev.querySelector(`.sca7 [data-part~="morphe_${PARTS.short.like}"] i`); if (i) { i.innerHTML = draw(10, photo); i.style.overflow = "visible"; }
  };
  if (scLive) { like(); return ""; } // (the slider moves: the liked hearts stand at the size it has)
  at(0, KEEP);
  at(500, () => fingerTo(f, W * .42, H * .5));
  at(850, () => tapF(f)); at(1050, () => tapF(f));
  at(1150, () => {
    f.classList.remove("show"); like();
    dev.querySelector(".nsb7").animate([{ scale: .3, opacity: 0 }, { scale: 1.12, opacity: 1, offset: .6 }, { scale: 1, opacity: 1 }], { duration: 380 * scStretch, easing: "ease-out" });
  });
  at(2650, () => dev.querySelector(".nsb7").animate([{ opacity: 1, scale: 1 }, { opacity: 0, scale: 1.2 }], { duration: 260 * scStretch, fill: "forwards" }));
  return "";
}
for (const [k, opt] of Object.entries({ "": v => ({ photo: v === "PHOTO" }), _enabled: v => ({ photo: !!v }), _big_heart: v => ({ big: !!v }), _heart_shape: v => ({ heart: !!v }), _rim: v => ({ heart: true, rim: !!v }), _size: v => ({ size: Number(v) || 112 }) })) {
  SCN_HOLD["morphe_shorts_like_photo" + k] = 3200;
  scen("shorts", "shorts_like_photo" + k, (box, v) => likePhoto7(box, opt(v)));
}
SCN_HOLD[LIKE_FILE] = 3200;
scen("shorts", "shorts_like_photo_file", box => likePhoto7(box));

// Shorts seekbar (ShortsSeekbarPositionPatch): Height moves the bar from where the app puts it (0 %) up to just below the status
// bar (100 %), Side space pulls its ends in (dp). (Until Morphe 2.9.0-dev.3 one row opened a studio: its key keeps the story)
function shortsBar7(box, key, { pct, side }) {
  const num = (k, d) => PREF[k] ? slid(k) : d, HEIGHT = "morphe_shorts_seekbar_position_percent", SIDE = "morphe_shorts_seekbar_side_margin";
  const from = { pct: key === HEIGHT ? 0 : num(HEIGHT, 0), side: key === SIDE ? 0 : num(SIDE, 0) }, to = { pct: pct ?? from.pct, side: side ?? from.side };
  box.innerHTML = device("port", short7(2));
  const dev = box.querySelector(".dev");
  dev.querySelector(".su7 > i").outerHTML = `<div class="nsk7" style="position:absolute;left:0;right:0;bottom:calc(var(--sb, 18px) - 2px);height:2px;background:rgba(255,255,255,.3)"><i style="position:absolute;left:0;top:0;bottom:0;width:34%;background:#ff0033"></i></div>`;
  const bar = dev.querySelector(".nsk7"), low = bar.offsetTop, top = 9;
  // (48 dp of side space at a phone's 412 dp of width)
  const put = o => { const m = o.side * dev.clientWidth / 412; return { top: low + (top - low) * o.pct / 100 + "px", left: m + "px", right: m + "px", borderRadius: m ? "1px" : "0" }; };
  Object.assign(bar.style, { bottom: "auto", ...put(from) });
  const go = (a, ms, easing) => { bar.animate([a, put(to)], { duration: ms, easing }); Object.assign(bar.style, put(to)); };
  if (key === HEIGHT || key === SIDE) {
    const v = key === HEIGHT ? to.pct : to.side, g = liveGlide(key, v);
    if (scLive) { const a = g ? g[0] : v; go(put(key === HEIGHT ? { ...to, pct: a } : { ...to, side: a }), LIVE_GLIDE_MS, LIVE_GLIDE_EASE); return ""; }
  }
  at(900, () => go(put(from), 600 * scStretch, "cubic-bezier(.4,0,.2,1)"));
  return "";
}
SCN_HOLD.morphe_shorts_seekbar_position = SCN_HOLD.morphe_shorts_seekbar_position_percent = SCN_HOLD.morphe_shorts_seekbar_side_margin = 2600;
scen("shorts", "shorts_seekbar_position", (box, v) => shortsBar7(box, "", v === "MOVED" ? { pct: 45, side: 36 } : {}));
scen("shorts", "shorts_seekbar_position_percent", (box, v) => shortsBar7(box, "morphe_shorts_seekbar_position_percent", { pct: Number(v) || 0 }));
scen("shorts", "shorts_seekbar_side_margin", (box, v) => shortsBar7(box, "morphe_shorts_seekbar_side_margin", { side: Number(v) || 0 }));

// Hold the side of a Short to play faster (ShortsSpeedLockPatch): a hold on the left or right 30 % (220 ms) plays at the speed of
// Tap and hold speed, said in a pill at the top; at the bottom a padlock says to slide down, and a slide of 42 dp before
// letting go keeps the speed for the Shorts after it. Off: the hold is YouTube's own, it opens the Short's menu
SCN_HOLD.morphe_shorts_speed_lock = 5200;
scen("shorts", "shorts_speed_lock", (box, on) => {
  const sp = `${Number(V("morphe_speed_tap_and_hold")) || 2}x`;
  box.innerHTML = device("port", `<div class="pg7" style="position:absolute;inset:0">${sv7(ART[5], 0)}${shortsNav7()}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, bar = () => [...dev.querySelectorAll(".sv7")].pop()?.querySelector(".su7 > i");
  const play = (to, ms) => { const b = bar(); if (!b) return; b.style.transition = `width ${ms * scStretch}ms linear`; b.style.width = to; };
  const pill = t => { dev.querySelector(".spl7")?.remove(); if (t) dev.insertAdjacentHTML("beforeend", `<div class="spl7" data-part="" style="position:absolute;left:50%;top:9%;translate:-50% 0;z-index:4;padding:3px 6px;border-radius:3.5px;background:rgba(31,31,31,.75);font-size:6px;font-weight:600;line-height:1;white-space:nowrap;animation:ghostin .14s">${t}</div>`); };
  const hint = (t, lit) => { dev.querySelector(".shi7")?.remove(); if (t) dev.insertAdjacentHTML("beforeend", `<div class="shi7" data-part="" style="position:absolute;left:42%;bottom:38%;translate:-50% 0;z-index:4;display:flex;gap:1.5px;align-items:center;font-size:5.2px;font-weight:600;line-height:1;white-space:nowrap;text-shadow:0 .5px 2px #000;opacity:${lit ? 1 : .9};scale:${lit ? 1.05 : 1}">${ico7("lock", 6)}${t}</div>`); };
  at(0, KEEP);
  at(100, () => play("44%", 1000));
  at(700, () => { fingerTo(f, W * .87, H * .36); f.classList.add("hold"); });
  if (!on) {
    at(1500, () => { f.classList.remove("hold", "show"); sheet7(dev, sheetRows([["cc", "Captions"], ["close", "Not interested"], ["flag", "Report"]])); });
    return "";
  }
  at(1100, () => { pill(`${sp} speed`); hint(`Slide down to lock ${sp}`); play("88%", 1700); });
  at(2000, () => fingerTo(f, W * .87, H * .52, 400));
  at(2350, () => hint(`Release to lock ${sp}`, true));
  at(2900, () => { f.classList.remove("hold", "show"); hint(); pill(`Locked at ${sp} speed`); });
  at(3500, () => { swipeShort7(dev, ART[2], 400, "", 1); });
  at(3950, () => { const b = bar(); if (b) { b.style.width = "0"; void b.offsetWidth; } play("60%", 1100); });
  at(4700, () => pill());
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ LIKE_FILE: () => LIKE_FILE, likePhoto7: () => likePhoto7, shortsBar7: () => shortsBar7 },
  { likePhoto7: v => (likePhoto7 = v), shortsBar7: v => (shortsBar7 = v) });
