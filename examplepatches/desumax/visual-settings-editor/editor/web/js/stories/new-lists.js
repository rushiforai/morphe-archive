"use strict";
// Stories: the lists Morphe 2.9 made of older switches (core.js MERGED).
import "./playback-more.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, V } from "../core.js";
import { PARTS } from "../parts.js";
import { AMB_ART } from "../scenes/ambient.js";
import { SCN_HOLD, SCN, scen, pairPill, part7, device, scStretch, at, KEEP, tapF } from "./kit.js";
import { turnTo } from "./fullscreen.js";
import { scLive, LIVE_GLIDE_MS, LIVE_GLIDE_EASE, liveGlide } from "./section-order.js";
import { pageRows, sheet7 } from "../demos/more.js";
import { ico7, top7, row7, tgt7, fingerOn, markGone, pb7 } from "./kit-more.js";
import { ambPage } from "./screens-series.js";
import { watch7 } from "./playback.js";

// Status bar (HideStatusBarPatch.HideStatusBarMode): Always hides it everywhere, In tabletop mode only while a half folded
// phone shows a video. Each choice plays the story of the switch it was.
scen("look", "hide_status_bar_mode", (box, v, other) => SCN["morphe_hide_status_bar" + ([v, other].includes("TABLETOP") ? "_tabletop" : "")](box, v !== "NEVER"));
SCN_HOLD.morphe_hide_status_bar_mode = 4400;

// Subscribed channels bar (LayoutComponentsFilter): the row of channels at the top of Subscriptions, whole or without names
scen("feed", "subscribed_channels_bar", (box, v, other) => {
  const names = [v, other].includes("HIDE_NAMES"), own = (html, is) => (is ? tgt7(html) : html);
  box.innerHTML = device("port", pageRows(top7("Subscriptions", ["search"])
    + own(`<div style="display:flex;gap:5px">${["Fjord", "Pocket", "Tapes", "Nico"].map((n, i) => `<div style="display:grid;justify-items:center;gap:1px"><span style="width:13px;height:13px;border-radius:50%;background:${AV[i]}"></span>${own(`<span style="font-size:5px">${n}</span>`, names)}</div>`).join("")}</div>`, !names)
    + row7(3, "Building a tiny cabin") + row7(5, "Why ice is slippery")));
  markGone(box.querySelectorAll(".tgt7"), v !== "SHOW");
  return "";
});

// Disable Ambient mode (AmbientModePatch): Always turns the glow around the player off on the video page too, In
// fullscreen only the light in the bars beside a fullscreen video
SCN_HOLD.morphe_disable_ambient_mode_where = 3800;
scen("ambient", "disable_ambient_mode_where", (box, v) => {
  box.innerHTML = device("port", ambPage(false));
  const dev = box.querySelector(".dev"), fade = "linear-gradient(90deg,rgba(0,0,0,.35),#000 10%,#000 90%,rgba(0,0,0,.35))";
  at(700, () => { if (v === "ALWAYS") dev.querySelector(".amg7").style.opacity = 0; });
  at(1900, () => turnTo(dev, "land", `<div style="position:absolute;inset:0;background:#000"></div>`
    + (v === "NEVER" ? `<div class="am7" style="position:absolute;inset:0;background:linear-gradient(180deg,#ff8a3d 0%,#e2456f 45%,#3b2a7a 100%);filter:blur(2px) saturate(1.3);opacity:.8;-webkit-mask-image:${fade};mask-image:${fade}"></div>` : "")
    + `<div class="fsv7" style="position:absolute;top:0;bottom:0;left:10%;right:10%;background:${AMB_ART}"></div>`));
  return "";
});

// HDR video (DisableVideoCodecsPatch): Disable has YouTube told that the screen shows no HDR, so the quality menu offers none
// and the video plays without it; Force has it told that the phone does, on a phone YouTube offers none
SCN_HOLD.morphe_hdr_video = 2800;
scen("playback", "hdr_video", (box, v, other) => {
  const force = [v, other].includes("FORCE"), hdr = force ? v === "FORCE" : v !== "DISABLE";
  box.innerHTML = device("port", watch7(`<span class="hdg7" style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8, undefined, true)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  dev.querySelector(".plv7").style.filter = hdr ? "brightness(1.18) saturate(1.45) contrast(1.06)" : "saturate(.8)";
  at(800, () => fingerOn(dev, f, dev.querySelector(".hdg7").lastElementChild));
  at(1100, () => tapF(f));
  at(1250, () => { f.classList.remove("show"); sheet7(dev, `<b>Quality</b>` + ["2160p60", "1440p60", "1080p60", "720p60"].map(q => `<div>${q}${hdr ? ` <b class="new7" style="color:#ffd54a">HDR</b>` : ""}</div>`).join("")); });
  return pairPill(force ? "A phone YouTube offers no HDR on" : "A phone YouTube offers HDR on"); // (both choices have one: the phones keep one size)
});

// Previous and Next buttons of the media notification (NotificationMediaPatch.PrevNextButtons): they change the video, move
// within it by the lengths set below, or are gone
// (at: seconds into a video of 100 s, so a length is seen as a stretch of the bar)
function mediaNote7(v, back, fwd, at = 30) {
  const seek = v === "SEEK", b = (n, t) => `<span class="${n}8" style="display:grid;justify-items:center;gap:1px;font-size:5px;min-width:16px">${ico7(n, 11)}${t ? `<span>${t}</span>` : ""}</span>`;
  return device("port", `<div style="position:absolute;inset:0;background:#1b1b1b"></div><div style="position:absolute;left:4px;right:4px;top:10px;padding:5px;border-radius:7px;background:#2a2a2a;font-size:6.5px;display:grid;gap:5px">
    <div style="display:flex;gap:4px;align-items:center"><span class="nar7" style="width:15px;height:15px;border-radius:3px;background:${ART[3]};flex:none"></span><b class="nti7">Building a tiny cabin</b></div>
    ${part7(PARTS.notification.seekbar, `<div style="position:relative;height:2px;border-radius:1px;background:#555"><i class="nsk7" style="display:block;width:${at}%;height:2px;border-radius:1px;background:#fff;transition:width ${300 * scStretch}ms var(--ease)"></i></div>`, true)}
    <div style="display:flex;justify-content:center;gap:9px;align-items:start">${v === "HIDE" ? "" : b("prev", seek && `−${back} s`)}${b("pause")}${v === "HIDE" ? "" : b("next", seek && `+${fwd} s`)}</div></div>`);
}
const [REWIND7, FORWARD7] = ["rewind", "fast_forward"].map(d => `morphe_seek_notification_media_${d}_length`);
SCN_HOLD.morphe_notification_media_prev_next = 3200;
scen("miniplayer", "notification_media_prev_next", (box, v) => {
  const seek = v === "SEEK";
  box.innerHTML = mediaNote7(v, V(REWIND7), V(FORWARD7));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), q = s => dev.querySelector(s), next = q(".next8");
  if (!next) return "";
  at(900, () => fingerOn(dev, f, next.firstElementChild));
  at(1250, () => tapF(f));
  at(1400, () => {
    f.classList.remove("show");
    if (seek) { q(".nsk7").style.width = Math.min(100, 30 + Number(V(FORWARD7))) + "%"; return; }
    q(".nsk7").style.width = "2%"; q(".nar7").style.background = ART[4];
    const t = q(".nti7"); t.textContent = "Night train to Bodø"; t.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 250 * scStretch });
  });
  return "";
});
// Rewind length, Fast forward length: the seconds on that button, and how far a press on it moves the bar. While the wheel turns
// the bar stands where the press would take it
for (const [key, dir] of [[REWIND7, -1], [FORWARD7, 1]]) {
  SCN_HOLD[key] = 2900;
  scen("miniplayer", key.slice(7), (box, v) => {
    const n = Math.max(0, Number(v) || 0), from = dir > 0 ? 20 : 80, to = Math.max(0, Math.min(100, from + dir * n)), g = liveGlide(key, to);
    box.innerHTML = mediaNote7("SEEK", dir < 0 ? n : V(REWIND7), dir > 0 ? n : V(FORWARD7), scLive ? to : from);
    const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), bar = dev.querySelector(".nsk7");
    // (the stretch the press skips)
    bar.insertAdjacentHTML("afterend", `<i class="nsp7" style="position:absolute;top:0;height:2px;left:${Math.min(from, to)}%;width:${Math.abs(to - from)}%;background:#3ea6ff;opacity:${scLive ? 1 : 0}"></i>`);
    if (scLive) { if (g) bar.animate([{ width: g[0] + "%" }, { width: to + "%" }], { duration: LIVE_GLIDE_MS, easing: LIVE_GLIDE_EASE }); return ""; }
    at(0, KEEP);
    at(900, () => fingerOn(dev, f, dev.querySelector(dir > 0 ? ".next8" : ".prev8").firstElementChild));
    at(1250, () => tapF(f));
    at(1400, () => { f.classList.remove("show"); bar.style.width = to + "%"; const s = dev.querySelector(".nsp7"); s.style.opacity = 1; s.animate([{ opacity: 0 }, { opacity: 1 }], 300 * scStretch); });
    return "";
  });
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ mediaNote7: () => mediaNote7, REWIND7: () => REWIND7, FORWARD7: () => FORWARD7 },
  { mediaNote7: v => (mediaNote7 = v) });
