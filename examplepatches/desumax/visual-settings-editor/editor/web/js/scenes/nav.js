"use strict";
// The navigation bar and its screen.
import "./shorts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, VIDEOS, thumb, av, PREF, slid, V, C } from "../core.js";
import { inOrder } from "../btnorder.js";
import { SCENES } from "./shared.js";
import { indicatorColor } from "../stories/misc.js";

// The two buttons Swap Create button with Notifications button trades stand for that setting too: picking it outlines
// both and a change lights up both (only the whole navigation bar flashed, the top bar's button didn't)
const SWAP = "swap_create_with_notifications_button";
function navBar(plain) {
  const swap = !!V("morphe_swap_create_with_notifications_button");
  const narrow = !!V("morphe_narrow_navigation_buttons");
  const style = V("morphe_navigation_bar_style");
  // Navigation bar style (NavigationBarPatch.NavigationBarStyle): Translucent lays the page out behind the bar and blurs
  // it; Transparent is that without the blurred background; Opaque paints the bar with the app background and the page
  // ends above it; Default leaves it to YouTube (the usual solid bar). The page runs on under the bar (SCENES.nav) so
  // the styles show; they all looked the same over the black under the last video
  const bg = plain ? "rgba(15,15,15,.96)" : style === "TRANSLUCENT" ? "rgba(15,15,15,.72);backdrop-filter:blur(10px) saturate(1.2);-webkit-backdrop-filter:blur(10px) saturate(1.2)" : style === "TRANSPARENT" ? "transparent" : "#0f0f0f";
  const line = !plain && style === "TRANSPARENT" ? "transparent" : "#222";
  // YouTube's A/B layout without labels ("icon only" buttons); Morphe gives them their labels back unless
  // Disable navigation buttons without labels is switched off (ClassicSubscriptionsLayoutPatch)
  // Morphe 2.6 removed "Disable navigation buttons without labels" and always shows the labels (ed251671e); older
  // versions draw them only with it on
  const iconOnly = !!PREF.morphe_disable_icon_only_navigation_buttons && !V("morphe_disable_icon_only_navigation_buttons");
  const lab = t => iconOnly ? "" : C("hide_navigation_button_labels", `<span style="font-size:10px;display:block;max-width:100%;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span>`, { tag: "span", style: "max-width:100%;min-width:0;overflow:hidden" });
  // Every labelled tab's outline is the tab's own box (.boxring, interactions.js fitRing), as Subscriptions' always was: Home and
  // Shorts were outlined on their box or tight around their short labels depending on when the cells were measured (mid
  // glide or mid press, equalCell); Max, Dec 10, the 3rd report: "copy exact same behaviour from Subscriptions button".
  // Morphe's added buttons pop in when shown; their outline stays on the box from the start too.
  const tab = (k, icon, t, extra = "", also) => C(k, `<div style="display:grid;justify-items:center;gap:2px;position:relative;min-width:0">${icon}${lab(t)}${extra}</div>`, { cls: "ntab boxring", also });
  const added = (k, icon, t) => tab(k, icon, t);
  const dot = C("hide_navigation_new_content_dot", `<span style="position:absolute;left:calc(50% + 7px);top:-1px;width:7px;height:7px;border-radius:50%;background:${(indicatorColor(true) || {}).bg || "#ff0033"};display:block"></span>`, { tag: "span", style: "position:absolute;inset:0;pointer-events:auto" });
  const center = swap
    ? tab("hide_notifications_button", I("bell"), "Notifications", "", SWAP)
    : C("hide_create_button", `<div style="width:40px;height:40px;border-radius:50%;border:1.5px solid #fff;display:grid;place-items:center;margin:0 auto">${I("plus")}</div>`, { cls: "ntab", also: SWAP });
  return `<div class="navbar${narrow ? " narrow" : ""}" style="display:flex;justify-content:center;align-items:center;height:52px;padding:0 4px;background:${bg};border-top:1px solid ${line}">
    ${inOrder("morphe_navigation_buttons_order", [["FEwhat_to_watch", tab("hide_home_button", I("home"), "Home")], ["FEshorts", tab("hide_shorts_button", I("shorts"), "Shorts")], [swap ? "FEactivity" : "FEuploads", center],
    ["FEsubscriptions", tab("hide_subscriptions_button", I("subs"), "Subscriptions", dot)],
    ["morphe_search", added("show_search_button", I("search"), "Search")], ["morphe_watch_later", added("show_watch_later_button", I("clock"), "Watch later")], ["morphe_settings", added("show_settings_button", I("gear"), "Settings")],
    ["FElibrary", tab("hide_you_button", av(6, 24), "You")]]).join("")}
  </div>`;
}
// The glass navigation bar is drawn only where Morphe draws it: "The opaque style wins if both are turned on"
// (YouTubeGlassNavigationBar.ENABLED). Opaque only locks Glass navigation bar (GlassAvailability), keeping its value,
// so picking another style brings the glass back as it was
const glassNavOn = () => !!V("morphe_navigation_bar_glass") && V("morphe_navigation_bar_style") !== "OPAQUE" && !V("morphe_hide_navigation_bar");
function setNavBar(v) { return (navBar = v); } // set from another file
// Morphe's glass (GlassCapsuleDrawable, dark style), one paint for the glass navigation bar and the glass miniplayer
// (Glass miniplayer changed nothing): the app background lifted 14% toward white at `alpha` (0.5 x Glass
// opacity / 50), a soft white sheen at the top, a rim lit from outside (top 30%, ends 20%, bottom 6%) with a dark line
// inside it, a faint shadow, and the blurred page behind showing through
const glassPaint = (alpha, rim = 1) => { const w = a => `rgba(255,255,255,${+(a * rim).toFixed(3)})`; return `background:linear-gradient(rgba(255,255,255,.10), rgba(255,255,255,0) 55%) rgba(49,49,49,${alpha.toFixed(3)});backdrop-filter:blur(14px) saturate(1.4);-webkit-backdrop-filter:blur(14px) saturate(1.4);border:1.5px solid ${w(.12)};border-top-color:${w(.3)};border-bottom-color:${w(.06)};box-shadow:inset 0 0 0 .5px rgba(0,0,0,.35),inset 1px 0 0 ${w(.2)},inset -1px 0 0 ${w(.2)},0 2px 10px rgba(0,0,0,.1)`; };
// (rim: how bright the light edge is, YouTubeGlassNavigationBar.getRimScale: 1, or 0 with Glass navigation bar edge Off)
// the glass opacity the glass bars share (Glass opacity of the navigation bar, 20 by default)
const glassAlpha = () => { const k = "morphe_navigation_bar_glass_opacity"; return Math.min(1, .5 * (PREF[k] ? slid(k) : Number(V(k)) || 20) / 50); };

// Swap Create button with Notifications button turned on or off: while the two buttons trade places, a two-headed arrow
// is drawn between the top bar's button and the navigation bar's, in step with them (drawn as they change, gone once
// they have settled). Dec 11, Max: "add an exchange arrow animation between the swapped icons, with the same timing";
// pressing its card draws it too, to show which two buttons trade places ("not just on toggling", select.js)
let navSwapWas;
function swapArrows() {
  const st = document.getElementById("stage"), root = st && st.firstElementChild; if (!root) return;
  if (root.querySelector("svg.swaparr")) return; // (one arrow at a time: a press that also turns it on)
  const vis = sel => [...st.querySelectorAll(sel)].find(e => !e.classList.contains("off") && e.getClientRects().length);
  const a = vis('[data-k="morphe_hide_toolbar_create_button"], [data-k="morphe_hide_toolbar_notification_button"]'), b = vis('[data-k="morphe_hide_create_button"], [data-k="morphe_hide_notifications_button"]');
  if (!a || !b) return;
  const R = root.getBoundingClientRect(), k = R.width / (root.offsetWidth || 1) || 1, ra = a.getBoundingClientRect(), rb = b.getBoundingClientRect();
  const x1 = (ra.left + ra.width / 2 - R.left) / k, y1 = (ra.bottom - R.top) / k + 4, x2 = (rb.left + rb.width / 2 - R.left) / k, y2 = (rb.top - R.top) / k - 4;
  // a soft S that leaves the top button and reaches the bottom one straight down and up, so both heads point at their
  // icon's centre (a sideways bow tilted the bottom head, which then sat left of the button: Dec 11, Max)
  const d = Math.max(12, (y2 - y1) * .4), ia = a.querySelector("svg") || a, ib = b.querySelector("svg") || b;
  const ca = ia.getBoundingClientRect(), cb = ib.getBoundingClientRect();
  const ax = (ca.left + ca.width / 2 - R.left) / k, bx = (cb.left + cb.width / 2 - R.left) / k;
  root.insertAdjacentHTML("beforeend", `<svg class="swaparr" style="position:absolute;inset:0;width:100%;height:100%;pointer-events:none;z-index:30;overflow:visible" viewBox="0 0 ${root.offsetWidth} ${root.offsetHeight}"><defs><marker id="swapHead" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="5" markerHeight="5" orient="auto-start-reverse"><path d="M0 0L10 5L0 10z" fill="var(--ring-on, #3ea6ff)"/></marker></defs><path d="M${ax.toFixed(1)} ${y1.toFixed(1)} C${ax.toFixed(1)} ${(y1 + d).toFixed(1)} ${bx.toFixed(1)} ${(y2 - d).toFixed(1)} ${bx.toFixed(1)} ${y2.toFixed(1)}" fill="none" stroke="var(--ring-on, #3ea6ff)" stroke-width="2.5" stroke-linecap="round" marker-start="url(#swapHead)" marker-end="url(#swapHead)"/></svg>`);
  const svg = root.lastElementChild, path = svg.querySelector("path");
  const L = path.getTotalLength(); path.style.strokeDasharray = `${L} ${L}`;
  path.animate([{ strokeDashoffset: `${L}px` }, { strokeDashoffset: "0px" }], { duration: 300, easing: "ease-out", fill: "forwards" });
  svg.animate([{ opacity: 1 }, { opacity: 1, offset: .7 }, { opacity: 0 }], { duration: 1000, fill: "forwards" }).finished.then(() => svg.remove(), () => svg.remove());
}
SCENES.nav = () => {
  const logo = V("morphe_header_logo");
  const logoTxt = logo === "PREMIUM" ? "Premium" : logo === "MORPHE" ? "Morphe" : "YouTube";
  const swap = !!V("morphe_swap_create_with_notifications_button");
  if (navSwapWas !== undefined && navSwapWas !== swap) requestAnimationFrame(swapArrows);
  navSwapWas = swap;
  const tb = (k, icon, also) => C(k, `<div class="pbtn">${icon}</div>`, { also });
  const meta = i => `<div style="display:flex;gap:10px;padding:10px 12px">${av(i, 34)}<div><div class="t1">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c} · ${VIDEOS[i].v}</div></div></div>`;
  // the feed scrolls behind a glass bar: it is drawn one video further on, so a thumbnail (not a line of
  // text cut at the frame) shows through the capsule and the room under it
  const glassBar = glassNavOn();
  // the page goes on under the navigation bar unless the Opaque style ends it above the bar (also under the glass capsule)
  const under = glassBar || (V("morphe_navigation_bar_style") !== "OPAQUE" && !V("morphe_hide_navigation_bar"));
  // Show Ghost mode toggle in top bar (GhostPlayToolbarButton): beside the top bar's icons while Ghost mode is on, at 72 %
  // strength until Ghost mode is switched on with it (a setting that adds a button shows it once turned on)
  // Companion button (NavigationBarPatch.addToolbarCompanionButton): when YouTube picks the Companion button (the phone as
  // a remote for a TV) Morphe shows the Cast button in its place and adds the Companion button right after it; hidden,
  // only the Cast button stays. A part of the top bar like the others (it was drawn as a story of its own)
  // (the Cast button in the same 40 px round button as the icons after it: its bare icon gave its outlines a smaller box, Dec 11)
  const ghostTop = V("morphe_ghost_play_toolbar_button") && V("morphe_ghost_play_enabled") ? C("ghost_play_toolbar_button", `<div class="pbtn" style="opacity:.72">${I("ghost")}</div>`) : "";
  return `<div style="background:#0f0f0f;height:330px;position:relative;overflow:hidden">
    <div class="fitrow" style="display:flex;align-items:center;padding:6px 6px 6px 12px;gap:2px" data-proxy="morphe_toolbar_buttons_order">
      ${C("header_logo", `<div style="display:flex;align-items:center;gap:4px"><div style="width:28px;height:20px;border-radius:6px;background:${logo === "MORPHE" ? "#1e5aa8" : "#ff0033"};display:grid;place-items:center">${I("play", "ico", 'style="width:14px;height:14px"')}</div><b style="font-size:17px;letter-spacing:-.4px">${logoTxt}</b></div>`)}
      <div style="flex:1"></div>
      ${tb("hide_toolbar_cast_button", I("cast"))}${C("hide_toolbar_companion_button", `<div class="pbtn">${I("phone")}</div>`)}${ghostTop}${inOrder("morphe_toolbar_buttons_order", [["MESSAGE_BUBBLE_OVERLAP", tb("hide_toolbar_chat_button", I("chat"))],
      swap ? ["CREATION_ENTRY", tb("hide_toolbar_create_button", I("plus"), SWAP)] : ["FEactivity", tb("hide_toolbar_notification_button", I("bell"), SWAP)],
      ["SEARCH_CAIRO", tb("hide_toolbar_search_button", I("search"))], ["SETTINGS_CAIRO", tb("show_toolbar_settings_button", I("gear"))]]).join("")}
    </div>
    <div style="display:flex;gap:8px;padding:4px 12px 10px">${["All", "New to you", "Music"].map((t, i) => `<span class="chip" style="${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : ""}">${t}</span>`).join("")}</div>
    ${under ? meta(1) : ""}${thumb(2, "border-radius:0")}
    ${under ? "" : meta(2)}
    ${C("hide_navigation_bar", navBar(false), { also: "disable_icon_only_navigation_buttons", style: "position:absolute;left:0;right:0;bottom:0" })}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { navBar, glassNavOn, setNavBar, glassPaint, glassAlpha };
expose({ SWAP: () => SWAP, navBar: () => navBar, glassNavOn: () => glassNavOn, setNavBar: () => setNavBar,
  glassPaint: () => glassPaint, glassAlpha: () => glassAlpha, navSwapWas: () => navSwapWas,
  swapArrows: () => swapArrows },
  { navBar: v => (navBar = v), setNavBar: v => (setNavBar = v), navSwapWas: v => (navSwapWas = v),
  swapArrows: v => (swapArrows = v) });
