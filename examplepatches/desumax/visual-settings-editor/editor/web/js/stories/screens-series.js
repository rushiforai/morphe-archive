"use strict";
// Stories: Series Tracker.
import "./screens-car.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, I, V, slid, state } from "../core.js";
import { PARTS } from "../parts.js";
import { AMB_ART, AMB_GLOW } from "../scenes/ambient.js";
import {
  KEEP,
  SCN_HOLD,
  SCN_KNOWS,
  at,
  devScale,
  device,
  fingerTo,
  later,
  part7,
  rotate,
  scKey,
  scSide,
  scStretch,
  scen,
  situation,
  tapF,
} from "./kit.js";
import { VE } from "./version.js";
import { flash7 } from "./fullscreen.js";
import { LIVE_GLIDE_EASE, LIVE_GLIDE_MS, liveGlide, scLive } from "./section-order.js";
import { volSwipe } from "../demos/gestures.js";
import { cmt7, pageRows, sheet7, toast7 } from "../demos/more.js";
import {
  NAV7,
  NAV_ORDER,
  acts7,
  barNow,
  big7,
  chat7,
  chip7,
  chips7,
  feed7,
  fingerOn,
  flashX7,
  hidePage,
  ico7,
  item7,
  nav7,
  navBox7,
  next7,
  player7,
  row7,
  sb7,
  search7,
  shortUI7,
  shortsNav7,
  sv7,
  swipeShort7,
  tab7,
  tabName7,
  tgt7,
  top7,
  x7,
} from "./kit-more.js";
import { homeScreen7 } from "./screens.js";
import { watch7 } from "./playback.js";

// ---------- Series Tracker (SeriesTrackerPatch, youtube/series; its switches needed stories, read from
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
// (its buttons follow the navigation settings, kit-more.js barNow; one with a class is the story's own: it always stays)
const navL7 = tabs => part7(PARTS.app.navBar, `<div class="nvl7" ${navBox7(18, { names: true, n: tabs.length, css: "padding:0 2px;font-size:4px;color:#ddd;z-index:2" })}>${barNow(NAV_ORDER, tabs.map(([i, t, c]) => { const h = `<span class="${c || ""}" style="flex:1;min-width:0;display:grid;justify-items:center;gap:1px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;text-align:center">${ico7(tab7(i), 7)}<span style="max-width:100%;overflow:hidden;text-overflow:ellipsis">${tabName7(t)}</span></span>`; return c ? h : [i, h]; })).join("")}</div>`, true, true);
// Show Series in navigation bar (HistoryNavigation): a Series button, YouTube's playlists icon, sits before You and
// opens the Series page. Off, the bar is YouTube's own: a red X marks where the Series button would be, and nothing
// opens (Off opened the You page instead).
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
  const btn = n => part7(PARTS.player[n] || "", `<span style="display:grid;place-items:center;width:10px;height:10px">${ico7(n, 8)}</span>`);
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
// offers Episode 1 at 0:00 and no row has a progress bar, before and after (Off showed the progress
// recorded anyway, only later).
scen("look", "series_tracker_record_followed_progress", (box, on) => {
  box.innerHTML = device("port", `<div class="sr7" style="position:absolute;inset:0">${pageRows(on ? seriesRows7() : seriesRowsUnrecorded7())}</div>`
    + `<div class="wt7" style="position:absolute;inset:0">${pageRows(player7(3, `<div style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.3)"><i class="pp7" style="position:absolute;left:0;top:0;bottom:0;width:40%;background:#f03"></i></div><span class="tm7" style="position:absolute;left:3px;bottom:3px;font-size:5px;padding:0 2px;border-radius:2px;background:rgba(0,0,0,.6)">5:10 / 12:48</span>`) + `<b style="font-size:7px">Cabin build · Episode 4</b>` + next7(2, "Episode 5 · Roof beams") + next7(4, "Episode 6 · The stove"))}</div>`);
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
// Toolbar navigation tabs (ClassicSubscriptionsLayoutPatch.filterBrowseTabs, checked against Morphe's code).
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
  const navBtn = (n, t, cls = "") => `<span class="${cls}" style="display:grid;justify-items:center;gap:1px;font-size:4.5px;color:#ddd">${ico7(tab7(n), 8)}<span style="max-width:100%;overflow:hidden;text-overflow:ellipsis">${tabName7(t)}</span></span>`;
  const home = `<div class="fd7" style="display:grid;gap:5px;transition:opacity .25s">${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}</div>`;
  const subs = `<div class="fs7" style="position:absolute;left:6px;right:6px;top:34px;display:grid;gap:5px;opacity:0;transition:opacity .25s">${row7(2, "Fjord & Timber · new")}${row7(5, "Lo-fi beats · live")}${row7(1, "Rain on a roof")}</div>`;
  const tabs = tabsOn ? tab("Home", 1, "tbh7") + tab("Subscriptions", 0, "tbs7") + tab("Music") + tab("Live") + tab("More") : tab("Home", 1, "tbh7") + tab("Music") + tab("Live") + tab("More");
  box.innerHTML = device("port", pageRows(top7() + row(tabs) + home) + subs
    + nav7([["home", navBtn("home", "Home")], ["shorts", navBtn("shorts", "Shorts")], ["plus", ico7("plus", 9)], ...(tabsOn ? [] : [["subs", navBtn("subs", "Subscriptions", "nsub7")]]), ["you", navBtn("you", "You")]]));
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
hidePage("nav", "hide_toolbar_microphone_button", "The search bar", () => search7("", "").replace(part7(PARTS.toolbar.mic, ico7("mic")), tgt7(part7(PARTS.toolbar.mic, ico7("mic")), 1)) + `<div style="display:grid;gap:3px">${item7("clock", "cabin build")}${item7("clock", "lo-fi beats")}</div>`);
// A small watch page for the Ambient mode comparisons: the film's glow under the player (.amg7), or with
// enhanced: the whole page lit (.aml7). Same film and colours as the live preview (AMB_ART, AMB_GLOW).
const ambPage = (enh) => `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden">${enh ? `<div class="aml7" style="position:absolute;inset:-12px;background:${AMB_ART};background-size:100% 60%;background-repeat:no-repeat;filter:blur(6px) saturate(1.3);opacity:.8;transition:opacity .45s"></div>` : `<div class="amg7" style="position:absolute;left:-15%;right:-15%;top:30px;height:60px;background:${AMB_GLOW};filter:blur(5px);transition:opacity .45s"></div>`}<div class="apl7" style="position:relative;height:44px;background:${enh ? "transparent" : "#000"}"><div style="position:absolute;left:0;right:0;top:7px;bottom:7px;background:${AMB_ART}"></div></div><div class="acn7" style="position:relative;padding:5px 6px;display:grid;gap:4px;font-size:7px;color:#ddd"><b style="font-size:7px">Building a tiny cabin</b>${acts7(["Like", "Share", "Save"].map(t => [t.toLowerCase(), chip7(t)]))}${next7(2, "Up next · Night train")}${next7(4, "Up next · Lo-fi beats")}${next7(1, "Up next · Rain on a roof")}</div></div>`;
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
// the light comes back over 1.6 s (RESTORE_DURATION_MS). Off: the light stays as it is. (the
// story did not actually show scrolling; no sentences.)
SCN_HOLD.morphe_enhanced_ambient_mode_dim_while_scrolling = 3600;
scen("ambient", "enhanced_ambient_mode_dim_while_scrolling", (box, on) => {
  box.innerHTML = device("port", ambPage(true));
  const dev = box.querySelector(".dev"), lit = dev.querySelector(".aml7"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const pl = dev.querySelector(".apl7"), cn = dev.querySelector(".acn7"); pl.style.zIndex = 2; // the page scrolls under the player
  cn.insertAdjacentHTML("beforeend", next7(3, "Up next · Fjord drive") + next7(5, "Up next · Coffee jazz") + next7(0, "Up next · Cabin tour"));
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
// The sample film of the two stories below ("a good animation to change live with a sample video on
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
// One clear round a change (turning the wheel set off no scroll, and the up-and-down loop that carried
// on through a change was confusing): every new value starts the round over on both phones at once. The finger
// scrolls the page up straight away, the light dims, waits its time and comes back; the page then fades back to
// its top and the round plays again. No sentences.
SCN_HOLD.morphe_enhanced_ambient_mode_dim_duration = 9000;
const ambDim = { t0: 0, key: "" };
scen("ambient", "enhanced_ambient_mode_dim_duration", (box, v, other) => {
  box.innerHTML = device("port", ambPage(true));
  const dev = box.querySelector(".dev"), lit = dev.querySelector(".aml7"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  const pl = dev.querySelector(".apl7"), cn = dev.querySelector(".acn7"); pl.style.zIndex = 2; // the page scrolls under the player
  cn.insertAdjacentHTML("beforeend", next7(3, "Up next · Fjord drive") + next7(5, "Up next · Coffee jazz") + next7(0, "Up next · Cabin tour"));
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
// Ambient mode in fullscreen (check it against Morphe's code). AmbientModePatch.getFullScreenBackgroundColor:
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
// Auto captions visibility: a video with auto-generated captions starts muted, then the
// sound comes on. The caption line shows in the part of the story the choice allows: always, never, only
// with sound, or only while muted.
// Morphe (AutoCaptionsPatch): two moments turn captions on by themselves: a video previewing muted in the
// feed, and a video starting with sound on the watch page. Each option picks which of the two may show
// them (the old story played both on one video, as if unmuting were the trigger).
// "Always show" keeps YouTube's own (both); the CC button still works by hand in every case.
// Round 136 ("the last two buttons I don't think it's what they do"), read again from AutoCaptionsPatch:
//   disableAutoCaptions: the caption track YouTube selects by itself when a video loads is kept only by
//     BOTH_ENABLED and WITH_VOLUME_ONLY ("Show when unmuted");
//   disableMuteAutoCaptions: YouTube's "captions when the phone's volume is at zero" feature stays on only
//     for BOTH_ENABLED and WITHOUT_VOLUME_ONLY ("Show when muted").
// So the two moments are one video: it starts with the volume up, then the phone's volume goes to zero.
// Two readouts under the video keep both answers on screen, so every option ends different.
// Round 137 (hard to read): no small print. The two moments are two videos on one screen, each with a
// readout in the standard pill size (volume up / volume at zero) and its caption line drawn large or not at
// all; the second one lights up after the first, and both stay, so every option ends on its own picture.
SCN_HOLD.morphe_auto_captions_style = 2560; // 20% faster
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
  const input = (t, zone) => `<div style="display:flex;gap:3px;align-items:center"><div style="flex:1;min-width:0;height:10px;border-radius:5px;background:#272727;font-size:5.5px;line-height:10px;padding:0 4px;color:#aaa">${t}</div>${part7(zone.emoji, ico7("emoji", 7))}</div>`;
  const msgs = chat7([[1, "ola", "so pretty"], [2, "mia", "green!!"], [3, "ken", "😍"]]);
  hidePage("comments", k, sit, () => player7(5) + (isChat ? (/donators/.test(k) ? tgt7(html) + msgs : msgs + tgt7(html)) + input("Chat…", PARTS.liveChat)
    : top7("Comments", ["sort", "close"]) + tgt7(html) + (/none_yet/.test(k) ? input("Add a comment…", PARTS.comments) : cmt7(2, "Lovely build!"))));
}
// Comments section in Home feed (refine from Morphe's code). CommentsFilter.isFiltered: the comments
// group (video_metadata_carousel, _comments, teaser_carousel_with_controller) inside a path that starts with
// video_lockup_with_attachment.e, the feed's video card that carries an attachment. So it is the comments teaser
// attached to a video's own card (its count, a top comment, the pager of the teaser carousel), and only that part
// goes: the video above it stays and the next video moves up. No blue line (redrawn).
hidePage("comments", "hide_comments_section_in_home_feed", "", () => feed7(`<div style="display:grid;gap:3px">${big7(3, "Building a tiny cabin")}${tgt7(`<div class="hfc7" style="padding:3px 4px;border-radius:4px;background:#1b1b1b;display:grid;gap:2px"><div style="display:flex;gap:3px;align-items:baseline;font-size:6px"><b>Comments</b><span style="color:#aaa">1.2K</span></div><div style="display:flex;gap:3px;align-items:center;font-size:6px;color:#ddd"><span style="width:8px;height:8px;border-radius:50%;background:${AV[2]};flex:none"></span><span style="min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Lovely build! That stove…</span></div><div style="display:flex;gap:2px;justify-content:center">${[1, 0, 0].map(o => `<i style="width:3px;height:3px;border-radius:50%;background:${o ? "#f1f1f1" : "#555"}"></i>`).join("")}</div></div>`)}</div>` + big7(4, "Night train to Bodø")));
scen("comments", "hide_comments_preview_comment_cards", (box, on) => {
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>${part7(PARTS.watch.comments, `<div class="cb7${on ? " new7" : ""}" style="transition:all .3s;overflow:hidden;border-radius:5px;background:#272727;padding:${on ? "2px 6px" : "4px"};font-size:6px;${on ? "width:max-content" : ""}">${on ? `${ico7("comment", 7)} 341` : `<b>Comments 341</b>${part7(PARTS.watch.preview, cmt7(2, "Lovely build!"), false, true)}`}</div>`, false, true)}${next7(2, "Up next")}`));
  return on ? "A small comments button instead of the preview card" : "A large comments card with a preview (stock)";
});
scen("comments", "sanitize_comments_highlighted_search_links", (box, on) => {
  situation("A comment with a highlighted word");
  box.innerHTML = device("port", pageRows(top7("Comments", ["sort", "close"]) + cmt7(2, `Which <span class="hl7 chg7" data-part="" style="color:#3ea6ff;white-space:nowrap">${I("search", "ico", 'style="width:6px;height:6px;fill:#3ea6ff;display:inline-block;vertical-align:-1px;margin-right:1px"')}wood stove</span> is that?`) + cmt7(3, "Subscribed for part 2")));
  const dev = box.querySelector(".dev");
  at(700, () => { if (!on) return; const h = dev.querySelector(".hl7"); h.innerHTML = "wood stove"; h.style.color = "inherit"; });
  return on ? "Words in comments are plain text, not search links" : "YouTube turns some words into search links (stock)";
});
scen("shorts", "disable_shorts_resuming_on_startup", (box, on) => {
  box.innerHTML = device("port", `<div style="position:absolute;inset:0;display:grid;place-items:center;background:#000"><div style="width:24px;height:17px;border-radius:5px;background:#ff0033;display:grid;place-items:center">${ico7("play", 10)}</div></div>`);
  const dev = box.querySelector(".dev");
  at(700, () => { dev.innerHTML = on ? pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + nav7() : `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;right:4px;bottom:20px;display:grid;gap:4px">${sb7("like", 10)}${sb7("comment", 10)}${sb7("share", 10)}</div>` + nav7(); });
  return ""; // no lines: the phones show where the app opens
});
for (const [k, where, page] of [
  ["hide_shorts_channel", "A channel page", () => top7("Fjord & Timber", ["search", "more"]) + `<div style="display:flex;gap:6px;font-size:6px"><span>Videos</span><span>Live</span></div>`],
  ["hide_shorts_history", "History", () => top7("History", ["search", "more"])],
  ["hide_shorts_search", "Search results", () => search7("cabin", "")],
  ["hide_shorts_subscriptions", "Subscriptions", () => top7("Subscriptions", ["search"])]])
  hidePage("shorts", k, where, () => page() + row7(2, "Building a tiny cabin") + tgt7(`<div><div style="display:flex;gap:3px;align-items:center;font-size:6.5px">${ico7("shorts", 8, "#ff0033")}<b>Shorts</b></div><div style="display:flex;gap:3px;margin-top:2px">${[5, 6, 7].map(i => `<div style="width:18px;height:30px;border-radius:2px;background:${ART[i]}"></div>`).join("")}</div></div>`) + row7(4, "Night train to Bodø"));
// ShortsFilter.hideShortsNotification: a push notification that opens a Short never shows (phone's shade)
// Android's notification shade: each notification one compact card (app line, one-line title and text, its
// thumbnail), so both sit well above the half phone's fade (still too hidden in the App view)
hidePage("shorts", "hide_shorts_notifications", "", () => `<div style="position:absolute;inset:0;background:#1a1d24;padding:7px 5px;display:grid;gap:3px;grid-template-columns:minmax(0,1fr);align-content:start;font-size:6px"><div style="display:flex;justify-content:space-between;font-size:6px;color:#aaa"><span>9:41</span><span>Sun, Nov 29</span></div>${[["Fjord & Timber uploaded", "Night train to Bodø", 4, 0], ["New Short from Fjord & Timber", "Roof day!", 5, 1]].map(([t, x, i, sh]) => { const n = `<div style="display:flex;gap:4px;align-items:center;padding:3px 4px;border-radius:6px;background:#2a2e38"><span style="width:9px;height:9px;border-radius:50%;background:#ff0033;display:grid;place-items:center;flex:none">${ico7("play", 5)}</span><div style="flex:1;min-width:0;line-height:1.25"><div style="font-size:5px;color:#aaa">YouTube · now</div><b style="display:block">${t}</b><div style="color:#ccc;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${x}</div></div><div style="width:${sh ? 9 : 16}px;height:${sh ? 15 : 10}px;border-radius:2px;background:${ART[i]};flex:none"></div></div>`; return sh ? tgt7(n) : n; }).join("")}</div>`, { raw: true });
// ShortsFilter: the Shorts shelf inside a video's description panel (EngagementPanel.isDescription), not a Short's caption
hidePage("shorts", "hide_shorts_video_description", "", () => player7(3) + `<div style="display:grid;gap:3px;background:#1b1b1b;border-radius:4px;padding:4px;font-size:6px"><b style="font-size:6.5px">Description</b><div style="color:#ccc">Roof day! Part 4 of the cabin build.</div>` + tgt7(`<div><div style="display:flex;gap:3px;align-items:center">${ico7("shorts", 8, "#ff0033")}<b>Shorts</b></div><div style="display:flex;gap:3px;margin-top:2px">${[5, 6, 7].map(i => `<div style="width:16px;height:27px;border-radius:2px;background:${ART[i]};flex:none"></div>`).join("")}</div></div>`) + part7(PARTS.description.chapters, `<div style="color:#aaa">Chapters</div>`) + `</div>`);
hidePage("shorts", "hide_shorts_search_suggestions", "A Short", () => `<div style="position:absolute;inset:0;background:${ART[5]}"></div><div style="position:absolute;left:5px;right:22px;bottom:8px;display:grid;gap:3px;justify-items:start;font-size:6px"><div class="tgt7" style="padding:2px 5px;border-radius:7px;background:rgba(0,0,0,.6);display:flex;gap:3px;align-items:center">${ico7("search", 7)}Search “cabin roof”</div><div style="display:flex;gap:3px;align-items:center"><span style="width:9px;height:9px;border-radius:50%;background:${AV[5 % AV.length]}"></span><b>@tinykitchen</b></div><div>Tiny pancakes for a tiny breakfast</div></div>`, { raw: true }); // a suggested action: the pill above the channel (ShortsFilter), not a bar at the top
// ShortsAutoplayPatch: the setting decides only while the Short plays in a picture-in-picture window; at its end
// On plays the next Short, Off plays the same one again (repeat)
scen("shorts", "shorts_autoplay_background", (box, on) => {
  // ("incomplete and unclear"): a home screen with the Short in its picture-in-picture
  // window, big enough to read; each Short plays to its end twice. On, the next Short slides up in the window
  // with its own name; Off, the same Short starts again under a loop mark
  // the home screen ("poor, redesign it"): wallpaper, status bar, clock widget, app tiles with their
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
// (the Short left too fast, twice as slow now; the playing side shows the Short playing in a pill)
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
// Remember Shorts speed (RememberPlaybackSpeedPatch): a speed picked in the Shorts player carries to every following
// Short until the Shorts player closes, whatever this setting (shortsSelectedPlaybackSpeed). On also saves it as the
// Shorts default (userSelectedPlaybackSpeed, with the "Changed default playback speed to" snackbar when that message is on),
// so the Shorts player opened again later starts at it; Off opens it at the default again. The phone sets 1.5x, swipes
// (both keep it), leaves the Shorts for Home and opens a Short again.
SCN_HOLD.morphe_shorts_remember_playback_speed = 4800;
scen("shorts", "shorts_remember_playback_speed", (box, on) => {
  const sp = (t, cls = "") => `<div class="sp7 toastin ${cls}" style="top:8px">${t}</div>`;
  box.innerHTML = device("port", sv7(ART[5], 0, sp("1×", "chg7")) + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP);
  at(500, () => { fingerTo(f, W * .5, 13); tapF(f); });
  at(800, () => { dev.querySelector(".sp7").textContent = "1.5×"; });
  at(980, () => f.classList.remove("show"));
  at(1300, () => { if (on && V("morphe_remember_playback_speed_last_selected_toast") !== false) { toast7(dev, "Changed default playback speed to: 1.50x", "42%"); const t = dev.querySelector(".t7"); if (t) t.dataset.stay = ""; } }); // (over the video: moved off the words below, it landed on the "1.5×" pill)
  at(1900, () => fingerTo(f, W * .5, H * .7)); at(2050, () => dev.querySelectorAll(".t7").forEach(e => e.remove())); // (the snackbar goes before the swipe: the next Short's "1.5×" slid up through it)
  at(2100, () => { fingerTo(f, W * .5, H * .25, 400); swipeShort7(dev, ART[6], 400, sp("1.5×"), 1); });
  at(2600, () => f.classList.remove("show"));
  // out of the Shorts player (Home), then a Short again: the speed it opens at
  at(3000, () => { dev.innerHTML = pageRows(top7() + row7(3, "") + row7(4, "")) + nav7(); });
  at(3700, () => { dev.innerHTML = sv7(ART[2], 0, sp(on ? "1.5×" : "1×")) + shortsNav7(); flash7(dev.querySelector(".sp7")); });
  return "";
});
scen("shorts", "hide_shorts_live_streams", (box, on) => {
  box.innerHTML = device("port", sv7(ART[5], 0) + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  // the LIVE badge is part of the live Short: it slides in with it
  const live = `<span style="position:absolute;left:5px;top:8px;background:#cc0000;font-size:6px;padding:0 3px;border-radius:2px">LIVE</span>`;
  // Morphe 2.5.0-dev.8 (ShortsFilter.filterSequenceResponse; "Skip live Shorts" and "Hide live preview" became this
  // one setting) takes live streams out of the Shorts sequence: Off the swipe brings the live Short, On the next
  // regular Short, with nothing shown about it
  at(0, KEEP); at(800, () => fingerTo(f, W * .5, H * .7)); at(1000, () => { fingerTo(f, W * .5, H * .25, 400); swipeShort7(dev, on ? ART[6] : ART[0], 400, on ? "" : live, on ? 1 : 3); });
  at(1500, () => f.classList.remove("show"));
  return "";
});
// ---------- New in Morphe 2.5/2.6, batch 2e: Shorts (each from Morphe's code)
// Hide posts (ShortsFilter.filterSequenceResponse, CONTENT_TYPE_POST): a channel's post is a page of the Shorts
// sequence; Morphe takes it out of the server's answer, so the swipe brings the next Short instead. Off shows the
// post page: the channel line, the post's words and picture, its like and comment counts
const postPage7 = () => `<div style="position:absolute;inset:0;background:#0f0f0f;display:grid;align-content:center;padding:0 7px;gap:4px;font-size:6px">
  <div style="display:flex;gap:4px;align-items:center"><span style="width:11px;height:11px;border-radius:50%;background:${AV[2]};flex:none"></span><b>Fjord &amp; Timber</b><span style="color:#aaa">· 2 days ago</span></div>
  <div style="line-height:1.3">Roof is on! Which colour for the door?</div>
  <div style="height:58px;border-radius:4px;background:${ART[2]}"></div>
  <div style="display:flex;gap:7px;align-items:center;color:#ccc">${[["like", ico7("like", 7) + "<span>1.2K</span>" + part7(PARTS.post.dislike, ico7("dislike", 7))], ["comment", ico7("comment", 7) + "<span>86</span>"]].map(([n, h]) => part7(PARTS.post[n], `<span style="display:flex;gap:7px;align-items:center">${h}</span>`)).join("")}</div></div>`;
// The feed holds Short, post, Short, post, Short. Both phones swipe twice (New tab review: "in the Hide side that should
// happen also on the second screen scroll"): Show brings the post, then the next Short; Hide skips each post, so both
// swipes bring the next Short
SCN_HOLD.morphe_hide_shorts_posts = 3600;
scen("shorts", "hide_shorts_posts", (box, on) => {
  box.innerHTML = device("port", sv7(ART[5], 0) + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP); // the first Short stays a moment before the swipe
  const swipe = (t, page) => { at(t, () => fingerTo(f, W * .5, H * .7)); at(t + 200, () => { fingerTo(f, W * .5, H * .25, 400); page(); }); at(t + 700, () => f.classList.remove("show")); };
  swipe(800, () => on ? swipeShort7(dev, ART[6], 400, "", 1) : swipeShort7(dev, "#0f0f0f", 400, postPage7(), false));
  swipe(2000, () => swipeShort7(dev, on ? ART[2] : ART[6], 400, "", on ? 2 : 1));
  return "";
});
// Disable horizontal swiping (ShortsFilter.filterSequenceResponse, HORIZONTAL_SEQUENCE_PARAMS_PATH): YouTube can open a
// Short as the first page of a carousel of Shorts swiped sideways. Morphe removes the carousel's params, so it is a
// regular Short: Off a swipe to the left brings the next Short in from the right, On the Short stays
scen("shorts", "disable_shorts_horizontal_swiping", (box, on) => {
  box.innerHTML = device("port", `<div class="hz7" style="position:absolute;inset:0;background:${ART[5]}">${shortUI7(0)}</div><div class="hz7n" style="position:absolute;inset:0;background:${ART[6]};transform:translateX(100%)">${shortUI7(1)}</div>` + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP); at(800, () => fingerTo(f, W * .8, H * .5));
  at(1000, () => {
    fingerTo(f, W * .2, H * .5, 400);
    if (on) return;
    const d = Math.round(400 * scStretch), o = { duration: d, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" };
    dev.querySelector(".hz7").animate([{ transform: "none" }, { transform: "translateX(-100%)" }], o);
    dev.querySelector(".hz7n").animate([{ transform: "translateX(100%)" }, { transform: "none" }], o);
  });
  at(1500, () => f.classList.remove("show"));
  return "";
});
// Disable vertical swiping (ShortsFilter.allowVerticalSwiping, Morphe 2.6): the Shorts pager no longer drags or flings up
// and down, and pull to refresh is off too. Off a swipe up brings the next Short in from below; On the Short stays.
scen("shorts", "disable_shorts_vertical_swiping", (box, on) => {
  box.innerHTML = device("port", `<div class="vt7" style="position:absolute;inset:0;background:${ART[5]}">${shortUI7(0)}</div><div class="vt7n" style="position:absolute;inset:0;background:${ART[6]};transform:translateY(100%)">${shortUI7(1)}</div>` + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP); at(800, () => fingerTo(f, W * .5, H * .72));
  at(1000, () => {
    fingerTo(f, W * .5, H * .3, 400);
    if (on) return;
    const d = Math.round(400 * scStretch), o = { duration: d, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" };
    dev.querySelector(".vt7").animate([{ transform: "none" }, { transform: "translateY(-100%)" }], o);
    dev.querySelector(".vt7n").animate([{ transform: "translateY(100%)" }, { transform: "none" }], o);
  });
  at(1500, () => f.classList.remove("show"));
  return "";
});
// Enable scrolling in incognito (EnableShortsIncognitoScrollingPatch.overrideIncognito): YouTube flags Shorts requests
// made in incognito, and the server answers them with a "Recommendations are off" page, so the swipe after the first
// Short ends there. On, Morphe drops the flag (the request goes out signed out, with the incognito visitor id) and
// the next recommended Short comes. YouTube's incognito bar sits at the bottom of the screen
const INCOG7 = `<div style="position:absolute;left:0;right:0;bottom:16px;height:13px;background:#212121;display:flex;align-items:center;justify-content:center;font-size:5.5px;color:#ddd;z-index:3">You're incognito</div>`;
scen("shorts", "enable_shorts_incognito_scrolling", (box, on) => {
  box.innerHTML = device("port", sv7(ART[5], 0) + INCOG7 + shortsNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  dev.style.setProperty("--sb", "31px"); at(0, KEEP); // the first Short stays a moment before the swipe (KEEP holds the lead-in)
  const off7 = `<div style="position:absolute;inset:0 0 29px;display:grid;place-content:center;justify-items:center;gap:3px;padding:0 10px;text-align:center"><b style="font-size:7px">Recommendations are off</b></div>`;
  at(800, () => fingerTo(f, W * .5, H * .7)); at(1000, () => { fingerTo(f, W * .5, H * .25, 400); swipeShort7(dev, on ? ART[6] : "#0f0f0f", 400, on ? "" : off7, on ? 1 : false); });
  at(1500, () => f.classList.remove("show"));
  return "";
});
// Morphe (QuickActionsMarginPatch): the quick actions container under the fullscreen seekbar gets a top
// margin of this many dp (Math.round(dp * density) px; 0 leaves YouTube's own). The row stays at the bottom
// of the screen, so the space opens above it: the seekbar and time go up. True to scale: the drawn phone is
// a landscape phone 412 dp tall (Realme GT 8 Pro), so a dp is its height / 412 px (match the
// scale). The dp label sits on the row's line, right of the buttons, so it never crosses the seekbar.
// a phone's inner height, measured once per phone size: reading it from a phone just drawn laid the whole
// page out again at every value of a slider (the wheel lagged)
const DEV_INNER = {};
const devInnerH = dev => DEV_INNER[dev.style.height + "/" + dev.className] ??= dev.clientHeight;
scen("watch", "quick_actions_top_margin", (box, v) => {
  // no blue or white lines: the drawing and the dp labels say it
  const m = Number(v) || 0, live = scLive;
  const qa = ["like", "dislike", "comment", "save", "share", "plist"].map(n => part7(PARTS.quick[n], `<span style="flex:none;display:grid;place-items:center;width:15px;height:10px;border-radius:5px;background:rgba(255,255,255,.16)">${ico7(n, 6, "#fff")}</span>`)).join("");
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div><div style="position:absolute;inset:0;background:linear-gradient(transparent 45%,rgba(0,0,0,.55))"></div>
    <div class="up7" style="position:absolute;left:8px;right:8px;bottom:19px"><b style="display:block;font-size:5.5px;margin-bottom:2px">21:40 / 41:05</b><div style="height:2px;border-radius:1px;background:rgba(255,255,255,.35)"><div style="width:52%;height:100%;background:#f00;border-radius:1px"></div></div></div>
    <div class="gap7" style="position:absolute;right:4px;bottom:19px;width:2px;height:0;border:solid #ffd21f;border-width:1px 0;background:linear-gradient(#ffd21f,#ffd21f) center/1px 100% no-repeat;box-sizing:border-box;opacity:0"></div>
    ${part7(PARTS.quick.bar, `<div style="position:absolute;left:8px;right:8px;bottom:4px;height:10px;display:flex;gap:3px">${qa}</div>`, false, true)}`);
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
// Ignore swipes when locked (BaseGestureController): On drops the swipe while the player is locked, with no message,
// so nothing changes. Off: the swipe still changes the volume, the level climbing with the finger as it moves
// (Dec 11, Max: the volume "just pops in at the end, which is not how it works").
scen("fullscreen", "swipe_ignore_when_locked", (box, on) => {
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div><div class="toastin" style="top:6px">${ico7("lock", 9)} Locked</div><div class="vl7 badge7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;padding:.25em .7em;display:flex;gap:.3em;align-items:center;white-space:nowrap;opacity:0;transition:opacity .15s"></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), vl = dev.querySelector(".vl7"); const W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => fingerTo(f, W * .82, H * .7)); at(500, () => fingerTo(f, W * .82, H * .3, 500));
  if (!on) for (let i = 0; i <= 8; i++) at(520 + 480 * i / 8, () => { vl.style.opacity = 1; vl.innerHTML = `${ico7("vol", 11)} ${volSwipe(i / 8)[1]}`; });
  at(1100, () => f.classList.remove("show"));
  return "";
});
scen("fullscreen", "swipe_lowest_value_enable_auto_brightness", (box, on) => {
  situation("Swiping brightness all the way down");
  box.innerHTML = device("land", `<div class="br7" style="position:absolute;inset:0;background:${ART[3]};transition:filter .6s"></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => fingerTo(f, W * .18, H * .3)); at(500, () => { fingerTo(f, W * .18, H * .85, 700); dev.querySelector(".br7").style.filter = "brightness(.35)"; });
  at(1300, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">${ico7("bright", 8)} ${on ? "Auto" : "0%"}</div>`); if (on) dev.querySelector(".br7").style.filter = "brightness(.8)"; });
  return on ? "Below the lowest level, brightness switches to automatic" : "It stays at the lowest level (stock)";
});
// Save and restore brightness (SwipeControlsHostActivity.onPlayerTypeChanged): leaving fullscreen puts the screen back to
// the system brightness either way (restoreDefaultBrightness). On also saves the level swiped in fullscreen and puts it
// back the next time fullscreen opens (screen.save / screen.restore); Off opens fullscreen at the system brightness again.
// The phone dims the video in fullscreen, leaves it (bright on both phones) and opens fullscreen again.
SCN_HOLD.morphe_swipe_save_and_restore_brightness = 3800;
scen("fullscreen", "swipe_save_and_restore_brightness", (box, on) => {
  situation("Dimmed in fullscreen, then out and back in"); // no blue line
  const fs = dim => `<div class="br7" style="position:absolute;inset:0;background:${ART[3]};filter:brightness(${dim ? .45 : 1});transition:filter .4s"></div>`;
  box.innerHTML = device("land", fs(true));
  const dev = box.querySelector(".dev");
  at(0, KEEP);
  at(1000, () => { rotate(dev, "port"); dev.innerHTML = pageRows(player7(3) + next7(2, "") + next7(4, "")); });
  at(2400, () => { rotate(dev, "land"); dev.innerHTML = fs(on); });
  return "";
});
// Show light in (AmbientLightPolicy.allowsPlacement): Enhanced Ambient mode lights the watch page
// (WATCH_WHILE_MAXIMIZED), fullscreen (WATCH_WHILE_FULLSCREEN), or both. The phone shows the watch page, turns
// to fullscreen and back; the light is there only where the choice allows it. No sentences: the light says it.
const AMB_FS = op => `<div style="position:absolute;inset:0;background:#000"></div><div class="am7" style="position:absolute;inset:0;background:linear-gradient(180deg,#ff8a3d 0%,#e2456f 45%,#3b2a7a 100%);filter:blur(2px) saturate(1.3);opacity:${op};-webkit-mask-image:linear-gradient(90deg,rgba(0,0,0,.35),#000 10%,#000 90%,rgba(0,0,0,.35));transition:opacity .5s"></div><div class="fsv7" style="position:absolute;top:0;bottom:0;left:10%;right:10%;background:${AMB_ART}"></div>`;
SCN_HOLD.morphe_enhanced_ambient_mode_placement = 5200;
scen("ambient", "enhanced_ambient_mode_placement", (box, v) => {
  const watch = v !== "FULLSCREEN_ONLY", full = v !== "WATCH_PAGE_ONLY";
  box.innerHTML = device("port", ambPage(true));
  const dev = box.querySelector(".dev");
  if (!watch) dev.querySelector(".aml7").style.opacity = 0;
  at(1700, () => { rotate(dev, "land"); dev.innerHTML = AMB_FS(full ? ".8" : "0"); });
  at(3700, () => { rotate(dev, "port"); dev.innerHTML = ambPage(true); if (!watch) dev.querySelector(".aml7").style.opacity = 0; });
  return "";
});
// Battery saving (AmbientLightController.BatterySaving): the video is read every 66 ms (Off), 132 ms (Balanced)
// or 198 ms (Maximum), and each new light comes in over 1, 2 or 3 frames, so the light changes as smoothly but
// follows the video a little later. A sun moves across the film; the light under the player follows its place.
// The strip under the player marks each reading of the video (one tick a capture): it thins out 2x and 3x.
const AMB_SAVE = { OFF: [66, 1], BALANCED: [132, 2], MAXIMUM: [198, 3] };
SCN_HOLD.morphe_enhanced_ambient_mode_battery_saving = 6000;
scen("ambient", "enhanced_ambient_mode_battery_saving", (box, v) => {
  // (Dec 11, Max: "make the difference a bit more obvious": the sun crosses twice as fast, so each reading jumps
  // further, and the strip of readings is taller with thicker ticks)
  const [every, steps] = AMB_SAVE[v] || AMB_SAVE.OFF, SWEEP = 1500;
  box.innerHTML = device("port", `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden">
    <div class="bsl7" style="position:absolute;left:-20%;right:-20%;top:20px;height:110px;filter:blur(9px);opacity:.85"></div>
    <div style="position:relative;height:44px;overflow:hidden"><div class="bsv7" style="position:absolute;inset:7px 0;background:linear-gradient(180deg,#27325e,#b3657f 60%,#f3b27a)"><i class="bss7" style="position:absolute;top:30%;width:12px;height:12px;margin-left:-6px;border-radius:50%;background:#ffe27a;box-shadow:0 0 8px #ffd36b"></i></div></div>
    <div class="bst7" style="position:relative;height:10px;margin:3px 6px 0;overflow:hidden"></div>
    <div style="position:relative;padding:5px 6px;display:grid;gap:4px;font-size:7px;color:#ddd"><b style="font-size:7px">Sunset timelapse</b>${next7(3, "Up next · Fjord drive")}${next7(5, "Up next · Coffee jazz")}</div></div>`);
  const dev = box.querySelector(".dev"), sun = dev.querySelector(".bss7"), lit = dev.querySelector(".bsl7"), strip = dev.querySelector(".bst7");
  lit.dataset.film7 = sun.dataset.film7 = strip.dataset.film7 = "";
  const t0 = performance.now(), px = t => (Math.sin((t / SWEEP) * Math.PI * 2 - Math.PI / 2) + 1) / 2;
  let last = -1e9, from = 0, to = 0, n = 0, shownX = px(0), ticks = [];
  const draw = x => { lit.style.background = `radial-gradient(ellipse 35% 60% at ${(20 + x * 60).toFixed(1)}% 18%,#ffd36b 0%,#e2456f 45%,rgba(59,42,122,.6) 75%,transparent 100%)`; };
  const tick = () => {
    if (!lit.isConnected) return;
    const t = performance.now() - t0, x = px(t);
    sun.style.left = (8 + x * 84).toFixed(1) + "%";
    if (t - last >= every) { last = t; from = shownX; to = x; n = 0; ticks.push(t); } // a capture: the new light comes in over `steps` frames
    if (n < steps) { n += 1; shownX = from + (to - from) * n / steps; draw(shownX); }
    ticks = ticks.filter(s => t - s < 1500);
    strip.innerHTML = ticks.map(s => `<i style="position:absolute;top:0;bottom:0;width:2px;left:${(100 - (t - s) / 15).toFixed(1)}%;background:#ffd36b;opacity:${(1 - (t - s) / 1500).toFixed(2)}"></i>`).join("");
    requestAnimationFrame(tick);
  };
  tick();
  return "";
});
// Shorts ambient mode (ShortsAmbientColors): a Short that does not fill the screen (a wide video) has black bars
// above and below it, and the bar behind the navigation bar; with this on they fill with a glow of the colours of
// the top and of the bottom of the video, strongest next to it (ALPHA_NEAR) and weaker at the screen's edge
// (ALPHA_FAR), fading in over 400 ms (FADE_MS). Off: the bars stay black. No sentences.
scen("ambient", "shorts_ambient_mode", (box, on) => {
  const top = "#ff8a3d", bot = "#3b2a7a";
  box.innerHTML = device("port", `<div class="pg7" style="position:absolute;inset:0;background:#000">
    <div class="sag7" style="position:absolute;left:0;right:0;top:0;height:36%;background:linear-gradient(0deg,${top}d0,${top}90);opacity:0;transition:opacity .4s"></div>
    <div class="sag7" style="position:absolute;left:0;right:0;bottom:0;height:36%;background:linear-gradient(180deg,${bot}d0,${bot}90);opacity:0;transition:opacity .4s"></div>
    <div style="position:absolute;left:0;right:0;top:36%;bottom:36%;background:${AMB_ART}"></div>${shortUI7(2)}
    ${part7(PARTS.short.navBar, `<div ${navBox7(16, { short: true, css: "z-index:2" }).replace("background:#0f0f0f;", "")}>${barNow(NAV_ORDER, NAV7).join("")}</div>`, true)}</div>`);
  const dev = box.querySelector(".dev");
  at(700, () => { if (on) dev.querySelectorAll(".sag7").forEach(g => (g.style.opacity = 1)); });
  return "";
});
// Interface ambient colors (PageAmbientColors): the top of the home page glows with the main colour of the
// thumbnails near the top of the screen, and follows them when the page scrolls (taken again while scrolling
// and once more when it stops); the glow is the background of the whole page and the bar of chips goes
// transparent. Off: the plain dark page. The page scrolls one video down; the glow takes the next one's colour.
const IAC_COL = ["#e2456f", "#2f7fd0"];
SCN_HOLD.morphe_interface_ambient_colors = 4200;
scen("ambient", "interface_ambient_colors", (box, on) => {
  box.innerHTML = device("port", `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden">
    <div class="iag7" style="position:absolute;left:0;right:0;top:0;height:55%;background:linear-gradient(180deg,${IAC_COL[0]}b0,${IAC_COL[0]}40 45%,transparent);opacity:${on ? 1 : 0}"></div><div class="iag7 iag7b" style="position:absolute;left:0;right:0;top:0;height:55%;background:linear-gradient(180deg,${IAC_COL[1]}b0,${IAC_COL[1]}40 45%,transparent);opacity:0;transition:opacity 1s"></div>
    <div style="position:relative;padding:4px 6px 0">${top7("YouTube")}${chips7(["All", "Music", "Live", "Gaming"]).replace(/background:#272727/g, on ? "background:rgba(255,255,255,.14)" : "background:#272727")}</div>
    <div class="iaf7" style="position:relative;padding:4px 6px;display:grid;gap:6px;transition:transform .7s var(--ease),clip-path .7s var(--ease);clip-path:inset(0 0 0 0)">${big7(1, "Night drive mix")}${big7(2, "Ocean in 4K")}${big7(4, "City lights")}</div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP);
  at(900, () => fingerTo(f, W * .5, H * .8));
  at(1200, () => { f.classList.add("hold"); fingerTo(f, W * .5, H * .45, 700); const fd = dev.querySelector(".iaf7"); fd.style.transform = "translateY(-56px)"; fd.style.clipPath = "inset(56px 0 0 0)"; }); // the rows go out of sight under the chips
  at(2000, () => { f.classList.remove("hold", "show"); if (on) dev.querySelector(".iag7b").style.opacity = 1; }); // (the next colour fades in over the first: a gradient background does not transition, it was swapped in place)
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ambPage };
expose({
  AMB_CUT: () => AMB_CUT,
  AMB_FILM: () => AMB_FILM,
  AMB_FS: () => AMB_FS,
  AMB_SAVE: () => AMB_SAVE,
  AMB_STEP: () => AMB_STEP,
  AMB_T0: () => AMB_T0,
  DEV_INNER: () => DEV_INNER,
  IAC_COL: () => IAC_COL,
  INCOG7: () => INCOG7,
  ambDim: () => ambDim,
  ambFilm: () => ambFilm,
  ambGrad: () => ambGrad,
  ambLit: () => ambLit,
  ambPage: () => ambPage,
  devInnerH: () => devInnerH,
  navL7: () => navL7,
  postPage7: () => postPage7,
  serCard: () => serCard,
  serMove: () => serMove,
  seriesRows7: () => seriesRows7,
  seriesRowsUnrecorded7: () => seriesRowsUnrecorded7,
});
