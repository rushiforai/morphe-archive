"use strict";
// More of the comparison kit (round 9): the home feed and other screens' building blocks.
import "../demos/more.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, ART, AV, GROUPS, PREF, isHideKey, stockOf, MERGED, V } from "../core.js";
import { PARTS } from "../parts.js";
import { SWAP_KEY, BTNS, ADDS, inOrder } from "../btnorder.js";
import { feedCards, cardPaint } from "../scenes/feed.js";
import { barPaint, glassNavOn, liquid, liquidPaint, glassRim, glassShape, glassButton,
  headerLogo } from "../scenes/nav.js";
import { scen, storyKey, part7, device, devScale, scStretch, situation, later, at, fingerTo } from "./kit.js";
import { inVersion } from "./version.js";
import { MEMBERS, pageRows, bar7 } from "../demos/more.js";

// ------------------------------------------------------------------ round 9: scenario kit
// Small phone pages for settings that have no place in the live preview. Most are "remove this
// element" pages (hidePage), the rest are short stories with a finger, toasts and sheets.
const ico7 = (n, s = 8, c = "") => I(n, "ico", `style="width:${s}px;height:${s}px;flex:none;${c ? "fill:" + c : ""}"`);
// The top half of an upright phone's screen, drawn twice as large (the frame ends in a fade): for a story whose whole
// action is small and happens up there (Max, Dec 27: "should have half the screen shown, for the animation to be clearer")
const topHalf7 = inner => device("land", `<div style="position:absolute;left:0;top:0;width:92px;height:172px;transform:scale(2);transform-origin:0 0">${inner}</div>`, "height:124px;", "top");
// The buttons of the top bar or the navigation bar as the user's settings leave them (part7, kit.js), from the list a
// story asks for: icon names, [name, markup] for a bar's button drawn the story's way (with its label, say), or a
// button's own markup (it starts "<" and is kept as it is: the button the story acts on). One model for both bars,
// the one the live preview's bars and the two order settings use (BTNS, btnorder.js; Morphe's NavigationBarPatch,
// whose hooks act on every toolbar the app builds, not on one page):
// - a button a Hide setting hides is left out (Cast and the Companion button too, the toolbar's fixed parts);
// - Swap Create with Notifications trades the bell and the plus between the two bars;
// - the buttons Morphe adds (Show Search / Watch later / Settings button) join the app's main bars when they are on:
//   the navigation bar before You, the top bar that has the bell after its last button;
// - the saved order moves the buttons it names within the places they take.
// A button Morphe adds that the story lists itself is left alone: it is the story's own, or YouTube's (the You tab's gear).
// A look setting's value for the story that plays: its own is never applied (the story draws both of its sides itself)
const val7 = k => (k === storyKey() ? stockOf(k) : V(k));
const MOVE_YOU = "morphe_move_you_button_to_toolbar", NAV_ORDER = "morphe_navigation_buttons_order", TOOLBAR_ORDER = "morphe_toolbar_buttons_order";
const NAV7 = ["home", "shorts", "plus", "subs", "you"];
function barNow(orderKey, names, size = 8) {
  const nav = orderKey === NAV_ORDER, own = storyKey();
  const swap = !!val7(SWAP_KEY), btns = BTNS[orderKey](swap), [was, is] = nav ? ["plus", "bell"] : ["bell", "plus"];
  const short = k => k.replace(/^morphe_/, "");
  const parts = names.map(n => {
    let html; if (Array.isArray(n)) [n, html] = n;
    else if (/^</.test(n)) return [null, part7("", n)];
    // (YouTube's Settings button of the You tab: Morphe hides it only while a Settings button of its own is shown, NavigationBarPatch)
    if (n === "yougear") return [null, part7(V("morphe_show_toolbar_settings_button") || V("morphe_show_settings_button") && !V("morphe_hide_navigation_bar") || own === "morphe_hide_toolbar_settings_button" ? PARTS.you.gear : "", ico7("gear", size))];
    if (swap && n === was && !html) n = is;
    if (nav && n === "you" && !html && val7(MOVE_YOU)) return [null, ""]; // (You sits in the top bar instead, below)
    const b = btns.find(x => x[2] === n), s = b ? b[3] : !nav && PARTS.toolbar[n] && "morphe_" + PARTS.toolbar[n];
    // (a button Morphe adds that the story lists itself: its own, or YouTube's look-alike, so tagged as no setting's part)
    return [b ? b[0] : null, s && isHideKey(s) ? part7(short(s), html || ico7(tab7(n), size)) : b ? part7("", html || ico7(n, size)) : html || ico7(n, size)];
  });
  const named = names.map(n => (Array.isArray(n) ? n[0] : n));
  if (nav || named.includes("bell")) {
    const list = b => (MERGED[b[3]] || [])[0]; // (the list Morphe 2.9 made of the switch)
    const add = btns.filter(b => ADDS.test(b[3] || "") && b[3] !== own && (list(b) || 0) !== own && (PREF[b[3]] || PREF[list(b)]) && inVersion(b[3]) && V(b[3]) && !named.includes(b[2]))
      .map(b => [b[0], part7(short(b[3]), ico7(b[2], size))]);
    if (!nav && val7(MOVE_YOU) && !named.includes("you")) add.push([null, part7("", ico7(tab7("you"), size))]);
    parts.splice(nav ? Math.max(parts.length - 1, 0) : parts.length, 0, ...add);
  }
  const live = parts.filter(p => p[1]), out = live.map(p => p[1]);
  if (orderKey === own || !V(orderKey)) return out;
  const slots = live.map((p, i) => (p[0] ? i : -1)).filter(i => i >= 0), sorted = inOrder(orderKey, slots.map(i => live[i]));
  slots.forEach((i, n) => { out[i] = sorted[n]; });
  return out;
}
// Show the You tab as Library: its icon and its name. Hide navigation button labels: no names
const asLibrary7 = () => !!val7("morphe_hide_account_picture_as_library");
const tab7 = n => (n === "you" && asLibrary7() ? "vbooklib" : n);
const tabName7 = t => (val7("morphe_hide_navigation_button_labels") ? "" : t === "You" && asLibrary7() ? "Library" : t);
// How a story's navigation bar stands, as the live one does (scenes/nav.js): its style decides what shows behind it, Narrow
// navigation buttons draws the buttons together, and the glass bar floats as a capsule, as wide as its buttons. Its style
// attribute, for a bar h px tall. short: over a Short, where the style changes nothing; names: the buttons have their names.
function navBox7(h, { short, names, full, n = NAV7.length, css = "" } = {}) {
  const small = x => x.replace(/blur\(\d+px\)/g, "blur(3px)"), flex = "display:flex;align-items:center;justify-content:";
  if (glassNavOn()) {
    // shortcut: its size and bottom margin are left to the live preview, as the stories place things right above a bar h px
    // tall; change both when a story reads the bar's height. full: a story with nothing above the bar draws both. (Across, the phone's 86 px are 412 dp.)
    const g = glassShape(false, short), b = glassButton(Array(n).fill(names && tabName7("You") ? "Shorts" : ""), 412), up = full ? (g.under - 10) * 86 / 412 : 0, orb = full && orb7();
    if (full) h *= g.h / 52;
    return `data-snug="" style="${small(g.css)};position:absolute;left:0;right:${orb ? h : 0}px;bottom:${(1 + up).toFixed(1)}px;margin:0 auto;width:max-content;max-width:calc(100% - ${orb ? h + 6 : 6}px);height:${h - 2}px;border-width:.6px;border-radius:${((h - 2) * g.r / g.h).toFixed(1)}px;box-sizing:border-box;${flex}center;--nb:${Math.max(names ? 14 : 13, b.bw * 86 / 412).toFixed(1)}px;${css}"`;
  }
  const narrow = val7("morphe_narrow_navigation_buttons");
  return `${narrow ? 'data-snug="" ' : ""}style="position:absolute;left:0;right:0;bottom:0;height:${h}px;${short ? "background:#0f0f0f" : small(barPaint())};${flex}${narrow ? "center;--nb:13px" : "space-around"};${css}"`;
}
const top7 = (title = "YouTube", icons = ["cast", "bell", "search"]) => `<div style="display:flex;align-items:center;gap:5px;height:12px"><b style="font-size:7.5px;flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${title === "YouTube" ? headerLogo(val7("morphe_header_logo"))[0] : title}</b>${barNow(TOOLBAR_ORDER, icons).join("")}</div>`;
const row7 = (i, t, extra = "", sub = "") => `<div style="display:flex;gap:4px;align-items:center"><div style="width:30px;height:17px;border-radius:2px;background:${ART[i % ART.length]};flex:none;position:relative">${extra}</div><div style="min-width:0;flex:1"><div style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</div>${sub ? `<div style="font-size:5.5px;color:#aaa;line-height:1.15">${sub}</div>` : bar7(60, "#2a2a2a", 3)}</div></div>`;
// h: the thumbnail's height (CSS); a story about something drawn on the thumbnail passes a real 16:9 one
// end: what stands at the end of its title's line. Feed card layout draws it as the live feed does (scenes/feed.js)
function big7(i, t, extra = "", h = "height:38px", end = "") {
  const { cards, actions, glow } = feedCards(val7("morphe_feed_card_layout")), act = (n, w) => `<span style="display:flex;gap:1.5px;align-items:center">${ico7(n, 5)}${w}</span>`;
  return `<div${cards ? ` style="${cardPaint(glow, i)};border-radius:4px"` : ""}><div class="th7" style="${h};border-radius:${cards ? "4px 4px 0 0" : "3px"};background:${ART[i % ART.length]};position:relative">${extra}</div><div style="display:flex;gap:3px;margin-top:3px;align-items:center${cards ? ";padding:0 4px 4px" : ""}"><span style="width:9px;height:9px;border-radius:50%;background:${AV[i % AV.length]};flex:none"></span><span style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span>${end}</div>${actions ? `<div style="display:flex;gap:6px;padding:0 4px 4px 16px;font-size:5px">${act("like", "48K")}${act("comment", "341")}${act("save", "Save")}</div>` : ""}</div>`;
}
// A menu row's words wrap onto a second line when the phone is too narrow for them, as Android menus do:
// on one line they ran out past the phone's edge and were cut mid-word ("Allow ads on this cha").
// (a menu row's icon is no bar button: without a setting of its own, key, it is tagged as no setting's part)
const item7 = (icon, t, cls = "", key = "", lend) => part7(key, `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.15">${ico7(icon)}<span style="min-width:0;overflow-wrap:break-word">${t}</span></div>`, false, lend);
// menu7: a row of the player's settings menu, by its name in PARTS.menu. views7: a video's view count, after its channel
const menu7 = (n, t, cls, lend) => item7(n, t, cls, PARTS.menu[n], lend);
const views7 = (t, lend) => lend ? ` · ${part7(PARTS.feed.views, `<span>${t}</span>`, false, true)}` : part7(PARTS.feed.views, `<span> · ${t}</span>`);
// (.pl7: the words sit in the middle of the pill, by their letters, not their line box; the filter bars)
const chip7 = (t, hi) => `<span class="pl7" style="flex:none;padding:2px 5px;border-radius:5px;background:${hi ? "#f1f1f1" : "#272727"};color:${hi ? "#0f0f0f" : "#ddd"};font-size:6px">${t}</span>`;
const chips7 = (list) => `<div style="display:flex;gap:3px;overflow:hidden">${list.map((t, i) => chip7(t, i === 0)).join("")}</div>`;
const tgt7 = (html, w) => `<div class="tgt7${w ? " w7" : ""}">${html}</div>`;
// Morphe's settings as this editor redraws them (Max, Dec 9, Settings button action: "make it more obvious in the animation
// what is default and what is morphe settings ... "morphe" settings should show our redesign anyway. not the old format.
// applicable for any other animation where morphe settings are to be shown"): the menu's group cards, two by two, each
// with its icon and count in the left strip, its title and its screens, read from the editor's own GROUPS so the story
// follows the redesign. Its root carries .mrd7 (the engine's "Morphe page" rule looks for it). YouTube's own settings
// page stays YouTube's plain list (ytSettings7), so the two never look alike.
// (data-part="": a settings page's icons are no parts of YouTube's screen, part7 in kit.js)
function morpheMenu7(cls = "") {
  const count = g => g.tabs.reduce((n, [t]) => n + ((MEMBERS[t] && MEMBERS[t].live.length + MEMBERS[t].misc.length) || 0), 0);
  const card = g => `<div style="display:flex;border-radius:5px;background:#212121;overflow:hidden;min-height:44px"><div style="width:15px;flex:none;background:#2c2c2c;display:flex;flex-direction:column;align-items:center;justify-content:space-between;padding:3px 0">${ico7(g.icon, 7)}<b style="font-size:5px">${count(g) || ""}</b></div><div style="padding:3px 4px;min-width:0;display:grid;align-content:start;gap:1px"><b style="font-size:5.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${g.title}</b>${g.tabs.slice(0, 4).map(([, t]) => `<span style="font-size:4.5px;color:#aaa;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t.replace("&", " & ")}</span>`).join("")}</div></div>`;
  return `<div data-part="" class="mrd7 ${cls}" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-auto-rows:max-content;gap:4px;color:#eee;z-index:4"><div style="display:flex;gap:4px;align-items:center;height:12px">${ico7("back")}<b style="font-size:7.5px">Morphe</b></div><div style="display:grid;grid-template-columns:1fr 1fr;gap:3px">${GROUPS.map(card).join("")}</div></div>`;
}
// YouTube's own settings page: its plain list of rows under "Settings"
const YT_SETTINGS = [["gear", "General"], ["you", "Account"], ["play", "Autoplay"], ["tune", "Video quality preferences"], ["bell", "Notifications"], ["clock", "Manage all history"], ["lock", "Privacy"]];
const ytSettings7 = (cls = "") => `<div data-part="" class="yts7 ${cls}" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-auto-rows:max-content;gap:3px;font-size:6.5px;color:#ddd;z-index:4"><div style="display:flex;gap:4px;align-items:center;height:12px">${ico7("back")}<svg viewBox="0 0 20 14" style="width:10px;height:7px;flex:none"><rect width="20" height="14" rx="3.5" fill="#ff0033"/><path d="M8 4l5 3-5 3z" fill="#fff"/></svg><b style="font-size:7.5px">Settings</b></div>${YT_SETTINGS.map(([i, r]) => item7(i, r)).join("")}</div>`;
// A change to the whole screen in the middle of a story is never a cut (Max, Dec 9, Show SponsorBlock chapters: "suddenly
// changes preview in the middle of the preview ... this is a severe bug"; the engine's film check "cut" stops it): the
// screen as it is now is copied over the phone, the change is made under it, and the copy leaves. "slide": the next page
// or video comes in from the right while the old one goes left (the next video of a playlist playing); "fade": the old
// picture fades out (a menu closing, a dialog going away, a video tapped in Up next: YouTube swaps it in the same watch
// page, it never slides in sideways, Max Dec 9 on Restore old Cast behavior). el: the phone, or one part of its screen that changes on
// its own (the player, when the next video plays and the page under it stays).
const PAGE_TURN_MS = 320;
function pageTurn7(el, change, how = "slide", ms = PAGE_TURN_MS) {
  // the copy sits over el, beside it in its parent (never inside it: the story's own look-ups in el must not find the copy)
  const host = el.parentElement; if (getComputedStyle(host).position === "static") host.style.position = "relative";
  const ghost = el.cloneNode(true); ghost.classList.add("pt7"); ghost.removeAttribute("id");
  ghost.querySelectorAll(".finger, .waves").forEach(e => e.remove()); ghost.querySelectorAll("[id]").forEach(e => e.removeAttribute("id"));
  Object.assign(ghost.style, { position: "absolute", left: el.offsetLeft + "px", top: el.offsetTop + "px", width: el.offsetWidth + "px", height: el.offsetHeight + "px",
    boxSizing: "border-box", margin: "0", zIndex: "7", pointerEvents: "none", transition: "none", overflow: "hidden" });
  el.after(ghost);
  change();
  const d = Math.round(ms * scStretch), ease = "cubic-bezier(.4, 0, .2, 1)", moving = c => !c.matches(".waves, .finger");
  let a;
  if (how === "fade") a = ghost.animate([{ opacity: 1 }, { opacity: 0 }], { duration: d, easing: ease, fill: "forwards" });
  else {
    // the old page goes left, cut at el's own edge, and the new one comes in from the right
    a = ghost.animate([{ transform: "none", clipPath: "inset(0 0 0 0)" }, { transform: "translateX(-100%)", clipPath: "inset(0 0 0 100%)" }], { duration: d, easing: ease, fill: "forwards" });
    [...el.children].filter(moving).forEach(c => c.animate([{ transform: "translateX(100%)" }, { transform: "none" }], { duration: d, easing: ease, composite: "add" }));
  }
  a.onfinish = () => ghost.remove();
  return ghost;
}
// A Short filling the phone: video, its channel line at the bottom and the action column on the right.
// Messages on it go in the free middle, never over the channel line at the bottom.
// A swipe to the next Short (shared): the one on screen slides up while the next slides in under the
// finger, together, as in the app. The next one used to pop in only after the screen had gone black,
// which read as the picture being replaced. What belongs to a Short (its speed readout, a LIVE badge)
// is drawn inside it (inner), so it leaves and arrives with its Short: a readout that stayed in place
// showed the old Short's value on the new one until its text was changed.
// ui: the next page is a Short with the Shorts screen drawn on it (its number picks its channel and counts), or false
// for a page that is not a Short (a post, the "Recommendations are off" page), drawn by inner alone.
let shortN = 1;
function swipeShort7(dev, art, ms = 400, inner = "", ui = shortN++) {
  const cur = dev.querySelector(".sv7"); if (!cur) return null;
  const nx = cur.cloneNode(false); nx.style.transition = "none"; nx.style.background = art; nx.style.transform = "translateY(100%)"; nx.innerHTML = (ui === false ? "" : shortUI7(ui)) + inner;
  cur.after(nx); void nx.offsetWidth;
  const d = Math.round(ms * scStretch);
  [cur, nx].forEach(e => { e.style.transition = `transform ${d}ms var(--ease)`; });
  cur.style.transform = "translateY(-100%)"; nx.style.transform = "none";
  later(() => cur.remove(), d + 50);
  return nx;
}
// The Shorts screen (shared by every Shorts story; New tab review, Dec 8: "introduce more typical shorts video UI demo
// icons, the screens are empty but that's not how it usually appears"): search and menu at the top, the action column
// (like with its count, dislike, comments with their count, share, remix, the sound's disc), the channel with Subscribe,
// the title, the sound line and the progress line. Drawn on each Short so it leaves and arrives with it; the
// navigation bar stays below (shortsNav7), so the Short's own parts keep 18 px above the bottom (--sb: more where a
// bar of YouTube's own sits above the navigation bar, the incognito bar).
// A Short's action button drawn by hand, with the setting that hides it (PARTS.short, parts.js; Dislike has none)
const sb7 = (n, s, c) => part7(PARTS.short[n] || "", ico7(n, s, c));
const SHORTS7 = [["fjordtimber", "Tiny cabin tour", "12K", "341", 2], ["pocketscience", "Why ice is slippery", "8.4K", "120", 1], ["tinykitchen", "Tiny pancakes for breakfast", "21K", "512", 4], ["nightrails", "Night train to Bodø", "5.1K", "88", 3], ["roofday", "Roof day!", "9.9K", "230", 0]];
function shortUI7(n = 0) {
  const [h, t, likes, cm, av] = SHORTS7[Math.abs(n) % SHORTS7.length];
  // Hide action button labels: the words go, the counts stay, and the buttons sit closer together (scenes/shorts.js)
  const noWords = !!val7("morphe_hide_shorts_action_button_labels");
  const act = (icon, label, cls = "") => { const key = PARTS.short[icon] || ""; const h = `<span class="${cls}" style="display:grid;justify-items:center;gap:1px;font-size:4.5px;color:#fff;text-shadow:0 0 2px rgba(0,0,0,.6)"><i style="display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.25)">${ico7(icon, 7)}</i>${noWords && !/\d/.test(label) ? "" : label}</span>`; return part7(key, h); };
  return `<div class="su7" style="position:absolute;inset:0;pointer-events:none;font-size:6px;color:#fff">
  ${part7(PARTS.short.header, `<div style="position:absolute;right:4px;top:4px;display:flex;gap:5px">${part7("", ico7("search", 7))}${part7("", ico7("more", 7))}</div>`)}
  <div class="sca7" style="position:absolute;right:3px;bottom:calc(var(--sb, 18px) + 4px);display:grid;gap:${noWords ? 2 : 3.5}px;justify-items:center">${act("like", likes)}${act("dislike", "Dislike")}${act("comment", cm)}${act("share", "Share", "shr7")}${act("remix", "Remix")}${part7(PARTS.short.sound, `<i style="width:9px;height:9px;border-radius:2px;border:1px solid #fff;background:${ART[(av + 3) % ART.length]}"></i>`)}</div>
  <div style="position:absolute;left:5px;right:21px;bottom:calc(var(--sb, 18px) + 4px);display:grid;grid-template-columns:minmax(0,1fr);gap:2px;text-shadow:0 0 2px rgba(0,0,0,.6)">
    ${part7(PARTS.short.channel, `<div style="display:flex;gap:3px;align-items:center"><span style="width:8px;height:8px;border-radius:50%;background:${AV[av % AV.length]};flex:none"></span><b style="font-size:5.5px;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">@${h}</b>${part7(PARTS.short.subscribe, `<span style="flex:none;padding:.5px 2px;border-radius:5px;background:#fff;color:#0f0f0f;font-size:4px;font-weight:600">Subscribe</span>`)}</div>`)}
    ${part7(PARTS.short.title, `<div style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</div>`)}
    ${part7(PARTS.short.soundLabel, `<div style="display:flex;gap:2px;align-items:center;font-size:4.5px;color:#ddd;white-space:nowrap;overflow:hidden">${ico7("music", 5)}<span style="overflow:hidden;text-overflow:ellipsis">Original sound · ${h}</span></div>`)}</div>
  <i style="position:absolute;left:0;bottom:calc(var(--sb, 18px) - 1px);height:1px;width:34%;background:#ff0033"></i></div>`;
}
// (the bar keeps its place unseen when a setting hides it: the Short's own parts drop to the bottom, --sb in motion.css)
const shortsNav7 = () => part7(PARTS.short.navBar, `<div ${navBox7(16, { short: true, css: "z-index:2" })}>${barNow(NAV_ORDER, NAV7).join("")}</div>`, true);
// a Short that swipes (.sv7), with the Shorts screen on it
const sv7 = (art, n = 0, inner = "") => `<div class="sv7" style="position:absolute;inset:0;background:${art};transition:transform .4s var(--ease)">${shortUI7(n)}${inner}</div>`;
const short7 = (art, inner = "") => `<div class="pg7" style="position:absolute;inset:0"><div style="position:absolute;inset:0;background:${ART[art]};transition:background .3s"></div>${shortUI7(art)}${shortsNav7()}${inner}</div>`;
// tabs: an icon name, or a button's own markup. A story that draws a button of its own acts on the bar, so the bar is
// lent to it when the settings hide it; else a hidden bar keeps its place unseen (steps look it up).
// full: the glass bar in its own height, bottom margin and with Liquid glass's search button beside it (navBox7)
const orb7 = () => glassNavOn() && liquid("navigation_bar") && !!V("morphe_liquid_glass_detached_search");
const nav7 = (tabs = NAV7, full = false) => {
  const btns = barNow(NAV_ORDER, tabs), d = full && orb7() ? 16 * glassShape(false).h / 52 - 2 : 0;
  const orb = d ? `<span class="orb7" style="position:absolute;left:calc(100% + 2px);top:-.6px;width:${d}px;height:${d}px;border-radius:50%;box-sizing:border-box;display:grid;place-items:center;${liquidPaint(glassRim())}">${ico7("search", 7)}</span>` : "";
  return part7(PARTS.app.navBar, `<div ${navBox7(16, { n: btns.length, full })}>${btns.join("")}${orb}</div>`, true, tabs.some(n => /^</.test(n)));
};
const sheetRows = (rows) => rows.map(r => typeof r === "string" ? `<div>${r}</div>` : item7(r[0], r[1])).join("");
function x7(dev, el) {
  const k = devScale(dev), d = dev.getBoundingClientRect(), r0 = el.getBoundingClientRect();
  const r = { left: (r0.left - d.left) / k, top: (r0.top - d.top) / k, width: r0.width / k, height: r0.height / k }, s = Math.min(r.width, r.height, 22) + 6;
  dev.insertAdjacentHTML("beforeend", `<div class="x7" style="left:${r.left + r.width / 2 - s / 2 - 3}px;top:${r.top + r.height / 2 - s / 2 - 3}px;width:${s}px;height:${s}px">${ico7("close", s, "#ff0033")}</div>`);
  return dev.lastElementChild;
}
// the X blinks once it is in, so the eye finds it (Series in navigation bar, Hide side), and keeps
// blinking until the round ends (Search comments; the next round draws the phones again)
const flashX7 = x => x && x.animate([{ opacity: 1 }, { opacity: .15, offset: .5 }, { opacity: 1 }], { duration: 460 * scStretch, delay: 320, iterations: Infinity, easing: "ease-in-out" });
function clock7(dev, label) {
  dev.insertAdjacentHTML("beforeend", `<div class="clock7"><div class="face"><i class="h"></i><i class="m"></i></div><span>${label}</span></div>`);
  return dev.querySelector(".clock7");
}
function check7(dev, text, ok = true) { dev.insertAdjacentHTML("beforeend", `<div class="check7 ${ok ? "ok" : "no"}">${ico7(ok ? "toggle" : "close", 9, ok ? "#4caf50" : "#ff0033")}<span>${text}</span></div>`); }
// The finger goes to a part of the phone (its middle, or a point inside it given as fractions).
// A part's flash (flash7: two pulses of a blue ring) settles as the finger is sent to it: the second pulse landed
// with the tap and read as a double tap (Download post images).
function calmFlash(el) {
  const dev = el.closest(".dev"); if (!dev) return;
  dev.querySelectorAll("*").forEach(x => {
    const a = x._flash7; if (!a || a.playState !== "running" || !(x.contains(el) || el.contains(x))) return;
    const cs = getComputedStyle(x), from = { boxShadow: cs.boxShadow };
    a.cancel(); x._flash7 = x.animate([from, { boxShadow: from.boxShadow.replace(/rgba?\([^)]*\)/, "rgba(62,166,255,0)") }], { duration: 160, easing: "ease-out" });
    // the pulse's growth (its own animation, added onto the part's moves: flash7) eases back from where it is
    const g = x._flash7s, o = x._flash7k;
    if (g && o && g.playState === "running") {
      const p = g.effect.getComputedTiming().progress || 0, q = (p * 4) % 2, now = 1 + (o.big - 1) * (q <= 1 ? q : 2 - q);
      g.cancel(); const k = v => o.moved ? { transform: `scale(${v})` } : { scale: v };
      x._flash7s = x.animate([k(now), k(1)], { duration: 160, easing: "ease-out", composite: o.moved ? "add" : "replace" });
    }
  });
}
function fingerOn(dev, f, el, fx = .5, fy = .5, ms = 0) {
  if (!el || !f) return;
  calmFlash(el);
  const k = devScale(dev), d = dev.getBoundingClientRect(), r = el.getBoundingClientRect();
  fingerTo(f, (r.left - d.left + r.width * fx) / k - dev.clientLeft, (r.top - d.top + r.height * fy) / k - dev.clientTop, ms);
}
// Every "mark, then remove" story (a part of the page outlined in red, then folded away) runs on one
// clock, so all of them change speed together (30% faster than the 350 / 1050 / 1700 ms
// they had). The fold itself is .tgt7's transition (motion.css), sped up the same way.
// A part that fills the phone up to its edges (a scrim, a gradient) has its red outline drawn inside
// itself: drawn outside, the phone cut off all but one side, which read as a stray red line across the
// video (Tap and hold gradient).
function atEdges7(e) {
  const d = e.closest(".dev"); if (!d) return false;
  const r = e.getBoundingClientRect(), o = d.getBoundingClientRect(), s = o.width / (d.offsetWidth || 1), c = d.clientLeft * s, k = 2.5 * s;
  return [r.left - o.left - c < k, o.right - c - r.right < k, r.top - o.top - c < k, o.bottom - c - r.bottom < k].filter(Boolean).length >= 2;
}
// No wait before a part goes, as the main preview hides a part on a toggle (select.js unghost: it folds away at once
// while its outline fades): the outline comes on with the phone and the part starts folding a frame later, in every
// outline-then-remove story (Channel tab filter, "why is there a delay at all? remove it, this is not how
// other UI element toggles work in other screens. copy the behaviour"; it was 150 / 450 ms, before that 245 / 735)
const MARK_T = { mark: 0, gone: 40, unmark: 360 };
function markGone(targets, remove, o = {}) {
  const t = [...targets];
  at(MARK_T.mark, () => t.forEach(e => { e.classList.remove("instant7"); if (o.reveal) e.classList.remove("gone7"); e.classList.toggle("in7", atEdges7(e)); e.classList.add("mark7"); }));
  at(MARK_T.gone, () => { if (remove) t.forEach(e => e.classList.add("gone7")); if (o.then) o.then(); });
  at(MARK_T.unmark, () => t.forEach(e => e.classList.remove("mark7")));
}
// A page where one element (class tgt7) is removed when the setting is on (or added, with invert).
function hidePage(sec, key, sit, page, o = {}) {
  scen(sec, key, (box, on) => {
    situation(sit);
    const pg = typeof page === "function" ? page() : page; // a page drawn from the settings now (Keyword filter: the typed keyword)
    box.innerHTML = device(o.dev || "port", (o.raw ? pg : pageRows(pg)) + (o.nav ? nav7(o.nav === true ? undefined : o.nav) : ""));
    const dev = box.querySelector(".dev"), t = [...dev.querySelectorAll(".tgt7")];
    t.forEach(e => { e.dataset.own = storyKey(); }); // the part this setting hides, for the engine's inventory
    const show = o.invert ? on : !on;
    if (o.invert) t.forEach(e => e.classList.add("gone7", "instant7"));
    markGone(t, !o.invert && !show, { reveal: o.invert && show });
    // no caption: "Removed" / "Shown (stock)" only repeated the Hide / Show label above each phone,
    // and the marked part disappearing shows it; the phones get that room instead
    return "";
  });
}
const feed7 = (inner, title = "YouTube") => top7(title) + part7(PARTS.feed.chips, chips7(["All", "Music", "Live", "Gaming"])) + inner;
const search7 = (q, inner) => `<div style="display:flex;gap:4px;align-items:center">${ico7("back")}<div style="flex:1;min-width:0;height:11px;border-radius:6px;background:#272727;font-size:6.5px;line-height:11px;padding:0 5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${q}</div>${part7(PARTS.toolbar.mic, ico7("mic"))}</div>` + inner;
const you7 = (inner) => top7("You", ["cast", "search", "yougear"]) + `<div style="display:flex;gap:5px;align-items:center"><span style="width:18px;height:18px;border-radius:50%;background:${AV[1]};flex:none"></span><div><b style="font-size:7.5px">Kari N.</b><div style="font-size:5.5px;color:#aaa">@kari · View channel</div></div></div>` + inner;
// A button of the player drawn in a story (Captions, Settings, Cast, Fullscreen, Collapse): it follows the setting that
// hides it, as the live player's buttons do (scenes/player.js). lend: the story acts on this button (part7, kit.js).
const pb7 = (n, s, c, lend) => part7(PARTS.player[n] || "", ico7(n, s, c), false, lend);
const player7 = (i = 3, inner = "") => `<div class="plv7" style="height:52px;border-radius:2px;background:${ART[i]};position:relative;margin:-6px -6px 0">${inner}</div>`;
// Under a video, as the live watch page has it (stories/watch.js). next7: a video that comes next. acts7: the action bar,
// its buttons as [name in PARTS.watch, markup]; lend: the name of the button the story acts on (part7, kit.js).
// Video action bar layout: Two rows and Minimal have the channel and its Subscribe button in a row above the buttons (chan7;
// chan false: the story draws its own), and Minimal's buttons are an icon above its text, those it has no room for in More.
const next7 = (i, t) => part7(PARTS.watch.related, row7(i, t));
const chan7 = (i, name) => part7(PARTS.watch.channel, `<div style="display:flex;gap:4px;align-items:center;overflow:hidden"><span style="width:12px;height:12px;border-radius:50%;background:${AV[i]};flex:none"></span><span style="font-size:6px;flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${name}</span>${part7(PARTS.watch.subscribe, `<span style="padding:2px 5px;border-radius:7px;background:#f1f1f1;color:#000;font-size:5.5px">Subscribe</span>`)}</div>`);
function acts7(btns, lend, chan = true) {
  const layout = val7("morphe_video_action_bar_layout"), min = layout === "MINIMAL";
  if (min) {
    const kept = btns.filter(([n]) => n === lend || /^(like|share|save)$/.test(n)).map(([n, html]) => [n, /<svg/.test(html) ? html : html.replace("👍 ", "").replace(">", `>${ico7(n, 7)}`)]);
    btns = btns.length > 1 ? [...kept, ["moreh", `<span>${ico7("moreh", 7)}More</span>`]] : kept;
  }
  return (chan && (min || layout === "CLASSIC_TWO_ROWS") ? chan7(0, "Fjord & Timber") : "")
    + part7(PARTS.watch.bar, `<div${min ? ' class="min7"' : ""} style="display:flex;gap:3px;overflow:hidden">${btns.map(([n, html]) => part7(PARTS.watch[n], html, false, n === lend)).join("")}</div>`, false, !!lend);
}
const chat7 = (rows) => rows.map(([c, n, t]) => `<div style="display:flex;gap:3px;font-size:6px;line-height:1.3"><span style="width:7px;height:7px;border-radius:50%;background:${AV[c]};flex:none"></span><span><b style="color:#aaa">${n}</b> ${t}</span></div>`).join("");
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ico7, topHalf7, NAV_ORDER, NAV7, barNow, tab7, tabName7, navBox7, top7, row7, big7, item7, menu7, views7,
  chip7, chips7, tgt7, morpheMenu7, ytSettings7, pageTurn7, swipeShort7, sb7, shortUI7, shortsNav7, sv7, short7, nav7,
  sheetRows, x7, flashX7, clock7, check7, fingerOn, MARK_T, markGone, hidePage, feed7, search7, you7, pb7, player7,
  next7, acts7, chat7 };
expose({ ico7: () => ico7, topHalf7: () => topHalf7, val7: () => val7, MOVE_YOU: () => MOVE_YOU,
  NAV_ORDER: () => NAV_ORDER, TOOLBAR_ORDER: () => TOOLBAR_ORDER, NAV7: () => NAV7, barNow: () => barNow,
  asLibrary7: () => asLibrary7, tab7: () => tab7, tabName7: () => tabName7, navBox7: () => navBox7, top7: () => top7,
  row7: () => row7, big7: () => big7, item7: () => item7, menu7: () => menu7, views7: () => views7, chip7: () => chip7,
  chips7: () => chips7, tgt7: () => tgt7, morpheMenu7: () => morpheMenu7, YT_SETTINGS: () => YT_SETTINGS,
  ytSettings7: () => ytSettings7, PAGE_TURN_MS: () => PAGE_TURN_MS, pageTurn7: () => pageTurn7, shortN: () => shortN,
  swipeShort7: () => swipeShort7, sb7: () => sb7, SHORTS7: () => SHORTS7, shortUI7: () => shortUI7,
  shortsNav7: () => shortsNav7, sv7: () => sv7, short7: () => short7, orb7: () => orb7, nav7: () => nav7,
  sheetRows: () => sheetRows, x7: () => x7, flashX7: () => flashX7, clock7: () => clock7, check7: () => check7,
  calmFlash: () => calmFlash, fingerOn: () => fingerOn, atEdges7: () => atEdges7, MARK_T: () => MARK_T,
  markGone: () => markGone, hidePage: () => hidePage, feed7: () => feed7, search7: () => search7, you7: () => you7,
  pb7: () => pb7, player7: () => player7, next7: () => next7, chan7: () => chan7, acts7: () => acts7,
  chat7: () => chat7 },
  { barNow: v => (barNow = v), navBox7: v => (navBox7 = v), big7: v => (big7 = v), morpheMenu7: v => (morpheMenu7 = v),
  pageTurn7: v => (pageTurn7 = v), shortN: v => (shortN = v), swipeShort7: v => (swipeShort7 = v),
  shortUI7: v => (shortUI7 = v), x7: v => (x7 = v), clock7: v => (clock7 = v), check7: v => (check7 = v),
  calmFlash: v => (calmFlash = v), fingerOn: v => (fingerOn = v), atEdges7: v => (atEdges7 = v),
  markGone: v => (markGone = v), hidePage: v => (hidePage = v), acts7: v => (acts7 = v) });
