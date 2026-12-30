"use strict";
// Stories: the Ghost mode tab (GhostPlayPatch and its dialogs).
import "./playback.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, PREF, V, def } from "../core.js";
import { PARTS } from "../parts.js";
import {
  KEEP,
  SCN_HOLD,
  at,
  buzz,
  device,
  fingerTo,
  later,
  miniSeek,
  miniTime,
  miniVideo,
  pairPill,
  part7,
  scStretch,
  scen,
  situation,
  tapF,
} from "./kit.js";
import { DLG7_BOX, midOf, pageRows, sheet7, toast7 } from "../demos/more.js";
import { big7, chips7, fingerOn, ico7, next7, pb7, player7, row7, sb7, search7, top7 } from "./kit-more.js";
import { homeScreen7 } from "./screens.js";
import { ghostIco7 } from "./playback.js";

// ---------- Ghost mode tab (GhostPlayPatch and its dialogs, Morphe 2.5; New tab batch 2c, from Morphe's code).
// A video in Ghost mode sends no watch-time or history stats (shouldBlockStats); on screen that is the player button's
// filled ghost, the top bar toggle drawn full strength (72 % while off), and the video missing from History later.
const ghTop7 = (active, mark = false) => top7("YouTube", ["cast", "ghost", "bell", "search"]).replace(ico7("ghost"), `<span class="gt7${mark ? " new7" : ""}" style="display:grid;opacity:${active ? 1 : .72}">${ghostIco7(active)}</span>`);
const ghWatch7 = (active, title = "Building a tiny cabin") => pageRows(player7(3, `<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:4px;align-items:center"><span class="gb7" style="display:grid">${ghostIco7(active, 9)}</span>${pb7("full", 8)}</span><i style="position:absolute;left:0;bottom:0;height:1.5px;width:12%;background:#f03"></i>`) + `<b style="font-size:7px">${title}</b>` + next7(2, "Up next · Night train") + next7(4, "Up next · Lo-fi beats"));
// a page slides in over the phone (a video opened, History opened)
const ghGo = (dev, html, cls = "gp7") => { dev.insertAdjacentHTML("beforeend", `<div class="${cls}" style="position:absolute;inset:0;background:#0f0f0f;z-index:4;animation:sheetup .3s var(--ease)">${html}</div>`); return dev.querySelector("." + cls); };
const ghTap = (dev, f, el, t, then) => { at(t, () => { const [x, y] = midOf(dev, el()); fingerTo(f, x, y); }); at(t + 350, () => tapF(f)); at(t + 500, () => { f.classList.remove("show"); then(); }); };
const GH_ON_MSG = "Ghost mode ON — videos will not affect history or recommendations";
// Enable Ghost mode: off, Morphe adds nothing (isEnabled guards every part); on, its parts appear, here the top bar toggle,
// and a tap on it turns Ghost mode on (toggleSessionGhostMode: the filled ghost and its snackbar)
scen("ghost", "ghost_play_enabled", (box, on) => {
  situation("The top bar");
  box.innerHTML = device("port", pageRows((on ? ghTop7(false, true) : top7("YouTube", ["cast", "bell", "search"])) + chips7(["All", "Music", "Live", "Gaming"]) + big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø")));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), g = () => dev.querySelector(".gt7");
  ghTap(dev, f, g, 600, () => { g().style.opacity = 1; g().innerHTML = ghostIco7(true); toast7(dev, GH_ON_MSG, "86%"); });
  return "";
});
// Ghost mode active: every video opened normally plays in Ghost mode (isSessionGhostActive); the top bar toggle is drawn
// full strength and the opened video's ghost button is filled. Off: the video plays as usual (the crossed-out ghost).
scen("ghost", "ghost_play_mode_active", (box, on) => {
  situation("Opening a video from Home");
  box.innerHTML = device("port", pageRows(ghTop7(!!on) + chips7(["All", "Music", "Live", "Gaming"]) + `<div class="v1">${big7(3, "Building a tiny cabin")}</div>` + row7(4, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  ghTap(dev, f, () => dev.querySelector(".v1 .th7"), 400, () => { const p = ghGo(dev, ghWatch7(!!on)); if (on) p.querySelector(".gb7").classList.add("new7"); });
  return "";
});
// Remember Ghost mode across restarts: Ghost mode is on, YouTube is closed and opened again. Off, Morphe switches it off at
// start (ensureRuntimeInitialized: GHOST_PLAY_MODE_ACTIVE saved false); on, it stays on.
SCN_HOLD.morphe_ghost_play_persist_mode = 3400;
scen("ghost", "ghost_play_persist_mode", (box, on) => {
  situation("Ghost mode on, then YouTube closed and opened again");
  const app = active => `<div class="app7" style="position:absolute;inset:0;transition:transform .35s var(--ease),opacity .35s">${pageRows(ghTop7(active) + chips7(["All", "Music", "Live", "Gaming"]) + big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))}</div>`;
  box.innerHTML = device("port", `<div style="position:absolute;inset:0">${homeScreen7()}</div>${app(true)}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(700, () => { const a = dev.querySelector(".app7"); a.style.transform = "translateY(-30%) scale(.6)"; a.style.opacity = 0; });
  at(1100, () => dev.querySelector(".app7").remove());
  ghTap(dev, f, () => dev.querySelector(".ic7"), 1300, () => {
    dev.insertAdjacentHTML("beforeend", app(!!on)); const a = dev.querySelector(".app7");
    a.animate([{ opacity: 0, transform: "scale(.6)" }, { opacity: 1, transform: "none" }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "both" });
    if (on) a.querySelector(".gt7").classList.add("new7");
  });
  return "";
});
// Auto-ghost videos from Search: a video opened while search is showing is marked a ghost video (onVideoResponse,
// NavigationBar.isSearchBarActive): its ghost button is filled. Off: it plays as usual.
scen("ghost", "ghost_play_auto_search", (box, on) => {
  situation("Opening a search result");
  box.innerHTML = device("port", pageRows(search7("cabin", `<div class="v1">${row7(3, "Building a tiny cabin")}</div>` + row7(4, "A cabin in the snow") + row7(2, "Cabin tour 2026"))));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  ghTap(dev, f, () => dev.querySelector(".v1"), 400, () => { const p = ghGo(dev, ghWatch7(!!on)); if (on) p.querySelector(".gb7").classList.add("new7"); });
  return "";
});
// Auto-ghost Shorts: a Short that opens or plays is marked a ghost video, so it sends no watch history (and does not shape
// the home feed). Shown by History afterwards: off, the Short is there; on, it is not.
SCN_HOLD.morphe_ghost_play_auto_shorts = 3200;
scen("ghost", "ghost_play_auto_shorts", (box, on) => {
  situation("Watching a Short, then opening History");
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;left:5px;right:22px;bottom:12px;font-size:6.5px;color:#fff"><b>@pocketscience</b><div>Why ice is slippery #shorts</div></div><div style="position:absolute;right:4px;bottom:14px;display:grid;gap:6px">${sb7("like", 9)}${part7(PARTS.short.comment, ico7("chat", 9))}${sb7("share", 9)}</div><i class="spr7" style="position:absolute;left:0;bottom:2px;height:1.5px;width:0;background:#fff;transition:width 1.2s linear"></i>`);
  const dev = box.querySelector(".dev");
  at(100, () => { dev.querySelector(".spr7").style.width = "90%"; });
  const shortRow = `<div class="sh8${on ? "" : " new7"}" style="display:flex;gap:4px;align-items:center"><div style="width:13px;height:22px;border-radius:2px;background:${ART[5]};flex:none"></div><div style="font-size:6.5px">Why ice is slippery #shorts<div style="font-size:5.5px;color:#aaa">Shorts · Pocket Science</div></div></div>`;
  at(1500, () => ghGo(dev, pageRows(top7("History", ["search", "more"]) + `<div style="font-size:6px;color:#aaa">Today</div>` + (on ? "" : shortRow) + row7(2, "Night train to Bodø") + row7(4, "Lo-fi beats"))));
  return "";
});
// Videos opened from other apps (GhostExternalLinks, GhostLinkActivity): a YouTube link tapped in another app. Open normally:
// YouTube plays it as usual. Always open in Ghost mode: it opens as a ghost video (prepareGhostLaunch). Ask every time: a
// sheet with the video (thumbnail, title, channel), "Open in Ghost mode" (Does not affect watch history or recommendations)
// and "Open normally" (Saved to your watch history as usual), and "Remember my choice"; ticked, the choice is saved with the
// toast "Saved. You can change this in the Ghost mode settings".
SCN_HOLD.morphe_ghost_play_external_links = 4200;
scen("ghost", "ghost_play_external_links", (box, v) => {
  situation("A YouTube link tapped in a chat app");
  const mode = String(v || "NORMAL");
  box.innerHTML = device("port", pageRows(`<div style="display:flex;gap:4px;align-items:center;font-size:7px;font-weight:700">${ico7("back", 7)}<span style="width:11px;height:11px;border-radius:50%;background:${AV[2]};flex:none"></span>Ola</div><div style="justify-self:start;max-width:80%;background:#2b2b2b;border-radius:6px;padding:3px 5px;font-size:6.5px">you have to see this cabin 😍</div><div class="lk7" style="justify-self:start;max-width:80%;background:#2b2b2b;border-radius:6px;padding:3px 5px;font-size:6.5px;color:#8ab4f8;text-decoration:underline">youtu.be/8kT3cabin</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const open = ghost => { const p = ghGo(dev, ghWatch7(ghost), "gw7"); if (ghost) p.querySelector(".gb7").classList.add("new7"); };
  if (mode !== "ASK") { ghTap(dev, f, () => dev.querySelector(".lk7"), 400, () => open(mode === "GHOST")); return ""; }
  const choice = (cls, ic, t, h, ghost) => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:4px;border-radius:6px;background:${ghost ? "rgba(25,198,196,.2)" : "rgba(255,255,255,.07)"};${ghost ? "box-shadow:inset 0 0 0 1px rgba(25,198,196,.52)" : ""}"><span style="width:14px;height:14px;border-radius:50%;display:grid;place-items:center;background:${ghost ? "#19c6c4" : "rgba(255,255,255,.11)"};flex:none">${ic}</span><div style="min-width:0;display:grid;gap:1px"><b style="font-size:6px;line-height:1.2">${t}</b><span style="font-size:5px;color:#aaa;line-height:1.2">${h}</span></div></div>`;
  ghTap(dev, f, () => dev.querySelector(".lk7"), 400, () => {
    dev.insertAdjacentHTML("beforeend", `<div class="shs7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:5;animation:ghostin .25s var(--ease)"></div><div class="sh7 new7" data-part="" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:8px 8px 0 0;padding:6px;display:grid;gap:4px;color:#fff;z-index:5;animation:sheetup .25s var(--ease)"><div style="display:flex;gap:4px;align-items:center"><div style="width:28px;height:16px;border-radius:3px;background:${ART[3]};flex:none"></div><div style="min-width:0"><b style="font-size:6.5px">Building a tiny cabin</b><div style="font-size:5.5px;color:#aaa">Fjord &amp; Timber</div></div></div>${choice("cg7", ghostIco7(true, 8).replace(/#fff|currentColor/g, "#000"), "Open in Ghost mode", "Does not affect watch history or recommendations", true)}${choice("cn7", ico7("play", 7), "Open normally", "Saved to your watch history as usual", false)}<div class="rm7" style="display:flex;gap:4px;align-items:center;font-size:6.5px"><span class="cb7" style="width:7px;height:7px;border:1px solid #aaa;border-radius:1.5px;display:grid;place-items:center;font-size:6px;line-height:1"></span>Remember my choice</div></div>`);
  });
  ghTap(dev, f, () => dev.querySelector(".cb7"), 1500, () => { const c = dev.querySelector(".cb7"); c.style.background = "#19c6c4"; c.style.borderColor = "#19c6c4"; c.textContent = "✓"; });
  ghTap(dev, f, () => dev.querySelector(".cg7"), 2300, () => { dev.querySelectorAll(".shs7,.sh7").forEach(e => e.remove()); open(true); toast7(dev, "Saved. You can change this in the Ghost mode settings", "86%"); });
  return "";
});
// Local Ghost history (GhostHistoryDialog.showHistoryDialog, GhostHistoryStore): titled "Local Ghost history", the subtitle
// "N videos (size) · tap to resume in Ghost mode, hold to remove", a filter field, and a card per video: title, channel ·
// position / length, and a teal line for how far it was watched; Clear all and Close. Empty: "No local Ghost history yet".
const GH_HIST = [["Building a tiny cabin", "Fjord & Timber", "4:12", "12:07", 35], ["Night train to Bodø", "Rail Diaries", "38:40", "1:12:30", 53], ["Why ice is slippery", "Pocket Science", "2:05", "9:58", 21], ["Lo-fi beats to study to", "Chillhop", "1:02:11", "2:00:00", 52]];
const ghCard = ([t, c, pos, len, pct], cls = "") => `<div class="${cls}" style="padding:3px 4px;border-radius:4px;background:rgba(255,255,255,.07);display:grid;gap:1px"><b style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</b><span style="font-size:5.5px;color:#aaa;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${c} · ${pos} / ${len}</span><i style="height:1.5px;background:rgba(255,255,255,.16);display:block"><i style="display:block;height:100%;width:${pct}%;background:#19c6c4"></i></i></div>`;
const ghHist7 = (rows, sub, o = {}) => `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);z-index:5;animation:ghostin .2s var(--ease)"></div><div class="dlg7${o.mark ? " new7" : ""}" style="${DLG7_BOX};top:5%;max-height:90%"><b style="font-size:7.5px">Local Ghost history</b><span class="hs8" style="font-size:5.5px;color:#aaa">${sub}</span>${rows && !o.noFilter ? `<div style="height:10px;border-radius:5px;background:rgba(255,255,255,.11);font-size:5.5px;line-height:10px;padding:0 5px;color:#aaa;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Filter by video title or channel…</div>` : ""}${rows ? `<div class="hl8" style="display:grid;gap:3px">${rows}</div>` : ""}<div style="display:flex;justify-content:space-between;color:#3ea6ff;font-size:6.5px"><span>${rows ? "Clear all" : ""}</span><span>Close</span></div></div>`;
const ghSettings7 = (rows) => pageRows(top7("Ghost mode", ["search"]) + rows.map(([t, s, c]) => `<div class="${c || ""}" style="display:grid;gap:1px;padding:2px 0"><span style="font-size:7px">${t}</span><span style="font-size:5.5px;color:#aaa">${s}</span></div>`).join(""));
const GH_HROW = ["Open local Ghost history", "4 videos stored on device (3 KB) — tap to view or resume", "oh7"];
// Keep local Ghost history: off, nothing is saved (captureAndSaveCurrentVideo returns early), so the history is empty
scen("ghost", "ghost_play_local_history", (box, on) => {
  situation("Opening the local Ghost history");
  box.innerHTML = device("port", ghSettings7([on ? GH_HROW : ["Open local Ghost history", "No videos recorded yet (stored on this device only)", "oh7"], ["Keep local Ghost history", "Remembers Ghost mode videos and playback positions on this device only (never sent to YouTube)"]]));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  ghTap(dev, f, () => dev.querySelector(".oh7"), 400, () => dev.insertAdjacentHTML("beforeend", on ? ghHist7(GH_HIST.slice(0, 2).map(r => ghCard(r)).join(""), "4 videos (3 KB) · tap to resume in Ghost mode, hold to remove", { mark: true }) : ghHist7("", "No local Ghost history yet")));
  return "";
});
// Local Ghost history limit: a plain row with no animation (New tab review: "no animation needed")
def("ghost", "list", "ghost_play_history_limit");
// Open local Ghost history: the row opens the history; a tap on a video resumes it in Ghost mode where it was left
SCN_HOLD.morphe_ghost_play_view_history = 3200;
scen("ghost", "ghost_play_view_history", (box) => {
  situation("Opening the local Ghost history, then a video");
  box.innerHTML = device("port", ghSettings7([GH_HROW, ["Keep local Ghost history", "Remembers Ghost mode videos and playback positions on this device only (never sent to YouTube)"]]));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  ghTap(dev, f, () => dev.querySelector(".oh7"), 300, () => dev.insertAdjacentHTML("beforeend", ghHist7(GH_HIST.slice(0, 2).map((r, i) => ghCard(r, i ? "" : "h1")).join(""), "4 videos (3 KB) · tap to resume in Ghost mode, hold to remove", { mark: true })));
  ghTap(dev, f, () => dev.querySelector(".h1"), 1500, () => { dev.querySelectorAll(".dim7,.dlg7").forEach(e => e.remove()); const p = ghGo(dev, ghWatch7(true)); p.querySelector(".gb7").classList.add("new7"); p.querySelector("i[style*='width:12%']").style.width = "35%"; });
  return "";
});
// Auto-ghost channels (GhostChannelManagerDialog): tabs "Added (N)" and "Search & Add"; while a video plays, its channel is
// offered ("Playing: <channel>", Add); added, the snackbar says Added "<channel>" to auto-ghost channels, and from then on
// that channel's videos play in Ghost mode (onVideoStarted, GhostChannelStore.contains)
SCN_HOLD.morphe_ghost_play_manage_channels = 3400;
scen("ghost", "ghost_play_manage_channels", (box) => {
  situation("Adding the playing video's channel");
  const tab = (t, sel, cls = "") => `<span class="${cls}" style="flex:1;text-align:center;padding:2px;border-radius:5px;${sel ? "background:#19c6c4;color:#000;font-weight:700" : "background:rgba(255,255,255,.07)"}">${t}</span>`;
  box.innerHTML = device("port", ghWatch7(false) + `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);z-index:5"></div><div class="dlg7 new7" style="${DLG7_BOX};top:7%;animation:none"><b style="font-size:7.5px">Auto-ghost channels</b><div style="display:flex;gap:3px;font-size:6px">${tab("Added (0)", true, "ta8")}${tab("Search &amp; Add", false)}</div><div style="display:flex;gap:4px;align-items:center;padding:3px 4px;border-radius:4px;background:rgba(255,255,255,.07);font-size:6px"><span style="flex:1;min-width:0">Playing: Fjord &amp; Timber</span><span class="ad8" style="padding:1px 5px;border-radius:5px;background:#19c6c4;color:#000;font-weight:700">Add</span></div><div class="em8" style="font-size:5.5px;color:#aaa;line-height:1.3">No channels added yet. Switch to "Search &amp; Add" to find channels by name, @handle, or URL.</div><div style="text-align:right;color:#3ea6ff;font-size:6.5px">Close</div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  ghTap(dev, f, () => dev.querySelector(".ad8"), 500, () => {
    dev.querySelector(".ta8").textContent = "Added (1)"; dev.querySelector(".ad8").textContent = "Added"; dev.querySelector(".ad8").style.background = "rgba(255,255,255,.11)"; dev.querySelector(".ad8").style.color = "#fff";
    dev.querySelector(".em8").outerHTML = `<div style="display:flex;gap:4px;align-items:center;font-size:6.5px"><span style="width:11px;height:11px;border-radius:50%;background:${AV[3]};flex:none"></span><b>Fjord &amp; Timber</b></div>`;
    toast7(dev, 'Added "Fjord & Timber" to auto-ghost channels', "90%");
  });
  at(2300, () => { dev.querySelectorAll(".dim7,.dlg7,.toastin").forEach(e => e.remove()); const g = dev.querySelector(".gb7"); g.innerHTML = ghostIco7(true, 9); g.classList.add("new7"); });
  return "";
});
// Anonymize playback requests: a ghost video's requests are sent without the account (stripped headers), so YouTube treats
// the viewer as signed out: an age-restricted video plays off, and asks to sign in on
scen("ghost", "ghost_play_anonymize_requests", (box, on) => {
  situation("An age-restricted video in Ghost mode");
  box.innerHTML = device("port", ghWatch7(true, "Night train to Bodø (uncut)"));
  const dev = box.querySelector(".dev");
  if (on) at(500, () => { dev.querySelector(".plv7").insertAdjacentHTML("beforeend", `<div style="position:absolute;inset:0;background:#000;display:grid;place-content:center;justify-items:center;gap:2px;text-align:center;font-size:6px;padding:0 10px;animation:ghostin .25s var(--ease)">${ico7("warning", 9)}<b>Sign in to confirm your age</b><span style="color:#aaa;font-size:5.5px">This video may be inappropriate for some users.</span></div>`); });
  return "";
});

// Replay slower (ReplayVideoButton, Morphe 2.5; New tab batch 2, from Morphe's code). A button in the player's
// bottom row (PlayerOverlayButton.addButton): a tap rewinds the video by "Rewind duration" seconds and plays the next
// "Slow playback duration" seconds at "Replay speed" (never faster than the speed already playing), then the normal speed
// comes back; the button shows its active icon meanwhile, and a second tap cancels. "Swipe left to replay slower": a swipe
// left on the video rewinds 1-10 s by the swipe's length, previewed as "Replay N s". No toast on a normal replay (only an
// invalid speed or an unavailable video gets one). A 60 s video so a few seconds show on the seekbar; the story's clock
// runs 4x faster than the video's.
// other: the side beside it, so both sides run on one clock
function replay7(box, { button = true, rewind = 4, slow = 3, speed = .5, swipe = false, other = {} }) {
  // (drawn zoomed in on the player's lower half, CROP7 "bot" in kit.js: SEEK_ZOOM; the five Replay stories
  // "appear almost the same ... hard to tell what they do": now the jump shows as a large "−N s" over the seekbar with a
  // mark where the video was, and the slow part as a large speed readout beside the time, back to 1x when it ends)
  // (a rewind past half a minute gets a longer video, and a long slow part a faster clock: it always ends, back at 1x, in view)
  const back = Math.max(rewind, other.rewind || 0), LEN = back > 30 ? back * 2 : 60, T0 = LEN / 2, TICK = 100;
  const PER = Math.max(.4, slow / speed / 20, (other.slow || slow) / (other.speed || speed) / 20); // video seconds per tick at 1x
  const mss = s => `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;
  const rb = button ? `<span class="rb7" style="width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.45);display:grid;place-items:center;transition:background .2s">${ico7("restart", 8)}</span>` : "";
  box.innerHTML = device("land", `${miniVideo(3)}${miniSeek(T0 / LEN * 100)}${miniTime(`${mss(T0)} / ${mss(LEN)}`)}<span class="sr7" style="position:absolute;left:34%;bottom:calc(16% + 4px);padding:0 4px;border-radius:4px;font-size:9px;font-weight:700;line-height:1.3;background:rgba(0,0,0,.6);opacity:0;transition:opacity .25s"></span><span style="position:absolute;right:8%;bottom:calc(16% + 6px);display:flex;gap:4px;align-items:center">${rb}${pb7("full", 9)}</span>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mp = dev.querySelector(".mp"), tm = dev.querySelector(".mtm7"), b = dev.querySelector(".rb7"), sr = dev.querySelector(".sr7"), sk = dev.querySelector(".msk");
  const W = dev.clientWidth, H = dev.clientHeight;
  mp.style.transition = "none";
  let t = T0, rate = 1, slowLeft = 0;
  const fmt = x => `${x}`.replace(/^0\./, "0.") + "x";
  const show = () => { const s = Math.max(0, Math.round(t)); tm.textContent = `${mss(s)} / ${mss(LEN)}`; mp.style.width = (t / LEN * 100) + "%"; };
  const start = () => {
    const from = t; t = Math.max(0, t - rewind); rate = speed; slowLeft = slow;
    // where the video was, a white mark on the seekbar, and the jump back over it in large type
    sk.insertAdjacentHTML("beforeend", `<i class="jm7" style="position:absolute;left:calc(${from / LEN * 100}% - 1px);top:-3px;width:2px;height:9px;background:#fff;transition:opacity .4s"></i><i style="position:absolute;left:${t / LEN * 100}%;width:${(from - t) / LEN * 100}%;top:-1px;height:5px;background:rgba(255,255,255,.55);border-radius:1px;transition:opacity .4s" class="jm7"></i>`);
    dev.insertAdjacentHTML("beforeend", `<div class="toastin jr7" style="top:auto;bottom:calc(16% + 18px);left:${(8 + 84 * ((from + t) / 2) / LEN)}%;translate:-50% 0;font-size:11px;font-weight:700">−${rewind} s</div>`);
    if (b) { b.style.background = "#f1f1f1"; b.querySelector("svg").style.fill = "#0f0f0f"; }
    sr.textContent = fmt(speed); sr.style.opacity = 1; show();
    later(() => { dev.querySelector(".jr7")?.remove(); dev.querySelectorAll(".jm7").forEach(e => { e.style.opacity = 0; }); }, 1400);
  };
  for (let i = 0; i < 52; i++) at(i * TICK, () => { if (slowLeft > 0) { slowLeft -= PER * rate; if (slowLeft <= 0) { rate = 1; sr.textContent = "1x"; later(() => { sr.style.opacity = 0; }, 700); if (b) { b.style.background = "rgba(0,0,0,.45)"; b.querySelector("svg").style.fill = ""; } } } t = Math.min(LEN, t + PER * rate); show(); });
  if (swipe) {
    // the swipe's length picks the seconds: about a tenth of the screen's width per second, 1 to 10 (low on the video, so
    // it stays in the zoomed-in half)
    const len = Math.min(10, Math.max(1, rewind || 5)) * W * .07, y = H * .62;
    at(500, () => fingerTo(f, W * .75, y));
    at(750, () => { f.classList.add("hold"); fingerTo(f, W * .75 - len, y, 450); if (rewind) dev.insertAdjacentHTML("beforeend", `<div class="toastin rs8" style="top:54%">Replay ${rewind} s</div>`); });
    at(1250, () => { f.classList.remove("hold", "show"); dev.querySelector(".rs8")?.remove(); if (rewind) start(); });
  } else if (b) {
    at(500, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
    at(800, () => tapF(f));
    at(950, () => { f.classList.remove("show"); start(); });
  }
  return "";
}
scen("player", "replay_video_button", (box, on) => (situation(on ? "Tapping Replay slower" : "Watching a video"), replay7(box, { button: on, rewind: on ? +V("morphe_replay_video_seconds") || 4 : 0, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: +V("morphe_replay_video_speed") || .5 })));
scen("player", "replay_video_seconds", (box, v, o) => replay7(box, { rewind: +v || 4, other: { rewind: +o || 0 }, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: +V("morphe_replay_video_speed") || .5 }));
scen("player", "replay_video_slow_seconds", (box, v, o) => replay7(box, { other: { slow: +o || 0 }, rewind: +V("morphe_replay_video_seconds") || 4, slow: +v || 3, speed: +V("morphe_replay_video_speed") || .5 }));
scen("player", "replay_video_speed", (box, v, o) => replay7(box, { other: { speed: Math.min(1, +o || 0) }, rewind: +V("morphe_replay_video_seconds") || 4, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: Math.min(1, +v || .5) }));
// Off: the same swipe left on the video does nothing (the button still works)
scen("player", "replay_video_swipe", (box, on) => { const r = replay7(box, { swipe: true, rewind: on ? 5 : 0, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: +V("morphe_replay_video_speed") || .5 }); return r; });

// Hold gesture (holdgesture/HoldGestureController, HoldGesture, HoldGestureOverlayView; Morphe 2.5; New tab
// batch 2, from Morphe's code). Tap and hold the video: it plays at the tap and hold speed, shown in a pill at the top.
// Then, while still holding: drag sideways to change the speed one step per "Drag sensitivity" distance (Low 26 dp, Normal
// 18, High 12), between "Slowest speed" and "Fastest speed"; drag down (Pull down to lock, Release to lock N) to keep the
// speed after lifting, shown in a lock badge at the top centre of the player; drag up to open the launcher, the actions
// around the finger ("Number of actions"), run by lifting on one. Haptics buzz on each speed change and on the lock.
// Without the hold gesture, YouTube's own hold just plays at 2x while held. The phone is about 400 dp wide, drawn 184 px.
const HG_PX = 184 / 400;
const hgFmt = s => (Math.round(s * 100) / 100).toFixed(2) + "x";
function holdg7(box, c) {
  const o = { on: true, swipe: true, lock: true, launcher: true, haptic: true, slots: 4, max: 4, min: .25, step: .25, dist: 18, badgeAlways: false, unlockOnChange: true, plan: "swipe", drag: 1, ...c };
  const hold = +(V("morphe_speed_tap_and_hold") ?? 2); // 0: YouTube's tap and hold is off, and the hold gesture never starts
  box.innerHTML = device("land", `<div class="vid7" style="position:absolute;inset:0;background:${ART[3]};transition:background .3s"></div><div class="ctl7" style="position:absolute;inset:0;transition:opacity .3s">${miniSeek(35)}${miniTime("2:41 / 12:07")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, dx = (o.plan === "left" ? -60 : o.plan === "swipe" ? 70 : 0) * o.drag, // the whole drag stays on the phone: a finger that left the glass holds nothing
    x0 = Math.min(W - 14 - Math.max(0, dx), Math.max(14 - Math.min(0, dx), W * .42)), y0 = H * (o.plan === "launcher" ? .62 : .5); // (the launcher: pressed lower, so the drag up stays clear of the speed pill at the top)
  const pill = t => { let p = dev.querySelector(".hg7"); if (!t) { p?.remove(); return; } if (!p) { dev.insertAdjacentHTML("beforeend", `<div class="toastin hg7" style="top:8%"></div>`); p = dev.querySelector(".hg7"); } p.textContent = t; };
  const badge = (t) => { let b = dev.querySelector(".hb7"); if (!t) { b?.remove(); return; } if (!b) { dev.insertAdjacentHTML("beforeend", `<div class="hb7 new7" style="position:absolute;left:50%;top:6%;translate:-50% 0;display:flex;gap:2px;align-items:center;padding:2px 8px;border-radius:10px;background:rgba(0,0,0,.6);font-size:13px;font-weight:600;z-index:3;transition:opacity .3s">${ico7("lock", 14)}<span></span></div>`); b = dev.querySelector(".hb7"); } b.querySelector("span").textContent = t; };
  const L0 = o.plan === "launcher" ? 250 : 0; // (the launcher stories hold the player 0.9 s first: the engine's opening rule)
  if (!hold) { pairPill("Tap and hold speed is 0: the hold gesture is off"); at(150, () => fingerTo(f, x0, y0)); at(400, () => f.classList.add("hold")); at(2000, () => f.classList.remove("hold", "show")); return ""; }
  at(150 + L0, () => fingerTo(f, x0, y0));
  at(400 + L0, () => { f.classList.add("hold"); pill(o.on ? hgFmt(hold) : `${hold}x ▶▶`); });
  let speed = hold;
  if (!o.on) { at(700, () => fingerTo(f, x0 + 60, y0, 900)); at(2000, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  // a sideways drag: one step per sensitivity distance, clamped to the range; the pill follows, haptics buzz
  const drag = (t0, dx, ms) => {
    at(t0, () => fingerTo(f, x0 + dx, y0, ms));
    if (!o.swipe) return;
    const steps = Math.trunc(Math.abs(dx) / (o.dist * HG_PX)), n = Math.min(steps, 24);
    for (let i = 1; i <= n; i++) at(t0 + ms * i / n, () => { const s = Math.min(o.max, Math.max(o.min, speed + Math.sign(dx) * o.step)); if (s !== speed) { speed = s; pill(hgFmt(s)); buzz(dev, o.haptic); } });
  };
  // Drag sideways, all of it (HoldGesture.adjustSpeed; "the description does not match the animation"): right
  // a little, one step per sensitivity distance; farther out (past 48 dp) the finger rests and the speed keeps rising by
  // itself, a step every 210 ms, up to Fastest speed (a stronger buzz there); then back and left of the press: slower.
  if (o.plan === "full") {
    // the way left mirrors the way right, the same steps and the same run by itself, so both take as long
    // ("drag to the left animation is shorter than to the right in duration. makes no sense")
    const dp = d => x0 + d * HG_PX, set = s => { if (!o.swipe || s === speed) return; speed = s; pill(hgFmt(s)); buzz(dev, o.haptic); };
    const way = (t0, dir) => {
      const go = n => set(Math.min(o.max, Math.max(o.min, speed + dir * o.step * n)));
      at(t0, () => fingerTo(f, dp(36 * dir), y0, 500)); at(t0 + 250, () => go(1)); at(t0 + 500, () => go(1));
      at(t0 + 550, () => fingerTo(f, dp(66 * dir), y0, 300)); at(t0 + 800, () => go(1));
      for (let i = 1; i <= 5; i++) at(t0 + 800 + 210 * i, () => go(1));
    };
    way(650, 1);                                        // right: faster, 650 to 2500
    at(2700, () => fingerTo(f, x0, y0, 300));           // back to the press: the speed stays (HoldGesture coasting)
    way(3000, -1);                                      // left: slower, 3000 to 4850
    at(5000, () => { f.classList.remove("hold", "show"); pill(""); });
    return "";
  }
  if (o.plan === "swipe") { drag(650, dx, 1500); at(2500, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  if (o.plan === "left") { drag(650, dx, 1500); at(2500, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  if (o.plan === "launcher") {
    const L = L0; at(0, KEEP);
    at(650 + L, () => fingerTo(f, x0, y0 - 18, 300));
    if (!o.launcher || o.acts && !o.acts.length) { at(1600 + L, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
    // the launcher's places hold what Action 1 to 5 are set to (RadialLayout: the first place on the left)
    // each action once, in slot order (HoldGestureController.launcherActions: a slot repeating an earlier slot's action
    // adds no place), and the finger lifts on the place of the picked slot's action
    const all = (o.acts || hgActs()).slice(0, o.slots), acts = all.filter((x, i) => all.indexOf(x) === i);
    const pick = Math.min(o.pick != null && all[o.pick] != null ? acts.indexOf(all[o.pick]) : 1, acts.length - 1), ACTS = acts.map(a => HG_ACT[a] || HG_ACT.LOOP);
    // the fan as RadialLayout lays it out: the places spread over 70, 115, 145 or 170 degrees (2 to 5 places) above the
    // press, 104 dp out where there is room (a low player: 0.34 of its height, items smaller with it, at least 0.75),
    // items 44 dp across, 54 dp for the one the finger points at; the centre moves down from an edge so all fit
    const SPREAD = [0, 0, 70, 115, 145, 170, 190][acts.length] * Math.PI / 180, R = Math.min(104 * HG_PX, .34 * H), k = Math.max(.75, R / (104 * HG_PX));
    const ir = 22 * HG_PX * k * 1.6, cx = x0, cy = Math.max(y0 - 18, R + ir + 6 * HG_PX); // (items drawn 1.6x: the phone is drawn small)
    const ang = i => acts.length === 1 ? -Math.PI / 2 : -Math.PI / 2 + SPREAD * (i / (acts.length - 1) - .5);
    at(950 + L, () => { pill(""); dev.insertAdjacentHTML("beforeend", `<div class="hl7 new7" style="position:absolute;inset:0;z-index:3">${ACTS.map(([ic], i) => `<span class="hla7" data-part="" style="position:absolute;left:${(cx + R * Math.cos(ang(i)) - ir).toFixed(1)}px;top:${(cy + R * Math.sin(ang(i)) - ir).toFixed(1)}px;width:${(2 * ir).toFixed(1)}px;height:${(2 * ir).toFixed(1)}px;border-radius:50%;background:rgba(0,0,0,.6);display:grid;place-items:center;transition:scale .2s,background .2s;animation:ghostin .2s">${ico7(ic, Math.round(ir * 1.1))}</span>`).join("")}</div>`); });
    // pointing at a place: it grows (27 / 22) and lights up, its caption beside it, outward from the centre (drawCaption)
    at(1300 + L, () => { const a = dev.querySelectorAll(".hla7")[pick]; const [x, y] = midOf(dev, a); fingerTo(f, x, y, 300); a.style.scale = String(27 / 22); a.style.background = "#f1f1f1"; a.querySelector("svg").style.fill = "#0f0f0f"; });
    // its caption once the finger is on it: beside the place, clear of every place and of the hand (Max, Dec 9: "the top
    // pill that spawns during animation overlaps on top of a) finger icon/animation and b) action menu"). Morphe looks
    // outward first, then turns an eighth of a turn at a time (drawCaption); the phone here is small, so of all the
    // spots in the player the one that covers nothing, nearest the place, outward first
    at(1650 + L, () => {
      dev.insertAdjacentHTML("beforeend", `<div class="toastin hgl7" style="top:0;left:0;transform:none;white-space:nowrap;text-wrap:nowrap;max-width:none;visibility:hidden">${hgLabel(acts[pick])}</div>`);
      const c = dev.querySelector(".hgl7"), m = 3, o = ang(pick);
      // one line: a caption wider than a small player is drawn smaller (Morphe scales it with the launcher: layout.scale)
      for (let fs = parseFloat(getComputedStyle(c).fontSize), n = 0; c.offsetWidth > W - 2 * m - 30 && n < 6; n++) { fs *= .9; c.style.fontSize = fs.toFixed(2) + "px"; }
      const w = c.offsetWidth, h = c.offsetHeight;
      // the hand: the drawn part of its icon (the svg's box less its empty margins) and the held ring round the tip
      const D = dev.getBoundingClientRect(), kk = D.width / (dev.offsetWidth || 1), sv = (f.querySelector("svg") || f).getBoundingClientRect();
      const sl = (sv.left - D.left) / kk, st = (sv.top - D.top) / kk, sw = sv.width / kk, sh = sv.height / kk;
      const hand = { l: sl + .2 * sw, t: st + .05 * sh, r: sl + .85 * sw, b: st + .95 * sh };
      const places = acts.map((_, i) => { const r = i === pick ? ir * 27 / 22 : ir, px = cx + R * Math.cos(ang(i)), py = cy + R * Math.sin(ang(i)); return { l: px - r, t: py - r, r: px + r, b: py + r }; });
      const ov = (a, b) => Math.max(0, Math.min(a.r, b.r) - Math.max(a.l, b.l)) * Math.max(0, Math.min(a.b, b.b) - Math.max(a.t, b.t));
      const [px, py] = [cx + R * Math.cos(o), cy + R * Math.sin(o)];
      let best = null;
      for (let t = m; t <= H - m - h; t += 1) for (let l = m; l <= W - m - w; l += 1) {
        const q = { l, t, r: l + w, b: t + h }, cover = places.reduce((n, b) => n + ov(q, b), 0) + 2 * ov(q, hand);
        const qx = l + w / 2 - px, qy = t + h / 2 - py, dist = Math.hypot(qx, qy) - 4 * (qx * Math.cos(o) + qy * Math.sin(o)) / (Math.hypot(qx, qy) || 1);
        if (!best || cover < best.cover - .5 || (Math.abs(cover - best.cover) <= .5 && dist < best.dist)) best = { l, t, cover, dist };
      }
      if (!best) best = { l: m, t: m };
      c.style.left = best.l + "px"; c.style.top = best.t + "px"; c.style.visibility = ""; c.dataset.stay = ""; });
    // lifting: the launcher and its caption go, and the action runs
    // (the launcher folds away as its spring runs out: HoldLauncherView shown -> 0, the places drawn fainter and closer)
    at(1900 + L, () => { f.classList.remove("hold", "show"); const fan = dev.querySelector(".hl7"), cap = dev.querySelector(".hgl7");
      [fan, cap].forEach(e => { if (!e) return; e.style.transition = "opacity .22s ease-out, scale .22s ease-out"; e.style.transformOrigin = `${cx}px ${cy}px`; e.style.opacity = 0; });
      if (fan) fan.style.scale = ".85"; });
    at(2150 + L, () => { dev.querySelector(".hl7")?.remove(); dev.querySelector(".hgl7")?.remove(); });
    hgRun(dev, acts[pick], L);
    return "";
  }
  // lock plans: drag right a little, then down to lock
  drag(650, 30, 600);
  // the finger rests below a while before lifting, so "Release to lock" can be read ("make the pill linger longer")
  at(1350, () => { fingerTo(f, x0 + 30, y0 + 22, 400); if (o.lock) pill(`Release to lock ${hgFmt(speed)}`); });
  at(2650, () => { f.classList.remove("hold", "show"); pill(""); if (o.lock) { badge(hgFmt(speed)); buzz(dev, o.haptic); } });
  if (o.plan === "badge") at(3300, () => { dev.querySelector(".ctl7").style.opacity = 0; const b = dev.querySelector(".hb7"); if (b && !o.badgeAlways) b.style.opacity = 0; });
  if (o.plan === "change") at(3300, () => { { const v = dev.querySelector(".vid7"); v.style.overflow = "hidden"; v.insertAdjacentHTML("afterbegin", `<i style="position:absolute;inset:0;background:${ART[5]};transform:translateX(100%);transition:transform .32s var(--ease)"></i>`); const nx = v.firstElementChild; void nx.offsetWidth; nx.style.transform = "none"; } /* the next video slides in (a cut read as a glitch: animation check, picture-swap) */ dev.querySelector(".mtm7").textContent = "0:00 / 8:15"; dev.querySelector(".mp").style.width = "0"; if (o.unlockOnChange) badge(""); });
  return "";
}
// What each action of the launcher does once the finger lifts on it (LauncherAction.run): Lock screen hides the
// controls and, once the launcher is gone (UNLOCK_AFTER_LAUNCHER_MS 400), shows "Tap to unlock" low on the player;
// Loop video says "Loop video is on" ("Stop looping" and "off" while a loop is on); Save frame flashes and says where
// the picture went (VideoFrameSaver, Pictures/YouTube); Save to Watch later and Copy link at current time say so in a
// snackbar (SaveToWatchLaterPatch, CopyVideoLinkButton with the time).
const HG_ACT = { SCREEN_LOCK: ["lock", "Lock screen"], LOOP: ["loop", "Loop video"], SCREENSHOT: ["image", "Save frame"], WATCH_LATER: ["clock", "Save to Watch later"], TIMESTAMP_URL: ["link", "Copy link at current time"], TRANSCRIPT_SEARCH: ["trsearch", "Search transcript"] };
const HG_SLOTS = ["SCREEN_LOCK", "LOOP", "SCREENSHOT", "WATCH_LATER", "TIMESTAMP_URL"]; // Action 1 to 5 by default (Settings.java)
const hgActs = () => HG_SLOTS.map((d, i) => V(`morphe_hold_gesture_launcher_slot_${i + 1}`) || d);
const hgSlots = () => +V("morphe_hold_gesture_launcher_slot_count") || 4;
// Launcher actions (LauncherAction.fromSettings): the list's actions, each once, Search transcript only while it is on
const hgListed = v => [...new Set(String(v || "").split(",").map(s => s.trim()))].filter(a => HG_ACT[a] && (a !== "TRANSCRIPT_SEARCH" || V("morphe_transcript_search")));
// a Morphe from before that list still has Action 1 to 5 (app-pre.js takes removedIn off the rows it shows)
function hgPlaces() {
  const slot = PREF.morphe_hold_gesture_launcher_slot_1;
  if (slot && !slot.removedIn) return { acts: hgActs(), slots: hgSlots() };
  const acts = hgListed(V("morphe_hold_gesture_launcher_actions"));
  return { acts, slots: acts.length };
}
const hgLabel = a => a === "LOOP" && V("morphe_loop_video") ? "Stop looping" : (HG_ACT[a] || HG_ACT.LOOP)[1];
// (the snackbars once the hand has lifted away, never over it)
function hgRun(dev, a, L = 0) {
  const snack = t => dev.insertAdjacentHTML("beforeend", `<div class="toastin snk7" data-stay style="top:auto;bottom:6%;left:5%;right:5%;width:auto;max-width:none;transform:none;text-align:left;text-wrap:wrap;border-radius:3px;background:#f1f1f1;color:#0f0f0f;animation:ghostin .2s">${t}</div>`);
  if (a === "SCREEN_LOCK") {
    at(1950 + L, () => { dev.querySelector(".ctl7").style.opacity = 0; });
    at(2300 + L, () => dev.insertAdjacentHTML("beforeend", `<div class="toastin new7" data-stay style="top:auto;bottom:7%;animation:ghostin .2s">${ico7("lock", 9)} Tap to unlock</div>`));
  } else if (a === "SCREENSHOT") {
    at(2000 + L, () => { dev.insertAdjacentHTML("beforeend", `<i class="fl7" style="position:absolute;inset:0;background:#fff;opacity:.7;z-index:4;transition:opacity .28s linear"></i>`); const fl = dev.querySelector(".fl7"); void fl.offsetWidth; fl.style.opacity = 0; });
    at(2400 + L, () => snack("Frame saved to Pictures/YouTube"));
  } else if (a === "LOOP") at(2200 + L, () => snack(V("morphe_loop_video") ? "Loop video is off" : "Loop video is on"));
  else if (a === "TRANSCRIPT_SEARCH") at(2200 + L, () => sheet7(dev, `<b>Search transcript</b><div style="height:12px;border-radius:4px;background:#333;font-size:6px;line-height:12px;padding:0 4px;color:#aaa">Search spoken words</div>`));
  else if (a === "WATCH_LATER") at(2300 + L, () => snack("Video successfully saved in watch later playlist"));
  else at(2200 + L, () => snack("Link with timestamp copied to clipboard"));
}
const HG_SENS = { LOW: 26, NORMAL: 18, HIGH: 12 }, HG_STEP = { STEP_005: .05, STEP_010: .1, STEP_025: .25, STEP_050: .5 };
const hgNow = () => ({ swipe: !!V("morphe_hold_gesture_speed_swipe"), lock: !!V("morphe_hold_gesture_lock"), launcher: !!V("morphe_hold_gesture_launcher"), haptic: !!V("morphe_hold_gesture_haptic_feedback"),
  ...hgPlaces(), max: +V("morphe_hold_gesture_speed_max") || 4, min: +V("morphe_hold_gesture_speed_min") || .25,
  step: HG_STEP[V("morphe_hold_gesture_speed_step")] || .25, dist: HG_SENS[V("morphe_hold_gesture_speed_sensitivity")] || 18, badgeAlways: !!V("morphe_hold_gesture_lock_badge_always"), unlockOnChange: !!V("morphe_hold_gesture_unlock_on_video_change") });
scen("seekbar", "hold_gesture", (box, on) => (situation("Holding the video, then dragging right"), holdg7(box, { ...hgNow(), on: !!on, plan: "swipe" })));
SCN_HOLD.morphe_hold_gesture_speed_swipe = 5300;
scen("seekbar", "hold_gesture_speed_swipe", (box, on) => (situation("Holding, then dragging right and back left"), holdg7(box, { ...hgNow(), swipe: !!on, plan: "full" })));
scen("seekbar", "hold_gesture_haptic_feedback", (box, on) => (situation("Holding, then dragging right"), holdg7(box, { ...hgNow(), haptic: !!on, plan: "swipe", drag: .6 })));
scen("seekbar", "hold_gesture_speed_max", (box, v) => (situation("Holding, then dragging far right"), holdg7(box, { ...hgNow(), max: +v || 4, step: .5, plan: "swipe", drag: 1.6 })));
scen("seekbar", "hold_gesture_speed_min", (box, v) => (situation("Holding, then dragging far left"), holdg7(box, { ...hgNow(), min: +v || .25, step: .5, plan: "left", drag: 1.6 })));
scen("seekbar", "hold_gesture_speed_sensitivity", (box, v) => (situation("The same drag right"), holdg7(box, { ...hgNow(), dist: HG_SENS[v] || 18, plan: "swipe" })));
scen("seekbar", "hold_gesture_speed_step", (box, v) => (situation("Holding, then dragging right"), holdg7(box, { ...hgNow(), step: HG_STEP[v] || .25, plan: "swipe", drag: .7 })));
SCN_HOLD.morphe_hold_gesture_launcher = SCN_HOLD.morphe_hold_gesture_launcher_slot_count = 4000; // (what the action did shows after the lift)
SCN_HOLD.morphe_hold_gesture_lock = 3200; SCN_HOLD.morphe_hold_gesture_lock_badge_always = 3900; SCN_HOLD.morphe_hold_gesture_unlock_on_video_change = 3900;
scen("seekbar", "hold_gesture_lock", (box, on) => (situation("Holding, then dragging down"), holdg7(box, { ...hgNow(), lock: !!on, plan: "lock" })));
scen("seekbar", "hold_gesture_lock_badge_always", (box, on) => (situation("A locked speed, then the controls hide"), holdg7(box, { ...hgNow(), lock: true, badgeAlways: !!on, plan: "badge" })));
scen("seekbar", "hold_gesture_unlock_on_video_change", (box, on) => (situation("A locked speed, then the next video"), holdg7(box, { ...hgNow(), lock: true, unlockOnChange: !!on, plan: "change" })));
scen("seekbar", "hold_gesture_launcher", (box, on) => { const now = hgNow(); if (!now.acts.length) pairPill("The launcher is not shown without actions");
  return situation("Holding, then dragging up"), holdg7(box, { ...now, launcher: !!on, plan: "launcher" }); });
scen("seekbar", "hold_gesture_launcher_slot_count", (box, v) => (situation("Holding, then dragging up"), holdg7(box, { ...hgNow(), acts: hgActs(), slots: +v || 4, plan: "launcher" })));
// Action 1 to 5 (list pickers: what each place of the launcher runs): the same hold and drag up, the finger lifts on
// that place, and what it ran shows. The launcher has at least as many places as the one shown (a place past
// Number of actions is not offered: LauncherSlotAvailability).
for (let n = 1; n <= 5; n++) {
  SCN_HOLD[`morphe_hold_gesture_launcher_slot_${n}`] = 4000;
  scen("seekbar", `hold_gesture_launcher_slot_${n}`, (box, v) => { const acts = hgActs(); acts[n - 1] = v || HG_SLOTS[n - 1];
    situation("Holding, dragging up, then lifting on the place"); return holdg7(box, { ...hgNow(), acts, slots: Math.max(n, hgSlots()), pick: n - 1, plan: "launcher" }); });
}
// Player button action (GhostPlayPatch.onPlayerButtonShortClick, Morphe 2.6): a video playing in Ghost mode, its player
// button tapped. Toggle Ghost mode takes this video out of Ghost mode (the ghost crossed out, "Ghost mode OFF for this
// video"); Save to watch history keeps Ghost mode and adds this one video to YouTube's history.
scen("ghost", "ghost_play_player_button_action", (box, v) => {
  const save = v === "SAVE_TO_HISTORY";
  box.innerHTML = device("port", ghWatch7(true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), g = () => dev.querySelector(".gb7");
  // (in Save to watch history the button is drawn as save / saved, GhostPlayButton.getIconBaseName)
  if (save) g().innerHTML = ico7("save", 9);
  ghTap(dev, f, g, 600, () => {
    if (save) { g().innerHTML = ico7("check", 9); toast7(dev, "Saved to YouTube watch history", "86%"); }
    else { g().innerHTML = ghostIco7(false, 9); toast7(dev, "Ghost mode OFF for this video", "86%"); }
  });
  return "";
});
// Bookmarks (VideoBookmarkButton + VideoBookmarksSheet, Morphe 2.6): two buttons in the player's bottom row. Bookmark: a
// tap bookmarks the time ("Bookmarked 0:32"), a hold opens this video's bookmarks. All bookmarks: a tap opens the
// bookmarks of every video, with a search box.
const bmBtn7 = (cls, icon) => `<span class="${cls}" style="width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.45);display:grid;place-items:center">${ico7(icon, 8)}</span>`;
const bmPlayer7 = btn => `${miniVideo(3)}${miniSeek(53)}${miniTime("0:32 / 1:00")}<span style="position:absolute;right:8%;bottom:calc(16% + 6px);display:flex;gap:4px;align-items:center">${btn}${pb7("full", 9)}</span>`;
// (the sheet fills most of the phone, its words larger: Dec 11, Max: "make the bookmark menu that spawns larger, for visibility")
const bmSheet7 = (dev, title, rows, search) => dev.insertAdjacentHTML("beforeend", `<div class="bms7" style="position:absolute;left:5%;right:5%;bottom:0;max-height:94%;overflow:hidden;background:#212121;border-radius:6px 6px 0 0;padding:5px 8px;display:grid;gap:4px;font-size:8.5px;z-index:5;animation:sheetup .25s var(--ease)"><b style="font-size:9.5px">${title}</b>${search ? `<div style="height:13px;border-radius:7px;background:#333;color:#aaa;font-size:7px;line-height:13px;padding:0 6px">Search videos and bookmarks</div>` : ""}${rows.map(([t, w]) => `<div style="display:flex;gap:5px;align-items:center"><span style="padding:0 3px;border-radius:3px;background:#3ea6ff;color:#000;font-weight:700;font-size:7.5px">${t}</span><span style="min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${w}</span></div>`).join("")}</div>`);
scen("player", "video_bookmarks_button", (box, on) => {
  box.innerHTML = device("land", bmPlayer7(on ? bmBtn7("bm7", "vbookmark") : ""));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = () => dev.querySelector(".bm7");
  at(500, () => { const [x, y] = midOf(dev, b()); fingerTo(f, x, y); }); at(800, () => tapF(f));
  at(950, () => { f.classList.remove("show"); toast7(dev, "Bookmarked 0:32", "70%"); });
  at(2100, () => { dev.querySelectorAll(".t7").forEach(e => e.remove()); const [x, y] = midOf(dev, b()); fingerTo(f, x, y); });
  at(2400, () => f.classList.add("hold"));
  at(3000, () => { f.classList.remove("hold", "show"); bmSheet7(dev, "Bookmarks", [["0:32", "Bookmark at 0:32"], ["0:08", "The stove goes in"]]); });
  return "";
});
SCN_HOLD.morphe_video_bookmarks_button = 4400;
scen("player", "video_bookmarks_library_button", (box, on) => {
  box.innerHTML = device("land", bmPlayer7(on ? bmBtn7("bl7", "vbooklib") : ""));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = () => dev.querySelector(".bl7");
  at(500, () => { const [x, y] = midOf(dev, b()); fingerTo(f, x, y); }); at(800, () => tapF(f));
  at(950, () => { f.classList.remove("show"); bmSheet7(dev, "Bookmarks", [["0:32", "Building a tiny cabin"], ["4:10", "Night train to Bodø"], ["12:47", "Why ice is slippery"]], true); });
  return "";
});
// All bookmarks (VideoBookmarksLibraryPreference): the row opens the bookmarks of every video, each under its video
// (VideoBookmarksSheet). A hold on a bookmark asks for its name (or deletes it), a tap opens the video at that time
SCN_HOLD.morphe_video_bookmarks_library = 6800;
scen("player", "video_bookmarks_library", box => {
  const mark = (t, w, cls = "") => `<div class="${cls}" style="display:flex;gap:6px;align-items:center;padding:2px 4px;margin-left:34px;border-radius:3px;font-size:8px;line-height:1.2"><b style="min-width:19px;color:#3ea6ff">${t}</b><span class="bmw7">${w}</span></div>`;
  const video = (a, t, marks) => `<div style="display:flex;gap:6px;align-items:center"><span style="width:28px;height:16px;border-radius:2px;background:${ART[a]};background-size:cover;flex:none"></span><b style="font-size:8px;line-height:1.15">${t}</b></div>${marks}`;
  const btn = (t, own) => `<span class="${own ? "bmo7" : ""}" style="flex:1;text-align:center;padding:3px 0;border-radius:8px;background:${own ? "#f1f1f1" : "#3a3a3a"};color:${own ? "#0f0f0f" : "#fff"};font-size:7px;line-height:1.2">${t}</span>`;
  box.innerHTML = device("land", `${miniVideo(4)}${miniSeek(10)}<span class="bmt7" style="opacity:0">${miniTime("4:10 / 6:20")}</span><div class="bmc7" style="position:absolute;inset:0;background:#0f0f0f"></div>
    <div class="bms8" data-part="" style="position:absolute;left:5%;right:5%;bottom:0;top:6%;background:#212121;border-radius:6px 6px 0 0;padding:5px 8px;box-sizing:border-box;overflow:hidden;display:grid;gap:3px;align-content:start"><b style="font-size:9.5px">Bookmarks</b>
      <div style="height:12px;border-radius:6px;background:#333;color:#aaa;font-size:7px;line-height:12px;padding:0 6px">Search videos and bookmarks</div>
      ${video(4, "Night train to Bodø", mark("4:10", "", "bmx7") + mark("1:32", "Leaving Oslo"))}${video(3, "Building a tiny cabin", mark("0:32", "The stove goes in"))}</div>
    <div class="bmv7" style="position:absolute;inset:0;z-index:5;background:rgba(0,0,0,.55);display:none;place-items:center"><div style="width:62%;box-sizing:border-box;padding:7px;border-radius:8px;background:#2a2a2a;display:grid;gap:6px"><b style="font-size:9px;text-align:center">4:10</b><span style="height:14px;border-radius:4px;background:#3a3a3a;font-size:8px;line-height:14px;padding:0 5px;white-space:nowrap" class="bmf7"><span style="color:#aaa">Bookmark name</span></span><span style="display:flex;gap:4px">${btn("Delete")}${btn("Cancel")}${btn("Save", true)}</span></div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), q = s => dev.querySelector(s), ms = n => n * scStretch, name = "Polar circle";
  q(".bms8").animate([{ transform: "translateY(100%)" }, { transform: "none" }], { duration: ms(320), delay: ms(300), easing: "cubic-bezier(.3,.8,.3,1)", fill: "backwards" });
  at(0, KEEP);
  at(1300, () => fingerOn(dev, f, q(".bmx7")));
  at(1650, () => f.classList.add("hold"));
  at(2250, () => { f.classList.remove("hold", "show"); const v = q(".bmv7"); v.style.display = "grid"; v.animate([{ opacity: 0 }, { opacity: 1 }], ms(180)); });
  [...name].forEach((c, i) => at(2650 + i * 55, () => { q(".bmf7").textContent = name.slice(0, i + 1); }));
  at(3500, () => fingerOn(dev, f, q(".bmo7")));
  at(3850, () => tapF(f));
  at(4000, () => { f.classList.remove("show"); q(".bmv7").style.display = "none"; const w = q(".bmx7 .bmw7"); w.textContent = name; w.animate([{ opacity: 0 }, { opacity: 1 }], ms(260)); });
  at(4700, () => fingerOn(dev, f, q(".bmx7")));
  at(5050, () => tapF(f));
  at(5200, () => { // the video, at the bookmark's time
    f.classList.remove("show"); q(".bmc7").style.opacity = 0; q(".bmt7").style.opacity = 1; const b = q(".mp"); if (b) { b.style.transition = `width ${ms(300)}ms var(--ease)`; b.style.width = "66%"; }
    q(".bms8").animate([{ transform: "none" }, { transform: "translateY(100%)" }], { duration: ms(300), easing: "ease-in", fill: "forwards" });
  });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ghTap, hgListed, hgNow, holdg7 };
expose({
  GH_HIST: () => GH_HIST,
  GH_HROW: () => GH_HROW,
  GH_ON_MSG: () => GH_ON_MSG,
  HG_ACT: () => HG_ACT,
  HG_PX: () => HG_PX,
  HG_SENS: () => HG_SENS,
  HG_SLOTS: () => HG_SLOTS,
  HG_STEP: () => HG_STEP,
  bmBtn7: () => bmBtn7,
  bmPlayer7: () => bmPlayer7,
  bmSheet7: () => bmSheet7,
  ghCard: () => ghCard,
  ghGo: () => ghGo,
  ghHist7: () => ghHist7,
  ghSettings7: () => ghSettings7,
  ghTap: () => ghTap,
  ghTop7: () => ghTop7,
  ghWatch7: () => ghWatch7,
  hgActs: () => hgActs,
  hgFmt: () => hgFmt,
  hgLabel: () => hgLabel,
  hgListed: () => hgListed,
  hgNow: () => hgNow,
  hgPlaces: () => hgPlaces,
  hgRun: () => hgRun,
  hgSlots: () => hgSlots,
  holdg7: () => holdg7,
  replay7: () => replay7,
});
