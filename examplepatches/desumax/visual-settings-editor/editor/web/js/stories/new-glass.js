"use strict";
// Stories: the glass and player look settings of Morphe 2.7 to 2.9.
import "./new-shorts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, PREF, slid, V } from "../core.js";
import { PARTS } from "../parts.js";
import { glassPaint, glassAlpha, liquid, badgeTint, bendAs, liquidPaint, playerGlass, glassCss,
  glassRim } from "../scenes/nav.js";
import { SCN_HOLD, scen, part7, device, devScale, scStretch, scSide, at, KEEP, fingerTo } from "./kit.js";
import { pageRows } from "../demos/more.js";
import { ico7, topHalf7, NAV_ORDER, NAV7, barNow, top7, big7, chips7, nav7, fingerOn, feed7 } from "./kit-more.js";
import { sbar7 } from "./screens.js";
import { ambPage } from "./screens-series.js";
import { lcChat, lcPage } from "./playback.js";
import { GLASS_DP, glassFeed7, glassMenu7 } from "./playback-more.js";

// A glass written for a phone in dp (scenes/nav.js), at the size of a story's phone. (hairlines stay visible)
const small7 = css => css.replace(/([\d.]+)px/g, (m, n) => `${+n ? Math.max(.35, n * GLASS_DP).toFixed(2) : 0}px`);
const liquidOr = (on, rim = 1) => small7(on ? liquidPaint(rim, { blur: 0 }) : glassPaint(glassAlpha(), rim));

// ---------- Liquid glass, part by part (extension patches/liquidglass): the frosted glass of each part on the left, liquid
// glass in its place on the right. Its other settings (Tint, Glass opacity) are followed.
// the marked parts (.gl7) turn into the other glass one after another: both phones start with the frosted one
// (each glass is a layer of its own behind its icon from the start, so the icon stays on its pixel: turned as one piece, it
// was drawn from another one while it turned and jumped, Max, Dec 28: "icons shifting on colour")
const GLASS_CSS7 = ["background", "backdrop-filter", "-webkit-backdrop-filter", "box-shadow", "--bend"];
const back7 = (e, css) => { const b = document.createElement("i"); b.className = "gb7"; b.style.cssText = "position:absolute;inset:0;z-index:-1;border-radius:inherit;" + css; e.prepend(b); return b; };
const turnGlass7 = (box, css) => box.querySelectorAll(".gl7").forEach((e, i) => {
  const s = e.style, was = back7(e, GLASS_CSS7.map(p => s.getPropertyValue(p) && `${p}:${s.getPropertyValue(p)};`).join("")); GLASS_CSS7.forEach(p => s.removeProperty(p));
  s.isolation = "isolate"; if (!s.position) s.position = "relative";
  if (css) at(1000 + i * 90, () => { const o = { duration: 380 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)" }; back7(e, css).animate([{ scale: .6, opacity: 0 }, { scale: 1, opacity: 1 }], o); was.animate([{ opacity: 1 }, { opacity: 0 }], { ...o, fill: "forwards" }).onfinish = () => was.remove(); });
});
// Thumbnail badges (LiquidGlassBadges): the duration and Morphe's thumbnail buttons
const badgeGlass7 = on => {
  const tint = badgeTint().toFixed(3), seen = on => on ? "saturate(1.24) brightness(.85)" : "blur(2px) saturate(1.3) brightness(.9)";
  return `background:${on ? `linear-gradient(rgba(255,255,255,.2), transparent 40%) rgba(11,14,20,${tint})` : "linear-gradient(rgba(255,255,255,.08), transparent 50%) rgba(0,0,0,.3)"};-webkit-backdrop-filter:${seen(on)};backdrop-filter:${seen(on)};box-shadow:${on ? "inset 0 0 0 .4px rgba(255,255,255,.45),inset 0 .5px 0 rgba(255,255,255,.55)" : "inset 0 0 0 .35px rgba(255,255,255,.22)"};${on ? bendAs("badge", badgeTint(), .52) : ""}`;
};
scen("nav", "liquid_glass_badges", (box, on) => {
  const glass = badgeGlass7(false);
  const badges = t => `<span class="gl7" style="position:absolute;right:2px;bottom:2px;font-size:6.5px;font-weight:500;line-height:1;padding:2px 3px;border-radius:2.5px;${glass}">${t}</span>`
    + part7(PARTS.feed.watchLater, `<span class="gl7" style="position:absolute;right:2px;top:2px;width:11px;height:11px;border-radius:3.5px;display:grid;place-items:center;${glass}">${ico7("clock", 7)}</span>`);
  box.innerHTML = device("port", pageRows(feed7(big7(0, "Lake at dusk", badges("12:04")) + big7(7, "Meadow in June", badges("8:31")) + big7(3, "City lights", badges("24:10")))) + nav7());
  turnGlass7(box, on && badgeGlass7(true));
  return "";
});
// Glass thumbnail badges (GlassThumbnailBadgesPatch): the four badges its text names, on one thumbnail: the duration of the
// app, and the view count, like count and Watch later button of the patches, drawn whether or not those are on. Each grows,
// turns to glass while it is big and goes back (Dec 12: at its own size the change could hardly be seen); while it is big the
// plain one is black and the glass white frost, as at its real tint the glass is nearly as dark.
SCN_HOLD.morphe_feed_glass_badges = 3600;
scen("feed", "feed_glass_badges", (box, on) => {
  const spot = { likes: "left:3px;top:3px;transform-origin:0 0", later: "right:3px;top:3px;transform-origin:100% 0", views: "left:3px;bottom:3px;transform-origin:0 100%", time: "right:3px;bottom:3px;transform-origin:100% 100%" };
  const badge = (at, html, css) => part7("", `<span class="tgb7" data-b="${at}" style="position:absolute;${spot[at]};background:rgba(0,0,0,.72);border-radius:9px;font-size:6px;font-weight:500;line-height:1;color:#fff;display:flex;align-items:center;gap:1.5px;${css}">${html}</span>`);
  const four = (views, likes, time) => badge("likes", ico7("like", 6) + likes, "padding:2px 3.5px") + badge("later", ico7("clock", 7), "width:11px;height:11px;justify-content:center") + badge("views", views + " views", "padding:2.5px 3.5px") + badge("time", time, "padding:2.5px 3.5px");
  const wide = "aspect-ratio:16/9;margin:0 -6px;border-radius:0";
  box.innerHTML = device("port", pageRows(feed7(big7(0, "Lake at dusk", four("1.2M", "48K", "12:04"), wide) + big7(7, "Meadow in June", four("84K", "3.1K", "8:31"), wide))) + nav7());
  if (!on) return "";
  const glass = badgeGlass7(liquid("badges")), frost = "blur(1.5px) saturate(1.5) brightness(1.25)";
  box.querySelectorAll(".tgb7").forEach((e, i) => at([1, 2].includes(i % 4) ? 1600 : 700, () => { // (two at a time, the ones that never meet while big)
    e.style.zIndex = 3; e.style.cssText += glass + ";border-radius:3px";
    const flat = "blur(0) saturate(1) brightness(1)", big = { scale: e.dataset.b === "views" ? 1.45 : 1.75, borderRadius: "9px", backgroundColor: "#000", backdropFilter: flat, backgroundImage: "none" }, ice = { ...big, borderRadius: "3px", backgroundColor: "rgba(255,255,255,.36)", backdropFilter: frost };
    e.animate([{ ...big, scale: 1, backgroundColor: "rgba(0,0,0,.72)" }, { ...big, offset: .2 }, { ...big, offset: .4 }, { ...ice, offset: .55 }, { ...ice, offset: .78 }, {}], { duration: 1500 * scStretch, easing: "ease-in-out" });
  }));
  return "";
});

// Miniplayer (LiquidGlassCapsule over MinimalMiniplayerPatch's glass bar), above the glass navigation bar it needs: the
// feed is scrolled behind both, so the glass shows what it does to the picture under it
SCN_HOLD.morphe_liquid_glass_miniplayer = 3600;
scen("nav", "liquid_glass_miniplayer", (box, on) => {
  box.innerHTML = device("port", glassPage7(top7() + chips7(["All", "Music", "Live", "Gaming"]) + glassFeed7() + glassFeed7())
    + `<div style="position:absolute;left:4px;right:4px;bottom:17px;height:13px;border-radius:3.5px;box-sizing:border-box;display:flex;align-items:center;gap:3px;padding:0 3px 0 1.5px;${small7(on ? liquidPaint(1, { blur: 5 }) : glassPaint(glassAlpha()))}">
      <div style="width:17px;height:9.5px;border-radius:2px;background:${ART[4]};flex:none"></div><span style="flex:1;min-width:0;font-size:6px;white-space:nowrap;overflow:hidden">Fjord drive</span>${ico7("pause", 7)}${ico7("close", 7)}</div>` + glassNav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pg = dev.querySelector(".gpg7"), W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP);
  at(800, () => fingerTo(f, W * .6, H * .66));
  at(1100, () => { f.classList.add("hold"); fingerTo(f, W * .6, H * .28, 900); pg.style.transition = `transform ${900 * scStretch}ms var(--ease)`; pg.style.transform = "translateY(-80px)"; });
  at(2100, () => f.classList.remove("hold", "show"));
  return "";
});
const glassPage7 = rows => `<div class="gpg7" style="position:absolute;left:0;right:0;top:0">${pageRows(rows)}</div>`;
// the glass navigation bar as a story's phone has it, in the settings' own glass (glassShape, scenes/nav.js)
const glassNav7 = (tabs = NAV7, liq = liquid("navigation_bar")) => part7(PARTS.app.navBar, `<div class="gnv7" style="position:absolute;left:5px;right:5px;bottom:3px;height:12px;border-radius:${V("morphe_navigation_bar_glass_round") ? 6 : 3.6}px;box-sizing:border-box;display:flex;justify-content:space-around;align-items:center;${liquidOr(liq, glassRim())}">${barNow(NAV_ORDER, tabs).join("")}</div>`, true, true);

// Menus and popups (LiquidGlassMenus): the menus Glass menus draws, frosted and as liquid glass
SCN_HOLD.morphe_liquid_glass_menus = 3600;
scen("nav", "liquid_glass_menus", (box, on) => glassMenu7(box, true, {}, ["menu", "popup"], on));

// Hold and slide tabs (LiquidGlassTabLens): a hold on the glass navigation bar (110 ms) lifts a glass lens off the selected
// tab; it follows the finger, stretched while it moves, and letting go opens the tab under it. Without it the same hold and
// slide does nothing
SCN_HOLD.morphe_liquid_glass_hold_drag_tabs = 4400;
scen("nav", "liquid_glass_hold_drag_tabs", (box, on) => {
  const tab = (n, c) => `<span class="nt7 ${c}" style="display:grid;position:relative;z-index:2">${ico7(n, 8)}</span>`;
  const page = (cls, rows) => `<div class="pg ${cls}" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden;opacity:${cls === "p0" ? 1 : 0}">${pageRows(rows)}</div>`;
  box.innerHTML = device("port", page("p0", top7() + chips7(["All", "Music", "Live", "Gaming"]) + big7(0, "Lake at dusk") + big7(7, "Meadow in June") + big7(5, "Roof day!"))
    + page("p1", top7("Subscriptions") + chips7(["All", "Today", "Videos", "Live"]) + big7(3, "City lights") + big7(6, "Aurora timelapse") + big7(4, "Fjord drive"))
    + glassNav7([tab("home", "a"), "shorts", "plus", tab("subs", "b"), "you"], true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), bar = dev.querySelector(".gnv7"), a = bar && bar.querySelector(".a"), b = bar && bar.querySelector(".b");
  if (!a || !b) return "";
  const k = devScale(dev), B = bar.getBoundingClientRect(), mid = e => { const r = e.getBoundingClientRect(); return (r.left + r.width / 2 - B.left) / k; }, xa = mid(a), xb = mid(b), W = 20;
  bar.insertAdjacentHTML("afterbegin", `<i class="lens7" style="position:absolute;left:0;top:1px;bottom:1px;width:${W}px;border-radius:inherit;box-sizing:border-box;background:rgba(255,255,255,.17);transform:translateX(${xa - W / 2}px)"></i>`);
  const lens = bar.querySelector(".lens7"), put = (x, s = "") => `translateX(${x - W / 2}px) ${s}`, ms = n => n * scStretch;
  const lit = "inset 0 0 0 .5px rgba(255,255,255,.6),inset 0 .8px .6px rgba(255,255,255,.6),0 1px 3px rgba(0,0,0,.4)";
  at(0, KEEP);
  at(800, () => fingerOn(dev, f, a, .5, 1.1)); // (low on the tab, so the lens is seen over the hand)
  at(1100, () => { f.classList.add("hold"); if (on) lens.animate([{ transform: put(xa), boxShadow: "none" }, { transform: put(xa, "scale(1.12,1.22)"), boxShadow: lit }], { duration: ms(260), easing: "cubic-bezier(.3,1.5,.5,1)", fill: "forwards" }); });
  at(1500, () => {
    fingerOn(dev, f, b, .5, 1.1, 1000);
    if (on) lens.animate([{ transform: put(xa, "scale(1.12,1.22)"), boxShadow: lit }, { transform: put((xa + xb) / 2, "scale(1.42,1.12)"), boxShadow: lit, offset: .5 }, { transform: put(xb, "scale(1.12,1.22)"), boxShadow: lit }], { duration: ms(1000), easing: "ease-in-out", fill: "forwards" });
  });
  at(2700, () => {
    f.classList.remove("hold", "show"); if (!on) return;
    lens.animate([{ transform: put(xb, "scale(1.12,1.22)"), boxShadow: lit }, { transform: put(xb), boxShadow: "none" }], { duration: ms(320), easing: "cubic-bezier(.3,1.4,.5,1)", fill: "forwards" });
    const p = dev.querySelector(".p1"); p.style.transition = `opacity ${ms(250)}ms`; p.style.opacity = 1;
  });
  return "";
});

// The fullscreen player with its controls, large enough for their round backgrounds. css: the glass behind the buttons and
// the time ("" for none)
const playerLand7 = css => {
  const round = (inner, d, bare) => `<span${bare ? "" : ` class="gl7"`} style="width:${d}px;height:${d}px;border-radius:50%;display:grid;place-items:center;${bare ? "" : css}">${inner}</span>`;
  const bare = !!PREF.morphe_player_top_buttons_background && !V("morphe_player_top_buttons_background"), i = (n, s = 8) => ico7(n, s);
  const top = (key, n) => part7(key, round(i(n), 13, bare)), ctl = (n, d, s) => round(i(n, s), d);
  return `<div class="plv7" style="position:absolute;inset:0;background:${ART[0]};background-size:cover"><div style="position:absolute;inset:0;background:rgba(0,0,0,.22)"></div>
    <div style="position:absolute;left:5px;top:5px">${top(PARTS.player.down, "down")}</div>
    <div style="position:absolute;right:5px;top:5px;display:flex;gap:2px">${top(PARTS.player.cc, "cc")}${top(PARTS.player.cast, "cast")}${top(PARTS.player.gear, "gear")}</div>
    <div style="position:absolute;left:0;right:0;top:50%;transform:translateY(-50%);display:flex;justify-content:center;align-items:center;gap:14px">${part7(PARTS.player.prevNext, ctl("prev", 18, 11))}${ctl("pause", 25, 16)}${part7(PARTS.player.prevNext, ctl("next", 18, 11))}</div>
    <div style="position:absolute;left:6px;bottom:12px">${part7(PARTS.player.time, `<span class="gl7" style="display:block;font-size:7px;line-height:1;padding:3px 5px;border-radius:8px;${css}">3:12 / 18:42</span>`)}</div>
    <div style="position:absolute;right:5px;bottom:11px">${part7(PARTS.player.full, ctl("full", 13, 8))}</div>
    ${part7(PARTS.player.seekbar, `<div style="position:absolute;left:6px;right:6px;bottom:6px;height:2px;border-radius:1px;background:rgba(255,255,255,.35)"><i style="position:absolute;left:0;top:0;bottom:0;width:17%;background:#ff0033;border-radius:1px"></i></div>`)}</div>`;
};
// ---------- The parts of the player drawn as glass, each with a switch of its own under Glass player controls (On: frosted glass
// in place of the app's own dark background) and under Liquid glass (On: liquid glass in place of the frosted one).
// Each is a phone with that part on it, its glass (css) on the parts marked .gl7
const over7 = (i, inner) => `<div class="plv7" style="position:absolute;inset:0;background:${ART[i]};background-size:cover"><div style="position:absolute;inset:0;background:rgba(0,0,0,.18)"></div>${inner}</div>`;
const seekLine7 = (at, inner = "", bottom = 7) => part7(PARTS.player.seekbar, `<div style="position:absolute;left:8px;right:8px;bottom:${bottom}px;height:2px;border-radius:1px;background:rgba(255,255,255,.35)"><i style="position:absolute;left:0;top:0;bottom:0;width:${at}%;background:#ff0033;border-radius:1px"></i>${inner}</div>`, false, !!inner);
// the "most replayed" curve over the seekbar, in thousandths of its width and height
const HEAT7 = "M0 1V.72C.05 .7 .07 .45 .12 .47S.2 .78 .26 .76 .33 .5 .38 .3 .45 .02 .5 .04 .57 .5 .62 .62 .7 .8 .76 .66 .82 .4 .87 .46 .95 .74 1 .78V1Z";
const HEATLINE7 = HEAT7.replace("M0 1V", "M0 ").replace(/V1Z$/, ""); // (its top edge alone)
const GLASS_PARTS7 = {
  player_buttons: css => device("land", playerLand7(css)),
  miniplayer_buttons: css => {
    const b = (n, d, s) => `<span class="gl7" style="width:${d}px;height:${d}px;border-radius:50%;display:grid;place-items:center;${css}">${ico7(n, s)}</span>`;
    return device("port", pageRows(feed7(big7(0, "Lake at dusk") + big7(7, "Meadow in June") + big7(3, "City lights"))) + nav7()
      + `<div style="position:absolute;right:4px;bottom:20px;width:66px;height:38px;border-radius:5px;overflow:hidden;background:${ART[4]};background-size:cover;box-shadow:0 2px 8px rgba(0,0,0,.5)">${part7(PARTS.miniplayer.buttons, `<div style="position:absolute;left:3px;right:3px;top:3px;display:flex;justify-content:space-between">${b("full", 9, 6)}${b("close", 9, 6)}</div><div style="position:absolute;left:0;right:0;top:50%;translate:0 -50%;display:flex;justify-content:center;gap:5px;align-items:center">${b("prev", 11, 7)}${b("pause", 15, 10)}${b("next", 11, 7)}</div>`, false, true)}<i style="position:absolute;left:0;bottom:0;width:30%;height:1.2px;background:#ff0033"></i></div>`);
  },
  quick_actions: css => device("land", over7(0, seekLine7(52, "", 21)
    + part7(PARTS.quick.bar, `<div style="position:absolute;left:8px;right:8px;bottom:5px;display:flex;gap:3px">${["like", "dislike", "comment", "save", "share", "plist"].map(n => part7(PARTS.quick[n], `<span class="gl7" style="flex:none;display:grid;place-items:center;width:18px;height:11px;border-radius:5.5px;${css}">${ico7(n, 7, "#fff")}</span>`)).join("")}</div>`, false, true))),
  skip_buttons: css => device("land", over7(7, seekLine7(30, `<i style="position:absolute;left:29%;width:22%;top:0;bottom:0;background:#00d400"></i>`)
    + `<span class="gl7" style="position:absolute;right:8px;bottom:16px;display:flex;gap:3px;align-items:center;font-size:8px;font-weight:500;line-height:1;padding:4px 7px;border-radius:9px;${css}">${ico7("skip", 8)}Skip sponsor</span>`)),
  swipe_overlay: css => device("land", over7(3, `<span class="gl7" style="position:absolute;left:50%;top:8px;translate:-50% 0;display:flex;gap:4px;align-items:center;font-size:8px;font-weight:600;line-height:1;padding:4px 7px;border-radius:9px;${css}">${ico7("vol", 9)}<i style="width:46px;height:2.4px;border-radius:1.2px;background:linear-gradient(90deg,#fff 60%,rgba(255,255,255,.3) 0)"></i>60</span>`)),
};
// The heatmap: glass cut along the curve, so what is behind it is the picture drawn once more (the browser's own glass is a box).
// g: "" the app's white, else the glass (playerGlass); liquid bends the picture where frosted blurs it
function heatGlass7(g, lg) {
  if (!g) return `<div style="position:absolute;inset:0;background:rgba(255,255,255,.45)"></div>`;
  return `<div style="position:absolute;inset:0"><div class="hpc7" style="position:absolute;left:-8px;right:-8px;bottom:-9px;background:${ART[7]};background-size:cover;filter:brightness(.82) ${lg ? "saturate(1.24)" : "blur(3px)"};${lg ? "transform:scale(1.09);transform-origin:50% 88%" : ""}"></div><div style="position:absolute;inset:0;background:${g.bg}"></div>${lg ? `<svg viewBox="0 0 1 1" preserveAspectRatio="none" style="position:absolute;inset:0;width:100%;height:100%"><path d="${HEATLINE7}" fill="none" stroke="rgba(255,255,255,.75)" stroke-width="2.4" vector-effect="non-scaling-stroke"/></svg>` : ""}</div>`;
}
function heatStory7(box, from, to) {
  const id = "heat7" + (scSide ? scSide.i : 0);
  box.innerHTML = device("land", `<svg width="0" height="0" style="position:absolute"><clipPath id="${id}" clipPathUnits="objectBoundingBox"><path d="${HEAT7}"/></clipPath></svg>` + over7(7, seekLine7(50,
    `<div class="hea7" style="position:absolute;left:0;right:0;bottom:2px;height:22px;overflow:hidden;clip-path:url(#${id})">${from}${to || ""}</div><svg viewBox="0 0 1 1" preserveAspectRatio="none" style="position:absolute;left:0;bottom:2px;width:100%;height:22px;overflow:visible"><path d="${HEATLINE7}" fill="none" stroke="rgba(255,255,255,.5)" stroke-width=".8" vector-effect="non-scaling-stroke"/></svg><i style="position:absolute;left:50%;top:50%;width:7px;height:7px;translate:-50% -50%;border-radius:50%;background:#ff0033"></i>`)));
  const dev = box.querySelector(".dev"), [was, now] = box.querySelector(".hea7").children, ms = 420 * scStretch;
  box.querySelectorAll(".hpc7").forEach(e => { e.style.height = dev.clientHeight + "px"; });
  if (!now) return;
  now.style.opacity = 0;
  at(1000, () => { now.style.opacity = 1; was.style.opacity = 0; now.animate([{ opacity: 0 }, { opacity: 1 }], ms); was.animate([{ opacity: 1 }, { opacity: 0 }], ms); });
}
function partGlass7(box, part, css, to) { box.innerHTML = GLASS_PARTS7[part](css); turnGlass7(box, to); }
const partGlassOf7 = (part, lg) => playerGlass(`rgba(0,0,0,${slid("morphe_player_control_buttons_background_opacity") / 100})`, { part, on: true, lg });
for (const part of Object.keys(GLASS_PARTS7)) {
  // (the glass keeps its tint; with the round backgrounds off there is none: "" then)
  const css = lg => { const g = partGlassOf7(part, lg); return g ? small7(glassCss(g)) : ""; };
  // what the app draws itself: a flat, see-through dark (the quick actions' light)
  const plain = () => part === "quick_actions" ? "background:rgba(255,255,255,.16)" : `background:rgba(0,0,0,${part === "player_buttons" ? slid("morphe_player_control_buttons_background_opacity") / 100 : .6})`;
  scen("player", "glass_player_controls_" + part, (box, on) => { partGlass7(box, part, plain(), on && css(false)); return ""; });
  scen("nav", "liquid_glass_" + part, (box, on) => { partGlass7(box, part, css(false), on && css(true)); return ""; });
}
const heat7 = lg => heatGlass7(partGlassOf7("heatmap", lg), lg);
scen("player", "glass_player_controls_heatmap", (box, on) => { heatStory7(box, heatGlass7(), on && heat7(false)); return ""; });
scen("nav", "liquid_glass_heatmap", (box, on) => { heatStory7(box, heat7(false), on && heat7(true)); return ""; });

// Snackbar as liquid glass (LiquidGlassNavBar.drawSnackbar), over the frosted one of Glass snackbar
scen("nav", "liquid_glass_snackbar", (box, on) => {
  const r = V("morphe_custom_snackbar_theme") ? Number(V("morphe_custom_snackbar_corner_radius")) || 0 : 8;
  box.innerHTML = device("port", pageRows(feed7(big7(0, "Lake at dusk") + big7(7, "Meadow in June") + big7(3, "City lights"))) + nav7()
    + part7("morphe_hide_snackbar", `<div class="gl7" style="position:absolute;left:4px;right:4px;bottom:19px;z-index:3;box-sizing:border-box;padding:5px 6px;border-radius:${r * GLASS_DP}px;white-space:nowrap;font-size:6px;line-height:1.2;display:flex;${liquidOr(false)}"><span style="flex:1">Added to queue</span><b style="color:#3ea6ff;font-weight:500">View</b></div>`, false, true));
  turnGlass7(box, on && small7(liquidPaint(1, { blur: 5 }))); // (blurred as the miniplayer's: small text over the page's)
  return "";
});
// Restore old YouTube font (RestoreOldYouTubeFontPatch turns off YouTube's flags for its Marquee font: the headline and
// display text styles). The real letters of both fonts, as outlines of these two lines: YouTube Marquee as YouTube sets it
// (narrowest width, weight 600) and YouTube Sans before it. Neither font may be shipped, and Roboto squeezed to look like
// Marquee was not it (Dec 27, Max: "is the font shown real?"). [width in thousandths of the size, outline]: [new, old]
const FONT7 = {
  "Night train to Bodø": [[7880, "M189 -276Q189 -363 187 -394Q186 -425 177 -558L130 -543H239L181 -557L389 0Q389 0 389 0Q389 0 389 0H554Q554 0 554 0Q554 0 554 0V-728Q554 -728 554 -728Q554 -728 554 -728H429Q429 -728 429 -728Q429 -728 429 -728V-482Q430 -422 432 -359Q433 -295 439 -196L488 -210H378L436 -196L244 -728Q244 -728 244 -728Q244 -728 244 -728H64Q64 -728 64 -728Q64 -728 64 -728V0Q64 0 64 0Q64 0 64 0H189Q189 0 189 0Q189 0 189 0ZM677 -285V0Q677 0 677 0Q677 0 677 0H811Q811 0 811 0Q811 0 811 0V-541Q811 -541 811 -541Q811 -541 811 -541H677Q677 -541 677 -541Q677 -541 677 -541ZM744 -582Q783 -582 800 -601Q817 -620 817 -660Q817 -699 800 -718Q783 -737 744 -737Q706 -737 689 -718Q672 -699 672 -660Q672 -621 689 -602Q706 -582 744 -582ZM1362 42V-541Q1362 -541 1362 -541Q1362 -541 1362 -541H1239Q1239 -541 1239 -541Q1239 -541 1239 -541L1224 -480H1219Q1201 -508 1162 -529Q1123 -550 1074 -550Q995 -550 948 -491Q900 -432 900 -299V-249Q900 -117 947 -58Q993 2 1075 2Q1131 2 1167 -16Q1204 -35 1219 -64H1225Q1224 -40 1223 -12Q1223 17 1223 30V47Q1223 81 1203 101Q1184 122 1142 122Q1098 122 1078 107Q1059 93 1056 52Q1056 52 1056 52Q1056 52 1056 52L916 59Q916 59 916 59Q916 59 916 59Q920 140 976 184Q1032 228 1136 228Q1245 228 1304 184Q1362 139 1362 42ZM1039 -324Q1039 -382 1059 -412Q1079 -443 1133 -443Q1160 -443 1185 -428Q1209 -413 1224 -393V-150Q1211 -129 1184 -113Q1157 -97 1125 -97Q1078 -97 1059 -130Q1039 -163 1039 -225ZM1612 -460H1609Q1613 -492 1613 -531Q1613 -570 1613 -602V-755Q1613 -755 1613 -755Q1613 -755 1613 -755H1480Q1480 -755 1480 -755Q1480 -755 1480 -755V0Q1480 0 1480 0Q1480 0 1480 0H1613Q1613 0 1613 0Q1613 0 1613 0L1612 -372Q1625 -397 1648 -419Q1671 -440 1709 -440Q1743 -440 1757 -422Q1772 -404 1772 -366V0Q1772 0 1772 0Q1772 0 1772 0H1905Q1905 0 1905 0Q1905 0 1905 0V-396Q1905 -482 1868 -516Q1831 -550 1759 -550Q1702 -550 1667 -526Q1632 -501 1612 -460ZM2044 -541V-126Q2044 -54 2076 -23Q2108 8 2161 8Q2205 8 2235 1Q2264 -7 2285 -17Q2285 -17 2285 -17Q2285 -17 2285 -17L2266 -107Q2266 -107 2266 -107Q2266 -107 2266 -107Q2252 -103 2242 -100Q2232 -97 2215 -97Q2192 -97 2185 -110Q2177 -124 2177 -157V-434L2172 -541V-700Q2172 -700 2172 -700Q2172 -700 2172 -700H2060Q2060 -700 2060 -700Q2060 -700 2060 -700ZM2089 -434H2272Q2272 -434 2272 -434Q2272 -434 2272 -434V-541Q2272 -541 2272 -541Q2272 -541 2272 -541H1985Q1985 -541 1985 -541Q1985 -541 1985 -541V-434Q1985 -434 1985 -434Q1985 -434 1985 -434ZM2570 -541V-126Q2570 -54 2601 -23Q2633 8 2686 8Q2731 8 2760 1Q2789 -7 2811 -17Q2811 -17 2811 -17Q2811 -17 2811 -17L2791 -107Q2791 -107 2791 -107Q2791 -107 2791 -107Q2778 -103 2768 -100Q2758 -97 2740 -97Q2718 -97 2710 -110Q2702 -124 2702 -157V-434L2698 -541V-700Q2698 -700 2698 -700Q2698 -700 2698 -700H2586Q2586 -700 2586 -700Q2586 -700 2586 -700ZM2615 -434H2797Q2797 -434 2797 -434Q2797 -434 2797 -434V-541Q2797 -541 2797 -541Q2797 -541 2797 -541H2510Q2510 -541 2510 -541Q2510 -541 2510 -541V-434Q2510 -434 2510 -434Q2510 -434 2510 -434ZM3023 -352Q3032 -383 3050 -406Q3068 -429 3099 -429Q3113 -429 3128 -427Q3143 -426 3157 -420Q3157 -420 3157 -420Q3157 -420 3157 -420L3167 -542Q3167 -542 3167 -542Q3167 -542 3167 -542Q3160 -545 3146 -547Q3131 -550 3122 -550Q3078 -550 3054 -524Q3030 -498 3022 -445H3019L3012 -541Q3012 -541 3012 -541Q3012 -541 3012 -541H2890Q2890 -541 2890 -541Q2890 -541 2890 -541V0Q2890 0 2890 0Q2890 0 2890 0H3023Q3023 0 3023 0Q3023 0 3023 0ZM3546 -268V-346Q3317 -313 3257 -261Q3197 -210 3197 -129Q3197 -59 3237 -25Q3277 8 3336 8Q3394 8 3430 -12Q3467 -33 3486 -75L3504 0Q3504 0 3504 0Q3504 0 3504 0H3617Q3617 0 3617 0Q3617 0 3617 0V-362Q3617 -455 3573 -503Q3529 -550 3418 -550Q3319 -550 3267 -503Q3216 -456 3216 -362Q3216 -362 3216 -362Q3216 -362 3216 -362L3341 -353Q3341 -353 3341 -353Q3341 -353 3341 -353Q3339 -405 3357 -428Q3375 -450 3417 -450Q3457 -450 3471 -434Q3485 -418 3485 -376V-134Q3471 -115 3446 -102Q3422 -88 3394 -88Q3361 -88 3345 -105Q3330 -123 3330 -152Q3330 -190 3370 -219Q3409 -247 3546 -268ZM3731 -285V0Q3731 0 3731 0Q3731 0 3731 0H3865Q3865 0 3865 0Q3865 0 3865 0V-541Q3865 -541 3865 -541Q3865 -541 3865 -541H3731Q3731 -541 3731 -541Q3731 -541 3731 -541ZM3798 -582Q3837 -582 3854 -601Q3871 -620 3871 -660Q3871 -699 3854 -718Q3837 -737 3798 -737Q3760 -737 3743 -718Q3726 -699 3726 -660Q3726 -621 3743 -602Q3760 -582 3798 -582ZM4263 -550Q4207 -550 4168 -521Q4129 -492 4116 -460H4112L4105 -541Q4105 -541 4105 -541Q4105 -541 4105 -541H3983Q3983 -541 3983 -541Q3983 -541 3983 -541V0Q3983 0 3983 0Q3983 0 3983 0H4116Q4116 0 4116 0Q4116 0 4116 0V-364Q4127 -396 4151 -418Q4174 -440 4213 -440Q4246 -440 4261 -424Q4276 -407 4276 -369V0Q4276 0 4276 0Q4276 0 4276 0H4409Q4409 0 4409 0Q4409 0 4409 0V-404Q4409 -481 4372 -516Q4336 -550 4263 -550ZM4728 -541V-126Q4728 -54 4759 -23Q4791 8 4844 8Q4889 8 4918 1Q4947 -7 4969 -17Q4969 -17 4969 -17Q4969 -17 4969 -17L4949 -107Q4949 -107 4949 -107Q4949 -107 4949 -107Q4936 -103 4926 -100Q4916 -97 4898 -97Q4876 -97 4868 -110Q4860 -124 4860 -157V-434L4856 -541V-700Q4856 -700 4856 -700Q4856 -700 4856 -700H4744Q4744 -700 4744 -700Q4744 -700 4744 -700ZM4773 -434H4955Q4955 -434 4955 -434Q4955 -434 4955 -434V-541Q4955 -541 4955 -541Q4955 -541 4955 -541H4668Q4668 -541 4668 -541Q4668 -541 4668 -541V-434Q4668 -434 4668 -434Q4668 -434 4668 -434ZM5256 8Q5382 8 5438 -60Q5494 -129 5494 -248V-290Q5494 -415 5436 -483Q5379 -550 5256 -550Q5133 -550 5076 -483Q5019 -415 5019 -290V-248Q5019 -129 5075 -60Q5130 8 5256 8ZM5157 -329Q5157 -383 5178 -414Q5199 -445 5255 -445Q5314 -445 5335 -414Q5355 -383 5355 -329V-216Q5355 -159 5335 -128Q5314 -96 5256 -96Q5199 -96 5178 -128Q5157 -159 5157 -216ZM6234 -214Q6234 -290 6199 -331Q6163 -371 6101 -388Q6155 -406 6185 -445Q6215 -484 6215 -546Q6215 -631 6159 -680Q6102 -728 5972 -728H5767Q5767 -728 5767 -728Q5767 -728 5767 -728V0Q5767 0 5767 0Q5767 0 5767 0H5976Q6116 0 6175 -55Q6234 -110 6234 -214ZM5835 -323H5979Q6027 -323 6060 -303Q6092 -283 6092 -218Q6092 -165 6060 -138Q6028 -112 5964 -112H5904V-616H5964Q6020 -616 6047 -596Q6074 -576 6074 -525Q6074 -477 6048 -452Q6022 -427 5974 -427H5835ZM6532 8Q6658 8 6714 -60Q6770 -129 6770 -248V-290Q6770 -415 6712 -483Q6655 -550 6532 -550Q6409 -550 6352 -483Q6295 -415 6295 -290V-248Q6295 -129 6351 -60Q6406 8 6532 8ZM6433 -329Q6433 -383 6454 -414Q6475 -445 6531 -445Q6590 -445 6611 -414Q6631 -383 6631 -329V-216Q6631 -159 6611 -128Q6590 -96 6532 -96Q6475 -96 6454 -128Q6433 -159 6433 -216ZM6829 -248Q6829 -114 6879 -53Q6929 8 7005 8Q7057 8 7094 -12Q7132 -32 7153 -70H7157L7171 0Q7171 0 7171 0Q7171 0 7171 0H7286Q7286 0 7286 0Q7286 0 7286 0V-755Q7286 -755 7286 -755Q7286 -755 7286 -755H7153Q7153 -755 7153 -755Q7153 -755 7153 -755L7154 -577Q7154 -558 7155 -535Q7155 -512 7157 -477H7151Q7133 -507 7096 -529Q7059 -550 7010 -550Q6930 -550 6880 -490Q6829 -430 6829 -307ZM6968 -218V-319Q6968 -383 6989 -413Q7011 -443 7059 -443Q7095 -443 7118 -423Q7141 -403 7153 -377V-148Q7139 -128 7115 -111Q7091 -95 7055 -95Q7012 -95 6990 -129Q6968 -164 6968 -218ZM7612 8Q7738 8 7794 -60Q7850 -129 7850 -248V-290Q7850 -415 7792 -483Q7735 -550 7612 -550Q7489 -550 7432 -483Q7375 -415 7375 -290V-248Q7375 -129 7431 -60Q7486 8 7612 8ZM7513 -329Q7513 -383 7534 -414Q7555 -445 7611 -445Q7670 -445 7691 -414Q7711 -383 7711 -329V-216Q7711 -159 7691 -128Q7670 -96 7612 -96Q7555 -96 7534 -128Q7513 -159 7513 -216ZM7518 62 7767 -579Q7767 -579 7767 -579Q7767 -579 7767 -579L7705 -603Q7705 -603 7705 -603Q7705 -603 7705 -603L7457 37Q7457 37 7457 37Q7457 37 7457 37L7518 62Q7518 62 7518 62Q7518 62 7518 62Z"], [8166, "M88 -681H201L519 -167L505 -162V-681H619V0H508L187 -521L202 -526V0H88ZM779 0V-465H887V0ZM833 -555Q804 -555 786 -574Q767 -593 767 -622Q767 -651 786 -670Q805 -689 834 -689Q862 -689 881 -670Q900 -651 900 -623Q900 -594 882 -574Q863 -555 833 -555ZM1207 197Q1153 197 1112 184Q1070 171 1025 145L1061 57Q1096 78 1127 88Q1158 98 1197 98Q1268 98 1300 66Q1333 34 1333 -33V-104L1356 -106Q1343 -46 1300 -16Q1256 14 1189 14Q1129 14 1086 -14Q1042 -43 1018 -99Q995 -155 995 -235Q995 -355 1048 -417Q1101 -479 1197 -479Q1249 -479 1290 -453Q1331 -427 1359 -374H1325V-465H1433V-28Q1433 40 1410 90Q1386 141 1336 169Q1286 197 1207 197ZM1214 -78Q1267 -78 1296 -120Q1325 -161 1325 -236Q1325 -308 1296 -348Q1267 -387 1214 -387Q1161 -387 1132 -348Q1103 -308 1103 -237Q1103 -162 1132 -120Q1161 -78 1214 -78ZM1572 0V-681H1680V-370H1649Q1659 -408 1683 -432Q1707 -456 1740 -468Q1773 -480 1810 -480Q1856 -480 1890 -466Q1923 -451 1944 -424Q1966 -398 1976 -362Q1987 -327 1987 -285V0H1879V-262Q1879 -296 1872 -323Q1865 -350 1846 -366Q1827 -381 1790 -381Q1741 -381 1710 -352Q1680 -323 1680 -262V0ZM2322 7Q2273 7 2233 -4Q2193 -14 2164 -37Q2134 -60 2118 -96Q2101 -131 2101 -181V-598H2209V-465H2390L2360 -369H2209V-190Q2210 -158 2222 -137Q2235 -116 2262 -106Q2288 -95 2330 -95H2379V7ZM2921 7Q2872 7 2832 -4Q2792 -14 2762 -37Q2733 -60 2716 -96Q2700 -131 2700 -181V-598H2808V-465H2989L2959 -369H2808V-190Q2809 -158 2822 -137Q2834 -116 2860 -106Q2887 -95 2929 -95H2978V7ZM3063 0V-465H3161L3162 -332H3144Q3152 -377 3178 -408Q3203 -438 3239 -454Q3275 -470 3316 -470H3339V-367H3303Q3241 -367 3206 -325Q3172 -283 3172 -213V0ZM3679 0V-148L3671 -236Q3675 -292 3664 -326Q3652 -359 3627 -374Q3602 -390 3562 -390Q3531 -390 3500 -382Q3470 -374 3439 -358L3403 -432Q3427 -446 3456 -456Q3485 -467 3517 -474Q3549 -480 3582 -480Q3632 -480 3668 -465Q3705 -450 3729 -422Q3753 -395 3764 -357Q3776 -319 3776 -273V0ZM3558 14Q3505 14 3466 -6Q3428 -26 3408 -62Q3387 -98 3387 -147Q3387 -196 3410 -230Q3432 -263 3469 -280Q3506 -297 3550 -297Q3608 -297 3646 -275Q3684 -253 3704 -218Q3723 -182 3723 -142Q3723 -100 3702 -64Q3680 -29 3642 -8Q3605 14 3558 14ZM3581 -76Q3619 -76 3646 -93Q3674 -110 3674 -146Q3674 -170 3661 -185Q3648 -200 3627 -206Q3606 -213 3581 -213Q3538 -213 3516 -196Q3494 -180 3494 -146Q3494 -112 3516 -94Q3538 -76 3581 -76ZM3906 0V-465H4014V0ZM3960 -555Q3931 -555 3912 -574Q3894 -593 3894 -622Q3894 -651 3913 -670Q3932 -689 3961 -689Q3989 -689 4008 -670Q4027 -651 4027 -623Q4027 -594 4008 -574Q3990 -555 3960 -555ZM4152 0V-465H4251V-370L4229 -371Q4243 -427 4288 -454Q4333 -480 4388 -480Q4472 -480 4519 -428Q4566 -377 4566 -285V0H4458V-261Q4458 -294 4452 -322Q4445 -349 4426 -365Q4407 -381 4370 -381Q4322 -381 4291 -352Q4260 -322 4260 -261V0ZM5150 7Q5101 7 5061 -4Q5021 -14 4992 -37Q4962 -60 4946 -96Q4929 -131 4929 -181V-598H5037V-465H5218L5188 -369H5037V-190Q5038 -158 5050 -137Q5063 -116 5090 -106Q5116 -95 5158 -95H5207V7ZM5479 15Q5409 15 5360 -14Q5312 -44 5286 -100Q5260 -155 5260 -233Q5260 -350 5317 -415Q5374 -480 5479 -480Q5584 -480 5641 -415Q5698 -350 5698 -233Q5698 -115 5641 -50Q5584 15 5479 15ZM5479 -78Q5532 -78 5561 -118Q5590 -159 5590 -233Q5590 -305 5561 -346Q5532 -387 5479 -387Q5426 -387 5397 -346Q5368 -305 5368 -233Q5368 -159 5397 -118Q5426 -78 5479 -78ZM6069 0V-681H6303Q6377 -681 6428 -658Q6478 -636 6504 -594Q6530 -551 6530 -490Q6530 -450 6516 -418Q6501 -387 6471 -366Q6441 -345 6394 -335V-364Q6446 -355 6481 -332Q6516 -308 6534 -273Q6552 -238 6552 -194Q6552 -150 6538 -118Q6525 -85 6502 -62Q6478 -40 6447 -26Q6416 -12 6380 -6Q6345 0 6309 0ZM6186 -95H6306Q6347 -95 6376 -104Q6405 -114 6420 -136Q6435 -158 6435 -195Q6435 -251 6402 -274Q6368 -297 6312 -297H6186ZM6184 -391H6306Q6339 -391 6364 -401Q6388 -411 6401 -433Q6414 -455 6414 -488Q6414 -545 6384 -566Q6354 -586 6297 -586H6184ZM6856 15Q6786 15 6738 -14Q6689 -44 6663 -100Q6637 -155 6637 -233Q6637 -350 6694 -415Q6751 -480 6856 -480Q6961 -480 7018 -415Q7075 -350 7075 -233Q7075 -115 7018 -50Q6961 15 6856 15ZM6856 -78Q6909 -78 6938 -118Q6967 -159 6967 -233Q6967 -305 6938 -346Q6909 -387 6856 -387Q6803 -387 6774 -346Q6745 -305 6745 -233Q6745 -159 6774 -118Q6803 -78 6856 -78ZM7483 0V-95L7509 -238L7477 -375V-681H7585V0ZM7349 -479Q7406 -479 7448 -450Q7490 -422 7513 -367Q7536 -312 7536 -232Q7536 -155 7513 -100Q7490 -45 7448 -16Q7406 14 7348 14Q7256 14 7204 -50Q7151 -114 7151 -232Q7151 -350 7204 -414Q7256 -479 7349 -479ZM7368 -387Q7316 -387 7288 -347Q7259 -307 7259 -232Q7259 -161 7288 -120Q7316 -78 7368 -78Q7421 -78 7449 -119Q7477 -160 7477 -232Q7477 -307 7449 -347Q7421 -387 7368 -387ZM7799 59H7726L7775 -41L7787 -54L7972 -426L7977 -435L8016 -515H8089L8033 -401L8021 -392L7840 -25L7835 -15ZM7910 15Q7840 15 7792 -14Q7743 -44 7717 -100Q7691 -155 7691 -233Q7691 -350 7748 -415Q7805 -480 7910 -480Q8015 -480 8072 -415Q8129 -350 8129 -233Q8129 -115 8072 -50Q8015 15 7910 15ZM7910 -78Q7963 -78 7992 -118Q8021 -159 8021 -233Q8021 -305 7992 -346Q7963 -387 7910 -387Q7857 -387 7828 -346Q7799 -305 7799 -233Q7799 -159 7828 -118Q7857 -78 7910 -78Z"]],
  "Comments": [[4499, "M178 -281 178 -436Q178 -540 207 -580Q235 -620 290 -620Q345 -620 367 -583Q388 -547 387 -446Q387 -446 387 -446Q387 -446 387 -446L532 -452Q532 -452 532 -452Q532 -452 532 -452Q535 -608 473 -672Q411 -736 288 -736Q167 -736 101 -663Q36 -589 36 -417V-308Q36 -139 105 -65Q173 8 288 8Q406 8 470 -55Q535 -119 532 -266Q532 -266 532 -266Q532 -266 532 -266L389 -272Q389 -272 389 -272Q389 -272 389 -272Q389 -172 364 -140Q339 -108 292 -108Q243 -108 211 -144Q179 -179 178 -281ZM829 8Q956 8 1011 -60Q1067 -129 1067 -248V-290Q1067 -415 1010 -483Q953 -550 829 -550Q707 -550 650 -483Q592 -415 592 -290V-248Q592 -129 648 -60Q704 8 829 8ZM731 -329Q731 -383 752 -414Q772 -445 829 -445Q887 -445 908 -414Q929 -383 929 -329V-216Q929 -159 908 -128Q887 -96 829 -96Q772 -96 752 -128Q731 -159 731 -216ZM1422 -550Q1378 -550 1342 -531Q1306 -512 1288 -460H1284L1278 -541Q1278 -541 1278 -541Q1278 -541 1278 -541H1156Q1156 -541 1156 -541Q1156 -541 1156 -541V0Q1156 0 1156 0Q1156 0 1156 0H1289Q1289 0 1289 0Q1289 0 1289 0V-390Q1300 -410 1321 -425Q1342 -440 1366 -440Q1400 -440 1413 -418Q1426 -395 1426 -360V0Q1426 0 1426 0Q1426 0 1426 0H1559Q1559 0 1559 0Q1559 0 1559 0V-392Q1558 -466 1525 -508Q1493 -550 1422 -550ZM1550 -370Q1567 -405 1589 -423Q1610 -440 1634 -440Q1669 -440 1682 -418Q1696 -395 1696 -360V0Q1696 0 1696 0Q1696 0 1696 0H1828Q1828 0 1828 0Q1828 0 1828 0V-392Q1828 -466 1796 -508Q1763 -551 1690 -551Q1636 -551 1597 -528Q1557 -506 1537 -448ZM2208 -550Q2164 -550 2128 -531Q2092 -512 2074 -460H2070L2064 -541Q2064 -541 2064 -541Q2064 -541 2064 -541H1942Q1942 -541 1942 -541Q1942 -541 1942 -541V0Q1942 0 1942 0Q1942 0 1942 0H2075Q2075 0 2075 0Q2075 0 2075 0V-390Q2086 -410 2107 -425Q2128 -440 2152 -440Q2186 -440 2199 -418Q2212 -395 2212 -360V0Q2212 0 2212 0Q2212 0 2212 0H2345Q2345 0 2345 0Q2345 0 2345 0V-392Q2344 -466 2311 -508Q2279 -550 2208 -550ZM2336 -370Q2353 -405 2375 -423Q2396 -440 2420 -440Q2455 -440 2468 -418Q2482 -395 2482 -360V0Q2482 0 2482 0Q2482 0 2482 0H2614Q2614 0 2614 0Q2614 0 2614 0V-392Q2614 -466 2582 -508Q2549 -551 2476 -551Q2422 -551 2383 -528Q2343 -506 2323 -448ZM2924 8Q3030 8 3089 -34Q3147 -78 3146 -166Q3146 -166 3146 -166Q3146 -166 3146 -166L3013 -172Q3013 -172 3013 -172Q3013 -172 3013 -172Q3009 -134 2989 -113Q2970 -92 2924 -92Q2873 -92 2853 -124Q2832 -156 2832 -216V-329Q2832 -389 2853 -420Q2875 -452 2925 -452Q2969 -452 2989 -426Q3009 -400 3009 -343V-319H2766V-234H3145Q3145 -234 3145 -234Q3145 -234 3145 -234V-301Q3145 -432 3087 -491Q3030 -550 2925 -550Q2815 -550 2757 -484Q2699 -418 2699 -290V-248Q2699 -129 2753 -60Q2807 8 2924 8ZM3513 -550Q3457 -550 3418 -521Q3379 -492 3366 -460H3362L3355 -541Q3355 -541 3355 -541Q3355 -541 3355 -541H3233Q3233 -541 3233 -541Q3233 -541 3233 -541V0Q3233 0 3233 0Q3233 0 3233 0H3366Q3366 0 3366 0Q3366 0 3366 0V-364Q3377 -396 3401 -418Q3424 -440 3463 -440Q3496 -440 3511 -424Q3526 -407 3526 -369V0Q3526 0 3526 0Q3526 0 3526 0H3659Q3659 0 3659 0Q3659 0 3659 0V-404Q3659 -481 3622 -516Q3586 -550 3513 -550ZM3798 -541V-126Q3798 -54 3829 -23Q3861 8 3914 8Q3959 8 3988 1Q4017 -7 4039 -17Q4039 -17 4039 -17Q4039 -17 4039 -17L4019 -107Q4019 -107 4019 -107Q4019 -107 4019 -107Q4006 -103 3996 -100Q3986 -97 3968 -97Q3946 -97 3938 -110Q3930 -124 3930 -157V-434L3926 -541V-700Q3926 -700 3926 -700Q3926 -700 3926 -700H3814Q3814 -700 3814 -700Q3814 -700 3814 -700ZM3843 -434H4025Q4025 -434 4025 -434Q4025 -434 4025 -434V-541Q4025 -541 4025 -541Q4025 -541 4025 -541H3738Q3738 -541 3738 -541Q3738 -541 3738 -541V-434Q3738 -434 3738 -434Q3738 -434 3738 -434ZM4280 8Q4364 8 4417 -28Q4469 -64 4469 -146Q4469 -212 4429 -253Q4389 -294 4313 -328Q4257 -355 4239 -368Q4221 -382 4221 -404Q4221 -426 4236 -439Q4251 -452 4279 -452Q4311 -452 4327 -433Q4343 -415 4345 -369Q4345 -369 4345 -369Q4345 -369 4345 -369L4465 -373Q4465 -373 4465 -373Q4465 -373 4465 -373Q4467 -464 4420 -507Q4372 -550 4281 -550Q4193 -550 4144 -513Q4094 -475 4094 -396Q4094 -338 4127 -300Q4160 -262 4227 -232Q4293 -200 4318 -179Q4343 -158 4343 -134Q4343 -111 4327 -100Q4312 -89 4283 -89Q4247 -89 4228 -110Q4209 -131 4209 -174Q4209 -174 4209 -174Q4209 -174 4209 -174L4089 -172Q4089 -172 4089 -172Q4089 -172 4089 -172Q4088 -78 4135 -34Q4182 8 4280 8Z"], [4466, "M346 15Q253 15 186 -26Q120 -66 85 -144Q50 -222 50 -334Q50 -448 85 -529Q120 -610 188 -653Q255 -696 351 -696Q412 -696 458 -680Q503 -663 554 -624L498 -536Q471 -557 448 -569Q426 -581 404 -586Q381 -590 354 -590Q263 -590 215 -524Q167 -458 167 -339Q167 -218 216 -154Q265 -90 352 -90Q394 -90 432 -102Q469 -115 508 -145L564 -57Q513 -19 462 -2Q410 15 346 15ZM847 15Q777 15 728 -14Q680 -44 654 -100Q628 -155 628 -233Q628 -350 685 -415Q742 -480 847 -480Q952 -480 1009 -415Q1066 -350 1066 -233Q1066 -115 1009 -50Q952 15 847 15ZM847 -78Q900 -78 929 -118Q958 -159 958 -233Q958 -305 929 -346Q900 -387 847 -387Q794 -387 765 -346Q736 -305 736 -233Q736 -159 765 -118Q794 -78 847 -78ZM1172 0V-465H1270V-372H1250Q1257 -407 1279 -430Q1301 -454 1332 -466Q1362 -479 1395 -479Q1446 -479 1482 -454Q1517 -430 1534 -380L1502 -379Q1516 -413 1538 -436Q1561 -458 1591 -468Q1621 -479 1656 -479Q1738 -479 1784 -430Q1829 -380 1829 -288V0H1721V-277Q1721 -296 1719 -314Q1717 -332 1709 -347Q1701 -362 1686 -371Q1670 -380 1643 -380Q1595 -380 1576 -349Q1556 -318 1556 -259V0H1448V-277Q1448 -331 1426 -356Q1404 -380 1366 -380Q1323 -380 1302 -350Q1280 -320 1280 -259V0ZM1957 0V-465H2055V-372H2035Q2042 -407 2064 -430Q2086 -454 2116 -466Q2147 -479 2180 -479Q2231 -479 2266 -454Q2302 -430 2319 -380L2287 -379Q2301 -413 2324 -436Q2346 -458 2376 -468Q2406 -479 2441 -479Q2523 -479 2568 -430Q2614 -380 2614 -288V0H2506V-277Q2506 -296 2504 -314Q2502 -332 2494 -347Q2486 -362 2470 -371Q2455 -380 2428 -380Q2380 -380 2360 -349Q2341 -318 2341 -259V0H2233V-277Q2233 -331 2211 -356Q2189 -380 2151 -380Q2108 -380 2086 -350Q2065 -320 2065 -259V0ZM2930 14Q2860 14 2810 -16Q2761 -45 2735 -100Q2709 -154 2709 -229Q2709 -303 2734 -359Q2758 -415 2806 -447Q2853 -479 2921 -479Q2988 -479 3033 -450Q3078 -421 3101 -368Q3124 -315 3124 -244Q3124 -231 3123 -220Q3122 -210 3119 -197H2786L2813 -216Q2815 -141 2850 -108Q2884 -75 2943 -75Q2974 -75 2998 -84Q3022 -94 3050 -119L3105 -51Q3067 -16 3025 -1Q2983 14 2930 14ZM2813 -238 2785 -270H3055L3029 -242Q3031 -288 3020 -322Q3008 -355 2984 -372Q2960 -390 2922 -390Q2886 -390 2862 -372Q2837 -353 2825 -318Q2813 -284 2813 -238ZM3220 0V-465H3319V-370L3297 -371Q3311 -427 3356 -454Q3401 -480 3456 -480Q3540 -480 3587 -428Q3634 -377 3634 -285V0H3526V-261Q3526 -294 3520 -322Q3513 -349 3494 -365Q3475 -381 3438 -381Q3390 -381 3359 -352Q3328 -322 3328 -261V0ZM3969 7Q3920 7 3880 -4Q3840 -14 3810 -37Q3781 -60 3764 -96Q3748 -131 3748 -181V-598H3856V-465H4037L4007 -369H3856V-190Q3857 -158 3870 -137Q3882 -116 3908 -106Q3935 -95 3977 -95H4026V7ZM4249 15Q4199 15 4156 0Q4113 -14 4076 -39L4113 -123Q4150 -100 4182 -90Q4213 -79 4245 -78Q4284 -78 4304 -91Q4324 -104 4324 -128Q4324 -145 4314 -156Q4304 -168 4285 -178Q4266 -189 4237 -200Q4193 -218 4161 -236Q4129 -255 4112 -281Q4094 -307 4094 -344Q4092 -409 4138 -444Q4185 -479 4261 -479Q4300 -479 4340 -468Q4379 -456 4411 -433L4375 -352Q4346 -369 4319 -378Q4292 -387 4262 -387Q4231 -387 4214 -377Q4196 -367 4196 -345Q4196 -330 4207 -320Q4218 -309 4239 -300Q4260 -290 4292 -277Q4334 -261 4364 -242Q4395 -223 4412 -196Q4429 -169 4429 -129Q4429 -62 4380 -24Q4331 15 4249 15Z"]] };
SCN_HOLD.morphe_restore_old_youtube_font = 3400;
scen("look", "restore_old_youtube_font", (box, on) => {
  const word = (t, size) => `<div class="fo7" role="img" aria-label="${t}" style="position:relative;height:${size * 1.25}px">${FONT7[t].map(([w, d], i) => `<svg viewBox="0 -950 ${w} 1250" width="${w * size / 1000}" height="${size * 1.25}" fill="#f1f1f1" style="position:absolute;left:0;top:0;opacity:${i ? 0 : 1}"><path d="${d}"/></svg>`).join("")}</div>`;
  box.innerHTML = topHalf7(sbar7() + `<div style="position:absolute;left:0;right:0;top:8px;bottom:0;background:#0f0f0f"><div style="height:10px;background:${ART[3]}"></div><div style="display:grid;gap:2px;padding:3px 5px">${word("Night train to Bodø", 10)}
    ${part7(PARTS.watch.channel, `<div style="display:flex;gap:3px;align-items:center;font-size:5px;color:#aaa"><i style="width:7px;height:7px;border-radius:50%;background:${AV[2]};flex:none"></i>nightrails</div>`)}${word("Comments", 8)}</div></div>`);
  // On: line after line, the old letters come in over the new ones
  if (on) box.querySelectorAll(".fo7").forEach((e, i) => [...e.children].forEach((s, old) => at(1000 + i * 260, () => s.animate([{ opacity: old ? 0 : 1 }, { opacity: old ? 1 : 0 }], { duration: 420 * scStretch, easing: "ease-in-out", fill: "forwards" }))));
  return "";
});

// Watch page ambient colors (PageAmbientColors): with Ambient mode off in the player menu, the page below the player glows from
// its top in the thumbnail's colors: down .86 of the page, in Morphe's own steps, and two soft lights at the corners. It
// fades in (500 ms) once the thumbnail's colors are known
scen("ambient", "watch_page_ambient_colors", (box, on) => {
  const stops = [[0, 100], [.12, 88], [.27, 68], [.43, 46], [.59, 27], [.74, 13], [.88, 4], [1, 0]], of = (c, x) => `linear-gradient(180deg,${stops.map(([y, p]) => `rgba(${c},${(p / 100 * x).toFixed(3)}) ${y * 100}%`).join(",")})`;
  box.innerHTML = device("port", ambPage(false));
  const dev = box.querySelector(".dev"), pl = dev.querySelector(".apl7");
  dev.querySelector(".amg7").remove();
  if (on) pl.insertAdjacentHTML("beforebegin", `<div class="wag7" style="position:absolute;left:0;right:0;top:44px;height:110px;opacity:0;background:radial-gradient(circle at 0 0,rgba(255,138,61,.5),transparent 62%),radial-gradient(circle at 100% 0,rgba(59,42,122,.55),transparent 62%),${of("226,69,111", .72)}"></div>`);
  at(900, () => { const g = dev.querySelector(".wag7"); if (g) g.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 500 * scStretch, easing: "ease-out", fill: "forwards" }); });
  return "";
});

// Translated text color of the live chat (ChatTranslator.getTextColor), the chat as its other settings have it: each message
// comes in, its translation follows in the message's own color and then takes the chosen one
SCN_HOLD.morphe_live_chat_translate_text_color = 3600;
scen("comments", "live_chat_translate_text_color", (box, v) => {
  box.innerHTML = lcPage(lcChat({ tr: true, pick: String(v) }));
  const rows = [...box.querySelector(".lc7").children], ms = n => n * scStretch;
  rows.forEach((row, i) => {
    const tr = row.querySelector(".lt8"), t0 = 200 + i * 350, own = getComputedStyle(tr.parentElement).color;
    row.animate([{ opacity: 0, transform: "translateY(8px)" }, { opacity: 1, transform: "none" }], { duration: ms(260), delay: ms(t0), easing: "ease-out", fill: "backwards" });
    tr.animate([{ opacity: 0, color: own }, { opacity: 1, color: own, offset: .3 }, { opacity: 1, color: own, offset: .6 }, { opacity: 1, color: getComputedStyle(tr).color }], { duration: ms(1100), delay: ms(t0 + 300), easing: "ease-in-out", fill: "backwards" });
  });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ small7: () => small7, liquidOr: () => liquidOr, GLASS_CSS7: () => GLASS_CSS7, back7: () => back7,
  turnGlass7: () => turnGlass7, badgeGlass7: () => badgeGlass7, glassPage7: () => glassPage7,
  glassNav7: () => glassNav7, playerLand7: () => playerLand7, over7: () => over7, seekLine7: () => seekLine7,
  HEAT7: () => HEAT7, HEATLINE7: () => HEATLINE7, GLASS_PARTS7: () => GLASS_PARTS7, heatGlass7: () => heatGlass7,
  heatStory7: () => heatStory7, partGlass7: () => partGlass7, partGlassOf7: () => partGlassOf7, heat7: () => heat7,
  FONT7: () => FONT7 },
  { heatGlass7: v => (heatGlass7 = v), heatStory7: v => (heatStory7 = v), partGlass7: v => (partGlass7 = v) });
