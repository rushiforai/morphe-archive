"use strict";
// The navigation bar and its screen.
import "./shorts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { C, I, PREF, V, VIDEOS, av, esc, selected, slid, thumb } from "../core.js";
import { PARTS } from "../parts.js";
import { ADDS, BTNS, inOrder, isShown } from "../btnorder.js";
import { SCENES, SCENE_SEL } from "./shared.js";
import { indicatorColor } from "../stories/misc.js";
import { cssColor } from "../stories/playback.js";

// The two buttons Swap Create button with Notifications button trades stand for that setting too: picking it outlines
// both and a change lights up both (only the whole navigation bar flashed, the top bar's button didn't)
const SWAP = "swap_create_with_notifications_button";
// the plain bar's background and top line in the Navigation bar style picked (the Miniplayer tab's bar has them too)
const barPaint = () => { const s = V("morphe_navigation_bar_style"); return "background:" + (s === "TRANSLUCENT" ? "rgba(15,15,15,.72);backdrop-filter:blur(10px) saturate(1.2);-webkit-backdrop-filter:blur(10px) saturate(1.2)" : s === "TRANSPARENT" ? "transparent" : "#0f0f0f") + ";border-top:1px solid " + (s === "TRANSPARENT" ? "transparent" : "#222"); };
// Hide account picture: a plain account icon in place of the picture; Show the tab as Library: a video library icon and
// the name Library, whether the first is on or not (NavigationBarPatch.hideAccountPicture)
const youIcon = () => V("morphe_hide_account_picture_as_library") ? I("vbooklib") : V("morphe_hide_account_picture") ? I("you") : av(6, 24);
const YOU_ALSO = "you_tab_icon hide_account_picture hide_account_picture_as_library move_you_button_to_toolbar";
const youMoved = () => !!V("morphe_move_you_button_to_toolbar"); // You sits in the toolbar instead (Morphe 2.8)
function navBar(plain) {
  const swap = !!V("morphe_swap_create_with_notifications_button");
  const narrow = !!V("morphe_narrow_navigation_buttons");
  // Navigation bar style (NavigationBarPatch.NavigationBarStyle): Translucent lays the page out behind the bar and blurs
  // it; Transparent is that without the blurred background; Opaque paints the bar with the app background and the page
  // ends above it; Default leaves it to YouTube (the usual solid bar). The page runs on under the bar (SCENES.nav) so
  // the styles show; they all looked the same over the black under the last video
  const paint = plain ? "background:rgba(15,15,15,.96);border-top:1px solid #222" : barPaint();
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
  const dot = C("hide_navigation_new_content_dot", `<span style="position:absolute;left:calc(50% + 7px);top:-1px;width:7px;height:7px;border-radius:50%;background:${(indicatorColor(true) || {}).bg || "#ff0033"};display:block"></span>`, { tag: "span", style: "position:absolute;inset:0;pointer-events:auto" });
  const center = swap
    ? tab("hide_notifications_button", I("bell"), "Notifications", "", SWAP)
    : C("hide_create_button", `<div style="width:40px;height:40px;border-radius:50%;border:1.5px solid #fff;display:grid;place-items:center;margin:0 auto">${I("plus")}</div>`, { cls: "ntab", also: SWAP });
  return `<div class="navbar${narrow ? " narrow" : ""}" style="display:flex;justify-content:center;align-items:center;height:52px;padding:0 4px;${paint}">
    ${inOrder("morphe_navigation_buttons_order", [["FEwhat_to_watch", tab("hide_home_button", I("home"), "Home")], ["FEshorts", tab("hide_shorts_button", I("shorts"), "Shorts")], [swap ? "FEactivity" : "FEuploads", center],
    ["FEsubscriptions", tab("hide_subscriptions_button", I("subs"), "Subscriptions", dot)],
    ...BTNS.morphe_navigation_buttons_order().filter(b => ADDS.test(b[3]) && (/^morphe_show_/.test(b[3]) || isShown(b[3]))).map(([id, t, icon, k]) => [id, tab(k.slice(7), I(icon), t)]),
    ...(youMoved() ? [] : [["FElibrary", tab("hide_you_button", youIcon(), V("morphe_hide_account_picture_as_library") ? "Library" : "You", "", YOU_ALSO)]])]).join("")}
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
const glassPaint = (alpha, rim = 1, even = false) => { const w = a => `rgba(255,255,255,${+(a * rim).toFixed(3)})`; return `background:linear-gradient(rgba(255,255,255,.10), rgba(255,255,255,0) 55%) rgba(49,49,49,${alpha.toFixed(3)});backdrop-filter:blur(14px) saturate(1.4);-webkit-backdrop-filter:blur(14px) saturate(1.4);${even ? `${evenRim(rim)}0 2px 10px rgba(0,0,0,.1)` : `border:1.5px solid ${w(.12)};border-top-color:${w(.3)};border-bottom-color:${w(.06)};box-shadow:inset 0 0 0 .5px rgba(0,0,0,.35),inset 1px 0 0 ${w(.2)},inset -1px 0 0 ${w(.2)},0 2px 10px rgba(0,0,0,.1)`}`; };
// Match glass player controls edge (navigation_bar_glass_edge_match_player, GlassCapsuleDrawable.setUniformRim): the thin
// even line around the glass of the player controls (UNIFORM_RIM_WIDTH_DP, _COLOR) in place of the rim lit from above
const evenRim = rim => `border:0;box-shadow:${rim ? "inset 0 0 0 .7px rgba(255,255,255,.2)," : ""}`;
const glassEven = () => !!V("morphe_navigation_bar_glass_edge_match_player");
// (rim: how bright the light edge is, YouTubeGlassNavigationBar.getRimScale: 1, or 0 with Glass navigation bar edge Off)
// the glass opacity the glass bars share (Glass opacity of the navigation bar, 20 by default)
const glassAlpha = () => { const k = "morphe_navigation_bar_glass_opacity"; return Math.min(1, .5 * (PREF[k] ? slid(k) : Number(V(k)) || 20) / 50); };

// Liquid glass (Morphe 2.8, patches/liquidglass), over the parts that are glass already: part is its setting's ending
const liquid = part => !!V("morphe_liquid_glass") && !!V("morphe_liquid_glass_" + part);
const liquidTint = () => slid("morphe_liquid_glass_tint_opacity") / 100;
const badgeTint = () => Math.min(.54, .18 + liquidTint() * .42); // (LiquidGlassBadges.drawBadge)
// LiquidGlassCapsule.setParams, dark style: a clear glass (the miniplayer's is frosted 5 dp, the navigation bar's not at
// all) with a tint as strong as Tint and Glass opacity make it, a brighter rim, a sheen over its top and a soft shadow.
// Over a Short (dark) the tint is darker and nothing is bent. The lens that bends the page at the edges, and darkens only what is
// too bright behind the icons (contrastTint), is put over it by stage-glass.js, as bendAs says
const bendAs = (kind, tint = 0, contrast = 0, blur = 0, more = "") => `--bend:${kind} ${Math.max(0, (contrast * Math.min(1, liquidTint() / .2) - tint) / (1 - tint)).toFixed(3)} ${blur}${more};`;
const liquidPaint = (rim = 1, { dark = false, blur = 0 } = {}) => {
  const clamp = (v, lo, hi) => Math.min(hi, Math.max(lo, v)), w = a => `rgba(255,255,255,${+(a * rim).toFixed(3)})`;
  const strength = clamp(.65 + glassAlpha() * 2 * .45, .35, 1.85), t = liquidTint();
  const a = dark ? clamp(Math.max(.28, t) * strength, .16, .65) : clamp(t * strength, .04, .78), see = `${blur ? `blur(${blur}px) ` : ""}saturate(1.24) brightness(.8)`;
  return `background:linear-gradient(rgba(255,255,255,.11), rgba(255,255,255,0) 42%) rgba(${dark ? "18,20,26" : "26,28,34"},${a.toFixed(3)});backdrop-filter:${see};-webkit-backdrop-filter:${see};${dark ? "" : bendAs("bar", a, .55, blur, ` ${a.toFixed(3)} ${rim}`)}box-shadow:inset 0 0 0 1px ${w(.16)},inset 0 1.2px .8px ${w(.42)},inset 0 -1px .8px ${w(.22)},inset 0 1px 4px ${w(.16)},0 3px 10px rgba(0,0,0,${blur ? .16 : .22})`;
};
// Glass player controls (GlassPlayerControlsPatch): the glass behind the player's buttons, time, quick actions and
// SponsorBlock's skip button, null while it is off. bg is the background it is drawn over (Control buttons background
// opacity still darkens it). Frosted: the video behind blurred 12 dp, the tint, a sheen over the top half, a thin even edge.
// Liquid glass for the player buttons takes its place: clear, the tint (else Liquid glass's own), a stronger sheen and rim
const GLASS_AMBIENT = "#d0697a"; // the vivid average of the sample video's picture (ART_LAKE), for the tint "Ambient"
// part: which of its parts is drawn, each with a switch of its own under Glass player controls and under Liquid glass
// (GlassPlayerControlsPatch.Surface: player_buttons, miniplayer_buttons, quick_actions, skip_buttons, swipe_overlay, heatmap)
const playerGlass = (bg = "rgba(0,0,0,.3)", { part = "player_buttons", on = V("morphe_glass_player_control_buttons") && V("morphe_glass_player_controls_" + part) !== false, lg = liquid(part), get = V } = {}) => {
  if (!on || get("morphe_hide_player_control_buttons_background")) return null;
  // (the intensity colors nothing without a tint: pressed then, it is shown on the first of the list)
  const none = String(get("morphe_glass_player_control_buttons_tint") || "none"), pick = none === "none" && selected === "morphe_glass_player_control_buttons_tint_intensity" ? "#3EA6FF" : none, own = pick === "custom" ? cssColor(get("morphe_glass_player_control_buttons_tint_custom_color") || "#3EA6FF") : pick === "ambient" ? GLASS_AMBIENT : pick;
  const n = Number(get("morphe_glass_player_control_buttons_tint_intensity") ?? 30), veil = c => `linear-gradient(${c}, ${c})`;
  const tint = pick === "none" ? lg ? veil(`rgba(11,14,20,${(liquidTint() * .42).toFixed(3)})`) + "," : "" : veil(`color-mix(in srgb, ${own} ${n}%, transparent)`) + ",";
  if (lg) return { bg: `linear-gradient(rgba(255,255,255,.16), transparent 42%),${tint}transparent`, blur: "blur(.8px) saturate(1.24)", bend: bendAs("button", 0, 0, .8), edge: "inset 0 0 0 .9px rgba(255,255,255,.3),inset 0 1px 0 rgba(255,255,255,.4),0 1px 4px rgba(0,0,0,.18)" };
  return { bg: `linear-gradient(rgba(255,255,255,.08), transparent 50%),${tint}${bg}`, blur: "blur(12px)", edge: get("morphe_glass_player_control_buttons_edge") === false ? "none" : "inset 0 0 0 .7px rgba(255,255,255,.2)" };
};
const glassCss = g => `background:${g.bg};-webkit-backdrop-filter:${g.blur};backdrop-filter:${g.blur};box-shadow:${g.edge};${g.bend || ""}`;
// Detached search button: a search button in a glass circle of its own beside the bar, as tall as it, 9 dp from it
// (LiquidGlassCapsule.placeSearch; left out over a Short)
const SEARCH_GAP = 9;
const searchOrb = h => `<div class="lgorb" style="width:${h}px;height:${h}px;margin-left:${SEARCH_GAP}px;border-radius:50%;box-sizing:border-box;display:grid;place-items:center;${liquidPaint(glassRim())}"><svg viewBox="-3 -3 6 6" style="width:${h * .495}px;height:${h * .495}px" fill="none" stroke="#fff" stroke-width="${(2.25 / (h * .0825)).toFixed(3)}" stroke-linecap="round"><circle cx="-.44" cy="-.44" r="2"/><path d="M1 1L2.56 2.56"/></svg></div>`;

// The glass bar's measures (YouTubeGlassNavigationBar, GlassNavigationBarLayout), for the Navigation tab's bar
// (stories/nav.js) and the still ones of the Miniplayer and Shorts tabs (scenes/miniplayer.js)
const glassNum = (k, d) => { const key = "morphe_navigation_bar_glass_" + k, v = V(key); return PREF[key] ? slid(key) : v === "" || v == null || !isFinite(Number(v)) ? d : Number(v); };
let measure = null;
const textW = t => { measure = measure || document.createElement("canvas").getContext("2d"); measure.font = "10px Roboto, sans-serif"; return measure.measureText(t).width; };
const contentW = labels => Math.ceil(Math.max(24, ...labels.map(t => t ? textW(t) : 0))); // the widest button's icon or label
// getCapsuleHeight: Glass navigation bar size % of the bar's 52 dp, never less than the content + 4 dp each side. Glass
// navigation bar edge (getRimScale): the light edge drawn, or none. BOTTOM_MARGIN: room added under the capsule (0 to 48 dp)
const glassRim = () => V("morphe_navigation_bar_glass_edge") === false ? 0 : 1;
function glassShape(anyLabel, dark = false) {
  const minH = (anyLabel ? 38 : 24) + 8, h = Math.max(minH, Math.round(Math.max(52, minH) * glassNum("height", 100) / 100));
  const r = (V("morphe_navigation_bar_glass_round") ? .5 : .3) * h, lift = Math.max(0, glassNum("bottom_margin", 0));
  return { h, r, under: 10 + lift, css: `height:${h}px;border-radius:${r}px;margin-bottom:${10 + lift}px;${liquid("navigation_bar") ? liquidPaint(glassRim(), { dark }) : glassPaint(glassAlpha(), glassRim(), glassEven())}` };
}
// getButtonsLayout: the most width is the screen less 12 dp each side, times Maximum width; a button is its content
// plus Button spacing (at least 48 dp, content + 8 dp to fit).
// (the usual content is the median, as in GlassNavigationBarLayout.measureButtons: with the widest label, Subscriptions, five
// buttons filled the bar at every Button spacing and the slider moved nothing). least, most: the spacings between which
// the bar still changes with these buttons on this screen
function glassButton(labels, W) {
  const usual = labels.map(t => contentW([t])).sort((a, b) => a - b)[labels.length >> 1] || 24, maxW = Math.max(0, (W - 24) * glassNum("width", 100) / 100);
  const share = Math.floor(maxW / Math.max(1, labels.length));
  return { bw: Math.floor(Math.min(Math.max(48, usual + glassNum("button_spacing", 48)), share)), min: Math.max(48, contentW(labels) + 8), least: 48 - usual, most: share - usual };
}
// Button spacing pressed past what the bar can show (Max, Dec 27: "broken in the live preview at higher numbers"): the bar
// stands still there in the app too, so the preview says which number is the last that counts
const SPACING = "morphe_navigation_bar_glass_button_spacing";
const EDGE = "morphe_navigation_bar_glass_edge_match_player";
SCENE_SEL.nav = (k, prev) => glassNavOn() && [k, prev].some(x => x === SPACING || x === EDGE);
// Match glass player controls edge pressed (Max, Dec 27: "doesn't seem to change anything"): the edges are about 1 dp thin, so
// the bar's end and a button of the player are shown side by side five times as large, each with the edge it has now
function edgeNote() {
  if (selected !== EDGE || liquid("navigation_bar")) return "";
  const tile = (t, r, css) => `<div style="display:grid;gap:4px;justify-items:center"><div style="position:relative;width:104px;height:60px;border-radius:10px;overflow:hidden;background:linear-gradient(135deg,#1f4037,#5fb592)"><i class="ed7" style="position:absolute;left:2.6px;top:2.4px;width:80px;height:52px;box-sizing:border-box;border-radius:${r}px;zoom:5;${css}"></i></div><span>${t}</span></div>`;
  return `<div class="edgenote" style="position:absolute;left:50%;bottom:calc(100% + 8px);transform:translateX(-50%);z-index:3;display:flex;gap:10px;padding:8px 10px 6px;border-radius:16px;background:#000;border:1px solid rgba(255,255,255,.35);color:#fff;font-size:12px;line-height:1.3;white-space:nowrap;pointer-events:none">${tile("Navigation bar", 10, glassPaint(glassAlpha(), glassRim(), glassEven()))}${tile("Player controls", 10, glassPaint(glassAlpha(), 1, true))}</div>`;
}
function spacingNote({ least, most }) {
  if (selected !== SPACING) return edgeNote();
  const n = glassNum("button_spacing", 48), say = n > most ? most <= least ? "No room for more spacing" : `Full width from ${most} dp` : n < least ? `Narrowest from ${least} dp` : "";
  return say && `<span class="spnote" style="position:absolute;left:50%;bottom:calc(100% + 8px);transform:translateX(-50%);z-index:3;padding:4px 10px;border-radius:999px;background:#000;border:1px solid rgba(255,255,255,.35);color:#fff;font-size:12px;line-height:1.3;white-space:nowrap;pointer-events:none">${say}</span>`;
}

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
// Header logo (ChangeHeaderPatch): its word and its tile's colour, the same on every page that has the logo
const headerLogo = (v = V("morphe_header_logo")) => v === "PREMIUM" ? ["Premium", "#ff0033"] : v === "MORPHE" ? ["Morphe", "#1e5aa8"] : ["YouTube", "#ff0033"];
// the top bar's buttons after its logo, as the Navigation and Feed scenes draw them. Chat and Companion, which YouTube shows
// to some only, are drawn where their settings are (own) and left out elsewhere, as in the stories (top7, kit-more.js)
const toolbarButtons = own => {
  const swap = !!V("morphe_swap_create_with_notifications_button");
  const tb = (k, icon, also) => C(k, `<div class="pbtn">${icon}</div>`, { also });
  // Show Ghost mode toggle in top bar (GhostPlayToolbarButton): beside the top bar's icons while Ghost mode is on, at 72 %
  // strength until Ghost mode is switched on with it (a setting that adds a button shows it once turned on)
  // Companion button (NavigationBarPatch.addToolbarCompanionButton): when YouTube picks the Companion button (the phone as
  // a remote for a TV) Morphe shows the Cast button in its place and adds the Companion button right after it; hidden,
  // only the Cast button stays. A part of the top bar like the others (it was drawn as a story of its own)
  // (the Cast button in the same 40 px round button as the icons after it: its bare icon gave its outlines a smaller box, Dec 11)
  const ghostTop = V("morphe_ghost_play_toolbar_button") && V("morphe_ghost_play_enabled") ? C("ghost_play_toolbar_button", `<div class="pbtn" style="opacity:.72">${I("ghost")}</div>`) : "";
  return `${tb(PARTS.toolbar.cast, I("cast"))}${own ? tb(PARTS.toolbar.phone, I("phone")) : ""}${ghostTop}${inOrder("morphe_toolbar_buttons_order", [...(own ? [["MESSAGE_BUBBLE_OVERLAP", tb("hide_toolbar_chat_button", I("chat"))]] : []),
    swap ? ["CREATION_ENTRY", tb("hide_toolbar_create_button", I("plus"), SWAP)] : ["FEactivity", tb("hide_toolbar_notification_button", I("bell"), SWAP)],
    ["SEARCH_CAIRO", tb("hide_toolbar_search_button", I("search"))], ["SETTINGS_CAIRO", tb("show_toolbar_settings_button", I("gear"))],
    ...(youMoved() ? [["FElibrary", tb("hide_you_button", youIcon(), YOU_ALSO)]] : [])]).join("")}`;
};
SCENES.nav = () => {
  const [logoTxt, logoTile] = headerLogo();
  const swap = !!V("morphe_swap_create_with_notifications_button");
  if (navSwapWas !== undefined && navSwapWas !== swap) requestAnimationFrame(swapArrows);
  navSwapWas = swap;
  const meta = i => `<div style="display:flex;gap:10px;padding:10px 12px">${av(i, 34)}<div><div class="t1">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c} · ${VIDEOS[i].v}</div></div></div>`;
  // (a glass bar's part is as wide as its capsule and centred itself: hugComponents pinned the capsule's own centring in px,
  // measured before it glided to its new width, and it came to rest off centre or past the screen's edge)
  // The feed scrolls under the bar (Max, Dec 27: "it must be scrollable. Improve also the default position ... changes are
  // not clear/visible until scrolling or background changes happen"). It opens with a light, detailed picture behind
  // the bar: clear glass, blur, tint and edge all show on it, which a dark or one-coloured one hid
  const glassBar = glassNavOn();
  // the page goes on under the navigation bar unless the Opaque style ends it above the bar (also under the glass capsule)
  const under = glassBar || (V("morphe_navigation_bar_style") !== "OPAQUE" && !V("morphe_hide_navigation_bar"));
  return `<div style="background:#0f0f0f;height:330px;position:relative;overflow:hidden">
    <div class="fitrow" style="display:flex;align-items:center;padding:6px 6px 6px 12px;gap:2px" data-proxy="morphe_toolbar_buttons_order">
      ${C("header_logo", `<div style="display:flex;align-items:center;gap:4px"><div style="width:28px;height:20px;border-radius:6px;background:${logoTile};display:grid;place-items:center">${I("play", "ico", 'style="width:14px;height:14px"')}</div><b style="font-size:17px;letter-spacing:-.4px">${logoTxt}</b></div>`)}
      <div style="flex:1"></div>
      ${toolbarButtons(true)}
    </div>
    <div class="inner-scroll" style="position:absolute;left:0;right:0;top:52px;bottom:${under || V("morphe_hide_navigation_bar") ? 0 : 52}px;overflow-y:auto;scrollbar-width:none">
    <div style="display:flex;gap:8px;padding:4px 12px 10px">${["All", "New to you", "Music"].map((t, i) => `<span class="chip" style="${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : ""}">${t}</span>`).join("")}</div>
    ${under ? meta(1) : ""}${[7, 0, 3, 5, 2, 4].map(i => thumb(i, "border-radius:0") + meta(i % VIDEOS.length)).join("")}<div style="height:72px"></div></div>
    ${C(PARTS.app.navBar, navBar(false), { also: "disable_icon_only_navigation_buttons", style: "position:absolute;left:0;right:0;bottom:0" + (glassBar ? ";width:fit-content;margin:0 auto" : "") })}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  SEARCH_GAP,
  badgeTint,
  barPaint,
  bendAs,
  contentW,
  glassAlpha,
  glassButton,
  glassCss,
  glassNavOn,
  glassPaint,
  glassRim,
  glassShape,
  headerLogo,
  liquid,
  liquidPaint,
  liquidTint,
  navBar,
  playerGlass,
  searchOrb,
  setNavBar,
  spacingNote,
  toolbarButtons,
  youIcon,
  youMoved,
};
expose({
  EDGE: () => EDGE,
  GLASS_AMBIENT: () => GLASS_AMBIENT,
  SEARCH_GAP: () => SEARCH_GAP,
  SPACING: () => SPACING,
  SWAP: () => SWAP,
  YOU_ALSO: () => YOU_ALSO,
  badgeTint: () => badgeTint,
  barPaint: () => barPaint,
  bendAs: () => bendAs,
  contentW: () => contentW,
  edgeNote: () => edgeNote,
  evenRim: () => evenRim,
  glassAlpha: () => glassAlpha,
  glassButton: () => glassButton,
  glassCss: () => glassCss,
  glassEven: () => glassEven,
  glassNavOn: () => glassNavOn,
  glassNum: () => glassNum,
  glassPaint: () => glassPaint,
  glassRim: () => glassRim,
  glassShape: () => glassShape,
  headerLogo: () => headerLogo,
  liquid: () => liquid,
  liquidPaint: () => liquidPaint,
  liquidTint: () => liquidTint,
  measure: () => measure,
  navBar: () => navBar,
  navSwapWas: () => navSwapWas,
  playerGlass: () => playerGlass,
  searchOrb: () => searchOrb,
  setNavBar: () => setNavBar,
  spacingNote: () => spacingNote,
  swapArrows: () => swapArrows,
  textW: () => textW,
  toolbarButtons: () => toolbarButtons,
  youIcon: () => youIcon,
  youMoved: () => youMoved,
}, { measure: v => (measure = v), navSwapWas: v => (navSwapWas = v) });
