"use strict";
// Stories: app look, navigation, ambient mode, captions, comments, Shorts and other screens.
import "./feed.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, AV, state, slid, defaults, V } from "../core.js";
import { AMB_ART, AMB_GLOW } from "../scenes/ambient.js";
import { SCN_HOLD, SCN_KNOWS, scen, scKey, device, rotate, devScale, scStretch, scSide, situation, buzz, later, at,
  KEEP, fingerTo, tapF, miniSeek, miniTime, miniVideo } from "./kit.js";
import { ytVersion, VE, entriesFor } from "./version.js";
import { keepPillIn, flash7 } from "./fullscreen.js";
import { youColor, themeColor, themeInk } from "./misc.js";
import { scLive, LIVE_GLIDE_MS, LIVE_GLIDE_EASE, liveGlide } from "./section-order.js";
import { pageRows, bar7, cmt7, toast7, sheet7, DLG7_BOX, midOf } from "../demos/more.js";
import { ico7, top7, row7, big7, item7, chip7, chips7, tgt7, swipeShort7, short7, nav7, x7, flashX7, check7, fingerOn,
  markGone, hidePage, feed7, search7, player7, chat7 } from "./kit-more.js";
import { youFilter, menuFocus, menuMarks, wholeHit } from "./feed.js";
import { watch7 } from "./playback.js";
import { sameVal } from "../list.js";

// ---------- other screens
// Fullscreen ads: the ad that covers the whole screen as a video opens. Its red outline runs round the whole ad
// (it went round the two lines of text in its middle, Max, Dec 1: "improve the red outline"), and the ad fades away
// over the page instead of folding up.
hidePage("ads", "hide_fullscreen_ads", "", player7(3) + row7(2, "Up next") + row7(4, "Up next") + `<div class="tgt7 fade7" style="position:absolute;inset:0;background:#fff;color:#111;z-index:4;display:grid;grid-template-rows:auto 1fr auto;padding:5px 6px 8px;font-size:6px"><div style="display:flex;justify-content:space-between;align-items:center"><b style="padding:1px 4px;border-radius:3px;background:#f2c200;color:#111;font-size:5.5px">Ad · 0:05</b>${ico7("close", 7, "#555")}</div><div style="display:grid;justify-items:center;align-content:center;gap:4px;text-align:center"><span style="width:26px;height:26px;border-radius:7px;background:linear-gradient(135deg,#5b8def,#9b6bf2);display:grid;place-items:center">${ico7("clock", 14, "#fff")}</span><b style="font-size:7.5px">Pocket Planner</b><span style="color:#666">Plan your week in a minute</span></div><span style="justify-self:stretch;text-align:center;padding:3px 0;border-radius:8px;background:#065fd4;color:#fff;font-weight:700">Install</span></div>`);
hidePage("channel", "hide_channel_tab", "A channel page", top7("Fjord & Timber", ["search", "more"]) + `<div style="height:18px;border-radius:2px;background:${ART[3]}"></div><div style="display:flex;gap:5px;font-size:5.5px;white-space:nowrap;border-bottom:1px solid #333;padding-bottom:2px"><span style="flex:none">Home</span><span style="flex:none">Videos</span>${tgt7("<span>Shorts</span>", 1)}${tgt7("<span>Store</span>", 1)}</div>` + row7(2, "Building a tiny cabin"), { hidden: "Channel tabs you filtered are removed" });
// Channel tab filter (LayoutComponentsFilter.hideChannelTab): a tab whose whole name is a line of the filter
// (any case) is left out of the channel's tab row; the last tab left always stays. The row scrolls sideways
// like YouTube's, turned so the pressed or switched name is in view; that tab alone is marked and leaves (Hide)
// or comes back (Show), the tabs the filter already takes out are gone from the start (Max, Dec 2: pressing a
// list's names showed nothing).
const CH_TABS = ["Home", "Videos", "Shorts", "Live", "Podcasts", "Courses", "Playlists", "Posts", "Community", "Store", "Releases", "Membership"];
scen("channel", "hide_channel_tab_filter_strings", (box, v, prev) => {
  const k = "morphe_hide_channel_tab_filter_strings", focus = menuFocus(k, v, prev), typed = youFilter(v);
  const hit = wholeHit(typed.length || focus ? typed : ["Shorts", "Store"]); // empty: what two lines would do
  const out = CH_TABS.filter(hit), keepLast = out.length === CH_TABS.length ? CH_TABS[CH_TABS.length - 1] : null;
  const gone = t => hit(t) && t !== keepLast, mine = t => focus && wholeHit([focus])(t);
  const tabs = CH_TABS.map((t, i) => `<div class="${gone(t) || mine(t) ? "tgt7 w7" : ""}" data-it="${t}"${gone(t) ? ' data-out="1"' : ""} style="flex:none"><span style="display:block;padding:0 3px 2px;${i ? "" : "border-bottom:1px solid #f1f1f1;"}">${t}</span></div>`).join("");
  box.innerHTML = device("port", pageRows(top7("Fjord & Timber", ["search", "more"]) + `<div style="height:18px;border-radius:2px;background:${ART[3]}"></div><div style="overflow:hidden;border-bottom:1px solid #333;padding-top:2px;margin-top:-2px"><div class="cht7" style="display:flex;gap:2px;font-size:5.5px;white-space:nowrap">${tabs}</div></div>` + row7(2, "Building a tiny cabin") + row7(4, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), row = dev.querySelector(".cht7"), f = focus ? row.querySelector(`[data-it="${CSS.escape(CH_TABS.find(mine) || "")}"]`) : null;
  if (f) { const was = f.classList.contains("gone7"); f.classList.remove("gone7"); const w = row.parentNode.clientWidth, end = f.offsetLeft + f.offsetWidth; if (end > w - 6) row.style.transform = `translateX(${-Math.ceil(end - w + 14)}px)`; if (was) f.classList.add("gone7"); }
  menuMarks(dev, focus && f ? focus : null, wholeHit);
  return "";
});
scen("look", "disable_layout_updates", (box, on) => {
  situation("YouTube tests a new layout on you"); // no blue line (Max, Nov 20)
  box.innerHTML = device("port", pageRows(feed7(`<div class="ly7" style="display:grid;gap:5px;transition:opacity .3s">${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}</div>`)));
  const dev = box.querySelector(".dev"), ly = dev.querySelector(".ly7");
  // the server's message stays to be read before the outcome (Max, round 9: it showed for 1/20 s, as a flash, because
  // the lead-in trim moved the outcome to the start: at(0, KEEP) keeps the wait)
  toast7(dev, "Server: try layout B", "50%");
  at(0, KEEP);
  at(1000, () => { dev.querySelector(".t7")?.remove(); if (on) { x7(dev, ly); later(() => { dev.querySelector(".x7")?.remove(); check7(dev, "Layout stays the same"); }, 600); } else { ly.style.opacity = 0; later(() => { ly.innerHTML = `<div style="display:grid;grid-template-columns:1fr 1fr;gap:3px">${[3, 4, 5, 6].map(i => `<div style="height:22px;border-radius:3px;background:${ART[i]}"></div>`).join("")}</div>`; ly.style.opacity = 1; }, 300); } });
  return on ? "Server-side layout experiments are ignored" : "YouTube can switch your layout at any time (stock)";
});
// A phone's status bar in the stories: the clock left, wifi and battery right, on black (YouTube's status bar over its
// pages). extra: more of its style (a story that moves it).
const sbar7 = (extra = "") => `<div class="sb7" style="position:absolute;left:0;right:0;top:0;height:8px;background:#000;color:#fff;font-size:5px;display:flex;justify-content:space-between;align-items:center;padding:0 5px;z-index:3;${extra}"><span>9:41</span><span style="display:flex;gap:2px;align-items:center">${ico7("wifi", 6)}<i style="width:8px;height:4px;border:1px solid #fff;border-radius:1px;box-sizing:border-box;background:linear-gradient(90deg,#fff 70%,transparent 70%)"></i></span></div>`;
// Fix status bar covering the top bars (HideStatusBarPatch, FIX_STATUS_BAR_LAYOUT, on by default; Max, Dec 2: checked
// against Morphe's code): on the phones where YouTube's classes read its edge-to-edge flag differently
// (useEdgeToEdgeTopBar, issue 2969), the window is drawn behind the status bar while the top bar makes no room for it,
// so the status bar covers the top bar (the logo and its buttons slip under it); and the player, given the status
// bar's inset twice (getPlayerStableInsets), opens below an empty bar as tall as the status bar. On, the first value
// read is used everywhere: the top bar sits right below the status bar and the player right under it. The feed lays
// itself out, then a video is opened.
scen("look", "fix_status_bar_layout", (box, on) => {
  const gap = on ? 8 : 16; // where the player starts: right under the status bar, or under its inset given twice
  box.innerHTML = device("port", sbar7()
    + `<div class="pg7" style="position:absolute;left:0;right:0;top:8px;bottom:0;background:#0f0f0f;padding:3px 6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:7px;color:#ddd">${feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))}</div>`
    + `<div class="wp7" style="position:absolute;inset:0;background:#000;z-index:2;opacity:0;font-size:7px;color:#ddd"><div style="position:absolute;left:0;right:0;top:${gap}px;bottom:0;background:#0f0f0f"><div style="height:52px;background:${ART[3]}"></div><div style="display:grid;gap:4px;padding:5px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}${row7(2, "Up next")}</div></div></div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), pg = dev.querySelector(".pg7"), wp = dev.querySelector(".wp7");
  // the window is laid out: Off, it is drawn behind the status bar and the top bar slides up under it
  at(250, () => { if (!on) pg.animate([{ top: "8px" }, { top: "0px" }], { duration: 380 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  at(1000, () => fingerOn(dev, f, dev.querySelector(".th7")));
  at(1300, () => tapF(f));
  at(1420, () => { f.classList.remove("show"); wp.animate([{ opacity: 0, transform: "translateY(24px)" }, { opacity: 1, transform: "none" }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  return "";
});
// Keep player below display cutout (HideStatusBarPatch, morphe_hide_status_bar_avoid_cutout; Max, Dec 2, round 16:
// "make animation"): a video plays in portrait on a phone with a camera punch hole, and the status bar is hidden
// (Hide status bar, which this one needs). The status bar slides away; Off, the video moves up into its room and the
// camera hole sits over the picture; On, the video stays below the cutout and an empty black bar is left at the top.
scen("look", "hide_status_bar_avoid_cutout", (box, on) => {
  const cut = 8; // the cutout's band: the status bar's height
  box.innerHTML = device("port", sbar7()
    + `<div class="wv7" style="position:absolute;left:0;right:0;top:${cut}px;bottom:0;background:#0f0f0f;font-size:7px;color:#ddd"><div class="vd7" style="height:52px;background:${ART[3]}"></div><div style="display:grid;gap:4px;padding:5px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}${row7(2, "Up next")}${row7(4, "Night train to Bodø")}</div></div>`
    + `<i class="cam7" style="position:absolute;left:50%;top:1.5px;width:5px;height:5px;margin-left:-2.5px;border-radius:50%;background:#000;box-shadow:0 0 0 .6px #2a2a2a;z-index:4"></i>`);
  const dev = box.querySelector(".dev"), q = s => dev.querySelector(s), o = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  // the status bar goes away (Hide status bar)
  at(450, () => q(".sb7").animate([{ opacity: 1 }, { opacity: 0 }], o(260)));
  // Off: the video takes the room, under the camera hole; On: it stays where it was, below the cutout
  at(800, () => { if (!on) { const v = q(".wv7"); v.style.transition = `top ${380 * scStretch}ms cubic-bezier(.2,.8,.2,1)`; v.style.top = "0px"; } });
  return "";
});
// Hide status bar in tabletop mode (HideStatusBarPatch.TabletopStatusBar; Max, Dec 2: no animation): a foldable is
// half folded while a video plays. YouTube's tabletop layout puts the video on the upper half and its controls on the
// lower half; On, the status bar goes away while that layout shows and the video takes its room (Hide status bar,
// which hides it everywhere, locks this one).
// The phone itself folds (Max, Dec 2, round 14: the animation was not very good): the two halves have their own frame,
// the upper one stays upright and the lower one is laid down towards you, as on a table, so it reads as a foldable.
scen("look", "hide_status_bar_tabletop", (box, on) => {
  const hinge = 84; // the fold, across the middle of the screen
  const half = (cls, css, inner) => `<div class="${cls}" style="position:absolute;left:-3px;right:-3px;border:3px solid #555;background:#0f0f0f;overflow:hidden;${css}">${inner}</div>`;
  box.innerHTML = device("port", half("hu7", `top:-3px;height:${hinge + 3}px;border-bottom-width:1px;border-radius:14px 14px 2px 2px;background:#000`,
      sbar7()
      + `<div class="vd7" style="position:absolute;left:0;right:0;top:8px;height:52px;background:${ART[3]}"></div>`
      + `<div class="up7" style="position:absolute;left:5px;right:5px;top:64px;display:grid;gap:4px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}</div>`)
    + half("lo7", `top:${hinge}px;bottom:-3px;border-top-width:1px;border-radius:2px 2px 14px 14px;transform-origin:50% 0`,
      `<div class="rw7" style="position:absolute;inset:4px 5px;display:grid;gap:5px;align-content:start;font-size:7px;color:#ddd">${row7(2, "Up next")}${row7(4, "Night train to Bodø")}${row7(5, "Rain on a tin roof")}</div>
        <div class="ct7" style="position:absolute;inset:0;display:grid;align-content:start;gap:9px;padding:14px 9px 0;opacity:0">
          <div style="display:flex;justify-content:space-between;font-size:5px;color:#aaa"><span>3:12</span><span>12:48</span></div>
          <div style="height:2px;border-radius:1px;background:#444;position:relative"><i style="position:absolute;left:0;top:0;bottom:0;width:26%;background:#f03"></i><i style="position:absolute;left:26%;top:50%;width:6px;height:6px;margin:-3px;border-radius:50%;background:#f03"></i></div>
          <div style="display:flex;justify-content:center;gap:14px;align-items:center">${ico7("prev", 9)}<span style="display:grid;place-items:center;width:17px;height:17px;border-radius:50%;background:rgba(255,255,255,.12)">${ico7("pause", 10)}</span>${ico7("next", 9)}</div></div>`),
    "border-color:transparent;background:transparent;overflow:visible;contain:size layout");
  const dev = box.querySelector(".dev"), q = s => dev.querySelector(s), ease = "cubic-bezier(.2,.8,.2,1)", o = ms => ({ duration: ms * scStretch, easing: ease, fill: "forwards" });
  const fade = (el, to, ms = 250) => el.animate([{ opacity: +getComputedStyle(el).opacity }, { opacity: to }], o(ms));
  // the lower half is laid down towards you (its far edge stays at the hinge, its near edge comes closer and
  // looks wider), and YouTube switches to its tabletop layout
  at(300, () => q(".lo7").animate([{ transform: "perspective(600px) rotateX(0)", filter: "brightness(1)" }, { transform: "perspective(600px) rotateX(62deg)", filter: "brightness(.85)" }], o(560)));
  at(700, () => {
    fade(q(".up7"), 0); fade(q(".rw7"), 0); fade(q(".ct7"), 1, 320);
    q(".vd7").animate([{ top: "8px", height: "52px" }, { top: "8px", height: hinge - 9 + "px" }], o(420));
  });
  // On: the status bar slides away and the video grows into its room
  at(1350, () => {
    if (!on) return;
    q(".sb7").animate([{ transform: "none" }, { transform: "translateY(-100%)" }], o(320));
    q(".vd7").animate([{ top: "8px", height: hinge - 9 + "px" }, { top: "0px", height: hinge - 1 + "px" }], o(320));
  });
  return "";
});
// Enable gradient loading screen (ThemePatch.gradientLoadingScreenEnabled turns on YouTube's own flag; Max, Dec 2: no
// animation): YouTube is opened from the home screen, and while its feed loads the placeholders are YouTube's solid
// grey boxes, or, On, boxes with a light gradient sweeping across them; then the videos come in.
scen("look", "gradient_loading_screen", (box, on) => {
  const sk = (h, w = "100%", r = 3) => `<i class="sk7" style="display:block;height:${h}px;width:${w};border-radius:${r}px;background:${on ? "linear-gradient(110deg,#262626 30%,#454545 50%,#262626 70%) 0 0/300% 100%" : "#272727"}"></i>`;
  const ph = (n) => `<div style="display:grid;gap:3px">${sk(38)}<div style="display:flex;gap:3px;align-items:center"><i style="width:9px;height:9px;border-radius:50%;background:#272727;flex:none"></i>${sk(5, "70%")}</div>${sk(4, n % 2 ? "45%" : "55%")}</div>`;
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <div class="app7" style="position:absolute;inset:0;opacity:0">${pageRows(top7() + `<div style="display:flex;gap:3px">${[16, 20, 14, 18].map(w => sk(9, w + "px", 4)).join("")}</div>` + ph(1) + ph(2))}
      <div class="fe7" style="position:absolute;inset:0;opacity:0">${pageRows(feed7(big7(2, "Night train to Bodø") + big7(4, "Building a tiny cabin")))}</div></div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), app = dev.querySelector(".app7"), ic = dev.querySelector(".ic7"), W = dev.clientWidth, H = dev.clientHeight;
  const r = ic.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / (dev.offsetWidth || 1);
  const ix = (r.left - d.left + r.width / 2) / k - dev.clientLeft, iy = (r.top - d.top + r.height / 2) / k - dev.clientTop;
  app.style.clipPath = `circle(0 at ${ix}px ${iy}px)`;
  // the gradient sweeps across the placeholders the whole time they show (YouTube's shimmer)
  if (on) dev.querySelectorAll(".sk7").forEach(e => e.animate([{ backgroundPosition: "100% 0" }, { backgroundPosition: "-200% 0" }], { duration: 1300, iterations: Infinity }));
  at(150, () => fingerTo(f, ix, iy));
  at(450, () => tapF(f));
  at(600, () => { f.classList.remove("show"); app.animate([{ opacity: 0, clipPath: `circle(0 at ${ix}px ${iy}px)` }, { opacity: 1, clipPath: `circle(${Math.hypot(W, H)}px at ${ix}px ${iy}px)` }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  // the feed has loaded: the videos fade in over the placeholders
  at(2300, () => dev.querySelector(".fe7").animate([{ opacity: 0 }, { opacity: 1 }], { duration: 300 * scStretch, easing: "ease-out", fill: "forwards" }));
  return "";
});
// Morphe: "Morphe messages, such as the confirmation of a player button, are shown in the YouTube snackbar
// instead of a popup". Off is the popup (an Android toast), On is YouTube's own snackbar. The two sides
// used to be the other way round, and showed a YouTube message instead of a Morphe one (audit, Nov 24).
// Drawn from NativeSnackbarPatch: On runs the command a server response uses (AddToToastAction), so the
// message is YouTube's own snackbar: a bar the width of the screen less its margins, sliding up from the
// bottom and resting right on the navigation bar (Morphe removes the extra room YouTube left under it),
// shown for YouTube's fixed time, one message at a time. Off is Android's toast: a small pill with the app
// icon, floating well above the bottom, fading in and out. No lines (Max, Nov 25): the phones tell it.
// Show messages in YouTube snackbar (NativeSnackbarPatch): On, YouTube's own snackbar (AddToToastAction) rests
// right on the navigation bar; Off, Android's toast with the app's icon. Copying the link three times in a
// row (Max, Nov 25 14:35: loop it 3x, 10% faster). Each message comes in and goes with its own animation
// (WAAPI: the On side's transition used to start late and leave the bar half under the navigation bar).
const SNACK_LOOP = 2900, SNACK_N = 3; // one copy and its message, 10% quicker than the 3.2 s it was
scen("look", "native_snackbar", (box, on) => {
  box.innerHTML = device("port", watch7(`<span class="cl7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("link", 7)}</span>`) + nav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const msg = on
    ? `<div class="msg7" style="position:absolute;left:4px;right:4px;bottom:17px;z-index:3;padding:5px 6px;border-radius:4px;background:#f1f1f1;color:#0f0f0f;font-size:6.5px;line-height:1.2;box-shadow:0 2px 6px rgba(0,0,0,.4);opacity:0">Link copied to clipboard</div>`
    : `<div class="msg7" style="position:absolute;left:50%;bottom:34px;translate:-50% 0;z-index:3;width:max-content;max-width:86%;padding:3px 8px 3px 4px;border-radius:9px;background:#3a3a3a;color:#fff;font-size:6px;line-height:1.2;display:flex;gap:4px;align-items:center;box-shadow:0 2px 6px rgba(0,0,0,.4);opacity:0"><span style="width:8px;height:8px;border-radius:50%;background:#ff0033;flex:none;display:grid;place-items:center">${ico7("play", 5)}</span>Link copied to clipboard</div>`;
  const shown = on ? [{ transform: "translateY(6px)", opacity: 0 }, { transform: "none", opacity: 1 }] : [{ opacity: 0 }, { opacity: 1 }];
  for (let r = 0; r < SNACK_N; r++) {
    const t = r * SNACK_LOOP;
    at(t + 220, () => fingerOn(dev, f, dev.querySelector(".cl7"))); at(t + 540, () => tapF(f));
    at(t + 765, () => {
      f.classList.remove("show"); dev.querySelector(".msg7")?.remove();
      dev.insertAdjacentHTML("beforeend", msg);
      dev.querySelector(".msg7").animate(shown, { duration: on ? 250 : 220, easing: "cubic-bezier(.2, .8, .3, 1)", fill: "forwards" });
    });
    // YouTube's snackbar and the toast both go after a short while: the bar slides back down, the toast fades
    at(t + 2500, () => { const m = dev.querySelector(".msg7"); if (m) m.animate([...shown].reverse(), { duration: 200, easing: "cubic-bezier(.4, 0, 1, 1)", fill: "forwards" }); });
  }
  return "";
});
SCN_HOLD.morphe_native_snackbar = SNACK_LOOP * SNACK_N + 200; // all three messages, each with its going
hidePage("look", "override_youtube_music_buttons", "Tapping a YouTube Music link", feed7(big7(6, "Midnight Tapes · Neon Fjord")) + tgt7(`<div style="padding:3px;border-radius:4px;background:#1b1b1b;font-size:6px;display:flex;gap:3px;align-items:center">${ico7("music", 7, "#ff0033")}Opens your preferred music app</div>`), { invert: true, shown: "Music buttons open your preferred music app", hidden: "Music buttons open the stock YouTube Music (stock)" });
// Morphe's settings search (BaseSearchViewController): with the box empty it shows "Recent searches" and Clear history
hidePage("look", "settings_search_history", "", `<div style="display:flex;gap:4px;align-items:center">${ico7("back")}<div style="flex:1;min-width:0;height:11px;border-radius:6px;background:#272727;font-size:6.5px;line-height:11px;padding:0 5px;color:#888">Search settings</div></div>` + tgt7(`<div style="display:grid;gap:2px"><b style="font-size:6.5px;color:#aaa">Recent searches</b>${item7("clock", "speed")}${item7("clock", "captions")}<div style="font-size:6px;color:#3ea6ff">Clear history</div></div>`), { invert: true });
// Show Morphe setting icons: the icons beside the sections of Morphe's own settings screen (not YouTube's
// menus). Tap Morphe in YouTube's settings, the Morphe screen slides in with or without its icons.
scen("look", "show_menu_icons", (box, on) => {
  situation("Opening Morphe settings");
  const secs = [["dollar", "Ads"], ["home", "Feed"], ["layout", "General"], ["tv", "Player"], ["shorts", "Shorts"], ["timer", "SponsorBlock"], ["gesture", "Swipe controls"], ["speed", "Video"]];
  const row = ([i, t]) => `<div style="display:flex;gap:6px;align-items:center;height:11px;white-space:nowrap">${on ? ico7(i, 8) : ""}<span>${t}</span></div>`;
  box.innerHTML = device("port", pageRows(top7("Settings", ["search"]) + ["General", "Account", "Notifications", "Privacy"].map(t => `<div style="height:11px;display:flex;align-items:center">${t}</div>`).join("") + `<div class="mo7" style="height:11px;display:flex;align-items:center;gap:5px;font-weight:700">Morphe</div>`)
    + `<div class="ms7" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-auto-rows:max-content;gap:5px;font-size:7px;color:#ddd;transform:translateX(100%);transition:transform .4s var(--ease)">${top7("Morphe", ["search"])}${secs.map(row).join("")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mo = dev.querySelector(".mo7");
  at(150, () => { const k = devScale(dev), d = dev.getBoundingClientRect(), r = mo.getBoundingClientRect(); fingerTo(f, (r.left - d.left) / k + 14, (r.top - d.top + r.height / 2) / k); });
  at(450, () => tapF(f));
  at(550, () => { dev.querySelector(".ms7").style.transform = "none"; f.classList.remove("show"); }); // the finger leaves, so the list reads clearly
  return on ? "Each Morphe settings section has its icon" : "Morphe settings sections are text only";
});
// The version YouTube is told (Spoof app version, and its target: Max, Dec 2, the target had no story; its default is
// the one Morphe's patch sets, 20.13.41): the About line turns from the version YouTube really is (the preview's
// version) to the older one.
function spoofStory(box, ver) {
  box.innerHTML = device("port", pageRows(top7("Settings", ["search"]) + `<div style="display:grid;gap:3px;font-size:6.5px"><div>About</div><div style="color:#aaa">App version YouTube sees</div><b class="v7 chg7" style="font-size:8px;transition:opacity .25s">${ytVersion}</b></div>` + feed7(big7(3, ""))));
  const v = box.querySelector(".dev .v7");
  at(300, () => { if (!ver) return; v.style.opacity = 0; later(() => { v.textContent = ver; v.style.opacity = 1; }, 260); });
  // (no message pill naming what the version brings back, Max, Nov 25: the version shown is the story)
}
const spoofLabel = val => { const e = entriesFor("morphe_spoof_app_version_target").find(x => sameVal(x.value, val)); return String(e ? e.label : val).split(" - ")[0]; };
scen("look", "spoof_app_version", (box, on) => { spoofStory(box, on && spoofLabel(V("morphe_spoof_app_version_target"))); return ""; });
scen("look", "spoof_app_version_target", (box, v) => { spoofStory(box, spoofLabel(v)); return ""; });
// Morphe: "Use the theme color for text and icons" (ThemeColorPatch.getForegroundColor): the text and icons
// YouTube draws in its own white (#F1F1F1, dark theme) or black (#0F0F0F, light theme) take the colour of the
// other theme instead, so the dark theme writes in your light theme's colour. Drawn with your colours: the
// dark theme unless it is App default (then nothing changes there, and the light theme is shown); when the
// other theme's colour is too close to the stock white / black to see, Light pink / Material You (Primary)
// stand in so the change can be seen.
// (Max, Nov 25: the look must follow the theme settings as Morphe's code does; it used to show a made-up teal.)
// (Max, Dec 2: Off and On did nothing: the words only changed colour where they stood. The You page is opened from
// the feed, so both phones move, and the feed, its navigation bar and the You page are written in the stock colour or
// the other theme's.)
scen("look", "theme_color_change_foreground", (box, on) => {
  const dark = V("morphe_theme_color_dark") !== "APP_DEFAULT", bg = themeColor(dark), stock = dark ? "#f1f1f1" : "#0f0f0f";
  const near = (x, y) => [1, 3, 5].every(i => Math.abs(parseInt(x.substr(i, 2), 16) - parseInt(y.substr(i, 2), 16)) < 24);
  let ink = themeColor(!dark); if (near(ink, stock)) ink = dark ? "#fccff3" : youColor("MATERIAL_YOU_PRIMARY", true);
  const fg = on ? ink : stock;
  const items = [["clock", "History"], ["plist", "Playlists"], ["dl", "Downloads"], ["gear", "Settings"]];
  const you = `<div class="yu7" style="position:absolute;left:0;right:0;top:0;bottom:16px;background:${bg};padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:7px;color:${fg};opacity:0">${top7("You", ["cast", "search", "gear"])}<div style="display:grid;gap:3px">${items.map(([i, t]) => `<div style="display:flex;gap:5px;align-items:center">${I(i, "ico", 'style="width:9px;height:9px"')}<span>${t}</span></div>`).join("")}</div></div>`;
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + nav7() + you);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), pg = dev.querySelector(".pg7"), nav = pg.nextElementSibling, yu = dev.querySelector(".yu7");
  dev.style.background = bg; pg.style.background = bg; pg.style.color = fg; nav.style.background = bg;
  dev.querySelectorAll("svg.ico").forEach(e => { if (!e.closest(".finger")) e.style.fill = fg; });
  at(500, () => fingerOn(dev, f, nav.lastElementChild));
  at(800, () => tapF(f));
  at(920, () => { f.classList.remove("show"); yu.animate([{ opacity: 0, transform: "translateX(16px)" }, { opacity: 1, transform: "none" }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  return "";
});
// The phone's home screen, one drawing for every story that leaves YouTube or opens it (Max, Dec 1: Background play
// said "Home screen" in grey on a plain box; the one drawn for Autoplay in background is used everywhere): wallpaper,
// status bar, clock widget, app tiles with their glyphs, a search bar and a dock whose last tile is YouTube (o.app:
// another tile there, class ic7, so a story can tap it; o.grid: other apps in place of the tiles).
const hsTile = (n, c) => `<i style="width:12px;height:12px;border-radius:4px;background:${c};display:grid;place-items:center;box-shadow:0 1px 2px rgba(0,0,0,.35)">${ico7(n, 7)}</i>`;
function homeScreen7(o = {}) {
  const grid = [["phone7", "#34a853"], ["chat", "#1a73e8"], ["image", "#ea4335"], ["music", "#f29900"], ["clock", "#5f6368"], ["gear", "#80868b"], ["search", "#9334e6"], ["bookmark", "#00897b"]].map(([n, c]) => hsTile(n, c)).join("");
  const dock = [["phone7", "#34a853"], ["chat", "#1a73e8"], ["image", "#ea4335"]].map(([n, c]) => hsTile(n, c)).join("") + `<span class="ic7" style="display:grid">${o.app || hsTile("play", "#ff0033")}</span>`;
  return `<div style="position:absolute;inset:0;background:radial-gradient(circle at 20% 15%,#6d5bd0 0,transparent 45%),radial-gradient(circle at 85% 70%,#1f8a9e 0,transparent 50%),linear-gradient(170deg,#2a2f6b,#121628 70%)"></div>`
    + `<div style="position:absolute;left:6px;right:6px;top:3px;display:flex;justify-content:space-between;align-items:center;font-size:5px;color:#fff"><span>9:41</span><span style="display:flex;gap:2px;align-items:center">${ico7("wifi", 6)}<i style="width:8px;height:4px;border:1px solid #fff;border-radius:1px;box-sizing:border-box;background:linear-gradient(90deg,#fff 70%,transparent 70%)"></i></span></div>`
    + `<div style="position:absolute;left:8px;top:14px;color:#fff;line-height:1"><div style="font-size:19px;font-weight:300;letter-spacing:-.5px">9:41</div><div style="font-size:5.5px;opacity:.85;margin-top:2px">Mon, Nov 30 · 4°</div></div>`
    + (o.grid || `<div style="position:absolute;left:8px;right:8px;top:48px;display:grid;grid-template-columns:repeat(4,12px);justify-content:space-between;row-gap:8px">${grid}</div>`)
    + `<div style="position:absolute;left:8px;right:8px;bottom:30px;height:11px;border-radius:6px;background:rgba(255,255,255,.88);display:flex;align-items:center;gap:3px;padding:0 4px;box-sizing:border-box">${ico7("search", 6, "#5f6368")}<i style="flex:1"></i>${ico7("mic", 6, "#5f6368")}</div>`
    + `<div style="position:absolute;left:5px;right:5px;bottom:6px;height:18px;border-radius:7px;background:rgba(255,255,255,.14);display:flex;justify-content:space-around;align-items:center">${dock}</div>`;
}
// Startup animation (Max, Nov 25: it did nothing): opening the app from the home screen, as Morphe plays it.
// Drawn from SplashAnimationPatch and Morphe's own animation file (custom-branding/raw/morphe_startup_animation
// .json, 42 frames at 60 fps): the Morphe mark's left pillar (#1E5AA8) and right pillar (#00AFAE) grow up from
// their feet with a small overshoot (frames 0-18 and 3-21), the wave (gradient #1E5AA8 to #00AFAE) rises 26 units
// into place (5-21), the mark grows from 33.3 to 37% (0-28) and a white sheen sweeps across it (23-39).
// - Color / Monochrome: YouTube's own one-second logo animation, in red or in the theme's foreground colour.
// - Morphe Color / Morphe Monochrome: the Morphe animation above, in its colours or in the foreground colour.
// - Glow / Morphe Glow 1 / Morphe Glow 2 (Rive, 21.30+ and 21.39+): the logo comes into focus out of a coloured
//   glow, for as long as Startup animation duration says (1200 ms by default); a tap skips it.
// - Disabled: Android's splash shows the plain icon for a moment and the app opens.
// The splash is drawn in the theme's background colour (Morphe's splash theme follows the theme colour).
const MORPHE_MARK = {
  wave: "M127 108C93 108 83 133 83 148L83 202C113 169 158 229 163 235C191 267 207 322 256 324C304 322 323 268 349 235C349 235 394 161 429 155C429 127 418 108 385 108C351 108 327 158 310 180C293 202 285 226 256 226C227 226 218 201 202 180C185 158 161 108 127 108Z",
  right: "M349 285L349 370C350 391 368 408 389 408C410 408 428 391 429 370L429 182C418 168 355 245 349 285Z",
  left: "M123 140C102 140 84 157 83 178L83 370C84 391 102 408 123 408C144 408 162 391 163 370L163 178C162 157 144 140 123 140Z",
};
let markN = 0;
function morpheMark(size, mono) {
  const id = "mm" + (++markN), fill = c => mono ? mono : c;
  return `<svg class="mark7" viewBox="83 108 346 300" style="width:${size}px;height:${size * 300 / 346}px;overflow:visible"><defs><linearGradient id="${id}g" gradientUnits="userSpaceOnUse" x1="83" y1="216" x2="429" y2="216"><stop offset="0" stop-color="${fill("#1e5aa8")}"/><stop offset="1" stop-color="${fill("#00afae")}"/></linearGradient>
    <clipPath id="${id}c"><path d="${MORPHE_MARK.wave}"/><path d="${MORPHE_MARK.left}"/><path d="${MORPHE_MARK.right}"/></clipPath></defs>
    <path class="pl7" d="${MORPHE_MARK.left}" fill="${fill("#1e5aa8")}" style="transform-origin:123px 408px"/><path class="pr7" d="${MORPHE_MARK.right}" fill="${fill("#00afae")}" style="transform-origin:389px 408px"/>
    <path class="wv7" d="${MORPHE_MARK.wave}" fill="url(#${id}g)"/><g clip-path="url(#${id}c)"><rect class="sh7" x="-32" y="-104" width="64" height="720" fill="#fff" fill-opacity=".55" transform="translate(0 0)" style="transform:translate(-120px,0) rotate(20deg);transform-box:view-box;transform-origin:0 256px"/></g></svg>`;
}
// YouTube's logo: the rounded red tile with its white play triangle (or the theme's foreground colour)
const ytLogo = (size, mono, bg) => `<svg class="ytl7" viewBox="0 0 28 20" style="width:${size}px;height:${size * 20 / 28}px"><rect width="28" height="20" rx="5.6" fill="${mono || "#ff0033"}"/><path d="M11.2 5.6v8.8l7.6-4.4z" fill="${mono ? bg : "#fff"}"/></svg>`;
const LOTTIE_EASE = "cubic-bezier(.2,.2,.1,1)", F60 = n => n * 1000 / 60;
function playMorpheMark(svg) {
  const o = (f0, f1) => ({ delay: F60(f0), duration: F60(f1 - f0), easing: LOTTIE_EASE, fill: "both" });
  svg.querySelector(".pl7").animate([{ transform: "scaleY(0)" }, { transform: "scaleY(1.06)", offset: 12 / 18 }, { transform: "scaleY(1)" }], o(0, 18));
  svg.querySelector(".pr7").animate([{ transform: "scaleY(0)" }, { transform: "scaleY(1.06)", offset: 12 / 18 }, { transform: "scaleY(1)" }], o(3, 21));
  svg.querySelector(".wv7").animate([{ transform: "translateY(26px)" }, { transform: "translateY(0)" }], o(5, 21));
  svg.animate([{ transform: "scale(.9)" }, { transform: "scale(1)" }], o(0, 28));
  svg.querySelector(".sh7").animate([{ transform: "translate(-40px,0) rotate(20deg)" }, { transform: "translate(560px,0) rotate(20deg)" }], { delay: F60(23), duration: F60(16), easing: "cubic-bezier(.45,0,.8,.2)", fill: "both" });
}
const SPLASH_RIVE = new Set(["RIVE_GLOW", "RIVE_GLOW_MORPHE", "RIVE_GLOW_MORPHE_2"]);
// How long each style keeps the splash up before the app shows (Disabled: Android's splash, a moment; the Glow styles
// play for Startup animation duration, sped up or slowed down to end then, ThemePatch.getRiveSplashScreenDuration)
const splashLen = (style, glowMs) => style === "DISABLED" ? 220 : SPLASH_RIVE.has(style) ? Math.max(200, Number(glowMs) || 1200)
  : /^MORPHE/.test(style) ? F60(42) + 120 : 1000;
// Both phones of a comparison open the app at the same moment (Max, Dec 2: the two sides' timings did not match): the
// shorter style plays its animation and keeps its logo up until the longer one ends, so with a Glow style on either
// side, Startup animation duration sets when both open.
function splashStory(box, style, glowMs, other) {
  const end = Math.max(splashLen(style, glowMs), other == null ? 0 : splashLen(String(other), glowMs));
  const bg = themeColor(true), ink = themeInk(true), mono = /BLACK_AND_WHITE|MONOCHROME/.test(style) ? ink : null;
  const morphe = /^MORPHE|^RIVE_GLOW_MORPHE/.test(style);
  const icon = `<span style="width:20px;height:20px;border-radius:6px;background:#0f1a2b;display:grid;place-items:center">${morpheMark(13)}</span>`;
  // the home screen every story uses, with the patched app's icon in the dock
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7({ app: `<span style="width:12px;height:12px;border-radius:4px;background:#0f1a2b;display:grid;place-items:center;box-shadow:0 1px 2px rgba(0,0,0,.35)">${morpheMark(8)}</span>` })}</div>
    <div class="spl7" style="position:absolute;inset:0;background:${bg};display:grid;place-items:center;opacity:0;clip-path:circle(0 at 80% 84%)"></div>
    <div class="app7" style="position:absolute;inset:0;opacity:0">${pageRows(feed7(`${big7(2, "Night train to Bodø")}${big7(4, "Building a tiny cabin")}`)).replace("background:#0f0f0f", `background:${bg}`)}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), spl = dev.querySelector(".spl7"), app = dev.querySelector(".app7");
  const ic = dev.querySelector(".ic7"), W = dev.clientWidth, H = dev.clientHeight;
  const r = ic.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / (dev.offsetWidth || 1);
  const ix = (r.left - d.left + r.width / 2) / k - dev.clientLeft, iy = (r.top - d.top + r.height / 2) / k - dev.clientTop;
  spl.style.clipPath = `circle(0 at ${ix}px ${iy}px)`;
  at(120, () => fingerTo(f, ix, iy));
  at(420, () => tapF(f));
  const T0 = 540, open = () => spl.animate([{ opacity: 0, clipPath: `circle(0 at ${ix}px ${iy}px)` }, { opacity: 1, clipPath: `circle(${Math.hypot(W, H)}px at ${ix}px ${iy}px)` }], { duration: 260, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  // the splash lasts as long as the style plays, in real time (at() stretches a story to fill its round)
  const show = ms => later(() => app.animate([{ opacity: 0, transform: "scale(.96)" }, { opacity: 1, transform: "none" }], { duration: 220, easing: "ease-out", fill: "forwards" }), 260 + ms);
  at(T0, () => { f.classList.remove("show"); open(); });
  if (style === "DISABLED") { // Android's own splash: the plain icon, then the app
    at(T0, () => { spl.innerHTML = icon.replace("width:20px;height:20px", "width:26px;height:26px"); show(end); });
    return;
  }
  if (SPLASH_RIVE.has(style)) { // the logo comes into focus out of its glow, as long as the duration says
    const ms = Math.max(200, Number(glowMs) || 1200), logo = morphe ? morpheMark(34, mono) : ytLogo(34, mono, bg);
    const glow = morphe ? "radial-gradient(circle,rgba(30,90,168,.9),rgba(0,175,174,.55) 45%,transparent 70%)" : "radial-gradient(circle,rgba(255,0,51,.85),rgba(255,120,60,.5) 45%,transparent 70%)";
    at(T0, () => {
      spl.innerHTML = `<div style="position:relative;display:grid;place-items:center"><i class="gl7" style="position:absolute;width:80px;height:80px;border-radius:50%;background:${glow}"></i><div class="lg7" style="position:relative">${logo}</div></div>`;
      spl.querySelector(".gl7").animate([{ opacity: 0, transform: "scale(.4)" }, { opacity: 1, transform: "scale(1.1)", offset: .45 }, { opacity: 0, transform: "scale(1.5)" }], { duration: ms, easing: "ease-out", fill: "both" });
      spl.querySelector(".lg7").animate([{ opacity: 0, filter: "blur(6px)", transform: "scale(1.25)" }, { opacity: 1, filter: "blur(0)", transform: "scale(1)", offset: .6 }, { opacity: 1, filter: "blur(0)", transform: "scale(1)" }], { duration: ms, easing: "cubic-bezier(.2,.8,.2,1)", fill: "both" });
      show(end);
    });
    return;
  }
  if (morphe) { at(T0, () => { spl.innerHTML = morpheMark(34, mono); playMorpheMark(spl.querySelector("svg")); show(end); }); return; }
  // YouTube's own logo animation (one second): the tile pops in, the triangle follows
  at(T0, () => {
    spl.innerHTML = ytLogo(34, mono, bg);
    const s = spl.querySelector("svg");
    s.animate([{ transform: "scale(0)" }, { transform: "scale(1.12)", offset: .45 }, { transform: "scale(.96)", offset: .7 }, { transform: "scale(1)" }], { duration: 700, easing: "cubic-bezier(.2,.8,.2,1)", fill: "both" });
    s.querySelector("path").animate([{ opacity: 0, transform: "scale(.3)" }, { opacity: 1, transform: "scale(1)" }], { delay: 300, duration: 400, easing: "cubic-bezier(.2,.8,.2,1)", fill: "both" });
    s.querySelector("path").style.transformOrigin = "14px 10px";
    show(end);
  });
}
// Continue watching on startup (PlaybackSessionPatch, Morphe 2.5.0-dev.8; Max, Dec 2: a new setting, animate): the
// video you were watching and its queue are saved on the phone; when YouTube is opened again it comes back in the
// miniplayer where you left it, paused (patch_startSessionPaused). Off, YouTube opens on its home feed alone. The
// story opens YouTube from the home screen; the miniplayer is drawn as the picked Miniplayer type draws it (a strip
// over the navigation bar for the minimal bars, a small floating player otherwise).
scen("miniplayer", "miniplayer_restore_session", (box, on) => {
  const bar = /^MINIMAL_BAR/.test(String(V("morphe_miniplayer_type")));
  const mini = bar
    ? `<div class="rs7" style="position:absolute;left:4px;right:4px;bottom:20px;height:18px;border-radius:5px;background:#212121;display:flex;gap:4px;align-items:center;padding-right:4px;overflow:hidden;z-index:3;opacity:0"><div style="width:28px;height:18px;background:${ART[1]};flex:none"></div><span style="flex:1;min-width:0;font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Night train to Bodø</span><span class="pp7" style="display:grid">${ico7("play", 8)}</span>${ico7("close", 8)}<i class="pr7" style="position:absolute;left:0;bottom:0;height:1px;width:42%;background:#f03"></i></div>`
    : `<div class="rs7" style="position:absolute;right:6px;bottom:20px;width:44px;height:25px;border-radius:4px;background:${ART[1]};box-shadow:0 2px 6px #000;overflow:hidden;z-index:3;opacity:0"><span class="pp7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("play", 7)}</span><i class="pr7" style="position:absolute;left:0;bottom:0;height:1.5px;width:42%;background:#f03"></i></div>`;
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <div class="app7" style="position:absolute;inset:0;opacity:0;clip-path:circle(0 at 80% 90%)">${pageRows(feed7(big7(2, "Building a tiny cabin") + row7(4, "Rain on a tin roof") + row7(5, "Why ice is slippery")))}${nav7()}${on ? mini : ""}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), app = dev.querySelector(".app7"), ic = dev.querySelector(".ic7"), W = dev.clientWidth, H = dev.clientHeight;
  const r = ic.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / (dev.offsetWidth || 1);
  const ix = (r.left - d.left + r.width / 2) / k - dev.clientLeft, iy = (r.top - d.top + r.height / 2) / k - dev.clientTop;
  app.style.clipPath = `circle(0 at ${ix}px ${iy}px)`;
  at(150, () => fingerTo(f, ix, iy));
  at(450, () => tapF(f));
  at(600, () => { f.classList.remove("show"); app.animate([{ opacity: 0, clipPath: `circle(0 at ${ix}px ${iy}px)` }, { opacity: 1, clipPath: `circle(${Math.hypot(W, H)}px at ${ix}px ${iy}px)` }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  // the saved video comes back in the miniplayer, paused where it was left
  at(1150, () => { const m = dev.querySelector(".rs7"); if (m) m.animate([{ opacity: 0, transform: "translateY(10px) scale(.92)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: getComputedStyle(document.documentElement).getPropertyValue("--spring").trim() || "ease-out", fill: "forwards" }); });
  // it waits paused (Max, Dec 3: "paused or playing?"; Morphe: "opens it paused when YouTube starts"); a tap plays it on
  // from where it was left, the play sign turning to pause and the red line moving on
  if (on) {
    const m = dev.querySelector(".rs7"), pp = m.querySelector(".pp7"), pr = m.querySelector(".pr7");
    at(2300, () => { const [x, y] = midOf(dev, pp); fingerTo(f, x, y); });
    at(2650, () => tapF(f));
    at(2800, () => { f.classList.remove("show"); pp.innerHTML = ico7("pause", bar ? 8 : 7); pr.style.transition = `width ${2400 * scStretch}ms linear`; pr.style.width = "58%"; });
  }
  return "";
});
scen("look", "splash_screen_style", (box, v, other) => { splashStory(box, String(v), V("morphe_splash_screen_duration"), other); return ""; });
scen("look", "splash_screen_duration", (box, v) => { const st = String(V("morphe_splash_screen_style")); splashStory(box, SPLASH_RIVE.has(st) ? st : "RIVE_GLOW_MORPHE", v); return ""; });
scen("look", "custom_filter", (box, on) => {
  situation("Your own custom filter");
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + tgt7(`<div style="padding:3px;border-radius:3px;background:#1b1b1b;font-size:6px">Sponsored shelf you don't want</div>`) + row7(4, "Night train to Bodø"))));
  const dev = box.querySelector(".dev"), t = dev.querySelector(".tgt7");
  markGone([t], on);
  return on ? "Components matching your filter strings are removed" : "No custom filter (stock)";
});
// Morphe adds a Series page to History (series/HistoryUi, HistorySwitcher) with the series you follow
hidePage("look", "series_tracker", "", top7("History", ["search", "more"]) + `<div style="display:flex;gap:3px">${chip7("All", true)}${tgt7(chip7("Series"), 1)}</div>` + tgt7(`<div style="display:flex;gap:4px;align-items:center;padding:3px;border-radius:3px;background:#1b1b1b"><div style="width:22px;height:13px;border-radius:2px;background:${ART[3]};flex:none"></div><div style="flex:1;min-width:0;font-size:6px">Cabin build · 3 of 12${bar7(25, "#ff0033", 2)}</div></div>`) + row7(2, "Night train to Bodø") + row7(4, "Lo-fi beats"), { invert: true });
// ---------- Car displays (ChangeFormFactorPatch, patches/car: CarDisplay, CarNavigationBar; Max, Dec 2: needed
// animations). YouTube parked on a car display (Android Auto, DriveDeck) is drawn on a wide screen in a dashboard
// bezel; "any external display" is drawn on a monitor. The phone layout there is YouTube's phone feed stretched to
// the screen (one huge video per row); the automotive layout is the car form factor's grid of large tiles.
const CAR_BEZEL = "border-radius:8px;border:4px solid #262626;box-shadow:0 2px 0 3px #0b0b0b;background:#000";
const MON_BEZEL = "border-radius:3px;border:3px solid #3a3a3a;border-bottom-width:6px;background:#000";
const CAR_TITLES = ["Building a tiny cabin", "Night train to Bodø", "Rain on a tin roof", "Lo-fi beats", "Why ice is slippery", "Fjord timelapse"];
const carNav = () => `<div class="cn7" style="position:absolute;left:0;right:0;bottom:0;height:14px;background:#0f0f0f;border-top:1px solid #222;display:flex;justify-content:space-around;align-items:center;overflow:hidden">${["home", "shorts", "subs", "you"].map(n => ico7(n, 7)).join("")}<i class="cnt7" style="position:absolute;left:0;top:0;height:1px;width:0;background:#3ea6ff"></i></div>`;
// fit: the first video a little shorter so the title under it is whole (Automotive layout on car displays; Max, Dec 2).
// The auto-hide stories keep it cut by the bar on purpose: hiding the bar is what brings it into view.
const carPhoneUI = (fit) => `<div class="cpg7" style="position:absolute;left:0;right:0;top:0;bottom:14px;background:#0f0f0f;padding:4px 10px;font-size:6px;color:#ddd;display:grid;grid-auto-rows:max-content;gap:3px;overflow:hidden">${top7()}<div style="height:${fit ? 52 : 60}px;border-radius:3px;background:${ART[3]}"></div><div>${CAR_TITLES[0]}</div><div style="height:60px;border-radius:3px;background:${ART[4]}"></div></div>`;
const carAutoUI = () => `<div class="cpg7" style="position:absolute;left:0;right:0;top:0;bottom:14px;background:#0f0f0f;padding:5px 8px;font-size:6.5px;color:#ddd;display:grid;grid-auto-rows:max-content;gap:4px;overflow:hidden"><b style="font-size:8px">Home</b><div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:5px">${[3, 4, 6, 2, 5, 1].map((a, i) => `<div><div style="height:25px;border-radius:3px;background:${ART[a]}"></div><div style="margin-top:1px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${CAR_TITLES[i]}</div></div>`).join("")}</div></div>`;
// the screen comes on with YouTube in the layout it gets there
function carOpen(box, bezel, auto, asCar = false, fit = false) {
  if (bezel === MON_BEZEL) return monOpen(box, auto, asCar);
  box.innerHTML = device("land", `<div class="cs7" style="position:absolute;inset:0;opacity:0">${auto ? carAutoUI() : carPhoneUI(fit)}${carNav()}</div>`, bezel);
  const dev = box.querySelector(".dev");
  at(300, () => dev.querySelector(".cs7").animate([{ opacity: 0, transform: "scale(.97)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  return dev;
}
// Any external display (Max, Dec 2, round 14: the story was not right, it looked like the car screen): a monitor on its
// stand with the phone in front of it on a cable. The phone is plugged in, the monitor comes on, and YouTube opens
// there in the layout that display gets (the phone keeps its own screen).
// asCar (Use on any external display On; Max, Dec 2: "not made clear what the ON option does"): Morphe counts the monitor
// as a car display (CarDisplay.isCarDisplay, CAR_DISPLAY_ANY: "every display other than the phone screen ... including
// a TV or a monitor"). A car badge pops up on the monitor's corner as the screen comes on, so the two sides differ by it
// at a glance, and the screen shows the layout a car display gets.
const CAR_GLYPH = `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M5 11l1.6-4.6A2 2 0 0 1 8.5 5h7a2 2 0 0 1 1.9 1.4L19 11a2 2 0 0 1 2 2v4a1 1 0 0 1-1 1h-1a2 2 0 0 1-4 0H9a2 2 0 0 1-4 0H4a1 1 0 0 1-1-1v-4a2 2 0 0 1 2-2zm2.1 0h9.8l-1.2-3.5a.8.8 0 0 0-.7-.5H9a.8.8 0 0 0-.7.5zM7 15.5A1.25 1.25 0 1 0 7 13a1.25 1.25 0 0 0 0 2.5zm10 0a1.25 1.25 0 1 0 0-2.5 1.25 1.25 0 0 0 0 2.5z"/></svg>`;
function monOpen(box, auto, asCar = false) {
  const badge = asCar ? `<span class="mcar7" style="position:absolute;right:4px;top:4px;z-index:3;width:13px;height:13px;padding:2px;border-radius:50%;background:#3ea6ff;color:#0f0f0f;box-shadow:0 1px 3px rgba(0,0,0,.5);opacity:0">${CAR_GLYPH}</span>` : "";
  const scr = `<div class="scr7" style="position:absolute;left:30px;right:0;top:0;height:86px;${MON_BEZEL};box-sizing:border-box;overflow:hidden">`
    + `<div class="cs7" style="position:absolute;inset:0;opacity:0">${auto ? carAutoUI() : carPhoneUI()}${carNav()}</div>${badge}</div>`;
  const stand = `<i style="position:absolute;left:calc(30px + (100% - 30px) / 2 - 3px);top:86px;width:6px;height:14px;background:#2e2e2e"></i><i style="position:absolute;left:calc(30px + (100% - 30px) / 2 - 22px);top:99px;width:44px;height:4px;border-radius:2px;background:#3a3a3a"></i>`;
  const phone = `<div class="mph7" style="position:absolute;left:2px;bottom:4px;width:20px;height:38px;border:2px solid #555;border-radius:4px;background:#0f0f0f;box-sizing:border-box;display:grid;place-items:center">${ico7("cast", 9, "#aaa")}</div>`;
  const cable = `<svg class="mcb7" viewBox="0 0 190 108" style="position:absolute;inset:0;width:100%;height:100%;overflow:visible;pointer-events:none"><path d="M12 104 C 12 108, 26 108, 30 96 L 40 84" fill="none" stroke="#666" stroke-width="1.5" stroke-linecap="round" pathLength="1" stroke-dasharray="1" stroke-dashoffset="1"/></svg>`;
  box.innerHTML = device("land", cable + stand + scr + phone, "border-color:transparent;background:transparent;overflow:visible;contain:size layout");
  const dev = box.querySelector(".dev"), ease = "cubic-bezier(.2,.8,.2,1)";
  at(100, () => dev.querySelector(".mcb7 path").animate([{ strokeDashoffset: 1 }, { strokeDashoffset: 0 }], { duration: 260 * scStretch, easing: ease, fill: "forwards" }));
  at(360, () => { dev.querySelector(".mph7 svg")?.animate([{ transform: "scale(1)" }, { transform: "scale(1.25)" }, { transform: "scale(1)" }], { duration: 300 * scStretch, easing: ease });
    dev.querySelector(".cs7").animate([{ opacity: 0, transform: "scale(.97)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: ease, fill: "forwards" }); });
  if (asCar) at(560, () => dev.querySelector(".mcar7").animate([{ opacity: 0, transform: "scale(.3)" }, { opacity: 1, transform: "scale(1.3)", offset: .6 }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: ease, fill: "forwards" }));
  return dev;
}
// Automotive layout on car displays: On, the car display gets the automotive layout; Off, the phone layout
scen("look", "change_form_factor_car_display", (box, on) => { carOpen(box, CAR_BEZEL, on, false, true); return ""; });
// Use on any external display: a monitor counts as a car display, so it gets the automotive layout (with Automotive
// layout on car displays on) and the bar that hides; Off, a monitor is no car display and keeps the phone layout
// (it needs one of the two: with only the auto-hide on, the monitor gets the bar that hides; with neither on yet, the
// automotive layout is shown, the first of the two)
scen("look", "change_form_factor_car_display_any", (box, on) => {
  const auto = !!V("morphe_change_form_factor_car_display"), hide = !!V("morphe_change_form_factor_car_display_hide_navigation_bar");
  if (on && hide) carAutoHide(box, true, Number(V("morphe_change_form_factor_car_display_hide_navigation_bar_delay")) || 5, MON_BEZEL, auto, true);
  else carOpen(box, MON_BEZEL, on && (auto || !hide), on);
  return "";
});
// Auto-hide navigation bar on car displays (CarNavigationBar): the bar collapses after the delay (the page takes its
// room), and a swipe up from the bottom edge brings it back. The thin line along its top runs down the delay.
function carAutoHide(box, hide, delayS, bezel = CAR_BEZEL, auto = !!V("morphe_change_form_factor_car_display"), asCar = false) {
  const dev = carOpen(box, bezel, auto, asCar), f = dev.querySelector(".finger"), sc = dev.querySelector(".scr7");
  // the finger swipes up from the bottom edge of the screen (the monitor's own screen when there is one)
  const x0 = sc ? sc.offsetLeft : 0, W = sc ? sc.offsetWidth : dev.clientWidth, H = sc ? sc.offsetTop + sc.offsetHeight - 3 : dev.clientHeight;
  if (!hide) return;
  const wait = Math.min(4200, Math.max(500, delayS * 140)); // a second of delay is 0.14 s here, so the stories fit
  const nav = dev.querySelector(".cn7"), pg = dev.querySelector(".cpg7"), T = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  at(750, () => dev.querySelector(".cnt7").animate([{ width: "100%" }, { width: "0%" }], { duration: wait, easing: "linear", fill: "forwards" }));
  later(() => { nav.animate([{ height: "14px" }, { height: "0px" }], T(320)); pg.animate([{ bottom: "14px" }, { bottom: "0px" }], T(320)); }, (750 * scStretch) + wait);
  const back = (750 * scStretch) + wait + 700 * scStretch;
  later(() => fingerTo(f, x0 + W / 2, H - 3), back);
  later(() => fingerTo(f, x0 + W / 2, H - 28, 260), back + 120 * scStretch);
  later(() => { f.classList.remove("show"); nav.animate([{ height: "0px" }, { height: "14px" }], T(300)); pg.animate([{ bottom: "0px" }, { bottom: "14px" }], T(300)); }, back + 420 * scStretch);
}
scen("look", "change_form_factor_car_display_hide_navigation_bar", (box, on) => { carAutoHide(box, on, Number(V("morphe_change_form_factor_car_display_hide_navigation_bar_delay")) || 5); return ""; });
scen("look", "change_form_factor_car_display_hide_navigation_bar_delay", (box, v) => { carAutoHide(box, true, Number(v) || 5); return ""; });
// ---------- Series Tracker (SeriesTrackerPatch, youtube/series; Max, Dec 2: its switches needed stories, read from
// Morphe's code). The Series page lists the playlists you follow, each with the episode you are on and where in it
// ("Episode %1$s · %2$s"), "Up to date" when none is left.
const serCard = (name, art, sub, prog, cls = "") => `<div class="${cls}" style="display:flex;gap:4px;align-items:center;padding:3px;border-radius:4px;background:#1b1b1b"><div style="width:22px;height:13px;border-radius:2px;background:${ART[art]};flex:none;position:relative;overflow:hidden"><i class="sp7" style="position:absolute;left:0;bottom:0;height:1.5px;width:${prog}%;background:#f03"></i></div><div style="min-width:0;flex:1;font-size:6px;line-height:1.25"><div style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${name}</div><div class="se7" style="color:#aaa;font-size:5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;display:flex;gap:2px;align-items:center">${sub}</div></div></div>`;
const seriesRows7 = (sub = "Episode 4 · 5:10", prog = 40) => top7("Series", ["search", "more"]) + serCard("Cabin build", 3, sub, prog, "s17") + serCard("Night trains of Norway", 1, "Episode 2 · 31:05", 70) + serCard("Rain on a tin roof", 5, "Up to date", 100);
// the Series page when this phone records nothing (LibraryDialog + ResumePlanner): no position and no watched mark for any
// episode, so every series offers its first episode at 0:00 and no row has a progress bar
const seriesRowsUnrecorded7 = () => top7("Series", ["search", "more"]) + serCard("Cabin build", 3, "Episode 1 · 0:00", 0, "s17") + serCard("Night trains of Norway", 1, "Episode 1 · 0:00", 0) + serCard("Rain on a tin roof", 5, "Episode 1 · 0:00", 0);
// the first series' line and bar move to a new place (its words swap with a fade, the bar grows)
function serMove(card, sub, prog) {
  const se = card.querySelector(".se7"), sp = card.querySelector(".sp7"), T = { duration: 260 * scStretch, easing: "ease-out", fill: "forwards" };
  se.animate([{ opacity: 1 }, { opacity: 0 }], T).onfinish = () => { se.innerHTML = sub; se.animate([{ opacity: 0 }, { opacity: 1 }], T); };
  sp.animate([{ width: sp.style.width }, { width: prog + "%" }], { duration: 520 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
}
// The navigation bar with its labels (YouTube's own); a tab is [icon, label, class]
const navL7 = tabs => `<div class="nvl7" style="position:absolute;left:0;right:0;bottom:0;height:18px;background:#0f0f0f;border-top:1px solid #222;display:flex;align-items:center;padding:0 2px;font-size:4px;color:#ddd;z-index:2">${tabs.map(([i, t, c]) => `<span class="${c || ""}" style="flex:1;min-width:0;display:grid;justify-items:center;gap:1px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;text-align:center">${ico7(i, 7)}<span style="max-width:100%;overflow:hidden;text-overflow:ellipsis">${t}</span></span>`).join("")}</div>`;
// Show Series in navigation bar (HistoryNavigation): a Series button, YouTube's playlists icon, sits before You and
// opens the Series page. Off, the bar is YouTube's own: a red X marks where the Series button would be, and nothing
// opens (Max, Dec 2, round 14: Off opened the You page instead).
scen("look", "series_tracker_show_navigation_button", (box, on) => {
  const tabs = [["home", "Home"], ["shorts", "Shorts"], ["plus", ""], ["subs", "Subscriptions"], ["plist", "Series", "sn7"], ["you", "You", "yo7"]];
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + navL7(tabs)
    + (on ? `<div class="pg2" style="position:absolute;left:0;right:0;top:0;bottom:18px;background:#0f0f0f;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:7px;color:#ddd;opacity:0">${seriesRows7()}</div>` : ""));
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger");
  if (!on) {
    // the Series button's place stays empty and gets the red X
    const slot = dev.querySelector(".sn7"); slot.style.color = "transparent"; slot.querySelectorAll("*").forEach(e => { e.style.visibility = "hidden"; }); slot.classList.add("snx7");
    at(500, () => flashX7(x7(dev, slot)));
    return "";
  }
  const tab = dev.querySelector(".sn7");
  at(500, () => fingerOn(dev, f, tab));
  at(800, () => tapF(f));
  at(920, () => { f.classList.remove("show"); dev.querySelector(".pg2").animate([{ opacity: 0, transform: "translateY(8px)" }, { opacity: 1, transform: "none" }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  return "";
});
// Show Series Tracker button (SeriesPlayerButton): a button in the player's top row (Material's subscriptions icon)
// opens the series of the video playing (PlayerSeriesAction): its sheet, with Follow series. Off, the top row has
// only YouTube's own buttons.
scen("look", "series_tracker_show_button", (box, on) => {
  const btn = n => `<span style="display:grid;place-items:center;width:10px;height:10px">${ico7(n, 8)}</span>`;
  box.innerHTML = device("port", watch7(`<div class="ctl7" style="position:absolute;inset:0;background:rgba(0,0,0,.45);opacity:0"><div style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${on ? `<span class="sbn7">${btn("subs")}</span>` : ""}${btn("cast")}${btn("cc")}${btn("gear")}</div><span style="position:absolute;left:50%;top:50%;translate:-50% -50%;display:grid;place-items:center;width:14px;height:14px;border-radius:50%;background:rgba(0,0,0,.4)">${ico7("pause", 9)}</span></div>`));
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), ctl = dev.querySelector(".ctl7");
  at(300, () => fingerOn(dev, f, ctl, .3, .6));
  at(600, () => { tapF(f); ctl.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 200, fill: "forwards" }); });
  if (!on) { at(1000, () => f.classList.remove("show")); return ""; }
  at(1100, () => fingerOn(dev, f, dev.querySelector(".sbn7")));
  at(1400, () => tapF(f));
  at(1520, () => { f.classList.remove("show"); sheet7(dev, `<b style="font-size:7px">Cabin build</b><div style="font-size:6px;color:#aaa">Episodes 1-12 of 12 · Episode 4</div><span style="justify-self:start;padding:2px 7px;border-radius:7px;background:#f1f1f1;color:#0f0f0f;font-size:6px;font-weight:600;display:flex;gap:3px;align-items:center">${ico7("plus", 6, "#0f0f0f")}Follow series</span>`); });
  return "";
});
// Record followed-series progress (RecordingPolicy, PlaybackSession): an episode of a series you follow plays from
// 5:10 to 7:55 and is closed; On, the Series page has kept the place (Episode 4 · 7:55). Off, this phone records no
// playback at all (RecordingPolicy.allows is false), so the page has no position for any episode: every series
// offers Episode 1 at 0:00 and no row has a progress bar, before and after (Max, Dec 2: Off showed the progress
// recorded anyway, only later).
scen("look", "series_tracker_record_followed_progress", (box, on) => {
  box.innerHTML = device("port", `<div class="sr7" style="position:absolute;inset:0">${pageRows(on ? seriesRows7() : seriesRowsUnrecorded7())}</div>`
    + `<div class="wt7" style="position:absolute;inset:0">${pageRows(player7(3, `<div style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.3)"><i class="pp7" style="position:absolute;left:0;top:0;bottom:0;width:40%;background:#f03"></i></div><span class="tm7" style="position:absolute;left:3px;bottom:3px;font-size:5px;padding:0 2px;border-radius:2px;background:rgba(0,0,0,.6)">5:10 / 12:48</span>`) + `<b style="font-size:7px">Cabin build · Episode 4</b>` + row7(2, "Episode 5 · Roof beams") + row7(4, "Episode 6 · The stove"))}</div>`);
  const dev = box.querySelector(".dev"), wt = dev.querySelector(".wt7"), tm = dev.querySelector(".tm7");
  // the episode plays on (the time counts up with the bar)
  at(200, () => { dev.querySelector(".pp7").animate([{ width: "40%" }, { width: "62%" }], { duration: 1400 * scStretch, easing: "linear", fill: "forwards" });
    ["5:40", "6:15", "6:50", "7:25", "7:55"].forEach((t, i) => later(() => { tm.textContent = t + " / 12:48"; }, (i + 1) * 280 * scStretch)); });
  at(1800, () => wt.animate([{ transform: "none", opacity: 1 }, { transform: "translateY(60%)", opacity: 0 }], { duration: 320 * scStretch, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" }));
  at(2400, () => { if (on) serMove(dev.querySelector(".s17"), "Episode 4 · 7:55", 62); });
  return "";
});
// Use YouTube progress (NativeProgressSync): the Series page checks YouTube's own watch history, so an episode
// watched on a TV moves the series on: On, it picks up Episode 5 at 2:30 (the TV marked beside it); Off, the
// page keeps only what this phone recorded.
scen("look", "series_tracker_youtube_progress", (box, on) => {
  box.innerHTML = device("port", pageRows(seriesRows7()));
  const dev = box.querySelector(".dev");
  at(400, () => dev.insertAdjacentHTML("beforeend", `<div class="spin7"><i></i></div>`));
  at(1300, () => { dev.querySelector(".spin7")?.remove(); if (on) serMove(dev.querySelector(".s17"), `${ico7("tv", 6, "#aaa")}Episode 5 · 2:30`, 20); });
  return "";
});
// Mark episodes watched (CompletionPolicy): an episode counts as watched once it has played the percentage (and no
// more than 90 seconds are left), or once only the seconds are left. One phone: the episode nears its end, the
// bar passes the mark where the rule is met (white), and the episode gets its check while Episode 5 is next.
scen("look", "series_tracker_completion", (box) => {
  const pct = Number(state.morphe_series_tracker_completion_percent ?? 92) || 92, sec = Number(state.morphe_series_tracker_completion_seconds ?? 30) || 0, len = 768;
  const at1 = Math.min(100, Math.max(pct, (1 - 90 / len) * 100)), at2 = sec ? (1 - sec / len) * 100 : 101, mark = Math.min(at1, at2);
  box.innerHTML = device("port", pageRows(player7(3, `<div style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.3)"><i class="pp7" style="position:absolute;left:0;top:0;bottom:0;width:80%;background:#f03"></i><i style="position:absolute;left:${mark}%;top:-1.5px;width:1px;height:4.5px;background:#fff"></i></div>`)
    + `<b style="font-size:7px">Cabin build · Episode 4</b>` + `<div class="ep4" style="display:flex;gap:4px;align-items:center;font-size:6px">${ico7("play", 7)}<span style="flex:1">Episode 4 · The walls</span><span class="ck7" style="opacity:0">${ico7("check", 8, "#4caf50")}</span></div><div class="ep5" style="display:flex;gap:4px;align-items:center;font-size:6px;color:#aaa;border-radius:3px;padding:1px 0">${ico7("plist", 7, "#aaa")}<span style="flex:1">Episode 5 · Roof beams</span></div>`));
  const dev = box.querySelector(".dev"), pp = dev.querySelector(".pp7"), run = 1600;
  at(200, () => pp.animate([{ width: "80%" }, { width: "99%" }], { duration: run * scStretch, easing: "linear", fill: "forwards" }));
  at(200 + run * (mark - 80) / 19, () => { const c = dev.querySelector(".ck7"); c.animate([{ opacity: 0, transform: "scale(.4)" }, { opacity: 1, transform: "none" }], { duration: 260 * scStretch, easing: "cubic-bezier(.2,.8,.2,1.4)", fill: "forwards" });
    const e5 = dev.querySelector(".ep5"); e5.style.transition = "color .3s"; e5.style.color = "#f1f1f1"; });
  return "";
});
// Toolbar navigation tabs (ClassicSubscriptionsLayoutPatch.filterBrowseTabs, Max, Dec 1: checked against Morphe's code).
// YouTube's A/B layout puts tabs at the top of Home ("Home, Subscriptions, Music, Live, More") in place of the filter
// bar, and Subscriptions is no navigation button. Disabling the tabs removes only the Subscriptions tab (the others are
// the filter bar) and puts Subscriptions back in the navigation bar, before You; the Subscriptions feed it opens shows
// only its own tab. Off: a tap on the Subscriptions tab moves the selection there; On: a tap on the navigation
// button opens Subscriptions with its one tab. No sentences.
SCN_HOLD.morphe_disable_toolbar_navigation_tabs = 2200;
scen("nav", "disable_toolbar_navigation_tabs", (box, on) => {
  const tabsOn = !on; // the setting disables the tabs
  const tab = (t, hi, cls = "") => `<span class="${cls}" style="flex:none;padding:0 0 1px;border-bottom:1px solid ${hi ? "#fff" : "transparent"};color:${hi ? "#fff" : "#aaa"};transition:color .2s,border-color .2s">${t}</span>`;
  const row = list => `<div class="tb7" style="display:flex;gap:5px;font-size:5.5px;overflow:hidden;white-space:nowrap">${list}</div>`;
  const navBtn = (n, t, cls = "") => `<span class="${cls}" style="display:grid;justify-items:center;gap:1px;font-size:4.5px;color:#ddd">${ico7(n, 8)}${t}</span>`;
  const home = `<div class="fd7" style="display:grid;gap:5px;transition:opacity .25s">${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}</div>`;
  const subs = `<div class="fs7" style="position:absolute;left:6px;right:6px;top:34px;display:grid;gap:5px;opacity:0;transition:opacity .25s">${row7(2, "Fjord & Timber · new")}${row7(5, "Lo-fi beats · live")}${row7(1, "Rain on a roof")}</div>`;
  const tabs = tabsOn ? tab("Home", 1, "tbh7") + tab("Subscriptions", 0, "tbs7") + tab("Music") + tab("Live") + tab("More") : tab("Home", 1, "tbh7") + tab("Music") + tab("Live") + tab("More");
  box.innerHTML = device("port", pageRows(top7() + row(tabs) + home) + subs
    + nav7([navBtn("home", "Home"), navBtn("shorts", "Shorts"), ico7("plus", 9), ...(tabsOn ? [] : [navBtn("subs", "Subscriptions", "nsub7")]), navBtn("you", "You")]));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), k = devScale(dev), d = dev.getBoundingClientRect();
  const target = dev.querySelector(tabsOn ? ".tbs7" : ".nsub7"); if (!target) return "";
  const r = target.getBoundingClientRect(), x = (r.left + r.width / 2 - d.left) / k, y = (r.top + r.height / 2 - d.top) / k;
  at(250, () => fingerTo(f, x, y)); at(650, () => tapF(f));
  at(720, () => {
    f.classList.remove("show");
    dev.querySelector(".fd7").style.opacity = 0; dev.querySelector(".fs7").style.opacity = 1;
    const hi = (el, on) => { if (el) { el.style.color = on ? "#fff" : "#aaa"; el.style.borderBottomColor = on ? "#fff" : "transparent"; } };
    if (tabsOn) { hi(dev.querySelector(".tbh7"), false); hi(target, true); return; }
    // the Subscriptions feed opened from its button: only its own tab
    const tb = dev.querySelector(".tb7"); tb.style.transition = "opacity .2s"; tb.style.opacity = 0;
    later(() => { tb.innerHTML = tab("Subscriptions", 1); tb.style.opacity = 1; }, 200);
    target.querySelector("svg").style.fill = "#fff";
  });
  return "";
});
hidePage("nav", "hide_toolbar_microphone_button", "The search bar", search7("", "").replace(ico7("mic"), tgt7(ico7("mic"), 1)) + `<div style="display:grid;gap:3px">${item7("clock", "cabin build")}${item7("clock", "lo-fi beats")}</div>`);
// A small watch page for the Ambient mode comparisons: the film's glow under the player (.amg7), or with
// enhanced: the whole page lit (.aml7). Same film and colours as the live preview (AMB_ART, AMB_GLOW).
const ambPage = (enh) => `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden">${enh ? `<div class="aml7" style="position:absolute;inset:-12px;background:${AMB_ART};background-size:100% 60%;background-repeat:no-repeat;filter:blur(6px) saturate(1.3);opacity:.8;transition:opacity .45s"></div>` : `<div class="amg7" style="position:absolute;left:-15%;right:-15%;top:30px;height:60px;background:${AMB_GLOW};filter:blur(5px);transition:opacity .45s"></div>`}<div class="apl7" style="position:relative;height:44px;background:${enh ? "transparent" : "#000"}"><div style="position:absolute;left:0;right:0;top:7px;bottom:7px;background:${AMB_ART}"></div></div><div class="acn7" style="position:relative;padding:5px 6px;display:grid;gap:4px;font-size:7px;color:#ddd"><b style="font-size:7px">Building a tiny cabin</b><div style="display:flex;gap:3px">${chip7("Like")}${chip7("Share")}${chip7("Save")}</div>${row7(2, "Up next · Night train")}${row7(4, "Up next · Lo-fi beats")}${row7(1, "Up next · Rain on a roof")}</div></div>`;
// Bypass Ambient mode restrictions: battery saver comes on. Stock turns the glow off to save power; on, it stays.
scen("ambient", "bypass_ambient_mode_restrictions", (box, on) => {
  situation("Battery saver turns on");
  box.innerHTML = device("port", ambPage(false));
  const dev = box.querySelector(".dev"), glow = dev.querySelector(".amg7");
  at(500, () => { dev.insertAdjacentHTML("beforeend", `<span class="badge7" style="right:3px;top:3px;z-index:3">${ico7("power", 6, "#ffcc00")} Battery saver</span>`); });
  at(900, () => { if (!on) glow.style.opacity = 0; toast7(dev, on ? "The glow stays on" : "The glow is switched off", "80%"); });
  return "";
});
// Dim while scrolling (Morphe AmbientLightController): a touch on the page below the player, or the page
// scrolling after it, dims the light to a quarter (DIMMED_STRENGTH 64 of 256) in 180 ms; while the page
// scrolls the player gets shorter and crops the video. When nothing has been touched for the Dim duration
// the light comes back over 1.6 s (RESTORE_DURATION_MS). Off: the light stays as it is. (Max, Nov 25: the
// story did not actually show scrolling; no sentences.)
SCN_HOLD.morphe_enhanced_ambient_mode_dim_while_scrolling = 3600;
scen("ambient", "enhanced_ambient_mode_dim_while_scrolling", (box, on) => {
  box.innerHTML = device("port", ambPage(true));
  const dev = box.querySelector(".dev"), lit = dev.querySelector(".aml7"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const pl = dev.querySelector(".apl7"), cn = dev.querySelector(".acn7"); pl.style.zIndex = 2; // the page scrolls under the player
  cn.insertAdjacentHTML("beforeend", row7(3, "Up next · Fjord drive") + row7(5, "Up next · Coffee jazz") + row7(0, "Up next · Cabin tour"));
  at(150, () => fingerTo(f, W * .55, H * .82));
  at(450, () => {
    f.classList.add("hold");
    if (on) { lit.style.transition = "opacity .18s linear"; lit.style.opacity = .2; } // the touch dims it
  });
  at(600, () => {
    // the finger pushes the page up: the rows scroll, the player gets shorter
    fingerTo(f, W * .55, H * .38, 750);
    // the rows that pass the player's bottom edge go out of sight there (clip-path follows the scroll)
    pl.style.transition = cn.style.transition = ["height", "transform", "clip-path"].map(x => `${x} ${750 * scStretch}ms cubic-bezier(.3,0,.3,1)`).join(",");
    cn.style.clipPath = "inset(0 0 0 0)"; void cn.offsetWidth;
    pl.style.height = "28px"; cn.style.transform = "translateY(-46px)"; cn.style.clipPath = "inset(46px 0 0 0)";
  });
  at(1350, () => { f.classList.remove("hold", "show"); cn.style.transition = ["transform", "clip-path"].map(x => `${x} ${500 * scStretch}ms cubic-bezier(.1,.6,.3,1)`).join(","); cn.style.transform = "translateY(-58px)"; cn.style.clipPath = "inset(58px 0 0 0)"; }); // a short fling after the lift
  at(2000, () => { if (on) { lit.style.transition = `opacity ${1600 * scStretch}ms ease`; lit.style.opacity = .8; } }); // nothing touched: the light comes back
  return "";
});
// The sample film of the two stories below (Max, Nov 28: "a good animation to change live with a sample video on
// repeat"): three shots with strong colours, a cut every AMB_CUT ms, over and over. The light follows them the way
// AmbientLightController blends each captured picture into the shown one: with Light smoothing at 0 a cut is taken
// over at once (SCENE_CUT_DIFFERENCE), otherwise keep = exp(-elapsed / smoothing), so about a third of a change is
// left after that many seconds. The film runs on one clock for every phone, and each phone's light is remembered
// between redraws, so moving the slider changes how the light follows without starting anything over.
const AMB_FILM = [["#ff8a3d", "#e2456f", "#3b2a7a"], ["#8fdcff", "#2f7fd0", "#10305c"], ["#d8e86b", "#3f9a4a", "#0f3b2e"]].map(sh => sh.map(c => [1, 3, 5].map(i => parseInt(c.slice(i, i + 2), 16))));
const AMB_CUT = 1500, AMB_STEP = 33, AMB_T0 = performance.now(), ambLit = {};
const ambGrad = c => `linear-gradient(180deg,${c.map((x, i) => `rgb(${x.map(Math.round).join(",")}) ${[0, 45, 100][i]}%`).join(",")})`;
function ambFilm(dev, tenths) {
  const vid = dev.querySelector(".apl7 > div"), lit = dev.querySelector(".aml7"), tau = Math.max(0, Number(tenths) || 0) * 100;
  const st = ambLit[scKey + "|" + (scSide ? scSide.i : 0)] ??= { c: null, t: 0 };
  let shot = -1, drawn = "";
  vid.dataset.film7 = lit.dataset.film7 = ""; // a playing film and its light: their pictures change by themselves (animcheck)
  const tick = () => {
    if (!lit.isConnected) return;
    const now = performance.now(), n = Math.floor((now - AMB_T0) / AMB_CUT) % AMB_FILM.length, to = AMB_FILM[n];
    if (n !== shot) { shot = n; vid.style.background = `radial-gradient(circle at ${[72, 30, 55][n]}% 38%,rgba(255,255,255,.75) 0 7%,transparent 8%),${ambGrad(to)}`; }
    if (!st.c || !tau) st.c = to.map(x => x.slice());
    else if (now - st.t >= AMB_STEP) { const keep = Math.exp(-(now - st.t) / tau); st.c = st.c.map((x, i) => x.map((y, j) => to[i][j] + (y - to[i][j]) * keep)); }
    else return void requestAnimationFrame(tick);
    st.t = now;
    const g = ambGrad(st.c); if (g !== drawn) { drawn = g; lit.style.backgroundImage = g; }
    requestAnimationFrame(tick);
  };
  tick();
}
// Light smoothing: the film plays on repeat, the light takes this long to follow each cut. No sentences.
SCN_HOLD.morphe_enhanced_ambient_mode_smoothing = 9000; // one drawing a round: the film and the light run on their own clock
scen("ambient", "enhanced_ambient_mode_smoothing", (box, v) => {
  box.innerHTML = device("port", ambPage(true));
  ambFilm(box.querySelector(".dev"), v);
  return "";
});
// Dim duration (AmbientLightController.onInteraction): a touch on the page or a scroll dims the light to a quarter
// (DIMMED_STRENGTH 64 of 256) in 180 ms, and every further scroll starts the wait again; the light comes back, over
// 1.6 s (RESTORE_DURATION_MS), once nothing has been touched for this many seconds. With 0 only the scroll itself
// dims it (a touch does not) and it comes back 200 ms after the scroll ends (SCROLL_END_MS).
// One clear round a change (Max, Nov 30: turning the wheel set off no scroll, and the up-and-down loop that carried
// on through a change was confusing): every new value starts the round over on both phones at once. The finger
// scrolls the page up straight away, the light dims, waits its time and comes back; the page then fades back to
// its top and the round plays again. No sentences.
SCN_HOLD.morphe_enhanced_ambient_mode_dim_duration = 9000;
const ambDim = { t0: 0, key: "" };
scen("ambient", "enhanced_ambient_mode_dim_duration", (box, v, other) => {
  box.innerHTML = device("port", ambPage(true));
  const dev = box.querySelector(".dev"), lit = dev.querySelector(".aml7"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const pl = dev.querySelector(".apl7"), cn = dev.querySelector(".acn7"); pl.style.zIndex = 2; // the page scrolls under the player
  cn.insertAdjacentHTML("beforeend", row7(3, "Up next · Fjord drive") + row7(5, "Up next · Coffee jazz") + row7(0, "Up next · Cabin tour"));
  ambFilm(dev, VE("morphe_enhanced_ambient_mode_smoothing"));
  const sec = x => Math.max(0, Number(x) || 0), wait = x => Math.max(sec(x) * 1000, 200);
  // the round: the finger down at 200, the drag 350 to 1100, a short fling to 1600; then the longer of the two
  // waits, the light's return, a rest, and the page fading back to its top
  const END = 1600, C = END + wait(Math.max(sec(v), sec(other))) + 1600 + 900 + 600;
  const now = document.timeline.currentTime ?? performance.now(), key = [sec(v), sec(other)].sort((a, b) => a - b).join();
  if (ambDim.key !== key) { ambDim.key = key; ambDim.t0 = now; } // a new value: from the start (both phones drawn in this frame share it)
  const o = { duration: C, iterations: Infinity, delay: -((now - ambDim.t0) % C) }, at = t => Math.min(1, t / C);
  const run = (el, frames) => el.animate(frames, o);
  const ease = "cubic-bezier(.3,0,.3,1)", coast = "cubic-bezier(.1,.6,.3,1)", R0 = C - 600, R1 = C - 350, R2 = C - 100;
  // the page: up 46 px under the finger and 12 more on the fling; it fades out, goes back to its top and fades in
  const page = (px, t, op = 1, easing = "linear") => ({ offset: at(t), transform: `translateY(${px}px)`, clipPath: `inset(${-px}px 0 0 0)`, opacity: op, easing });
  run(cn, [page(0, 0), page(0, 350, 1, ease), page(-46, 1100, 1, coast), page(-58, END), page(-58, R0), page(-58, R1, 0), page(0, R1 + 1, 0), page(0, R2, 1), page(0, C)]);
  const tall = (px, t, easing = "linear") => ({ offset: at(t), height: px + "px", easing });
  run(pl, [tall(44, 0), tall(44, 350, ease), tall(28, 1100), tall(28, R1), tall(44, R2), tall(44, C)]);
  // the light: dimmed by the touch (by the scroll with 0), kept dim for the wait after the scroll's end, back in 1.6 s
  const R = .8, dim = sec(v) ? 200 : 350, back = END + wait(v), op = (x, t) => ({ offset: at(t), opacity: x });
  lit.style.transition = "none"; lit.dataset.wait7 = sec(v); // (the phones differ only in their timing: said in the markup too)
  run(lit, [op(R, 0), op(R, dim), op(R * .25, dim + 180), op(R * .25, back), op(R, back + 1600), op(R, C)]);
  // the finger: down near the bottom, up the page, then lifted
  const fy = [H * .82, H * .38], fing = (yy, x, t, easing = "linear") => ({ offset: at(t), translate: `${W * .55}px ${yy}px`, opacity: x, easing });
  f.classList.add("hold"); f.style.left = f.style.top = "0px"; f.style.transition = "none";
  run(f, [fing(fy[0], 0, 0), fing(fy[0], 1, 150), fing(fy[0], 1, 350, ease), fing(fy[1], 1, 1100), fing(fy[1], 0, 1220), fing(fy[1], 0, C)]);
  return "";
});
// Ambient mode in fullscreen (Max, Nov 28: check it against Morphe's code). AmbientModePatch.getFullScreenBackgroundColor:
// in fullscreen YouTube tints the player's background with the video's colours, and the patch forces it to plain
// black. The background only shows where the video does not fill the screen, so the light sits in the bars beside
// the video and nowhere else (the old drawing had a glow all around a small video). The bars take the share of the
// screen they have on a long phone. With Enhanced Ambient mode its light is what lights the bars, and the same
// switch turns it off in fullscreen (AmbientLightController.update, fullscreenOff). No sentences: the bars say it.
scen("ambient", "disable_fullscreen_ambient_mode", (box, on) => {
  const enh = !!VE("morphe_enhanced_ambient_mode"), op = enh ? Math.max(.1, slid("morphe_enhanced_ambient_mode_strength") / 100) * .9 : .8;
  const fade = "linear-gradient(90deg,rgba(0,0,0,.35),#000 10%,#000 90%,rgba(0,0,0,.35))";
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:#000"></div><div class="am7" style="position:absolute;inset:0;background:linear-gradient(180deg,#ff8a3d 0%,#e2456f 45%,#3b2a7a 100%);filter:blur(2px) saturate(1.3);opacity:${op.toFixed(2)};-webkit-mask-image:${fade};mask-image:${fade};transition:opacity .5s"></div><div class="fsv7" style="position:absolute;top:0;bottom:0;left:10%;right:10%;background:${AMB_ART}"></div>`); // the film of the live preview
  const dev = box.querySelector(".dev");
  at(300, () => { if (on) dev.querySelector(".am7").style.opacity = 0; });
  return "";
});
// Auto captions visibility (Max, Nov 23 PM): a video with auto-generated captions starts muted, then the
// sound comes on. The caption line shows in the part of the story the choice allows: always, never, only
// with sound, or only while muted.
// Morphe (AutoCaptionsPatch): two moments turn captions on by themselves: a video previewing muted in the
// feed, and a video starting with sound on the watch page. Each option picks which of the two may show
// them (Max, Nov 24: the old story played both on one video, as if unmuting were the trigger).
// "Always show" keeps YouTube's own (both); the CC button still works by hand in every case.
// Round 136 (Max: "the last two buttons I don't think it's what they do"), read again from AutoCaptionsPatch:
//   disableAutoCaptions: the caption track YouTube selects by itself when a video loads is kept only by
//     BOTH_ENABLED and WITH_VOLUME_ONLY ("Show when unmuted");
//   disableMuteAutoCaptions: YouTube's "captions when the phone's volume is at zero" feature stays on only
//     for BOTH_ENABLED and WITHOUT_VOLUME_ONLY ("Show when muted").
// So the two moments are one video: it starts with the volume up, then the phone's volume goes to zero.
// Two readouts under the video keep both answers on screen, so every option ends different.
// Round 137 (Max: hard to read): no small print. The two moments are two videos on one screen, each with a
// readout in the standard pill size (volume up / volume at zero) and its caption line drawn large or not at
// all; the second one lights up after the first, and both stay, so every option ends on its own picture.
SCN_HOLD.morphe_auto_captions_style = 2560; // 20% faster (Max, round 139)
SCN_KNOWS.morphe_auto_captions_style = new Set(["DEFAULT"]); // drawn below: YouTube decides at both moments
scen("captions", "auto_captions_style", (box, v) => {
  situation("A video starts with sound, and with the phone's volume at zero");
  const show = muted => v === "BOTH_ENABLED" || (muted ? v === "WITHOUT_VOLUME_ONLY" : v === "WITH_VOLUME_ONLY");
  // one thing per spot: the volume readout top left; at the bottom either the caption line or a grey "Off"
  const vid = (id, art, muted, line) => `<div class="ac7" data-s="${id}" style="position:relative;min-height:0;border-radius:4px;background:${ART[art]};opacity:.3;transition:opacity .3s">
      <span class="badge7" style="left:3px;top:3px;display:inline-flex;flex-direction:row;align-items:center;gap:3px;white-space:nowrap">${ico7(muted ? "mute" : "vol", 6)}<span>${muted ? "Vol 0%" : "Vol 60%"}</span></span>
      <span class="cap7" style="position:absolute;left:50%;bottom:9px;translate:-50% 0;font-size:8.5px;line-height:1.35;font-weight:500;color:#fff;background:rgba(8,8,8,.85);padding:1px 5px;border-radius:2px;white-space:nowrap;opacity:0;transition:opacity .25s">${line}</span>
      <span class="badge7 cc7" style="left:50%;right:auto;top:auto;bottom:9px;translate:-50% 0;color:#aaa;opacity:0;transition:opacity .25s;display:inline-flex;flex-direction:row;align-items:center;gap:3px;white-space:nowrap">${ico7("cc", 6, "#aaa")}<span>Off</span></span></div>`;
  // the two videos share the phone's height, whatever size the phone is drawn at
  box.innerHTML = device("port", `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-template-rows:1fr 1fr;gap:5px;font-size:7px;color:#ddd">${vid("up", 3, false, "Hello again!") + vid("zero", 4, true, "Hello again!")}</div>`);
  const dev = box.querySelector(".dev");
  // Default (Morphe 2.5.0-dev.8's new first choice, AutoCaptionsPatch returns YouTube's own answer): YouTube decides by
  // itself at both moments, so the grey readout says Auto instead of Off
  const own = v === "DEFAULT";
  const play = (id, on) => { const e = dev.querySelector(`.ac7[data-s="${id}"]`); if (!e) return; e.style.opacity = 1; const c = e.querySelector(on ? ".cap7" : ".cc7"); if (own) c.lastElementChild.textContent = "Auto"; c.style.opacity = 1; flash7(c); };
  at(60, () => play("up", show(false)));
  at(1120, () => play("zero", show(true)));
  return "";
});
scen("captions", "auto_translate_additional_languages", (box, on) => {
  situation("Auto-translate menu in captions");
  box.innerHTML = device("port", pageRows(player7(3) + `<div style="background:#212121;border-radius:5px;padding:4px;display:grid;gap:1.5px;font-size:8px;line-height:1.2"><b>Auto-translate</b>${["English", "German", "Spanish"].map(t => `<div>${t}</div>`).join("")}<div class="mo7" style="display:grid;gap:2px"></div></div>`));
  const dev = box.querySelector(".dev");
  at(700, () => { if (on) dev.querySelector(".mo7").innerHTML = ["Norwegian", "Icelandic", "Welsh", "Yoruba"].map(t => `<div style="color:#3ea6ff;animation:ghostin .3s">${t}</div>`).join(""); });
  return on ? "More languages in the auto-translate list" : "Only the default languages (stock)";
});
scen("captions", "fix_transcript", (box, on) => {
  situation("Opening the transcript");
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Transcript</b><div class="tr7" style="display:grid;gap:3px;font-size:6px"></div>`));
  const dev = box.querySelector(".dev"), tr = dev.querySelector(".tr7");
  at(500, () => { tr.innerHTML = on ? ["0:00 Welcome back to the cabin", "0:04 Today: the roof", "0:09 First the beams"].map(t => `<div>${t}</div>`).join("") : `<div style="color:#aaa">Transcript unavailable</div>`; });
  return on ? "The transcript loads" : "The transcript fails to load on patched builds (stock)";
});
for (const [k, sit, html] of [
  ["hide_live_chat_donators_bar", "Live chat", `<div style="display:flex;gap:3px">${[1, 3, 5].map(i => `<span style="padding:0 4px;border-radius:6px;background:${["#1e88e5", "#ffb300", "#e53935"][i % 3]};font-size:5.5px">€${i * 2}</span>`).join("")}</div>`],
  ["hide_live_chat_scroll_to_bottom_button", "Scrolling up in live chat", `<div style="display:flex;justify-content:center"><span style="width:14px;height:14px;border-radius:50%;background:#3ea6ff;display:grid;place-items:center">${ico7("down", 9, "#000")}</span></div>`],
  ["hide_live_chat_tooltips", "Live chat", `<div style="padding:3px 4px;border-radius:3px;background:#3ea6ff;color:#000;font-size:6px;line-height:1.25;width:max-content;max-width:100%">Subscribers-only chat</div>`],
  ["hide_comments_none_yet", "A video with no comments yet", `<div style="text-align:center;font-size:6px;color:#aaa;padding:6px">${ico7("comment", 12, "#aaa")}<div>No comments yet. Start the conversation</div></div>`]]) {
  const isChat = /live chat/i.test(sit);
  // a live chat ends in its input bar: the donators bar sits over the messages, the tooltip and the
  // scroll-to-bottom button over the input bar (Morphe: "tooltip popups shown near the chat input bar");
  // the empty state is the whole list, with no comment beside it
  const input = (t) => `<div style="display:flex;gap:3px;align-items:center"><div style="flex:1;min-width:0;height:10px;border-radius:5px;background:#272727;font-size:5.5px;line-height:10px;padding:0 4px;color:#aaa">${t}</div>${ico7("emoji", 7)}</div>`;
  const msgs = chat7([[1, "ola", "so pretty"], [2, "mia", "green!!"], [3, "ken", "😍"]]);
  hidePage("comments", k, sit, player7(5) + (isChat ? (/donators/.test(k) ? tgt7(html) + msgs : msgs + tgt7(html)) + input("Chat…")
    : top7("Comments", ["sort", "close"]) + tgt7(html) + (/none_yet/.test(k) ? input("Add a comment…") : cmt7(2, "Lovely build!"))));
}
// Comments section in Home feed (Max, Nov 28: refine from Morphe's code). CommentsFilter.isFiltered: the comments
// group (video_metadata_carousel, _comments, teaser_carousel_with_controller) inside a path that starts with
// video_lockup_with_attachment.e, the feed's video card that carries an attachment. So it is the comments teaser
// attached to a video's own card (its count, a top comment, the pager of the teaser carousel), and only that part
// goes: the video above it stays and the next video moves up. No blue line (redrawn).
hidePage("comments", "hide_comments_section_in_home_feed", "", feed7(`<div style="display:grid;gap:3px">${big7(3, "Building a tiny cabin")}${tgt7(`<div class="hfc7" style="padding:3px 4px;border-radius:4px;background:#1b1b1b;display:grid;gap:2px"><div style="display:flex;gap:3px;align-items:baseline;font-size:6px"><b>Comments</b><span style="color:#aaa">1.2K</span></div><div style="display:flex;gap:3px;align-items:center;font-size:6px;color:#ddd"><span style="width:8px;height:8px;border-radius:50%;background:${AV[2]};flex:none"></span><span style="min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Lovely build! That stove…</span></div><div style="display:flex;gap:2px;justify-content:center">${[1, 0, 0].map(o => `<i style="width:3px;height:3px;border-radius:50%;background:${o ? "#f1f1f1" : "#555"}"></i>`).join("")}</div></div>`)}</div>` + big7(4, "Night train to Bodø")));
scen("comments", "hide_comments_preview_comment_cards", (box, on) => {
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b><div class="cb7${on ? " new7" : ""}" style="transition:all .3s;overflow:hidden;border-radius:5px;background:#272727;padding:${on ? "2px 6px" : "4px"};font-size:6px;${on ? "width:max-content" : ""}">${on ? `${ico7("comment", 7)} 341` : `<b>Comments 341</b>${cmt7(2, "Lovely build!")}`}</div>${row7(2, "Up next")}`));
  return on ? "A small comments button instead of the preview card" : "A large comments card with a preview (stock)";
});
scen("comments", "sanitize_comments_highlighted_search_links", (box, on) => {
  situation("A comment with a highlighted word");
  box.innerHTML = device("port", pageRows(top7("Comments", ["sort", "close"]) + cmt7(2, `Which <span class="hl7 chg7" style="color:#3ea6ff;white-space:nowrap">${I("search", "ico", 'style="width:6px;height:6px;fill:#3ea6ff;display:inline-block;vertical-align:-1px;margin-right:1px"')}wood stove</span> is that?`) + cmt7(3, "Subscribed for part 2")));
  const dev = box.querySelector(".dev");
  at(700, () => { if (!on) return; const h = dev.querySelector(".hl7"); h.innerHTML = "wood stove"; h.style.color = "inherit"; });
  return on ? "Words in comments are plain text, not search links" : "YouTube turns some words into search links (stock)";
});
scen("shorts", "disable_shorts_resuming_on_startup", (box, on) => {
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;display:grid;place-items:center;background:#000"><div style="width:24px;height:17px;border-radius:5px;background:#ff0033;display:grid;place-items:center">${ico7("play", 10)}</div></div>`);
  const dev = box.querySelector(".dev");
  at(700, () => { dev.innerHTML = on ? pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + nav7() : `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;right:4px;bottom:20px;display:grid;gap:4px">${ico7("like", 10)}${ico7("comment", 10)}${ico7("share", 10)}</div>` + nav7(); });
  return ""; // no lines (Max, Nov 25): the phones show where the app opens
});
for (const [k, where, page] of [
  ["hide_shorts_channel", "A channel page", top7("Fjord & Timber", ["search", "more"]) + `<div style="display:flex;gap:6px;font-size:6px"><span>Videos</span><span>Live</span></div>`],
  ["hide_shorts_history", "History", top7("History", ["search", "more"])],
  ["hide_shorts_search", "Search results", search7("cabin", "")],
  ["hide_shorts_subscriptions", "Subscriptions", top7("Subscriptions", ["search"])]])
  hidePage("shorts", k, where, page + row7(2, "Building a tiny cabin") + tgt7(`<div><div style="display:flex;gap:3px;align-items:center;font-size:6.5px">${ico7("shorts", 8, "#ff0033")}<b>Shorts</b></div><div style="display:flex;gap:3px;margin-top:2px">${[5, 6, 7].map(i => `<div style="width:18px;height:30px;border-radius:2px;background:${ART[i]}"></div>`).join("")}</div></div>`) + row7(4, "Night train to Bodø"));
// ShortsFilter.hideShortsNotification: a push notification that opens a Short never shows (phone's shade)
// Android's notification shade: each notification one compact card (app line, one-line title and text, its
// thumbnail), so both sit well above the half phone's fade (Max, Nov 29: still too hidden in the App view)
hidePage("shorts", "hide_shorts_notifications", "", `<div style="position:absolute;inset:0;background:#1a1d24;padding:7px 5px;display:grid;gap:3px;grid-template-columns:minmax(0,1fr);align-content:start;font-size:6px"><div style="display:flex;justify-content:space-between;font-size:6px;color:#aaa"><span>9:41</span><span>Sun, Nov 29</span></div>${[["Fjord & Timber uploaded", "Night train to Bodø", 4, 0], ["New Short from Fjord & Timber", "Roof day!", 5, 1]].map(([t, x, i, sh]) => { const n = `<div style="display:flex;gap:4px;align-items:center;padding:3px 4px;border-radius:6px;background:#2a2e38"><span style="width:9px;height:9px;border-radius:50%;background:#ff0033;display:grid;place-items:center;flex:none">${ico7("play", 5)}</span><div style="flex:1;min-width:0;line-height:1.25"><div style="font-size:5px;color:#aaa">YouTube · now</div><b style="display:block">${t}</b><div style="color:#ccc;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${x}</div></div><div style="width:${sh ? 9 : 16}px;height:${sh ? 15 : 10}px;border-radius:2px;background:${ART[i]};flex:none"></div></div>`; return sh ? tgt7(n) : n; }).join("")}</div>`, { raw: true });
// ShortsFilter: the Shorts shelf inside a video's description panel (EngagementPanel.isDescription), not a Short's caption
hidePage("shorts", "hide_shorts_video_description", "", player7(3) + `<div style="display:grid;gap:3px;background:#1b1b1b;border-radius:4px;padding:4px;font-size:6px"><b style="font-size:6.5px">Description</b><div style="color:#ccc">Roof day! Part 4 of the cabin build.</div>` + tgt7(`<div><div style="display:flex;gap:3px;align-items:center">${ico7("shorts", 8, "#ff0033")}<b>Shorts</b></div><div style="display:flex;gap:3px;margin-top:2px">${[5, 6, 7].map(i => `<div style="width:16px;height:27px;border-radius:2px;background:${ART[i]};flex:none"></div>`).join("")}</div></div>`) + `<div style="color:#aaa">Chapters</div></div>`);
hidePage("shorts", "hide_shorts_search_suggestions", "A Short", `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;left:5px;right:22px;bottom:8px;display:grid;gap:3px;justify-items:start;font-size:6px"><div class="tgt7" style="padding:2px 5px;border-radius:7px;background:rgba(0,0,0,.6);display:flex;gap:3px;align-items:center">${ico7("search", 7)}Search “cabin roof”</div><div style="display:flex;gap:3px;align-items:center"><span style="width:9px;height:9px;border-radius:50%;background:${AV[5 % AV.length]}"></span><b>@tinykitchen</b></div><div>Tiny pancakes for a tiny breakfast</div></div>`, { raw: true }); // a suggested action: the pill above the channel (ShortsFilter), not a bar at the top
// ShortsAutoplayPatch: the setting decides only while the Short plays in a picture-in-picture window; at its end
// On plays the next Short, Off plays the same one again (repeat)
scen("shorts", "shorts_autoplay_background", (box, on) => {
  // Max, Nov 29 17:11 ("incomplete and unclear"): a home screen with the Short in its picture-in-picture
  // window, big enough to read; each Short plays to its end twice. On, the next Short slides up in the window
  // with its own name; Off, the same Short starts again under a loop mark
  // the home screen (Max, Nov 30: "poor, redesign it"): wallpaper, status bar, clock widget, app tiles with their
  // glyphs, a search bar and a dock, the Short's window floating over the tiles at the right
  const sh = (a, ch, t) => `<div class="pv8" style="position:absolute;inset:0;background:${ART[a]}"><div style="position:absolute;left:4px;right:4px;bottom:6px;font-size:5.5px;line-height:1.25;text-shadow:0 1px 2px #000"><b style="display:block">${ch}</b>${t}</div></div>`;
  box.innerHTML = device("port", homeScreen7()
    + `<div class="pip7" style="position:absolute;right:6px;top:56px;width:46%;aspect-ratio:9/15;border-radius:6px;overflow:hidden;box-shadow:0 4px 12px rgba(0,0,0,.7);background:#000;z-index:2">${sh(5, "@fjordtimber", "Tiny cabin tour")}<i class="pb7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033;z-index:2"></i></div>`);
  const dev = box.querySelector(".dev"), pip = dev.querySelector(".pip7"), pb = dev.querySelector(".pb7");
  // the first Short is mostly played already, so its end comes soon after the phones appear
  const PLAY = 1300, run = (from = 0) => { pb.style.transition = "none"; pb.style.width = from + "%"; void pb.offsetWidth; pb.style.transition = `width ${Math.round(PLAY * (1 - from / 100) * scStretch)}ms linear`; pb.style.width = "100%"; };
  const next = [[6, "@railnorth", "Night train to Bodø"], [2, "@fjordtimber", "Roof day!"]];
  const end = n => {
    if (on) {
      const cur = pip.querySelector(".pv8"); cur.insertAdjacentHTML("afterend", sh(...next[n])); const nx = cur.nextElementSibling, d = Math.round(350 * scStretch);
      nx.style.transform = "translateY(100%)"; void nx.offsetWidth; [cur, nx].forEach(e => { e.style.transition = `transform ${d}ms var(--ease)`; });
      cur.style.transform = "translateY(-100%)"; nx.style.transform = "none"; later(() => cur.remove(), d + 50);
    } else {
      pip.insertAdjacentHTML("beforeend", `<span class="lp7" style="position:absolute;inset:0;margin:auto;width:20px;height:20px;border-radius:50%;background:rgba(0,0,0,.6);display:grid;place-items:center;z-index:3;transition:opacity .3s">${ico7("loop", 12)}</span>`);
      const lp = pip.querySelector(".lp7:last-of-type"); later(() => { lp.style.opacity = "0"; later(() => lp.remove(), 350); }, Math.round(600 * scStretch));
    }
    run();
  };
  at(0, () => run(70)); at(PLAY * .3 + 100, () => end(0)); at(PLAY * 1.3 + 250, () => end(1));
  return "";
});
// Disable background play: leaving the app during a Short, the Short shrinks into its icon on the home screen
// (the same home screen as Autoplay in background); On, it pauses; Off, it keeps playing in the background, shown
// as the media pill at the top of the screen: the Short's picture, its name, sound bars moving and its time running
// (Max, Dec 1: the Short left too fast, twice as slow now; the playing side shows the Short playing in a pill)
scen("shorts", "shorts_disable_background_playback", (box, on) => {
  box.innerHTML = device("port", homeScreen7() + `<div class="sv7" style="position:absolute;inset:0;background:${ART[5]};transform-origin:84% 91%;z-index:2"></div>`);
  const dev = box.querySelector(".dev"), sv = dev.querySelector(".sv7"), LEAVE = 760;
  at(500, () => sv.animate([{ transform: "none", opacity: 1, borderRadius: "0" }, { transform: "scale(.08)", opacity: 0, borderRadius: "40px" }], { duration: LEAVE, easing: "cubic-bezier(.3,0,.2,1)", fill: "forwards" }));
  at(500 + LEAVE + 60, () => {
    if (on) { dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:6px;z-index:3">${ico7("pause", 7)} Short paused</div>`); return; }
    const bars = [0, 1, 2].map(i => `<i style="width:1.5px;height:7px;border-radius:1px;background:#ff4e45;transform-origin:50% 100%;transform:scaleY(.4)"></i>`).join("");
    dev.insertAdjacentHTML("beforeend", `<div class="np7" style="position:absolute;left:50%;top:5px;z-index:3;translate:-50% 0;max-width:calc(100% - 14px);box-sizing:border-box;display:flex;align-items:center;gap:3px;padding:2px 6px 2px 2px;border-radius:999px;background:rgba(18,18,18,.94);box-shadow:0 2px 8px rgba(0,0,0,.55);font-size:5.5px;white-space:nowrap;overflow:hidden">`
      + `<span style="width:11px;height:11px;border-radius:50%;background:${ART[5]};flex:none"></span><span style="line-height:1.2;min-width:0;overflow:hidden;text-overflow:ellipsis"><b style="display:block;overflow:hidden;text-overflow:ellipsis">Tiny cabin tour</b><span style="color:#aaa">@fjordtimber</span></span>`
      + `<span class="eq7" style="display:flex;gap:1px;align-items:flex-end;height:7px;margin-left:1px;flex:none">${bars}</span>${ico7("pause", 7)}`
      + `<i class="nb7" style="position:absolute;left:10px;right:10px;bottom:1px;height:1px;background:rgba(255,255,255,.25)"><i style="position:absolute;left:0;top:0;bottom:0;width:20%;background:#fff"></i></i></div>`);
    const np = dev.querySelector(".np7");
    // the pill opens out of the status bar, then the Short plays on in it
    np.animate([{ scale: ".35 .6", opacity: 0 }, { scale: "1 1", opacity: 1 }], { duration: 520, easing: "cubic-bezier(.2,1.25,.3,1)" });
    np.querySelectorAll(".eq7 i").forEach((e, i) => e.animate([{ transform: "scaleY(.35)" }, { transform: "scaleY(1)" }, { transform: "scaleY(.5)" }, { transform: "scaleY(.85)" }, { transform: "scaleY(.35)" }], { duration: 620 + i * 110, delay: i * 90, iterations: 6, easing: "ease-in-out" }));
    np.querySelector(".nb7 > i").animate([{ width: "20%" }, { width: "62%" }], { duration: 4000 * scStretch, easing: "linear", fill: "forwards" });
  });
  return "";
});
scen("shorts", "shorts_remember_playback_speed", (box, on) => {
  situation("Changing speed on a Short, then swiping"); // no blue line (Max, Nov 20)
  // the whole story: the Short plays at 1×, you set 1.5× on it (both phones), then swipe. The next
  // Short brings its own readout: still 1.5× when remembered, back to 1× when not.
  const sp = (t, cls = "") => `<div class="sp7 toastin ${cls}" style="top:8px">${t}</div>`;
  box.innerHTML = device("port", `<div class="sv7" style="position:absolute;inset:0;background:${ART[5]};transition:transform .4s var(--ease)">${sp("1×", "chg7")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(400, () => { fingerTo(f, W * .5, 13); tapF(f); });
  at(700, () => { dev.querySelector(".sp7").textContent = "1.5×"; });
  at(880, () => f.classList.remove("show"));
  at(1700, () => fingerTo(f, W * .5, H * .7)); at(1900, () => { fingerTo(f, W * .5, H * .25, 400); swipeShort7(dev, ART[6], 400, sp(on ? "1.5×" : "1×")); });
  at(2400, () => { f.classList.remove("show"); flash7([...dev.querySelectorAll(".sp7")].pop()); });
  return on ? "The next Short keeps your speed" : "Every Short starts at normal speed (stock)";
});
scen("shorts", "hide_shorts_live_streams", (box, on) => {
  box.innerHTML = device("port", `<div class="sv7" style="position:absolute;inset:0;background:${ART[5]};transition:transform .4s var(--ease)"></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  // the LIVE badge is part of the live Short: it slides in with it
  const live = `<span style="position:absolute;left:5px;top:8px;background:#cc0000;font-size:6px;padding:0 3px;border-radius:2px">LIVE</span>`;
  // Morphe 2.5.0-dev.8 (ShortsFilter.filterSequenceResponse; "Skip live Shorts" and "Hide live preview" became this
  // one setting) takes live streams out of the Shorts sequence: Off the swipe brings the live Short, On the next
  // regular Short, with nothing shown about it
  at(400, () => fingerTo(f, W * .5, H * .7)); at(600, () => { fingerTo(f, W * .5, H * .25, 400); swipeShort7(dev, on ? ART[6] : ART[0], 400, on ? "" : live); });
  at(1100, () => f.classList.remove("show"));
  return "";
});
// Morphe (QuickActionsMarginPatch): the quick actions container under the fullscreen seekbar gets a top
// margin of this many dp (Math.round(dp * density) px; 0 leaves YouTube's own). The row stays at the bottom
// of the screen, so the space opens above it: the seekbar and time go up. True to scale: the drawn phone is
// a landscape phone 412 dp tall (Realme GT 8 Pro), so a dp is its height / 412 px (Max, Nov 25: match the
// scale). The dp label sits on the row's line, right of the buttons, so it never crosses the seekbar.
// a phone's inner height, measured once per phone size: reading it from a phone just drawn laid the whole
// page out again at every value of a slider (Max, Nov 25: the wheel lagged)
const DEV_INNER = {};
const devInnerH = dev => DEV_INNER[dev.style.height + "/" + dev.className] ??= dev.clientHeight;
scen("watch", "quick_actions_top_margin", (box, v) => {
  // no blue or white lines (Max, Nov 25): the drawing and the dp labels say it
  const m = Number(v) || 0, live = scLive;
  const qa = ["like", "dislike", "comment", "save", "share", "plist"].map(n => `<span style="flex:none;display:grid;place-items:center;width:15px;height:10px;border-radius:5px;background:rgba(255,255,255,.16)">${ico7(n, 6, "#fff")}</span>`).join("");
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div><div style="position:absolute;inset:0;background:linear-gradient(transparent 45%,rgba(0,0,0,.55))"></div>
    <div class="up7" style="position:absolute;left:8px;right:8px;bottom:19px"><b style="display:block;font-size:5.5px;margin-bottom:2px">21:40 / 41:05</b><div style="height:2px;border-radius:1px;background:rgba(255,255,255,.35)"><div style="width:52%;height:100%;background:#f00;border-radius:1px"></div></div></div>
    <div class="gap7" style="position:absolute;right:4px;bottom:19px;width:2px;height:0;border:solid #ffd21f;border-width:1px 0;background:linear-gradient(#ffd21f,#ffd21f) center/1px 100% no-repeat;box-sizing:border-box;opacity:0"></div>
    <div style="position:absolute;left:8px;right:8px;bottom:4px;display:flex;gap:3px">${qa}</div>`);
  const dev = box.querySelector(".dev"), up = dev.querySelector(".up7"), gap = dev.querySelector(".gap7");
  const k = devInnerH(dev) / 412, px = dp => dp * k;
  // the space at a size in dp, with the yellow measure beside it (only while there is a space)
  const set = dp => { up.style.translate = `0 -${px(dp)}px`; gap.style.height = px(dp) + "px"; gap.style.opacity = dp > .5 ? 1 : 0; };
  const label = () => { if (m) dev.insertAdjacentHTML("beforeend", `<b class="new7" style="position:absolute;right:4px;bottom:5px;font-size:5px;line-height:8px;color:#ffd21f">${m} dp</b>`); };
  // while the slider moves the space follows the finger, gliding on from where it is drawn right now (the
  // 24 dp example when the drag starts at the default); otherwise it opens on its side as you watch
  const g = liveGlide("morphe_quick_actions_top_margin", m);
  if (live) {
    set(m); label();
    if (g && Math.abs(g[0] - m) > .05) {
      const o = { duration: LIVE_GLIDE_MS, easing: LIVE_GLIDE_EASE };
      up.animate([{ translate: `0 -${px(g[0])}px` }, { translate: `0 -${px(m)}px` }], o);
      gap.animate([{ height: px(g[0]) + "px", opacity: g[0] > .5 ? 1 : 0 }, { height: px(m) + "px", opacity: m ? 1 : 0 }], o);
    }
  } else if (m) at(350, () => {
    const o = { duration: 520, easing: "cubic-bezier(.2,.8,.2,1)" };
    set(m); label();
    up.animate([{ translate: "0 0" }, { translate: `0 -${px(m)}px` }], o);
    gap.animate([{ height: "0px", opacity: 0 }, { height: px(m) + "px", opacity: 1 }], o);
  });
  return "";
});
scen("fullscreen", "swipe_ignore_when_locked", (box, on) => {
  situation("Swiping while the screen is locked"); // no blue line (Max, Nov 20)
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div><div class="toastin" style="top:6px">${ico7("lock", 9)} Locked</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => fingerTo(f, W * .82, H * .7)); at(500, () => fingerTo(f, W * .82, H * .3, 500));
  at(1100, () => { f.classList.remove("show"); if (on) { toast7(dev, "Ignored while locked", "50%"); } else dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">${ico7("vol", 11)} 80%</div>`); });
  return on ? "Swipe gestures do nothing while locked" : "Swipes still change volume when locked (stock)";
});
scen("fullscreen", "swipe_lowest_value_enable_auto_brightness", (box, on) => {
  situation("Swiping brightness all the way down");
  box.innerHTML = device("land", `<div class="br7" style="position:absolute;inset:0;background:${ART[3]};transition:filter .6s"></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => fingerTo(f, W * .18, H * .3)); at(500, () => { fingerTo(f, W * .18, H * .85, 700); dev.querySelector(".br7").style.filter = "brightness(.35)"; });
  at(1300, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">${ico7("bright", 8)} ${on ? "Auto" : "0%"}</div>`); if (on) dev.querySelector(".br7").style.filter = "brightness(.8)"; });
  return on ? "Below the lowest level, brightness switches to automatic" : "It stays at the lowest level (stock)";
});
scen("fullscreen", "swipe_save_and_restore_brightness", (box, on) => {
  situation("Leaving fullscreen after dimming the video"); // no blue line (Max, Nov 20)
  box.innerHTML = device("land", `<div class="br7" style="position:absolute;inset:0;background:${ART[3]};filter:brightness(.45)"></div>`);
  const dev = box.querySelector(".dev");
  at(600, () => { rotate(dev, "port"); dev.innerHTML = pageRows(player7(3) + row7(2, "") + row7(4, "")); dev.querySelector(".pg7").style.filter = on ? "none" : "brightness(.45)"; toast7(dev, on ? "Bright again" : "Still dimmed", "72%"); }); // short words, no row titles: these turned phones are small and the pill covered them
  return on ? "Brightness goes back to your system level outside fullscreen" : "The swipe brightness stays everywhere (stock)";
});
// ---------- App icon and Notification icon (Max, Dec 2: "the live preview doesn't show how any of the icons look")
// Morphe's play mark (custom-branding drawable/morphe_adaptive_foreground_play.xml, 512 units)
const MORPHE_PLAY = {
  a: "M338.522,191.141L130,389.345c0,20.488 23.813,33.294 42.863,23.05L254,368.764l84.523,-47.939 66.871,-39.951C414.496,275.434 420,266.055 420,255.983c0,-10.072 -5.504,-19.451 -14.606,-24.889z",
  b: "M211.339,120.261L172.863,99.57c-15.053,-8 -34.225,-1.777 -40.68,13.204c-0.311,0.965 -0.617,1.931 -0.873,2.925c-0.665,2.042 -1.064,4.15 -1.189,6.28c-0.039,0.304 -0.086,0.606 -0.121,0.91v266.186c1.194,15.262 10.893,26.566 27.932,26.886c26.079,0 54.147,-37.845 54.147,-53.491V129.049c0,-3.009 -0.271,-5.94 -0.74,-8.788z",
  c: "M420,255.982c0,-10.072 -5.504,-19.451 -14.606,-24.889l-66.872,-39.952C310.753,174.55 282.571,158.566 254,143.201L172.863,99.57C152.795,89.018 130.905,103.393 130,122.619l208.522,198.205 66.872,-39.952C414.496,275.434 420,266.054 420,255.982z",
};
// the background colour of each Morphe icon (drawable/morphe_adaptive_background_*.xml)
const MORPHE_ICON_BG = { BLACK: "#000000", DARK: "#0B1D33", LIGHT: "#EEEEEE", PLAY: "#EEEEEE", PLAY_BLACK: "#000000", CUSTOM: "#FFFFFF" };
// A Morphe icon as its picker draws it (IconListPreference.renderToRounded): the adaptive icon's 108-unit canvas
// cropped to its middle 72 units, background colour, then the mark (Morphe black, dark, light) or the play mark
// (Morphe play light, play black), scaled to 0.6 of the canvas as in the foreground files. Custom is the user's own
// picture, chosen while patching; it is drawn as Morphe's placeholder (the mark on white).
function morpheIconArt(style) {
  const id = "mi" + (++markN), play = /^PLAY/.test(style);
  const grad = play ? 'x1="129" y1="96" x2="418" y2="320"' : 'x1="83" y1="216" x2="429" y2="216"';
  const parts = play ? [[MORPHE_PLAY.a, "#00AFAE"], [MORPHE_PLAY.b, "#1E5AA8"], [MORPHE_PLAY.c, `url(#${id})`]]
    : [[MORPHE_MARK.left, "#1E5AA8"], [MORPHE_MARK.right, "#00AFAE"], [MORPHE_MARK.wave, `url(#${id})`]];
  return `<svg viewBox="85.333 85.333 341.333 341.333" style="width:100%;height:100%;display:block"><defs><linearGradient id="${id}" gradientUnits="userSpaceOnUse" ${grad}><stop offset="0" stop-color="#1E5AA8"/><stop offset="1" stop-color="#00AFAE"/></linearGradient></defs><rect width="512" height="512" fill="${MORPHE_ICON_BG[style] || "#fff"}"/><g transform="translate(102.4 102.4) scale(.6)">${parts.map(([d, c]) => `<path d="${d}" fill="${c}"/>`).join("")}</g></svg>`;
}
// YouTube's own launcher icons (Original, and from 21.41 the alternative icons YouTube ships without showing them:
// analog, cake, metal, then from 21.47 fur, watercolor, classic and retro TV). In the app the page shows the real ones
// (MorpheApp.icon); here they are drawn after their names, on the 48-unit grid of a launcher icon.
const YT_PLAY = (x, y, w, h, body, tri, extra = "") => { const r = h * .28, cx = x + w * .5, cy = y + h * .5, t = h * .26; return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${body}" ${extra}/><path d="M${cx - t * .8} ${cy - t}v${t * 2}l${t * 1.75} ${-t}z" fill="${tri}"/>`; };
const YT_ICON_ART = {
  ORIGINAL: () => `<rect width="48" height="48" fill="#fff"/>${YT_PLAY(9, 14, 30, 21, "#ff0033", "#fff")}`,
  // analog: printed on warm paper, the ink a little off its place
  YOUTUBE_ICON1: () => `<rect width="48" height="48" fill="#efe4cf"/>${[9, 17, 31, 39].map(y => `<path d="M0 ${y}h48" stroke="#d9cbb0" stroke-width=".6"/>`).join("")}<rect x="10" y="15" width="30" height="21" rx="6" fill="#7a1f19" opacity=".35"/>${YT_PLAY(9, 14, 30, 21, "#c8352b", "#f6efe0")}`,
  // cake: a pink plate, icing running over the top of the red button, sprinkles
  YOUTUBE_ICON2: () => `<rect width="48" height="48" fill="#ffd3dd"/>${YT_PLAY(9, 14, 30, 21, "#e8414d", "#fff")}<path d="M9 19.5v-.5c0-2.8 2.3-5 5-5h20c2.8 0 5 2.2 5 5v.5c-1.6 0-1.6 2.6-3.2 2.6s-1.6-2-3.2-2-1.6 3.4-3.2 3.4-1.6-3-3.2-3-1.6 2.2-3.2 2.2-1.6-2.6-3.2-2.6-1.6 3-3.2 3-1.6-3.6-3.2-3.6z" fill="#fff8f0"/>${[[14, 17, "#4dc3ff"], [20, 16, "#ffd23f"], [27, 17.5, "#7bd389"], [33, 16.2, "#c38bff"]].map(([x, y, c]) => `<rect x="${x}" y="${y}" width="2.2" height=".9" rx=".45" fill="${c}" transform="rotate(-25 ${x} ${y})"/>`).join("")}`,
  // metal: a brushed silver button on a dark tile
  YOUTUBE_ICON3: () => { const id = "ym" + (++markN); return `<defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f4f4f4"/><stop offset=".5" stop-color="#9c9c9c"/><stop offset=".55" stop-color="#bdbdbd"/><stop offset="1" stop-color="#e2e2e2"/></linearGradient></defs><rect width="48" height="48" fill="#1c1c1c"/>${YT_PLAY(9, 14, 30, 21, `url(#${id})`, "#c4161c", 'stroke="#6d6d6d" stroke-width=".8"')}`; },
  // fur: the button's edge is fluffy
  YOUTUBE_ICON4: () => `<rect width="48" height="48" fill="#fff"/><rect x="9" y="14" width="30" height="21" rx="6" fill="#ff2a3a" stroke="#ff2a3a" stroke-width="3.2" stroke-dasharray=".3 1.1" stroke-linecap="round"/><rect x="9.6" y="14.6" width="28.8" height="19.8" rx="5.6" fill="none" stroke="#ff6470" stroke-width="1.6" stroke-dasharray=".2 1.4" stroke-linecap="round"/>${YT_PLAY(10, 15, 28, 19, "#ff2a3a", "#fff")}`,
  // watercolor: soft washes of red bleeding past the button's edge
  YOUTUBE_ICON5: () => { const id = "yw" + (++markN); return `<defs><radialGradient id="${id}" cx=".4" cy=".35" r=".8"><stop offset="0" stop-color="#ff8a8a"/><stop offset=".6" stop-color="#f0324a"/><stop offset="1" stop-color="#c8102e"/></radialGradient></defs><rect width="48" height="48" fill="#fbf8f2"/><ellipse cx="22" cy="25" rx="18" ry="13" fill="#ff9aa8" opacity=".35"/><ellipse cx="29" cy="22" rx="12" ry="10" fill="#ff5a6e" opacity=".25"/>${YT_PLAY(9, 14, 30, 21, `url(#${id})`, "#fff", 'opacity=".92"')}`; },
  // classic: the logo YouTube had before 2017, "You" beside "Tube" in a red box
  YOUTUBE_ICON6: () => `<rect width="48" height="48" fill="#fff"/><text x="5" y="28.5" font-family="Arial,Helvetica,sans-serif" font-weight="700" font-size="10" fill="#282828" letter-spacing="-.4">You</text><rect x="23.5" y="18.5" width="20" height="13" rx="3.8" fill="#e62117"/><text x="25.2" y="28.4" font-family="Arial,Helvetica,sans-serif" font-weight="700" font-size="8.6" fill="#fff" letter-spacing="-.3">Tube</text>`,
  // retro TV: an old red set with its antenna, the play button on the screen
  YOUTUBE_ICON7: () => `<rect width="48" height="48" fill="#ffe9b8"/><path d="M24 15L17 7.5M24 15l6-8" stroke="#3a3a3a" stroke-width="1.4" stroke-linecap="round"/><rect x="7" y="15" width="34" height="24" rx="6" fill="#ff0033"/><rect x="11" y="19" width="21" height="16" rx="4" fill="#1d1d1d"/><path d="M19.5 23.5v7l6-3.5z" fill="#fff"/><circle cx="36.5" cy="23" r="1.7" fill="#fff"/><circle cx="36.5" cy="29.5" r="1.7" fill="#ffd0d6"/><path d="M12 39l-1.5 3M36 39l1.5 3" stroke="#3a3a3a" stroke-width="1.4" stroke-linecap="round"/>`,
};
// The icon of an App icon choice, as a rounded tile of `size` px (the picker's 22% corners). In the app it is the
// app's own icon (MorpheApp.icon draws it the way Morphe's picker does), so YouTube's icons there are the real ones.
function appIconTile(val, size, cls = "") {
  const v = String(val || "ORIGINAL").toUpperCase(), box = `width:${size}px;height:${size}px;border-radius:${size * .22}px;overflow:hidden;flex:none;display:block;box-shadow:0 1px 2px rgba(0,0,0,.35)`;
  let src = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") src = String(MorpheApp.icon("app", v) || ""); } catch { /* an older app */ }
  if (src.startsWith("data:image/")) return `<img class="${cls}" data-icon="${v}" src="${src}" alt="" style="${box}">`;
  const art = v in MORPHE_ICON_BG ? morpheIconArt(v) : `<svg viewBox="0 0 48 48" style="width:100%;height:100%;display:block">${(YT_ICON_ART[v] || YT_ICON_ART.ORIGINAL)()}</svg>`;
  return `<span class="${cls}" data-icon="${v}" style="${box}">${art}</span>`;
}
// App icon and App name: the top of the home screen (Max, Dec 2: the faded half phone, a bigger icon, the app once,
// not in the grid and the dock too), the app in the first row among a few others with its name under it.
// App icon: the other side's icon (or Original) is there first; then the launcher swaps it for this side's icon: the
// old one shrinks away and the new one springs up in its place.
// App name (Max, Dec 2: Custom did nothing): the name under the icon changes to this side's. Custom is the name
// typed into the "App name" patch option while patching (BaseCustomBrandingPatch customName; the choice is only
// in Morphe's list when one was given, and Morphe has no field for it in the app): in the app the launcher's own
// label for it (MorpheApp.icon("label", value)), here a name typed in letter by letter.
const APP_TILE = 21, CUSTOM_NAME_SAMPLE = "MyTube";
function appNameOf(v) {
  const e = entriesFor("morphe_custom_branding_name"), last = e.length ? e[e.length - 1].value : null;
  let live = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") live = String(MorpheApp.icon("label", String(v)) || ""); } catch { /* an older app */ }
  if (live) return { name: live, custom: false };
  const hit = e.find(x => sameVal(x.value, v));
  if (hit && sameVal(hit.value, last) && /^custom$/i.test(hit.label)) return { name: CUSTOM_NAME_SAMPLE, custom: true };
  return { name: hit ? hit.label : "YouTube", custom: false };
}
// (cols: App name has three columns, so the names under the icons have more room and read larger: Max, Dec 2)
function homeAppScreen(box, icon, name, cols = 4) {
  const app = (ic, label, cls = "") => `<span style="display:grid;justify-items:center;gap:3px;width:100%;min-width:0"><span style="position:relative;width:${APP_TILE}px;height:${APP_TILE}px">${ic}</span><span class="${cls}" style="position:relative;font-size:var(--anm-fs, 5.4px);line-height:1.3;color:#fff;white-space:var(--anm-ws, nowrap);text-align:center;max-width:100%;overflow:hidden;text-overflow:ellipsis;display:var(--anm-d, block);-webkit-box-orient:vertical;-webkit-line-clamp:2;overflow-wrap:anywhere;min-height:var(--anm-mh, 0);text-shadow:0 1px 1px rgba(0,0,0,.5)">${label}</span></span>`;
  const other7 = (n, c, label) => app(`<i style="position:absolute;inset:0;border-radius:6px;background:${c};display:grid;place-items:center;box-shadow:0 1px 2px rgba(0,0,0,.35)">${ico7(n, 12)}</i>`, label);
  const mine = `<span class="aic7" style="position:absolute;inset:0">${appIconTile(icon, APP_TILE, "old7")}</span>`;
  const others = [["image", "#ea4335", "Photos"], ["music", "#f29900", "Music"], ["clock", "#5f6368", "Clock"], ["search", "#9334e6", "Search"], ["gear", "#80868b", "Settings"], ["bookmark", "#00897b", "Notes"], ["chat", "#1a73e8", "Chat"]].map(o => other7(...o));
  const cells = cols === 3 ? [others[0], app(mine, esc(name), "anm7"), ...others.slice(1, 6)] : [others[0], others[1], app(mine, esc(name), "anm7"), ...others.slice(2)];
  // three columns: the names may take two lines, centred, as a launcher wraps a long app name, and the grid uses the
  // whole width (Max, Dec 2, round 16: "YouTube" read cut off in the second column, YouTube Morphe more so)
  // (every name keeps room for two lines and sits at the top of it, so a name that changes length moves no icon)
  const big = cols === 3 ? "--anm-fs:6.2px;--anm-ws:normal;--anm-d:-webkit-box;--anm-mh:2.6em;align-items:start;" : "";
  const side = cols === 3 ? 1 : 3;
  const grid = `<div style="position:absolute;left:${side}px;right:${side}px;top:46px;display:grid;grid-template-columns:repeat(${cols},minmax(0,1fr));justify-items:center;row-gap:8px;${big}">${cells.join("")}</div>`;
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7({ grid, app: hsTile("phone7", "#34a853") })}</div>`);
  return box.querySelector(".dev");
}
function appIconStory(box, v, other) {
  const was = other != null && !sameVal(other, v) ? String(other) : String(v) === "ORIGINAL" ? "LIGHT" : "ORIGINAL";
  // three columns, as App name has (Max, round 8, App icon: "3 columns of icons instead of 4?")
  const dev = homeAppScreen(box, was, appNameOf(V("morphe_custom_branding_name")).name, 3);
  if (was === String(v)) return "";
  at(650, () => dev.querySelectorAll(".aic7").forEach(host => {
    const old = host.querySelector(".old7"), size = old.offsetWidth;
    host.insertAdjacentHTML("beforeend", appIconTile(v, size, "new7"));
    const nu = host.lastElementChild; nu.style.position = old.style.position = "absolute"; nu.style.left = nu.style.top = old.style.left = old.style.top = "0";
    old.animate([{ transform: "none", opacity: 1 }, { transform: "scale(.55)", opacity: 0 }], { duration: 200 * scStretch, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" });
    nu.animate([{ transform: "scale(.55)", opacity: 0 }, { transform: "scale(.55)", opacity: 0, offset: .3 }, { transform: "scale(1.08)", opacity: 1, offset: .75 }, { transform: "none", opacity: 1 }], { duration: 520 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "backwards" });
  }));
  return "";
}
function appNameStory(box, v, other) {
  const d = defaults.morphe_custom_branding_name ?? 1, was = other != null && !sameVal(other, v) ? other : sameVal(v, d) ? 2 : d;
  const from = appNameOf(was).name, to = appNameOf(v);
  const dev = homeAppScreen(box, V("morphe_custom_branding_icon") || "ORIGINAL", from, 3);
  const label = dev.querySelector(".anm7");
  if (from === to.name && !to.custom) return "";
  at(650, () => {
    label.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "translateY(-3px)" }], { duration: 160 * scStretch, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" });
  });
  if (!to.custom) {
    at(820, () => { label.getAnimations().forEach(a => a.cancel()); label.textContent = to.name; label.animate([{ opacity: 0, transform: "translateY(3px)" }, { opacity: 1, transform: "none" }], { duration: 220 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)" }); });
    return "";
  }
  // Custom: the name is typed in, a letter at a time, behind a caret that blinks out once it is done
  at(820, () => { label.textContent = ""; label.getAnimations().forEach(a => a.cancel()); label.insertAdjacentHTML("beforeend", `<b class="anc7" style="display:inline-block;width:.6px;height:6px;margin-left:.4px;vertical-align:-1px;background:#fff"></b>`); });
  [...to.name].forEach((ch, i) => at(900 + i * 70 * scStretch, () => { const c = label.querySelector(".anc7"); if (c) c.insertAdjacentText("beforebegin", ch); }));
  at(900 + to.name.length * 70 * scStretch + 380, () => { const c = label.querySelector(".anc7"); if (c) c.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 160, fill: "forwards" }); });
  return "";
}
scen("look", "custom_branding_name", (box, v, other) => appNameStory(box, v, other));
scen("look", "custom_branding_icon", (box, v, other) => appIconStory(box, v, other));
// Notification icon (NotificationIconListPreference): the small white glyph of YouTube's notifications, in the status
// bar beside the clock and in the notification's header. Match app icon takes the glyph of the App icon's style (the
// Morphe icons have one; Original and YouTube's other icons keep YouTube's), Original is YouTube's play button,
// Morphe the mark, Morphe play the play mark, Custom the user's own glyph (drawn as Morphe's placeholder, the mark).
const NOTIF_GLYPH = {
  ORIGINAL: `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" fill-rule="evenodd" d="M6 5h12a5 5 0 0 1 5 5v4a5 5 0 0 1-5 5H6a5 5 0 0 1-5-5v-4a5 5 0 0 1 5-5zm3.6 3.6v6.8l6-3.4z"/></svg>`,
  MARK: `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M3.79688,2.5C1.63503,2.5,1,4.0832,1,5.0332L1,8.45313L1,19.0938C1.06358,20.4237,2.20771,21.5,3.54297,21.5C4.87823,21.5,6.02235,20.4237,6.08594,19.0938L6.08594,10.543C7.86628,12.5696,8.88439,16.053,12,16.1797C15.052,16.053,16.2609,12.633,17.9141,10.543C17.9141,10.543,20.7746,5.85656,23,5.47656C23,3.70323,22.3014,2.5,20.2031,2.5C18.0413,2.5,16.5145,5.66721,15.4336,7.06055C14.3527,8.45388,13.8439,9.97266,12,9.97266C10.1561,9.97266,9.58375,8.39055,8.56641,7.06055C7.48548,5.66721,5.95872,2.5,3.79688,2.5ZM22.7793,7.08008C21.6973,7.04724,18.2658,11.3755,17.9141,13.7109L17.9141,19.0938C17.9777,20.4237,19.1218,21.5,20.457,21.5C21.7923,21.5,22.9364,20.4237,23,19.0938L23,7.1875C22.9454,7.11823,22.871,7.08286,22.7793,7.08008Z"/></svg>`,
  PLAY: `<svg viewBox="0 0 512 512" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M334.855,174.926L76,422.681c0,25.61 29.561,41.617 53.209,28.812l100.722,-54.539 104.925,-59.924 83.012,-49.939c11.3,-6.798 18.132,-18.522 18.132,-31.112c0,-12.59 -6.833,-24.314 -18.132,-31.111zM176.972,86.326L129.209,60.463C110.522,50.463 86.723,58.242 78.71,76.968c-0.386,1.206 -0.766,2.414 -1.084,3.656c-0.825,2.552 -1.321,5.187 -1.476,7.85C76.101,88.854 76.043,89.231 76,89.612V422.344c1.482,19.077 13.522,33.208 34.674,33.607c32.374,0 67.217,-47.306 67.217,-66.864V97.312c0,-3.761 -0.337,-7.425 -0.92,-10.986zM436,255.978c0,-12.59 -6.833,-24.314 -18.132,-31.111l-83.013,-49.94C300.383,154.188 265.399,134.208 229.931,115.002L129.209,60.463C104.297,47.273 77.123,65.241 76,89.274l258.855,247.756 83.013,-49.94c11.299,-6.798 18.132,-18.522 18.132,-31.112z"/></svg>`,
};
// which glyph a Notification icon choice shows (Match app icon follows the App icon, as the picker resolves it)
function notifGlyphOf(val) {
  let v = String(val || "FOLLOW").toUpperCase();
  if (v === "FOLLOW") { const a = String(V("morphe_custom_branding_icon") || "ORIGINAL").toUpperCase(); v = a in MORPHE_ICON_BG ? a : "ORIGINAL"; }
  return v;
}
function notifGlyph(val, size) {
  const v = notifGlyphOf(val), box = `width:${size}px;height:${size}px;display:block;flex:none;color:#fff`;
  let src = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") src = String(MorpheApp.icon("notif", v) || ""); } catch { /* an older app */ }
  if (src.startsWith("data:image/")) return `<img class="ng7" data-glyph="${v}" src="${src}" alt="" style="${box}">`;
  return `<span class="ng7" data-glyph="${v}" style="${box}">${v === "ORIGINAL" ? NOTIF_GLYPH.ORIGINAL : /^PLAY/.test(v) ? NOTIF_GLYPH.PLAY : NOTIF_GLYPH.MARK}</span>`;
}
// A new video's notification comes in: its glyph pops up in the status bar beside the clock, then a swipe down from the
// top opens the shade, where the notification shows the same glyph in its header.
scen("look", "custom_branding_notification_icon", (box, v) => {
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <span class="sbn7" style="position:absolute;left:19px;top:3px;opacity:0;z-index:3">${notifGlyph(v, 5)}</span>
    <div class="sh7n" style="position:absolute;inset:0;z-index:4;background:rgba(20,22,30,.94);transform:translateY(-100%);padding:16px 5px 0;box-sizing:border-box">
      <div style="font-size:9px;color:#fff;font-weight:300;margin-bottom:6px">9:41</div>
      <div style="background:#2a2d36;border-radius:7px;padding:5px;display:grid;gap:3px;color:#e8e8e8">
        <div style="display:flex;gap:3px;align-items:center;font-size:4.6px;color:#bbb">${notifGlyph(v, 6)}<span>YouTube · now</span></div>
        <div style="display:flex;gap:4px;align-items:center"><span style="display:grid;gap:1px;flex:1;min-width:0"><b style="font-size:5.6px;font-weight:600">Fjord &amp; Timber uploaded</b><span style="font-size:5px;color:#bbb;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin</span></span><i style="width:22px;height:13px;border-radius:2px;background:${ART[4]};flex:none"></i></div>
      </div></div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => dev.querySelector(".sbn7").animate([{ opacity: 0, transform: "scale(.3)" }, { opacity: 1, transform: "scale(1.25)", offset: .6 }, { opacity: 1, transform: "none" }], { duration: 380 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  at(900, () => fingerTo(f, W * .5, 4));
  at(1150, () => fingerTo(f, W * .5, H * .45, 190 * scStretch));
  // (Max, Dec 2: the shade opens in half the time it took, 420 ms, with the finger pulling it)
  at(1150, () => dev.querySelector(".sh7n").animate([{ transform: "translateY(-100%)" }, { transform: "none" }], { duration: 210 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  at(1650, () => f.classList.remove("show"));
  return "";
});
// Ungroup notifications (UngroupNotificationsPatch flattens YouTube's inbox response): in YouTube's Notifications
// screen, a channel's uploads that YouTube puts together as one row ("uploaded 3 videos", the thumbnails stacked) come
// one row a video. The bell is tapped on the feed and the screen opens.
scen("look", "ungroup_notifications", (box, on) => {
  const vids = [[4, "Building a tiny cabin", "2 hours ago"], [5, "Stove install, part 1", "5 hours ago"], [6, "Cabin roof in the rain", "8 hours ago"]];
  const note = (av, text, when, thumb, d) => `<div class="nr7" style="display:flex;gap:4px;align-items:center;opacity:0;transform:translateY(4px);transition:opacity .22s ${d}ms,transform .3s var(--ease) ${d}ms"><i style="width:3px;height:3px;border-radius:50%;background:#3ea6ff;flex:none"></i><span style="width:9px;height:9px;border-radius:50%;background:${AV[av]};flex:none"></span><span style="display:grid;gap:1px;flex:1;min-width:0;font-size:5.6px;line-height:1.25"><span style="display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${text}</span><span style="font-size:4.8px;color:#aaa">${when}</span></span>${thumb}</div>`;
  const th = (a, x = 0) => `<i style="position:absolute;left:${x}px;top:${x}px;width:18px;height:10px;border-radius:2px;background:${ART[a]};box-shadow:0 0 0 .6px #0f0f0f"></i>`;
  const rows = on ? vids.map(([a, t, w], i) => note(0, `Fjord &amp; Timber uploaded: ${t}`, w, `<span style="position:relative;width:18px;height:10px;flex:none">${th(a)}</span>`, 120 + i * 70)).join("")
    : note(0, "Fjord &amp; Timber uploaded 3 videos: Building a tiny cabin and more", "2 hours ago", `<span style="position:relative;width:22px;height:14px;flex:none">${th(6, 4)}${th(5, 2)}${th(4, 0)}</span>`, 120);
  box.innerHTML = device("port", pageRows(top7() + big7(2, "Night train to Bodø") + big7(3, "Pocket Science: magnets"))
    + `<div class="ntf7" style="position:absolute;inset:0;z-index:3;opacity:0;transform:translateX(14px)">${pageRows(top7("Notifications", ["cast", "search"]) + `<b style="font-size:6px;color:#f1f1f1">Important</b>` + rows + note(1, "Pocket Science is live: Magnets at home", "Yesterday", `<span style="position:relative;width:18px;height:10px;flex:none">${th(3)}</span>`, on ? 360 : 200) + note(2, "Midnight Tapes premieres Friday", "2 days ago", `<span style="position:relative;width:18px;height:10px;flex:none">${th(7)}</span>`, on ? 430 : 270))}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth;
  const bell = dev.querySelector(".pg7 .ico:nth-of-type(2)") || dev.querySelector(".pg7 svg"), [bx, by] = midOf(dev, bell);
  at(150, () => fingerTo(f, bx, by + 3));
  at(450, () => tapF(f));
  at(620, () => {
    f.classList.remove("show");
    const n = dev.querySelector(".ntf7"); n.animate([{ opacity: 0, transform: "translateX(14px)" }, { opacity: 1, transform: "none" }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
    requestAnimationFrame(() => requestAnimationFrame(() => n.querySelectorAll(".nr7").forEach(r => { r.style.opacity = "1"; r.style.transform = "none"; })));
  });
  return "";
});
// Force animations (ForceAnimationsPatch): YouTube asks its server whether to play each kind of animation, and a
// phone the server turns them off for jumps between the player's states. Always on plays them, Always off skips
// them, Default leaves it to the server (which plays them on most phones). A video is opened from the feed (the
// thumbnail grows into the player), then the player is swiped down into the miniplayer.
scen("look", "force_animations", (box, v) => {
  const anim = String(v) !== "ALWAYS_OFF";
  box.innerHTML = device("port", pageRows(feed7(big7(2, "Night train to Bodø") + big7(4, "Building a tiny cabin")))
    + `<div class="wt7" style="position:absolute;inset:0;z-index:3;background:#0f0f0f;opacity:0;pointer-events:none">${pageRows(player7(2) + `<b style="font-size:7px;color:#f1f1f1">Night train to Bodø</b>` + row7(4, "Building a tiny cabin") + row7(5, "Stove install, part 1"))}</div>
    <div class="mp7" style="position:absolute;left:0;right:0;bottom:0;height:16px;z-index:4;background:#212121;display:flex;gap:4px;align-items:center;opacity:0"><i style="width:28px;height:16px;background:${ART[2]};flex:none"></i><span style="font-size:5.6px;color:#f1f1f1;flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Night train to Bodø</span>${ico7("pause", 7)}${ico7("close", 7)}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
  const th = dev.querySelector(".th7"), wt = dev.querySelector(".wt7"), mp = dev.querySelector(".mp7"), [tx, ty] = midOf(dev, th);
  const T = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  at(150, () => fingerTo(f, tx, ty));
  at(450, () => tapF(f));
  at(600, () => {
    f.classList.remove("show");
    if (!anim) { wt.style.opacity = "1"; return; } // the player is just there
    const r = th.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / dev.offsetWidth;
    const top = (r.top - d.top) / k - dev.clientTop, bottom = H - ((r.bottom - d.top) / k - dev.clientTop);
    wt.animate([{ opacity: 1, clipPath: `inset(${top}px 6px ${bottom}px 6px round 3px)` }, { opacity: 1, clipPath: "inset(0 0 0 0 round 0)" }], T(380));
  });
  at(1250, () => fingerTo(f, W * .5, 18));
  at(1450, () => fingerTo(f, W * .5, H * .8, 320 * scStretch));
  at(1500, () => {
    if (!anim) { wt.style.opacity = "0"; mp.style.opacity = "1"; return; } // and jumps to the miniplayer
    wt.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: `translateY(${H * .6}px) scale(.4)` }], T(360));
    mp.animate([{ opacity: 0, transform: "translateY(8px)" }, { opacity: 1, transform: "none" }], { ...T(260), delay: 180 * scStretch });
  });
  at(1850, () => f.classList.remove("show"));
  return "";
});
// Ghost mode's quick controls (GhostHistoryDialog.showQuickMenu), opened by holding its top bar toggle or player button
function ghostQuick7(state = "Off") {
  const card = (ic, t, sub) => `<div style="display:flex;gap:5px;align-items:center;padding:4px;border-radius:5px;background:#333">${ico7(ic, 10)}<div style="min-width:0"><b style="font-size:6.5px">${t}</b><div style="color:#aaa;font-size:5.5px">${sub}</div></div></div>`;
  return `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div><div class="dlg7" style="${DLG7_BOX};top:18%"><b style="font-size:7.5px">Ghost mode</b>${card("ghost", "Ghost mode active · " + state, "Tap to toggle Ghost mode")}${card("timer", "Timed Ghost mode", "Tap to choose duration")}<div style="display:flex;justify-content:space-between;color:#3ea6ff;font-size:6.5px"><span>All settings</span><span>Close</span></div></div>`;
}
// ---------- New in Morphe 2.5 (Max, Dec 3: stories for the New tab, each from Morphe's code)
// CommentsFilter: "communities_entrypoint.e", the card that leads to the channel's community, among the comments
hidePage("comments", "hide_comments_visit_the_community_section", "Comments under a video", player7(5) + top7("Comments", ["sort", "close"]) + cmt7(2, "Lovely build!")
  + tgt7(`<div style="display:flex;gap:4px;align-items:center;padding:3px 4px;border-radius:4px;background:#1b1b1b;font-size:6px;line-height:1.25">${ico7("chat", 8)}<div><b>Visit the community</b><div style="color:#aaa;font-size:5.5px">Fjord & Timber · 12K members</div></div></div>`) + cmt7(3, "The roof looks solid"));
// CommentsFilter: the live chat's Shop button is the header button with a bag icon (BAG, OUTLINE_BAG, SHOPPING_BAG; set
// GONE); the Emoji button sits in the input bar and collapses (width 0, INVISIBLE); the Thanks button sits beside it and
// is set GONE, so the input field widens into its room
{
  const head = shop => `<div style="display:flex;align-items:center;gap:5px;height:12px"><b style="font-size:7px;flex:1">Top chat</b>${shop ? tgt7(ico7("shop"), 1) : ""}${ico7("tune")}${ico7("close")}</div>`;
  const msgs = chat7([[1, "ola", "so pretty"], [2, "mia", "green!!"], [3, "ken", "😍"], [4, "ida", "what wood is that?"]]);
  const bar = (emoji, thanks) => `<div style="display:flex;gap:3px;align-items:center"><span style="width:9px;height:9px;border-radius:50%;background:${AV[6]};flex:none"></span><div style="flex:1;min-width:0;height:10px;border-radius:5px;background:#272727;font-size:5.5px;line-height:10px;padding:0 4px;color:#aaa">Chat…</div>${emoji ? tgt7(ico7("emoji", 8), 1) : ico7("emoji", 8)}${thanks ? tgt7(ico7("dollar", 8), 1) : ico7("dollar", 8)}</div>`;
  hidePage("comments", "hide_live_chat_shop_button", "Live chat", player7(5) + head(true) + msgs + bar(false, false));
  hidePage("comments", "hide_live_chat_emoji_button", "Live chat", player7(5) + head(false) + msgs + bar(true, false));
  hidePage("comments", "hide_live_chat_thanks_button", "Live chat", player7(5) + head(false) + msgs + bar(false, true));
}
// NavigationBarPatch.getToolbarCastButton: when YouTube picks the Companion button (the phone as a remote for a TV) it
// gets the Cast button instead, with the Companion button added next to it; hidden, only the Cast button stays
hidePage("nav", "hide_toolbar_companion_button", "The top bar", top7("YouTube", ["cast", "phone", "bell", "search"]).replace(ico7("phone"), tgt7(ico7("phone"), 1))
  + chips7(["All", "Music", "Live", "Gaming"]) + big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"));
// LayoutComponentsFilter.showTimeBarEntryPoint: the button next to the time shows the chapter, or "In this video" (it
// opens the transcript) for a video without chapters; this hides the "In this video" one
hidePage("seekbar", "hide_in_this_video_button", "A video without chapters", miniVideo(3) + miniSeek(30)
  + miniTime(`0:42 / 12:07 <span class="tgt7" style="display:inline-block;margin-left:3px;padding:1px 4px;border-radius:6px;background:rgba(0,0,0,.55)">In this video ›</span>`), { dev: "land", raw: true });
// LayoutComponentsFilter.hideAutoGeneratedChapters: YouTube's AUTO_CHAPTERS markers are never added, so the seekbar has
// no chapter breaks and the time no chapter title (DescriptionComponentsFilter also drops the auto-chapters carousel);
// chapters the creator wrote stay
hidePage("seekbar", "hide_auto_generated_chapters", "A video with auto-generated chapters", miniVideo(4)
  + miniSeek(30, [22, 48, 74]).replace(/<i style/g, '<i class="tgt7" style')
  + miniTime(`0:42 / 12:07 <span class="tgt7" style="display:inline-block;margin-left:3px">· The roof ›</span>`), { dev: "land", raw: true });

// Ghost mode's three buttons, each in the tab whose preview shows it (Max, Dec 3: own tab + buttons where they show).
// GhostPlayToolbarButton: a compact ghost toggle beside the top bar's icons, drawn at 72 % strength while Ghost mode is
// off (tap switches it, hold opens its quick menu); Morphe hides it on Shorts and while typing a search
scen("nav", "ghost_play_toolbar_button", (box, on) => {
  situation("Holding the top bar's ghost toggle");
  const top = on ? top7("YouTube", ["cast", "ghost", "bell", "search"]).replace(ico7("ghost"), `<span class="gb7 new7" style="display:grid;opacity:.72">${ico7("ghost")}</span>`) : top7("YouTube", ["cast", "bell", "search"]);
  box.innerHTML = device("port", pageRows(top + chips7(["All", "Music", "Live", "Gaming"]) + big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø")));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".gb7");
  // the same quick controls as the player's ghost button (GhostHistoryDialog.showQuickMenu, long-press buzz)
  at(200, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  at(500, () => f.classList.add("hold"));
  at(1200, () => { buzz(dev, true); f.classList.remove("hold", "show"); dev.insertAdjacentHTML("beforeend", ghostQuick7()); });
  return "";
});
// GhostPlayPatch.addFlyoutButton: "Play in Ghost mode" (morphe_ghost_play_flyout icon) added to the ⋮ menu of videos in
// feeds, search, history and related lists; it plays that one video in Ghost mode
hidePage("feed", "ghost_play_flyout_button", "A video's ⋮ menu in the feed", feed7(big7(3, "Building a tiny cabin", "", "height:18px"))
  + `<div style="background:#212121;border-radius:6px 6px 0 0;padding:3px 4px;display:grid;gap:0;margin:0 -6px -6px;font-size:7px">${item7("queue", "Play next in queue")}${tgt7(item7("ghost", "Play in Ghost mode"))}${item7("clock", "Save to Watch later")}${item7("plist", "Save to playlist")}${item7("share", "Share")}</div>`, { invert: true });

// ---------- Miscellaneous (Max, Dec 3, engine+ round 2: stories approved for settings the live preview can't show)
// The app opening from the home screen, as the other startup stories draw it: the finger taps YouTube in the dock and
// the app grows out of its icon. Returns the phone.
function openYouTube7(box, page) {
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <div class="app7" style="position:absolute;inset:0;opacity:0">${page}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), app = dev.querySelector(".app7"), ic = dev.querySelector(".ic7"), W = dev.clientWidth, H = dev.clientHeight;
  const [ix, iy] = midOf(dev, ic);
  app.style.clipPath = `circle(0 at ${ix}px ${iy}px)`;
  at(150, () => fingerTo(f, ix, iy));
  at(450, () => tapF(f));
  at(600, () => { f.classList.remove("show"); app.animate([{ opacity: 0, clipPath: `circle(0 at ${ix}px ${iy}px)` }, { opacity: 1, clipPath: `circle(${Math.hypot(W, H)}px at ${ix}px ${iy}px)` }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  return dev;
}
// Show in-app notification for patch updates (PatchesUpdateNoticePatch.showNoticeIfNeeded): once per start of the app
// Morphe reads the Morphe Patches changelog and, when a newer release has changes for YouTube that were not dismissed,
// shows its dialog (CustomDialog: title centred, the message, then Dismiss as the neutral button and Update, which
// opens Morphe Manager). The message is the new and the installed version, then the changes under ✨ New features,
// 🐛 Bug fixes and 🚀 Other changes. Stable releases only, or Stable and dev releases (a dev release newer than the
// last stable one). Off: YouTube opens and nothing is checked.
const PUN_VER = { STABLE: "v1.9.0", DEV: "v1.10.0-dev.3" }, PUN_NOW = "v1.8.2";
scen("misc", "patches_update_notice", (box, v) => {
  const ver = PUN_VER[String(v)];
  const dev = openYouTube7(box, pageRows(feed7(big7(2, "Night train to Bodø") + big7(4, "Building a tiny cabin"))) + nav7());
  if (!ver) return "";
  const li = t => `<div style="padding-left:5px;text-indent:-5px">• ${t}</div>`, head = t => `<b style="color:#fff;margin-top:2px">${t}</b>`;
  const btn = (t, ok) => `<span style="flex:1;text-align:center;padding:3px 0;border-radius:6px;background:${ok ? "#f1f1f1" : "#3f3f3f"};color:${ok ? "#0f0f0f" : "#fff"}">${t}</span>`;
  // the changelog is read after the app has opened, so the dialog comes a moment later
  at(1300, () => dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div>`
    + `<div class="dlg7 pun7" style="${DLG7_BOX};top:14%;border-radius:9px;padding:7px"><b style="font-size:7.5px;color:#fff;text-align:center">New patches available</b>`
    + `<div style="display:grid;gap:1px;line-height:1.3"><div>Morphe Patches <b style="color:#fff">${ver}</b> (current: ${PUN_NOW})</div>`
    + head("✨ New features") + li("Downloads: quick download menu") + li("Player: video delay button")
    + head("🐛 Bug fixes") + li("Shorts: autoplay") + `</div>`
    + `<div style="display:flex;gap:4px;font-size:6px;font-weight:600">${btn("Dismiss")}${btn("Update", true)}</div></div>`));
  return "";
});
// Change share links to youtu.be (SanitizeSharingLinksPatch.sanitize, LinkSanitizer.replaceWithShortenedURL): every link
// YouTube shares is rewritten to https://youtu.be/<video id>. A video's link already is one, so a Short's is shared: its
// link is youtube.com/shorts/<id> without the setting. Sanitize sharing links (on by default) has already taken off
// the ?si= tracking part; with it off that part stays, on both sides. Share on the Short, Copy link, and the copied link.
scen("misc", "replace_links_with_shortener", (box, on) => {
  // (a long link breaks only after "shorts/", so the video id stays whole on its line)
  const si = V("morphe_sanitize_sharing_links") === false ? "?si=Qk3" : "", link = (on ? "youtu.be/" : "youtube.com/shorts/<wbr>") + "cAb1n" + si;
  box.innerHTML = device("port", short7(4));
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), share = dev.querySelector(".pg7 > div:nth-child(2)").lastElementChild;
  const tile = (n, t, cls = "") => `<span class="${cls}" style="display:grid;justify-items:center;gap:2px;font-size:5.5px;white-space:nowrap"><i style="width:15px;height:15px;border-radius:50%;background:#3f3f3f;display:grid;place-items:center">${ico7(n, 8)}</i>${t}</span>`;
  at(300, () => fingerOn(dev, f, share));
  at(600, () => tapF(f));
  at(750, () => { f.classList.remove("show"); sheet7(dev, `<b>Share</b><div style="display:flex;justify-content:space-around">${tile("link", "Copy link", "cpl7")}${tile("chat", "Messages")}${tile("more", "More")}</div>`); });
  at(1400, () => fingerOn(dev, f, dev.querySelector(".cpl7 i")));
  at(1700, () => tapF(f));
  at(1850, () => {
    f.classList.remove("show"); dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove());
    dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:34%">Link copied<br><b style="font-weight:500;color:#9cd1ff">${link}</b></div>`); keepPillIn(dev.lastElementChild);
  });
  return "";
});

// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { homeScreen7, ghostQuick7 };
expose({ CH_TABS: () => CH_TABS, sbar7: () => sbar7, SNACK_LOOP: () => SNACK_LOOP, SNACK_N: () => SNACK_N,
  spoofStory: () => spoofStory, spoofLabel: () => spoofLabel, hsTile: () => hsTile, homeScreen7: () => homeScreen7,
  MORPHE_MARK: () => MORPHE_MARK, markN: () => markN, morpheMark: () => morpheMark, ytLogo: () => ytLogo,
  LOTTIE_EASE: () => LOTTIE_EASE, F60: () => F60, playMorpheMark: () => playMorpheMark, SPLASH_RIVE: () => SPLASH_RIVE,
  splashLen: () => splashLen, splashStory: () => splashStory, CAR_BEZEL: () => CAR_BEZEL, MON_BEZEL: () => MON_BEZEL,
  CAR_TITLES: () => CAR_TITLES, carNav: () => carNav, carPhoneUI: () => carPhoneUI, carAutoUI: () => carAutoUI,
  carOpen: () => carOpen, CAR_GLYPH: () => CAR_GLYPH, monOpen: () => monOpen, carAutoHide: () => carAutoHide,
  serCard: () => serCard, seriesRows7: () => seriesRows7, seriesRowsUnrecorded7: () => seriesRowsUnrecorded7,
  serMove: () => serMove, navL7: () => navL7, ambPage: () => ambPage, AMB_FILM: () => AMB_FILM, AMB_CUT: () => AMB_CUT,
  AMB_STEP: () => AMB_STEP, AMB_T0: () => AMB_T0, ambLit: () => ambLit, ambGrad: () => ambGrad, ambFilm: () => ambFilm,
  ambDim: () => ambDim, DEV_INNER: () => DEV_INNER, devInnerH: () => devInnerH, MORPHE_PLAY: () => MORPHE_PLAY,
  MORPHE_ICON_BG: () => MORPHE_ICON_BG, morpheIconArt: () => morpheIconArt, YT_PLAY: () => YT_PLAY,
  YT_ICON_ART: () => YT_ICON_ART, appIconTile: () => appIconTile, APP_TILE: () => APP_TILE,
  CUSTOM_NAME_SAMPLE: () => CUSTOM_NAME_SAMPLE, appNameOf: () => appNameOf, homeAppScreen: () => homeAppScreen,
  appIconStory: () => appIconStory, appNameStory: () => appNameStory, NOTIF_GLYPH: () => NOTIF_GLYPH,
  notifGlyphOf: () => notifGlyphOf, notifGlyph: () => notifGlyph, ghostQuick7: () => ghostQuick7,
  openYouTube7: () => openYouTube7, PUN_VER: () => PUN_VER, PUN_NOW: () => PUN_NOW },
  { spoofStory: v => (spoofStory = v), homeScreen7: v => (homeScreen7 = v), markN: v => (markN = v),
  morpheMark: v => (morpheMark = v), playMorpheMark: v => (playMorpheMark = v), splashStory: v => (splashStory = v),
  carOpen: v => (carOpen = v), monOpen: v => (monOpen = v), carAutoHide: v => (carAutoHide = v),
  serMove: v => (serMove = v), ambFilm: v => (ambFilm = v), morpheIconArt: v => (morpheIconArt = v),
  appIconTile: v => (appIconTile = v), appNameOf: v => (appNameOf = v), homeAppScreen: v => (homeAppScreen = v),
  appIconStory: v => (appIconStory = v), appNameStory: v => (appNameStory = v), notifGlyphOf: v => (notifGlyphOf = v),
  notifGlyph: v => (notifGlyph = v), ghostQuick7: v => (ghostQuick7 = v), openYouTube7: v => (openYouTube7 = v) });
