"use strict";
// Stories: the player's settings of Morphe 2.7 to 2.9.
import "./new-keys.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, V } from "../core.js";
import { SCN_HOLD, scen, pairPill, device, scStretch, at, KEEP, fingerTo, tapF, miniSeek, miniVideo } from "./kit.js";
import { pageRows, cmt7, sheet7 } from "../demos/more.js";
import { ico7, top7, row7, big7, chips7, pageTurn7, nav7, feed7, player7, next7 } from "./kit-more.js";
import { ghTap, holdg7, HG_ACT, hgNow } from "./playback-ghost.js";
import { trPanel7, CAST_TV, fadeOut7 } from "./playback-more.js";

const npCap = (t, st = "") => `<span class="npc7" style="position:absolute;left:50%;bottom:9%;translate:-50% 0;font-size:7px;line-height:1.3;color:#fff;background:rgba(8,8,8,.8);padding:0 4px;border-radius:2px;white-space:nowrap;transition:opacity .2s;${st}">${t}</span>`;

// Captions in the miniplayer (CaptionsInPipPatch.supportsCaptions): the caption line stays on the floating miniplayers;
// off, YouTube hides it once the player is minimized
SCN_HOLD.morphe_captions_in_miniplayer = 3200;
scen("captions", "captions_in_miniplayer", (box, on) => {
  box.innerHTML = device("port", pageRows(top7() + chips7(["All", "Music", "Live", "Gaming"]) + big7(4, "Night train to Bodø") + row7(2, "Roof day!") + row7(1, "First try at a knot")) + nav7()
    + `<div class="npw7" style="position:absolute;inset:0;background:#0f0f0f;transition:opacity .35s,transform .5s var(--ease)">${pageRows(`<div style="height:46px"></div><b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Up next · Roof day!") + next7(4, "Up next · Night train"))}</div>
    <div class="npv7" style="position:absolute;left:0;top:0;width:100%;height:52px;background:${ART[3]};background-size:cover;overflow:hidden;z-index:3;transition:left .5s var(--ease),top .5s var(--ease),width .5s var(--ease),height .5s var(--ease),border-radius .5s">${npCap("Welcome to the cabin", "bottom:7px;font-size:6.5px")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, v = dev.querySelector(".npv7");
  at(0, KEEP);
  at(600, () => fingerTo(f, W * .5, 26));
  at(950, () => {
    fingerTo(f, W * .62, H - 44, 450 * scStretch); const w = dev.querySelector(".npw7"); w.style.opacity = 0; w.style.transform = "translateY(40%)";
    Object.assign(v.style, { left: W - 72 + "px", top: H - 60 + "px", width: "68px", height: "39px", borderRadius: "4px" });
    const c = dev.querySelector(".npc7"); c.style.bottom = "3px"; if (!on) c.style.opacity = 0;
  });
  at(1500, () => f.classList.remove("show"));
  return "";
});

// Hide captions while dragging fullscreen (CaptionsInPipPatch, SLIDING_MAXIMIZED_FULLSCREEN): while a finger drags the
// fullscreen player the captions are gone, and they come back once it is let go
SCN_HOLD.morphe_hide_captions_on_fullscreen_drag = 3900;
scen("captions", "hide_captions_on_fullscreen_drag", (box, on) => {
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:#000"></div><div class="npv7" style="position:absolute;inset:0;background:${ART[3]};background-size:cover;overflow:hidden;transition:transform .5s var(--ease),border-radius .5s">${npCap("Welcome back to the cabin", "font-size:9px")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, v = dev.querySelector(".npv7"), c = dev.querySelector(".npc7");
  at(0, KEEP);
  at(550, () => { fingerTo(f, W * .68, H * .22); f.classList.add("hold"); });
  at(900, () => { fingerTo(f, W * .68, H * .36, 600 * scStretch); v.style.transform = "translateY(7%) scale(.82)"; v.style.borderRadius = "6px"; if (on) c.style.opacity = 0; });
  at(2500, () => { f.classList.remove("hold", "show"); v.style.transform = "none"; v.style.borderRadius = "0"; });
  at(2950, () => { c.style.opacity = 1; });
  return "";
});

// Transcript search (TranscriptSearchPatch, TranscriptSearchSheet, TranscriptSearchBarView, TranscriptSearchSeekbarOverlay):
// a search button in the transcript panel opens a sheet with the lines that hold the typed words; a tap on one goes there,
// and the player gets a pin over the seekbar for every match and a bar to step through them
const NP_LINES = [["0:04", "Today: the roof"], ["2:10", "The roof beams go up"], ["5:32", "Moss for the roof"]], NP_AT = [6, 38, 74];
const npHit = t => t.replace("roof", '<b style="color:#ffe082;background:rgba(255,179,0,.27);border-radius:1px">roof</b>');
const npPin = (x, sel) => `<i style="position:absolute;left:${x}%;bottom:4px;width:${sel ? 5 : 4}px;height:${sel ? 5 : 4}px;margin-left:${sel ? -2.5 : -2}px;border-radius:50% 50% 0 50%;rotate:45deg;background:${sel ? "radial-gradient(#fff 28%,#00e676 32%)" : "#ffc107"}"></i>`;
const npBar = `<span class="npb7" data-part="" style="position:absolute;right:3px;top:4px;display:flex;align-items:center;gap:3px;padding:2px 4px;border-radius:7px;background:rgba(18,18,22,.86);border:.5px solid rgba(255,255,255,.2);animation:ghostin .25s">${ico7("back", 6)}<span style="display:flex;align-items:center;gap:1.5px;font-size:6px;font-weight:700;color:#ffd54f">${ico7("trsearch", 6, "#ffd54f")}2 / 3</span><span style="display:grid;scale:-1 1">${ico7("back", 6)}</span>${ico7("close", 6)}</span>`;
SCN_HOLD.morphe_transcript_search = 6000;
scen("captions", "transcript_search", (box, on) => {
  const btn = on ? `<span class="nps7 new7" data-part="" style="display:grid;place-items:center;width:10px;height:10px">${ico7("trsearch", 9)}</span>` : "";
  box.innerHTML = device("port", trPanel7(false, btn));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  dev.querySelector(".plv7").insertAdjacentHTML("beforeend", miniSeek(6));
  if (!on) return "";
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector(".nps7"), 1020, () => sheet7(dev, `<b style="font-size:7.5px">Search transcript</b><div style="height:13px;border-radius:5px;background:#333;font-size:7px;line-height:13px;padding:0 5px"><span class="npq7"></span><span class="nph7" style="color:#aaa">Search spoken words</span></div><div class="npl7" style="display:grid;gap:2px;height:70px;align-content:start"></div>`));
  "roof".split("").forEach((ch, i) => at(1900 + i * 130, () => { dev.querySelector(".nph7")?.remove(); dev.querySelector(".npq7").textContent += ch; }));
  at(2550, () => { const l = dev.querySelector(".npl7"); l.innerHTML = `<span style="font-size:5.5px;color:#aaa">3 matches</span>` + NP_LINES.map(([s, t], i) => `<div class="${i === 1 ? "npt7" : ""}" style="padding:2px 3px;border-radius:4px"><span style="font:600 5.5px monospace;color:#ccc">${s}</span><div style="font-size:6.5px;line-height:1.25">${npHit(t)}</div></div>`).join(""); l.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 200 * scStretch }); });
  ghTap(dev, f, () => dev.querySelector(".npt7"), 3500, () => {
    dev.querySelectorAll(".sh7,.shs7").forEach(e => fadeOut7(e));
    const s = dev.querySelector(".msk"); dev.querySelector(".mp").style.transition = "width .3s"; dev.querySelector(".mp").style.width = NP_AT[1] + "%";
    s?.insertAdjacentHTML("beforeend", `<span data-part="" style="animation:ghostin .25s">${NP_AT.map((x, i) => npPin(x, i === 1)).join("")}</span>`);
    dev.querySelector(".plv7").insertAdjacentHTML("beforeend", npBar);
  });
  return "";
});

// Disable automatic TV connection (CastingPatch.autoConnectToTv): off, the app opened while a TV plays with the same account
// connects to it by itself and opens the TV's remote; on, it stays as it is
SCN_HOLD.morphe_disable_tv_autoconnect = 3000;
scen("player", "disable_tv_autoconnect", (box, on) => {
  pairPill("YouTube plays on your TV");
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + big7(4, "Night train to Bodø"))) + nav7());
  const dev = box.querySelector(".dev");
  if (on) return "";
  at(0, KEEP);
  const key = (i, st) => `<span style="position:absolute;${st};translate:-50% -50%;display:grid">${ico7(i, 8)}</span>`;
  at(900, () => dev.insertAdjacentHTML("beforeend", `<div class="npr7 new7" data-part="" style="position:absolute;inset:0;z-index:6;background:#0f0f0f;padding:7px 6px;display:grid;grid-auto-rows:max-content;gap:8px;color:#eee;animation:sheetup .4s var(--ease)">
    <div style="display:flex;align-items:center;gap:4px">${ico7("down", 9)}<b style="flex:1;font-size:7px;text-align:center">${CAST_TV}</b>${ico7("cast", 9, "#3ea6ff")}</div>
    <div style="display:flex;gap:5px;align-items:center;background:#212121;border-radius:5px;padding:4px"><span style="width:28px;height:16px;border-radius:2px;background:${ART[1]};background-size:cover;flex:none"></span><span style="min-width:0;font-size:6px;line-height:1.25">First try at a knot</span></div>
    <div style="position:relative;width:64px;height:64px;border-radius:50%;background:#272727;justify-self:center">${key("up", "left:50%;top:14%")}${key("down", "left:50%;top:86%")}<span style="position:absolute;left:14%;top:50%;translate:-50% -50%;rotate:-90deg;display:grid">${ico7("up", 8)}</span><span style="position:absolute;left:86%;top:50%;translate:-50% -50%;rotate:90deg;display:grid">${ico7("up", 8)}</span><span style="position:absolute;inset:19px;border-radius:50%;background:#444;display:grid;place-items:center;font-size:6.5px;font-weight:600">OK</span></div>
    <div style="display:flex;justify-content:space-around">${["back", "home", "mic"].map(i => `<span style="width:17px;height:17px;border-radius:50%;background:#272727;display:grid;place-items:center">${ico7(i, 8)}</span>`).join("")}</div></div>`));
  return "";
});

// Launcher actions (HoldGestureLauncherActionsPreference, LauncherAction): the comma list, in its order, is the launcher's
// places; with none chosen the launcher is not shown
SCN_HOLD.morphe_hold_gesture_launcher_actions = 4000;
scen("seekbar", "hold_gesture_launcher_actions", (box, v) => {
  const acts = String(v || "").split(",").map(s => s.trim()).filter(a => HG_ACT[a]);
  return holdg7(box, { ...hgNow(), launcher: acts.length > 0, acts, slots: acts.length, pick: Math.min(1, Math.max(0, acts.length - 1)), plan: "launcher" });
});

// Disable double-tap seek pill (DisableDoubleTapActionsPatch): the pill with the skipped seconds that rides on the seekbar's
// handle after a double tap is gone; the skip itself and its arrows at the side stay
SCN_HOLD.morphe_disable_double_tap_seek_pill = 2800;
scen("seekbar", "disable_double_tap_seek_pill", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(3)}<div class="npk7" style="position:absolute;right:0;top:0;bottom:0;width:36%;border-radius:50% 0 0 50%/60% 0 0 60%;background:rgba(255,255,255,.16);display:grid;place-content:center;justify-items:center;gap:2px;font-size:7px;opacity:0;transition:opacity .2s"><span style="display:flex">${ico7("play", 9)}${ico7("play", 9)}</span>10 seconds</div>${miniSeek(30)}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, mp = dev.querySelector(".mp");
  if (mp) { mp.style.transition = "width .35s var(--ease)"; mp.insertAdjacentHTML("beforeend", `<i style="position:absolute;right:-4px;top:-2.5px;width:8px;height:8px;border-radius:50%;background:#ff0033"></i><span class="npp7" data-stay style="position:absolute;right:0;bottom:9px;translate:50% 0;padding:2px 6px;border-radius:9px;background:rgba(18,18,18,.85);font-size:9px;line-height:1.2;font-weight:600;color:#fff;white-space:nowrap;opacity:0;transition:opacity .2s">+10s</span>`); }
  const show = (q, o) => { const e = dev.querySelector(q); if (e) e.style.opacity = o; };
  at(0, KEEP);
  at(550, () => fingerTo(f, W * .82, H * .5));
  at(850, () => tapF(f)); at(1050, () => tapF(f));
  at(1150, () => { if (mp) mp.style.width = "40%"; show(".npk7", 1); if (!on) show(".npp7", 1); });
  at(1500, () => f.classList.remove("show"));
  at(2500, () => { show(".npk7", 0); show(".npp7", 0); });
  return "";
});

// Keep playlist panel position (PlaylistPatch.keepPlaylistPanelPosition): a tap on a video in the panel below the player plays
// it; off, the list then scrolls until that video is at the top, on, a video that is in view stays where it was tapped
const NP_LIST = [[1, "Clearing the site"], [2, "Laying the base"], [3, "First walls"], [4, "Roof day!"], [5, "Moving in"], [0, "First snow"], [1, "Wood stove"], [2, "A year later"], [4, "Garden plans"]], NP_ROW = 18;
SCN_HOLD.morphe_keep_playlist_panel_position = 3200;
scen("player", "keep_playlist_panel_position", (box, on) => {
  const row = ([a, t], i) => `<div class="npi7" style="height:${NP_ROW}px;box-sizing:border-box;display:flex;gap:4px;align-items:center;padding:0 2px;border-radius:3px;transition:background .25s;${i ? "" : "background:#3a3a3a"}"><span class="npn7" style="width:6px;font-size:5px;color:#aaa;display:grid;place-items:center;flex:none">${i ? i + 1 : ico7("play", 5)}</span><span style="width:25px;height:14px;border-radius:2px;background:${ART[a]};background-size:cover;flex:none"></span><span style="min-width:0;font-size:6px;line-height:1.2">${t}</span></div>`;
  box.innerHTML = device("port", pageRows(player7(NP_LIST[0][0]) + `<div style="border-radius:5px;background:#1b1b1b;padding:4px 3px 0"><b style="font-size:7px;padding-left:2px">Cabin build</b><div style="height:${NP_ROW * 5}px;margin-top:3px;overflow:hidden"><div class="npo7" style="transition:transform .45s var(--ease)">${NP_LIST.map(row).join("")}</div></div></div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), rows = dev.querySelectorAll(".npi7"), to = 3;
  at(0, KEEP);
  ghTap(dev, f, () => rows[to], 700, () => {
    rows[0].style.background = ""; rows[to].style.background = "#3a3a3a"; rows[0].querySelector(".npn7").textContent = "1"; rows[to].querySelector(".npn7").innerHTML = ico7("play", 5);
    pageTurn7(dev.querySelector(".plv7"), () => { dev.querySelector(".plv7").style.background = ART[NP_LIST[to][0]]; }, "fade");
    if (!on) at(1450, () => { dev.querySelector(".npo7").style.transform = `translateY(-${to * NP_ROW}px)`; });
  });
  return "";
});

// Translate comments (CommentTranslatePatch): a comment in another language gets its translation once it is on screen, below
// the original after an empty line, in brackets, or in its place (Translation style)
const NP_CM = [[1, "¡Qué bonito!", "So pretty!"], [2, "Fint tak!", "Nice roof!"], [4, "Subscribed!"]];
function npComments(box, style) {
  const t = (og, tr) => `<span class="npx7" style="display:block">${style === "TRANSLATED_ONLY" ? tr : `${og}<br><br>(${tr})`}</span>`;
  box.innerHTML = device("port", pageRows(player7(3) + top7("Comments", ["sort", "close"]) + NP_CM.map(([a, og]) => cmt7(a, `<span class="npx7" style="display:block">${og}</span>`)).join("")));
  const dev = box.querySelector(".dev");
  if (!style) return "";
  at(0, KEEP);
  at(900, () => dev.querySelectorAll(".cm7").forEach((c, i) => {
    if (!NP_CM[i][2]) return; // (already in the app language)
    const h0 = c.offsetHeight, body = c.lastElementChild, [, og, tr] = NP_CM[i], d = 380 * scStretch;
    pageTurn7(body, () => { body.innerHTML = t(og, tr); }, "fade");
    c.style.overflow = "hidden"; c.animate([{ height: h0 + "px" }, { height: c.offsetHeight + "px" }], { duration: d, easing: "cubic-bezier(.4, 0, .2, 1)" });
    body.firstElementChild.animate([{ opacity: 0 }, { opacity: 1 }], { duration: d });
  }));
  return "";
}
SCN_HOLD.morphe_comment_translate = SCN_HOLD.morphe_comment_translate_style = 2600;
scen("comments", "comment_translate", (box, on) => npComments(box, on ? V("morphe_comment_translate_style") : ""));
scen("comments", "comment_translate_style", (box, v) => npComments(box, String(v || "ORIGINAL_AND_TRANSLATED")));
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ npCap: () => npCap, NP_LINES: () => NP_LINES, NP_AT: () => NP_AT, npHit: () => npHit, npPin: () => npPin,
  npBar: () => npBar, NP_LIST: () => NP_LIST, NP_ROW: () => NP_ROW, NP_CM: () => NP_CM, npComments: () => npComments },
  { npComments: v => (npComments = v) });
