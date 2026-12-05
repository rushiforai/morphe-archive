"use strict";
// Stories: playback.
import "./screens.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { P, esc, ART, AV, def, CAT, V } from "../core.js";
import { SCN_HOLD, scen, duo7, device, playerArea, devScale, scStretch, situation, buzz, later, at, KEEP, fingerTo,
  tapF, miniSeek, miniTime, miniVideo } from "./kit.js";
import { vfxEffects } from "./version.js";
import { keepPillIn, devContent, turnTo } from "./fullscreen.js";
import { duoValues } from "./section-order.js";
import { pageRows, cmt7, toast7, sheet7, DLG7_BOX, midOf } from "../demos/more.js";
import { ico7, top7, row7, big7, item7, chip7, chips7, tgt7, short7, sheetRows, x7, check7, fingerOn, hidePage, feed7,
  search7, player7, chat7 } from "./kit-more.js";
import { homeScreen7, ghostQuick7 } from "./screens.js";

// ---------- Playback
const watch7 = (inner = "") => pageRows(player7(3, inner) + `<b style="font-size:7px">Building a tiny cabin</b>` + row7(2, "Up next · Night train") + row7(4, "Up next · Lo-fi beats"));
scen("playback", "autoplay_control", (box, on) => {
  situation("A video ends");
  // the button is a text button in the player's bottom row, beside fullscreen (Morphe: AutoplayControlPatch adds it with
  // addPlayerBottomButton, AutoplayButton shows the mode as text; Max, round 10: found by reading Morphe's code)
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span><div class="ap7" style="position:absolute;right:3px;bottom:5px;display:flex;gap:3px;align-items:center;font-size:5.5px">${on ? `<span class="new7 pl7" style="padding:1px 3px;border-radius:5px;background:rgba(0,0,0,.6)">Auto</span>` : ""}${ico7("full", 8)}</div>`));
  const dev = box.querySelector(".dev");
  toast7(dev, on ? "No suggested video starts" : "Next video starts automatically", "86%"); // (a suggested video never plays: Morphe's rule; two lines at most, the engine's pill-lines check)
  return on ? "A player button and a rule decide what plays next" : "YouTube decides (stock)";
});
scen("playback", "disable_playlist_autoplay", (box, on) => {
  situation("End of a video in a playlist");
  box.innerHTML = device("port", pageRows(player7(3, `<span class="cd7 toastin" style="top:50%;translate:0 -50%;white-space:nowrap">Next in 5</span>`) + `<b class="pl8" style="font-size:6.5px">Road trip mix · 2 / 12</b>` + row7(2, "Night train") + row7(4, "Lo-fi beats")));
  const dev = box.querySelector(".dev"), cd = dev.querySelector(".cd7");
  // every second shows, down to 1, 10% quicker than one step per 300 ms (Max, Nov 23)
  [4, 3, 2, 1].forEach((n, i) => at(360 + i * 270, () => { cd.textContent = "Next in " + n; }));
  at(1440, () => { cd.innerHTML = on ? `${ico7("pause", 7)} Stopped` : `${ico7("play", 7)} Playing 3 / 12`; if (!on) dev.querySelector(".pl8").textContent = "Road trip mix · 3 / 12"; });
  return on ? "Playlists stop after each video" : "Playlists play on (stock)";
});
// Two acts (playlist, then live stream), stock and patched side by side whatever the switch is set to.
// Stock: the panel jumps up on its own and buries the page. On: it waits as a small bar until tapped.
SCN_HOLD.morphe_disable_player_popup_panels = 8400;
scen("playback", "disable_player_popup_panels", (box) => {
  situation("1 · You open a video from a playlist"); // no blue line (Max, Nov 20)
  const desc = `<div class="ds7" style="display:grid;gap:3px"><b style="font-size:7px" class="tt7">Night train to Bodø</b><div style="display:flex;gap:3px">${chip7("Like")}${chip7("Share")}${chip7("Save")}</div><div style="font-size:6px;color:#aaa">Comments 312</div>${chat7([[1, "ola", "this view!"], [2, "mia", "take me there"], [3, "ken", "pure calm"]])}</div>`;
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
        // so the pill keeps its size through the story: Max, round 7.5, "the pill grows ... cannot happen")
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
  situation("Autoplay runs for hours, nobody touches the phone"); // no blue line (Max, Nov 20)
  const vids = [[3, "Building a tiny cabin"], [2, "Night train to Bodø"], [4, "Lo-fi beats to relax"], [5, "Rain on a tin roof"]];
  box.innerHTML = device("port", pageRows(player7(3, `<span class="tm7" style="position:absolute;left:3px;bottom:3px;font-size:5.5px;background:rgba(0,0,0,.6);padding:0 3px;border-radius:3px">0:58</span><span class="pz7" style="position:absolute;left:0;bottom:0;height:2px;background:#f03;width:0"></span>`) + `<b class="tt7" style="font-size:7px">Building a tiny cabin</b><div class="run7" style="display:flex;gap:2px;align-items:center;font-size:5.5px;color:#aaa;white-space:nowrap;overflow:hidden">${ico7("clock", 7, "#aaa")}<span class="hrs7">0 h idle</span></div>` + row7(2, "Up next · Night train") + row7(4, "Up next · Lo-fi beats")));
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
  box.innerHTML = device("port", watch7(`<span class="lp7" style="position:absolute;right:3px;top:3px;width:12px;height:12px;border-radius:50%;background:rgba(62,166,255,.9);display:grid;place-items:center">${ico7("loop", 8, "#000")}</span><i class="lb7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033"></i><span class="le7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;width:20px;height:20px;border-radius:50%;background:rgba(0,0,0,.55);display:grid;place-items:center;opacity:0"></span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  const bar = dev.querySelector(".lb7"), mid = dev.querySelector(".le7"), run = (to, ms) => { bar.style.transition = `width ${ms * scStretch}ms linear`; bar.style.width = to; };
  at(300, () => fingerTo(f, W * .5, H * .45)); at(600, () => tapF(f));
  at(850, () => { f.classList.remove("show"); const v = dev.querySelector(".pg7 > div"); v.style.background = ART[2]; v.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 240, easing: "cubic-bezier(.4,0,.2,1)" }); const l = dev.querySelector(".lp7"); if (on) l.style.background = "rgba(0,0,0,.5)"; toast7(dev, on ? "Loop is off again" : "Still looping", "80%"); });
  // the next video plays to its end (Max, round 4: the engine's weak check; only the pills told the sides apart): Off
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
  return ""; // no sentences under a redrawn animation (Max, Nov 25, permanent)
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
hidePage("description", "hide_ask_gemini_button", "", panel7("Ask about this video", `<div style="padding:3px 4px;border-radius:5px;background:#2c2c2c;line-height:1.3">This video shows a tiny cabin being built over one summer.</div>
  <div style="display:flex;gap:3px;flex-wrap:wrap">${chip7("Summarize")}${chip7("Tools used")}</div>
  <div style="display:flex;gap:3px;align-items:center"><span style="flex:1;padding:2px 4px;border-radius:6px;background:#2c2c2c;color:#aaa">Ask a question…</span></div>
  ${tgt7(`<div style="display:flex;gap:3px;align-items:center;justify-content:center;padding:2px;border-radius:6px;border:1px solid #444">${ico7("spark", 6)}Ask Gemini</div>`)}`));
hidePage("captions", "hide_sync_button", "", panel7("Transcript", ["0:12 · Today we start the roof", "0:31 · First the rafters go up", "0:48 · Then the boards, one by one", "1:05 · Time for the shingles"].map((t, n) => `<div style="color:${n === 1 ? "#fff" : "#aaa"}">${t}</div>`).join("") + tgt7(`<div style="justify-self:center;padding:2px 6px;border-radius:8px;background:#f1f1f1;color:#0f0f0f;width:max-content;margin:0 auto">Sync to video time</div>`)));
hidePage("comments", "hide_subscribers_community_guidelines", "Before posting in a channel's community", top7("Fjord & Timber", ["more"]) + tgt7(`<div style="padding:3px;border-radius:3px;background:#1b1b1b;font-size:6px">Please follow the community guidelines · Got it</div>`) + cmt7(2, "Love the roof!"));
hidePage("seekbar", "hide_tap_and_hold_gradient", "Holding the video for 2× speed", `<div style="position:absolute;inset:0;background:${ART[3]}"></div><div class="tgt7 fade7" style="position:absolute;left:0;right:0;top:0;bottom:60%;background:linear-gradient(rgba(0,0,0,.75),transparent)"></div><div class="toastin" style="top:6px;z-index:2">2× ▶▶</div>`, { dev: "land", raw: true });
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
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px">${ico7("gear", 9)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const menu = `<div class="fm7" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:6px 7px;display:grid;gap:6px;font-size:7.5px;z-index:4;animation:sheetup .25s var(--ease)">${item7("tune", "Quality")}${item7("speed", "Playback speed")}${item7("gesture", "On-the-go", "og7")}${item7("cc", "Captions")}</div>`;
  at(300, () => fingerTo(f, W - 7, 7)); at(600, () => tapF(f));
  at(800, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", menu); });
  at(1150, () => fingerTo(f, 30, H - 33)); at(1450, () => { tapF(f); const o = dev.querySelector(".og7"); if (o) o.style.background = "rgba(255,255,255,.12)"; });
  if (!on) {
    at(1700, () => {
      f.classList.remove("show"); dev.querySelector(".fm7")?.remove();
      dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:8px 7px;display:grid;gap:5px;justify-items:center;text-align:center;z-index:4;animation:sheetup .3s var(--ease)"><b style="font-size:8.5px"><span style="color:#ff0033">▶</span> Premium</b><div style="font-size:7px;color:#ccc">On-the-go is part of YouTube Premium</div><span style="font-size:7px;font-weight:600;background:#3ea6ff;color:#000;border-radius:8px;padding:2px 9px">Try it free</span></div>`);
    });
    return "";
  }
  const pnl = `<div class="og8" style="position:absolute;left:0;right:0;top:46px;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:3px 7px 6px;display:flex;flex-direction:column;gap:3px;z-index:4;transition:top .4s var(--ease);animation:sheetup .3s var(--ease)">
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
  // the story ends on the panel (Max, Dec 2: "not sure what's being shown": no taps on its buttons, no toasts)
  at(1700, () => { f.classList.remove("show"); dev.querySelector(".fm7")?.remove(); dev.insertAdjacentHTML("beforeend", pnl); });
  return "";
});
// Sanitize video subtitle: no animation (Max, 2026-11-19)
// Morphe's download item in the ⋮ menu of a video in the feed
const dlMenu7 = (icon, text) => `<div style="background:#212121;border-radius:6px 6px 0 0;padding:4px;display:grid;gap:1px">${item7("plist", "Save to playlist")}${tgt7(item7(icon, text))}${item7("share", "Share")}</div>`;
hidePage("feed", "feed_download_flyout_button", "", feed7(big7(3, "Building a tiny cabin")) + `<div style="margin:0 -6px -6px">${dlMenu7("dl", "Download with your app")}</div>`, { invert: true });
// Download in Shorts menu: the live Shorts menu sheet shows it (stories/shorts.js SHORTS_SHEET), as on the phone
scen("miniplayer", "seek_notification_media_prev_next", (box, on) => {
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;background:#1b1b1b"></div><div style="position:absolute;left:4px;right:4px;top:10px;padding:4px;border-radius:6px;background:#2a2a2a;font-size:6px;display:grid;gap:3px"><b>Building a tiny cabin</b><div style="display:flex;justify-content:space-around" class="nb7"></div></div>`);
  const dev = box.querySelector(".dev");
  at(300, () => { dev.querySelector(".nb7").innerHTML = (on ? ["prev", "pause", "next"] : ["prev", "pause", "next"]).map((n, i) => `<span style="display:grid;justify-items:center;font-size:5px">${ico7(n, 9)}${on && i !== 1 ? (i ? "+10 s" : "−10 s") : ""}</span>`).join(""); });
  return on ? "Previous and next seek back and forward instead" : "Previous and next change the video (stock)";
});
// Morphe: YouTube leaves 1440p and 4K out of the download qualities when it decides this device can't
// play them; the setting offers them anyway (nothing to do with Premium: Max, Nov 24)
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
const cssColor = c => { c = String(c || ""); return /^#[0-9a-f]{8}$/i.test(c) ? "#" + c.slice(3) + c.slice(1, 3) : c; };
function lcChat(o = {}) {
  const tr = !!o.tr, bold = o.bold ?? !!V("morphe_live_chat_translate_bold"), copy = o.copy ?? !!V("morphe_live_chat_translate_copy_button");
  const color = (o.color ?? !!V("morphe_live_chat_translate_use_color")) ? cssColor(o.hex || V("morphe_live_chat_translate_color") || "#38BDF8") : "";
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
// translation gliding in where that style puts it (Max, Dec 1: it only flashed the preview). Each style moves
// differently (Max, Dec 1: the first and last looked the same): "Original (translated)" adds the translation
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
// the colour itself: the translated chat in it, redrawn at once while the colour is picked (Max, Nov 29: the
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
  at(200, () => { sheet7(dev, `<div style="display:flex;gap:5px;align-items:center">${ico7("loop")}Loop video<span style="margin-left:auto;color:#3ea6ff">On</span></div>` + (on ? `<div class="new7" style="display:flex;gap:5px;align-items:center">${ico7("loop")}Loop count${step}</div>` : "") + sheetRows([["speed", "Playback speed"]])); });
  at(1300, () => dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()));
  const play = (t, i) => { at(t, () => { pb.style.transition = "none"; pb.style.width = "0"; }); at(t + 40, () => { pb.style.transition = "width .7s linear"; pb.style.width = "100%"; }); };
  [0, 1, 2].forEach(i => play(1400 + i * 800, i));
  at(3800, () => { pb.style.transition = "none"; pb.style.width = "0"; if (on) th.style.background = ART[2]; });
  if (!on) play(3800, 3);
  return "";
});
// VoiceOverTranslationButton (checked against Morphe's code, Max, round 8: "verify the animation shows elements in
// accordance to morphe code"): the setting adds a button to the player's BOTTOM button row (addPlayerBottomButton, the
// row of Copy video link and the other Morphe buttons, left of fullscreen), drawn like those buttons; its icon is at half
// strength while no translation plays (setImageAlpha 128) and full once a tap turns the spoken translation on (255).
// Tap and hold opens its quick settings (VOTBottomSheet), not shown here. Off: no button. CC and settings stay stock.
scen("playback", "vot_enabled", (box, on) => {
  const vb = on ? `<span class="vb7" style="width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.45);display:grid;place-items:center;transition:transform .2s">${ico7("translate", 7)}</span>` : "";
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:3px;align-items:center">${vb}${ico7("full", 8)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".vb7");
  if (!on) return "";
  const ic = b.querySelector("svg"); ic.style.opacity = .5; ic.style.transition = "opacity .25s";
  b.classList.add("new7");
  at(900, () => fingerOn(dev, f, b, .3)); at(1250, () => { tapF(f); b.style.transform = "scale(.88)"; });
  at(1450, () => { f.classList.remove("show"); b.style.transform = ""; ic.style.opacity = 1; });
  return "";
});
// Time adjustment step (DeArrow). As Morphe draws it (DeArrowVoteDialog.showNewThumbnailDialog, checked Dec 1 when
// Max asked whether the story follows Morphe's code): the "New thumbnail" dialog asks "Submit the frame at 1:30.00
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
// frame flies into the video's thumbnail below (Max, Dec 1: the setting had no animation). No sentences.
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
    // stretched too and shifted when the thumbnail took over (Max, Dec 1: the colour inside the square shifts in the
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
hidePage("dearrow", "dearrow_connection_toast", "DeArrow can't reach its server", feed7(big7(3, "Building a tiny cabin")) + tgt7(`<div style="padding:3px 5px;border-radius:8px;background:#323232;font-size:6px;text-align:center">DeArrow is temporarily unavailable</div>`), { invert: true, shown: "A toast tells you when DeArrow is down", hidden: "Fails silently" });

// Narrow navigation buttons: the bar spread over the width beside the bar drawn together. (The single
// preview flipped between both without saying which was which.)
SCN_HOLD.morphe_narrow_navigation_buttons = 1800;
scen("nav", "narrow_navigation_buttons", (box, on) => {
  const tabs = [["home", "Home"], ["shorts", "Shorts"], ["plus", ""], ["subs", "Subs"], ["you", "You"]];
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(2, "Night train"))) + `<div class="chg7" style="position:absolute;left:0;right:0;bottom:0;height:19px;background:#0f0f0f;border-top:1px solid #222;display:flex;justify-content:center;align-items:center">${tabs.map(([n, t]) => `<span class="nb7" style="display:grid;justify-items:center;gap:1px;font-size:4.5px;line-height:1;flex:1 1 0;min-width:0;transition:flex .52s var(--ease)">${ico7(n, 8)}<span>${t}</span></span>`).join("")}</div>`);
  // Nov 24 (Max: broken): 16 px buttons filled nearly the whole 92 px bar, so both sides looked the same.
  // The narrow side starts spread like stock and its buttons pull together to the middle, leaving
  // clear space at both ends.
  // four plays per loop and 15% faster than v146 (Max, Nov 24): body 1800 ms (4 runs, stretch 1.3), the
  // pull starts at 320 x 1.3 = 416 ms (was 480) and takes .52 s (was .6)
  if (on) at(320, () => box.querySelectorAll(".nb7").forEach(e => { e.style.flex = "0 0 14px"; }));
  return ""; // no sentences (Max, Nov 25): the bars say it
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
// All settings / Close. Max, Dec 3: the hold must be animated; then: the tap too, and the icon seen from the start (it was
// a 7 px icon in a dark dot: now the row's size, marked from the first frame). Off: no button.
// Max, Dec 3 (review 3): a wait, the press, a wait, then the press and hold, each in clear view; the snackbar at the bottom
// (it covered the button, so the hold was hidden under it). Review 4: the snackbar lower still, and the hold's own pill.
SCN_HOLD.morphe_ghost_play_player_button = 4600;
scen("player", "ghost_play_player_button", (box, on) => {
  situation("Tapping, then holding the player's ghost button");
  const gb = on ? `<span class="gb7 new7" style="display:grid;place-items:center;width:10px;height:10px">${ghostIco7(false, 9)}</span>` : "";
  box.innerHTML = device("port", watch7(`<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:4px;align-items:center">${gb}${ico7("full", 8)}</span>`));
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
    // the hold gets its black info pill too, under the quick controls (Max, Dec 3, review 4)
    dev.insertAdjacentHTML("beforeend", `<div class="toastin qc8" data-stay style="top:90%;z-index:7">Quick controls</div>`); keepPillIn(dev.querySelector(".qc8")); });
  return "";
});

// ---------- Ghost mode tab (GhostPlayPatch and its dialogs, Morphe 2.5; Max, Dec 3: New tab batch 2c, from Morphe's code).
// A video in Ghost mode sends no watch-time or history stats (shouldBlockStats); on screen that is the player button's
// filled ghost, the top bar toggle drawn full strength (72 % while off), and the video missing from History later.
const ghTop7 = (active, mark = false) => top7("YouTube", ["cast", "ghost", "bell", "search"]).replace(ico7("ghost"), `<span class="gt7${mark ? " new7" : ""}" style="display:grid;opacity:${active ? 1 : .72}">${ghostIco7(active)}</span>`);
const ghWatch7 = (active, title = "Building a tiny cabin") => pageRows(player7(3, `<span style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span><span style="position:absolute;right:3px;bottom:5px;display:flex;gap:4px;align-items:center"><span class="gb7" style="display:grid">${ghostIco7(active, 9)}</span>${ico7("full", 8)}</span><i style="position:absolute;left:0;bottom:0;height:1.5px;width:12%;background:#f03"></i>`) + `<b style="font-size:7px">${title}</b>` + row7(2, "Up next · Night train") + row7(4, "Up next · Lo-fi beats"));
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
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;left:5px;right:22px;bottom:12px;font-size:6.5px;color:#fff"><b>@pocketscience</b><div>Why ice is slippery #shorts</div></div><div style="position:absolute;right:4px;bottom:14px;display:grid;gap:6px">${ico7("like", 9)}${ico7("chat", 9)}${ico7("share", 9)}</div><i class="spr7" style="position:absolute;left:0;bottom:2px;height:1.5px;width:0;background:#fff;transition:width 1.2s linear"></i>`);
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
  box.innerHTML = device("port", pageRows(`<div style="display:flex;gap:4px;align-items:center;font-size:7px;font-weight:700">${ico7("back", 7)}<span style="width:11px;height:11px;border-radius:50%;background:${AV[2]}"></span>Ola</div><div style="justify-self:start;max-width:80%;background:#2b2b2b;border-radius:6px;padding:3px 5px;font-size:6.5px">you have to see this cabin 😍</div><div class="lk7" style="justify-self:start;max-width:80%;background:#2b2b2b;border-radius:6px;padding:3px 5px;font-size:6.5px;color:#8ab4f8;text-decoration:underline">youtu.be/8kT3cabin</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const open = ghost => { const p = ghGo(dev, ghWatch7(ghost), "gw7"); if (ghost) p.querySelector(".gb7").classList.add("new7"); };
  if (mode !== "ASK") { ghTap(dev, f, () => dev.querySelector(".lk7"), 400, () => open(mode === "GHOST")); return ""; }
  const choice = (cls, ic, t, h, ghost) => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:4px;border-radius:6px;background:${ghost ? "rgba(25,198,196,.2)" : "rgba(255,255,255,.07)"};${ghost ? "box-shadow:inset 0 0 0 1px rgba(25,198,196,.52)" : ""}"><span style="width:14px;height:14px;border-radius:50%;display:grid;place-items:center;background:${ghost ? "#19c6c4" : "rgba(255,255,255,.11)"};flex:none">${ic}</span><div style="min-width:0;display:grid;gap:1px"><b style="font-size:6px;line-height:1.2">${t}</b><span style="font-size:5px;color:#aaa;line-height:1.2">${h}</span></div></div>`;
  ghTap(dev, f, () => dev.querySelector(".lk7"), 400, () => {
    dev.insertAdjacentHTML("beforeend", `<div class="shs7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:5;animation:ghostin .25s var(--ease)"></div><div class="sh7 new7" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:8px 8px 0 0;padding:6px;display:grid;gap:4px;color:#fff;z-index:5;animation:sheetup .25s var(--ease)"><div style="display:flex;gap:4px;align-items:center"><div style="width:28px;height:16px;border-radius:3px;background:${ART[3]};flex:none"></div><div style="min-width:0"><b style="font-size:6.5px">Building a tiny cabin</b><div style="font-size:5.5px;color:#aaa">Fjord &amp; Timber</div></div></div>${choice("cg7", ghostIco7(true, 8).replace(/#fff|currentColor/g, "#000"), "Open in Ghost mode", "Does not affect watch history or recommendations", true)}${choice("cn7", ico7("play", 7), "Open normally", "Saved to your watch history as usual", false)}<div class="rm7" style="display:flex;gap:4px;align-items:center;font-size:6.5px"><span class="cb7" style="width:7px;height:7px;border:1px solid #aaa;border-radius:1.5px;display:grid;place-items:center;font-size:6px;line-height:1"></span>Remember my choice</div></div>`);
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
// Local Ghost history limit: a plain row with no animation (Max, Dec 3, New tab review: "no animation needed")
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
    dev.querySelector(".em8").outerHTML = `<div style="display:flex;gap:4px;align-items:center;font-size:6.5px"><span style="width:11px;height:11px;border-radius:50%;background:${AV[3]}"></span><b>Fjord &amp; Timber</b></div>`;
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

// Replay slower (ReplayVideoButton, Morphe 2.5; Max, Dec 3: New tab batch 2, from Morphe's code). A button in the player's
// bottom row (PlayerOverlayButton.addButton): a tap rewinds the video by "Rewind duration" seconds and plays the next
// "Slow playback duration" seconds at "Replay speed" (never faster than the speed already playing), then the normal speed
// comes back; the button shows its active icon meanwhile, and a second tap cancels. "Swipe left to replay slower": a swipe
// left on the video rewinds 1-10 s by the swipe's length, previewed as "Replay N s". No toast on a normal replay (only an
// invalid speed or an unavailable video gets one). A 60 s video so a few seconds show on the seekbar; the story's clock
// runs 4x faster than the video's.
function replay7(box, { button = true, rewind = 4, slow = 3, speed = .5, swipe = false }) {
  // (drawn zoomed in on the player's lower half, CROP7 "bot" in kit.js: SEEK_ZOOM; Max, Dec 3: the five Replay stories
  // "appear almost the same ... hard to tell what they do": now the jump shows as a large "−N s" over the seekbar with a
  // mark where the video was, and the slow part as a large speed readout beside the time, back to 1x when it ends)
  const LEN = 60, T0 = 30, TICK = 100, PER = .4; // video seconds per tick at 1x
  const rb = button ? `<span class="rb7" style="width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.45);display:grid;place-items:center;transition:background .2s">${ico7("restart", 8)}</span>` : "";
  box.innerHTML = device("land", `${miniVideo(3)}${miniSeek(T0 / LEN * 100)}${miniTime("0:30 / 1:00")}<span class="sr7" style="position:absolute;left:34%;bottom:calc(16% + 4px);padding:0 4px;border-radius:4px;font-size:9px;font-weight:700;line-height:1.3;background:rgba(0,0,0,.6);opacity:0;transition:opacity .25s"></span><span style="position:absolute;right:8%;bottom:calc(16% + 6px);display:flex;gap:4px;align-items:center">${rb}${ico7("full", 9)}</span>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mp = dev.querySelector(".mp"), tm = dev.querySelector(".mtm7"), b = dev.querySelector(".rb7"), sr = dev.querySelector(".sr7"), sk = dev.querySelector(".msk");
  const W = dev.clientWidth, H = dev.clientHeight;
  mp.style.transition = "none";
  let t = T0, rate = 1, slowLeft = 0;
  const fmt = x => `${x}`.replace(/^0\./, "0.") + "x";
  const show = () => { const s = Math.max(0, Math.round(t)); tm.textContent = `0:${String(s).padStart(2, "0")} / 1:00`; mp.style.width = (t / LEN * 100) + "%"; };
  const start = () => {
    const from = t; t = Math.max(0, t - rewind); rate = speed; slowLeft = slow;
    // where the video was, a white mark on the seekbar, and the jump back over it in large type
    sk.insertAdjacentHTML("beforeend", `<i class="jm7" style="position:absolute;left:calc(${from / LEN * 100}% - 1px);top:-3px;width:2px;height:9px;background:#fff;transition:opacity .4s"></i><i style="position:absolute;left:${t / LEN * 100}%;width:${(from - t) / LEN * 100}%;top:-1px;height:5px;background:rgba(255,255,255,.55);border-radius:1px;transition:opacity .4s" class="jm7"></i>`);
    dev.insertAdjacentHTML("beforeend", `<div class="toastin jr7" style="top:auto;bottom:calc(16% + 18px);left:${(8 + 84 * ((from + t) / 2) / LEN)}%;translate:-50% 0;font-size:11px;font-weight:700">−${rewind} s</div>`);
    if (b) { b.style.background = "#f1f1f1"; b.querySelector("svg").style.fill = "#0f0f0f"; }
    sr.textContent = fmt(speed); sr.style.opacity = 1; show();
    later(() => { dev.querySelector(".jr7")?.remove(); dev.querySelectorAll(".jm7").forEach(e => { e.style.opacity = 0; }); }, 1400);
  };
  for (let i = 0; i < 52; i++) at(i * TICK, () => { if (slowLeft > 0) { slowLeft -= PER * rate; if (slowLeft <= 0) { rate = 1; sr.textContent = "1x"; later(() => { sr.style.opacity = 0; }, 700); if (b) { b.style.background = "rgba(0,0,0,.45)"; b.querySelector("svg").style.fill = ""; } } } t += PER * rate; show(); });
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
scen("player", "replay_video_seconds", (box, v) => replay7(box, { rewind: +v || 4, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: +V("morphe_replay_video_speed") || .5 }));
scen("player", "replay_video_slow_seconds", (box, v) => replay7(box, { rewind: +V("morphe_replay_video_seconds") || 4, slow: +v || 3, speed: +V("morphe_replay_video_speed") || .5 }));
scen("player", "replay_video_speed", (box, v) => replay7(box, { rewind: +V("morphe_replay_video_seconds") || 4, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: Math.min(1, +v || .5) }));
// Off: the same swipe left on the video does nothing (the button still works)
scen("player", "replay_video_swipe", (box, on) => { const r = replay7(box, { swipe: true, rewind: on ? 5 : 0, slow: +V("morphe_replay_video_slow_seconds") || 3, speed: +V("morphe_replay_video_speed") || .5 }); return r; });

// Hold gesture (holdgesture/HoldGestureController, HoldGesture, HoldGestureOverlayView; Morphe 2.5; Max, Dec 3: New tab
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
  const hold = +V("morphe_speed_tap_and_hold") || 2;
  box.innerHTML = device("land", `<div class="vid7" style="position:absolute;inset:0;background:${ART[3]};transition:background .3s"></div><div class="ctl7" style="position:absolute;inset:0;transition:opacity .3s">${miniSeek(35)}${miniTime("2:41 / 12:07")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight, x0 = W * .42, y0 = H * .5;
  const pill = t => { let p = dev.querySelector(".hg7"); if (!t) { p?.remove(); return; } if (!p) { dev.insertAdjacentHTML("beforeend", `<div class="toastin hg7" style="top:8%"></div>`); p = dev.querySelector(".hg7"); } p.textContent = t; };
  const badge = (t) => { let b = dev.querySelector(".hb7"); if (!t) { b?.remove(); return; } if (!b) { dev.insertAdjacentHTML("beforeend", `<div class="hb7 new7" style="position:absolute;left:50%;top:6%;translate:-50% 0;display:flex;gap:2px;align-items:center;padding:2px 8px;border-radius:10px;background:rgba(0,0,0,.6);font-size:13px;font-weight:600;z-index:3;transition:opacity .3s">${ico7("lock", 14)}<span></span></div>`); b = dev.querySelector(".hb7"); } b.querySelector("span").textContent = t; };
  at(150, () => fingerTo(f, x0, y0));
  at(400, () => { f.classList.add("hold"); pill(o.on ? hgFmt(hold) : `${hold}x ▶▶`); });
  let speed = hold;
  if (!o.on) { at(700, () => fingerTo(f, x0 + 60, y0, 900)); at(2000, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  // a sideways drag: one step per sensitivity distance, clamped to the range; the pill follows, haptics buzz
  const drag = (t0, dx, ms) => {
    at(t0, () => fingerTo(f, x0 + dx, y0, ms));
    if (!o.swipe) return;
    const steps = Math.trunc(Math.abs(dx) / (o.dist * HG_PX)), n = Math.min(steps, 24);
    for (let i = 1; i <= n; i++) at(t0 + ms * i / n, () => { const s = Math.min(o.max, Math.max(o.min, speed + Math.sign(dx) * o.step)); if (s !== speed) { speed = s; pill(hgFmt(s)); buzz(dev, o.haptic); } });
  };
  // Drag sideways, all of it (HoldGesture.adjustSpeed; Max, Dec 3: "the description does not match the animation"): right
  // a little, one step per sensitivity distance; farther out (past 48 dp) the finger rests and the speed keeps rising by
  // itself, a step every 210 ms, up to Fastest speed (a stronger buzz there); then back and left of the press: slower.
  if (o.plan === "full") {
    // the way left mirrors the way right, the same steps and the same run by itself, so both take as long (Max, Dec 3:
    // "drag to the left animation is shorter than to the right in duration. makes no sense")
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
  if (o.plan === "swipe") { drag(650, 70 * o.drag, 1500); at(2500, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  if (o.plan === "left") { drag(650, -60 * o.drag, 1500); at(2500, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
  if (o.plan === "launcher") {
    at(650, () => fingerTo(f, x0, y0 - 18, 300));
    if (!o.launcher) { at(1600, () => { f.classList.remove("hold", "show"); pill(""); }); return ""; }
    const ACTS = [["lock", "Lock screen"], ["loop", "Loop video"], ["image", "Save frame"], ["clock", "Save to Watch later"], ["link", "Copy link at current time"]].slice(0, o.slots);
    at(950, () => { pill(""); const R = 22; dev.insertAdjacentHTML("beforeend", `<div class="hl7 new7" style="position:absolute;inset:0;z-index:3">${ACTS.map(([ic], i) => { const a = Math.PI * (1 + (i + .5) / ACTS.length); return `<span class="hla7" style="position:absolute;left:${x0 + R * Math.cos(a) - 6}px;top:${y0 - 18 + R * Math.sin(a) - 6}px;width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.6);display:grid;place-items:center;animation:ghostin .2s">${ico7(ic, 7)}</span>`; }).join("")}</div>`); });
    at(1300, () => { const a = dev.querySelectorAll(".hla7")[1]; const [x, y] = midOf(dev, a); fingerTo(f, x, y, 300); a.style.background = "#f1f1f1"; a.querySelector("svg").style.fill = "#0f0f0f"; dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:8%">Loop video</div>`); });
    at(1900, () => { f.classList.remove("hold", "show"); dev.querySelector(".hl7")?.remove(); });
    at(2500, () => dev.querySelector(".toastin")?.remove());
    return "";
  }
  // lock plans: drag right a little, then down to lock
  drag(650, 30, 600);
  // the finger rests below a while before lifting, so "Release to lock" can be read (Max, Dec 3: "make the pill linger longer")
  at(1350, () => { fingerTo(f, x0 + 30, y0 + 22, 400); if (o.lock) pill(`Release to lock ${hgFmt(speed)}`); });
  at(2650, () => { f.classList.remove("hold", "show"); pill(""); if (o.lock) { badge(hgFmt(speed)); buzz(dev, o.haptic); } });
  if (o.plan === "badge") at(3300, () => { dev.querySelector(".ctl7").style.opacity = 0; const b = dev.querySelector(".hb7"); if (b && !o.badgeAlways) b.style.opacity = 0; });
  if (o.plan === "change") at(3300, () => { { const v = dev.querySelector(".vid7"); v.style.overflow = "hidden"; v.insertAdjacentHTML("afterbegin", `<i style="position:absolute;inset:0;background:${ART[5]};transform:translateX(100%);transition:transform .32s var(--ease)"></i>`); const nx = v.firstElementChild; void nx.offsetWidth; nx.style.transform = "none"; } /* the next video slides in (a cut read as a glitch: animation check, picture-swap) */ dev.querySelector(".mtm7").textContent = "0:00 / 8:15"; dev.querySelector(".mp").style.width = "0"; if (o.unlockOnChange) badge(""); });
  return "";
}
const HG_SENS = { LOW: 26, NORMAL: 18, HIGH: 12 }, HG_STEP = { STEP_005: .05, STEP_010: .1, STEP_025: .25, STEP_050: .5 };
const hgNow = () => ({ swipe: !!V("morphe_hold_gesture_speed_swipe"), lock: !!V("morphe_hold_gesture_lock"), launcher: !!V("morphe_hold_gesture_launcher"), haptic: !!V("morphe_hold_gesture_haptic_feedback"),
  slots: +V("morphe_hold_gesture_launcher_slot_count") || 4, max: +V("morphe_hold_gesture_speed_max") || 4, min: +V("morphe_hold_gesture_speed_min") || .25,
  step: HG_STEP[V("morphe_hold_gesture_speed_step")] || .25, dist: HG_SENS[V("morphe_hold_gesture_speed_sensitivity")] || 18, badgeAlways: !!V("morphe_hold_gesture_lock_badge_always"), unlockOnChange: !!V("morphe_hold_gesture_unlock_on_video_change") });
scen("seekbar", "hold_gesture", (box, on) => (situation("Holding the video, then dragging right"), holdg7(box, { ...hgNow(), on: !!on, plan: "swipe" })));
SCN_HOLD.morphe_hold_gesture_speed_swipe = 5300;
scen("seekbar", "hold_gesture_speed_swipe", (box, on) => (situation("Holding, then dragging right and back left"), holdg7(box, { ...hgNow(), swipe: !!on, plan: "full" })));
scen("seekbar", "hold_gesture_haptic_feedback", (box, on) => (situation("Holding, then dragging right"), holdg7(box, { ...hgNow(), haptic: !!on, plan: "swipe", drag: .6 })));
scen("seekbar", "hold_gesture_speed_max", (box, v) => (situation("Holding, then dragging far right"), holdg7(box, { ...hgNow(), max: +v || 4, step: .5, plan: "swipe", drag: 1.6 })));
scen("seekbar", "hold_gesture_speed_min", (box, v) => (situation("Holding, then dragging far left"), holdg7(box, { ...hgNow(), min: +v || .25, step: .5, plan: "left", drag: 1.6 })));
scen("seekbar", "hold_gesture_speed_sensitivity", (box, v) => (situation("The same drag right"), holdg7(box, { ...hgNow(), dist: HG_SENS[v] || 18, plan: "swipe" })));
scen("seekbar", "hold_gesture_speed_step", (box, v) => (situation("Holding, then dragging right"), holdg7(box, { ...hgNow(), step: HG_STEP[v] || .25, plan: "swipe", drag: .7 })));
SCN_HOLD.morphe_hold_gesture_lock = 3200; SCN_HOLD.morphe_hold_gesture_lock_badge_always = 3900; SCN_HOLD.morphe_hold_gesture_unlock_on_video_change = 3900;
scen("seekbar", "hold_gesture_lock", (box, on) => (situation("Holding, then dragging down"), holdg7(box, { ...hgNow(), lock: !!on, plan: "lock" })));
scen("seekbar", "hold_gesture_lock_badge_always", (box, on) => (situation("A locked speed, then the controls hide"), holdg7(box, { ...hgNow(), lock: true, badgeAlways: !!on, plan: "badge" })));
scen("seekbar", "hold_gesture_unlock_on_video_change", (box, on) => (situation("A locked speed, then the next video"), holdg7(box, { ...hgNow(), lock: true, unlockOnChange: !!on, plan: "change" })));
scen("seekbar", "hold_gesture_launcher", (box, on) => (situation("Holding, then dragging up"), holdg7(box, { ...hgNow(), launcher: !!on, plan: "launcher" })));
scen("seekbar", "hold_gesture_launcher_slot_count", (box, v) => (situation("Holding, then dragging up"), holdg7(box, { ...hgNow(), slots: +v || 4, plan: "launcher" })));

// ---------- New in Morphe 2.5, batch 2d: Copy transcript, video alignment, video effects (each from Morphe's code)
// CopyTranscriptPatch: a copy button (yt_outline_copy) added to the transcript panel's header, right before its X, styled
// like the X; a tap fetches the captions' track and copies it. Android 13+ shows its own clipboard message (the preview card
// in the corner); Morphe's snackbar "Transcript copied to clipboard" is only for Android 12 and older, so the phone (Android
// 16) shows the system card. With Include timestamps each line starts with "[mm:ss] " (formatTimestamp, [h:mm:ss] past an hour).
const TR_LINES = [[0, "Welcome back to the cabin"], [4, "Today: the roof"], [9, "First the beams go up"]];
const trTime = s => `[${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}]`;
const trPanel7 = copy => pageRows(player7(3) + `<div style="display:flex;align-items:center;gap:5px;height:12px"><b style="font-size:7.5px;flex:1">Transcript</b>${copy ? `<span class="cpt7 new7" style="display:grid;place-items:center;width:10px;height:10px">${ico7("copy", 8)}</span>` : ""}${ico7("more", 8)}${ico7("close", 8)}</div>`
  + TR_LINES.map(([s, t]) => `<div style="display:flex;gap:4px;align-items:baseline;font-size:6.5px;line-height:1.25"><span style="flex:none;padding:0 2px;border-radius:2px;background:#272727;font-size:5.5px;color:#aaa">0:${String(s).padStart(2, "0")}</span><span>${t}</span></div>`).join(""));
// the system's clipboard card (Android 13+): a small card in the bottom corner holding the start of what was copied
const clip7 = (stamps) => `<div class="clp7" style="position:absolute;left:5%;right:5%;bottom:4%;box-sizing:border-box;background:#303134;border-radius:6px;padding:4px 5px;display:grid;gap:1.5px;font-size:5.5px;line-height:1.25;color:#e8e8e8;z-index:6;box-shadow:0 2px 6px rgba(0,0,0,.5);animation:dlgin7 .25s var(--ease)">${TR_LINES.map(([s, t]) => `<div>${stamps ? `<span class="tst7">${trTime(s)}</span> ` : ""}${t}</div>`).join("")}</div>`;
function copyTr7(box, stamps) {
  box.innerHTML = device("port", trPanel7(true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP); // the button is seen before the hand comes
  ghTap(dev, f, () => dev.querySelector(".cpt7"), 700, () => dev.insertAdjacentHTML("beforeend", clip7(stamps)));
  return "";
}
SCN_HOLD.morphe_copy_transcript = 3600;
scen("captions", "copy_transcript", (box, on) => {
  situation("The transcript panel");
  if (on) return copyTr7(box, !!V("morphe_copy_transcript_timestamps"));
  box.innerHTML = device("port", trPanel7(false));
  return "";
});
SCN_HOLD.morphe_copy_transcript_timestamps = 3600;
scen("captions", "copy_transcript_timestamps", (box, on) => (situation("Copying the transcript"), copyTr7(box, on)));
// Show in Shorts menus (FlyoutUtils.addShortsPlayerFlyoutButtons): "Copy transcript" with the copy icon among Morphe's items
// at the top of a Short's menu, after Playback speed and Autoplay Shorts and before Download, above a divider and YouTube's
// own items (also in the ⋮ menu of a Short in the feed)
hidePage("shorts", "copy_transcript_shorts_flyout", "A Short's menu", short7(5) + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.45)"></div><div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:7px 7px 0 0;padding:3px 6px 5px;font-size:6px;display:grid">
  <i style="width:14px;height:2px;border-radius:1px;background:#555;justify-self:center;margin-bottom:2px"></i>${item7("speed", "Playback speed · 1x")}${item7("loop", "Autoplay Shorts · Off")}${tgt7(item7("copy", "Copy transcript"))}${item7("dl", "Download")}
  <i style="height:1px;background:#3a3a3a;margin:2px 0"></i>${item7("cc", "Captions")}${item7("music", "Audio track")}${item7("flag", "Report")}</div>`, { raw: true, invert: true });

// Fullscreen video alignment (FullscreenVideoScalePatch): with the video scale at Default, YouTube letterboxes a video wider
// than the screen, and the alignment moves it from the middle (CENTER) to the top or bottom of the window (direction -1 / 1
// times the free space), so the black space is all on the other side. A film in cinema width shows it.
const AL_ICON = { TOP: "M200,200L200,160L760,160L760,200L200,200ZM460,800L460,384.31L336,508.31L307.69,480L480,307.69L652.31,480L624,508.31L500,384.31L500,800L460,800Z",
  CENTER: "M460,840L460,632L376,716L347.69,687.69L480,555.38L612.31,687.69L584,716L500,632L500,840L460,840ZM200,500L200,460L760,460L760,500L200,500ZM480,404.62L347.69,272.31L376,244L460,328L460,120L500,120L500,328L584,244L612.31,272.31L480,404.62Z",
  BOTTOM: "M200,800L200,760L760,760L760,800L200,800ZM480,652.31L307.69,480L336,451.69L460,575.69L460,160L500,160L500,575.69L624,451.69L652.31,480L480,652.31Z" };
const alIco7 = (v, s = 10) => `<svg viewBox="0 0 960 960" width="${s}" height="${s}" style="display:block;fill:#fff"><path d="${AL_ICON[v] || AL_ICON.CENTER}"/></svg>`;
const AL_NEXT = { TOP: "CENTER", CENTER: "BOTTOM", BOTTOM: "TOP" };
const AL_H = 66; // the film's height in % of the screen (cinema width on the wider phone screen)
const alTop = v => (v === "TOP" ? 0 : v === "BOTTOM" ? 100 - AL_H : (100 - AL_H) / 2) + "%";
function alPage7(v, btn) {
  return `<div style="position:absolute;inset:0;background:#000"></div><div class="alv7" style="position:absolute;left:0;right:0;top:${alTop(v)};height:${AL_H}%;background:${ART[0]};background-size:cover;transition:top .45s var(--ease)"></div>
    <div class="alc7" style="position:absolute;inset:0;background:rgba(0,0,0,.35);transition:opacity .4s">
      <b style="position:absolute;left:6%;top:7%;font-size:7px;font-weight:500">Night train to Bodø</b>
      <span style="position:absolute;right:5%;bottom:calc(16% + 5px);display:flex;gap:5px;align-items:center">${btn ? `<span class="alb7 new7" style="display:grid;place-items:center;width:11px;height:11px">${alIco7(v)}</span>` : ""}${ico7("full", 9)}</span>
      ${miniTime("21:40 / 1:52:05")}${miniSeek(19)}</div>`;
}
scen("fullscreen", "fullscreen_video_alignment", (box, v) => {
  situation("A film in cinema width, in fullscreen");
  box.innerHTML = device("land", alPage7(String(v || "CENTER"), false));
  const dev = box.querySelector(".dev");
  // the controls hide as they do while a video plays, leaving the film and its black space
  at(1100, () => { dev.querySelector(".alc7").style.opacity = 0; });
  return "";
});
// Show video alignment button (FullscreenVideoAlignmentButton): a button in the player's bottom row, beside the other Morphe
// buttons and left of fullscreen, shown only in fullscreen when there is free space to align in; its icon is the current
// alignment and each tap cycles Top → Center → Bottom → Top (cycleAlignment), saving the setting and moving the video
SCN_HOLD.morphe_fullscreen_video_alignment_button = 4200;
scen("player", "fullscreen_video_alignment_button", (box, on) => {
  situation("A film in cinema width, in fullscreen");
  let v = String(V("morphe_fullscreen_video_alignment") || "CENTER");
  box.innerHTML = device("land", alPage7(v, on));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".alb7");
  at(0, KEEP);
  at(600, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  [1000, 1900, 2800].forEach(t => {
    at(t, () => tapF(f));
    at(t + 100, () => { v = AL_NEXT[v]; b.innerHTML = alIco7(v); dev.querySelector(".alv7").style.top = alTop(v); });
  });
  at(3200, () => f.classList.remove("show"));
  return "";
});

// Video effect (VideoEffectsPatch): the video is drawn through the chosen effect's shader; Off ("") draws it as it is. The story
// runs Morphe's own shader code with WebGL (Max, Dec 4: "Run Morphe's real shaders"): the shared functions and the effect's
// code (catalogue videoEffects, the user's own effects in the app), on a picture the size of a phone video, with uTime
// running, so every effect looks as it does on the phone. An effect whose code does not compile is shown plainly, as Morphe
// does; without WebGL the colour effects fall back to a filter.
const VFX_CSS = { "Vivid colors": "saturate(1.9)", "More contrast": "contrast(1.6)", "Black and white": "grayscale(1)", "Inverted colors": "invert(1)" };
const VFX_RES = 960; // the picture's width in pixels (the effects that count pixels, ASCII art, Video wall, read sizes from it)
function vfxShader(code) {
  const fns = String(CAT?.videoEffects?.functions || "").replace(/vec3 pick\(vec2 uv\) \{[\s\S]*?\n\}\n/, "vec3 pick(vec2 uv) {\n    return texture2D(uTex, clamp(uv, 0.0, 1.0)).rgb;\n}\n");
  return `#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif\nuniform sampler2D uTex;\nuniform float uTime;\nuniform vec2 uResolution;\nvarying vec2 vUv;\nfloat hdrBrightest = 0.0;\n${fns}${code}\nvoid main() { gl_FragColor = vec4(customEffect(vUv), 1.0); }`;
}
// draws the effect into a canvas in place of el (the video); returns false when it can't (no WebGL, code that fails)
function vfxDraw(el, name) {
  const fx = vfxEffects().find(e => e.name === name); if (!fx || !CAT?.videoEffects) return false;
  const cv = document.createElement("canvas"), r = el.clientWidth / Math.max(1, el.clientHeight);
  cv.width = VFX_RES; cv.height = Math.round(VFX_RES / (r || 16 / 9)); cv.className = el.className; cv.style.cssText = el.style.cssText + ";width:100%;height:100%;background:none";
  const gl = cv.getContext("webgl", { premultipliedAlpha: false, preserveDrawingBuffer: true }); if (!gl) return false;
  const sh = (t, src) => { const s = gl.createShader(t); gl.shaderSource(s, src); gl.compileShader(s); return gl.getShaderParameter(s, gl.COMPILE_STATUS) ? s : null; };
  const vs = sh(gl.VERTEX_SHADER, "attribute vec2 p; varying vec2 vUv; void main() { vUv = p * 0.5 + 0.5; gl_Position = vec4(p, 0.0, 1.0); }"), fs = sh(gl.FRAGMENT_SHADER, vfxShader(fx.code));
  if (!vs || !fs) return false;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs); gl.linkProgram(pr); if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) return false;
  gl.useProgram(pr);
  gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer()); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW);
  const a = gl.getAttribLocation(pr, "p"); gl.enableVertexAttribArray(a); gl.vertexAttribPointer(a, 2, gl.FLOAT, false, 0, 0);
  gl.uniform2f(gl.getUniformLocation(pr, "uResolution"), cv.width, cv.height);
  const uT = gl.getUniformLocation(pr, "uTime"), tex = gl.createTexture();
  gl.bindTexture(gl.TEXTURE_2D, tex); [[gl.TEXTURE_MIN_FILTER, gl.LINEAR], [gl.TEXTURE_MAG_FILTER, gl.LINEAR], [gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE]].forEach(([k, v]) => gl.texParameteri(gl.TEXTURE_2D, k, v));
  el.replaceWith(cv);
  // the picture: the story's video art drawn to the canvas's shape (cover), bottom row first as GL reads it
  const img = new Image(), url = (/url\('([^']+)'\)/.exec(getComputedStyle(el).backgroundImage.replace(/"/g, "'")) || [])[1] || (/url\('([^']+)'\)/.exec(ART[0]) || [])[1];
  const t0 = performance.now(); let last = 0;
  const frame = now => {
    if (!cv.isConnected) { const l = gl.getExtension("WEBGL_lose_context"); if (l) l.loseContext(); return; }
    if (now - last > 50) { last = now; gl.uniform1f(uT, (now - t0) / 1000); gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4); }
    requestAnimationFrame(frame);
  };
  img.onload = () => {
    const c2 = document.createElement("canvas"); c2.width = cv.width; c2.height = cv.height; const x = c2.getContext("2d");
    const iw = img.naturalWidth || 160, ih = img.naturalHeight || 90, k = Math.max(c2.width / iw, c2.height / ih);
    x.fillStyle = "#1b1f3a"; x.fillRect(0, 0, c2.width, c2.height); x.drawImage(img, (c2.width - iw * k) / 2, (c2.height - ih * k) / 2, iw * k, ih * k);
    gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, true); gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, c2);
    requestAnimationFrame(frame);
  };
  img.src = url;
  return true;
}
scen("playback", "video_effect", (box, v) => {
  situation("Watching a video in fullscreen");
  const name = String(v || "");
  box.innerHTML = device("land", `<div class="vfv7" style="position:absolute;inset:0;background:${ART[0]};background-size:cover"></div>
    <div class="vfc7" style="position:absolute;inset:0;background:rgba(0,0,0,.3);transition:opacity .4s"><b style="position:absolute;left:6%;top:7%;font-size:7px;font-weight:500">Evening at the lake</b>${miniTime("3:12 / 18:42")}${miniSeek(17)}</div>`);
  const dev = box.querySelector(".dev"), vid = dev.querySelector(".vfv7");
  if (name && !vfxDraw(vid, name)) { if (VFX_CSS[name]) vid.style.filter = VFX_CSS[name]; else dev.insertAdjacentHTML("beforeend", `<div class="toastin" data-stay style="top:40%">${esc(name)}</div>`); }
  at(1100, () => { dev.querySelector(".vfc7").style.opacity = 0; });
  return "";
});
// Show Video effect menu (VideoEffectFlyoutButton): "Video effect" (morphe_ic_video_effect) among Morphe's items at the top of
// the player's settings menu, above a divider and YouTube's items; a tap closes the menu and opens the Video effect sheet
// (VideoEffectDialog): the list of effects with the chosen one ticked, and no dim behind it, so the video shows the effect
// while choosing
const VFX_ICO = `<svg viewBox="0 0 24 24" width="8" height="8" style="flex:none;fill:#fff"><path d="M19,9l1.25,-2.75L23,5l-2.75,-1.25L19,1l-1.25,2.75L15,5l2.75,1.25L19,9zM11.5,9.5L9,4L6.5,9.5L1,12l5.5,2.5L9,20l2.5,-5.5L17,12l-5.5,-2.5zM19,15l-1.25,2.75L15,19l2.75,1.25L19,23l1.25,-2.75L23,19l-2.75,-1.25L19,15z"/></svg>`;
const VFX_LIST = ["", "Enhance (low)", "Enhance (medium)", "Enhance (high)", "Vivid colors", "More contrast"];
SCN_HOLD.morphe_video_effect_button_flyout = 4600;
scen("flyout", "video_effect_button_flyout", (box, on) => {
  situation("Opening the player's settings menu");
  box.innerHTML = device("port", watch7(`<span class="vfg7" style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pl = dev.querySelector(".plv7");
  pl.style.transition = "filter .3s";
  const row = (ic, t, val = "", cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.15">${ic}<span style="flex:1;min-width:0">${t}</span><span style="color:#aaa;font-size:6px">${val}</span></div>`;
  const menu = `<div class="vfm7" style="position:absolute;left:0;right:0;bottom:0;z-index:5;animation:sheetup .25s var(--ease)"><div style="background:#212121;border-radius:7px 7px 0 0;padding:4px 6px 6px;font-size:7px;display:grid">
    ${on ? row(VFX_ICO, "Video effect", "", "vfi7 new7") + `<i style="height:1px;background:#3a3a3a;margin:2px 0"></i>` : ""}${row(ico7("tune"), "Quality", "Auto (1080p)")}${row(ico7("cc"), "Captions", "Off")}${row(ico7("speed"), "Playback speed", "Normal")}${row(ico7("timer"), "Sleep timer", "Off")}${row(ico7("lock"), "Lock screen")}${row(ico7("gear"), "Additional settings")}</div></div>`;
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelectorAll(".vfg7 svg")[1], 500, () => dev.insertAdjacentHTML("beforeend", `<div class="vfd7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:4;animation:ghostin .25s var(--ease)"></div>` + menu));
  if (!on) return "";
  const pick = n => VFX_LIST.map(e => `<div class="vfr7" data-v="${esc(e)}" style="display:flex;gap:4px;align-items:center;padding:2.5px 0;line-height:1.15"><span style="width:8px;display:grid;flex:none">${e === n ? ico7("check", 8) : ""}</span><span>${e || "Off"}</span></div>`).join("");
  ghTap(dev, f, () => dev.querySelector(".vfi7"), 1600, () => {
    dev.querySelectorAll(".vfd7,.vfm7").forEach(e => e.remove());
    dev.insertAdjacentHTML("beforeend", `<div class="vfs7" style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:#212121;border-radius:7px 7px 0 0;padding:4px 7px 6px;font-size:7px;display:grid;animation:sheetup .25s var(--ease)"><b style="font-size:7.5px;margin-bottom:2px">Video effect</b><div class="vfl7">${pick(String(V("morphe_video_effect") || ""))}</div></div>`);
  });
  ghTap(dev, f, () => dev.querySelector('.vfr7[data-v="Vivid colors"]'), 2700, () => { dev.querySelector(".vfl7").innerHTML = pick("Vivid colors"); pl.style.filter = VFX_CSS["Vivid colors"]; });
  return "";
});
// Edit video effects (VideoEffectCustomEffectsPreference): the row opens a dialog titled Edit video effects, a row per effect
// (its name, and a delete button with the trash icon morphe_settings_search_remove), and Add effect / Close (Restore defaults
// only once a default effect is gone). A tap on a name opens it in the effect editor (VideoEffectEditor): "Edit effect", the
// name, the effect's shader code, and Copy code / Cancel / Save. The code is VideoEffectPresets' own for Vivid colors.
const TRASH7 = `<svg viewBox="0 0 24 24" width="8" height="8" style="flex:none;fill:#ddd"><path d="M7.6 20c-.45 0-.83-.16-1.13-.47-.31-.31-.47-.7-.47-1.15V6H5V5h4v-.77h6V5h4v1h-1v12.38c0 .46-.15.85-.46 1.16-.31.31-.7.46-1.16.46H7.6zM17 6H7v12.38c0 .18.06.33.17.45.12.11.27.17.45.17h8.76c.16 0 .3-.06.43-.19.13-.13.19-.27.19-.43V6zM9.8 17h1V8h-1v9zm3.4 0h1V8h-1v9z"/></svg>`;
SCN_HOLD.morphe_video_effects_custom = 4200;
scen("playback", "video_effects_custom", (box) => {
  situation("Opening Edit video effects, then an effect");
  const set = (t, s, cls = "") => `<div class="${cls}" style="display:grid;gap:1px;padding:2px 0"><span style="font-size:7px">${t}</span>${s ? `<span style="font-size:5.5px;color:#aaa">${s}</span>` : ""}</div>`;
  box.innerHTML = device("port", pageRows(top7("Video", ["search"]) + set("Video effect", "Off") + set("Show Video effect menu", "") + set("Edit video effects", "Change, rename, delete or add video effects", "ve7")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const btns = (...b) => `<div style="display:flex;flex-wrap:wrap;gap:3px;justify-content:flex-end;font-size:5.5px;font-weight:600">${b.map(t => `<span style="white-space:nowrap;padding:2px 4px;border-radius:8px;background:rgba(255,255,255,.1)">${t}</span>`).join("")}</div>`;
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector(".ve7"), 400, () => dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);z-index:5;animation:ghostin .2s var(--ease)"></div><div class="dlg7 new7" style="${DLG7_BOX};top:6%"><b style="font-size:7.5px">Edit video effects</b><div style="display:grid">${["Enhance (low)", "Enhance (medium)", "Enhance (high)", "Vivid colors", "More contrast", "Sharpen"].map(n => `<div class="${n === "Vivid colors" ? "vv7" : ""}" style="display:flex;align-items:center;gap:3px;padding:2px 0;font-size:6.5px"><span style="flex:1;min-width:0">${n}</span>${TRASH7}</div>`).join("")}</div>${btns("Add effect", "Close")}</div>`));
  ghTap(dev, f, () => dev.querySelector(".vv7 span"), 1700, () => {
    dev.querySelectorAll(".dlg7").forEach(e => e.remove());
    const code = ["vec3 customEffect(vec2 uv) {", "  vec3 c = pick(uv);", "  float saturation = max(c.r, max(c.g, c.b))", "    - min(c.r, min(c.g, c.b));", "  return adjustSaturation(c, 1.15 + 0.5", "    * (1.0 - smoothstep(0.0, 0.5, saturation)));", "}"];
    dev.insertAdjacentHTML("beforeend", `<div class="dlg7" style="${DLG7_BOX};top:6%"><b style="font-size:7.5px">Edit effect</b><div style="height:11px;border-radius:3px;border:1px solid #555;font-size:6.5px;line-height:11px;padding:0 4px">Vivid colors</div><div style="border-radius:3px;background:#1b1b1b;padding:3px;font:4.5px/1.35 ui-monospace,monospace;color:#ddd;white-space:pre;overflow:hidden">${code.map(esc).join("\n")}</div>${btns("Copy code", "Cancel", "Save")}</div>`);
  });
  return "";
});

// Quick download on tap (ExternalDownloadButton.onDownloadClick; Max, Dec 3, engine+ round 2: story approved): a tap on
// the download button opens the downloader app with all its options, or, with the setting on, Morphe's quick download
// menu (showQuickDownloadMenu: a sheet with "Quick download", Video · Full HD (1080p), Audio · Medium (192 kbps), then
// All options), which starts the download in the background. Tap and hold does the other one. Drawn with Morphe's
// download button in the player's top row (addTopControl).
scen("behaviour", "external_downloader_quick_menu", (box, on) => {
  box.innerHTML = device("port", pageRows(player7(3, `<span class="dlb7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("dl", 7)}</span>`) + `<b style="font-size:7px">Building a tiny cabin</b>` + row7(2, "Up next · Night train") + row7(4, "Up next · Lo-fi beats")));
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), b = dev.querySelector(".dlb7");
  at(300, () => fingerOn(dev, f, b));
  at(600, () => tapF(f));
  const row = (n, t, sub, cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.2">${ico7(n)}<span style="min-width:0"><span>${t}</span>${sub ? `<br><span style="font-size:5.5px;color:#aaa">${sub}</span>` : ""}</span></div>`;
  if (on) {
    at(750, () => { f.classList.remove("show"); sheet7(dev, `<b style="font-size:7.5px">Quick download</b>${row("play", "Video", "Full HD (1080p)", "qv7")}${row("music", "Audio", "Medium (192 kbps)")}<i style="display:block;height:1px;background:#ffffff1f;margin:1px 0"></i>${row("gear", "All options")}`); });
    // Video: the menu closes and the downloader starts on its own, in the background
    at(1700, () => fingerOn(dev, f, dev.querySelector(".qv7")));
    at(2000, () => tapF(f));
    at(2150, () => { f.classList.remove("show"); dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()); });
    return "";
  }
  // the downloader app opens over YouTube with the video, its formats and its own Download button
  at(750, () => {
    f.classList.remove("show");
    const opt = (t, hi) => `<div style="display:flex;justify-content:space-between;padding:3px 4px;border-radius:4px;background:${hi ? "#2f3a4a" : "#232323"}"><span>${t}</span>${hi ? ico7("toggle", 7) : ""}</div>`;
    dev.insertAdjacentHTML("beforeend", `<div class="dla7" style="position:absolute;inset:0;z-index:5;background:#17181c;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:6.5px;color:#ddd">${top7("Downloader", ["more"])}${row7(3, "Building a tiny cabin")}<div style="display:flex;gap:3px">${chip7("Video", true)}${chip7("Audio")}</div>${opt("1080p · mp4", true)}${opt("720p · mp4")}${opt("480p · mp4")}<div style="justify-self:end;padding:3px 8px;border-radius:8px;background:#a8c7fa;color:#0f0f0f;font-weight:600">Download</div></div>`);
    dev.lastElementChild.animate([{ transform: "translateY(12%)", opacity: 0 }, { transform: "none", opacity: 1 }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "backwards" });
  });
  return "";
});

// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { watch7 };
expose({ watch7: () => watch7, panel7: () => panel7, seek7: () => seek7, dlMenu7: () => dlMenu7, LC_MSGS: () => LC_MSGS,
  cssColor: () => cssColor, lcChat: () => lcChat, lcPage: () => lcPage, STILL_AT: () => STILL_AT,
  ghostOff7: () => ghostOff7, ghostIco7: () => ghostIco7, ghTop7: () => ghTop7, ghWatch7: () => ghWatch7,
  ghGo: () => ghGo, ghTap: () => ghTap, GH_ON_MSG: () => GH_ON_MSG, GH_HIST: () => GH_HIST, ghCard: () => ghCard,
  ghHist7: () => ghHist7, ghSettings7: () => ghSettings7, GH_HROW: () => GH_HROW, replay7: () => replay7,
  HG_PX: () => HG_PX, hgFmt: () => hgFmt, holdg7: () => holdg7, HG_SENS: () => HG_SENS, HG_STEP: () => HG_STEP,
  hgNow: () => hgNow, TR_LINES: () => TR_LINES, trTime: () => trTime, trPanel7: () => trPanel7, clip7: () => clip7,
  copyTr7: () => copyTr7, AL_ICON: () => AL_ICON, alIco7: () => alIco7, AL_NEXT: () => AL_NEXT, AL_H: () => AL_H,
  alTop: () => alTop, alPage7: () => alPage7, VFX_CSS: () => VFX_CSS, VFX_RES: () => VFX_RES,
  vfxShader: () => vfxShader, vfxDraw: () => vfxDraw, VFX_ICO: () => VFX_ICO, VFX_LIST: () => VFX_LIST,
  TRASH7: () => TRASH7 },
  { lcChat: v => (lcChat = v), replay7: v => (replay7 = v), holdg7: v => (holdg7 = v), copyTr7: v => (copyTr7 = v),
  alPage7: v => (alPage7 = v), vfxShader: v => (vfxShader = v), vfxDraw: v => (vfxDraw = v) });
