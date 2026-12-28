"use strict";
// Stories: app look, navigation, ambient mode, captions, comments, Shorts and other screens.
import "./feed.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, V } from "../core.js";
import { SCN_HOLD, SCN_KNOWS, scen, part7, device, devScale, scStretch, situation, later, at, KEEP, fingerTo,
  tapF } from "./kit.js";
import { ytVersion, entriesFor } from "./version.js";
import { youColor, themeColor, themeInk } from "./misc.js";
import { pageRows, bar7, toast7, midOf } from "../demos/more.js";
import { ico7, topHalf7, top7, row7, big7, item7, chip7, tgt7, nav7, x7, check7, fingerOn, markGone, hidePage, feed7,
  player7, next7 } from "./kit-more.js";
import { youFilter, menuFocus, menuMarks, wholeHit } from "./feed.js";
import { watch7 } from "./playback.js";
import { sameVal } from "../list-controls.js";

// ---------- other screens
// Fullscreen ads: the ad that covers the whole screen as a video opens. Its red outline runs round the whole ad
// (it went round the two lines of text in its middle, "improve the red outline"), and the ad fades away
// over the page instead of folding up.
hidePage("ads", "hide_fullscreen_ads", "", () => player7(3) + next7(2, "Up next") + next7(4, "Up next") + `<div class="tgt7 fade7" style="position:absolute;inset:0;background:#fff;color:#111;z-index:4;display:grid;grid-template-rows:auto 1fr auto;padding:5px 6px 8px;font-size:6px"><div style="display:flex;justify-content:space-between;align-items:center"><b style="padding:1px 4px;border-radius:3px;background:#f2c200;color:#111;font-size:5.5px">Ad · 0:05</b>${ico7("close", 7, "#555")}</div><div style="display:grid;justify-items:center;align-content:center;gap:4px;text-align:center"><span style="width:26px;height:26px;border-radius:7px;background:linear-gradient(135deg,#5b8def,#9b6bf2);display:grid;place-items:center">${ico7("clock", 14, "#fff")}</span><b style="font-size:7.5px">Pocket Planner</b><span style="color:#666">Plan your week in a minute</span></div><span style="justify-self:stretch;text-align:center;padding:3px 0;border-radius:8px;background:#065fd4;color:#fff;font-weight:700">Install</span></div>`);
hidePage("channel", "hide_channel_tab", "A channel page", () => top7("Fjord & Timber", ["search", "more"]) + `<div style="height:18px;border-radius:2px;background:${ART[3]}"></div><div style="display:flex;gap:5px;font-size:5.5px;white-space:nowrap;border-bottom:1px solid #333;padding-bottom:2px"><span style="flex:none">Home</span><span style="flex:none">Videos</span>${tgt7("<span>Shorts</span>", 1)}${tgt7("<span>Store</span>", 1)}</div>` + row7(2, "Building a tiny cabin"), { hidden: "Channel tabs you filtered are removed" });
// Channel tab filter (LayoutComponentsFilter.hideChannelTab): a tab whose whole name is a line of the filter
// (any case) is left out of the channel's tab row; the last tab left always stays. The row scrolls sideways
// like YouTube's, turned so the pressed or switched name is in view; that tab alone is marked and leaves (Hide)
// or comes back (Show), the tabs the filter already takes out are gone from the start (pressing a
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
  situation("YouTube tests a new layout on you"); // no blue line
  box.innerHTML = device("port", pageRows(feed7(`<div class="ly7" style="display:grid;gap:5px;transition:opacity .3s">${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}</div>`)));
  const dev = box.querySelector(".dev"), ly = dev.querySelector(".ly7");
  // the server's message stays to be read before the outcome (it showed for 1/20 s, as a flash, because
  // the lead-in trim moved the outcome to the start: at(0, KEEP) keeps the wait)
  toast7(dev, "Server: try layout B", "50%");
  at(0, KEEP);
  at(1000, () => { dev.querySelector(".t7")?.remove(); if (on) { x7(dev, ly); later(() => { dev.querySelector(".x7")?.remove(); check7(dev, "Layout stays the same"); }, 600); } else { ly.style.opacity = 0; later(() => { ly.innerHTML = `<div style="display:grid;grid-template-columns:1fr 1fr;gap:3px">${[3, 4, 5, 6].map(i => `<div style="height:22px;border-radius:3px;background:${ART[i]}"></div>`).join("")}</div>`; ly.style.opacity = 1; }, 300); } });
  return on ? "Server-side layout experiments are ignored" : "YouTube can switch your layout at any time (stock)";
});
// A phone's status bar in the stories: the clock left, wifi and battery right, on black (YouTube's status bar over its
// pages). extra: more of its style (a story that moves it).
const sbar7 = (extra = "") => `<div class="sb7" style="position:absolute;left:0;right:0;top:0;height:8px;background:#000;color:#fff;font-size:5px;display:flex;justify-content:space-between;align-items:center;padding:0 5px;z-index:3;${extra}"><span>9:41</span><span style="display:flex;gap:2px;align-items:center">${ico7("wifi", 6)}<i style="width:8px;height:4px;border:1px solid #fff;border-radius:1px;box-sizing:border-box;background:linear-gradient(90deg,#fff 70%,transparent 70%)"></i></span></div>`;
// Fix status bar covering the top bars (HideStatusBarPatch, FIX_STATUS_BAR_LAYOUT, on by default; checked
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
    + `<div class="wp7" style="position:absolute;inset:0;background:#000;z-index:2;opacity:0;font-size:7px;color:#ddd"><div style="position:absolute;left:0;right:0;top:${gap}px;bottom:0;background:#0f0f0f"><div style="height:52px;background:${ART[3]}"></div><div style="display:grid;gap:4px;padding:5px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}${next7(2, "Up next")}</div></div></div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), pg = dev.querySelector(".pg7"), wp = dev.querySelector(".wp7");
  // the window is laid out: Off, it is drawn behind the status bar and the top bar slides up under it
  at(250, () => { if (!on) pg.animate([{ top: "8px" }, { top: "0px" }], { duration: 380 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  at(1000, () => fingerOn(dev, f, dev.querySelector(".th7")));
  at(1300, () => tapF(f));
  at(1420, () => { f.classList.remove("show"); wp.animate([{ opacity: 0, transform: "translateY(24px)" }, { opacity: 1, transform: "none" }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  return "";
});
// Hide status bar (HideStatusBarPatch: WindowInsetsController.hide(statusBars) with BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE):
// the status bar's clock and icons go away and the app stays where it is, under the empty band (nothing moves up: Max's
// phone, round 5); a swipe down from the top edge brings the status bar back over the app for a moment, then it hides
// again by itself. It was drawn as a part folding away, and the page moved up into its room.
scen("look", "hide_status_bar", (box, on) => {
  box.innerHTML = device("port", sbar7()
    + `<div class="pg7" style="position:absolute;left:0;right:0;top:8px;bottom:0;background:#0f0f0f;padding:3px 6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:7px;color:#ddd">${top7()}${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), sb = dev.querySelector(".sb7"), W = dev.clientWidth, H = dev.clientHeight;
  const info = [...sb.children], o = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  if (!on) return "";
  // the clock and icons go; the black band and the page stay
  at(850, () => info.forEach(e => e.animate([{ opacity: 1 }, { opacity: 0 }], o(260))));
  // a swipe down from the top edge shows the status bar for a moment (a transient bar, over the app)
  at(1550, () => fingerTo(f, W * .5, 3));
  at(1800, () => fingerTo(f, W * .5, H * .3, 190 * scStretch));
  at(1830, () => info.forEach(e => e.animate([{ opacity: 0, transform: "translateY(-6px)" }, { opacity: 1, transform: "none" }], o(220))));
  at(2150, () => f.classList.remove("show"));
  at(3150, () => info.forEach(e => e.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "translateY(-6px)" }], o(260))));
  return "";
});
SCN_HOLD.morphe_hide_status_bar = 3550;
// Keep player below display cutout (HideStatusBarPatch, morphe_hide_status_bar_avoid_cutout; round 16:
// "make animation"): a video plays in portrait on a phone with a camera punch hole, and the status bar is hidden
// (Hide status bar, which this one needs). The status bar slides away; Off, the video moves up into its room and the
// camera hole sits over the picture; On, the video stays below the cutout and an empty black bar is left at the top.
scen("look", "hide_status_bar_avoid_cutout", (box, on) => {
  const cut = 8; // the cutout's band: the status bar's height
  box.innerHTML = topHalf7(sbar7()
    + `<div class="wv7" style="position:absolute;left:0;right:0;top:${cut}px;bottom:0;background:#0f0f0f;font-size:7px;color:#ddd"><div class="vd7" style="height:52px;background:${ART[3]}"></div><div style="display:grid;gap:4px;padding:5px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}${next7(2, "Up next")}${next7(4, "Night train to Bodø")}</div></div>`
    + `<i class="cam7" style="position:absolute;left:50%;top:1.5px;width:5px;height:5px;margin-left:-2.5px;border-radius:50%;background:#000;box-shadow:0 0 0 .6px #2a2a2a;z-index:4"></i>`);
  const dev = box.querySelector(".dev"), q = s => dev.querySelector(s), o = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  // the status bar goes away (Hide status bar)
  at(900, () => q(".sb7").animate([{ opacity: 1 }, { opacity: 0 }], o(260)));
  // Off: the video takes the room, under the camera hole; On: it stays where it was, below the cutout
  at(1400, () => { if (!on) { const v = q(".wv7"); v.style.transition = `top ${380 * scStretch}ms cubic-bezier(.2,.8,.2,1)`; v.style.top = "0px"; } });
  return "";
});
SCN_HOLD.morphe_hide_status_bar_avoid_cutout = 3400;
// Hide status bar in tabletop mode (HideStatusBarPatch.TabletopStatusBar; no animation): a foldable is
// half folded while a video plays. YouTube's tabletop layout puts the video on the upper half and its controls on the
// lower half; On, the status bar goes away while that layout shows and the video takes its room (Hide status bar,
// which hides it everywhere, locks this one).
// The phone itself folds (the animation was not very good): the two halves have their own frame,
// the upper one stays upright and the lower one is laid down towards you, as on a table, so it reads as a foldable.
scen("look", "hide_status_bar_tabletop", (box, on) => {
  const hinge = 84; // the fold, across the middle of the screen
  const half = (cls, css, inner) => `<div class="${cls}" style="position:absolute;left:-3px;right:-3px;border:3px solid #555;background:#0f0f0f;overflow:hidden;${css}">${inner}</div>`;
  box.innerHTML = device("port", half("hu7", `top:-3px;height:${hinge + 3}px;border-bottom-width:1px;border-radius:14px 14px 2px 2px;background:#000`,
      sbar7()
      + `<div class="vd7" style="position:absolute;left:0;right:0;top:8px;height:52px;background:${ART[3]}"></div>`
      + `<div class="up7" style="position:absolute;left:5px;right:5px;top:64px;display:grid;gap:4px">${bar7(90)}${bar7(60, "#2a2a2a", 4)}</div>`)
    + half("lo7", `top:${hinge}px;bottom:-3px;border-top-width:1px;border-radius:2px 2px 14px 14px;transform-origin:50% 0`,
      `<div class="rw7" style="position:absolute;inset:4px 5px;display:grid;gap:5px;align-content:start;font-size:7px;color:#ddd">${next7(2, "Up next")}${next7(4, "Night train to Bodø")}${next7(5, "Rain on a tin roof")}</div>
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
  // a swipe down from the top edge shows it over the video for a moment, as everywhere (hideStatusBar is the same call:
  // BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE)
  if (on) {
    const f = q(".finger"), W = dev.clientWidth, bar = (from, to, ms) => q(".sb7").animate([{ opacity: from, transform: `translateY(${from ? 0 : -6}px)` }, { opacity: to, transform: `translateY(${to ? 0 : -6}px)` }], o(ms));
    at(2100, () => fingerTo(f, W * .5, 3));
    at(2400, () => fingerTo(f, W * .5, hinge * .6, 190 * scStretch));
    at(2430, () => { q(".sb7").style.background = "none"; bar(0, 1, 220); });
    at(2800, () => f.classList.remove("show"));
    at(3800, () => bar(1, 0, 260));
  }
  return "";
});
// Enable gradient loading screen (ThemePatch.gradientLoadingScreenEnabled turns on YouTube's own flag; no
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
// icon, floating well above the bottom, fading in and out. No lines: the phones tell it.
// Show messages in YouTube snackbar (NativeSnackbarPatch): On, YouTube's own snackbar (AddToToastAction) rests
// right on the navigation bar; Off, Android's toast with the app's icon. Copying the link three times in a
// row (loop it 3x, 10% faster). Each message comes in and goes with its own animation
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
hidePage("look", "override_youtube_music_buttons", "Tapping a YouTube Music link", () => feed7(big7(6, "Midnight Tapes · Neon Fjord")) + tgt7(`<div style="padding:3px;border-radius:4px;background:#1b1b1b;font-size:6px;display:flex;gap:3px;align-items:center">${ico7("music", 7, "#ff0033")}Opens your preferred music app</div>`), { invert: true, shown: "Music buttons open your preferred music app", hidden: "Music buttons open the stock YouTube Music (stock)" });
// Morphe's settings search (BaseSearchViewController): with the box empty it shows "Recent searches" and Clear history
hidePage("look", "settings_search_history", "", () => `<div style="display:flex;gap:4px;align-items:center">${ico7("back")}<div style="flex:1;min-width:0;height:11px;border-radius:6px;background:#272727;font-size:6.5px;line-height:11px;padding:0 5px;color:#888">Search settings</div></div>` + tgt7(`<div style="display:grid;gap:2px"><b style="font-size:6.5px;color:#aaa">Recent searches</b>${item7("clock", "speed")}${item7("clock", "captions")}<div style="font-size:6px;color:#3ea6ff">Clear history</div></div>`), { invert: true });
// Show Morphe setting icons: the icons beside the sections of Morphe's own settings screen (not YouTube's
// menus). Tap Morphe in YouTube's settings, the Morphe screen slides in with or without its icons.
scen("look", "show_menu_icons", (box, on) => {
  situation("Opening Morphe settings");
  const secs = [["dollar", "Ads"], ["home", "Feed"], ["layout", "General"], ["tv", "Player"], ["shorts", "Shorts"], ["timer", "SponsorBlock"], ["gesture", "Swipe controls"], ["speed", "Video"]];
  const row = ([i, t]) => `<div style="display:flex;gap:6px;align-items:center;height:11px;white-space:nowrap">${on ? ico7(i, 8) : ""}<span>${t}</span></div>`;
  box.innerHTML = device("port", pageRows(top7("Settings", ["search"]) + ["General", "Account", "Notifications", "Privacy"].map(t => `<div style="height:11px;display:flex;align-items:center">${t}</div>`).join("") + `<div class="mo7" style="height:11px;display:flex;align-items:center;gap:5px;font-weight:700">Morphe</div>`)
    + `<div class="ms7" data-part="" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-auto-rows:max-content;gap:5px;font-size:7px;color:#ddd;transform:translateX(100%);transition:transform .4s var(--ease)">${top7("Morphe", ["search"])}${secs.map(row).join("")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mo = dev.querySelector(".mo7");
  at(150, () => { const k = devScale(dev), d = dev.getBoundingClientRect(), r = mo.getBoundingClientRect(); fingerTo(f, (r.left - d.left) / k + 14, (r.top - d.top + r.height / 2) / k); });
  at(450, () => tapF(f));
  at(550, () => { dev.querySelector(".ms7").style.transform = "none"; f.classList.remove("show"); }); // the finger leaves, so the list reads clearly
  return on ? "Each Morphe settings section has its icon" : "Morphe settings sections are text only";
});
// The version YouTube is told (Spoof app version, and its target: the target had no story; its default is
// the one Morphe's patch sets, 20.13.41): the About line turns from the version YouTube really is (the preview's
// version) to the older one.
function spoofStory(box, ver) {
  box.innerHTML = device("port", pageRows(top7("Settings", ["search"]) + `<div style="display:grid;gap:3px;font-size:6.5px"><div>About</div><div style="color:#aaa">App version YouTube sees</div><b class="v7 chg7" style="font-size:8px;transition:opacity .25s">${ytVersion}</b></div>` + feed7(big7(3, ""))));
  const v = box.querySelector(".dev .v7");
  at(300, () => { if (!ver) return; v.style.opacity = 0; later(() => { v.textContent = ver; v.style.opacity = 1; }, 260); });
  // (no message pill naming what the version brings back, the version shown is the story)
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
// (the look must follow the theme settings as Morphe's code does; it used to show a made-up teal.)
// (Off and On did nothing: the words only changed colour where they stood. Then the You page was opened from the
// feed, but the tap on the You tab sat in the faded bottom of the phone, out of sight (Max, Dec 24: end on the
// Home page). Now the feed is written in the stock colour, and with the setting on, its words and icons then turn
// the other theme's colour.)
scen("look", "theme_color_change_foreground", (box, on) => {
  const dark = V("morphe_theme_color_dark") !== "APP_DEFAULT", bg = themeColor(dark), stock = dark ? "#f1f1f1" : "#0f0f0f";
  const near = (x, y) => [1, 3, 5].every(i => Math.abs(parseInt(x.substr(i, 2), 16) - parseInt(y.substr(i, 2), 16)) < 24);
  let ink = themeColor(!dark); if (near(ink, stock)) ink = dark ? "#fccff3" : youColor("MATERIAL_YOU_PRIMARY", true);
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + nav7());
  const dev = box.querySelector(".dev"), pg = dev.querySelector(".pg7"), nav = pg.nextElementSibling;
  const icons = [...dev.querySelectorAll("svg.ico")].filter(e => !e.closest(".finger")), ms = 400 * scStretch;
  const paint = c => { pg.style.color = c; icons.forEach(e => { e.style.fill = c; }); };
  dev.style.background = bg; pg.style.background = bg; nav.style.background = bg; paint(stock);
  if (on) at(700, () => { [pg, ...icons].forEach(e => { e.style.transition = `color ${ms}ms, fill ${ms}ms`; }); paint(ink); });
  return "";
});
// The phone's home screen, one drawing for every story that leaves YouTube or opens it (Background play
// said "Home screen" in grey on a plain box; the one drawn for Autoplay in background is used everywhere): wallpaper,
// status bar, clock widget, app tiles with their glyphs, a search bar and a dock whose last tile is YouTube (o.app:
// another tile there, class ic7, so a story can tap it; o.grid: other apps in place of the tiles).
// (part7 with no key: a launcher's icon is no part of YouTube's, whatever it looks like)
const hsTile = (n, c) => part7("", `<i style="width:12px;height:12px;border-radius:4px;background:${c};display:grid;place-items:center;box-shadow:0 1px 2px rgba(0,0,0,.35)">${ico7(n, 7)}</i>`);
function homeScreen7(o = {}) {
  const grid = [["phone7", "#34a853"], ["chat", "#1a73e8"], ["image", "#ea4335"], ["music", "#f29900"], ["clock", "#5f6368"], ["gear", "#80868b"], ["search", "#9334e6"], ["bookmark", "#00897b"]].map(([n, c]) => hsTile(n, c)).join("");
  const dock = [["phone7", "#34a853"], ["chat", "#1a73e8"], ["image", "#ea4335"]].map(([n, c]) => hsTile(n, c)).join("") + `<span class="ic7" style="display:grid">${o.app || hsTile("play", "#ff0033")}</span>`;
  return `<div style="position:absolute;inset:0;background:radial-gradient(circle at 20% 15%,#6d5bd0 0,transparent 45%),radial-gradient(circle at 85% 70%,#1f8a9e 0,transparent 50%),linear-gradient(170deg,#2a2f6b,#121628 70%)"></div>`
    + `<div style="position:absolute;left:6px;right:6px;top:3px;display:flex;justify-content:space-between;align-items:center;font-size:5px;color:#fff"><span>9:41</span><span style="display:flex;gap:2px;align-items:center">${ico7("wifi", 6)}<i style="width:8px;height:4px;border:1px solid #fff;border-radius:1px;box-sizing:border-box;background:linear-gradient(90deg,#fff 70%,transparent 70%)"></i></span></div>`
    + `<div style="position:absolute;left:8px;top:14px;color:#fff;line-height:1"><div style="font-size:19px;font-weight:300;letter-spacing:-.5px">9:41</div><div style="font-size:5.5px;opacity:.85;margin-top:2px">Mon, Nov 30 · 4°</div></div>`
    + (o.grid || `<div style="position:absolute;left:8px;right:8px;top:48px;display:grid;grid-template-columns:repeat(4,12px);justify-content:space-between;row-gap:8px">${grid}</div>`)
    + `<div style="position:absolute;left:8px;right:8px;bottom:30px;height:11px;border-radius:6px;background:rgba(255,255,255,.88);display:flex;align-items:center;gap:3px;padding:0 4px;box-sizing:border-box">${part7("", ico7("search", 6, "#5f6368"))}<i style="flex:1"></i>${ico7("mic", 6, "#5f6368")}</div>`
    + `<div style="position:absolute;left:5px;right:5px;bottom:6px;height:18px;border-radius:7px;background:rgba(255,255,255,.14);display:flex;justify-content:space-around;align-items:center">${dock}</div>`;
}
// Startup animation (it did nothing): opening the app from the home screen, as Morphe plays it.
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
function nextMarkN() { return ++markN; } // a new id for each drawn mark, also for the icons in screens-icons.js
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
// Both phones of a comparison open the app at the same moment (the two sides' timings did not match): the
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
    // Morphe Glow 2 (ThemePatch RIVE_GLOW_MORPHE_2: its own square Rive file, "made for the square view, and have no
    // backdrop", a 78 frame "Morphe" timeline): no glow behind the logo; a light runs round it as it comes in. It was drawn
    // the same as Morphe Glow 1, whose glow backdrop it does not have
    if (style === "RIVE_GLOW_MORPHE_2") {
      at(T0, () => {
        spl.innerHTML = `<div style="position:relative;display:grid;place-items:center"><i class="rg7" style="position:absolute;width:52px;height:52px;border-radius:50%;background:conic-gradient(from 0deg,transparent 0 62%,rgba(0,175,174,.9) 82%,rgba(120,190,255,1) 92%,transparent 100%);-webkit-mask:radial-gradient(circle,transparent 58%,#000 61%);mask:radial-gradient(circle,transparent 58%,#000 61%)"></i><div class="lg7" style="position:relative">${logo}</div></div>`;
        spl.querySelector(".rg7").animate([{ opacity: 0, transform: "rotate(-90deg)" }, { opacity: 1, transform: "rotate(90deg)", offset: .5 }, { opacity: 0, transform: "rotate(300deg)" }], { duration: ms, easing: "ease-in-out", fill: "both" });
        spl.querySelector(".lg7").animate([{ opacity: 0, transform: "scale(.6)" }, { opacity: 1, transform: "scale(1.06)", offset: .55 }, { opacity: 1, transform: "scale(1)" }], { duration: ms, easing: "cubic-bezier(.2,.8,.2,1)", fill: "both" });
        show(end);
      });
      return;
    }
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
// Continue watching on startup (PlaybackSessionPatch, Morphe 2.5.0-dev.8; a new setting, animate): the
// video you were watching and its queue are saved on the phone; when YouTube is opened again it comes back in the
// miniplayer where you left it, paused (patch_startSessionPaused). Off, YouTube starts as it would (below). The
// story opens YouTube from the home screen; the miniplayer is drawn as the picked Miniplayer type draws it (a strip
// over the navigation bar for the minimal bars, a small floating player otherwise).
scen("miniplayer", "miniplayer_restore_session", (box, on) => {
  const bar = /^MINIMAL_BAR/.test(String(V("morphe_miniplayer_type")));
  const mini = bar
    ? `<div class="rs7" style="position:absolute;left:4px;right:4px;bottom:20px;height:18px;border-radius:5px;background:#212121;display:flex;gap:4px;align-items:center;padding-right:4px;overflow:hidden;z-index:3;opacity:0"><div style="width:28px;height:18px;background:${ART[1]};flex:none"></div><span style="flex:1;min-width:0;font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Night train to Bodø</span><span class="pp7" style="display:grid">${ico7("play", 8)}</span>${ico7("close", 8)}<i class="pr7" style="position:absolute;left:0;bottom:0;height:1px;width:42%;background:#f03"></i></div>`
    : `<div class="rs7" style="position:absolute;right:6px;bottom:20px;width:44px;height:25px;border-radius:4px;background:${ART[1]};box-shadow:0 2px 6px #000;overflow:hidden;z-index:3;opacity:0"><span class="pp7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("play", 7)}</span><i class="pr7" style="position:absolute;left:0;bottom:0;height:1.5px;width:42%;background:#f03"></i></div>`;
  // Off, YouTube's own start is left alone (MiniplayerPatch.disableResumingStartupMiniPlayer returns Resuming miniplayer's
  // value): with Resuming miniplayer on, YouTube Premium's "Continue watching" card comes up on its own, as the
  // Miniplayer tab's preview draws it; with it off, the home feed alone. On, Morphe's saved session replaces it
  // (PlaybackSessionPatch.suppressNativeResume), whatever Resuming miniplayer is set to (Max, Dec 10: "the same
  // regardless of on/off in Resuming miniplayer, intended?")
  const native = !V("morphe_miniplayer_disable_resuming");
  const premium = `<div class="rs7" style="position:absolute;left:5px;right:5px;top:24px;border-radius:6px;background:#282828;padding:3px;display:flex;gap:3px;align-items:center;z-index:3;opacity:0;box-shadow:0 2px 6px #000"><div style="width:30px;height:17px;border-radius:3px;background:${ART[1]};flex:none"></div><div style="min-width:0;flex:1"><div style="font-size:4.5px;color:#aaa">Continue watching</div><div style="font-size:5.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin</div></div>${ico7("close", 6)}</div>`;
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <div class="app7" style="position:absolute;inset:0;opacity:0;clip-path:circle(0 at 80% 90%)">${pageRows(feed7(big7(2, "Building a tiny cabin") + row7(4, "Rain on a tin roof") + row7(5, "Why ice is slippery")))}${nav7()}${on ? mini : native ? premium : ""}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), app = dev.querySelector(".app7"), ic = dev.querySelector(".ic7"), W = dev.clientWidth, H = dev.clientHeight;
  const r = ic.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / (dev.offsetWidth || 1);
  const ix = (r.left - d.left + r.width / 2) / k - dev.clientLeft, iy = (r.top - d.top + r.height / 2) / k - dev.clientTop;
  app.style.clipPath = `circle(0 at ${ix}px ${iy}px)`;
  at(150, () => fingerTo(f, ix, iy));
  at(450, () => tapF(f));
  at(600, () => { f.classList.remove("show"); app.animate([{ opacity: 0, clipPath: `circle(0 at ${ix}px ${iy}px)` }, { opacity: 1, clipPath: `circle(${Math.hypot(W, H)}px at ${ix}px ${iy}px)` }], { duration: 320 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }); });
  // the saved video comes back in the miniplayer, paused where it was left
  at(1150, () => { const m = dev.querySelector(".rs7"); if (m) m.animate([{ opacity: 0, transform: "translateY(10px) scale(.92)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: getComputedStyle(document.documentElement).getPropertyValue("--spring").trim() || "ease-out", fill: "forwards" }); });
  // it waits paused ("paused or playing?"; Morphe: "opens it paused when YouTube starts"); a tap plays it on
  // from where it was left, the play sign turning to pause and the red line moving on
  if (on) {
    const m = dev.querySelector(".rs7"), pp = m.querySelector(".pp7"), pr = m.querySelector(".pr7");
    at(2300, () => { const [x, y] = midOf(dev, pp); fingerTo(f, x, y); });
    at(2650, () => tapF(f));
    at(2800, () => { f.classList.remove("show"); pp.innerHTML = ico7("pause", bar ? 8 : 7); pr.style.transition = `width ${2400 * scStretch}ms linear`; pr.style.width = "58%"; });
  }
  return "";
});
// (the glow styles new in Morphe 2.6 are drawn by splashStory: picking one said "Preview unsupported yet" and left the last
// comparison up, so pressing Glow on the second line looked like the first line's Disabled was picked)
SCN_KNOWS.morphe_splash_screen_style = new Set(SPLASH_RIVE);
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
hidePage("look", "series_tracker", "", () => top7("History", ["search", "more"]) + `<div style="display:flex;gap:3px">${chip7("All", true)}${tgt7(chip7("Series"), 1)}</div>` + tgt7(`<div style="display:flex;gap:4px;align-items:center;padding:3px;border-radius:3px;background:#1b1b1b"><div style="width:22px;height:13px;border-radius:2px;background:${ART[3]};flex:none"></div><div style="flex:1;min-width:0;font-size:6px">Cabin build · 3 of 12${bar7(25, "#ff0033", 2)}</div></div>`) + row7(2, "Night train to Bodø") + row7(4, "Lo-fi beats"), { invert: true });
// Picture-in-picture buttons (ChangePipActionsPatch, Morphe 2.6): YouTube's picture-in-picture window shows three buttons
// when tapped, Previous video, Play/pause and Next video; each of Left, Center and Right can take another action (Default
// keeps YouTube's). The window is tapped, the buttons come, the button this setting places is pressed and does its action.
const PIP_SLOT = { morphe_pip_action_left: 0, morphe_pip_action_center: 1, morphe_pip_action_right: 2 };
const PIP_DEF = ["PREVIOUS", "PLAY_PAUSE", "NEXT"];
const pipIco = a => ({ PREVIOUS: ico7("prev", 10), NEXT: ico7("next", 10), PLAY_PAUSE: ico7("pause", 11), REWIND: `<span style="position:relative;display:grid;place-items:center">${ico7("restart", 11)}<b style="position:absolute;font-size:3.5px">10</b></span>`,
  FAST_FORWARD: `<span style="position:relative;display:grid;place-items:center"><span style="display:grid;transform:scaleX(-1)">${ico7("restart", 11)}</span><b style="position:absolute;font-size:3.5px">10</b></span>`, BACKGROUND_PLAYBACK: ico7("music", 10) })[a] || "";
for (const k of Object.keys(PIP_SLOT)) scen("screens", k.replace("morphe_", ""), (box, v) => {
  const slot = PIP_SLOT[k], acts = PIP_DEF.map((d, i) => i === slot && v && v !== "DEFAULT" ? String(v) : d), act = acts[slot];
  box.innerHTML = device("port", `<div style="position:absolute;inset:0">${homeScreen7()}</div><div class="pw7" style="position:absolute;left:8%;right:8%;top:16%;aspect-ratio:16/9;border-radius:5px;overflow:hidden;box-shadow:0 4px 12px rgba(0,0,0,.7);z-index:2"><div class="pv7" style="position:absolute;inset:0;background:${ART[3]};transition:background .3s"></div><div class="pc7" style="position:absolute;inset:0;background:rgba(0,0,0,.45);display:flex;justify-content:space-evenly;align-items:center;opacity:0;transition:opacity .2s">${acts.map((a, i) => `<span class="pa7${i === slot ? " new7" : ""}" style="display:grid;place-items:center;width:16px;height:16px;border-radius:50%">${pipIco(a)}</span>`).join("")}</div><i class="pt7b" style="position:absolute;left:0;bottom:0;height:1.5px;width:40%;background:#f03;transition:width .3s"></i></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), w = dev.querySelector(".pw7"), b = dev.querySelectorAll(".pa7")[slot];
  at(400, () => { const [x, y] = midOf(dev, w); fingerTo(f, x, y - 8); }); at(700, () => tapF(f));
  at(800, () => { f.classList.remove("show"); dev.querySelector(".pc7").style.opacity = "1"; });
  at(1500, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); }); at(1850, () => tapF(f));
  at(1950, () => {
    f.classList.remove("show"); b.animate([{ background: "rgba(255,255,255,.35)" }, { background: "transparent" }], { duration: 400 });
    const pv = dev.querySelector(".pv7"), bar = dev.querySelector(".pt7b");
    if (act === "PREVIOUS" || act === "NEXT") { pv.style.background = ART[act === "NEXT" ? 4 : 1]; bar.style.width = "0%"; }
    else if (act === "REWIND" || act === "FAST_FORWARD") { bar.style.width = act === "REWIND" ? "30%" : "50%"; toast7(dev, act === "REWIND" ? "−10 s" : "+10 s", "50%"); }
    else if (act === "PLAY_PAUSE") b.innerHTML = ico7("play", 11);
    else if (act === "BACKGROUND_PLAYBACK") { w.style.transition = "opacity .3s, transform .3s"; w.style.opacity = "0"; w.style.transform = "scale(.8)"; toast7(dev, "Playing in the background", "50%"); }
  });
  return "";
});
SCN_HOLD.morphe_pip_action_left = SCN_HOLD.morphe_pip_action_center = SCN_HOLD.morphe_pip_action_right = 3400;
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { sbar7, hsTile, homeScreen7, MORPHE_MARK, nextMarkN };
expose({ CH_TABS: () => CH_TABS, sbar7: () => sbar7, SNACK_LOOP: () => SNACK_LOOP, SNACK_N: () => SNACK_N,
  spoofStory: () => spoofStory, spoofLabel: () => spoofLabel, hsTile: () => hsTile, homeScreen7: () => homeScreen7,
  MORPHE_MARK: () => MORPHE_MARK, markN: () => markN, nextMarkN: () => nextMarkN, morpheMark: () => morpheMark,
  ytLogo: () => ytLogo, LOTTIE_EASE: () => LOTTIE_EASE, F60: () => F60, playMorpheMark: () => playMorpheMark,
  SPLASH_RIVE: () => SPLASH_RIVE, splashLen: () => splashLen, splashStory: () => splashStory, PIP_SLOT: () => PIP_SLOT,
  PIP_DEF: () => PIP_DEF, pipIco: () => pipIco },
  { spoofStory: v => (spoofStory = v), homeScreen7: v => (homeScreen7 = v), markN: v => (markN = v),
  nextMarkN: v => (nextMarkN = v), morpheMark: v => (morpheMark = v), playMorpheMark: v => (playMorpheMark = v),
  splashStory: v => (splashStory = v) });
