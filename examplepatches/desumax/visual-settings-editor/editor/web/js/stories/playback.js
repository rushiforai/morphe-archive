"use strict";
// Stories: playback.
import "./screens-more.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, P, PREF, V, colCss } from "../core.js";
import { PARTS } from "../parts.js";
import {
  KEEP,
  SCN_HOLD,
  at,
  buzz,
  devScale,
  device,
  duo7,
  fingerTo,
  later,
  miniVideo,
  part7,
  playerArea,
  scStretch,
  scen,
  situation,
  tapF,
} from "./kit.js";
import { devContent, flash7, keepPillIn, turnTo } from "./fullscreen.js";
import { duoValues } from "./section-order.js";
import { DLG7_BOX, cmt7, holdAt, midOf, pageRows, sheet7, toast7 } from "../demos/more.js";
import {
  NAV_ORDER,
  acts7,
  barNow,
  big7,
  chat7,
  check7,
  chip7,
  feed7,
  fingerOn,
  hidePage,
  ico7,
  item7,
  menu7,
  next7,
  pb7,
  player7,
  row7,
  tab7,
  tabName7,
  tgt7,
  top7,
  x7,
} from "./kit-more.js";
import { ghostQuick7 } from "./screens-icons.js";

// ---------- Playback
const watch7 = (inner = "") => pageRows(player7(3, inner) + `<b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Up next · Night train") + next7(4, "Up next · Lo-fi beats"));
scen("playback", "autoplay_control", (box, on) => {
  situation("A video ends");
  // the button is a text button in the player's bottom row, beside fullscreen (Morphe: AutoplayControlPatch adds it with
  // addPlayerBottomButton, AutoplayButton shows the mode as text; found by reading Morphe's code)
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8)}</span><div class="ap7" style="position:absolute;right:3px;bottom:5px;display:flex;gap:3px;align-items:center;font-size:5.5px">${on ? `<span class="new7 pl7" style="padding:1px 3px;border-radius:5px;background:rgba(0,0,0,.6)">Auto</span>` : ""}${pb7("full", 8)}</div>`));
  const dev = box.querySelector(".dev");
  toast7(dev, on ? "No suggested video starts" : "Next video starts automatically", "86%"); // (a suggested video never plays: Morphe's rule; two lines at most, the engine's pill-lines check)
  return on ? "A player button and a rule decide what plays next" : "YouTube decides (stock)";
});
scen("playback", "disable_playlist_autoplay", (box, on) => {
  situation("End of a video in a playlist");
  box.innerHTML = device("port", pageRows(player7(3, `<span class="cd7 toastin" style="top:50%;translate:0 -50%;white-space:nowrap">Next in 5</span>`) + `<b class="pl8" style="font-size:6.5px">Road trip mix · 2 / 12</b>` + row7(2, "Night train") + row7(4, "Lo-fi beats")));
  const dev = box.querySelector(".dev"), cd = dev.querySelector(".cd7");
  // every second shows, down to 1, 10% quicker than one step per 300 ms
  [4, 3, 2, 1].forEach((n, i) => at(360 + i * 270, () => { cd.textContent = "Next in " + n; }));
  at(1440, () => { cd.innerHTML = on ? `${ico7("pause", 7)} Stopped` : `${ico7("play", 7)} Playing 3 / 12`; if (!on) dev.querySelector(".pl8").textContent = "Road trip mix · 3 / 12"; });
  return on ? "Playlists stop after each video" : "Playlists play on (stock)";
});
// Two acts (playlist, then live stream), stock and patched side by side whatever the switch is set to.
// Stock: the panel jumps up on its own and buries the page. On: it waits as a small bar until tapped.
SCN_HOLD.morphe_disable_player_popup_panels = 8400;
scen("playback", "disable_player_popup_panels", (box) => {
  situation("1 · You open a video from a playlist"); // no blue line
  const desc = `<div class="ds7" style="display:grid;gap:3px"><b style="font-size:7px" class="tt7">Night train to Bodø</b>${acts7(["Like", "Share", "Save"].map(t => [t.toLowerCase(), chip7(t)]))}${part7(PARTS.watch.comments, `<div style="display:grid;gap:3px"><div style="font-size:6px;color:#aaa">Comments 312</div>${chat7([[1, "ola", "this view!"], [2, "mia", "take me there"], [3, "ken", "pure calm"]])}</div>`)}</div>`;
  const feed = `<div class="fd7" style="display:grid;gap:5px">${top7()}${row7(2, "Road trip mix", "", "Playlist · 12 videos")}${row7(4, "Lo-fi beats")}${row7(1, "Northern lights LIVE", `<span style="position:absolute;left:1px;bottom:1px;font-size:4.5px;background:#f03;padding:0 2px;border-radius:2px">LIVE</span>`, "1.2K watching")}${row7(5, "Cabin build")}</div>`;
  const sides = duoValues("morphe_disable_player_popup_panels");
  box.innerHTML = duo7(pageRows(feed), pageRows(feed), sides);
  const bar = (label) => `<div class="pb7" style="position:absolute;left:4px;right:4px;bottom:4px;height:15px;border-radius:4px;background:#272727;display:flex;align-items:center;gap:3px;padding:0 5px;font-size:6px;z-index:3;animation:sheetup .3s var(--ease)">${ico7(label[0], 7)}<span style="flex:1;white-space:nowrap;overflow:hidden">${label[1]}</span>${ico7("expand", 7)}</div>`;
  const panel = (title, rows) => `<div class="pp7" style="position:absolute;left:0;right:0;top:52px;bottom:0;background:#1b1b1b;border-radius:5px 5px 0 0;padding:5px;display:grid;gap:3px;align-content:start;font-size:6px;animation:sheetup .35s var(--ease);z-index:4"><div style="width:16px;height:2px;border-radius:1px;background:#555;justify-self:center"></div><b style="font-size:6.5px">${title}</b>${rows}</div>`;
  const story = (dev, on) => {
    const pg = dev.querySelector(".pg7"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
    const openWatch = (art, live) => { pg.innerHTML = player7(art, live ? `<span style="position:absolute;left:3px;top:3px;font-size:5px;background:#f03;padding:0 3px;border-radius:2px">LIVE</span>` : "") + desc; if (live) pg.querySelector(".tt7").textContent = "Northern lights · live"; };
    const popAct = (t0, label, title, rows) => {
      at(t0, () => dev.insertAdjacentHTML("beforeend", bar(label)));
      if (!on) {
        // the bar buzzes with a spark, jumps open by itself, and a red frame marks the page it now covers
        at(t0 + 700, () => { const b = dev.querySelector(".pb7"); b.insertAdjacentHTML("beforeend", `<span style="position:absolute;left:50%;top:-10px;translate:-50% 0;animation:pop .2s">${ico7("spark", 9, "#ffcc00")}</span>`); b.style.animation = "buzz .25s 3"; });
        at(t0 + 1250, () => { dev.querySelectorAll(".pb7").forEach(e => e.remove()); dev.insertAdjacentHTML("beforeend", panel(title, rows)); });
        at(t0 + 1750, () => { dev.insertAdjacentHTML("beforeend", `<div class="cv7" style="position:absolute;left:3px;right:3px;top:54px;bottom:3px;border:1.5px dashed #ff0033;border-radius:5px;z-index:5;animation:ghostin .2s"></div>`); toast7(dev, `${ico7("spark", 7, "#ffcc00")} Opened by itself`, "13%"); });
      } else {
        // the bar stays put with a lock; only the finger's tap opens it (its pill has an icon, as the pill after it does,
        // so the pill keeps its size through the story: "the pill grows ... cannot happen")
        at(t0 + 700, () => { const b = dev.querySelector(".pb7"); b.style.boxShadow = "0 0 0 1.5px #4caf50"; b.insertAdjacentHTML("beforeend", `<span style="position:absolute;right:-3px;top:-6px;width:11px;height:11px;border-radius:50%;background:#4caf50;display:grid;place-items:center;animation:pop .2s">${ico7("lock", 7, "#000")}</span>`); toast7(dev, `${ico7("lock", 7, "#4caf50")} Stays a small bar`, "13%"); });
        at(t0 + 1500, () => { dev.querySelectorAll(".t7").forEach(e => e.remove()); fingerTo(f, W * .5, H - 12, 0); f.style.opacity = 0; requestAnimationFrame(() => { f.style.opacity = ""; fingerTo(f, W * .5, H - 12); }); });
        at(t0 + 1900, () => tapF(f));
        at(t0 + 2100, () => { f.classList.remove("show"); dev.querySelectorAll(".pb7").forEach(e => e.remove()); dev.insertAdjacentHTML("beforeend", panel(title, rows)); toast7(dev, `${ico7("toggle", 7, "#4caf50")} Opens on your tap`, "13%"); });
      }
    };
    at(350, () => fingerTo(f, W * .35, 36)); at(800, () => tapF(f));
    at(1050, () => { f.classList.remove("show"); openWatch(2, false); });
    popAct(1250, ["plist", "Playlist · 2 / 12"], "Road trip mix · 2 / 12", [1, 2, 4, 5].map(i => row7(i, "Video " + i)).join(""));
    at(4400, () => { dev.querySelectorAll(".pp7,.pb7,.cv7,.t7").forEach(e => e.remove()); pg.innerHTML = feed; });
    at(4600, () => fingerTo(f, W * .35, 78)); at(5000, () => tapF(f));
    at(5250, () => { f.classList.remove("show"); openWatch(1, true); });
    popAct(5450, ["chat", "Live chat"], "Live chat", chat7([[1, "ola", "so pretty"], [2, "mia", "green!!"], [3, "ken", "😍"], [4, "liv", "where is this?"], [5, "bo", "hi from Oslo"]]));
  };
  const [left, right] = box.querySelectorAll(".dev");
  story(left, sides[0][0]); story(right, sides[1][0]);
  at(4400, () => situation("2 · Then you open a live stream"));
  return `Stock panels jump open; set to ${sides.find(x => x[0] === true)[1]} they wait for your tap`;
});
// A long session with nobody touching the phone, shown as a run of videos with a clock.
SCN_HOLD.morphe_continue_watching_prompt = 5200;
scen("playback", "continue_watching_prompt", (box, v) => {
  situation("Autoplay runs for hours, nobody touches the phone"); // no blue line
  const vids = [[3, "Building a tiny cabin"], [2, "Night train to Bodø"], [4, "Lo-fi beats to relax"], [5, "Rain on a tin roof"]];
  box.innerHTML = device("port", pageRows(player7(3, `<span class="tm7" style="position:absolute;left:3px;bottom:3px;font-size:5.5px;background:rgba(0,0,0,.6);padding:0 3px;border-radius:3px">0:58</span><span class="pz7" style="position:absolute;left:0;bottom:0;height:2px;background:#f03;width:0"></span>`) + `<b class="tt7" style="font-size:7px">Building a tiny cabin</b><div class="run7" style="display:flex;gap:2px;align-items:center;font-size:5.5px;color:#aaa;white-space:nowrap;overflow:hidden">${ico7("clock", 7, "#aaa")}<span class="hrs7">0 h idle</span></div>` + next7(2, "Up next · Night train") + next7(4, "Up next · Lo-fi beats")));
  const dev = box.querySelector(".dev"), pv = dev.querySelector(".pg7 > div"), pz = dev.querySelector(".pz7"), hrs = dev.querySelector(".hrs7"), run = dev.querySelector(".run7");
  const play = (i, ms) => { const [art, t] = vids[i]; pv.style.background = ART[art]; dev.querySelector(".tt7").textContent = t; hrs.textContent = `${i + 1} h idle`; run.insertAdjacentHTML("beforeend", `<span style="width:7px;height:4px;border-radius:1px;background:${ART[art]};animation:pop .2s"></span>`); pz.style.transition = "none"; pz.style.width = "0"; void pz.offsetWidth; pz.style.transition = `width ${ms}ms linear`; pz.style.width = "100%"; };
  const prompt = (ghost) => `<div class="pr7" style="position:absolute;left:8px;right:8px;top:62%;background:#212121;border-radius:6px;padding:5px;font-size:6.5px;display:grid;gap:4px;z-index:5;animation:pop .25s;${ghost ? "color:#999;filter:grayscale(1);outline:1.5px dashed #888;outline-offset:1px" : ""}"><b>Video paused. Continue watching?</b><div style="text-align:right;color:#3ea6ff">Yes</div></div>`;
  play(0, 700);
  if (v === "DEFAULT") {
    at(800, () => play(1, 700));
    at(1600, () => { pz.style.transition = "none"; pz.style.width = "40%"; pv.style.filter = "brightness(.45)"; pv.insertAdjacentHTML("beforeend", `<span style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%)">${ico7("pause", 14)}</span>`); dev.insertAdjacentHTML("beforeend", prompt(false)); });
    at(2500, () => { hrs.textContent = "Paused"; run.style.color = "#ff6b6b"; });
    at(3200, () => toast7(dev, "Playback waits for you", "86%"));
  } else if (v === "DISABLED") {
    // the stock prompt tries to appear, gets crossed out, and the run of videos simply continues
    at(800, () => play(1, 700));
    at(1550, () => { dev.insertAdjacentHTML("beforeend", prompt(true)); });
    at(1850, () => x7(dev, dev.querySelector(".pr7")));
    at(2300, () => { dev.querySelectorAll(".pr7,.x7").forEach(e => { e.style.transition = "opacity .25s"; e.style.opacity = 0; }); play(2, 900); });
    at(2650, () => dev.querySelectorAll(".pr7,.x7").forEach(e => e.remove()));
    at(3250, () => play(3, 900));
    at(3500, () => { check7(dev, "Keeps playing"); dev.querySelector(".check7").style.top = "70%"; });
  } else {
    // no pause prompt; every handover shows the autoplay countdown first
    const cd = (t0, next) => {
      at(t0, () => { pz.style.transition = "none"; pz.style.width = "100%"; dev.insertAdjacentHTML("beforeend", `<div class="cd7" style="position:absolute;left:6px;right:6px;top:12px;background:rgba(0,0,0,.8);border-radius:5px;padding:4px;font-size:6px;z-index:5;display:flex;gap:4px;align-items:center;animation:pop .25s"><span class="rg7" style="width:12px;height:12px;border-radius:50%;border:1.5px solid #fff;display:grid;place-items:center;font-size:6px;font-weight:700">5</span><span style="flex:1">Up next</span><span style="color:#3ea6ff">Cancel</span></div>`); });
      [4, 3, 2, 1].forEach((n, i) => at(t0 + 150 + i * 150, () => { const r = dev.querySelector(".rg7"); if (r) r.textContent = n; }));
      at(t0 + 800, () => { dev.querySelectorAll(".cd7").forEach(e => e.remove()); play(next, 800); });
    };
    cd(800, 1); cd(2400, 2);
    at(4000, () => { check7(dev, "Never pauses"); dev.querySelector(".check7").style.top = "70%"; });
  }
  return v === "DEFAULT" ? "YouTube pauses and asks 'Continue watching?' (stock)" : v === "ALWAYS_COUNTDOWN" ? "No pause prompt; the autoplay countdown shows before every next video" : "No prompt at all: playback just keeps going";
});
SCN_HOLD.morphe_do_not_remember_loop_video = 3800;
scen("playback", "do_not_remember_loop_video", (box, on) => {
  box.innerHTML = device("port", watch7(`${part7(PARTS.player.loop, `<span class="lp7" style="position:absolute;right:3px;top:3px;width:12px;height:12px;border-radius:50%;background:rgba(62,166,255,.9);display:grid;place-items:center">${ico7("loop", 8, "#000")}</span>`, false, true)}<i class="lb7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033"></i><span class="le7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;width:20px;height:20px;border-radius:50%;background:rgba(0,0,0,.55);display:grid;place-items:center;opacity:0"></span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  const bar = dev.querySelector(".lb7"), mid = dev.querySelector(".le7"), run = (to, ms) => { bar.style.transition = `width ${ms * scStretch}ms linear`; bar.style.width = to; };
  at(300, () => fingerTo(f, W * .5, H * .45)); at(600, () => tapF(f));
  at(850, () => { f.classList.remove("show"); const v = dev.querySelector(".pg7 > div"); v.style.background = ART[2]; v.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 240, easing: "cubic-bezier(.4,0,.2,1)" }); const l = dev.querySelector(".lp7"); if (on) { l.style.background = "rgba(0,0,0,.5)"; flash7(l); } });
  // (no message: resetLoopButton only saves the loop as off and redraws the button's icon; the snackbar is the button tap's)
  // the next video plays to its end (the engine's weak check; only the pills told the sides apart): Off
  // loops it, back to the start with the loop sign; On lets it end, the replay button over the last frame
  at(900, () => run("100%", 1000));
  at(1950, () => {
    mid.innerHTML = ico7(on ? "play" : "loop", 12); mid.animate([{ opacity: 0, transform: "scale(.6)" }, { opacity: 1, transform: "scale(1.1)", offset: .6 }, { opacity: 1, transform: "none" }], { duration: 320 * scStretch, easing: "ease-out", fill: "forwards" });
    if (on) { dev.querySelector(".pg7 > div").style.filter = "brightness(.6)"; return; }
    bar.style.transition = "none"; bar.style.width = "0"; void bar.offsetWidth; run("40%", 900);
    dev.querySelector(".lp7").animate([{ transform: "scale(1)" }, { transform: "scale(1.35)" }, { transform: "scale(1)" }], { duration: 360 * scStretch, easing: "ease-out" });
    at(600, () => mid.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 250 * scStretch, fill: "forwards" }));
  });
  // Morphe (LoopVideoButton.resetLoopButton, run as each video starts): On saves loop as off for the new video;
  // Off leaves Morphe's saved loop state alone, so it stays on (not YouTube's stock behaviour: the loop is Morphe's)
  return ""; // no sentences under a redrawn animation (permanent)
});
// Morphe (ForceFullscreenLandscapePatch): on tablets and other large screens only (phones already open
// fullscreen in landscape), entering fullscreen turns the screen to landscape, and leaving it brings back
// the orientation it had before. Stock: a tablet held upright stays upright, the video letterboxed.
scen("fullscreen", "force_fullscreen_landscape", (box, on) => {
  situation("A tablet held upright: tapping fullscreen", true);
  box.innerHTML = device("port", playerArea(3));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth;
  at(300, () => fingerTo(f, W - 10, 44)); at(600, () => tapF(f));
  at(850, () => {
    f.classList.remove("show");
    if (on) turnTo(dev, "land", miniVideo(3));
    else devContent(dev, `<div style="position:absolute;inset:0;background:#000"></div><div style="position:absolute;left:0;right:0;top:50%;height:30%;translate:0 -50%;background:${ART[3]}"></div>`);
  });
  return on ? "Fullscreen turns the tablet's screen to landscape" : "Fullscreen stays upright: the video is letterboxed (stock)";
});
// Morphe (FullscreenPlaylistPanelPatch): on tablets, opening the playlist panel in fullscreen keeps
// fullscreen and shows the panel over the player. Stock: opening it leaves fullscreen first.
scen("fullscreen", "fullscreen_playlist_panel", (box, on) => {
  situation("A tablet in fullscreen: opening the playlist", true);
  const list = `<b style="font-size:6px">Road trip mix · 2 / 12</b>${[1, 2, 4, 5].map(i => `<div style="display:flex;gap:3px;align-items:center;font-size:5.5px"><span style="width:16px;height:9px;flex:none;background:${ART[i]}"></span>Video ${i}</div>`).join("")}`;
  box.innerHTML = device("land", `<div class="pv7" style="position:absolute;left:0;top:0;width:100%;height:100%;background:${ART[3]};transition:all .45s var(--ease)"></div><span style="position:absolute;right:6px;top:5px;z-index:2">${ico7("plist", 9)}</span>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pv = dev.querySelector(".pv7"); const W = dev.clientWidth;
  at(300, () => fingerTo(f, W - 9, 9)); at(600, () => tapF(f));
  at(850, () => {
    f.classList.remove("show");
    if (on) dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;right:0;top:0;bottom:0;width:40%;background:rgba(15,15,15,.92);padding:5px;display:grid;gap:3px;align-content:start;z-index:3;animation:slidein7 .35s var(--ease)">${list}</div>`);
    else {
      // out of fullscreen: the watch page, video top left, the playlist beside it
      Object.assign(pv.style, { width: "58%", height: "60%", left: "4px", top: "4px", borderRadius: "3px" });
      later(() => { dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;left:4px;top:calc(60% + 8px);font-size:6px"><b>Building a tiny cabin</b></div><div style="position:absolute;right:4px;top:4px;bottom:4px;width:36%;background:#1b1b1b;border-radius:3px;padding:4px;display:grid;gap:3px;align-content:start;animation:ghostin .3s">${list}</div>`); toast7(dev, "Left fullscreen", "84%"); }, 300);
    }
  });
  return on ? "The playlist opens over the fullscreen video" : "Opening the playlist leaves fullscreen (stock)";
});
// Chapters (the chip after the time) is drawn on Seekbar & gestures and Live chat replay (a fullscreen
// player button) on Fullscreen. Ask Gemini and Sync to video time live in panels no preview draws:
// the 'Ask about this video' panel (DescriptionComponentsFilter: the Gemini button in chat_footer) and
// the transcript, whose 'Sync to video time' button comes back after you scroll away from the playing line.
const panel7 = (title, body) => player7(3) + `<div style="margin:0 -6px -6px;background:#212121;border-radius:6px 6px 0 0;padding:5px;display:grid;gap:4px;font-size:6px"><div style="display:flex;align-items:center"><b style="flex:1;font-size:6.5px">${title}</b>${ico7("close", 7)}</div>${body}</div>`;
hidePage("description", "hide_ask_gemini_button", "", () => panel7("Ask about this video", `<div style="padding:3px 4px;border-radius:5px;background:#2c2c2c;line-height:1.3">This video shows a tiny cabin being built over one summer.</div>
  <div style="display:flex;gap:3px;flex-wrap:wrap">${chip7("Summarize")}${chip7("Tools used")}</div>
  <div style="display:flex;gap:3px;align-items:center"><span style="flex:1;padding:2px 4px;border-radius:6px;background:#2c2c2c;color:#aaa">Ask a question…</span></div>
  ${tgt7(`<div style="display:flex;gap:3px;align-items:center;justify-content:center;padding:2px;border-radius:6px;border:1px solid #444">${ico7("spark", 6)}Ask Gemini</div>`)}`));
hidePage("captions", "hide_sync_button", "", () => panel7("Transcript", ["0:12 · Today we start the roof", "0:31 · First the rafters go up", "0:48 · Then the boards, one by one", "1:05 · Time for the shingles"].map((t, n) => `<div style="color:${n === 1 ? "#fff" : "#aaa"}">${t}</div>`).join("") + tgt7(`<div style="justify-self:center;padding:2px 6px;border-radius:8px;background:#f1f1f1;color:#0f0f0f;width:max-content;margin:0 auto">Sync to video time</div>`)));
hidePage("comments", "hide_subscribers_community_guidelines", "Before posting in a channel's community", () => top7("Fjord & Timber", ["more"]) + tgt7(`<div style="padding:3px;border-radius:3px;background:#1b1b1b;font-size:6px">Please follow the community guidelines · Got it</div>`) + cmt7(2, "Love the roof!"));
// Hide tap and hold gradient (HideLayoutComponentsPatch, ShowControlsOnRelatedPanelDrag): while holding for 2x in fullscreen,
// sliding the finger up drags the "More videos" panel, which brings the player controls' top and bottom gradients in (the
// controls stay hidden). On returns before that: the slide shows no gradient. A plain hold shows none either way.
// A bright daytime video, so the dark gradients stand out (Dec 11, Max: "the gradient is not very visible").
const ART_DAY = "radial-gradient(circle at 78% 26%,#fff6c8 0 7%,rgba(255,246,200,0) 8%),linear-gradient(180deg,#8fcfff 0%,#d9f0ff 48%,#f4f9e8 58%,#a9d98a 62%,#6fb85a 100%)";
SCN_HOLD.morphe_hide_tap_and_hold_gradient = 3000;
scen("seekbar", "hide_tap_and_hold_gradient", (box, on) => {
  situation("Holding for 2×, then sliding up");
  const g = (side) => `<div class="hg7" style="position:absolute;left:0;right:0;${side}:0;height:38%;background:linear-gradient(${side === "top" ? "rgba(0,0,0,.75),transparent" : "transparent,rgba(0,0,0,.75)"});opacity:0;transition:opacity .25s"></div>`;
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART_DAY}"></div>${g("top")}${g("bottom")}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP);
  at(400, () => holdAt(f, W * .55, H * .8)); // (the hand stays clear of the 2x pill at the top)
  at(800, () => dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:6px;z-index:2">2× ▶▶</div>`));
  at(1300, () => { fingerTo(f, W * .55, H * .5, 500); if (!on) dev.querySelectorAll(".hg7").forEach(e => { e.style.opacity = 1; }); });
  at(2300, () => { f.classList.remove("hold", "show"); dev.querySelector(".toastin")?.remove(); dev.querySelectorAll(".hg7").forEach(e => { e.style.opacity = 0; }); });
  return "";
});
// Morphe (OnTheGoSheet): the player menu's On-the-go opens Morphe's own panel right under the video:
// a handle, "On-the-go" and ✕, the thumbnail, title and channel, a time bar, big previous / −10 /
// play-pause / +10 / next buttons, then audio mode (headset) and speed. Audio mode slides the panel up
// over the video. Stock: On-the-go is a Premium feature, so the item opens YouTube's Premium offer.
// The story: gear, the menu, On-the-go; Off opens the Premium offer, On opens the panel and stays on it. The
// panel fits the phone under the video, its big play button whole (the title on one line, a shorter thumbnail).
P.seekb = "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z";
P.seekf = "M12 5V1l5 5-5 5V7c-3.31 0-6 2.69-6 6s2.69 6 6 6 6-2.69 6-6h2c0 4.42-3.58 8-8 8s-8-3.58-8-8 3.58-8 8-8z";
P.headset = "M12 3a9 9 0 0 0-9 9v7a2 2 0 0 0 2 2h3v-8H5v-1a7 7 0 0 1 14 0v1h-3v8h3a2 2 0 0 0 2-2v-7a9 9 0 0 0-9-9z";
P.copy = "M16 1H4a2 2 0 0 0-2 2v14h2V3h12V1zm3 4H8a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h11a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2zm0 16H8V7h11v14z";
const seek7 = (dir, sz) => `<span style="position:relative;display:grid;place-items:center;width:${sz}px;height:${sz}px">${ico7(dir, sz)}<b style="position:absolute;left:50%;top:58%;transform:translate(-50%,-50%);font-size:${(sz * .3).toFixed(1)}px">10</b></span>`;
SCN_HOLD.morphe_on_the_go = 3200;
scen("playback", "on_the_go", (box, on) => {
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px">${pb7("gear", 9)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const menu = `<div class="fm7" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:6px 7px;display:grid;gap:6px;font-size:7.5px;z-index:4;animation:sheetup .25s var(--ease)">${menu7("tune", "Quality")}${menu7("speed", "Playback speed")}${menu7("gesture", "On-the-go", "og7", true)}${menu7("cc", "Captions")}</div>`;
  at(300, () => fingerTo(f, W - 7, 7)); at(600, () => tapF(f));
  at(800, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", menu); });
  at(1150, () => fingerOn(dev, f, dev.querySelector(".og7"), .27)); at(1450, () => { tapF(f); const o = dev.querySelector(".og7"); if (o) o.style.background = "rgba(255,255,255,.12)"; });
  if (!on) {
    at(1700, () => {
      f.classList.remove("show"); dev.querySelector(".fm7")?.remove();
      dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:8px 7px;display:grid;gap:5px;justify-items:center;text-align:center;z-index:4;animation:sheetup .3s var(--ease)"><b style="font-size:8.5px"><span style="color:#ff0033">▶</span> Premium</b><div style="font-size:7px;color:#ccc">On-the-go is part of YouTube Premium</div><span style="font-size:7px;font-weight:600;background:#3ea6ff;color:#000;border-radius:8px;padding:2px 9px">Try it free</span></div>`);
    });
    return "";
  }
  const pnl = `<div class="og8" data-part="" style="position:absolute;left:0;right:0;top:46px;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:3px 7px 6px;display:flex;flex-direction:column;gap:3px;z-index:4;transition:top .4s var(--ease);animation:sheetup .3s var(--ease)">
    <i style="width:14px;height:2px;border-radius:1px;background:#666;align-self:center"></i>
    <div style="display:flex;align-items:center"><b style="flex:1;font-size:8.5px">On-the-go</b>${ico7("close", 8)}</div>
    <i style="height:1px;background:#3a3a3a;margin:0 -7px"></i>
    <div class="th8" style="height:18px;border-radius:3px;background:${ART[3]};flex:none;transition:height .4s var(--ease)"></div>
    <div style="flex:none;min-width:0"><b style="display:block;font-size:7.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin</b><div style="font-size:6px;color:#aaa">Fjord &amp; Timber</div></div>
    <div style="margin-top:auto;font-size:6px">3:12 / 18:42</div>
    <div style="position:relative;height:2px;border-radius:1px;background:#555"><i style="position:absolute;left:0;top:0;bottom:0;width:17%;background:#ff0033"></i><i style="position:absolute;left:17%;top:50%;width:5px;height:5px;border-radius:50%;background:#ff0033;transform:translate(-50%,-50%)"></i></div>
    <div style="display:flex;align-items:center;justify-content:space-between;margin-top:3px">${ico7("prev", 9)}${seek7("seekb", 11)}<span class="pp8" style="width:21px;height:21px;border-radius:50%;background:rgba(255,255,255,.12);display:grid;place-items:center">${ico7("pause", 11)}</span>${seek7("seekf", 11)}${ico7("next", 9)}</div>
    <div style="display:flex;align-items:center;justify-content:center;gap:12px">${ico7("dl", 8)}<span class="am8 chg7">${ico7("headset", 8)}</span><b style="font-size:7px">1×</b>${ico7("queue", 8)}</div>
  </div>`;
  // the story ends on the panel ("not sure what's being shown": no taps on its buttons, no toasts)
  at(1700, () => { f.classList.remove("show"); dev.querySelector(".fm7")?.remove(); dev.insertAdjacentHTML("beforeend", pnl); });
  return "";
});
// Sanitize video subtitle: no animation
// Morphe's download item in the ⋮ menu of a video in the feed
const dlMenu7 = (icon, text) => `<div style="background:#212121;border-radius:6px 6px 0 0;padding:4px;display:grid;gap:1px">${item7("plist", "Save to playlist")}${tgt7(item7(icon, text))}${item7("share", "Share")}</div>`;
hidePage("feed", "feed_download_flyout_button", "", () => feed7(big7(3, "Building a tiny cabin")) + `<div style="margin:0 -6px -6px">${dlMenu7("dl", "Download with your app")}</div>`, { invert: true });
// Download in Shorts menu: the live Shorts menu sheet shows it (stories/shorts.js SHORTS_SHEET), as on the phone
scen("miniplayer", "seek_notification_media_prev_next", (box, on) => {
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;background:#1b1b1b"></div><div style="position:absolute;left:4px;right:4px;top:10px;padding:4px;border-radius:6px;background:#2a2a2a;font-size:6px;display:grid;gap:3px"><b>Building a tiny cabin</b><div style="display:flex;justify-content:space-around" class="nb7"></div></div>`);
  const dev = box.querySelector(".dev");
  at(300, () => { dev.querySelector(".nb7").innerHTML = (on ? ["prev", "pause", "next"] : ["prev", "pause", "next"]).map((n, i) => `<span style="display:grid;justify-items:center;font-size:5px">${ico7(n, 9)}${on && i !== 1 ? (i ? "+10 s" : "−10 s") : ""}</span>`).map((h, i) => (i === 1 ? h : part7(PARTS.notification.prevNext, h, false, true))).join(""); });
  return on ? "Previous and next seek back and forward instead" : "Previous and next change the video (stock)";
});
// Morphe: YouTube leaves 1440p and 4K out of the download qualities when it decides this device can't
// play them; the setting offers them anyway (nothing to do with Premium)
scen("playback", "download_force_4k", (box, on) => {
  situation("Downloading on a phone YouTube rates below 4K");
  const q = t => `<div>${t}</div>`, extra = t => `<div class="new7" style="color:#3ea6ff">${t}</div>`;
  box.innerHTML = device("port", pageRows(player7(3) + `<div style="background:#212121;border-radius:5px;padding:4px;display:grid;gap:2px;font-size:6.5px"><b>Download quality</b>${q("360p")}${q("720p")}${q("1080p")}${on ? extra("1440p") + extra("2160p (4K)") : `<div style="color:#777">1440p and 4K not offered</div>`}</div>`));
  return "";
});
// Morphe (LiveChatTranslatePatch): a row becomes "author original (translation)" (or the translation
// only, or the translation first, per the style setting); the translation takes the custom colour
// (#38BDF8 unless changed) and can be bold; an optional copy icon at the end copies the message.
// One chat, drawn large, shared by the translation setting and its sub-settings.
// short lines: with its translation each message has to fit the phone (the last one ran out of it)
const LC_MSGS = [[1, "yuki", "綺麗！", "Pretty!"], [2, "lars", "Så fint!", "So nice!"], [3, "ana", "¡Qué bonito!", "Lovely!"]];
const cssColor = c => { c = String(c || ""); return /^#[0-9a-f]{8}$/i.test(c) ? colCss(c) : c; }; // (anything else as it is: "", rgb(), a name)
// Morphe 2.9's Translated text color (ChatTranslator.getTextColor): one list in place of the switch and its color. none:
// the message's own color, custom: the color chosen with the list, else the color itself
const lcPick = v => v === "none" ? "" : cssColor(v === "custom" ? V("morphe_live_chat_translate_color") || "#38BDF8" : v);
function lcChat(o = {}) {
  const tr = !!o.tr, bold = o.bold ?? !!V("morphe_live_chat_translate_bold"), copy = o.copy ?? !!V("morphe_live_chat_translate_copy_button");
  const list = o.pick ?? (PREF.morphe_live_chat_translate_text_color && o.color === undefined ? V("morphe_live_chat_translate_text_color") : null);
  const color = list != null ? lcPick(String(list)) : (o.color ?? !!V("morphe_live_chat_translate_use_color")) ? cssColor(o.hex || V("morphe_live_chat_translate_color") || "#38BDF8") : "";
  const style = String(o.style ?? V("morphe_live_chat_translate_style") ?? "ORIGINAL_AND_TRANSLATED");
  return `<div class="lc7" style="display:grid;gap:6px">${LC_MSGS.map(([c, n, orig, t]) => {
    const tt = `<span class="lt8" style="${color ? `color:${color};` : ""}${bold ? "font-weight:700;" : ""}">${style === "TRANSLATED_ONLY" ? t : `(${t})`}</span>`;
    const og = `<span class="lo8">${orig}</span>`; // (the original words, which the style story moves)
    const msg = !tr ? og : style === "TRANSLATED_ONLY" ? tt : style === "TRANSLATED_AND_ORIGINAL" ? `${tt} ${og}` : `${og} ${tt}`;
    return `<div style="display:flex;gap:4px;font-size:8px;line-height:1.35"><span style="width:10px;height:10px;border-radius:50%;background:${AV[c]};flex:none"></span><span><b style="color:#aaa;font-weight:500">${n}</b> ${msg}${tr && copy ? ` <span class="cp8" style="display:inline-grid;vertical-align:-1px">${ico7("copy", 8, "#aaa")}</span>` : ""}</span></div>`;
  }).join("")}</div>`;
}
const lcPage = chat => device("port", pageRows(player7(5, `<span style="position:absolute;left:3px;top:3px;font-size:5px;background:#f03;padding:0 3px;border-radius:2px">LIVE</span>`) + `<b style="font-size:7.5px">Live chat</b>` + chat));
scen("comments", "live_chat_translate", (box, on) => {
  situation("Live chat in other languages");
  box.innerHTML = lcPage(lcChat());
  const dev = box.querySelector(".dev");
  at(800, () => { if (!on) return; const c = dev.querySelector(".lc7"); c.outerHTML = lcChat({ tr: true }); dev.querySelector(".lc7").animate([{ opacity: .3 }, { opacity: 1 }], { duration: 300 }); });
  return ""; // the chat with and without its translations says it
});
// Translation style: the chat arrives in its own languages and each message turns into the chosen style, the
// translation gliding in where that style puts it (it only flashed the preview). Each style moves
// differently (the first and last looked the same): "Original (translated)" adds the translation
// after the words, which stay put; "(Translated) original" slides it in in front, pushing the words to the
// right; "Translated only" lifts the words away as the translation takes their place.
scen("comments", "live_chat_translate_style", (box, v) => {
  const style = String(v || "ORIGINAL_AND_TRANSLATED");
  box.innerHTML = lcPage(lcChat());
  const dev = box.querySelector(".dev");
  at(700, () => {
    const c = dev.querySelector(".lc7"), k = dev.getBoundingClientRect().width / dev.offsetWidth || 1;
    const was = [...c.children].map(row => ({ top: row.getBoundingClientRect().top, html: row.children[1] ? row.children[1].outerHTML : "" }));
    c.outerHTML = lcChat({ tr: true, style });
    const n = dev.querySelector(".lc7"), ease = "cubic-bezier(.2,.9,.25,1)";
    const go = (e, kf, o) => { e.style.position = "relative"; return e.animate(kf, { easing: ease, fill: "backwards", ...o }); }; // (relative offsets: the words keep wrapping as Morphe's do)
    [...n.children].forEach((row, i) => {
      const tt = row.querySelector(".lt8"), og = row.querySelector(".lo8"), w = was[i], delay = i * 140, ts = row.children[1];
      if (!tt || !w || !ts) return;
      // the rows make room for the longer messages together, gliding rather than jumping (one by one they ran into
      // each other)
      const dy = (w.top - row.getBoundingClientRect().top) / k;
      if (Math.abs(dy) > .5) row.animate([{ transform: `translateY(${dy}px)` }, { transform: "none" }], { duration: 460, easing: ease });
      // the original words leave from where they were: the message as it was, laid over the new one with the same
      // width (so it wraps the same), only its words showing
      let g = null;
      if (style !== "ORIGINAL_AND_TRANSLATED") {
        row.style.position = "relative";
        const h = document.createElement("div"); h.innerHTML = w.html; g = h.firstElementChild; g.classList.add("lg8");
        g.style.cssText = `position:absolute;left:${ts.offsetLeft}px;top:${ts.offsetTop}px;width:${row.clientWidth - ts.offsetLeft}px;pointer-events:none`;
        g.querySelectorAll(":scope > :not(.lo8)").forEach(e => { e.style.visibility = "hidden"; });
        row.appendChild(g);
      }
      if (style === "TRANSLATED_ONLY") { // the words lift away as the translation rises into their place
        g.animate([{ opacity: 1, transform: "none", filter: "blur(0)" }, { opacity: 0, transform: "translateY(-5px)", filter: "blur(1.5px)" }], { duration: 380, delay, easing: "ease-in", fill: "both" }).onfinish = () => g.remove();
        go(tt, [{ opacity: 0, top: "5px" }, { opacity: 1, top: "0px" }], { duration: 420, delay: delay + 120 });
      } else if (style === "TRANSLATED_AND_ORIGINAL") { // the translation comes in in front and pushes the words on
        g.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "translateX(14px)" }], { duration: 300, delay, easing: "ease-in", fill: "both" }).onfinish = () => g.remove();
        go(tt, [{ opacity: 0, left: "-12px" }, { opacity: 1, left: "0px" }], { duration: 460, delay });
        if (og) go(og, [{ opacity: 0, left: "-8px" }, { opacity: 1, left: "0px" }], { duration: 420, delay: delay + 200 });
      } else // the words stay put and the translation follows them in
        go(tt, [{ opacity: 0, left: "12px" }, { opacity: 1, left: "0px" }], { duration: 460, delay: delay + 80 });
    });
  });
  return "";
});
scen("comments", "live_chat_translate_bold", (box, on) => {
  // drawn with its weight from the first frame (it used to turn bold 0.7 s in, which read as lag)
  box.innerHTML = lcPage(lcChat({ tr: true, bold: on }));
  const dev = box.querySelector(".dev");
  at(150, () => { if (on) dev.querySelectorAll(".lt8").forEach(e => e.animate([{ opacity: .45 }, { opacity: 1 }], { duration: 300 })); });
  return ""; // the drawn chat says it; no caption
});
scen("comments", "live_chat_translate_use_color", (box, on) => {
  box.innerHTML = lcPage(lcChat({ tr: true, color: on }));
  const dev = box.querySelector(".dev");
  at(150, () => { if (on) dev.querySelectorAll(".lt8").forEach(e => e.animate([{ opacity: .45 }, { opacity: 1 }], { duration: 300 })); });
  return ""; // the drawn chat says it; no caption
});
// the colour itself: the translated chat in it, redrawn at once while the colour is picked (the
// preview showed the comments sheet, without any live chat, so the colour could not be followed)
scen("comments", "live_chat_translate_color", (box, v) => {
  box.innerHTML = lcPage(lcChat({ tr: true, color: true, hex: v }));
  return "";
});
scen("comments", "live_chat_translate_copy_button", (box, on) => {
  box.innerHTML = lcPage(lcChat({ tr: true, copy: on }));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  if (on) {
    at(500, () => { const c = dev.querySelector(".cp8"), d = dev.getBoundingClientRect(), r = c.getBoundingClientRect(), k = d.width / dev.offsetWidth; fingerTo(f, (r.left + r.width / 2 - d.left) / k, (r.top + r.height / 2 - d.top) / k); });
    at(900, () => tapF(f));
    at(1100, () => { f.classList.remove("show"); toast7(dev, `${ico7("copy", 7)} Copied`, "58%"); });
  }
  return on ? "A copy icon after each message copies it" : "No copy icon (stock)";
});
// Loop count: Morphe adds "Loop count" beside "Loop video" in the player's More menu, to choose how
// many times the video plays before the next one. The menu opens, the entry is tapped, the video plays
// its three rounds and the next video starts. (It used to be a counter appearing out of nowhere.)
SCN_HOLD.morphe_loop_count = 4600;
// LoopCountPatch / LoopCountFlyoutButton: with Loop video on, the More menu shows Loop count as a stepper (− 3 +);
// the video plays that many times and then the next one starts. Off, Loop video repeats it endlessly. No counter
// is drawn on the video (Morphe draws none).
scen("playback", "loop_count", (box, on) => {
  box.innerHTML = device("port", watch7(`<i class="pb7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033"></i>`));
  const dev = box.querySelector(".dev"), th = dev.querySelector(".pb7").parentElement, pb = dev.querySelector(".pb7");
  const step = `<span style="margin-left:auto;display:inline-flex;gap:4px;align-items:center;padding:0 4px;border-radius:6px;background:#333">−<b>3</b>+</span>`;
  at(200, () => { sheet7(dev, part7(PARTS.menu.loop, `<div style="display:flex;gap:5px;align-items:center">${ico7("loop")}Loop video<span style="margin-left:auto;color:#3ea6ff">On</span></div>`) + (on ? `<div class="new7" style="display:flex;gap:5px;align-items:center">${ico7("loop")}Loop count${step}</div>` : "") + menu7("speed", "Playback speed")); });
  at(1300, () => dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()));
  const play = (t, i) => { at(t, () => { pb.style.transition = "none"; pb.style.width = "0"; }); at(t + 40, () => { pb.style.transition = "width .7s linear"; pb.style.width = "100%"; }); };
  [0, 1, 2].forEach(i => play(1400 + i * 800, i));
  at(3800, () => { pb.style.transition = "none"; pb.style.width = "0"; if (on) th.style.background = ART[2]; });
  if (!on) play(3800, 3);
  return "";
});
// VoiceOverTranslationButton (checked against Morphe's code, "verify the animation shows elements in
// accordance to morphe code"): the setting adds a button to the player's BOTTOM button row (addPlayerBottomButton, the
// row of Copy video link and the other Morphe buttons, left of fullscreen), drawn like those buttons; its icon is at half
// strength while no translation plays (setImageAlpha 128) and full once a tap turns the spoken translation on (255).
// Tap and hold opens its quick settings (VOTBottomSheet), not shown here. Off: no button. CC and settings stay stock.
scen("playback", "vot_enabled", (box, on) => {
  const vb = on ? `<span class="vb7" style="width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.45);display:grid;place-items:center;transition:transform .2s">${ico7("translate", 7)}</span>` : "";
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:3px;align-items:center">${vb}${pb7("full", 8)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".vb7");
  if (!on) return "";
  const ic = b.querySelector("svg"); ic.style.opacity = .5; ic.style.transition = "opacity .25s";
  b.classList.add("new7");
  at(900, () => fingerOn(dev, f, b, .3)); at(1250, () => { tapF(f); b.style.transform = "scale(.88)"; });
  at(1450, () => { f.classList.remove("show"); b.style.transform = ""; ic.style.opacity = 1; });
  return "";
});
// Time adjustment step (DeArrow). As Morphe draws it (DeArrowVoteDialog.showNewThumbnailDialog, checked Dec 1 when
// checked against Morphe's code): the "New thumbnail" dialog asks "Submit the frame at 1:30.00
// as a thumbnail?" over a copy of the frame, with four buttons, -1 s, -step, +step and +1 s (the outer ones always a
// second, the inner ones this setting, labelled like "+0.1 s"), then Cancel and Submit. A tap seeks the video: the
// time in the question changes at once and the frame shown is copied again 400 ms later
// (FRAME_STEP_COPY_DELAY_MILLISECONDS). The finger taps the inner + twice and the inner - once.
SCN_HOLD.morphe_dearrow_vote_time_step = 2600;
scen("dearrow", "dearrow_vote_time_step", (box, v) => {
  const step = Math.max(1, Math.round(Number(v) || 100));
  const lab = ms => `${ms < 0 ? "-" : "+"}${String(+(Math.abs(ms) / 1000).toFixed(3))} s`; // (DecimalFormat "+0.###;-0.###")
  const btn = (s, ms) => `<span class="ta7" data-s="${s}" style="flex:1 1 0;min-width:0;text-align:center;padding:2px 0;border-radius:6px;background:#3a3a3a;font-size:5px;white-space:nowrap">${lab(ms)}</span>`;
  const frame = `<div class="fr7" style="height:28px;border-radius:3px;background:${ART[2]};position:relative;overflow:hidden"><i class="fs7" style="position:absolute;top:7px;left:30%;width:14px;height:14px;border-radius:50%;background:rgba(255,255,255,.75);transition:left .25s var(--ease)"></i></div>`;
  box.innerHTML = device("port", pageRows(player7(2) + `<div style="${DLG7_BOX};top:auto;bottom:6px;animation:none;gap:4px">
    <b style="font-size:6.5px">New thumbnail</b><div class="tq7" style="font-size:5.5px;line-height:1.3;color:#ddd"></div>${frame}
    <div style="display:flex;gap:2px">${btn("m1", -1000)}${btn("minus", -step)}${btn("plus", step)}${btn("p1", 1000)}</div>
    <div style="display:flex;gap:4px;justify-content:flex-end;font-size:5.5px;margin-top:2px"><span style="color:#aaa">Cancel</span><b style="color:#3ea6ff">Submit</b></div></div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), tq = dev.querySelector(".tq7"), fs = dev.querySelector(".fs7");
  const B = s => dev.querySelector(`.ta7[data-s="${s}"]`);
  const fmt = ms => `${Math.floor(ms / 60000)}:${(ms % 60000 / 1000).toFixed(2).padStart(5, "0")}`; // (formatTime: m:ss.ss)
  let ms = 90000, n = 0;
  const ask = () => { tq.textContent = `Submit the frame at ${fmt(ms)} as a thumbnail?`; };
  const copy = () => { fs.style.left = `calc(30% + ${Math.max(-26, Math.min(26, (ms - 90000) * .06))}px)`; }; // the frame copied again
  ask();
  const tap = (t0, s) => {
    at(t0, () => fingerOn(dev, f, B(s), .5, .5, 250));
    at(t0 + 330, () => { tapF(f); B(s).animate([{ scale: 1 }, { scale: .85, offset: .4 }, { scale: 1 }], { duration: 280, easing: "ease-out" }); ms += s === "plus" ? step : -step; ask(); const me = ++n; later(() => { if (me === n) copy(); }, 400); });
  };
  tap(60, "plus"); tap(760, "plus"); tap(1460, "minus");
  at(2100, () => f.classList.remove("show"));
  return "";
});
// Extract video frame from (DeArrowPatch.ThumbnailStillTime): the still capture YouTube builds into every video,
// image 1, 2 or 3, taken a quarter, half or three quarters of the way in. The video's frames run along the top
// with its seekbar under them and the three capture points marked; the playhead goes to the chosen one, and that
// frame flies into the video's thumbnail below (the setting had no animation). No sentences.
SCN_HOLD.morphe_dearrow_thumbnail_stills_time = 2200;
const STILL_AT = { BEGINNING: .25, MIDDLE: .5, END: .75 };
scen("dearrow", "dearrow_thumbnail_stills_time", (box, v) => {
  const pos = STILL_AT[v] ?? .5, N = 8, idx = Math.min(N - 1, Math.floor(pos * N)), col = ART[idx % ART.length];
  const strip = `<div class="fs8" style="display:flex;gap:1px;height:22px;border-radius:3px;overflow:hidden">${Array.from({ length: N }, (_, i) => `<i style="flex:1;background:${ART[i % ART.length]};opacity:.5;transition:opacity .25s"></i>`).join("")}</div>`;
  const bar = `<div style="position:relative;height:8px;margin-top:2px"><div style="position:absolute;left:0;right:0;top:3px;height:2px;border-radius:1px;background:rgba(255,255,255,.25)"></div>${Object.values(STILL_AT).map(x => `<i style="position:absolute;left:${x * 100}%;top:1px;width:1.5px;height:6px;margin-left:-.75px;background:${x === pos ? "#fff" : "rgba(255,255,255,.4)"}"></i>`).join("")}<i class="sd8" style="position:absolute;left:0;top:1px;width:6px;height:6px;margin-left:-3px;border-radius:50%;background:#ff0033;transition:transform ${700 * scStretch}ms var(--ease)"></i></div>`;
  const card = `<div style="display:grid;gap:4px;margin-top:10px"><div class="th8" style="aspect-ratio:16/9;border-radius:5px;background:#2a2a2a"></div><div style="display:flex;gap:4px;align-items:flex-start"><span style="width:10px;height:10px;border-radius:50%;background:${AV[1]};flex:none"></span><div style="display:grid;gap:3px;flex:1"><i style="display:block;height:5px;width:90%;border-radius:2px;background:#eee"></i><i style="display:block;height:4px;width:55%;border-radius:2px;background:#666"></i></div></div></div>`;
  box.innerHTML = device("port", pageRows(strip + bar + card));
  const dev = box.querySelector(".dev"), sd = dev.querySelector(".sd8"), th = dev.querySelector(".th8"), cell = dev.querySelectorAll(".fs8 i")[idx];
  at(200, () => { sd.style.transform = `translateX(${pos * sd.parentElement.clientWidth}px)`; });
  at(950, () => {
    cell.style.opacity = 1;
    // the frame's copy flies into the thumbnail (transform only). The copy is the thumbnail's own size and shape,
    // shrunk onto the frame at the start: drawn at the frame's size and stretched, its picture and corners were
    // stretched too and shifted when the thumbnail took over (the colour inside the square shifts in the
    // last frames)
    const k = devScale(dev), d = dev.getBoundingClientRect(), a = cell.getBoundingClientRect(), b = th.getBoundingClientRect();
    const x = (b.left - d.left) / k - dev.clientLeft, y = (b.top - d.top) / k - dev.clientTop, w = b.width / k, h = b.height / k;
    const fly = document.createElement("div");
    fly.style.cssText = `position:absolute;left:${x}px;top:${y}px;width:${w}px;height:${h}px;background:${col};border-radius:${getComputedStyle(th).borderRadius};z-index:3;transform-origin:0 0;transform:translate(${(a.left - b.left) / k}px,${(a.top - b.top) / k}px) scale(${a.width / b.width},${a.height / b.height});transition:transform ${450 * scStretch}ms var(--ease)`;
    dev.appendChild(fly); void fly.offsetWidth;
    fly.style.transform = "none";
    later(() => { th.style.background = col; fly.remove(); }, 470 * scStretch);
  });
  return "";
});
hidePage("dearrow", "dearrow_connection_toast", "DeArrow can't reach its server", () => feed7(big7(3, "Building a tiny cabin")) + tgt7(`<div style="padding:3px 5px;border-radius:8px;background:#323232;font-size:6px;text-align:center">DeArrow is temporarily unavailable</div>`), { invert: true, shown: "A toast tells you when DeArrow is down", hidden: "Fails silently" });

// Narrow navigation buttons: the bar spread over the width beside the bar drawn together. (The single
// preview flipped between both without saying which was which.)
SCN_HOLD.morphe_narrow_navigation_buttons = 1800;
scen("nav", "narrow_navigation_buttons", (box, on) => {
  const tabs = [["home", "Home"], ["shorts", "Shorts"], ["plus", ""], ["subs", "Subs"], ["you", "You"]];
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(2, "Night train"))) + part7(PARTS.app.navBar, `<div class="chg7" style="position:absolute;left:0;right:0;bottom:0;height:19px;background:#0f0f0f;border-top:1px solid #222;display:flex;justify-content:center;align-items:center">${barNow(NAV_ORDER, tabs.map(([n, t]) => [n, `<span class="nb7" style="display:grid;justify-items:center;gap:1px;font-size:4.5px;line-height:1;flex:1 1 0;min-width:0;transition:flex .52s var(--ease)">${ico7(tab7(n), 8)}<span>${tabName7(t)}</span></span>`])).join("")}</div>`, true, true)); // (the bar is the story's subject: lent when hidden, its buttons as the settings leave them)
  // Nov 24 (broken): 16 px buttons filled nearly the whole 92 px bar, so both sides looked the same.
  // The narrow side starts spread like stock and its buttons pull together to the middle, leaving
  // clear space at both ends.
  // four plays per loop and 15% faster than v146: body 1800 ms (4 runs, stretch 1.3), the
  // pull starts at 320 x 1.3 = 416 ms (was 480) and takes .52 s (was .6)
  if (on) at(320, () => box.querySelectorAll(".nb7").forEach(e => { e.style.flex = "0 0 14px"; }));
  return ""; // no sentences: the bars say it
});
// Ghost mode's two icons (ghostplay/drawable): off, an outlined ghost crossed out (morphe_ghost_play_button_off); on, the
// filled ghost with its eyes cut out (morphe_ghost_play_button_on, ico7("ghost"))
const ghostOff7 = (s = 8) => `<svg viewBox="0 0 24 24" width="${s}" height="${s}" fill="none" stroke="#fff" stroke-linecap="round" style="display:block"><path stroke-width="1.65" d="M12 3.2C7.8 3.2 4.4 6.6 4.4 10.8v8c0 .56.64.88 1.08.54L7.5 17.8c.33-.26.8-.26 1.13 0l1.8 1.42c.33.26.8.26 1.14 0l1.8-1.42c.33-.26.8-.26 1.13 0l2.02 1.54c.44.34 1.08.02 1.08-.54v-8C19.6 6.6 16.2 3.2 12 3.2z"/><path stroke-width="1.5" d="M8.5 11.2c.45.6 1.35.6 1.8 0M13.7 11.2c.45.6 1.35.6 1.8 0"/><path stroke-width="1.8" d="M3.5 20.5L20.5 3.5"/></svg>`;
const ghostIco7 = (on, s = 8) => on ? ico7("ghost", s) : ghostOff7(s);
// GhostPlayButton (PlayerOverlayButton.addButton): a ghost toggle in the player's bottom button row, beside the other
// Morphe buttons and left of fullscreen, its icon showing whether this video is in Ghost mode. A TAP switches it
// (GhostPlayPatch.toggleFromPlayerButton: Ghost mode on, the icon turns to the filled ghost and the snackbar says "Ghost
// mode ON — videos will not affect history or recommendations"); a HOLD opens its quick controls (GhostHistoryDialog
// .showQuickMenu, with a long-press buzz): titled Ghost mode, the power card (Ghost mode active · On), Timed Ghost mode, and
// All settings / Close. the hold must be animated; then: the tap too, and the icon seen from the start (it was
// a 7 px icon in a dark dot: now the row's size, marked from the first frame). Off: no button.
// (review 3): a wait, the press, a wait, then the press and hold, each in clear view; the snackbar at the bottom
// (it covered the button, so the hold was hidden under it). Review 4: the snackbar lower still, and the hold's own pill.
SCN_HOLD.morphe_ghost_play_player_button = 4600;
scen("player", "ghost_play_player_button", (box, on) => {
  situation("Tapping, then holding the player's ghost button");
  const gb = on ? `<span class="gb7 new7" style="display:grid;place-items:center;width:10px;height:10px">${ghostIco7(false, 9)}</span>` : "";
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:4px;align-items:center">${gb}${pb7("full", 8)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".gb7");
  if (!on) return "";
  at(0, () => {}); // the opening wait is part of the story (LEAD_MS trims a late first step)
  at(800, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  at(1300, () => tapF(f));
  at(1400, () => { b.innerHTML = ghostIco7(true, 9); b.animate([{ transform: "translateY(0)" }, { transform: "translateY(-2px) rotate(-6deg)", offset: .35 }, { transform: "translateY(.5px)", offset: .7 }, { transform: "none" }], { duration: 400 * scStretch }); toast7(dev, "Ghost mode ON — videos will not affect history or recommendations", "90%"); const t = dev.querySelector(".toastin.t7"); if (t) { t.dataset.stay = ""; t.style.maxWidth = "96%"; t.style.fontSize = "calc(var(--pill7) / var(--dsc, 1.7) * .85)"; t.style.top = "90%"; keepPillIn(t); } }); // placed again at its own size
  at(1700, () => f.classList.remove("show"));
  at(2700, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  at(3100, () => f.classList.add("hold"));
  at(3900, () => { buzz(dev, true); f.classList.remove("hold", "show"); dev.querySelectorAll(".toastin").forEach(t => t.remove()); dev.insertAdjacentHTML("beforeend", ghostQuick7("On")); dev.querySelector(".dlg7").style.top = "2%"; // high, in the kept top of the phone
    // the hold gets its black info pill too, under the quick controls
    dev.insertAdjacentHTML("beforeend", `<div class="toastin qc8" data-stay style="top:90%;z-index:7">Quick controls</div>`); keepPillIn(dev.querySelector(".qc8")); });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { cssColor, ghostIco7, lcChat, lcPage, watch7 };
expose({
  ART_DAY: () => ART_DAY,
  LC_MSGS: () => LC_MSGS,
  STILL_AT: () => STILL_AT,
  cssColor: () => cssColor,
  dlMenu7: () => dlMenu7,
  ghostIco7: () => ghostIco7,
  ghostOff7: () => ghostOff7,
  lcChat: () => lcChat,
  lcPage: () => lcPage,
  lcPick: () => lcPick,
  panel7: () => panel7,
  seek7: () => seek7,
  watch7: () => watch7,
});
