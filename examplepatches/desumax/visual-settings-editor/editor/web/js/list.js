"use strict";
// Rendering the settings list and tabs, search, and the restart prompt.
import "./stories/ryd.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose } from "./env.js";
import { TEXT, textOf } from "./text-plan.js";
import { hook } from "./hooks.js";
import { $, textSwap, rowTexts, swapRowTexts, paint } from "./dom.js";
import { motion } from "./motion.js";
import { P, I, esc, SECTIONS, GROUPS, grouped, groupOf, tabsOf, A, isNewKey, isNewVal, NEW_TAG, KIND_NAME, section,
  mode, PREF, selected, CAT, changedPrefs, state, setPref, setPrefs, ghosts, NEEDS, LS, store, defaults, changedOnly,
  stockOf, V, shown, SHOWS_NOTHING_UNLESS, parentsOk, classicParentsOk, title, design, cleanOf, shownTitle, stateWord,
  cleanBroken, NEG_WORD, OFF_CHOICE, ROW_TOGGLES, toggleHTML, tapFeel } from "./core.js";
import { ORDER_KEYS, defaultOrderList, orderList } from "./btnorder.js";
import { SCENES } from "./scenes/shared.js";
import { pickerOpen, fading, baseline, setPickerOpen, setReturnTo, setBaseline } from "./scenes/sections.js";
import { flySub } from "./scenes/extras.js";
import { SCN } from "./stories/kit.js";
import { previewIsTablet, needsTablet, offDevice, evalRule, inYtVersion, inVersion, deviceWhy, ruleVal, OFF_LIST,
  entriesFor, coerceVal } from "./stories/version.js";
import { sbColor, inkOn } from "./stories/sponsorblock.js";
import { stopScenario } from "./stories/section-order.js";
import { stopDemo } from "./demos/engine.js";
import { DEMOS, LIVE_HUD, isAnimated } from "./demos/gestures.js";
import { MEMBERS } from "./demos/more.js";
import { buildMembers, DIRECT_PARENT, KIDS, PARENT_OF, kidVisible, sectionKeys, sectionOf,
  placeLabel } from "./stories/members.js";
import { snack, PROXY_K, touchSel, afterBusy, fitSums, fitRing, watchRing, wakeRings,
  scrollRowIntoView } from "./interactions.js";
import { select, sizeAnim, afterChange, ensureMod, coerce, goToSetting } from "./select.js";
import { press, LONG, kbPredict, typeNow, liveDrop, colorLive, askEditorOff, askOrderReset,
  wheelHTML } from "./press.js";
import { theme, UI_DESIGNS, glassTier, glassForced, GLASS_TIER_NAMES, uiOff, layoutPos, lensMap, lensInstance,
  LENS_MOTION, glassOwns, glassPlain, motionLensOK, glassSample, applyAppColors, applyLayout } from "./layout.js";
import { liquidGlide } from "./liquid.js";

// ------------------------------------------------------------------ rendering
// The settings list's own paint (Nov 23 evening): the same steps as paint(), but a card whose markup is the
// same as last time, and that nothing has touched since it was drawn, stays where it is. A tap used to
// replace every card of the screen and lay all of them out again (most of a redraw's time); now only the
// cards that changed are new, and the rest keep their layout, their focus and their running state.
// A card = a row, or a parent with its sub-options, directly inside a .group (the swipe zones block is put
// together from its rows after each draw, so those few are always new).
// A card is kept only when all of this holds, otherwise it is drawn new exactly as before:
//   - the list showed this same screen (not search results, not another tab);
//   - its new markup equals the markup it was made from (__src), so every value it shows is unchanged;
//   - nothing changed it after it settled: no class, attribute, style or child (listSeen, a mutation
//     observer), and nothing in it is animating. A selection, a flash, a fold or a glide touches it;
//   - it holds no locked setting (those are hidden, shown and unlocked by steps that expect a new card).
// Headings are always new (they are tiny, and fold by their own rules). Returns the new cards: the steps
// that only measure what was just drawn (fitOpts, fitSums) go over those alone.
const listTouched = new Set();
const cardOf = n => { let e = n.nodeType === 1 ? n : n.parentElement; while (e && e.__src === undefined) e = e.parentElement; return e || null; };
// (an attribute that ends where it started is no change: classList.remove of a class the card does not have, or a
// grid reset and set to the same columns, still writes a record; counted, every card in a sub-option box was drawn
// new at each tap, Max, Dec 2: the list flashed when a Swipe gesture was changed)
const listNote = recs => {
  const first = new Map();
  recs.forEach(r => {
    if (r.type !== "attributes") { const c = cardOf(r.target); if (c) listTouched.add(c); return; }
    let m = first.get(r.target); if (!m) first.set(r.target, m = new Map());
    if (!m.has(r.attributeName)) m.set(r.attributeName, r.oldValue);
  });
  first.forEach((m, t) => { for (const [a, was] of m) if (t.getAttribute(a) !== was) { const c = cardOf(t); if (c) listTouched.add(c); return; } });
};
// one-line titles are measured again a frame after anything in the list changed (a selection can change a
// card's width); only a title whose fit changed gets its class changed
let fitLinesRaf = 0;
// (not what the press glass writes: it draws, every frame of a press, and the title under it was fitted again every
// frame, moving the part the glass was drawn over: glassOwns)
const listSeen = new MutationObserver(recs => { recs = recs.filter(r => !glassOwns(r)); if (!recs.length) return; listNote(recs); if (!fitLinesRaf) fitLinesRaf = requestAnimationFrame(() => { fitLinesRaf = 0; if (typeof fitLines === "function") listQuiet(() => fitLines($("list"))); }); });
listSeen.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true });
// A card that stops being the selected one fades its tint out (Max, Dec 1: the selection colour popped in and out):
// .selout keeps the selected look while --sel eases to 0 (list.css), whether the class was taken off the card or the
// card was drawn again without it (paintList)
const SEL_FADE_MS = 120;
function selOut(r) { r.classList.add("selout"); clearTimeout(r._selOut); r._selOut = setTimeout(() => r.classList.remove("selout"), SEL_FADE_MS + 40); }
const selSeen = new MutationObserver(recs => recs.forEach(m => { const e = m.target; if (e.classList.contains("row") && !e.classList.contains("sel") && /(^| )sel( |$)/.test(m.oldValue || "")) selOut(e); }));
selSeen.observe($("list"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
// a step that only finishes how new cards are drawn (fitting pills, clamping descriptions): what it sets is
// part of the card as drawn, not a change to it; anything noticed before it still counts
function listQuiet(fn) { listNote(listSeen.takeRecords().filter(r => !glassOwns(r))); const r = fn(); listSeen.takeRecords(); return r; }
// renderList hands over the screen in pieces, so an unchanged card is recognised from its text alone and is
// neither parsed nor compared in the page: a heading's markup, or a group as an array of its cards' markup.
const cardKey = e => e.matches(".unit") ? "u:" + (e.firstElementChild?.dataset.row || "") : e.matches(".shared") ? "s:" + (e.querySelector(".row")?.dataset.row || "") : e.dataset.row ? "r:" + e.dataset.row : e.dataset.h !== undefined ? "h:" + e.dataset.h : e.className;
const srcKey = t => { const r = /data-row="([^"]+)"/.exec(t); if (r) return (t.startsWith('<div class="unit"') ? "u:" : t.startsWith('<div class="shared"') ? "s:" : "r:") + r[1]; const h = /data-h="([^"]*)"/.exec(t); return h ? "h:" + h[1] : t.slice(0, 48); };
const lockedCard = c => c.matches(".row.dis") || (c.matches(".unit") && !!c.firstElementChild?.matches(".dis"));
// Max, Dec 3 ("I don't understand why there are dropped frames at all", even on the low-end opening): a card tapped
// in the menu drew its whole screen in the tap, and the page laid out the whole list several times (the draw, fitting
// the pills, the descriptions, the growth's first measure) before the growth's first frame: Feed about 250 ms of
// script and layout in the tap at a quarter of the speed (headless, CPU 4x: over 1 s), every frame in it dropped,
// whatever the opening level. The growth shows only the screen's first page, so the screen is drawn only that far
// in the tap: the parts below wait undrawn (growwait: no layout, no paint) and are drawn when the growth ends.
let growArm = 0, growHeld = null, growTrimAt = 0;
// the next draw of a new screen (a card's tap, in this task) lays out only parts that start above limit px
// The screen already drawn (the card of the screen shown last: it is not drawn again) waits below its first page too:
// laid out already, its places are all read first, then the parts below are marked (one layout, none after).
function growWaitArm(limit) {
  growArm = limit; setTimeout(() => { growArm = 0; }, 0);
  const list = $("list"); if (growHeld || !list.firstElementChild) return;
  const out = growBelow(list, limit);
  if (out.length) growKeep(out);
}
// the laid-out parts that start at or below limit wait (a group running past it, card by card): one layout read
function growBelow(list, limit) {
  const ct = $("content"), out = [], walk = box => { for (const el of box.children) { if (el.classList.contains("growwait")) continue; const p = layoutPos(el, ct), hh = el.offsetHeight; if (!p || !hh) continue;
    if (p.y >= limit) out.push(el); else if (el.classList.contains("group") && p.y + hh > limit) walk(el); } };
  walk(list); out.forEach(el => el.classList.add("growwait"));
  return out;
}
function growHold(list, limit) {
  const ct = $("content"), top = el => (layoutPos(el, ct) || { y: 0 }).y;
  const wait = el => el.classList.add("growwait"), go = el => el.classList.remove("growwait");
  // in order, one part at a time: each part is laid out alone (the ones after it wait), until one starts past limit;
  // a group running past it is filled the same way, card by card
  const fill = items => {
    items.forEach(wait);
    for (let i = 0; i < items.length; i++) {
      const el = items[i], grp = el.classList.contains("group"), kids = grp ? [...el.children] : null;
      if (grp) kids.forEach(wait);
      go(el);
      if (top(el) >= limit) { wait(el); if (grp) kids.forEach(go); return true; }
      if (grp && fill(kids)) return true;
    }
    return false;
  };
  fill([...list.children]);
  const out = [...list.querySelectorAll(".growwait")]; if (out.length) growKeep(out);
}
// fitting the first page after the draw (pills in columns, descriptions, title lines) can make it taller: parts it
// pushed past the first page wait too (Dec 4: Player's Controls tab, two cards laid out at 794 and 903 px went to 994
// and 1274 px while the card grew)
function growTrim(list) {
  const limit = growTrimAt; growTrimAt = 0; if (!limit) return;
  const more = growBelow(list, limit); if (more.length) growKeep([...(growHeld || []), ...more]);
}
function growKeep(els) { growHeld = els; setTimeout(() => { if (growHeld === els) growRelease(); }, 2000); } // (drawn at the latest then)
// the parts that waited are drawn, and fitted as every drawn card is (pills, descriptions, title lines)
function growRelease() {
  const els = growHeld; growHeld = null; if (!els) return;
  els.forEach(el => el.classList.remove("growwait"));
  listQuiet(() => { fitOpts(els); fitSums(els); fitLines($("list")); });
}
function paintList(list, parts, ...marks) {
  const same = list.__cards === true && list.dataset.view === section;
  if (same) growRelease(); else growHeld = null; // (a draw while parts still wait: they are drawn first, unless all goes)
  listNote(listSeen.takeRecords());
  if (same) list.getAnimations({ subtree: true }).forEach(a => { const t = a.effect && a.effect.target, c = t && cardOf(t); if (c) listTouched.add(c); });
  else list.textContent = "";
  const fresh = [], tpl = document.createElement("template");
  const make = t => { tpl.innerHTML = t; const n = tpl.content.firstElementChild; n.__src = t; n.classList.add("painting"); fresh.push(n); return n; };
  const isGroup = e => e.classList.contains("group");
  // one level: what left the screen goes, what is unchanged stays, the rest is made new in its place
  const walk = (box, items, keep) => {
    const keys = new Set(items.map(t => Array.isArray(t) ? "" : srcKey(t)));
    let cur = box.firstElementChild;
    for (const t of items) {
      while (cur && !isGroup(cur) && !keys.has(cardKey(cur))) { const nx = cur.nextElementSibling; cur.remove(); cur = nx; }
      if (Array.isArray(t)) {
        if (cur && isGroup(cur)) { walk(cur, t, true); cur = cur.nextElementSibling; }
        else { const g = document.createElement("div"); g.className = "group"; t.forEach(c => g.appendChild(make(c))); box.insertBefore(g, cur); }
        continue;
      }
      if (keep && cur && cur.__src === t && !listTouched.has(cur) && !lockedCard(cur) && !cur.matches(".subhead")) { cur = cur.nextElementSibling; continue; } // kept
      const n = make(t);
      if (cur && !isGroup(cur) && cardKey(cur) === cardKey(n)) {
        const nx = cur.nextElementSibling, was = (cur.matches(".row.sel") ? [cur] : [...cur.querySelectorAll(".row.sel")]).map(r => r.dataset.row);
        cur.replaceWith(n); cur = nx;
        was.forEach(k => { const r = n.matches(`.row[data-row="${k}"]`) ? n : n.querySelector(`.row[data-row="${k}"]`); if (r && !r.classList.contains("sel")) selOut(r); }); // (its tint fades out)
      } else box.insertBefore(n, cur);
    }
    while (cur) { const nx = cur.nextElementSibling; cur.remove(); cur = nx; }
  };
  walk(list, parts, false);
  const held = growArm && !same ? growArm : 0;
  if (held) growHold(list, held);
  growArm = 0;
  for (const m of marks) m(list);
  void list.offsetHeight;
  fresh.forEach(n => n.classList.remove("painting"));
  growTrimAt = held;
  list.__cards = true; listTouched.clear(); listSeen.takeRecords(); // the draw itself is not a change
  return fresh;
}
const secInfo = () => SECTIONS.find(s => s.id === section);

function renderBar() {
  const s = secInfo(), g = groupOf(section);
  const labWas = $("secLabel").textContent;
  $("secLabel").textContent = grouped ? g.title : s.title; textSwap($("secLabel"), labWas);
  $("secIcon").innerHTML = `<path d="${P[grouped ? g.icon : s.icon] || P.list}"/>`;
  renderTabs();
  $("btnReset").disabled = mode !== "mod" || !Object.keys(PREF).some(k => JSON.stringify(state[k]) !== JSON.stringify(defaults[k]));
  // the screen menu is drawn now only while it can be seen; a change made in a screen (every tap redraws
  // the bar) leaves it for a quiet moment instead, off the tap's own frames, and opening it draws it first
  // (and not while it is being left for a screen, select.js quickSection: on Max's phone, Nov 28, the menu
  // was built again on the very tap that left it, so the first frame of the screen's growth showed its pill
  // rows without their words, drawn a frame late, and the tap's frame took that much longer)
  if ((pickerOpen && !pickLeaving) || !$("pickGrid").firstChild) paintPicker(); else { pickDirty = true; clearTimeout(pickLater); pickLater = setTimeout(paintPickerLater, pickLeaving ? 900 : PICK_QUIET); }
}
let pickDirty = false, pickLater = 0, pickLeaving = false;
// how long the screen stays quiet before the unseen menu is drawn again (400 ms drew it between quick taps on one
// toggle: part of the freeze tapping Niconico comments on and off made, Max, Dec 2; opening it draws it anyway)
const PICK_QUIET = 1200;
// (never while a screen still grows out of its card: building the unseen menu then took frames from the growth; the
// emulator, Dec 2)
function paintPickerLater() { if (!pickDirty) return; if (document.querySelector(".editor")?._grow) { pickLater = setTimeout(paintPickerLater, 300); return; } if (window.requestIdleCallback) requestIdleCallback(() => { if (pickDirty && !pickerOpen) paintPicker(); }, { timeout: 1000 }); else paintPicker(); }
function setPickLeaving(v) { return (pickLeaving = v); } // set from another file
// No card shows as the current one until a screen has been opened from the menu (or search): Max, Nov 24,
// the first open already had a card marked (app and web view alike)
let menuChosen = false;
const chooseCard = () => { if (!menuChosen) { menuChosen = true; pickDirty = true; } }; // the menu is drawn again when it next shows
const markCurrent = () => menuChosen;
const groupToggle = on => `<span class="lt7" role="presentation" data-at="${on ? "r" : "l"}" data-tone="${on ? "pos" : "neg"}"><i></i><span>Off</span><span>On</span></span>`;
const groupTogglePut = (x, v) => { const on = String(v) === "true"; x.dataset.at = on ? "r" : "l"; x.dataset.tone = on ? "pos" : "neg"; };
function paintPicker() {
  pickDirty = false; clearTimeout(pickLater);
  const g = markCurrent() ? groupOf(section) : null, cur = markCurrent() ? section : null;
  const pick = (x, i) => {
    const m = MEMBERS[x.id];
    const sub = `${m.live.length + m.misc.length} settings`;
    return `<button class="pick" role="menuitem" data-sec="${x.id}" aria-current="${x.id === cur}" style="transition-delay:${Math.min(i, 12) * 12}ms"><span class="pi">${I(x.icon)}</span><span><div class="pt">${markLast(x.title, screenMark(x.id))}</div><div class="ps">${sub}</div></span></button>`;
  };
  // a group card (design D, Max Nov 22): a rail on the left with the icon and the number of settings,
  // the group's name and one line per tab on the right
  const gpick = (x, i) => { const n = tabsOf(x).reduce((a, [t]) => a + MEMBERS[t].live.length + MEMBERS[t].misc.length, 0);
    return `<button class="pick gcard" role="menuitem" data-group="${x.id}" aria-current="${x === g}" style="transition-delay:${i * 12}ms"><span class="gc-rail"><span class="pi">${I(x.icon)}</span><span class="gc-n"><b>${n}</b><small>settings</small></span></span><span class="gc-body"><span class="gc-t">${esc(x.title)}${screenMark(x.id)}</span><span class="gc-tabs">${tabsOf(x).map(([id, t]) => `<span data-tab="${id}">${esc(t)}</span>`).join("")}</span></span></button>`; };
  const html = (grouped ? `<div class="pg pvis pgroups">${orderedGroups().map(gpick).join("")}</div>` : `<div class="pg pvis">${SECTIONS.map(pick).join("")}</div>`)
    // Settings design (Max, Nov 30): the UI design and the list design, two rows of one look together, then
    // Group screens into tabs with the Off / On toggle used everywhere else, no description; Disable redesign
    // moved to the top bar (#barOff)
    + `<div class="themerow uirow"><span class="pi">${I("palette")}</span><div class="tt">UI design${theme === "glass" && glassTier !== null ? `<small>${GLASS_TIER_NAMES[glassTier]}${typeof glassForced === "number" ? " (forced)" : ""}</small>` : ""}</div>${seg3("UI design", "ui", UI_DESIGNS, theme, uiOff())}</div>`
    + `<div class="themerow uirow"><span class="pi">${I("list")}</span><div class="tt">Settings design</div>${seg3("Settings design", "design", LIST_DESIGNS, design)}</div>`
    + `<div class="themerow simrow"><div class="themetog" data-group-toggle role="menuitemcheckbox" aria-checked="${grouped}"><span class="pi">${I("layers")}</span><div class="tt">Group screens into tabs</div>${groupToggle(grouped)}</div></div>`;
  // Drawn again only when something in it changed (Max, Dec 3: card opens hitch, more after visiting other cards;
  // headless: every screen change drew the whole unseen menu again a moment after the growth, 55 to 70 ms, then
  // fitted it, 26 ms, often right when Back began). The same menu with another current card only moves its mark.
  const grid = $("pickGrid"), norm = h => h.replace(/ aria-current="(?:true|false)"/g, "");
  if (grid.firstChild && grid.__pickHtml && norm(grid.__pickHtml) === norm(html)) {
    if (grid.__pickHtml !== html) grid.querySelectorAll(".pick").forEach(b => b.setAttribute("aria-current", String(b.dataset.group ? b.dataset.group === g?.id : b.dataset.sec === cur)));
    grid.__pickHtml = html; $("barOrd").disabled = !customOrder && !groupOrder; return;
  }
  paint(grid, html); grid.__pickHtml = html;
  placeSeg3(); centreIcons($("pickGrid"));
  $("barOrd").disabled = !customOrder && !groupOrder;
  fitMenuSoon();
}
// Reset order sits in the top bar while the menu is open, between its title and search (Max, Nov 24: its own
// line under the cards cost them room; web and app alike). press.js askOrderReset; greyed out until the
// screens have been moved.
{ const b = document.createElement("button"); b.id = "barOrd"; b.className = "ordreset barord"; b.dataset.orderReset = ""; b.title = "Hold a screen to move it. This restores Morphe's order.";
  b.innerHTML = `${I("reset")}<span class="ofl">Reset order</span>`; b.onclick = () => askOrderReset(); $("btnSearch").before(b); }
// Disable redesign sits in the top bar while the menu is open, right of the back arrow, on one line (Max, Nov 30:
// it took a corner of the menu's last row); press.js [data-editor-off] asks first
{ const b = document.createElement("button"); b.id = "barOff"; b.className = "offnew baroff"; b.dataset.editorOff = "";
  b.innerHTML = `${I("power")}<span class="ofl">Disable</span>`; b.onclick = () => askEditorOff(); $("btnBack").after(b); }
// An icon's drawing rarely fills its 24 px box evenly (a gear sits a little low, a play triangle to one
// side), so an icon centred by its box looks off centre in a round pill: each one is moved so the
// drawing itself is centred (Max, Nov 24: "slightly offset downwards"). For any .pi icon, whatever the set.
// Menu icons sit in the middle of their round pill by what is drawn, not by the icon's 24-unit box and not
// by the outline's box either (round 137: the gauge still sat low and to the right, its outline box is not
// where its ink is). Each drawing is painted once into a small canvas, the box of its solid pixels gives the
// offset (kept per drawing), and the shift is rounded to whole device pixels so a 1x screen does not smear it.
const ICON_INK = new Map();
function inkOffset(svg, done) {
  const key = svg.innerHTML + "|" + svg.getAttribute("viewBox");
  if (ICON_INK.has(key)) { const v = ICON_INK.get(key); if (Array.isArray(v)) done(v); else v.push(done); return; }
  const wait = [done]; ICON_INK.set(key, wait);
  const finish = off => { ICON_INK.set(key, off); wait.forEach(f => f(off)); };
  const vb = svg.viewBox.baseVal, W = vb.width || 24, H = vb.height || 24, N = 96;
  const fallback = () => { try { const b = svg.getBBox(); finish([vb.x + W / 2 - (b.x + b.width / 2), vb.y + H / 2 - (b.y + b.height / 2)]); } catch { ICON_INK.delete(key); } };
  try {
    const img = new Image();
    img.onload = () => {
      try {
        const c = document.createElement("canvas"); c.width = c.height = N; const g = c.getContext("2d");
        g.drawImage(img, 0, 0, N, N); const d = g.getImageData(0, 0, N, N).data;
        let x0 = N, x1 = -1, y0 = N, y1 = -1;
        for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (d[(y * N + x) * 4 + 3] > 127) { if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y; }
        if (x1 < 0) return fallback();
        finish([(N / 2 - (x0 + x1 + 1) / 2) * W / N, (N / 2 - (y0 + y1 + 1) / 2) * H / N]);
      } catch { fallback(); }
    };
    img.onerror = fallback;
    img.src = "data:image/svg+xml;charset=utf-8," + encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="${vb.x} ${vb.y} ${W} ${H}" width="${N}" height="${N}" fill="#fff">${svg.innerHTML}</svg>`);
  } catch { fallback(); }
}
function centreIcons(root) {
  root.querySelectorAll(".pi > svg").forEach(s => inkOffset(s, ([ux, uy]) => {
    if (!s.isConnected) return;
    const k = (parseFloat(getComputedStyle(s).width) || 20) / (s.viewBox.baseVal.width || 24), dpr = window.devicePixelRatio || 1, snap = v => Math.round(v * k * dpr) / dpr;
    const dx = snap(ux), dy = snap(uy);
    s.style.translate = dx || dy ? `${dx}px ${dy}px` : "";
  }));
}
// A mark after a screen's name, on the screen menu, a group card's title and a tab (none here). The web preview's own
// build puts its development checkmarks there (override("screenMark"), kept off this repo: Max, Dec 1). A section
// id or a group id comes in; the mark's HTML goes out.
let screenMark = id => "";
hook("screenMark", f => { screenMark = f; });
// settings Max approved without a preview: a tab id approves all of its settings that have none, a key one setting
const NO_PREVIEW_OK = new Set(["fullscreen", "player", "morphe_custom_seekbar_thumb_file", "morphe_swipe_seek_sensitivity"]);
// A title's mark stays on the line of its last word: "Seekbar&Gestures" put its mark alone on a second line in
// the web menu (Max, Nov 30). The last word and the mark share one unbreakable span; fitWords counts the mark.
// A title may also break after "&" when the card is too narrow for it as one word ("Seekbar&" over "Gestures").
const ampBreak = h => h.replace(/&amp;(?!\s)/g, "&amp;<wbr>");
const markLast = (t, mark) => { if (!mark) return ampBreak(esc(t)); const m = /^(.*[\s&])?([^\s&]+)$/s.exec(t); return m ? `${ampBreak(esc(m[1] || ""))}<span class="wmark">${esc(m[2])}${mark}</span>` : ampBreak(esc(t)) + mark; };
// The animation tour and other development helpers show only in the web preview (no MorpheApp bridge)
const DEV_WEB = typeof window.MorpheApp === "undefined" || window.MorpheApp.preview === true; // the App view counts as the web (env.js)
// Animation tour: step through every setting that has an animation (a two-phone comparison or a live
// preview animation), tab by tab in menu order, with the buttons, the arrow keys or the mouse wheel over
// the bar. Each step opens the setting the way a search result does. Click the name to copy it.
function tourKeys() {
  const ids = grouped ? GROUPS.flatMap(g => tabsOf(g).map(([t]) => t)) : SECTIONS.map(s => s.id), out = [];
  for (const id of ids) { const m = MEMBERS[id]; if (m) for (const k of [...m.live, ...m.misc]) if ((SCN[k] || DEMOS[k]) && inVersion(k) && !out.includes(k)) out.push(k); }
  return out;
}
// The tour keeps its own place (Max, Nov 25: it jumped to random numbers): it used to start each step from
// the selected setting, which a story, a parent or a screen still opening had often changed meanwhile.
let tourAt = -1;
function tourGo(d) {
  const ks = tourKeys(); if (!ks.length) return;
  let i = tourAt;
  if (i < 0 || i >= ks.length) { const s = ks.indexOf(selected); i = s < 0 ? (d > 0 ? -1 : ks.length) : s; }
  i = (i + d + ks.length) % ks.length; tourAt = i;
  goToSetting(ks[i]); tourLabel(ks[i], i, ks.length);
}
function tourLabel(k, i, n) {
  const b = document.getElementById("devTour"); if (!b) return;
  const sec = SECTIONS.find(z => z.id === sectionOf(k));
  b.querySelector(".dt-n").textContent = `${i + 1} / ${n} · ${sec ? sec.title : ""}`;
  const nm = b.querySelector(".dt-k"); nm.textContent = shownTitle(k); nm.dataset.k = k;
}
function tourOpen(open) {
  let b = document.getElementById("devTour");
  if (!b) {
    b = document.createElement("div"); b.id = "devTour";
    b.innerHTML = `<button class="dt-go" data-d="-1" aria-label="Previous animation">‹</button><div class="dt-mid"><div class="dt-n">Animation tour</div><div class="dt-k" title="Click to copy">Press › to start</div></div><button class="dt-go" data-d="1" aria-label="Next animation">›</button><button class="dt-x" aria-label="Close the tour">×</button>`;
    document.body.appendChild(b);
    b.addEventListener("click", e => {
      const go = e.target.closest(".dt-go"), x = e.target.closest(".dt-x"), nm = e.target.closest(".dt-k");
      if (go) tourGo(Number(go.dataset.d)); else if (x) tourOpen(false);
    });
    let wheelAt = 0;
    b.addEventListener("wheel", e => { e.preventDefault(); const now = performance.now(); if (now - wheelAt < 350 || !e.deltaY) return; wheelAt = now; tourGo(e.deltaY > 0 ? 1 : -1); }, { passive: false });
  }
  b.hidden = !open; document.getElementById("devTourBtn").hidden = open;
  if (open) { const ks = tourKeys(), i = selected ? ks.indexOf(selected) : -1; tourAt = i; if (i >= 0) tourLabel(selected, i, ks.length); }
}
document.addEventListener("keydown", e => {
  const b = document.getElementById("devTour"); if (!b || b.hidden || e.target.closest?.("input, textarea, [contenteditable]")) return;
  if (e.key === "ArrowRight" || e.key === "ArrowDown") { e.preventDefault(); tourGo(1); }
  if (e.key === "ArrowLeft" || e.key === "ArrowUp") { e.preventDefault(); tourGo(-1); }
});
if (DEV_WEB) window.addEventListener("load", () => {
  const t = document.createElement("button"); t.id = "devTourBtn"; t.textContent = "▶ Tour"; t.title = "Step through every animation (development tool)";
  t.onclick = () => tourOpen(true); document.body.appendChild(t);
});
// To remove before shipping: delete everything from "Click a title" to here, and the .devcopy and
// #devTour CSS rules.
// ---- end DEV ONLY ---------------------------------------------------------------------------------
function renderTabs() {
  const box = $("tabs"); if (!box) return;
  $("stick").classList.toggle("grouped", grouped);
  if (!grouped) { box.innerHTML = ""; return; }
  const g = groupOf(section), tabs = tabsOf(g), key = tabs.map(x => x[0]).join(" ");
  if (box.dataset.key === key && box.children.length) { if (box.dataset.sel !== section) markTab(section); return; }
  glideStop(box);
  paint(box, tabs.map(([id, t]) => `<button class="tab7" role="tab" data-tab="${id}" aria-selected="${id === section}"><span class="ol"><span class="tx">${esc(t)}</span>${screenMark(id)}</span></button>`).join(""));
  box.dataset.key = key; box.dataset.sel = section;
  const cur = box.querySelector('[aria-selected="true"]');
  if (cur) box.scrollTo({ left: cur.offsetLeft - (box.clientWidth - cur.offsetWidth) / 2, behavior: "smooth" });
}
// The selected tab moves at the tap (the screen follows a moment later): its fill glides from the old
// tab to the new one (glideRun), the labels stay above it (.ol)
function markTab(id) {
  const box = $("tabs"), old = box.querySelector('[aria-selected="true"]'), was = old && (glideNow(box) || gRect(old, box));
  glideStop(box);
  const tabs = box.querySelectorAll(".tab7");
  // the tabs change colour at once (the glide is the motion): read with a transition running, the new
  // tab's fill was still the old dark one, so the glide was dark and the tab turned white only after it
  settled(tabs, () => { tabs.forEach(b => b.setAttribute("aria-selected", String(b.dataset.tab === id))); box.dataset.sel = id; });
  const cur = box.querySelector('[aria-selected="true"]'); if (!cur) return;
  if (was) { const cs = getComputedStyle(cur); glideRun(box, was, gRect(cur, box), { bg: settledBg(cur), rim: settledRim(cur), paint: settledPaint(cur), radius: parseFloat(cs.borderTopLeftRadius) || 0, z: 0, to: cur, from: old, done: () => { cur.style.transitionProperty = "transform"; requestAnimationFrame(() => { cur.style.transitionProperty = ""; }); } }); }
  box.scrollTo({ left: cur.offsetLeft - (box.clientWidth - cur.offsetWidth) / 2, behavior: "smooth" });
}
// Screen menu order: Morphe's own order by default (its settings screens, then their sub-screens);
// hold a card to drag it somewhere else. The custom order is saved; Reset order restores Morphe's.
let customOrder = null, morpheOrder = [];
function setCustomOrder(v) { return (customOrder = v); } // set from another file
function computeMorpheOrder() {
  const titleOf = scr => scr || "~"; // the screen's id: its place in Morphe's list
  const rank = id => {
    const m = MEMBERS[id]; const keys = m ? [...m.live, ...m.misc] : [];
    if (!keys.length) return "~~";
    const count = {}; keys.forEach(k => { const p = PREF[k]; const t = titleOf(p.screen) + "|" + (p.subScreenTitle || ""); count[t] = (count[t] || 0) + 1; });
    return Object.entries(count).sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0]))[0][0];
  };
  // Morphe lists its screens by key (morphe_settings_screen_01_ads … 12_video, the same order as their ids), their
  // sub-screens by title; Miscellaneous is placed like Morphe's own Miscellaneous screen (Max, Nov 30: it came
  // first, as localeCompare sorted its "~~~" before every letter). Plain code-point order, so "~" is last.
  const cmp = (a, b) => a < b ? -1 : a > b ? 1 : 0;
  morpheOrder = [...SECTIONS].map(s => [s.id, rank(s.id)]).sort((a, b) => cmp(a[1], b[1])).map(x => x[0]);
}
function applyOrder() {
  if (!morpheOrder.length) computeMorpheOrder();
  const ids = customOrder ? [...customOrder.filter(id => SECTIONS.some(s => s.id === id)), ...morpheOrder.filter(id => !customOrder.includes(id))] : morpheOrder;
  const all = [...SECTIONS]; SECTIONS.length = 0;
  ids.forEach(id => { const s = all.find(x => x.id === id); if (s && !SECTIONS.includes(s)) SECTIONS.push(s); });
  all.forEach(s => { if (!SECTIONS.includes(s)) SECTIONS.push(s); });
}
// The group cards have an order of their own (Max, Dec 4: dragging them snapped back, as their order was kept nowhere)
let groupOrder = null;
function setGroupOrder(v) { return (groupOrder = v); } // set from another file
const orderedGroups = () => !groupOrder ? GROUPS : [...groupOrder.map(id => GROUPS.find(x => x.id === id)).filter(Boolean), ...GROUPS.filter(x => !groupOrder.includes(x.id))];
// Hold a card, then drag it (Max, Dec 4: cards snapped unpredictably, didn't follow the finger and stuttered). The card
// follows the finger 1:1 on screen (the web view scales the phone), drawn once per frame, with no transition of its
// own; the list doesn't scroll under a lifted card; the finger is followed outside the menu too (the card keeps the
// pointer while it moves in the grid). A card trades places once the dragged card's middle is well inside it, so a
// trade never trades straight back. On release it settles into its slot and the order is saved.
let pickDrag = null, pickSuppress = false;
// a card's slot in the grid's own px (layout, not mid-slide)
const pickSlot = (grid, c) => c.offsetParent === grid ? { x: c.offsetLeft, y: c.offsetTop, w: c.offsetWidth, h: c.offsetHeight }
  : { x: c.offsetLeft - grid.offsetLeft - grid.clientLeft, y: c.offsetTop - grid.offsetTop - grid.clientTop, w: c.offsetWidth, h: c.offsetHeight };
$("pickGrid").addEventListener("pointerdown", e => {
  const card = e.target.closest(".pick"); if (!card || e.button > 0 || pickDrag) return;
  pickDrag = { card, id: e.pointerId, x: e.clientX, y: e.clientY, cx: e.clientX, cy: e.clientY, on: false, raf: 0, t: setTimeout(() => {
    if (!pickDrag || pickDrag.card !== card) return;
    // how far on screen one of the card's own px moves it (the web view scales the phone, the group cards are zoomed): measured
    const grid = card.parentElement; pickDrag.on = true; card.getAnimations().forEach(a => a.cancel());
    card.style.transition = "none"; const r0 = card.getBoundingClientRect(); card.style.translate = "100px 100px"; const r1 = card.getBoundingClientRect(); card.style.translate = ""; card.style.transition = "";
    pickDrag.k = { x: (r1.left - r0.left) / 100 || 1, y: (r1.top - r0.top) / 100 || 1 };
    pickDrag.at = pickSlot(grid, card); pickDrag.x = pickDrag.cx; pickDrag.y = pickDrag.cy; // (the card is lifted where the finger is now)
    card.classList.add("lifted"); grid.classList.add("arranging");
    try { card.setPointerCapture(pickDrag.id); } catch { /* ignore */ }
    tapFeel("lift");
  }, LONG) };
});
function pickMove(e) {
  const d = pickDrag; if (!d || e.pointerId !== d.id) return;
  d.cx = e.clientX; d.cy = e.clientY;
  if (!d.on) { if (Math.hypot(e.clientX - d.x, e.clientY - d.y) > 10) { clearTimeout(d.t); pickDrag = null; } return; }
  e.preventDefault();
  if (!d.raf) d.raf = requestAnimationFrame(pickFrame);
}
function pickFrame() {
  const d = pickDrag; if (!d || !d.on) return; d.raf = 0;
  const { card, k } = d, grid = card.parentElement;
  let dx = (d.cx - d.x) / k.x, dy = (d.cy - d.y) / k.y;
  const mx = d.at.x + d.at.w / 2 + dx, my = d.at.y + d.at.h / 2 + dy; // the dragged card's middle, in grid px
  // (the middle half of another card: past its middle line both ways, so the card it traded with never takes it straight back)
  const over = [...grid.children].find(c => c !== card && c.classList.contains("pick") && (b => mx > b.x + b.w / 4 && mx < b.x + b.w * 3 / 4 && my > b.y + b.h / 4 && my < b.y + b.h * 3 / 4)(pickSlot(grid, c)));
  if (over) {
    const list = [...grid.children], after = list.indexOf(over) > list.indexOf(card);
    const first = new Map(list.map(c => [c, pickSlot(grid, c)]));
    grid.insertBefore(card, after ? over.nextSibling : over); tapFeel("snap");
    try { card.setPointerCapture(d.id); } catch { /* ignore */ } // (a moved element loses the pointer)
    list.forEach(c => { if (c === card) return; const a = first.get(c), b = pickSlot(grid, c); if (a.x !== b.x || a.y !== b.y) { c.getAnimations().filter(x => x.id === "pickslide").forEach(x => x.cancel()); const an = c.animate([{ transform: `translate(${a.x - b.x}px, ${a.y - b.y}px)` }, { transform: "none" }], { duration: 180, easing: "cubic-bezier(.2,0,0,1)" }); an.id = "pickslide"; } });
    // the card's own slot moved (and may be of another size): its middle stays where it was under the finger
    const now = pickSlot(grid, card); d.x += (now.x + now.w / 2 - d.at.x - d.at.w / 2) * k.x; d.y += (now.y + now.h / 2 - d.at.y - d.at.h / 2) * k.y; d.at = now;
    dx = (d.cx - d.x) / k.x; dy = (d.cy - d.y) / k.y;
  }
  card.style.translate = `${dx}px ${dy}px`; // (translate, not transform: it comes before the lift's scale, which would make the card outrun the finger)
}
function endPickDrag(e) {
  const d = pickDrag; if (!d || (e && e.pointerId !== d.id)) return;
  clearTimeout(d.t); cancelAnimationFrame(d.raf); pickDrag = null;
  if (!d.on) return;
  const { card } = d, grid = card.parentElement; card.classList.remove("lifted"); grid.classList.remove("arranging");
  // settles from where it is into its slot; no transition of its own on top (the Glass design's spring on .pick)
  const from = card.style.translate || "0px 0px"; card.style.transition = "scale 200ms cubic-bezier(.2,0,0,1)"; card.style.translate = "";
  const an = card.animate([{ translate: from }, { translate: "0px 0px" }], { duration: 200, easing: "cubic-bezier(.2,0,0,1)" });
  const done = () => { card.style.transition = ""; }; an.onfinish = done; an.oncancel = done;
  if (grid.classList.contains("pgroups")) {
    groupOrder = [...grid.querySelectorAll(".pick[data-group]")].map(c => c.dataset.group);
    if (JSON.stringify(groupOrder) === JSON.stringify(GROUPS.map(x => x.id).filter(id => groupOrder.includes(id)))) groupOrder = null;
  } else {
    customOrder = [...grid.querySelectorAll(".pick[data-sec]")].map(c => c.dataset.sec);
    if (JSON.stringify(customOrder) === JSON.stringify(morpheOrder.filter(id => customOrder.includes(id)))) customOrder = null;
    applyOrder();
  }
  store.save(); pickSuppress = true; setTimeout(() => { pickSuppress = false; }, 50);
  document.querySelectorAll("[data-order-reset]").forEach(rb => { rb.disabled = !customOrder && !groupOrder; });
}
addEventListener("pointermove", pickMove, { passive: false });
addEventListener("pointerup", endPickDrag); addEventListener("pointercancel", endPickDrag);
// a lifted card moves, the menu doesn't scroll under it
$("pickGrid").addEventListener("touchmove", e => { if (pickDrag && pickDrag.on) e.preventDefault(); }, { passive: false });
$("pickGrid").addEventListener("contextmenu", e => { if (e.target.closest(".pick")) e.preventDefault(); });
let pickFrom = null; // the button the screen menu grew out of (the pill, or App view's back arrow); it closes into it
// src: the button the menu grows from (default: the button just tapped, else the screen pill); null: no
// growth at all, the menu is already in place (the app's Back swipe drew it behind the screen, Max Nov 25:
// it popped in a second time, from whatever button the swipe started on)
function setPicker(open, src) {
  if (open && !pickerOpen) flushWarning(); // the menu covers the card: its question now (holdWarning)
  const was = pickerOpen; setPickerOpen(open);
  if (open && pickDirty) paintPicker(); // a change made in a screen, not drawn yet
  if (open && !was) { const t = cardTap && performance.now() - cardTap.t < 1500 && cardTap.el; pickFrom = src !== undefined ? src : t && t.matches("button") && !t.closest("#picker") ? t : $("secPill"); cardTap = null; }
  $("picker").classList.toggle("open", open); $("pickScrim").classList.toggle("open", open);
  if (!open) document.documentElement.classList.remove("pickopen"); // the screen pill is back before the menu shrinks into it (base.css hides it while open)
  if (open !== was && src !== null && !(open && !pickFrom)) popFrom($("picker"), pickFrom || $("secPill"), open, null, "--spring-soft");
  if (open) { placeSeg3(); glassSample(); } // drawn while hidden: its thumb is placed once it can be measured
  $("secPill").setAttribute("aria-expanded", String(open));
  document.documentElement.classList.toggle("pickopen", open);
  if (open) fitMenu();
}
hook("setPicker", f => { setPicker = f; }); // set from another file
// The card menu fills its space without scrolling while screens are grouped into tabs (Max, Nov 24: on
// a 6.8" phone it was a little longer than the screen; the web view's menu the same). The group cards take the height the rows under
// them leave, split evenly, and their contents are zoomed to it: smaller on a shorter screen (or larger
// text), a little larger on a taller one, never below MENU_ZOOM[0] (then the menu scrolls) or above [1].
const MENU_ZOOM = [.7, 1.2], GTS_MAX = 1.5, GTS_MIN = .7; // (the tab lines at most half as large again; smaller only while the longest line would be cut)
function fitMenu() {
  const grid = $("pickGrid"), pk = $("picker"), pg = grid.querySelector(".pg.pgroups");
  if (!pg || !pk.clientHeight) { if (!pg) { grid.classList.remove("gfit"); if (pk.clientHeight) fitWords(grid); } return; }
  grid.classList.remove("gfit");
  const cards = [...pg.children]; if (!cards.length) return;
  // columns as laid out (two; three on a phone turned sideways, app.css)
  const cols = Math.max(1, getComputedStyle(pg).gridTemplateColumns.split(" ").filter(Boolean).length);
  const nat = Math.max(...cards.map(c => c.offsetHeight)), rows = Math.ceil(cards.length / cols);
  const gs = getComputedStyle(grid), ps = getComputedStyle(pk), gap = parseFloat(gs.rowGap) || 0, rgap = parseFloat(getComputedStyle(pg).rowGap) || 0;
  // the rows under the cards, however they are laid out (one under the other, or two side by side): their extent
  // (layout boxes, not screen rects: the menu grows from its button with a scale, and rects measured
  // mid-growth were smaller, so the cards were fitted too tall and the menu scrolled)
  const others = [...grid.children].filter(k => k !== pg && k.offsetHeight);
  const mg = (k, side) => parseFloat(getComputedStyle(k)["margin" + side]) || 0;
  const rest = others.length ? Math.max(...others.map(k => k.offsetTop + k.offsetHeight + mg(k, "Bottom"))) - Math.min(...others.map(k => k.offsetTop - mg(k, "Top"))) : 0;
  const avail = pk.clientHeight - parseFloat(ps.paddingTop) - parseFloat(ps.paddingBottom) - rest - (rest ? gap : 0);
  // larger only while every line still fits its card's width: a zoomed card is narrower in its own px
  // (W / z), and the rail and paddings beside the words keep their size in them
  // Words are measured in layout px: the menu may be mid-growth from its button (popFrom scales it), and a
  // scaled word read narrower, so the cards were zoomed past their width ("Seekbar & ge…" in the web view)
  // and refitted bigger or smaller once the growth ended (the text resized after a Back to the menu).
  let wide = MENU_ZOOM[1];
  const was = parseFloat(grid.style.getPropertyValue("--gz")) || 0;
  grid.style.removeProperty("--gz");
  grid.style.setProperty("--gts", "1"); // (the tab lines at their base size while measured)
  // the widest tab line of every card at the base size, and the room its line has (card px, before any zoom)
  // (zoomed, a card is narrower in its own px, W / z, while the rail and paddings beside the line keep their size)
  const subs = [];
  cards.forEach(c => { const k = c.getBoundingClientRect().width / c.offsetWidth || 1; c.querySelectorAll(".gc-tabs > span").forEach(el => { const r = document.createRange(); r.selectNodeContents(el); const w = r.getBoundingClientRect().width / k, room = el.parentElement.clientWidth; /* (the line's room is its column's: a finished tab's line is only as wide as its name) */ if (w > 0 && room > 0) subs.push([c.offsetWidth, c.offsetWidth - room, w]); }); });
  const subFit = zz => Math.min(Infinity, ...subs.map(([W, side, w]) => (W / zz - side) / w));
  cards.forEach(c => { const k = c.getBoundingClientRect().width / c.offsetWidth || 1; c.querySelectorAll(".gc-t").forEach(el => { const r = document.createRange(); r.selectNodeContents(el); const w = r.getBoundingClientRect().width / k; if (w > 0) wide = Math.min(wide, c.offsetWidth / (w + c.offsetWidth - el.clientWidth)); }); });
  // sideways the screen is too short for the whole menu: the cards keep their size (and the menu scrolls)
  // instead of shrinking to small print
  const sideways = pk.clientWidth > pk.clientHeight * 1.5;
  const fit = Math.max((avail - rgap * (rows - 1)) / rows, sideways ? nat : 0);
  // every card's longest line fits its width (Max, Nov 25: "Seekbar & ge…", "Flying comm…" were cut): the
  // one zoom for all cards is never more than the narrowest fit allows, even below the usual smallest
  const want = fit / nat, z0 = Math.max(.5, Math.min(want < 1 ? Math.max(MENU_ZOOM[0], want) : want, wide * .99));
  // a refit that only differs by rounding keeps the zoom it has: no visible resize of the menu's text
  const z = was && Math.abs(z0 - was) < .012 && z0 >= was - .012 && was <= wide * .99 ? was : z0;
  const rowH = Math.max(nat * MENU_ZOOM[0], fit);
  // height the zoom leaves over goes between the lines (up to 4.5 px each), the rest stays below them
  const spare = Math.max(0, rowH / z - nat), most = Math.max(...cards.map(c => c.querySelectorAll(".gc-tabs > span").length), 1);
  // The tab lines grow, the same for every card, to the largest size at which the longest of them (Seekbar&Gestures)
  // still fits its line at this zoom and the lines still fit the card's height (Max, Nov 30: "increase the sub-menu
  // size for all to a default max that doesn't cause cut-off text"), smaller than the base size when even that one would be cut on
  // a narrow phone; the height left after that goes between them.
  const L = most * 16.5, gts = Math.max(GTS_MIN, Math.min(GTS_MAX, subs.length ? subFit(z) * .97 : 1, 1 + spare / L));
  grid.style.setProperty("--gts", gts.toFixed(3));
  grid.style.setProperty("--gcl", (16.5 * gts + Math.min(4.5, Math.max(0, spare - (gts - 1) * L) / (most + 1))).toFixed(2) + "px");
  grid.style.setProperty("--gch", Math.floor(rowH) + "px"); grid.style.setProperty("--gz", z.toFixed(4));
  grid.classList.add("gfit");
  fitWords(grid);
}
// A word too long for its line is never split: the text gets smaller, to the largest size at which its longest word
// fits (Max, Nov 30: "Miscellaneous" broke before its last "s" on a menu card). Two words on two lines are fine.
// Every wrapping title of the redesign goes through it (FIT_WORDS).
const FIT_WORDS = "#pickGrid .pick:not(.gcard) .pt, #pickGrid .themerow .tt"; // (group card titles are fitted by fitMenu's zoom)
const MENU_ONE_LINE = "#pickGrid .themetog .tt"; // (UI design and Settings design may take two lines beside their wide toggles)
let fitCtx = null;
function fitWords(root = document) {
  fitCtx = fitCtx || document.createElement("canvas").getContext("2d");
  root.querySelectorAll(FIT_WORDS).forEach(el => {
    if (el.dataset.fw) { el.style.fontSize = ""; delete el.dataset.fw; }
    if (!el.offsetWidth) return;
    const cs = getComputedStyle(el), room = el.clientWidth - parseFloat(cs.paddingLeft) - parseFloat(cs.paddingRight);
    const wm = el.querySelector(":scope > .wmark"), mk = wm && wm.lastElementChild; // (the mark after the last word)
    const own = [...el.childNodes].filter(n => n.nodeType === 3).map(n => n.textContent).join(" "); // its own words (a caption under it keeps its size)
    const words = own.split(/\s+|(?<=&)(?=\S)/).filter(Boolean), tail = wm ? (wm.firstChild?.textContent || "").trim() : ""; if ((!words.length && !tail) || room <= 0) return;
    fitCtx.font = `${cs.fontWeight} ${cs.fontSize} ${cs.fontFamily}`;
    // (the last word carries its mark, which keeps its own size: margin and circle)
    const markW = mk ? mk.offsetWidth + (parseFloat(getComputedStyle(mk).marginLeft) || 0) : 0, ls = 1 + (parseFloat(cs.letterSpacing) || 0) / parseFloat(cs.fontSize);
    const ws = words.map(w => fitCtx.measureText(w).width * ls), tw = tail ? fitCtx.measureText(tail).width * ls : 0;
    if (tail && tw + markW > room) { const f = Math.max(.5, (room - markW) / tw); el.style.fontSize = (parseFloat(cs.fontSize) * Math.min(f, ...ws.map(w => w > room ? room / w : 1)) * .97).toFixed(2) + "px"; el.dataset.fw = "1"; return; }
    const longest = Math.max(0, ...ws);
    // Group screens into tabs stays on one line: the whole label gets smaller until it fits (Max, Dec 4: "Group screens
    // into tabs" took two lines)
    if (el.matches(MENU_ONE_LINE)) { const all = fitCtx.measureText(words.join(" ")).width * ls; if (all > room) { el.style.fontSize = (parseFloat(cs.fontSize) * room / all * .97).toFixed(2) + "px"; el.dataset.fw = "1"; } return; }
    if (longest > room) { el.style.fontSize = (parseFloat(cs.fontSize) * room / longest * .97).toFixed(2) + "px"; el.dataset.fw = "1"; }
  });
}
// (paintPicker fits, and once more on the next frame: the cards' words can still change width after the first layout)
let fitRaf = 0;
const fitMenuSoon = () => { fitMenu(); cancelAnimationFrame(fitRaf); fitRaf = requestAnimationFrame(fitMenu); };
window.addEventListener("load", () => { fitMenu(); setTimeout(fitMenu, 700); setTimeout(fitMenu, 1600); }); // and once the page has settled (late styles and fonts)
if (window.ResizeObserver) new ResizeObserver(() => fitMenu()).observe($("picker"));
if (document.fonts) { document.fonts.addEventListener("loadingdone", () => fitMenu()); document.fonts.ready.then(() => fitMenu()); } // words measured in the final font

let stageHold = 0;
function setStageHold(v) { return (stageHold = v); } // set from another file
let renderCount = 0;
let stageStale = false; // the preview skipped a redraw while a comparison covered it (select.js)
function setStageStale(v) { return (stageStale = v); } // set from another file
// One preview height (Max, Nov 25: the previews' heights differed from tab to tab). The player-type previews
// (a 16:9 video: Player, SponsorBlock, Flying comments, Seekbar, Fullscreen, Captions, End screen) and Shorts
// (a full phone screen) keep their own; every other preview is SCENE_H tall, the tallest of them before.
const SCENE_H = 350;
const ownHeight = root => root.matches(".video") || root.id === "shortsStage";
function renderStage() {
  if (stageHold) return;
  stageStale = false;
  const st = $("stage");
  const scene = SCENES[section];
  // a tab without a preview (Ghost mode) shows its stage only while a comparison plays in it: a value picked then
  // (a list setting's option) must not fold the stage away under the comparison (Dec 3: the comparison of Videos opened
  // from other apps went to 0 px on picking Ask every time); the redraw waits for the comparison to close
  if (!scene && $("canvas").classList.contains("show")) { stageStale = true; return; }
  $("stick").hidden = !scene && !grouped;
  $("stick").classList.toggle("noscene", !scene);
  if (!scene) { st.innerHTML = ""; return; }
  const same = st.dataset.sec === section; st.dataset.sec = section; renderCount++;
  if (!same) { ghosts.clear(); fading.clear(); }
  const scrollers = same ? [...st.querySelectorAll(".inner-scroll")].map(e => e.scrollTop) : [];
  const hscroll = same ? [...st.querySelectorAll("[data-hs]")].map(e => e.scrollLeft) : [];
  st.className = "stage" + (mode === "orig" ? " original" : "");
  // a custom seekbar colour shows on every seekbar, not only on its own screen
  st.style.setProperty("--seek-1", V("morphe_seekbar_custom_color") ? String(V("morphe_seekbar_custom_color_primary") || "") : "");
  // the Player menu: switching between the menu and one of its sheets plays like a user opening it
  const flyFrom = same && section === "flyout" ? { sub: st.dataset.flysub || "", html: st.querySelector(".inner-scroll")?.outerHTML, top: st.querySelector(".inner-scroll")?.scrollTop || 0 } : null;
  // greying is a mark pass (see paint): set after a style read, .fixed7 played its opacity transition and
  // every redraw faded the greyed parts (times, seekbar, Cast): Player icon style, Max, Nov 23
  const src = scene(); st._scene = src; // (what it was drawn from: commitAnswer compares)
  paint(st, src.replace(/background:#0f0f0f/g, "background:var(--yt-bg,#0f0f0f)"), markFixed, fillFingers);
  const root = st.firstElementChild; if (root && !ownHeight(root)) root.style.height = SCENE_H + "px";
  if (section === "flyout") { st.dataset.flysub = flySub || ""; if (flyFrom && flyFrom.html && flyFrom.sub !== (flySub || "")) flyTransition(st, flyFrom, flySub || ""); }
  st.querySelectorAll(".inner-scroll").forEach((e, i) => { if (scrollers[i]) e.scrollTop = scrollers[i]; });
  st.querySelectorAll('[style*="overflow-x:auto"]').forEach((e, i) => { e.dataset.hs = ""; if (hscroll[i]) e.scrollLeft = hscroll[i]; });
  hugComponents(st);
  st.querySelectorAll(".c").forEach(fitRing);
  const sel = st.querySelector(".c.sel"); if (sel) watchRing(sel); wakeRings();
  // a part the selected setting just added but that is no part of its own (the action buttons of Feed card
  // layout's longest option) is scrolled into the preview, or the change happens below its edge unseen
  const fo = selected && st.querySelector(`[data-focus="${selected}"]`);
  if (fo) { const sc = fo.closest(".inner-scroll"); if (sc) { const r = fo.getBoundingClientRect(), b = sc.getBoundingClientRect(); if (r.top < b.top + 4 || r.bottom > b.bottom - 4) sc.scrollTo({ top: sc.scrollTop + (r.top + r.height / 2) - (b.top + b.height / 2), behavior: "smooth" }); } }
}
// Opening a sheet: the menu row is tapped, the menu slides down and the sheet slides up, as in the
// app. Going back to the menu plays it the other way. The old sheet is a copy without settings on it.
const FLY_ROW = { quality: "morphe_hide_player_flyout_quality", captions: "morphe_hide_player_flyout_captions", audio: "morphe_hide_player_flyout_audio_track" };
// the menu row lighting up, the old sheet sliding down, the pause before the new one, its slide up (ms)
const FLY_MS = { tap: 182, out: 168, gap: 140, in: 224 };
function flyTransition(st, from, to) {
  const sheet = st.querySelector(".inner-scroll"); if (!sheet) return;
  const t = document.createElement("div"); t.innerHTML = from.html; const old = t.firstElementChild; if (!old) return;
  old.classList.remove("inner-scroll"); old.style.pointerEvents = "none"; old.style.zIndex = "6";
  const tapRow = to && old.querySelector(`[data-k="${FLY_ROW[to]}"]`);
  old.querySelectorAll("[data-k], [data-also]").forEach(e => { e.removeAttribute("data-k"); e.removeAttribute("data-also"); e.classList.remove("sel", "flash", "selx"); });
  sheet.after(old); old.scrollTop = from.top;
  const T = FLY_MS, ease = "cubic-bezier(.2,0,0,1)", wait = tapRow ? T.tap : 0;
  if (tapRow) { tapRow.style.transition = `background ${T.tap * .7}ms`; requestAnimationFrame(() => { tapRow.style.background = "rgba(255,255,255,.14)"; }); }
  sheet.style.transform = "translateY(100%)";
  old.animate([{ transform: "none" }, { transform: "translateY(100%)" }], { duration: T.out, delay: wait, easing: "cubic-bezier(.3,0,1,1)", fill: "forwards" }).onfinish = () => old.remove();
  const a = sheet.animate([{ transform: "translateY(100%)" }, { transform: "none" }], { duration: T.in, delay: wait + T.gap, easing: ease, fill: "backwards" });
  sheet.style.transform = "";
  const ring = () => { try { wakeRings(); } catch { /* not loaded */ } };
  [0, wait + T.gap, wait + T.gap + T.in].forEach(ms => setTimeout(ring, ms)); a.onfinish = ring;
}
// Parts of the preview that no setting on this screen changes are greyed out: plain controls (the
// play button, the time, a seekbar that belongs to another tab) and components of other screens.
const FIXED_SEL = ".pbtn, .bigbtn, .time, .seek, .chip, svg.ico, .tb, .badge-txt";
const fillFingers = st => st.querySelectorAll(".finger").forEach(f => { if (!f.firstChild) f.innerHTML = I("gesture"); });
function markFixed(st) {
  const mine = new Set(sectionKeys()), ours = e => mine.has(e.dataset.k) || (e.dataset.also || "").split(" ").some(x => mine.has(x));
  const cs = [...st.querySelectorAll(".c[data-k]")];
  cs.forEach(c => { if (!ours(c) && !c.classList.contains("ghost") && !c.querySelector("[data-k], [data-also]") && !c.closest(".finger")) c.classList.add("fixed7"); });
  st.querySelectorAll(FIXED_SEL).forEach(e => {
    const host = e.closest(".c[data-k]");
    if (host) return; // inside a component: it follows that component (greyed above if it isn't ours)
    if ([...e.querySelectorAll("[data-k], [data-also]")].some(ours)) return;
    if (e.parentElement.closest(".fixed7")) return;
    e.classList.add("fixed7");
  });
}
// Many components are drawn as a wrapper around one card that carries its own margins. The outline,
// flash and ghost dashes belong to the card, not to the full-width wrapper, so move the card's margins
// (and its corner radius) onto the wrapper. Layout stays the same.
const MARGINS = ["marginTop", "marginRight", "marginBottom", "marginLeft"];
// Performance (Max, Nov 22): every card is read first and changed after, so the preview is laid out once
// instead of once per card (a read after a change makes the browser redo the layout).
function hugComponents(root) {
  const moves = [];
  root.querySelectorAll(".c").forEach(c => {
    if (c.children.length !== 1 || c.childNodes.length > 1 && [...c.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) return;
    const ch = c.firstElementChild, cs = ch.style;
    if (!MARGINS.some(m => cs[m]) || c.style.padding || c.style.background) return;
    const own = getComputedStyle(ch);
    // an auto margin (a centred card) stays on the card: its computed px is only today's free room, and pinned on the
    // wrapper it left the card at the start of a wider place (Max, Dec 1: Create button off centre in the navigation bar)
    moves.push([c, ch, MARGINS.map(m => cs[m] === "auto" ? "auto" : own[m]), own.borderTopLeftRadius]);
  });
  moves.forEach(([c, ch, ms, rad]) => {
    MARGINS.forEach((m, i) => { if (ms[i] && ms[i] !== "0px" && ms[i] !== "auto") { c.style[m] = ms[i]; ch.style[m] = "0px"; } });
    if (rad !== "0px") c.style.borderRadius = rad;
  });
  // a left-aligned card narrower than its block wrapper: shrink the wrapper to the card
  [...root.querySelectorAll(".c.blk, div.c")].filter(hugsNarrow).forEach(c => { c.style.width = "fit-content"; });
}
function hugsNarrow(c) {
  if (c.children.length !== 1 || c.style.width) return false;
  const r = c.getBoundingClientRect(), q = c.firstElementChild.getBoundingClientRect();
  if (!r.width || q.width > r.width - 6 || Math.abs(q.left - r.left) > 1) return false;
  const cs = getComputedStyle(c); return cs.display === "block" && !getComputedStyle(c.parentElement).display.includes("flex");
}
function hugWidth(c) { if (hugsNarrow(c)) c.style.width = "fit-content"; }

// a description as drawn: escaped, with Morphe's bold and italic parts kept (its HTML descriptions, boot.js)
// A list of short bullets ("• A" lines, six or more) is drawn in two columns (Max, Dec 4, Horizontal shelves: "they
// should be all listed. perhaps in two column bullet points? for better readability and compactness")
const sumHtml = t => { const h = s => esc(s).replace(/&lt;(\/?)(b|i)&gt;/g, "<$1$2>"), L = String(t).split("\n"), i = L.findIndex(x => /^• /.test(x)), B = i < 0 ? [] : L.slice(i);
  return B.length >= 6 && B.every(x => /^• .{1,32}$/.test(x)) ? `${i ? h(L.slice(0, i).join("\n")) : ""}<ul class="cols2">${B.map((x, n) => `<li data-i="${n}">${h(x.slice(2))}</li>`).join("")}</ul>` : h(t); };
// Descriptions Morphe writes in code, not in the settings list (empty in the catalogue): worked out from the settings
// as Morphe does. Spoofing side effects: SpoofVideoStreamsSideEffectsPreference.updateUI, one bullet per side effect
// of the chosen client (Max, Dec 1: its text was empty). WebView is taken as up to date, as on a normal phone.
const SPOOF_FX = { tracks: "'Audio Track' menu is missing", stable: "Stable volume is not available", av1: "No AV1 video codec", p720: "Quality may be limited to 720p", orig: "Force original audio is not available", vr: "Sign in to Android VR is required", fail: "Playback may fail at 1 minute", early: "Playback may end 1 second early", js: "If deobfuscation fails, playback may fail", immersive: "360° VR immersive mode is not available" };
const DYN_SUMMARY = {
  // App name on Custom (Max, Dec 2: "this must be made clear when pressing but patching was not done, otherwise it
  // silently does nothing"): Custom is the name given in the "App name" patch option while patching
  // (BaseCustomBrandingPatch customName); without one Morphe leaves Custom out of its list. In the app, where the
  // launcher has that name (MorpheApp.icon("label")), nothing needs saying.
  morphe_custom_branding_name: () => {
    const k = "morphe_custom_branding_name", e = entriesFor(k), last = e[e.length - 1];
    if (!last || !/^custom$/i.test(String(last.label)) || !sameVal(V(k), last.value)) return "";
    let live = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") live = String(MorpheApp.icon("label", String(last.value)) || ""); } catch { /* an older app */ }
    return live ? "" : "Custom uses the name typed into the \u201cApp name\u201d patch option in Morphe Manager while patching. Without one, patch again with a name: Morphe offers Custom only then.";
  },
  morphe_spoof_video_streams_about: () => {
    const c = String(V("morphe_spoof_video_streams_client_type") ?? defaults.morphe_spoof_video_streams_client_type ?? "");
    const fx = c === "ANDROID_CREATOR" ? ["tracks", "stable", "av1", "p720", "orig"] : /^ANDROID_(VR|XR)_DASH$/.test(c) ? ["tracks", "stable", "vr"]
      : /^ANDROID_(VR|XR)_/.test(c) ? ["stable", "vr"] : /^VISIONOS_/.test(c) ? ["fail", "early"] : /^(TV_|MWEB$|WEB$)/.test(c) ? ["js"] : [];
    if (!/^ANDROID_(VR|XR)_/.test(c)) fx.push("immersive"); // (ClientType.supportsVRImmersiveMode: the VR and XR clients)
    return fx.map(f => "• " + SPOOF_FX[f]).join("\n");
  },
};
function summaryFor(k) { const p = PREF[k]; const v = V(k);
  // the engine's words for the clean design (text-plan.js): a description for each state of a switch, or one in place
  // of Morphe's; they already say which state they describe, so no "Off:" goes in front (cleanSum)
  const tp = design === "clean" && textOf(k);
  if (tp && p.type === "boolean" && (tp.on != null || tp.off != null)) return fmtSum(k, (v ? tp.on : tp.off) ?? tp.on ?? tp.off);
  if (tp && tp.summary != null) return fmtSum(k, tp.summary);
  if (DYN_SUMMARY[k] && !p.summary) return DYN_SUMMARY[k]();
  // a list drawn as toggles (listChoices): Morphe's "Enter ... separated by new lines" would ask for typing
  if (p.type === "string" && isListBox(k) && !listJSON(k) && !listNumeric(k) && listNames(k)) return ""; // name lists carry no explanation line (Max, Nov 29: menu items, then the carousel filter)
  if (p.type === "boolean") { const n = design === "clean" && TEXT.norm && normSum(k); if (n) return fmtSum(k, n); return cleanSum(k, fmtSum(k, typedLinesOut(k, (v ? p.summaryOn : p.summaryOff) || p.summary || ""))); } return fmtSum(k, p.summary || ""); }
// The clean design's one shared form for a switch's description (Max, Dec 4: "not one per toggle state ... the
// normalization should be standardized ... a common or shared logic"; "refine logic for future new settings to get a
// seamless conversion"). ONE description that reads true under both positions of the toggle, built from Morphe's words
// by the card's class, so a new or renamed setting converts by itself:
//   Show | Hide ("Hide X"):  the part and where it is: no Hides / Shows in front, except where the verb carries a
//                            comparison ("Show the resolution ... instead of a label": review 1, it lost clarity)
//   On | Off ("Disable X"):  what On keeps, no negation: "Prevents A from B-ing" -> "A B-ing", "Disables / Stops the A" -> "The A"
//   Off | On (others):       what On does: no Enables / "When on," in front
// Kept for all (review 1, Max: "I did not like you removing details on the off state, when it's mentioned originally";
// "turn this off instruction is critical to keep"): Morphe's sentences about the Off state stay, as "When off, ...".
// Review 2 (Max: "We need to try to maintain the original description, just reorganize/optimize it"; "original is
// better" x3): Morphe's own phrasing stays where it already reads fine (", disable to swap" is kept as it is;
// "off-screen" is not reworded; a comparison is not touched).
// Plain words (review 1: "horizontally" -> "sideways" was liked): PLAIN_WORDS. A long inline list ("such as A, B, ...")
// becomes bullets, drawn in two columns (sumHtml; review 1, Horizontal shelves). Returns null when the words fit no
// rule: the card keeps today's text and the engine (textcheck.js) flags it for written words.
const capFirst = t => t.charAt(0).toUpperCase() + t.slice(1);
const PLAIN_WORDS = [[/\bhorizontally\b/gi, "sideways"], [/\bvertically\b/gi, "up or down"], [/\bupwards\b/gi, "up"], [/\bdownwards\b/gi, "down"]];
// a warning tacked on with ", which may ..." is its own sentence (Max, text review 3, Double-tap chapter skip: "the
// sentences being connected makes it seem it's a continuation of the toggle function, when it's more of a warning")
const warnApart = t => t.replace(/,\s*which (may|might|can|could) /i, (m, v) => `. ${capFirst(v.toLowerCase())} `);
const plainWords = t => PLAIN_WORDS.reduce((s, [re, w]) => s.replace(re, m => m[0] === m[0].toUpperCase() ? capFirst(w) : w), t);
const listBullets = t => { const m = /^(.*?)\s+such as\s+(.+?)\.?$/i.exec(t); if (!m) return t; const items = m[2].split(/,\s*(?:and\s+)?|\s+and\s+/).map(x => x.trim()).filter(Boolean);
  return items.length >= 6 && items.every(x => x.length <= 32) ? `${m[1]}:\n${items.map(x => "• " + x).join("\n")}` : t; };
// the list's lead drops when it only repeats the card's title ("Horizontal shelves:" under "Horizontal shelves")
const dropTitleLead = (k, t) => { const L = t.split("\n"); return L.length > 1 && /^• /.test(L[1]) && L[0].replace(/:$/, "").toLowerCase() === String(shownTitle(k)).toLowerCase() ? L.slice(1).join("\n") : t; };
// A setting that works only with one of YouTube's own settings ("This setting only works if autoplay is turned off.
// You can change it in YouTube: Settings → … → Autoplay next video") is locked by that setting (core.js ytAppRules,
// whose lock line and tooltip name it), so the clean description drops the sentence once the lock carries it (Max,
// Dec 4: Hide end screen suggested video; text check, review 1).
const YT_NEED_LINES = /\s*[^\n]*\bonly works if [^.\n]+? is turned (?:on|off)\b[\s\S]*?change it in YouTube:[^\n]*(?:\n[^\n]*(?:→|->)[^\n]*)?/i;
const ytNeedOut = (k, t) => (SHOWS_NOTHING_UNLESS[k] && SHOWS_NOTHING_UNLESS[k].yt ? t.replace(YT_NEED_LINES, "").trim() : t);
function normSum(k) {
  const p = PREF[k], c = cleanOf(k); let t = ytNeedOut(k, typedLinesOut(k, p.summary || ""));
  if (!c || !t || p.summaryOn || p.summaryOff || t.includes("\n")) return null;
  t = t.replace(/^(when (on|enabled)|if (on|enabled)),\s*/i, "").replace(/\bif (turned )?(off|disabled),/gi, "when off,")
    .replace(/(^|\.\s+)when off,/g, (m, a) => a + "When off,").trim().replace(/\s*\.$/, "");
  if (!t) return null;
  const done = x => dropTitleLead(k, listBullets(plainWords(warnApart(capFirst(x)))));
  let m;
  // a sentence that compares ("... on two lines instead of one") stays as the clean design shows it today (Max, text
  // reviews 1 and 2: Show resolution lost clarity without its verb, Show full video title read better without "Shows")
  if (/\b(instead of|rather than)\b/i.test(t)) return null;
  if (c.labels.includes("Hide")) return (m = /^(hides|shows|hide|show)\s+(.+)/i.exec(t)) ? done(m[2]) : done(t);
  if (c.labels[0] === "On") {
    if ((m = /^(?:prevents|disables|stops|blocks)\s+(.+?)\s+from\s+((?:\w+ly\s+)?\w+ing\b.*)$/i.exec(t))) return done(`${m[1]} ${m[2]}`);
    if ((m = /^prevents\s+(\w+ing\b.*)$/i.exec(t))) return done(m[1]);
    if ((m = /^(?:disables|stops|removes)\s+(the\s+.+)$/i.exec(t)) && !/\b(not|never|no)\b/i.test(m[1])) return done(m[1]);
    return null; // "Keeps ...", "Plays the original ...": written words (text plan)
  }
  return (m = /^enables\s+(.+)/i.exec(t)) ? done(m[1]) : done(t);
}
// A switch whose list under it is drawn as toggles (listChoices) drops the lines that say how to type its entries
// (Max, Nov 30: "• Enter a keyword or full name (e.g., Ask, ...)" on Comments carousel filter); a single line left
// loses its bullet
const namedKid = k => (KIDS[k] || []).some(x => PREF[x].type === "string" && isListBox(x) && !listJSON(x) && !listNumeric(x) && listNames(x));
function typedLinesOut(k, t) {
  if (!t || !namedKid(k)) return t;
  const ls = String(t).split("\n").filter(l => !/^\s*[\u2022\u00b7]?\s*(Enter|Type|Add)\b/i.test(l));
  return (ls.filter(l => l.trim()).length === 1 ? ls.map(l => l.replace(/^\s*[\u2022\u00b7]\s*/, "")) : ls).join("\n");
}
// "Disable X" reads "X" in the clean design, with On on the left and Off on the right, but Morphe's
// description still tells what turning it on does ("Disables playlist and live chat panels from opening
// automatically" under "Player popup panels: On | Off" said the opposite of the toggle; Max, Nov 23, again).
// One rule for every such setting: the description names the state it describes ("Off: disables ...").
// A setting with its own On and Off descriptions keeps them.
// A description that says what the switch prevents by doing something ("Prevents dragging ...") reads as what
// On allows instead, with no state in front (Max, Nov 28: remove the "Off" tag from Drag and drop and Horizontal
// drag gesture). Others ("Prevents feeds from refreshing ...") would not read right turned round, and keep it.
// A title whose Hide or Show went to its toggle ("Live streams: Hide | Show") drops the same word from the start of
// its description too: "Hides videos that are live now ..." reads "Videos that are live now ..." (Max, Dec 2: "a pass
// on the descriptions to reduce redundancies like hide on the clean design which moves it to the toggle").
function cleanSum(k, t) {
  const p = PREF[k], c = design === "clean" && cleanOf(k);
  if (t && c && c.labels.includes("Hide") && c.title !== title(k)) { const m = /^(?:hides|shows)\s+(\S)/i.exec(t); return m ? m[1].toUpperCase() + t.slice(m[0].length) : t; }
  if (!t || !c || c.labels[0] !== "On" || p.summaryOn || p.summaryOff) return t;
  if (/^prevents [a-z]+ing\b/i.test(t)) return "Allows " + t.replace(/^prevents\s+/i, "");
  return `${c.labels[1]}: ${t.charAt(0).toLowerCase()}${t.slice(1)}`;
}
// Morphe fills some descriptions at run time (String.format: "Saved videos: %s"). The preview fills the
// same slots, in every place a description shows, so a raw %s never reaches the screen: the setting's own
// value when it has one, else a stand-in from FMT_FILL (slot 1, 2, ...), else an ellipsis.
const FMT_FILL = { morphe_loop_count_clear: ["0"], morphe_series_tracker_completion: () => SERIES_KEYS.map((k, i) => String(seriesSetting(k, [92, 30][i]))), morphe_export_download_folder: ["Download"] };
function fmtSum(k, t) {
  if (!/%(\d+\$)?[sd]/.test(t)) return t;
  const v = V(k), own = v !== undefined && v !== null && v !== "" && typeof v !== "boolean" ? String(v) : null, fill = (typeof FMT_FILL[k] === "function" ? FMT_FILL[k]() : FMT_FILL[k]) || [];
  let n = 0;
  return t.replace(/%%|%(\d+\$)?[sd]/g, (m, pos) => m === "%%" ? "%" : (i => own ?? fill[i] ?? "…")(pos ? parseInt(pos, 10) - 1 : n++));
}
const RANGES = { font_size: [8, 48], travel_duration: [2, 15], width_dip: [100, 400], caption_scale: [50, 300], corner_radius: [0, 24], blur: [0, 100], smoothing: [0, 100], dim_duration: [0, 10] };
const sameVal = (a, b) => String(a) === String(b) || (a !== "" && b !== "" && a != null && b != null && !isNaN(a) && !isNaN(b) && Number(a) === Number(b));
function controlFor(k) {
  const p = PREF[k]; const v = V(k); const dis = !parentsOk(k) ? "disabled" : "";
  let ents = entriesFor(k).filter(e => !(OFF_LIST.has(k) && e.value === "off"));
  // The default (the grey pill) always leads on the far left of a row of choices (Max, Nov 24: Expandable
  // cards under videos, then Play next in queue type, whose default is Native queue). Lists that count
  // (speeds, qualities, sizes: most labels carry a number) keep their order, a default in the middle of a
  // scale would read wrong; so do the long ones drawn as a grid or a dropdown.
  // A default that turns the thing off (Disable) stays at the end where Morphe puts it (Max, Nov 24: Hook/Greetings
  // had Disable first while every other SponsorBlock row ends with it).
  const offDef = ents.some(e => sameVal(e.value, defaults[k]) && OFF_CHOICE.test(String(e.label)));
  if (ents.length > 1 && ents.length <= 8 && !offDef && !sameVal(ents[0].value, defaults[k]) && ents.filter(e => /\d/.test(String(e.label))).length * 2 < ents.length)
    ents = [...ents.filter(e => sameVal(e.value, defaults[k])), ...ents.filter(e => !sameVal(e.value, defaults[k]))];
  if (OFF_LIST.has(k) && String(v) === "off") return "";
  // up to 8 choices: a row of pills; 9 to 16 (icon styles, theme colours, qualities): a 3-column grid
  // of pills built from the same entries, so it follows whatever list Morphe ships; more: a dropdown
  if (ents.length && ents.length <= 16) return `<div class="ctl optgrid">${ents.map(e => `<button class="opt${NEG_WORD.has(String(e.label)) ? " neg" : ""}${sameVal(e.value, defaults[k]) ? " def" : ""}${OFF_CHOICE.test(String(e.label)) ? " offw" : ""}" data-set="${k}" data-val="${esc(e.value)}" aria-pressed="${sameVal(e.value, v)}" ${dis}><span class="ol">${esc(e.label)}${isNewVal(k, e.value) ? NEW_TAG : ""}</span></button>`).join("")}</div>`; // .ol: the label sits over the gliding colour, the colour over the pill borders
  // more than 16: a button that opens the choices as one of the editor's own dialogs (Max, Nov 25: the system's
  // dropdown was plain white in every design and had no pop-in), growing out of the button (openDialog)
  if (ents.length) { SEL_ENTS[k] = ents; const cur = ents.find(e => sameVal(e.value, v)); return `<div class="ctl"><button class="selbtn" data-selbtn="${k}" ${dis} aria-haspopup="listbox" aria-label="${esc(shownTitle(k))}"><span>${esc(cur ? cur.label : String(v ?? ""))}</span>${I("expand")}</button></div>`; }
  if (p.type === "integer" || p.type === "float" || p.type === "long") {
    const r = Object.entries(RANGES).find(([n]) => k.includes(n));
    // a range Morphe states in the description ("0-5000 ms", "(5-75)") makes a slider too, so a new
    // setting with one needs no entry here
    const sr = /\(?(\d+)\s*[-–]\s*(\d+)\s*(ms|dp|sp|%)?\)/.exec(String(p.summary || ""));
    // Morphe's own range and step (its SeekBarConfig, catalogue "range") win; the guesses below are for a
    // slider the catalogue does not know yet (Max, Nov 28: correctness pass, caption size went to 300% here
    // while Morphe stops at 150%)
    const sb = p.range;
    if (sb || r || sr || /opacity|scale|strength|display_area/.test(k)) {
      const [min, max] = sb ? [sb.min, sb.max] : r ? r[1] : sr ? [Number(sr[1]), Number(sr[2])] : [0, 100], step = sb && sb.step > 0 ? sb.step : 1;
      return `<div class="ctl side whl">${wheelHTML(k, min, max, step, v, dis)}<input class="wsrc" type="range" min="${min}" max="${max}" step="${step}" value="${v}" data-set="${k}" style="--pct:${max > min ? Math.round((v - min) / (max - min) * 1000) / 10 : 0}%;--pf:${max > min ? Math.round((v - min) / (max - min) * 1000) / 1000 : 0}" ${dis} tabindex="-1" aria-hidden="true"><span class="val" data-val-of="${k}">${v}</span></div>`;
    }
    // a number without a stated range: the same wheel, open-ended upward (and below 0 only if it already is)
    const st = p.type === "float" ? .05 : 1, n = Number(v) || 0;
    return `<div class="ctl side whl">${wheelHTML(k, Math.min(0, n), Infinity, st, n, dis)}<input class="wsrc" type="number" value="${v}" data-set="${k}" ${dis} tabindex="-1" aria-hidden="true" step="${st}"></div>`;
  }
  if (p.type === "string") {
    // Morphe opens the system file picker for these; the preview does the same (FILE_PICK: what each one takes)
    if (p.widget === "NonInteractivePreference" && /_file$/.test(k)) { const fp = FILE_PICK[k] || FILE_PICK.image; return `<div class="ctl side"><label class="opt filepick" ${dis ? 'aria-disabled="true"' : ""}>${I(fp.icon)}${v ? "Change " + fp.word : "Choose " + fp.word}<input type="file" accept="${fp.accept}" data-file="${k}" ${dis} hidden></label>${v ? `<span class="val">${esc(v)}</span>` : ""}</div>`; }
    if (isColor(k)) return `<div class="ctl side"><button class="colpill" data-color="${k}" style="--c:${colCss(v)}" ${dis} aria-label="${esc(shownTitle(k))}: ${esc(v)}"></button><span class="val" data-val-of="${k}">${esc(v)}</span></div>`;
    if (isListBox(k)) return listBox(k, dis);
    // Navigation buttons order, Toolbar buttons order: the buttons in their order, and a press opens Morphe's dialog
    // of drag handles (orderDialog; Max, Dec 1: the description says to drag buttons, and there were none)
    if (ORDER_KEYS.has(k)) return `<div class="ctl"><button class="selbtn ordbtn" data-ordbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}"><span class="ordic">${orderList(k).filter(b => b.shown).map(b => b.icon ? I(b.icon) : `<b>${esc(b.label.slice(0, 1))}</b>`).join("")}</span>${I("dragh")}</button></div>`;
    // a text value (API endpoint, Submitter name): a box that opens the value in one of the editor's dialogs, grown
    // out of the box like every popup; the dialog rides up under the top bar while it has the keyboard (textDialog;
    // Max, Dec 1)
    return `<div class="ctl"><button class="selbtn txtbtn" data-txtbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}: ${esc(v ?? "")}"><span>${esc(v ?? "")}</span>${I("pencil")}</button></div>`;
  }
  return "";
}
// Settings that hold a list as text, one entry per line (speeds, filter words, channel whitelists):
// one shared editor for all of them. Each entry is a chip with a remove button, and a field at the end
// adds one (Enter or +). It reads and writes exactly Morphe's format, the entries joined by new lines,
// so Morphe parses what it always did.
// Only a list of words, names or numbers becomes chips (Max, Nov 25: "Edit video effects" in Miscellaneous,
// a setting this editor doesn't know that holds code, showed hundreds of removable pills of garbled code).
// Code, JSON objects, long lines or a very long list keep a plain text field (or Morphe's own editor, app-pre.js).
const LIST_MAX = 60;
const wordLine = t => t.length <= 80 && !/[{}<>;=\\`]|":|^\s*"|\b(function|return|var|const)\b/.test(t);
const isListBox = k => {
  if (PREF[k].type !== "string" || !(String(PREF[k].default ?? "").includes("\n") || /strings|phrases|speeds|whitelist|filter/.test(k))) return false;
  if (/_channel_whitelist$/.test(k)) return true;
  const v = String(V(k) ?? PREF[k].default ?? "");
  if (/^\s*[[{]/.test(v)) return false; // JSON that isn't a channel whitelist
  const items = listItems(k, v);
  return items.length <= LIST_MAX && items.every(wordLine);
};
const listNumeric = k => /speeds/.test(k);
// Channel whitelists are stored by Morphe as JSON ([{"id":"UC…","name":"Fjord & Timber"}]), not one per line.
// Their chips show the names and can be removed; channels are added from a video's ⋮ menu (Morphe needs the
// channel id), so they have no add field. Their format is kept exactly, so Morphe still parses it.
const listJSON = k => /_channel_whitelist$/.test(k);
function jsonEntries(v) { try { const a = JSON.parse(String(v || "[]")); return Array.isArray(a) ? a.filter(e => e && typeof e === "object") : []; } catch (e) { return []; } }
function listItems(k, from = V(k)) {
  if (listJSON(k)) return jsonEntries(from).map(e => String(e.name || e.id || "")).filter(Boolean);
  const v = String(from ?? "");
  // older or hand-typed values may use spaces or commas; Morphe's own default is one per line
  const parts = v.includes("\n") || !listNumeric(k) ? v.split("\n") : v.split(/[\s,]+/);
  return parts.map(x => x.trim()).filter(Boolean);
}
// A list whose Morphe description names its entries ("Enter a keyword or full name (e.g., Ask, Community,
// Hype, Listen)", Comments carousel filter) gets one toggle per name instead of typing (Max, Nov 25), two to
// a line like a family of switches. Hide adds the name as its own line, Show takes that line out, so the value
// stays Morphe's newline list and Morphe matches it as before (title.contains, case as written). A line that
// was typed before (or in Morphe) and isn't one of the names gets a toggle of its own, so nothing is lost;
// one switched to Show keeps its toggle until the editor reloads. The names are read from the description, of
// the setting or of its parent, so a name Morphe adds there shows up on its own.
let lchPeek = null; // a list name just tapped ({ k, name, t }): its menu picture marks where that item sits
function setLchPeek(v) { return (lchPeek = v); } // set from another file
const lchOff = {}; // names switched to Show in this visit that aren't Morphe's: their toggles stay
// Menus whose filter takes the names of YouTube's own menu items, which Morphe's description does not list:
// the items those menus really have (YouTube's English names). LayoutComponentsFilter: the Library / You
// bottom menu hides an item whose name CONTAINS a line (hideAccountItem; Downloads is a video lockup the name
// can't reach, it has its own switch), the feed flyout menu one whose WHOLE name is a line, any case
// (isFlyoutMenuFiltered). Max, Nov 29: toggles of the real items, no box to type in.
const LIST_NAMES = {
  morphe_hide_account_menu_filter_strings: ["Your videos", "Your movies", "Your clips", "Your courses", "Your Premium benefits", "Get YouTube Premium", "Purchases and memberships", "Time watched", "Your data in YouTube", "Help & feedback"],
  // Channel tab filter (Max, Dec 1: as toggles): the tabs of a channel page; Morphe hides a tab whose name equals an entry
  // (LayoutComponentsFilter.hideChannelTab, any case). Community is the older name of Posts.
  morphe_hide_channel_tab_filter_strings: ["Home", "Videos", "Shorts", "Live", "Podcasts", "Courses", "Playlists", "Posts", "Community", "Store", "Releases", "Membership"],
  morphe_hide_feed_flyout_menu_filter_strings: ["Play next in queue", "Add to queue", "Save to Watch later", "Save to playlist", "Download video", "Share", "Not interested", "Don't recommend channel", "Report"],
};
// Switches of their own that hide an item of the same menu, drawn among the list's toggles at the item's place
// (Max, Nov 30: Downloads sat apart under the Library / You bottom menu filter's toggles; Morphe keeps it a
// separate switch because the name filter can't reach that item). [name, switch, index in the names]
const LIST_SWITCHES = { morphe_hide_account_menu_filter_strings: [["Downloads", "morphe_hide_account_menu_downloads", 1]] };
// the list a switch is drawn in, while that list is drawn as toggles and the switch hangs under the same parents
// (Morphe 2.5.0-dev.8 made Downloads a switch of its own outside "Hide Library / You bottom menu": drawn in the
// list it would vanish while that menu switch is off, so it keeps its own row); else the switch keeps its own row
const sameParents = (k, x) => (PREF[k].parents || []).every(p => (PREF[x].parents || []).some(q => q.key === p.key));
const inlineSwOf = x => { for (const [k, l] of Object.entries(LIST_SWITCHES)) if (PREF[k] && PREF[x] && l.some(e => e[1] === x) && sameParents(k, x) && isListBox(k) && listNames(k)) return k; return null; };
function listNames(k) {
  if (LIST_NAMES[k]) return LIST_NAMES[k];
  const src = [PREF[k].summary, ...(PREF[k].parents || []).map(x => PREF[x.key]?.summary)].map(t => /\(e\.g\.,?\s*([^)]+)\)/i.exec(String(t || ""))).find(Boolean);
  return src ? src[1].split(",").map(x => x.trim().replace(/\.$/, "")).filter(Boolean) : null;
}
function listChoices(k, dis) {
  const names = listNames(k), items = listItems(k);
  const all = [...names, ...items.filter(t => !names.includes(t)), ...(lchOff[k] || []).filter(t => !names.includes(t) && !items.includes(t))];
  const tog = (t, on) => design === "clean"
    ? `<button class="lt7" role="switch" data-lch="${esc(t)}" aria-checked="${on}" data-at="${on ? "l" : "r"}" data-tone="${on ? "neg" : "pos"}" ${dis} aria-label="${esc(t)}: ${on ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`
    : `<button class="sw" role="switch" data-lch="${esc(t)}" aria-checked="${on}" ${dis} aria-label="Hide ${esc(t)}"></button>`;
  // long names (menu items) one to a line, so they are read whole instead of cut (Max, Nov 29)
  const one = all.reduce((n, t) => n + t.length, 0) / Math.max(1, all.length) > 12;
  const cells = all.map(t => `<span class="lchc"><span class="lchn">${esc(t)}</span>${tog(t, items.includes(t))}</span>`);
  // a menu item with a switch of its own (LIST_SWITCHES): the same toggle, bound to that switch (data-sw)
  (LIST_SWITCHES[k] || []).filter(([, x]) => inlineSwOf(x) === k).forEach(([t, x, i]) => { const on = !!V(x);
    const b = design === "clean"
      ? `<button class="lt7" role="switch" data-sw="${x}" aria-checked="${on}" data-at="${on ? "l" : "r"}" data-tone="${on ? "neg" : "pos"}" ${dis} aria-label="${esc(t)}: ${on ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`
      : `<button class="sw" role="switch" data-sw="${x}" aria-checked="${on}" ${dis} aria-label="Hide ${esc(t)}"></button>`;
    cells.splice(Math.min(i, cells.length), 0, `<span class="lchc" data-lchsw="${x}"><span class="lchn">${esc(t)}</span>${b}</span>`); });
  return `<div class="ctl lch2${one ? " one" : ""}" data-lst="${k}">${cells.join("")}</div>`;
}
function listChoose(k, t) {
  lchPeek = null;
  const items = listItems(k), i = items.indexOf(t);
  if (i >= 0) { items.splice(i, 1); if (!listNames(k).includes(t)) (lchOff[k] ||= []).includes(t) || lchOff[k].push(t); }
  else { const names = listNames(k); items.push(t); items.sort((a, b) => (names.indexOf(a) + 1 || 1e3) - (names.indexOf(b) + 1 || 1e3)); }
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.join("\n")); afterChange(k, before);
}
function listBox(k, dis) {
  if (!listJSON(k) && !listNumeric(k) && listNames(k)) return listChoices(k, dis);
  const items = listItems(k), num = listNumeric(k);
  const chips = items.map((t, i) => `<span class="lchip" data-t="${esc(t)}">${esc(t)}${num ? "×" : ""}<button class="lx" data-lx="${i}" ${dis} aria-label="Remove ${esc(t)}">${I("close")}</button></span>`).join("");
  // a channel whitelist (Morphe keeps channels by their ID): a channel's ID or link can be pasted here too (Max,
  // Dec 1: there was no way to add one in the editor); the ⋮ menu of a video still adds by tapping
  if (listJSON(k)) return `<div class="ctl lst" data-lst="${k}">${chips}
    <span class="ladd"><input class="lin" data-lin="${k}" ${dis} placeholder="Channel link or ID" autocapitalize="off" spellcheck="false" aria-label="Add to ${esc(shownTitle(k))}"><button class="lplus" data-ladd="${k}" ${dis} aria-label="Add">${I("plus")}</button></span><span class="lhint">or from a video's ⋮ menu</span></div>`;
  return `<div class="ctl lst" data-lst="${k}">${chips}
    <span class="ladd"><input class="lin" data-lin="${k}" ${dis} placeholder="${num ? "Add speed" : "Add entry"}" ${num ? 'inputmode="decimal"' : ""} aria-label="Add to ${esc(shownTitle(k))}"><button class="lplus" data-ladd="${k}" ${dis} aria-label="Add">${I("plus")}</button></span></div>`;
}
// returns an error to show, or null once the entry is added
// The list editor moves (Max, Nov 30: Custom filter, "this part of the UI is not animated"): a new entry grows out
// of the field it was typed in, a removed one shrinks away where it was, the others glide to their new places, and
// the field glides with them. One helper for every list of chips (filters, speeds, channel whitelists).
function listFlip(k, fn, added, removed) {
  const sel = `[data-lst="${CSS.escape(k)}"]`, box0 = document.querySelector(sel);
  if (!box0 || GLIDE_REDUCED.matches) return fn();
  const was = new Map(); box0.querySelectorAll(".lchip").forEach(c => was.set(c.dataset.t, c.getBoundingClientRect()));
  const add0 = box0.querySelector(".ladd")?.getBoundingClientRect(), gone = removed != null ? [...box0.querySelectorAll(".lchip")].find(c => c.dataset.t === removed) : null;
  const ghost = gone && (() => { const r = gone.getBoundingClientRect(), g = gone.cloneNode(true); g.removeAttribute("data-t"); g.classList.add("lghost"); g.querySelector("button")?.setAttribute("tabindex", "-1"); return { g, r }; })();
  const out = fn();
  const box = document.querySelector(sel); if (!box) return out;
  const spring = cssVar("--spring") || "ease-out", dur = 460;
  box.querySelectorAll(".lchip").forEach(c => {
    const r = c.getBoundingClientRect(), o = was.get(c.dataset.t);
    if (o) { const dx = o.left - r.left, dy = o.top - r.top; if (Math.abs(dx) + Math.abs(dy) > .5) c.animate([{ transform: `translate(${dx}px, ${dy}px)` }, { transform: "none" }], { duration: dur, easing: spring }); }
    else if (c.dataset.t === added && add0) { // out of the field
      const dx = add0.left + 11 - r.left, dy = add0.top + add0.height / 2 - (r.top + r.height / 2);
      c.animate([{ transform: `translate(${dx}px, ${dy}px) scale(.6)`, opacity: 0 }, { opacity: 1, offset: .35 }, { transform: "none", opacity: 1 }], { duration: dur + 80, easing: spring });
    }
  });
  const add1 = box.querySelector(".ladd"), r1 = add1?.getBoundingClientRect();
  if (add0 && r1) { const dx = add0.left - r1.left, dy = add0.top - r1.top; if (Math.abs(dx) + Math.abs(dy) > .5) add1.animate([{ transform: `translate(${dx}px, ${dy}px)` }, { transform: "none" }], { duration: dur, easing: spring }); }
  if (ghost) { // the removed entry shrinks where it was, over the others gliding in
    const br = box.getBoundingClientRect(), { g, r } = ghost;
    Object.assign(g.style, { position: "absolute", left: `${r.left - br.left}px`, top: `${r.top - br.top}px`, width: `${r.width}px`, height: `${r.height}px`, margin: 0, pointerEvents: "none", zIndex: 1 });
    if (getComputedStyle(box).position === "static") box.style.position = "relative";
    box.appendChild(g);
    g.animate([{ transform: "none", opacity: 1 }, { transform: "scale(.6)", opacity: 0 }], { duration: 240, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" }).onfinish = () => g.remove();
  }
  return out;
}
// an entry that is already there, or a speed out of range: the field shakes, the entry it matches pulses
function listNope(k, t) {
  const box = document.querySelector(`[data-lst="${CSS.escape(k)}"]`); if (!box || GLIDE_REDUCED.matches) return;
  box.querySelector(".ladd")?.animate([{ transform: "none" }, { transform: "translateX(-5px)" }, { transform: "translateX(4px)" }, { transform: "translateX(-2px)" }, { transform: "none" }], { duration: 320, easing: "ease-out" });
  const same = [...box.querySelectorAll(".lchip")].find(c => c.dataset.t === t || (listNumeric(k) && Number(c.dataset.t) === Number(String(t).replace(",", "."))));
  same?.animate([{ transform: "none", boxShadow: "0 0 0 0 transparent" }, { transform: "scale(1.08)", boxShadow: "0 0 0 2px var(--m-primary)", offset: .4 }, { transform: "none", boxShadow: "0 0 0 0 transparent" }], { duration: 520, easing: "ease-out" });
}
// Match whole words (Max, Dec 1: "no toggle"). Morphe has no switch for it: a keyword in double quotes matches only
// whole words (KeywordContentFilter). The row gets a toggle that writes those quotes into Keywords to hide: On puts
// every keyword in quotes, and keywords added while it is on get them; Off takes them off. With every keyword quoted
// it reads On, so the list typed by hand on the phone shows the same. With no keywords yet it remembers the choice.
const WHOLE_WORDS = "morphe_hide_keyword_content_about_whole_words", KW_LIST = "morphe_hide_keyword_content_phrases";
let wwWanted = false;
const wwQuoted = t => t.length > 1 && t.startsWith('"') && t.endsWith('"');
function wholeWordsOn() { const it = PREF[KW_LIST] ? listItems(KW_LIST) : []; return it.length ? it.every(wwQuoted) : wwWanted; }
function setWholeWords(on) {
  wwWanted = on; tapFeel("tick");
  const it = PREF[KW_LIST] ? listItems(KW_LIST) : [];
  if (!it.length) return renderList();
  listSet(KW_LIST, it.map(t => on ? (wwQuoted(t) ? t : `"${t}"`) : wwQuoted(t) ? t.slice(1, -1) : t));
}
ROW_TOGGLES[WHOLE_WORDS] = { on: wholeWordsOn, flip: () => setWholeWords(!wholeWordsOn()) };
function wwToggle(k) {
  const on = wholeWordsOn(), t = esc(shownTitle(k));
  return design === "clean"
    ? `<button class="lt7" role="switch" data-sw="${k}" aria-checked="${on}" data-at="${on ? "r" : "l"}" data-tone="${on ? "pos" : "neg"}" aria-label="${t}: ${on ? "On" : "Off"}"><i></i><span>Off</span><span>On</span></button>`
    : `<button class="sw" role="switch" data-sw="${k}" aria-checked="${on}" aria-label="${t}"></button>`;
}
function listAdd(k, raw) {
  const t = String(raw).trim(); if (!t) { listNope(k, ""); return null; }
  const err = listAdd0(k, t); if (err) listNope(k, t); return err;
}
// the channel ID in what was pasted: UC and 22 more letters, alone or in a link (youtube.com/channel/UC...)
const channelIdIn = t => (/(?:^|\/channel\/|[^A-Za-z0-9_-])(UC[A-Za-z0-9_-]{22})(?![A-Za-z0-9_-])/.exec(String(t)) || [])[1] || null;
function listAdd0(k, t) {
  if (listJSON(k)) { // Morphe's own entries: {"id": channel ID, "name": channel name}; the name fills in once Morphe sees the channel
    const id = channelIdIn(t); if (!id) return /@/.test(t) ? "A @handle can't be read here: add it from a video's ⋮ menu, or paste the channel's link" : "Paste a channel link or ID (it starts with UC)";
    const es = jsonEntries(V(k)).filter(e => e.name || e.id); if (es.some(e => e.id === id)) return "Already in the list";
    es.push({ id, name: "" });
    listFlip(k, () => { ensureMod(); touchSel(k); const before = state[k]; setPref(k, JSON.stringify(es)); afterChange(k, before); }, id); return null;
  }
  const items = listItems(k);
  if (listNumeric(k)) { const n = Number(t.replace(",", ".")); if (!(n > 0 && n <= 8)) return "Enter a speed between 0.05 and 8"; if (items.some(x => Number(x) === n)) return "Already in the list"; items.push(String(n).includes(".") ? String(n) : n.toFixed(1)); if (!/cycle/.test(k)) items.sort((a, b) => a - b); } // a cycle keeps its order: it is the order taps go through
  else { if (k === KW_LIST && wholeWordsOn() && !wwQuoted(t)) t = `"${t}"`; if (items.includes(t)) return "Already in the list"; items.push(t); }
  const shown = listNumeric(k) ? items.find(x => Number(x) === Number(t.replace(",", "."))) : t;
  listFlip(k, () => listSet(k, items), shown); return null;
}
function listRemove(k, i) {
  const t = listItems(k)[i];
  return listFlip(k, () => listRemove0(k, i), null, t);
}
function listRemove0(k, i) {
  if (!listJSON(k)) { const items = listItems(k); items.splice(i, 1); return listSet(k, items); }
  const es = jsonEntries(V(k)).filter(e => e.name || e.id); es.splice(i, 1);
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, es.length ? JSON.stringify(es) : ""); afterChange(k, before);
}
function listSet(k, items) { if (listJSON(k)) { ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.length ? JSON.stringify(items.map(n => ({ id: n, name: n }))) : ""); afterChange(k, before); return; }
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.join("\n")); afterChange(k, before); } // (the keyboard stays away: typing again takes a new press on the box, Max, Dec 1)
const whereOf = x => { const s = sectionOf(x); return s !== section ? ` (${esc(SECTIONS.find(z => z.id === s)?.title || "Miscellaneous")})` : ""; };
// a choice's name in the list the setting shows (the version's own choices first, then the catalogue's), so a rule naming
// two choices names both (Max, Dec 2: Glass miniplayer said only "Minimal 2" was needed, though Minimal works too)
const entryLabelOf = (x, v) => (entriesFor(x) || []).find(e => String(e.value) === v)?.label || (PREF[x].entries || []).find(e => String(e.value) === v)?.label;
function shortNeed(k) {
  if (!classicParentsOk(k)) {
    // Morphe's "any of these" parents are all named (Max, Dec 2: Use on any external display named only Automotive
    // layout, though Auto-hide navigation bar on car displays unlocks it too), when none of them is on
    const anyPs = PREF[k].parents.filter(x => x.mode === "any" && PREF[x.key]), offAll = PREF[k].parents.filter(x => x.mode !== "any").every(x => x.mode === "not" ? !state[x.key] : !!state[x.key]);
    if (anyPs.length > 1 && offAll) return `Needs ${anyPs.map(x => `“${shownTitle(x.key)}”`).join(" or ")} ${stateWord(anyPs[0].key, true)}`;
    const b = PREF[k].parents.find(x => x.mode === "not" ? !!state[x.key] : !state[x.key]) || PREF[k].parents[0]; return `Needs “${shownTitle(b.key)}” ${stateWord(b.key, b.mode !== "not")}`; // the setting named, not "Parent setting" (Max, Nov 29)
  }
  if (needsTablet(k)) return "Only on tablets and large screens";
  { const er = editorRuleUnmet(k); if (er && er.short) return er.short; } // (one of YouTube's own settings: core.js ytAppRules)
  // what unlocks it, named (Max, Nov 29: "Parent setting must be enabled" under a theme whose custom colour
  // needs the choice Custom read as a switch somewhere else)
  const c = unmetClauses(k)[0], keys = c ? [...new Set([...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1]))].filter(x => PREF[x] && inVersion(x)) : [];
  if (keys.length === 1) {
    const x = keys[0], vals = [...new Set([...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => m[1]))];
    const ls = vals.map(v => entryLabelOf(x, v)).filter(Boolean);
    if (ls.length) return `Needs ${ls.map(l => `“${l}”`).join(" or ")} in ${shownTitle(x)}`;
    if (PREF[x].type === "boolean") return `Needs ${shownTitle(x)} ${stateWord(x, !new RegExp(`!\\s*\\(?S\\("${x}"`).test(c))}`;
  } else if (keys.length > 1 && c.includes("||")) {
    // one value in any of several settings (a Speed swipe zone on the left, right or top): they are marked
    const ls = [...new Set(keys.flatMap(x => [...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => entryLabelOf(x, m[1]))))];
    if (ls.length === 1 && ls[0]) return `Needs “${ls[0]}” in one of the marked settings`;
  }
  return /S\("/.test(String(PREF[k].availability || "")) ? "Parent setting must be enabled" : "Not available with the current settings";
}
// Part of what the setting does is done by a patch this build doesn't have (app-pre.js markPartPatches; Max, Dec 3:
// "Hide movies section" On, movies still on Home without "Hide ads"): the card says so in the warning colour,
// so the switch doesn't promise more than it does. Only in the app, where Morphe says which rows exist.
const partLine = k => { const m = PREF[k] && PREF[k].partMissing; return m && m.length ? `<div class="sum need part">${I("info")}<span>Works only in part: needs the ${m.map(n => `“${esc(n)}”`).join(" and ")} patch${m.length > 1 ? "es" : ""}, which this build doesn't have</span></div>` : ""; };
function needText(k) {
  if (!classicParentsOk(k)) { const any = PREF[k].parents.filter(x => x.mode === "any"), all = PREF[k].parents.filter(x => x.mode !== "any"), say = x => `“${esc(shownTitle(x.key))}” set to ${stateWord(x.key, x.mode !== "not")}${whereOf(x.key)}`;
    return "Needs " + [...all.map(say), ...(any.length ? [any.map(say).join(" or ")] : [])].join(", "); } // Morphe's "any of these": one of them is enough
  if (needsTablet(k)) return deviceWhy(k); // one wording for every device lock
  const er = editorRuleUnmet(k); if (er) return er.need;
  const un = unmetClauses(k).map(clauseText).filter(Boolean);
  if (un.length) return "Needs " + un.join(" and ");
  const ap = (PREF[k].availabilityParents || []).filter(x => PREF[x]);
  return ap.length ? `Not available with the current ${ap.map(x => `“${esc(shownTitle(x))}”`).join(", ")}` : "Not available here";
}
// an editor rule (core.js SHOWS_NOTHING_UNLESS) that keeps k locked now: its own words and the setting to change
const editorRuleUnmet = k => { const r = SHOWS_NOTHING_UNLESS[k]; return r && !evalRule(r.rule, ruleVal) ? r : null; };
// A Morphe availability rule split at its top-level "and"s, keeping the parts that are not met now (Max,
// Nov 25: Glass miniplayer needs a bar miniplayer AND the glass navigation bar; it said "one of these", led
// to the first only, and setting it left the card locked with nothing more to do). Each part names its
// settings and the values that unlock it, and the lock leads to the first part still unmet.
function splitAnd(rule) {
  let r = String(rule).trim();
  const wraps = t => { if (t[0] !== "(") return false; let d = 0, q = null; for (let i = 0; i < t.length; i++) { const c = t[i]; if (q) { if (c === q && t[i - 1] !== "\\") q = null; continue; } if (c === '"' || c === "'") q = c; else if (c === "(") d++; else if (c === ")" && --d === 0 && i < t.length - 1) return false; } return true; };
  while (wraps(r)) r = r.slice(1, -1).trim();
  const out = []; let d = 0, q = null, from = 0;
  for (let i = 0; i < r.length; i++) { const c = r[i]; if (q) { if (c === q && r[i - 1] !== "\\") q = null; continue; } if (c === '"' || c === "'") q = c; else if (c === "(") d++; else if (c === ")") d--; else if (!d && c === "&" && r[i + 1] === "&") { out.push(r.slice(from, i).trim()); from = i + 2; i++; } }
  out.push(r.slice(from).trim());
  return out.filter(Boolean);
}
function unmetClauses(k) {
  const av = PREF[k] && PREF[k].availability; if (!av) return [];
  const get = ruleVal;
  return splitAnd(av).filter(c => { try { return !evalRule(c, get); } catch { return true; } });
}
function clauseText(c) {
  const keys = [...new Set([...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1]))].filter(x => PREF[x] && inVersion(x));
  if (!keys.length) return "";
  const label = (x, v) => entryLabelOf(x, v);
  const one = x => {
    const vals = [...new Set([...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => m[1]))];
    if (vals.length) { const ls = vals.map(v => label(x, v)).filter(Boolean); return `“${esc(shownTitle(x))}” set to ${ls.length ? ls.join(" or ") : vals.join(" or ")}${whereOf(x)}`; }
    if (PREF[x].type === "boolean") return `“${esc(shownTitle(x))}” ${stateWord(x, !new RegExp(`!\\s*\\(?S\\("${x}"`).test(c))}${whereOf(x)}`;
    return `a different “${esc(shownTitle(x))}”${whereOf(x)}`;
  };
  return keys.length === 1 ? one(keys[0]) : (c.includes("||") ? "one of " : "") + keys.map(one).join(c.includes("||") ? " or " : " and ");
}
// The setting to visit so that k becomes available.
function blockerOf(k) {
  const p = PREF[k];
  if (!classicParentsOk(k)) return (p.parents.find(x => x.mode === "not" ? !!state[x.key] : !state[x.key]) || p.parents[0]).key;
  const er = editorRuleUnmet(k); if (er && PREF[er.lead]) return er.lead;
  const un = unmetClauses(k), first = un.length ? [...un[0].matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1]) : [];
  const cands = [...new Set([...first, ...availKeys(k)])].filter(x => PREF[x] && inVersion(x));
  // the setting Morphe's own description names first ("Requires the glass navigation bar": Max, Dec 2, Glass
  // miniplayer took him to Miniplayer type), then one on this screen (e.g. a DeArrow title place) over one on
  // another screen
  return cands.find(x => namedIn(k, x)) || cands.find(x => sectionOf(x) === section) || cands[0] || null;
}
// a setting named where k's description says what it needs ("Requires the glass navigation bar"), by its title
// without a leading "Enable"
const NEEDS_SAID = /\b(?:requires?|needs?|only (?:works|available) (?:with|when)|depends on)\b[^.\n]*/gi;
const plainT = t => String(t || "").toLowerCase().replace(/['"‘’“”]/g, "").replace(/^enable\s+/, "").trim();
const namedIn = (k, x) => { const t = plainT(PREF[x]?.title), said = plainT((String(PREF[k].summary || "").match(NEEDS_SAID) || []).join(" ")); return t.length > 3 && said.includes(t); };
const availKeys = k => [...new Set([...(PREF[k].availabilityParents || []), ...[...String(PREF[k].availability || "").matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1])])].filter(x => x !== k);
const dependsOn = (k, parent) => PREF[k].parents.some(x => x.key === parent) || availKeys(k).includes(parent);
// The setting on another screen that k was unlocked through (via the popup): k then offers "More" to reach it again.
const borrowedParent = k => [...PREF[k].parents.map(x => x.key), ...availKeys(k)].find(x => borrowed[section] && borrowed[section].has(x) && sectionOf(x) !== section);

// Rows that are a button in Morphe (it runs something instead of storing a value) get a button here too.
// In the app a tap runs Morphe's own row (app-post.js, MorpheApp.action), so its dialog opens exactly as
// in the regular settings; the web preview shows the same dialog with Morphe's texts.
const ACTION_ROWS = {
  morphe_loop_count_clear: { btn: "Clear", icon: "reset", ask: "Clear saved loop counts?", msg: "The videos of your playlists forget their loop count, and Loop video no longer turns on when a playlist plays them", ok: "Clear", done: "Saved loop counts cleared" },
  morphe_pref_import_export: { btn: "Open", icon: "copy", run: () => importExportDialog() },
  // Settings menu filter (SettingsMenuFilterPickerPreference): the editor's own dialog, in the app too (own)
  morphe_settings_menu_filter: { btn: "Open", icon: "tune", own: true, run: () => menuFilterDialog() },
  // Series Tracker's own rows (BackupPreference, CompletionPreference; Max, Dec 2: Backup and restore did nothing, and
  // the phone said it was not available): in the app Morphe's own sheet opens, here its copy
  morphe_series_tracker_backup: { btn: "Open", icon: "save", run: () => seriesBackupDialog() },
  morphe_series_tracker_completion: { btn: "Edit", icon: "tune", run: () => seriesCompletionDialog() },
};
// Info rows (Max, Dec 1: "cards like this, that are informative, rather than having a function cannot be displayed
// inside a settings pill as that's reserved for functions"): Morphe's rows that only explain (a screen's About text,
// an attribution, guidelines, a note about another setting) are drawn as a plain note between the cards, with an
// info icon and no card around them (renderList takes them out of their group; list.css .row.note).
const NOTE_KEY = /_(about|about_api|attribution|info|guidelines|not_available)$/;
const isNote = k => { const p = PREF[k]; return !!p && p.widget === "NonInteractivePreference" && !p.type && !ACTION_ROWS[k] && !ROW_TOGGLES[k] && !SCN[k] && !DEMOS[k] && !/^morphe_settings_screen_/.test(k) && NOTE_KEY.test(k.replace(/:.*/, "")) && !/(Tap|Click) here to (continue|fetch)/i.test(String(p.summary || "")); };
const NOTE_CARD = /^<div class="row note[ "]/;
// Import / Export as Morphe's own dialog has it (AbstractPreferenceFragment.showImportExportTextDialog,
// Setting.exportToJson / importFromJSON): the settings that differ from their default, sorted by key, as
// JSON lines without the outer braces, editable; Export to file / Import from file; Save applies the text (a
// setting it names takes that value, every other setting goes back to its default), Copy copies it,
// Cancel closes. The messages are Morphe's. In the app Morphe's own dialog opens instead (app-post.js).
const IE_KINDS = new Set(["boolean", "integer", "long", "float", "string", "enum"]);
const ieKeys = () => Object.keys(PREF).filter(k => IE_KINDS.has(PREF[k].type));
function exportText() {
  const lines = ieKeys().filter(k => !sameVal(state[k], defaults[k])).sort().map(k => `${JSON.stringify(k)}:${JSON.stringify(state[k])}`);
  return lines.join(",\n");
}
function importText(text) {
  if (text === exportText()) return;
  let t = text.trim(), json;
  if (!/^\{/.test(t)) t = "{" + t + "}"; // Morphe adds the braces it leaves out of the export
  try { json = JSON.parse(t); if (!json || typeof json !== "object" || Array.isArray(json)) throw new Error("Not a JSON object"); }
  catch (e) { snack(`Import failed: ${e.message}`); return; }
  let n = 0;
  for (const k of ieKeys()) {
    if (k in json) { const v = coerceVal(k, json[k]); if (!sameVal(state[k], v)) { setPref(k, v); n++; } }
    else if (!sameVal(state[k], defaults[k])) { setPref(k, defaults[k]); n++; }
  }
  commit();
  snack(Object.keys(json).length ? `Imported ${n} settings` : "Morphe settings reset to default");
}
const SEL_ENTS = {}; // a long list's choices, as its button was drawn with them
function choiceDialog(k) {
  const ents = SEL_ENTS[k] || PREF[k].entries || [], v = V(k);
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><div class="chlist" role="listbox" aria-labelledby="dlgTitle">${ents.map(e => `<button class="chopt" role="option" data-chv="${esc(e.value)}" aria-selected="${sameVal(e.value, v)}"><i class="rad"></i><span>${esc(e.label)}${isNewVal(k, e.value) ? NEW_TAG : ""}</span></button>`).join("")}</div>
    <div class="acts"><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const box = $("dlgBox"), on = box.querySelector('.chopt[aria-selected="true"]'), list = box.querySelector(".chlist");
  if (on && list) list.scrollTop = on.offsetTop - list.clientHeight / 2 + on.offsetHeight / 2;
  $("dBack").onclick = closeDialog;
  list.onclick = e => {
    const b = e.target.closest(".chopt"); if (!b) return;
    list.querySelectorAll(".chopt").forEach(x => x.setAttribute("aria-selected", String(x === b))); tapFeel("tick");
    setTimeout(() => { closeDialog(); ensureMod(); const before = state[k]; setPref(k, coerce(k, b.dataset.chv)); afterChange(k, before); }, 140);
  };
}
// Every Reset (and Default) button does nothing while there is nothing to reset: greyed out, it takes no press and opens
// no popup (Max, Dec 1: "when there's nothing to reset (targets are already default) the pop up is not triggered and
// the button does nothing on press"). Returns the check, to run again when what it resets changes.
function resetGuard(btn, atDefault) { if (!btn) return () => {}; const f = () => { btn.disabled = !!atDefault(); }; f(); return f; }
// A dialog whose value the preview follows while it is edited (text, buttons order) sits under the preview like the
// colour picker (openDialog o.low), so what it changes stays in view; one for a setting with no picture stays centred.
// (a part of the preview of its own: a setting that only points at another one's part has nothing there to change)
// (the buttons order: the bar it orders, ORDER_KEYS, btnorder.js)
const drawsPicture = k => !!(SCN[k] || LIVE_HUD[k] || ORDER_KEYS.has(k) || document.querySelector(`#stage [data-k="${CSS.escape(k)}"], #stage [data-also~="${CSS.escape(k)}"]`));
// A text setting's dialog (Max, Dec 1: "API endpoint should open the animated pop up when the box is pressed. apply
// to any other such instances"): Morphe's own text dialog in the editor's design, grown from the box. The field
// takes the keyboard as it opens (typeNow), and the dialog glides up under the top bar (dlgTyping, press.js).
// OK (or Enter) keeps the text, Cancel, Back or a tap beside it leave the value as it was, Default puts Morphe's back.
function textDialog(k) {
  const d = defaults[k];
  // the field wraps a long value onto more lines and grows with it (Max, Dec 1: API endpoint's link was cut to one
  // line); Enter still keeps the value, as a setting's text has no line breaks
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><textarea class="dtext" id="dText" rows="1" spellcheck="false" autocomplete="off" aria-labelledby="dlgTitle">${esc(V(k) ?? "")}</textarea>
    <div class="acts"><button class="dbtn primary" id="dtOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button>${d != null ? '<button class="dbtn tonal" id="dtDef">Default</button>' : ""}</div>`, { low: drawsPicture(k), typing: true });
  const f = $("dText"), fit = () => { f.style.height = "auto"; f.style.height = f.scrollHeight + "px"; };
  const defChk = resetGuard($("dtDef"), () => f.value === String(d));
  // the preview follows the text as it is typed (colorLive, press.js); Cancel, Back or a tap beside put it back
  const before = state[k], was = V(k); let moved = false;
  const live = () => { const v = coerce(k, f.value); if (!moved && sameVal(v, was)) return; moved = true; colorLive(k, v, before); };
  fit(); f.addEventListener("input", () => { if (/\n/.test(f.value)) f.value = f.value.replace(/\n+/g, ""); fit(); defChk(); live(); });
  dlgOnClose = () => { if (moved) colorLive(k, before, before, true); };
  const keep = () => {
    const v = coerce(k, f.value); dlgOnClose = null; closeDialog(); liveDrop();
    if (sameVal(v, was)) { if (moved) colorLive(k, before, before, true); return; }
    ensureMod(); setPref(k, v); afterChange(k, before);
  };
  $("dtOk").onclick = keep;
  f.onkeydown = e => { if (e.key === "Enter") { e.preventDefault(); keep(); } };
  $("dBack").onclick = closeDialog;
  if ($("dtDef")) $("dtDef").onclick = () => { f.value = String(d); fit(); defChk(); live(); tapFeel("tick"); };
  typeNow(f); // the keyboard comes up with the dialog (press.js)
}
// Settings menu filter (Morphe's SettingsMenuFilterPickerPreference, Max, Dec 2: it didn't open in the preview, and
// on the phone Morphe's own list opened, out of the editor's design): the items of YouTube's own settings screen,
// as Morphe found them the last time that screen was open (morphe_settings_menu_filter_discovered, a JSON list of
// {parent, title}), each with a Hide / Show switch. A hidden item is a line of morphe_settings_menu_filter_strings;
// hiding a group hides what is in it, so its items are locked meanwhile. OK saves (YouTube restarts to apply),
// Cancel keeps the old filter, Reset shows everything again.
const MF_FOUND = "morphe_settings_menu_filter_discovered", MF_LIST = "morphe_settings_menu_filter_strings";
// (the preview has no YouTube settings screen behind it: the items it shows on a phone in English)
const MF_SAMPLE = [["General", ["Remind me to take a break", "Remind me when it's bedtime", "Playback in feeds", "Appearance", "App language"]],
  ["Account"], ["Family Center"], ["Data saving"], ["Autoplay"], ["Video quality preferences"], ["Downloads"], ["Watch on TV"],
  ["Manage all history"], ["Your data in YouTube"], ["Privacy"], ["Try experimental new features"], ["Purchases and memberships"],
  ["Billing and payments"], ["Notifications"], ["Connected apps"], ["Live chat"], ["Captions"], ["Accessibility"], ["About"]]
  .flatMap(([t, kids]) => [{ title: t }, ...(kids || []).map(c => ({ parent: t, title: c }))]);
function menuFilterRows() {
  let found = null;
  try { const raw = state[MF_FOUND]; if (typeof raw === "string" && raw.trim()) found = JSON.parse(raw); } catch { found = null; }
  if (!found && !(INAPP && !(window.MorpheApp && MorpheApp.preview))) found = MF_SAMPLE;
  const roots = [], kids = {};
  for (const n of found || []) { if (!n || !n.title) continue; if (n.parent) (kids[n.parent] = kids[n.parent] || new Set()).add(n.title); else if (!roots.includes(n.title)) roots.push(n.title); }
  return roots.flatMap(r => kids[r] && kids[r].size ? [{ title: r, cat: true }, ...[...kids[r]].map(c => ({ title: c, parent: r }))] : [{ title: r }]);
}
function menuFilterDialog() {
  const k = MF_LIST, rows = menuFilterRows(), was = String(state[k] ?? "");
  const hidden = new Set(was.split("\n").map(x => x.trim().toLowerCase()).filter(Boolean));
  const on = t => hidden.has(t.toLowerCase());
  const locked = r => !!r.parent && on(r.parent);
  const sw = r => { const h = on(r.title) || locked(r); return `<button class="lt7" role="switch" data-mf="${esc(r.title)}" aria-checked="${!h}" data-at="${h ? "l" : "r"}" data-tone="${h ? "neg" : "pos"}" aria-label="${esc(r.title)}: ${h ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`; };
  const row = r => `<div class="mfrow${r.parent ? " kid" : ""}${r.cat ? " cat" : ""}${locked(r) ? " dim" : ""}" data-mfrow="${esc(r.title)}"><span class="mfl">${esc(r.title)}</span>${sw(r)}</div>`;
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle("morphe_settings_menu_filter") || "Settings menu filter")}</h2>
    ${rows.length ? `<div class="ordlist mflist" id="mfList">${rows.map(row).join("")}</div>` : `<p>Open the standard app settings screen once to populate the list</p>`}
    <div class="acts"><button class="dbtn primary" id="mfOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn text neg" id="mfReset">Reset</button></div>`);
  const list = $("mfList"), resetChk = resetGuard($("mfReset"), () => !hidden.size);
  const draw = () => { if (!list) return; rows.forEach(r => { const el = list.querySelector(`[data-mfrow="${CSS.escape(r.title)}"]`); if (!el) return; el.classList.toggle("dim", locked(r));
    const b = el.querySelector(".lt7"), h = on(r.title) || locked(r), now = h ? "l" : "r";
    if (b.dataset.at !== now) toggleGlide(b, b.dataset.at, now, v => { b.dataset.at = v; b.dataset.tone = v === "l" ? "neg" : "pos"; b.setAttribute("aria-checked", String(v !== "l")); }); }); resetChk(); };
  if (list) list.addEventListener("click", e => {
    const b = e.target.closest("[data-mf]"); if (!b) return;
    const r = rows.find(x => x.title === b.dataset.mf); if (!r || locked(r)) return;
    const t = r.title.toLowerCase(); if (hidden.has(t)) hidden.delete(t); else hidden.add(t);
    tapFeel("toggle"); draw();
  });
  // the lines as Morphe writes them: the item's own spelling, in the order they were hidden
  const save = () => { const keep = was.split("\n").filter(l => l.trim() && hidden.has(l.trim().toLowerCase())), have = new Set(keep.map(l => l.trim().toLowerCase()));
    const v = [...keep, ...rows.filter(r => hidden.has(r.title.toLowerCase()) && !have.has(r.title.toLowerCase())).map(r => r.title)].join("\n");
    closeDialog(); if (v === was) return; ensureMod(); setPref(k, v); commit(); renderBar(); };
  $("mfOk").onclick = save;
  $("dBack").onclick = closeDialog;
  $("mfReset").onclick = () => { if ($("mfReset").disabled) return; hidden.clear(); draw(); tapFeel("tick"); };
}
// Navigation buttons order and Toolbar buttons order (NavigationButtonsOrderPreference.onClick): the dialog lists the
// buttons, each with a drag handle; the buttons not shown now are dimmed. Dragging a handle moves its row, and a row it
// passes by half its height trades places (Morphe moves the other row, eased here); letting go eases the row into its
// place. OK saves the order when it changed (from no order, it always saves), Cancel keeps the old one, Reset goes
// back to YouTube's order. The bar in the preview is drawn in the saved order (btnorder.js inOrder).
function orderDialog(k) {
  const row = b => `<div class="ordrow${b.shown ? "" : " dim"}" data-id="${esc(b.id)}"><span class="ordl">${b.icon ? I(b.icon) : ""}<span>${esc(b.label)}</span></span><span class="ordh" role="button" aria-label="Drag ${esc(b.label)}">${I("dragh")}</span></div>`;
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><div class="ordlist" id="ordList">${orderList(k).map(row).join("")}</div>
    <div class="acts"><button class="dbtn primary" id="odOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn text neg" id="odReset">Reset</button></div>`, { low: drawsPicture(k) }); // (Reset in red, as in the other dialogs: Max, Dec 1)
  // the bar in the preview takes each move at once (colorLive, press.js); Cancel, Back or a tap beside put it back
  const before = state[k], was = String(V(k) ?? ""), now = () => [...list.children].map(r => r.dataset.id).join(",");
  let moved = false;
  const list = $("ordList"), save = v => { dlgOnClose = null; closeDialog(); liveDrop(); if (v === was) { if (moved) colorLive(k, before, before, true); return; } ensureMod(); setPref(k, v); afterChange(k, before); };
  const resetChk = resetGuard($("odReset"), () => was === String(defaults[k] ?? "") && now() === defaultOrderList(k).map(b => b.id).join(","));
  dlgOnClose = () => { if (moved) colorLive(k, before, before, true); };
  dragSort(list); list.addEventListener("ordmoved", () => { resetChk(); moved = true; colorLive(k, now(), before); });
  $("odOk").onclick = () => save(now());
  $("dBack").onclick = closeDialog;
  $("odReset").onclick = () => save(String(defaults[k] ?? ""));
}
// a row moved in the list eases from where it was (transform only)
function slideFrom(el, top) { const d = top - el.offsetTop; if (d) el.animate([{ transform: `translateY(${d}px)` }, { transform: "none" }], { duration: 150, easing: "cubic-bezier(.2,0,0,1)" }); }
function dragSort(list) {
  list.addEventListener("pointerdown", e => {
    const h = e.target.closest(".ordh"); if (!h || e.button > 0) return;
    const row = h.closest(".ordrow"); e.preventDefault(); h.setPointerCapture(e.pointerId); tapFeel("tick");
    const z = list.getBoundingClientRect().height / (list.offsetHeight || 1) || 1; // the dialog may be drawn scaled
    let y0 = e.clientY / z; row.classList.add("drag");
    const move = ev => {
      let off = ev.clientY / z - y0;
      const next = row.nextElementSibling, prev = row.previousElementSibling;
      if (off > 0 && next && off > next.offsetHeight / 2) { const t = next.offsetTop; list.insertBefore(next, row); slideFrom(next, t); y0 += next.offsetHeight; off -= next.offsetHeight; tapFeel("tick"); list.dispatchEvent(new Event("ordmoved")); }
      else if (off < 0 && prev && -off > prev.offsetHeight / 2) { const t = prev.offsetTop; list.insertBefore(prev, row.nextSibling); slideFrom(prev, t); y0 -= prev.offsetHeight; off += prev.offsetHeight; tapFeel("tick"); list.dispatchEvent(new Event("ordmoved")); }
      row.style.transform = `translateY(${off}px)`;
    };
    const up = () => {
      h.removeEventListener("pointermove", move); h.removeEventListener("pointerup", up); h.removeEventListener("pointercancel", up);
      const from = row.style.transform; row.style.transform = ""; row.classList.remove("drag");
      if (from) row.animate([{ transform: from }, { transform: "none" }], { duration: 150, easing: "cubic-bezier(.2,0,0,1)" });
      list.dispatchEvent(new Event("ordmoved"));
    };
    h.addEventListener("pointermove", move); h.addEventListener("pointerup", up); h.addEventListener("pointercancel", up);
  });
}
// ---------- Colour settings (Max, Nov 29: "Translated text color" opened the phone's plain white colour box, and the
// preview could not be followed while the colour changed). One picker for every colour setting, in the editor's
// dialog design, grown from the colour pill like every popup. It sits under the preview, which stays in view and
// undimmed, and every move of a knob is drawn there at once (colorLive, press.js). Its parts follow Morphe's own
// colour picker: a saturation and brightness square, a hue bar, an opacity bar for the colours Morphe stores with
// opacity (#AARRGGBB), and the hex value. Cancel, Back or a tap beside it put the colour back.
const isColor = k => PREF[k] && PREF[k].type === "string" && /color/.test(k) && /^#[0-9a-f]{6}([0-9a-f]{2})?$/i.test(String(PREF[k].default ?? ""));
// #RRGGBB or #AARRGGBB (Android's order) as CSS
const colCss = v => { const m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(String(v || "")); return m ? "#" + m[2] + (m[1] || "") : "#000"; };
const hsv2rgb = (h, s, v) => { const f = n => { const k = (n + h / 60) % 6; return Math.round(255 * (v - v * s * Math.max(0, Math.min(k, 4 - k, 1)))); }; return [f(5), f(3), f(1)]; };
function rgb2hsv(r, g, b) {
  r /= 255; g /= 255; b /= 255; const mx = Math.max(r, g, b), d = mx - Math.min(r, g, b);
  const h = d ? 60 * (mx === r ? ((g - b) / d + 6) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4) : 0;
  return [h, mx ? d / mx : 0, mx];
}
const hex2 = n => n.toString(16).padStart(2, "0").toUpperCase();
function colorPop(k) {
  const before = state[k], alpha = String(PREF[k].default).length === 9, m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(String(V(k) || PREF[k].default));
  const n = parseInt(m[2], 16), c = { a: m[1] ? parseInt(m[1], 16) : 255 }; [c.h, c.s, c.v] = rgb2hsv(n >> 16, (n >> 8) & 255, n & 255);
  const hex = () => "#" + (alpha ? hex2(c.a) : "") + hsv2rgb(c.h, c.s, c.v).map(hex2).join("");
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><div class="cpk">
      <div class="cpsv" data-cp="sv" role="slider" aria-label="Saturation and brightness"><i class="cpknob"></i></div>
      <div class="cpbar cphue" data-cp="h" role="slider" aria-label="Hue"><i class="cpknob"></i></div>
      ${alpha ? `<div class="cpbar cpalpha" data-cp="a" role="slider" aria-label="Opacity"><i class="cpknob"></i></div>` : ""}
      <div class="cprow"><span class="cpsw" title="Before" style="--c:${colCss(before ?? PREF[k].default)}"></span><span class="cpsw now"></span><input class="cphex" id="cpHex" spellcheck="false" autocomplete="off" maxlength="${alpha ? 9 : 7}" aria-label="Hex colour"></div>
    </div>
    <div class="acts cpacts"><button class="dbtn primary" id="cpOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn tonal" id="cpDef">Default</button></div>`, { low: true });
  const box = $("dlgBox"), pk = box.querySelector(".cpk"), hx = $("cpHex");
  const defHex = () => { const d = String(PREF[k].default).toLowerCase(); return alpha && d.length === 7 ? "#ff" + d.slice(1) : d; };
  const defChk = resetGuard($("cpDef"), () => hex().toLowerCase() === defHex());
  const draw = (typed) => {
    const [r, g, b] = hsv2rgb(c.h, c.s, c.v), col = `rgb(${r},${g},${b})`;
    pk.style.setProperty("--hue", `hsl(${c.h},100%,50%)`); pk.style.setProperty("--rgb", col); pk.style.setProperty("--now", `rgba(${r},${g},${b},${(c.a / 255).toFixed(3)})`);
    pk.style.setProperty("--sx", c.s); pk.style.setProperty("--vy", 1 - c.v); pk.style.setProperty("--hx", c.h / 360); pk.style.setProperty("--ax", c.a / 255);
    if (!typed) hx.value = hex();
    defChk();
  };
  const apply = () => { draw(); colorLive(k, hex(), before); };
  draw();
  // knobs: a press anywhere on a square or bar puts its knob there, a drag moves it (the page never scrolls under it)
  pk.addEventListener("pointerdown", e => {
    const part = e.target.closest("[data-cp]"); if (!part) return;
    e.preventDefault(); part.setPointerCapture(e.pointerId); tapFeel("tick");
    const move = ev => {
      const r = part.getBoundingClientRect(), x = Math.max(0, Math.min(1, (ev.clientX - r.left) / r.width)), y = Math.max(0, Math.min(1, (ev.clientY - r.top) / r.height)), w = part.dataset.cp;
      if (w === "sv") { c.s = x; c.v = 1 - y; } else if (w === "h") c.h = Math.min(359.9, x * 360); else c.a = Math.round(x * 255);
      // a colour that was fully see-through (Border color is by default) becomes visible once it is picked
      if (w !== "a" && alpha && c.a === 0) c.a = 255;
      apply();
    };
    move(e);
    part.onpointermove = move; part.onpointerup = part.onpointercancel = () => { part.onpointermove = part.onpointerup = part.onpointercancel = null; };
  });
  hx.addEventListener("input", () => {
    const t = hx.value.trim().replace(/^#?/, "#"), mm = alpha ? /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(t) : /^#()([0-9a-f]{6})$/i.exec(t); if (!mm) return;
    const nn = parseInt(mm[2], 16); [c.h, c.s, c.v] = rgb2hsv(nn >> 16, (nn >> 8) & 255, nn & 255); if (alpha && mm[1]) c.a = parseInt(mm[1], 16);
    draw(true); colorLive(k, hex(), before);
  });
  dlgOnClose = () => { colorLive(k, before, before, true); };
  $("dBack").onclick = closeDialog;
  $("cpDef").onclick = () => { const d = String(PREF[k].default), nn = parseInt(d.slice(-6), 16); [c.h, c.s, c.v] = rgb2hsv(nn >> 16, (nn >> 8) & 255, nn & 255); c.a = d.length === 9 ? parseInt(d.slice(1, 3), 16) : 255; tapFeel("tick"); apply(); };
  $("cpOk").onclick = () => { dlgOnClose = null; closeDialog(); colorLive(k, hex(), before, true); };
}
function importExportDialog() {
  openDialog(`<h2 id="dlgTitle">Import / Export</h2><textarea class="iex" id="iexText" spellcheck="false" autocomplete="off"></textarea>
    <div class="iexrow"><button class="dbtn tonal" id="iexOut">Export to file</button><button class="dbtn tonal" id="iexIn">Import from file</button></div>
    <div class="acts"><button class="dbtn primary" id="iexSave">Save</button><button class="dbtn tonal" id="iexCopy">Copy</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const ta = $("iexText"); ta.value = exportText();
  if (!ta.value) setTimeout(() => ta.focus(), 60); // nothing set yet: ready for pasting, as Morphe does
  $("iexSave").onclick = () => { const v = ta.value; closeDialog(); importText(v); };
  $("iexCopy").onclick = () => { try { navigator.clipboard.writeText(ta.value).catch(() => { ta.select(); document.execCommand("copy"); }); } catch { try { ta.select(); document.execCommand("copy"); } catch { /* no clipboard */ } } snack("Copied to clipboard"); closeDialog(); };
  $("dBack").onclick = closeDialog;
  // in the app the files go through Morphe's own Import / Export (it holds the system's file pickers)
  if (window.__morpheAction) { $("iexOut").onclick = $("iexIn").onclick = () => { closeDialog(); window.__morpheAction("morphe_pref_import_export"); }; return; }
  $("iexOut").onclick = () => {
    try {
      const a = document.createElement("a"), d = new Date(), pad = x => String(x).padStart(2, "0");
      a.href = URL.createObjectURL(new Blob([ta.value], { type: "text/plain" }));
      a.download = `YouTube_Settings_${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}.txt`;
      document.body.appendChild(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 1000);
      snack("Settings exported successfully");
    } catch { snack("Failed to export settings"); }
  };
  $("iexIn").onclick = () => {
    const f = document.createElement("input"); f.type = "file"; f.accept = "text/plain,.txt,application/json";
    f.onchange = () => { const file = f.files && f.files[0]; if (!file) return; file.text().then(t => { ta.value = t; snack("Settings imported successfully, tap Save to apply"); }, () => snack("Failed to import settings")); };
    f.click();
  };
}
// Series Tracker's Backup and restore (BackupPreference): Morphe's sheet, its explanation, Restore backup and Save backup.
// Save writes the library as Morphe's backup file (Series_Tracker_<date>.txt; the preview has no series, so an empty
// library); Restore reads a file and says what it would add, or that it is no series backup, in Morphe's words.
const SERIES_KEYS = ["morphe_series_tracker_completion_percent", "morphe_series_tracker_completion_seconds"];
const seriesSetting = (k, d) => { const v = Number(state[k]); return Number.isFinite(v) && state[k] !== "" && state[k] != null ? v : d; };
function seriesBackupDialog() {
  openDialog(`<h2 id="dlgTitle">Backup and restore</h2><p>Saves followed series, episode positions and watched choices. Recording and YouTube progress permissions are not included</p>
    <div class="acts"><button class="dbtn primary" id="sbSave">Save backup</button><button class="dbtn tonal" id="sbRestore">Restore backup</button></div>`);
  $("sbSave").onclick = () => {
    closeDialog();
    try {
      const a = document.createElement("a"), d = new Date(), pad = x => String(x).padStart(2, "0");
      a.href = URL.createObjectURL(new Blob([JSON.stringify({ version: 1, series: [] })], { type: "text/plain" }));
      a.download = `Series_Tracker_${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}.txt`;
      document.body.appendChild(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 1000);
      snack("Series backup saved");
    } catch { snack("Could not save the backup. Try another location"); }
  };
  $("sbRestore").onclick = () => {
    closeDialog();
    const f = document.createElement("input"); f.type = "file"; f.accept = "text/plain,.txt,application/json";
    f.onchange = () => { const file = f.files && f.files[0]; if (!file) return; file.text().then(t => {
      let n = -1; try { const j = JSON.parse(t); if (j && Array.isArray(j.series)) n = j.series.length; } catch { /* not a backup */ }
      if (n < 0) { snack("This file is not a supported series backup, or is too large. Your library was not changed"); return; }
      openDialog(`<h2 id="dlgTitle">Restore backup</h2><p>Add ${n} series. 0 series already in your library are kept. Existing video progress is kept</p>
        <div class="acts">${n ? '<button class="dbtn primary" id="sbOk">Restore backup</button>' : ""}<button class="dbtn tonal" id="dBack">Cancel</button></div>`);
      if ($("sbOk")) $("sbOk").onclick = () => { closeDialog(); snack(`Restored ${n} series`); };
      $("dBack").onclick = closeDialog;
    }, () => snack("This file is not a supported series backup, or is too large. Your library was not changed")); };
    f.click();
  };
}
// Mark episodes watched (CompletionPreference): Morphe's sheet with its two numbers (percentage watched 1-100, seconds
// remaining 0-300), Cancel and Save; a number out of range keeps the sheet open with Morphe's message.
function seriesCompletionDialog() {
  const [pk, sk] = SERIES_KEYS, pv = seriesSetting(pk, 92), sv = seriesSetting(sk, 30);
  openDialog(`<h2 id="dlgTitle">Mark episodes watched</h2><p>Automatically mark an episode watched after either threshold. The percentage rule also requires no more than 90 seconds left, so the ending of long episodes is not skipped. The remaining-time rule applies to videos longer than one minute; set it to 0 to disable it. Changes apply to future progress updates. Manual watched/unwatched choices are kept</p>
    <p id="scPctL">Percentage watched (1-100)</p><input type="text" class="dtext" id="scPct" inputmode="numeric" value="${pv}" autocomplete="off" aria-labelledby="scPctL">
    <p id="scSecL">Seconds remaining (0-300; 0 disables)</p><input type="text" class="dtext" id="scSec" inputmode="numeric" value="${sv}" autocomplete="off" aria-labelledby="scSecL">
    <div class="acts"><button class="dbtn primary" id="scOk">Save</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const num = (id, lo, hi) => { const t = $(id).value.trim(); if (!/^[0-9]{1,3}$/.test(t) || +t < lo || +t > hi) { snack(`Enter a value from ${lo} to ${hi}`); return null; } return +t; };
  $("scOk").onclick = () => {
    const p = num("scPct", 1, 100); if (p == null) return; const q = num("scSec", 0, 300); if (q == null) return;
    closeDialog(); ensureMod(); state[pk] = p; state[sk] = q; store.save(); renderList();
  };
  $("dBack").onclick = closeDialog;
  typeNow($("scPct")); // the keyboard comes up with the sheet, as for every text box (press.js)
}
function actionFor(k) {
  const a = ACTION_ROWS[k]; if (!a) return "";
  return `<button class="actpill" data-act="${k}">${I(a.icon)}${esc(a.btn)}</button>`;
}
function runActionRow(k) {
  const a = ACTION_ROWS[k]; if (!a) return;
  // In the app Morphe's own row runs instead (app-post.js); this is only reached on an app build that can't.
  // The App view's stand-in has no Morphe behind it (MorpheApp.preview): it gets the web's copy of Morphe's
  // dialog, as the preview does (Max, Nov 24: Import / Export only said "Update the visual editor patch").
  const realApp = INAPP && !(window.MorpheApp && MorpheApp.preview);
  if (a.run && (!realApp || a.own)) return a.run();
  if (realApp) { snack("Update the visual editor patch to use this"); return; }
  openDialog(`<div class="di">${I(a.icon)}</div><h2 id="dlgTitle">${esc(a.ask)}</h2><p>${esc(a.msg)}</p>
    <div class="acts"><button class="dbtn primary neg" id="dAct">${esc(a.ok)}</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  $("dAct").onclick = () => { closeDialog(); snack(a.done); };
  $("dBack").onclick = closeDialog;
}
// An info row Morphe opens a website from ("Tap here to open OpenRouter.ai"): the same link as a button
// An info row whose page Morphe opens in code ("Tap here to download PotHelper"): the page it opens (Max, Dec 1:
// PotHelper's line was not a link). PotHelper: the releases page of MorpheApp/PotHelper, where Morphe's PoToken
// provider change (#2618) sends you to install it.
const LINK_PAGES = { morphe_external_potoken_provider_about: "github.com/MorpheApp/PotHelper/releases/latest" };
const TAP_LINK = /\s*Tap here to (open|download) (\S+?)\.?\s*$/;
function linkFor(k) {
  const t = String(PREF[k].summary || ""), m = /Tap here to open ([A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+)/.exec(t);
  if (m) return `<div class="ctl"><a class="opt linkbtn" href="https://${esc(m[1])}" target="_blank" rel="noopener noreferrer">${I("link")}Open ${esc(m[1])}</a></div>`;
  const d = LINK_PAGES[k] && TAP_LINK.exec(t); if (!d) return "";
  return `<div class="ctl"><a class="opt linkbtn" href="https://${esc(LINK_PAGES[k])}" target="_blank" rel="noopener noreferrer">${I("link")}${d[1] === "download" ? "Download" : "Open"} ${esc(d[2])}</a></div>`;
}
// A sub-option that has sub-options of its own (Audio pitch controls > Audio time stretching): its own
// dependents sit right under it inside the parent's group, so it gets the same pill as a top-level parent,
// a lock with the count while they are hidden and the count while they show (no folding of its own).
function deepKidPill(k) {
  if (!PARENT_OF[k]) return "";
  const dk = sectionKeys().filter(x => DIRECT_PARENT[x] === k); if (!dk.length) return "";
  const shown = dk.filter(x => kidVisible(x) || peeking(x)).length;
  return shown ? `<span class="kidbtn kidin" aria-expanded="true" aria-label="${shown} sub-settings, shown below">${shown}${I("expand")}</span>`
    : kidLock(k, dk.length);
}
// the lock pill of a parent whose sub-settings are hidden: a button that shows them, locked
const peeking = x => x === peekKid || (!!peekPar && (PARENT_OF[x] === peekPar || DIRECT_PARENT[x] === peekPar));
// the pill as drawn, without a press's glass on it (liquid.js puts a .lqbub and its classes in while it is held):
// a fold puts this copy back for a moment, and the copy of a held pill kept a stale glass
function kidBtnHTML(el) {
  if (!el) return undefined; const c = el.cloneNode(true);
  c.querySelectorAll(".lqbub").forEach(e => e.remove()); c.classList.remove("lqhold", "lensing", "lqbtn", "lqflat");
  c.querySelectorAll(".lensin, .lqhide").forEach(e => e.classList.remove("lensin", "lqhide"));
  if (!c.classList.length) c.removeAttribute("class");
  return c.outerHTML;
}
const kidLock = (k, n) => `<button class="kidbtn kidoff" data-kidpeek="${k}" aria-expanded="${peekPar === k}" title="Show the ${n} locked sub-settings" aria-label="${n} sub-settings, locked: show them">${n}${I("lock")}</button>`;
// Two columns for a family of plain switches (Max, Nov 25: Fullscreen's Action bar). A parent whose
// sub-settings are all on/off, at least four of them, each Morphe title ending in the same word ("Hide Like
// button", "Hide Dislike button"), lists them two to a line, title then toggle. The shared word is dropped
// from each title ("Like") and said once on the parent ("Action bar buttons"). It is read from Morphe's
// titles, so a button Morphe adds joins the grid, and a family that stops matching gets the usual list.
const COMPACT_MIN = 4;
const lastWord = x => ((/([A-Za-z]+)\W*$/.exec(String(PREF[x]?.title || "")) || [])[1] || "").toLowerCase().replace(/(.{4,})s$/, "$1"); // "Previous & Next buttons" is one of the buttons
function compactWord(k) {
  const ks = KIDS[k]; if (!ks || ks.length < COMPACT_MIN) return "";
  if (!ks.every(x => PREF[x].type === "boolean" && !OFF_LIST.has(x) && !KIDS[x] && DIRECT_PARENT[x] === k)) return "";
  const w = lastWord(ks[0]); return w.length > 2 && ks.every(x => lastWord(x) === w) ? w : "";
}
const dropWord = (t, w) => t.replace(new RegExp(`\\s+${w}s?$`, "i"), "").replace(/'([^']+)'$/, "$1"); // 'Live chat' button: Live chat
const withWord = (t, w) => new RegExp(`\\b${w}s?$`, "i").test(t) ? t : `${t} ${w}s`;
// Cards grouped by where their part sits (Max, Nov 25: "a split based on location", Player → Controls had
// 19 "button" cards). On a tab in AREAS, the plain on/off cards of each area share one box under the area's
// name, two to a line, title then toggle, without the repeated word ("Cast" for "Cast button") and without
// their descriptions. A card of that area with sub-settings (or any other control) follows right after the
// box, before the next area's box. The tables list Morphe's keys in the order the parts appear; a key the
// installed Morphe doesn't have is skipped, a key Morphe adds keeps its own card after the areas, and an area
// with one plain card still gets its box (the card then spans the box), so the areas read top to bottom. Fullscreen keeps its captions (LAYOUT).
const AREAS = {
  player: [
    // Morphe's buttons sit where its code adds them (scenes/player.js TOP): addTopControl in the top row beside the video
    // title, addPlayerBottomButton in the bottom row left of Fullscreen (Max, Dec 3, engine+ round 1)
    ["Top area", ["hide_collapse_button", "hide_autoplay_button", "hide_captions_button", "hide_cast_button", "hide_settings_button",
      "loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button"]],
    ["Middle area", ["hide_player_previous_next_buttons"]],
    ["Bottom area", ["hide_fullscreen_button", "mute_video_button", "video_delay_button_overlay",
      "copy_video_link_button", "playback_speed_dialog_button", "video_quality_dialog_button", "fullscreen_video_scale_button"]],
    // the shading behind all three areas comes right after their boxes, before the Bottom area's cards (Max,
    // Nov 25, asked twice: at the end of the list it read as not done); a card of its own (it has sub-settings)
    ["Behind the controls", ["hide_player_control_buttons_background"], { early: true }],
  ],
  shorts: [
    ["Top area", ["hide_shorts_auto_dubbed_label"]],
    ["Middle area", ["hide_shorts_gesture_hints", "hide_shorts_paused_overlay_buttons"]],
    ["Right side", ["hide_shorts_like_button", "hide_shorts_comments_button", "hide_shorts_share_button", "hide_shorts_save_button", "hide_shorts_remix_button", "hide_shorts_sound_button"]],
    // the pills above the channel name, the channel bar, the title and what is under it, the navigation bar
    // 'New posts' is one of the suggested actions (ShortsFilter suggestedAction: box pencil icon), the pills above the channel
    ["Bottom area", ["hide_shorts_upcoming_button", "hide_shorts_save_sound_button", "hide_shorts_new_posts_button", "hide_shorts_use_sound_button", "hide_shorts_use_template_button", "hide_shorts_effect_button", "hide_shorts_green_screen_button",
      "hide_shorts_tagged_products", "hide_shorts_shop_button", "hide_shorts_super_thanks_button", "hide_shorts_location_label", "hide_shorts_hashtag_button", "hide_shorts_info_panel",
      "hide_shorts_channel_bar", "hide_shorts_subscribe_button", "hide_shorts_join_button", "hide_shorts_video_title", "hide_shorts_preview_comment",
      "hide_shorts_sound_metadata_label", "hide_shorts_ai_button", "hide_shorts_full_video_link_label", "hide_shorts_navigation_bar"]],
    // no part on the Shorts player: the entries of its menu, and the places Shorts can be taken out of
    // in the order the sheet in the preview lists them (Morphe's items first, then YouTube's), read left to
    // right, top to bottom (Max, 14:35)
    ["Shorts menu", ["shorts_playback_speed_flyout_button", "shorts_download_flyout_button", "hide_shorts_flyout_captions", "hide_shorts_flyout_audio_track"]],
    ["Shorts in other places", ["hide_shorts_search", "hide_shorts_search_suggestions", "hide_shorts_subscriptions", "hide_shorts_channel", "hide_shorts_history", "hide_shorts_notifications", "hide_shorts_video_description"]],
  ],
  // the comments sheet scrolls, so its areas are its parts, top to bottom
  comments: [
    ["Top of the sheet", ["hide_live_chat_top_fans_button", "hide_comments_info_button", "hide_comments_filter_bar_options", "hide_live_chat_timed_reactions", "hide_live_chat_ai_chat_summary",
      "hide_comments_community_guidelines", "hide_comments_channel_guidelines", "hide_subscribers_community_guidelines", "hide_comments_by_members_header"]],
    ["Comment box", ["hide_comments_emoji_button", "hide_comments_timestamp_button", "hide_comments_gif_button", "hide_comments_thanks_button", "hide_comments_create_a_short_button"]],
    ["On each comment", ["hide_comments_contexts", "hide_comments_menu_button", "hide_comments_translate_button", "hide_comments_dislike_button", "hide_live_chat_gift_button", "hide_comments_gifs_and_images", "hide_live_chat_gift_animation_and_cards"]],
    ["Live chat", ["hide_live_chat_donators_bar", "hide_live_chat_scroll_to_bottom_button", "hide_live_chat_tooltips"]],
  ],
  // the player menu is one list: the top and bottom of it mean nothing there (Max, Nov 25), so it is split by
  // who adds the entry, Morphe's first (they sit at the top of the menu), then YouTube's in the menu's order,
  // two to a line like every other box (Max, 14:35); Quality, Captions and Audio track keep their cards
  // (they have sub-settings) right after the box
  flyout: [
    ["Added by Morphe", ["pip_button_flyout", "save_to_watch_later_flyout_button", "video_delay_button_flyout"]],
    ["YouTube's entries", ["hide_player_flyout_quality", "hide_player_flyout_captions", "hide_player_flyout_speed", "hide_player_flyout_sleep_timer", "hide_player_flyout_loop_video", "hide_player_flyout_ambient_mode",
      "hide_player_flyout_lock_screen", "hide_player_flyout_stable_volume", "hide_player_flyout_audio_track", "hide_player_flyout_listen_with_youtube_music", "hide_player_flyout_watch_in_vr",
      "hide_player_flyout_on_the_go", "hide_player_flyout_additional_settings", "hide_player_flyout_help"]],
  ],
  description: [
    ["Top area", ["hide_video_details_section", "hide_ai_generated_video_summary_section", "hide_ask_section", "hide_hype_points", "hide_key_concepts_section"]],
    ["Middle area", ["hide_chapters_section", "hide_search_inside_this_video_section", "hide_transcript_section", "hide_how_this_was_made_section", "hide_corrections_section", "hide_attributes_section"]],
    ["Bottom area", ["hide_hashtag_section", "hide_info_cards_section", "hide_explore_section", "hide_course_progress_section", "hide_quizzes_section"]],
  ],
  channel: [
    ["Top area", ["hide_links_preview", "hide_subscribe_button_in_channel_page", "hide_join_button", "hide_store_button", "hide_community_button"]],
    ["Under the header", ["hide_filter_bar_in_channel_page", "hide_members_shelf", "hide_members_only_chip", "hide_posts_shelf"]],
  ],
  // the seekbar's parts on the player, then the two families with no part of their own
  seekbar: [
    ["On the player", ["hide_player_gesture_hints", "seekbar_thumbnail_preview", "hide_tap_and_hold_gradient", "hide_timestamp", "hide_chapters_button", "hide_seekbar", "seekbar_custom_color", "custom_seekbar_thumb"]],
    ["Seeking gestures", ["tap_to_seek", "slide_to_seek", "disable_precise_seeking_gesture", "disable_chapter_skip_double_tap"]],
    ["Haptics", ["disable_haptic_feedback_chapters", "disable_haptic_feedback_precise_seeking", "disable_haptic_feedback_seek_undo", "disable_haptic_feedback_tap_and_hold", "disable_haptic_feedback_zoom"]],
  ],
};
// What a box's titles say once, dropped from each: the word they share ("Cast button": Cast; "Previous & Next
// buttons": Previous & Next, but "Paused overlay buttons" keeps it, it would not say what it is; "menu",
// "section", "haptics"), where the menu is ("... in the Shorts menu"), a lead-in "In" ("In search results"
// under "Shorts in other places"), and the box's own name ("Live chat tooltips" under "Live chat").
const AREA_WORDS = /(?:\s+button)?\s+in (?:the )?(?:Shorts menu|player settings flyout)$|\s+(?:button|menu|section|haptics)$|(?<=&.*)\s+buttons$/i;
function areaTitle(t, box) {
  const cap = x => x.charAt(0).toUpperCase() + x.slice(1);
  let d = t.replace(AREA_WORDS, "").replace(/^'([^']+)'$/, "$1").replace(/^In\s+/, "");
  if (box && d.toLowerCase().startsWith(box.toLowerCase() + " ")) d = d.slice(box.length + 1);
  return cap(d.trim() || t);
}
let FAMILY = {}, AREA_BOX = [], AREA_OVER = {}; // setting -> its area box's name; the boxes on the screen drawn last; titles taken from a sub-screen
const boxable = k => PREF[k]?.type === "boolean" && !KIDS[k] && !OFF_LIST.has(k) && !cleanBroken(k);
function gatherAreas(list, rest) {
  FAMILY = {}; AREA_BOX = []; AREA_OVER = {}; const spec = AREAS[section]; if (!spec) return;
  const pool = new Set([...list, ...rest]), taken = new Set(), out = [];
  for (const [name, ks0, opt] of spec) {
    const ks = ks0.map(x => "morphe_" + x).filter(k => pool.has(k) && !taken.has(k) && !PARENT_OF[k]);
    ks.forEach(k => taken.add(k));
    const box = ks.filter(boxable), after = ks.filter(k => !boxable(k));
    // early: cards that go straight after the boxes above, ahead of the last box's own cards
    if (!box.length && opt && opt.early) { const at = out.findLastIndex(x => String(x).startsWith("@area:")); out.splice(at + 1, 0, ...ks); continue; }
    if (!box.length) { out.push(...ks); continue; }
    box.forEach(k => { FAMILY[k] = name; });
    // a card that is one of a Morphe sub-screen's "Hide in ..." rows, alone in its box, goes by that
    // sub-screen's title ("In channel page" of Filter bar, in the Channel tab: Filter bar)
    box.forEach(k => { const o = overOf(k); if (o && !box.some(x => x !== k && overOf(x) === o)) AREA_OVER[k] = o; });
    out.push("@area:" + (AREA_BOX.push({ name, keys: box }) - 1), ...after);
  }
  list.splice(0, list.length, ...out, ...list.filter(k => !taken.has(k)));
  for (let i = rest.length - 1; i >= 0; i--) if (taken.has(rest[i])) rest.splice(i, 1);
}
// An odd number of toggles two to a line leaves one alone on the last line, beside an empty half: the longest
// name takes that line, so the short ones pair up above it and the free room is the least (Max, Dec 1: Live
// chat's Tooltips sat alone with half a line free while Scroll to bottom was cut).
const soloLast = keys => {
  if (keys.length < 3 || keys.length % 2 === 0) return keys;
  const len = k => String(shownTitle(k)).length, at = keys.reduce((m, k, j) => len(k) > len(keys[m]) ? j : m, 0);
  return at === keys.length - 1 ? keys : [...keys.slice(0, at), ...keys.slice(at + 1), keys[at]];
};
function areaCard(i, live) {
  const a = AREA_BOX[i]; if (!a) return "";
  return `<div class="shared fam2" data-share="${esc(a.name)}" data-area="${esc(a.name)}"><div class="shead">${esc(a.name)}</div><div class="kin duo2">${soloLast(a.keys).map(k => rowHTML(k, live(k))).join("")}</div></div>`;
}
// One-line titles beside toggles (two-column cells, a list's name toggles): one that doesn't fit is marked
// (.ovf: it fades out with an ellipsis), and a press slides it right to left to show the rest, then back.
// What a file setting's picker takes, as Morphe's own picker does: the seekbar thumb asks for an image
// (CustomSeekbarThumbPreference: image/*); the font asks for any file and keeps only a .ttf or .otf, with
// Morphe's message for anything else (CustomFontFilePreference; Max, Nov 25: it said "Choose image" and took
// only images).
const FILE_PICK = {
  image: { icon: "image", word: "image", accept: "image/*" },
  morphe_custom_font_file: { icon: "font", word: "font", accept: ".ttf,.otf,font/ttf,font/otf", only: /\.(ttf|otf)$/i, bad: "The picked file is not a TTF or OTF font" },
};
const FIT_LINE = ":is(.kids, .shared) > .kin.duo2 .ttl, .lchn";
// An area box whose titles mostly don't fit two to a line (Comments: "Community Guidelines") lists them one
// to a line instead (.one), measured again at every width, so a wide screen gets its two columns back.
const overflows = e => e.scrollWidth > e.clientWidth + 1;
// Two columns of toggles share the width by what their names need, not half and half: short single words
// on the left ("Hype", "Shorts") let their toggles move in, so a long name on the right ("Community") keeps
// its letters (Max, Nov 30, Comments carousel filter). Equal halves stay whenever both columns fit in them.
const PACK_COLS = ".ctl.lch2:not(.one), :is(.kids, .shared) > .kin.duo2:not(.one)";
// (every grid is reset first and measured after, then all are set: one layout for the lot, not one per grid; the
// emulator, Dec 2: a card's first frame laid the page out again for each grid and each title)
function packCols(root) {
  const gs = [...root.querySelectorAll(PACK_COLS)], set = [];
  gs.forEach(g => { g.style.gridTemplateColumns = ""; g.style.columnGap = ""; });
  gs.forEach(g => {
    if (!g.offsetWidth) return;
    // (only the grid's own cells: something laid over it, out of the flow, is no cell. The lock's cover holds copies
    // of the names while it opens, and read as one cell across both columns: the names fell back to equal columns
    // under the opening doors, then jumped back once it had gone. Max, Dec 2: Comments carousel filter.)
    const cells = [...g.children].filter(c => c.offsetWidth && c.querySelector(".lchn, .ttl") && !/^(absolute|fixed)$/.test(getComputedStyle(c).position));
    if (cells.length < 2) return;
    const cs = getComputedStyle(g), gap = parseFloat(cs.columnGap) || 0;
    const total = g.clientWidth - parseFloat(cs.paddingLeft) - parseFloat(cs.paddingRight) - gap, mid = parseFloat(cs.paddingLeft) + total / 2;
    if (cells.some(c => c.offsetWidth > total / 2 + gap + 2)) return; // a cell across both columns: leave the grid as it is
    const need = [0, 0];
    cells.forEach(c => {
      const n = c.querySelector(".lchn, .ttl"), r = document.createRange(); r.selectNodeContents(n);
      const k = c.getBoundingClientRect().width / c.offsetWidth || 1; // (a card may be scaled mid-motion)
      need[c.offsetLeft + c.offsetWidth / 2 < mid ? 0 : 1] = Math.max(need[c.offsetLeft + c.offsetWidth / 2 < mid ? 0 : 1], c.offsetWidth - n.clientWidth + Math.ceil(r.getBoundingClientRect().width / k) + 1);
    });
    const [a, b] = need, half = total / 2;
    if (a <= half && b <= half) return;
    let c1, c2;
    let colGap = "";
    if (a + b <= total) { const slack = (total - a - b) / 2; c1 = a + slack; c2 = b + slack; } // both fit: the room left over shared evenly
    else if (a + b <= total + gap * .6) { c1 = a; c2 = b; colGap = (gap - (a + b - total)).toFixed(1) + "px"; } // a few px short: the gap between the columns gives them
    else if (a < half) { c1 = a; c2 = total - a; } // the left words are short: the right column takes the rest
    else if (b < half) { c1 = total - b; c2 = b; }
    else return;
    set.push([g, `minmax(0, ${c1.toFixed(1)}fr) minmax(0, ${c2.toFixed(1)}fr)`, colGap]);
  });
  set.forEach(([g, cols, colGap]) => { g.style.gridTemplateColumns = cols; if (colGap) g.style.columnGap = colGap; });
}
// (every two-column grid: an area's box, a family of sub-settings, a list's names; .fit1 marks a grid put on one
// column here, so a list drawn one to a line from the start keeps its .one; Max, Dec 2: toggles in two columns
// took the full toggle size, which leaves less room for the names)
const TWO_COLS = ":is(.kids, .shared[data-area]) > .kin.duo2, .ctl.lch2:not(.one:not(.fit1))";
// A two-column bullet list (sumHtml ul.cols2) is packed by width (Max, Dec 4 text review 2: "shortest titles go to first
// column, second column gets the longest ones but is wider by reclaiming space saved from the first ... to a) reduce 2
// lines and b) reduce total height"). The k shortest items take a first column as wide as its longest one, the rest the
// remaining width; each column keeps the original order. The k with the fewest rows wins, then the fewest wrapped items.
// The list may also take the width under the toggle (the toggle then sits beside the title, the list starts below it):
// that layout is used when it makes the card shorter, nothing overlapping.
function packTry(w, W, gap, em) {
  const bySize = w.map((_, i) => i).sort((a, b) => w[a] - w[b] || a - b); let best = null;
  for (let k = 1; k < w.length; k++) {
    const one = new Set(bySize.slice(0, k)), w1 = Math.max(...[...one].map(i => w[i])), w2 = W - w1 - gap; if (w2 < 3 * em) continue;
    const lines = w.map((_, i) => i).filter(i => !one.has(i)).map(i => Math.ceil(w[i] / w2));
    const rows = Math.max(k, lines.reduce((a, b) => a + b, 0)), wraps = lines.filter(n => n > 1).length;
    if (!best || rows < best.rows || (rows === best.rows && wraps < best.wraps)) best = { rows, wraps, w1, one };
  }
  return best;
}
function packBullets(root) {
  if (document.fonts && document.fonts.status !== "loaded") document.fonts.ready.then(() => packBullets(root)); // (widths change once the font is in)
  root.querySelectorAll(".sum ul.cols2").forEach(ul => {
    const row = ul.closest(".row"), side = row && row.querySelector(":scope > .side");
    const sum = ul.closest(".sum"); if (row) row.classList.remove("listUnder"); sum.style.marginRight = sum.style.marginTop = ""; // (the description box takes the room, as it clips its height)
    const flat = ul.classList.contains("packed") ? [...ul.querySelectorAll(":scope > li.col > ul > li")] : [...ul.children];
    const W = ul.clientWidth; if (!W || flat.length < 2) return;
    const items = flat.sort((a, b) => +a.dataset.i - +b.dataset.i), cs = getComputedStyle(items[0]), em = parseFloat(cs.fontSize);
    const lh = parseFloat(cs.lineHeight) || em * 1.4, gap = 1.4 * em;
    // each item's width on one line, as laid out (a canvas measure missed the page's own font in the App view)
    ul.classList.remove("packed"); ul.replaceChildren(...items); ul.classList.add("measure");
    const w = items.map(li => Math.ceil(li.getBoundingClientRect().width) + 1); ul.classList.remove("measure");
    let best = packTry(w, W, gap, em), under = 0, extra = 0;
    if (side && side.offsetWidth) {
      const sg = parseFloat(getComputedStyle(row).columnGap) || 0, wide = side.offsetWidth + sg, txt = sum.closest(".txt") || sum.parentElement;
      const top = Math.max(0, side.offsetHeight + 4 - (sum.getBoundingClientRect().top - txt.getBoundingClientRect().top));
      const b2 = packTry(w, W + wide, gap, em);
      if (b2 && (!best || b2.rows * lh + top < best.rows * lh - 1)) { best = b2; under = wide; extra = top; }
    }
    if (!best) return;
    const col = pick => `<li class="col"><ul>${items.filter(li => pick(+li.dataset.i)).map(li => li.outerHTML).join("")}</ul></li>`;
    ul.classList.add("packed"); ul.style.setProperty("--c1", best.w1 + "px");
    if (under) { row.classList.add("listUnder"); sum.style.marginRight = -under + "px"; sum.style.marginTop = extra + "px"; }
    ul.innerHTML = col(i => best.one.has(i)) + col(i => !best.one.has(i));
  });
}
function fitLines(root) {
  root.querySelectorAll(TWO_COLS).forEach(b => { if (b.classList.contains("fit1")) b.classList.remove("one", "fit1"); b.style.gridTemplateColumns = ""; });
  packCols(root);
  packBullets(root);
  const one = [...root.querySelectorAll(TWO_COLS)].filter(b => { const t = [...b.querySelectorAll(":scope > .row .ttl, :scope > .lchc > .lchn")]; return t.filter(overflows).length * 3 > t.length; });
  one.forEach(b => { b.classList.add("one", "fit1"); b.style.gridTemplateColumns = ""; });
  const lines = [...root.querySelectorAll(FIT_LINE)], ovf = lines.map(overflows); // (all read, then all set)
  lines.forEach((e, i) => e.classList.toggle("ovf", ovf[i]));
  fitLocks(root);
  fitTitles(root);
  resumeSlide();
}
// A locked card's column (its control under the gold lock, the "Needs ..." line, Take me) stands on one axis: the
// lock's centre. The line and the button are centred under the control, which stays where the unlocked control will be
// (Max, Dec 4: the orange text was poorly aligned, most of all when short: it sat at the column's left edge, the
// control and Take me at its right). Shifted with `translate` (--lkx), so the column keeps its width; never past the
// card's edge (LOCK_EDGE).
const LOCK_EDGE = 4;
function fitLocks(root) {
  const sides = [...root.querySelectorAll(".row.dis > .side")].filter(sd => sd.querySelector(":scope > .need3, :scope > .goto"));
  const items = sd => [...sd.querySelectorAll(":scope > .need3, :scope > .goto")];
  sides.forEach(sd => items(sd).forEach(e => e.style.removeProperty("--lkx")));
  const set = sides.map(sd => {
    if (!sd.offsetWidth) return null;
    const row = sd.parentElement, rr = row.getBoundingClientRect(), k = rr.width / row.offsetWidth || 1;
    const host = sd.querySelector(":scope > .lt7, :scope > .sw, :scope > .state") || sd.querySelector(":scope > .goto"); if (!host) return null;
    const h = host.getBoundingClientRect(), axis = (h.left + h.right) / 2, edge = rr.right - LOCK_EDGE * k;
    return items(sd).filter(e => e !== host).map(e => { const q = e.getBoundingClientRect(); return [e, Math.min(axis - (q.left + q.right) / 2, edge - q.right) / k]; });
  }).filter(Boolean).flat();
  set.forEach(([e, dx]) => { if (Math.abs(dx) > .5) e.style.setProperty("--lkx", dx.toFixed(1) + "px"); });
}
// A card's title takes the room the card has (Max, Dec 4: "Automotive layout on car displays", "Remember playback speed
// on Shorts", "Resolution on Quality button" broke onto two lines with room left). Two causes, both fixed here for every
// list card:
// - the toggle, the lock and the "Needs ..." line keep a column on the right for the card's whole height, though they
//   fill only part of it: a title may run on past its column into that column's empty part (.tfit, a negative right
//   margin), only where it then clears everything drawn there by TITLE_GAP;
// - the title's last word was held together with the pieces after it (the lock, the New tag, the sub-options pill), so
//   when those did not fit, the word went down with them: the words now stay on one line when they fit, and only
//   those pieces go to the line under them (.tsplit).
// First the whole title on one line, else its words on one line and the pieces under them. Each is tried on the laid
// out card and checked there (the toggle is centred in the card, so a card one line shorter moves it up), kept only
// where nothing overlaps; fitted again after every redraw, resize and lock change (fitLines), so a card that unlocks
// gets the room its lock and "Needs ..." line leave, its words gliding there (titleReflow). The description and
// everything else keep their place. (Not the one-line titles of two-column cells, which slide, see FIT_LINE.)
const TITLE_GAP = 6;
const FIT_TITLE = ".row > .txt > .ttl";
// (the line's last part: not the glass's lens copy, which follows the pill while it is pressed, list.css)
const titlePill = t => t.querySelector(":scope > .nw > .tico > .kidbtn:not(.lenscopy, .tghost):not(:has(~ :not(.lenscopy, .tghost)))");
// a title's layout: ext px past its column, split (the pieces on a line of their own), pill (the sub-options pill up in
// the card's top right corner, above the toggle, which its column moves down to make room)
// (pill: the pill's height, read beforehand: writes only, so setting many titles lays the page out once, not once each)
function titleSet(t, ext, split, pill) {
  t.classList.toggle("tfit", ext > 0); t.style.marginRight = ext > 0 ? -ext + "px" : ""; t.classList.toggle("tsplit", !!split);
  const row = t.parentElement.parentElement;
  t.classList.toggle("tpill", !!pill);
  if (pill) row.style.setProperty("--tproom", pill + TITLE_GAP + "px"); else { row.style.removeProperty("--tproom"); t.style.removeProperty("--tpx"); t.style.removeProperty("--tpy"); }
}
// the corner pill's place, once its column has made room: at the column's top, its right edge on the toggle's (in the
// card's own pixels, from its top left corner)
function titlePillPlace({ t, row, k }) {
  const b = titlePill(t), sd = row.querySelector(":scope > .side"), c = sd && sd.querySelector(":scope > :is(.lt7, .sw, .state)"); if (!b || !c) return null;
  const rr = row.getBoundingClientRect();
  return [(c.getBoundingClientRect().right - rr.left) / k - b.offsetWidth, (sd.getBoundingClientRect().top - rr.top) / k];
}
// laid out as wanted: on one line (split: the words on one line, the pieces on the next), clear of the side's parts and
// of the corner pill. Checked with every description folded (.tmeas): a selected card's unfolded description makes the
// card taller and moves its toggle down, so a title fitted only then would jump back to two lines when another card is
// picked.
// a title's boxes as a range over it gives them (its parts' boxes, its words' lines), but not the press glass's bubble and
// lens copies (drawing over its own parts, grown with the press: they made a title being pressed look too wide)
const LENS_NODES = ".lqbub, .lenscopy";
function titleInk(t) {
  const out = [], walk = n => { for (const c of n.childNodes) {
    if (c.nodeType === 1) { if (c.matches(LENS_NODES)) continue; out.push(...c.getClientRects()); walk(c); }
    else if (c.nodeType === 3) { const g = document.createRange(); g.selectNodeContents(c); out.push(...g.getClientRects()); } } };
  walk(t); return out;
}
function titleClear({ t, row, lh, k }, split, pill) {
  if (Math.round(t.offsetHeight / lh) !== (split ? 2 : 1)) return false; // (split: the pieces' line is the second, so the words fit the first)
  const r = document.createRange(); r.selectNodeContents(t);
  const p = split && t.querySelector(".tico"), pb = p && p.getBoundingClientRect(); // (the pieces' line is a block as wide as the title: its pieces count, not it)
  const cp = pill && titlePill(t), cb = cp && cp.getBoundingClientRect();
  const inside = q => cb && q.left >= cb.left - .5 && q.right <= cb.right + .5 && q.top >= cb.top - .5 && q.bottom <= cb.bottom + .5;
  const ink = (t.querySelector(LENS_NODES) ? titleInk(t) : [...r.getClientRects()]).filter(q => q.width > 0 && q.height > 0 && !(pb && q.left === pb.left && q.right === pb.right && q.top === pb.top) && !inside(q));
  // (the "Needs ..." line by its letters: its box is as wide as its widest allowed line, its lines are centred in it)
  const parts = [...row.querySelectorAll(":scope > .side > *")].flatMap(c => { if (!c.matches(".need3")) return [c.getBoundingClientRect()]; const g = document.createRange(); g.selectNodeContents(c); return [...g.getClientRects()]; }).filter(q => q.width > 0 && q.height > 0);
  const hit = (a, q, gx, gy) => q.left < a.right + gx && q.right > a.left - gx && q.top < a.bottom + gy && q.bottom > a.top - gy;
  if (cb && parts.some(q => hit(cb, q, 0, 4 * k))) return false;
  return !ink.some(i => (cb ? [...parts, cb] : parts).some(q => hit(i, q, TITLE_GAP * k, 0)));
}
// A title is fitted again only when something it depends on changed (its words and pieces, the card's width, its side,
// its description, the design and fonts): the last layout found for the same inputs is set straight away, writes only.
// (Every tap redraws cards and runs this; trying each layout anew cost the page several layouts per tap, more where
// many titles wrap: Dec 4, the Niconico comments taps on GitHub's machines.)
const titleFits = new Map();
const titleSig = (t, row) => { const sd = row.querySelector(":scope > .side"), sm = row.querySelector(":scope > .txt > .sum");
  return [row.offsetWidth, document.documentElement.className, document.fonts ? document.fonts.status : "", glassPlain(t), sd ? glassPlain(sd) : "", sm ? sm.textContent : ""].join("\u0001"); };
function titleUse(t, f) { titleSet(t, f.ext, f.split, f.pill); if (f.pill) { t.style.setProperty("--tpx", f.tpx); t.style.setProperty("--tpy", f.tpy); } }
function fitTitles(root) {
  const all = [...root.querySelectorAll(FIT_TITLE)].filter(t => !t.closest(".kin.duo2") && !t.querySelector(".tw"));
  if (titleFits.size > 2000) titleFits.clear();
  const sigs = all.map(t => { const row = t.parentElement.parentElement; return [t, row.dataset.row, row.offsetWidth ? titleSig(t, row) : null]; });
  const fresh = [];
  sigs.forEach(([t, k, sig]) => { const f = k && sig && titleFits.get(k); if (f && f.sig === sig) titleUse(t, f); else fresh.push([t, k, sig]); });
  const todo = fresh.map(x => x[0]);
  todo.forEach(t => { if (t.classList.contains("tfit") || t.classList.contains("tsplit") || t.classList.contains("tpill")) titleSet(t, 0, false, 0); });
  const keep = () => fresh.forEach(([t, k, sig]) => { if (k && sig) titleFits.set(k, { sig, ext: t.classList.contains("tfit") ? -parseFloat(t.style.marginRight) : 0, split: t.classList.contains("tsplit"), pill: t.classList.contains("tpill") ? parseFloat(t.parentElement.parentElement.style.getPropertyValue("--tproom")) - TITLE_GAP : 0, tpx: t.style.getPropertyValue("--tpx"), tpy: t.style.getPropertyValue("--tpy") }); });
  // (all read, then all set, then all checked: a few layouts for the list, not a few per card)
  const wraps = todo.map(t => {
    const row = t.parentElement.parentElement; if (!t.offsetWidth || !row.querySelector(":scope > .side")) return null;
    const lh = parseFloat(getComputedStyle(t).lineHeight) || 20;
    return t.offsetHeight > lh * 1.5 ? { t, row, lh } : null;
  }).filter(Boolean);
  if (!wraps.length) return keep();
  const open = wraps.map(w => w.row.querySelector(":scope > .txt > .sum.open")).filter(Boolean);
  open.forEach(e => { e.style.transition = "none"; e.closest(".row").classList.add("tmeas"); });
  wraps.forEach(w => w.t.classList.add("tone"));
  wraps.forEach(w => {
    const { t, row } = w, rr = row.getBoundingClientRect(), k = w.k = rr.width / row.offsetWidth || 1;
    const room = (rr.right - parseFloat(getComputedStyle(row).paddingRight) * k - t.getBoundingClientRect().left) / k, col = t.parentElement.clientWidth;
    const fit = width => width <= room + .5 ? Math.max(0, Math.ceil(width - col) + 1) : -1;
    // widths on one line: the whole title; without the pill; the words alone (to the end of the last word)
    const p = t.querySelector(".tico"), b = titlePill(t), upTo = e => { const r = document.createRange(); r.selectNodeContents(t); r.setEndBefore(e); return r.getBoundingClientRect().width / k; };
    const hasCtl = !!row.querySelector(":scope > .side > :is(.lt7, .sw, .state)"), ph = b ? b.offsetHeight : 0;
    w.tries = [[fit(t.offsetWidth), false, 0]];
    if (b && hasCtl) { w.tries.push([fit(upTo(b)), false, ph]); if (b.previousElementSibling) w.tries.push([fit(upTo(p)), true, ph]); }
    if (p) w.tries.push([fit(upTo(p)), true, 0]);
    w.tries = w.tries.filter(x => x[0] >= 0);
  });
  wraps.forEach(w => w.t.classList.remove("tone"));
  // each layout in turn, for every title still open: set, place the corner pill, check, take back what doesn't fit
  let left = wraps.filter(w => w.tries.length);
  while (left.length) {
    const now = left.map(w => [w, w.tries.shift()]);
    now.forEach(([w, [ext, split, pill]]) => titleSet(w.t, ext, split, pill));
    now.filter(([, x]) => x[2]).map(([w]) => [w, titlePillPlace(w)]).forEach(([w, at]) => { if (at) { w.t.style.setProperty("--tpx", at[0].toFixed(1) + "px"); w.t.style.setProperty("--tpy", at[1].toFixed(1) + "px"); } });
    const bad = now.filter(([w, [, split, pill]]) => !titleClear(w, split, pill));
    bad.forEach(([w]) => titleSet(w.t, 0, false, 0));
    left = bad.map(([w]) => w).filter(w => w.tries.length);
  }
  keep();
  if (!open.length) return;
  open.forEach(e => e.closest(".row").classList.remove("tmeas")); void open[0].offsetHeight; // (unfolded again at once, not easing open)
  open.forEach(e => (e.style.transition = ""));
}
// The title's words where they are drawn, in the card's own pixels (each word, and each piece after the words: the
// lock, the New tag, the sub-options pill, as one), for titleReflow
const titleTokens = (t, fn) => t.childNodes.forEach(n => n.nodeType === 1 ? (n.classList.contains("nw") ? titleTokens(n, fn) : n.tagName !== "WBR" && fn(n, null)) : n.nodeType === 3 && fn(null, n));
function titleWords(row) {
  const t = row.querySelector(":scope > .txt > .ttl"); if (!t || !t.offsetWidth) return null;
  const rr = row.getBoundingClientRect(), k = rr.width / row.offsetWidth || 1, out = new Map(); let i = 0;
  const at = (key, q) => out.set(key, [(q.left - rr.left) / k, (q.top - rr.top) / k]);
  titleTokens(t, (e, n) => {
    if (e) return at(e.getAttribute("class") || e.tagName, e.getBoundingClientRect());
    const re = /\S+/g; let m; while ((m = re.exec(n.data))) { const g = document.createRange(); g.setStart(n, m.index); g.setEnd(n, m.index + m[0].length); at("w" + i++ + m[0], g.getBoundingClientRect()); }
  });
  return out;
}
// A card whose lock came or went may lay its title out anew (the room the lock column left, TITLE_GAP): its words
// move to their new places in step with the card easing to its new height (unlockMorph), instead of jumping (Max,
// Dec 4: unlocking may make new room, which the title takes with an animation). The words that move fade out where they
// were, then fade in where they go (the others stay still), so no word ever crosses or covers another on the way.
const REFLOW_MS = () => ULK_MS * .6;
function titleReflow(row, was) {
  const now = was && titleWords(row); if (!now || GLIDE_REDUCED.matches) return;
  // (matched by word, and the pieces by kind: the lock that went with the lock is not there to move)
  const by = new Map([...now].filter(([key, q]) => was.has(key) && (Math.abs(q[0] - was.get(key)[0]) > 1 || Math.abs(q[1] - was.get(key)[1]) > 1)));
  if (!by.size) return;
  const t = row.querySelector(":scope > .txt > .ttl"), moved = [], ghosts = [];
  listQuiet(() => {
    let i = 0; const nodes = []; titleTokens(t, (e, n) => nodes.push(e || n));
    nodes.forEach(n => {
      if (n.nodeType === 1) { moved.push([n, n.getAttribute("class") || n.tagName]); return; }
      const f = document.createDocumentFragment();
      n.data.split(/(\s+)/).forEach(w => { if (!w) return; if (/^\s/.test(w)) { f.append(w); return; } const s = document.createElement("span"); s.className = "tw"; s.textContent = w; f.append(s); moved.push([s, "w" + i++ + w]); });
      n.replaceWith(f);
    });
    moved.forEach(([e]) => e.classList.add("twm"));
  });
  // (a ghost is placed in the card, the nearest box with a position: where the word's box was, from where its letters were)
  const rr = row.getBoundingClientRect(), k = rr.width / row.offsetWidth || 1;
  const plan = moved.map(([e, key]) => { const q = by.get(key); if (!q) return null; const w = was.get(key), b = e.getBoundingClientRect();
    return { e, x: w[0] + (b.left - rr.left) / k - q[0], y: w[1] + (b.top - rr.top) / k - q[1] }; }).filter(Boolean);
  listQuiet(() => plan.forEach(p => { const g = p.e.cloneNode(true); g.classList.add("tghost"); g.setAttribute("aria-hidden", "true"); g.style.left = p.x + "px"; g.style.top = p.y + "px"; t.appendChild(g); ghosts.push([g, p]); }));
  const opt = { duration: REFLOW_MS(), easing: "cubic-bezier(.4,0,.2,1)" };
  const anims = plan.map(p => p.e.animate([{ opacity: 0 }, { opacity: 0, offset: .45 }, { opacity: 1 }], opt));
  ghosts.forEach(([g]) => anims.push(g.animate([{ opacity: 1 }, { opacity: 0, offset: .45 }, { opacity: 0 }], { ...opt, fill: "forwards" })));
  const done = () => listQuiet(() => { if (!t.isConnected) return; ghosts.forEach(([g]) => g.remove()); t.querySelectorAll(".tw").forEach(s => s.replaceWith(s.textContent)); t.normalize(); t.querySelectorAll(".twm").forEach(e => e.classList.remove("twm")); });
  Promise.all(anims.map(a => a.finished.catch(() => {}))).then(done);
}
// The slide goes far enough for the last letter to clear the fade at the right edge (it stopped 6 px
// past the edge, so a short overflow like "Course progress" never showed its end), and the start of the
// line is only faded once it has moved (--mql). The press usually redraws the card a moment later, which
// threw the sliding title away mid-slide, so every title broke off after about 0.4 s: fitLines, which runs
// after every redraw, finds the new title by its setting and carries the slide on from the same point
// (Max, Nov 25: "broken universally").
const MQ_FADE = 10;
let mqLast = null;
function slideLine(e, key, from = 0) {
  const over = e.scrollWidth - e.clientWidth; if (over < 2 || e.classList.contains("mq")) return;
  e.classList.add("mq");
  const d = -(over + MQ_FADE + 4) + "px", l = MQ_FADE + "px", dur = 1600 + over * 22;
  const a = e.animate([{ textIndent: "0px", "--mql": "0px" }, { "--mql": l, offset: .12 }, { textIndent: d, "--mql": l, offset: .42 }, { textIndent: d, "--mql": l, offset: .62 }, { "--mql": l, offset: .88 }, { textIndent: "0px", "--mql": "0px" }], { duration: dur, easing: "cubic-bezier(.45,0,.25,1)" });
  if (from) a.currentTime = Math.min(from, dur - 1);
  a.onfinish = a.oncancel = () => e.classList.remove("mq");
  mqLast = key ? { key, el: e, t0: performance.now() - from, dur } : null;
}
function resumeSlide() {
  const m = mqLast; if (!m || m.el.isConnected) return;
  const at = performance.now() - m.t0; if (at >= m.dur) { mqLast = null; return; }
  const t = $("list").querySelector(m.key); if (t) slideLine(t, m.key, at);
}
// the title a row shows in the list: shortened in a two-column family, the family's word added to its parent
function rowTitle(k) {
  if (FAMILY[k]) return AREA_OVER[k] || areaTitle(shownTitle(k), FAMILY[k]);
  // a sub-setting Morphe titles like the switch it sits under ("Library / You bottom menu filter" twice, once
  // as "Enable ..."): it holds what the switch filters, so it is called that (Max, Nov 29: titles repeated)
  const up = DIRECT_PARENT[k]; if (up && !FAMILY[up] && shownTitle(up) === shownTitle(k)) return listNames(k) ? "" : "Filter"; // the toggles under it need no title of their own (Max, Nov 29: remove "Items")
  const pw = DIRECT_PARENT[k] && compactWord(DIRECT_PARENT[k]); if (pw) return dropWord(shownTitle(k), pw);
  const w = compactWord(k); return w ? withWord(shownTitle(k), w) : shownTitle(k);
}
// A list sub-option with no title of its own (its switch's card names it, "Comments carousel filter"): its
// Reset sits under that switch's Off / On toggle instead of on a row of its own, sliding in while the
// toggle rises to keep the pair centred, in step with the drop-down, only while the switch is on and its
// drop-down open (Max, Nov 30; .sreset in list.css, every such card)
const soleList = par => PREF[par] && PREF[par].type === "boolean" ? (KIDS[par] || []).find(x => isListBox(x) && DIRECT_PARENT[x] === par && !rowTitle(x)) : undefined;
const lresetHTML = (k, dis) => { const same = String(V(k) ?? "") === String(defaults[k] ?? "") || JSON.stringify(listItems(k)) === JSON.stringify(listItems(k, defaults[k])); return `<button class="resetbtn lreset" data-lreset="${k}" ${same || dis ? "disabled" : ""} title="Restore the default list" aria-label="Restore the default list">${I("reset")}Reset</button>`; };
function rowHTML(k, live) {
  const p = PREF[k]; const a = A[k];
  const dis = !parentsOk(k);
  const isBool = p.type === "boolean";
  // an info row Morphe still stores a value for (a picked file, a channel whitelist) keeps its editor
  // (Morphe draws these with its own slider, picker or list dialog; any one with a value type has an editor here)
  const editInfo = p.widget === "NonInteractivePreference" && !!p.type && p.type !== "screen";
  const info = !editInfo && (!p.type || p.type === "screen" || p.widget === "NonInteractivePreference" || p.widget === "IntentPreference");
  let right = "", ctl = "";
  const swHTML = () => `<button class="sw" role="switch" data-sw="${k}" aria-checked="${!!V(k)}" aria-label="${esc(shownTitle(k))}"></button>`;
  if (OFF_LIST.has(k)) { right = `<button class="sw" role="switch" data-sw="${k}" aria-checked="${String(V(k)) !== "off"}" aria-label="${esc(shownTitle(k))}"></button>`; ctl = controlFor(k); }
  else if (isBool && design === "clean" && cleanOf(k)) right = toggleHTML(k);
  else if (isBool) right = swHTML(); // the Morphe design, and a setting the Clean design can't read: a switch
  else if (live && a.kind !== "scenario") ctl = controlFor(k);
  else if (!info) ctl = controlFor(k);
  else if (ACTION_ROWS[k]) right = actionFor(k); // a compact pill on the right, where the toggles sit (Max, Nov 24)
  else ctl = linkFor(k);
  if (ROW_TOGGLES[k]) { ctl = ""; right = wwToggle(k); }
  // A list setting (speeds, filter words): the chips are the control, so nothing sits on the right and
  // they get the card's full width. Its Reset is a small pill beside the title, greyed out like the
  // screen's Reset until the list differs from Morphe's own (it asks before restoring).
  // locked (Max, Nov 23): the control is greyed out under a cover that shows only the gold lock; when the
  // setting unlocks, the lock breaks and the cover opens from the middle to both ends (unlockFx)
  if (dis) { if (right) right = withLock(right); else if (ctl) ctl = withLock(ctl); }
  let lreset = "";
  const sole = !info && isListBox(k) && DIRECT_PARENT[k] && soleList(DIRECT_PARENT[k]) === k;
  if (!info && isListBox(k)) { right = ""; if (!sole) lreset = lresetHTML(k, dis); }
  const lk = right && soleList(k); if (lk) right += `<div class="sreset"><div>${lresetHTML(lk, !parentsOk(lk))}</div></div>`;
  const note = isNote(k);
  const cls = note ? ["row", "note", live ? "live" : "fallback"] : ["row", live ? "live" : "fallback"];
  if (sole) cls.push("lsole");
  if (selected === k) cls.push("sel");
  if (dis) cls.push("dis");
  if (PARENT_OF[k]) { if (peeking(k)) cls.push("peek"); else if (!kidVisible(k)) cls.push("hide"); }
  if (live && (a.kind === "vis" || a.kind === "overlay") && !shown(k)) cls.push("offstate");
  const sum = info ? (fmtSum(k, String(p.summary || (DYN_SUMMARY[k] ? DYN_SUMMARY[k]() : ""))).replace(LINK_PAGES[k] ? TAP_LINK : /\s*Tap here to open \S+\s*$/, "") || (p.type === "screen" ? "Opens a sub-screen in Morphe settings" : "Information")) : summaryFor(k); // the link has its own button (linkFor)
  const blk = dis ? blockerOf(k) : null;
  const bp = dis ? null : borrowedParent(k);
  // a lock on one of YouTube's own settings leads there too (Max, Dec 5: "there's no button to take the user to the
  // correct setting"): in the app it opens YouTube's settings, elsewhere it says where the setting is (press.js)
  const ytLock = dis && !blk ? editorRuleUnmet(k) : null;
  const goto = ytLock && ytLock.yt ? `<button class="goto" data-ytgo="${k}" title="${esc(ytLock.need)}">Take me ${I("arrow")}</button>`
    : blk ? `<button class="goto" data-goto="${k}">${sectionOf(blk) !== section ? "Change it here" : "Take me"} ${I("arrow")}</button>`
    : bp ? `<button class="goto more" data-more="${k}" data-target="${bp}" title="${esc(shownTitle(bp))}">More ${I("arrow")}</button>` : "";
  // locked: a short line beside "Take me there" (the full reason is its tooltip), so the card keeps
  // the height of an unlocked one
  const need = dis ? `<div class="need3" title="${esc(needText(k).replace(/<[^>]*>/g, ""))}">${shortNeed(k)}</div>` : "";
  const tags = isNewKey(k) ? NEW_TAG : "";
  const kids = KIDS[k] ? KIDS[k].filter(x => kidVisible(x) || (x === peekKid && peekPar !== k)).length : 0;
  const kidbtn = kids ? `<button class="kidbtn" data-kidtoggle="${k}" aria-expanded="${!collapsed.has(k)}" aria-label="${kids} sub-options">${kids}${I("expand")}</button>`
    : KIDS[k] ? kidLock(k, KIDS[k].length)
    : deepKidPill(k); // same footprint as the open/close button, so the card never changes width
  const over = overOf(k) ? `<div class="over">${esc(overOf(k))}</div>` : "";
  // (a locked card shows its lock once, on its control's cover; only a card with no control to cover keeps it beside
  // the title. Max, Dec 4: two locks on Resolution on Quality button were redundant)
  const segCol = sbColor(k); if (segCol) cls.push("segcol");
  return `<div class="${cls.join(" ")}" data-row="${k}" data-k="${k}" tabindex="0"${segCol ? ` style="--seg-col:${segCol};--seg-ink:${inkOn(segCol)}"` : ""}>
    <div class="txt">${over}${lreset ? '<div class="ttlrow">' : ""}<div class="ttl">${note ? I("info", "noteico") : ""}${ttlHTML(rowTitle(k), (dis && !right && !ctl ? I("lock", "lk") : "") + tags + kidbtn)}</div>${lreset ? lreset + "</div>" : ""}
      ${sum ? `<div class="sum">${sumHtml(sum)}</div>` : ""}${partLine(k)}${ctl}</div>${right || goto || need ? `<div class="side">${right}${need}${goto}</div>` : ""}</div>`;
}
// "Hide in comments" alone does not say what is hidden: the row carries its Morphe sub-screen's title
// ("Filter bar") above its own. Rows of one such family that end up next to each other share one card
// with that title once (Max, Nov 24: five small "Filter bar" titles in a row were redundant). Any family
// Morphe groups this way gets it (shareCards), wherever its rows land; a lone row keeps its small title.
// Rows Morphe tells apart only by the category heading above them ("Hide videos in Home" under Blocklist and
// again under Warnlist: Max, Nov 29, titles repeated) carry that heading the same way.
const twinTitled = k => { const p = PREF[k]; return !!p && !!p.categoryTitle && Object.values(PREF).some(q => q !== p && q.subScreen === p.subScreen && q.categoryTitle && q.categoryTitle !== p.categoryTitle && q.title === p.title); };
// (Shorts' "Hide in Home feed & related videos" sits in Feed > Home, away from the other Shorts places: it says "Shorts")
const OVER_AWAY = { morphe_hide_shorts_home: "Shorts" };
// Rows of two Morphe sub-screens with the same title on one editor screen ("Hide Create button" in Navigation bar
// and again in Toolbar: Max, Nov 29, "I don't understand") carry their sub-screen's title, so each says which bar
// (compared by the title the row shows, so "Show Search button" and "Hide Search button" count as one; a row
// whose title already names its sub-screen needs no caption; worked out once per design)
let subTwins = null, subTwinsOf = "";
const subTwin = k => {
  if (!subTwins || subTwinsOf !== design) {
    subTwinsOf = design; subTwins = new Set(); const by = {};
    for (const q of Object.keys(PREF)) { const p = PREF[q]; if (!p.subScreen || !p.subScreenTitle || FAMILY[q]) continue; const id = p.screen + "|" + rowTitle(q).toLowerCase(); (by[id] = by[id] || []).push(q); }
    for (const ks of Object.values(by)) if (new Set(ks.map(q => PREF[q].subScreen)).size > 1) ks.forEach(q => { if (!rowTitle(q).toLowerCase().includes(PREF[q].subScreenTitle.toLowerCase())) subTwins.add(q); });
  }
  return subTwins.has(k);
};
const overRaw = k => OVER_AWAY[k] || (/^(hide|show) in /i.test(title(k)) && PREF[k] && PREF[k].subScreenTitle ? PREF[k].subScreenTitle : twinTitled(k) ? PREF[k].categoryTitle : subTwin(k) ? PREF[k].subScreenTitle : "");
// The line over a title says where a setting acts when another card has the same title ("Toolbar" over Toolbar's
// Notifications button). A card inside a parent of that very name doesn't repeat it (Max, Dec 1: "Navigation bar"
// over Notifications button and Settings button, under the Navigation bar card).
const overOf = k => { const o = overRaw(k); if (!o) return ""; for (let p = DIRECT_PARENT[k] || PARENT_OF[k], n = 0; p && n < 6; p = DIRECT_PARENT[p] || PARENT_OF[p], n++) if (shownTitle(p) === o || title(p) === o) return ""; return o; };
function shareCards(cards) {
  const keyOf = t => { const r = /^<div class="row[^"]*" data-row="([^"]+)"/.exec(t); return r ? r[1] : null; };
  const out = [];
  for (let i = 0; i < cards.length;) {
    const k = keyOf(cards[i]), o = k && overOf(k);
    let j = i + 1;
    if (o) while (j < cards.length && keyOf(cards[j]) && overOf(keyOf(cards[j])) === o) j++;
    if (j - i < 2) { out.push(cards[i]); i = j; continue; }
    const drop = `<div class="over">${esc(o)}</div>`;
    out.push(`<div class="shared" data-share="${esc(o)}"><div class="shead">${esc(o)}</div>${cards.slice(i, j).map(t => t.replace(drop, "")).join("")}</div>`);
    i = j;
  }
  return out;
}
// A "Disable X" card shown as "X" with Off | On keeps Morphe's description as written, with no
// "When Off:" lead-in (Max, Nov 23: dropped on every such card).
// The last word of a title and the badges after it never wrap apart, so a sub-options pill can't end up alone on a line.
// (the pieces after the title stay with its last word; fitTitles may put them on a line of their own, .tico)
function ttlHTML(t, after) { if (!after) return esc(t); const i = t.lastIndexOf(" "); return `${esc(t.slice(0, i + 1))}<span class="nw">${esc(t.slice(i + 1))}<span class="tico">${after}</span></span>`; }

// Rows follow the order their components appear in the preview, top to bottom, left to right
// (doodle and top bar first). Settings without a component (scenarios) keep their order after them.
// Measured once per screen with every hidden component drawn, so toggling never reshuffles the list.
let posCache = { sec: null, pos: {} };
// the settings a screen starts with, before those ordered by the preview: DeArrow opens with its About note and the
// API endpoint it is about (Max, Dec 1)
const SCREEN_TOP = { dearrow: ["dearrow_about", "dearrow_api_url"], sponsorblock: ["sb_about_api"] }; // (Max, Dec 1: SponsorBlock's About this screen at the very top, as on DeArrow)
const LAYOUT = {
  fullscreen: [
    ["On the player", ["hide_video_title", "hide_live_chat_replay_button", "hide_player_related_videos_overlay", "hide_quick_actions", "fullscreen_video_scale", "fullscreen_playlist_panel"]],
    ["Swipe zones", ["swipe_left_zone", "swipe_right_zone", "swipe_top_zone", "swipe_zone_preview", "swipe_zone_width"]],
    ["Shared by every swipe zone", ["swipe_overlay_style", "swipe_overlay_background_opacity", "swipe_overlay_progress_brightness_color", "swipe_overlay_progress_volume_color", "swipe_overlay_progress_speed_color", "swipe_text_overlay_size", "swipe_haptic_feedback", "swipe_press_to_engage", "volume_boost", "swipe_ignore_when_locked", "swipe_lowest_value_enable_auto_brightness", "swipe_save_and_restore_brightness", "swipe_threshold", "swipe_brightness_sensitivity", "swipe_volume_distance", "swipe_volume_steps"]],
    ["Swipe to seek", ["swipe_seek"]],
    ["Entering and leaving fullscreen", ["open_videos_fullscreen", "exit_fullscreen", "force_fullscreen_landscape", "disable_fullscreen_dragged_down_gesture", "disable_fullscreen_pulled_up_gesture", "disable_fullscreen_sliding_down_gesture"]],
    ["Pinch to zoom", ["disable_fullscreen_zoom_gesture", "restore_pinch_to_zoom"]],
  ],
  // Feed > Home holds Morphe's whole Feed screen, which lists its switches A to Z (Max, Nov 29: items seemed
  // to repeat and were grouped poorly): grouped by where each one acts in YouTube, read from Morphe's code
  feed: [
    ["Top of the feed", ["hide_youtube_doodles", "hide_latest_videos_button", "disable_auto_feed_refresh", "hide_filter_bar_in_feed", "hide_filter_bar_in_search", "hide_filter_bar_in_related_videos", "hide_filter_bar_in_history", "hide_filter_bar_in_comments"]],
    ["Videos in the feed", ["feed_card_layout", "hide_video_thumbnail", "hide_seekbar_thumbnail", "feed_watch_later_button", "hide_view_count", "feed_view_count", "hide_upload_time", "hide_video_labels", "restore_original_titles", "hide_live_streams", "open_channel_of_live_avatar", "hide_notify_me_button", "playback_in_feeds"]],
    ["Tapping a video", ["feed_long_press_menu", "queue_type"]],
    ["Video menu (⋮)", ["hide_feed_flyout_menu", "ask_summarize_flyout_menu", "feed_download_flyout_button", "ads_channel_whitelist_flyout_menu", "playback_speed_channel_whitelist_flyout_menu"]],
    ["Shelves and sections", ["hide_shorts_home", "hide_horizontal_shelves", "hide_mix_playlists", "hide_movies_section", "hide_ticket_shelf", "hide_playables", "hide_surveys", "hide_compact_banner"]],
    ["Community posts", ["hide_community_posts", "hide_post_like_dislike_buttons", "hide_post_comment_button", "hide_post_share_button", "hide_post_comments_preview", "post_buttons_layout", "post_image_download", "post_translate"]],
    ["Search", ["hide_floating_microphone_button", "hide_search_term_thumbnails", "hide_you_may_like_section", "hide_artist_cards", "hide_album_cards", "hide_channel_buttons", "hide_image_shelf", "hide_web_search_results", "hide_show_more_button", "hide_help_feedback_menu"]],
    ["Subscriptions and notifications", ["hide_subscribed_channels_bar", "hide_notifications_menu_header", "hide_invite_to_message_card"]],
    ["You tab", ["hide_account_menu", "hide_handle", "hide_history_shelf", "hide_get_premium_button"]],
    ["Playlists", ["playlist_long_press_drag", "playlist_wide_drag_handles", "playlist_hide_removal_snackbar", "hide_unavailable_videos_hidden_banner"]],
    ["Keyword filter", ["hide_keyword_content_home", "hide_keyword_content_subscriptions", "hide_keyword_content_search", "hide_keyword_content_comments", "hide_keyword_content_posts", "hide_keyword_content_phrases", "hide_keyword_content_about_whole_words", "hide_keyword_content_about"]],
    ["AI channel filter", ["hide_aislist_blocklist_home", "hide_aislist_blocklist_search", "hide_aislist_warnlist_home", "hide_aislist_warnlist_search", "aislist_submit_flyout_menu", "hide_aislist_about", "hide_aislist_attribution"]],
  ],
};
function stagePositions() {
  const st = $("stage");
  if (posCache.sec === section || st.dataset.sec !== section) return posCache.pos;
  const pos = {}, sr = st.getBoundingClientRect();
  st.classList.add("measure");
  st.querySelectorAll("[data-k], [data-also]").forEach(e => {
    const k = e.dataset.k || (e.dataset.also || "").split(" ")[0], r = e.getBoundingClientRect(); if (!r.width && !r.height) return;
    let y = r.top - sr.top, x = r.left - sr.left;
    for (let q = e.parentElement; q && q !== st; q = q.parentElement) { y += q.scrollTop; x += q.scrollLeft; }
    const v = Math.round(y / 14) * 10000 + Math.max(0, Math.round(x));
    if (pos[k] === undefined || v < pos[k]) pos[k] = v;
    if (e.dataset.also && e.dataset.k && (pos[e.dataset.k] === undefined || v < pos[e.dataset.k])) pos[e.dataset.k] = v;
  });
  st.classList.remove("measure");
  // a part drawn in another part's slot, one at a time (the top bar's Notifications button where Create is, by the swap)
  // takes that slot's place in the list when it isn't drawn (Max, Dec 1: it sat with the navigation bar's cards)
  for (const [k, like] of Object.entries(SAME_SLOT)) if (pos[k] === undefined && pos[like] !== undefined) pos[k] = pos[like] + 1;
  posCache = { sec: section, pos };
  return pos;
}
const SAME_SLOT = { morphe_hide_toolbar_notification_button: "morphe_hide_toolbar_create_button", morphe_hide_toolbar_create_button: "morphe_hide_toolbar_notification_button" };
function byPosition(keys) {
  const pos = stagePositions(), idx = new Map(keys.map((k, i) => [k, i]));
  const at = k => pos[k] !== undefined ? pos[k] : null;
  const placed = keys.filter(k => at(k) !== null).sort((a, b) => at(a) - at(b) || idx.get(a) - idx.get(b));
  const rest = placeDependents([placed], keys.filter(k => at(k) === null));
  return keepTogether([...placed, ...rest]);
}
// Related settings sit together in a tab's list (Max, Nov 20: the three Shorts speed settings were apart),
// whatever their parts' places in the preview and whether they have a preview at all: each group lands,
// in this order, where its first member would be. A member without a preview leaves "More settings" for
// its group; a group with no previewed member stays together under "More settings". Members in another
// tab, or that are sub-options, are left where they are. One table for every tab.
const RELATED = [
  // Shorts
  ["shorts_playback_speed_default", "shorts_remember_playback_speed", "shorts_playback_speed_flyout_button"],
  ["shorts_autoplay", "shorts_autoplay_background", "shorts_disable_background_playback"],
  ["hide_shorts_flyout_audio_track", "hide_shorts_flyout_captions", "shorts_download_flyout_button"],
  // Video & audio
  ["playback_speed_default", "custom_speed_menu", "remember_playback_speed_last_selected", "disable_playback_speed_music", "playback_speed_channel_whitelist"],
  ["video_quality_default_wifi", "video_quality_default_mobile", "remember_video_quality_last_selected", "prioritize_video_quality", "advanced_video_quality_menu", "hide_premium_video_quality"],
  ["shorts_quality_default_wifi", "shorts_quality_default_mobile", "remember_shorts_quality_last_selected"],
  ["video_delay", "video_delay_bluetooth_only"],
  // Watch page: Ambient mode first, its fullscreen switch next to it, then Enhanced (which replaces it) with its options
  ["disable_ambient_mode", "bypass_ambient_mode_restrictions", "disable_fullscreen_ambient_mode", "enhanced_ambient_mode"],
  // Behaviour
  ["do_not_remember_loop_video", "loop_count", "loop_count_clear"],
  ["download_force_4k", "download_mode"],
  // Look
  ["theme_color_dark", "theme_color_dark_custom", "theme_color_light", "theme_color_light_custom", "theme_color_change_foreground"],
  ["custom_font_type", "custom_font_file"],
  ["gradient_loading_screen", "splash_screen_style", "splash_screen_duration"],
  ["series_tracker", "series_tracker_completion", "series_tracker_backup"],
  // Feed
  ["hide_view_count", "feed_view_count"],
  ["hide_community_posts", "hide_post_like_dislike_buttons", "hide_post_comment_button", "hide_post_share_button", "hide_post_comments_preview", "post_buttons_layout", "post_image_download", "post_translate"],
  ["hide_filter_bar_in_feed", "hide_filter_bar_in_search", "hide_filter_bar_in_related_videos", "hide_filter_bar_in_history", "hide_filter_bar_in_comments"],
  ["hide_keyword_content_home", "hide_keyword_content_subscriptions", "hide_keyword_content_search", "hide_keyword_content_comments", "hide_keyword_content_posts", "hide_keyword_content_phrases", "hide_keyword_content_about_whole_words", "hide_keyword_content_about"],
  ["hide_aislist_blocklist_home", "hide_aislist_blocklist_search", "hide_aislist_warnlist_home", "hide_aislist_warnlist_search", "aislist_submit_flyout_menu", "hide_aislist_about", "hide_aislist_attribution"],
  ["hide_feed_flyout_menu", "ads_channel_whitelist_flyout_menu", "ask_summarize_flyout_menu", "playback_speed_channel_whitelist_flyout_menu", "feed_download_flyout_button"],
  ["playlist_long_press_drag", "playlist_wide_drag_handles", "playlist_hide_removal_snackbar"],
  // Captions
  ["preferred_caption_language", "secondary_caption_language", "auto_translate_additional_languages"],
];
function relate(list, rest) {
  for (const g of RELATED) {
    const ks = g.map(x => "morphe_" + x).filter(k => !PARENT_OF[k] && (list.includes(k) || rest.includes(k))); if (ks.length < 2) continue;
    const at = Math.min(...ks.map(k => list.indexOf(k)).filter(i => i >= 0)), into = isFinite(at) ? list : rest;
    const where = isFinite(at) ? at : Math.min(...ks.map(k => rest.indexOf(k)));
    ks.forEach(k => [list, rest].forEach(l => { const i = l.indexOf(k); if (i >= 0) l.splice(i, 1); }));
    into.splice(where, 0, ...ks);
  }
}
// settings that belong right after another one wherever their own parts sit
const NEXT_TO = { morphe_custom_speed_menu: "morphe_playback_speed_default" };
function keepTogether(list) {
  for (const [k, after] of Object.entries(NEXT_TO)) {
    const i = list.indexOf(k); if (i < 0 || !list.includes(after)) continue;
    list.splice(i, 1); list.splice(list.indexOf(after) + 1, 0, k);
  }
  return list;
}
// A setting that only matters once another one is set up (Speed step needs a Speed swipe zone) and has
// nothing of its own in the preview goes right after the related settings: after the one that unlocks
// under the same condition and is most alike by name (Overlay timeout after the overlay settings), else
// after the setting it depends on. Not at the top or the bottom of the screen. One rule for every tab,
// the captioned ones and sub-options included.
// lists: the arrays the rows are placed into (changed in place); returns the rows with nothing related.
const condOf = k => String(PREF[k].availability || "") + "|" + (PREF[k].parents || []).map(x => x.key + x.mode).join(",");
const alike = (a, b) => { let n = 0; while (n < a.length && a[n] === b[n]) n++; return n; };
function placeDependents(lists, movable) {
  const rest = [];
  for (const k of movable) {
    const c = condOf(k); let at = null, best = -1;
    if (c !== "|") lists.forEach(l => l.forEach((x, i) => { if (x !== k && condOf(x) === c && alike(x, k) >= best) { best = alike(x, k); at = [l, i]; } }));
    if (!at) { const deps = new Set([...(PREF[k].parents || []).map(x => x.key), ...availKeys(k)]); lists.forEach(l => l.forEach((x, i) => { if (deps.has(x)) at = [l, i]; })); }
    if (at) at[0].splice(at[1] + 1, 0, k); else rest.push(k);
  }
  return rest;
}
// a switch's identity across a redraw: its setting, or its list and name for a list's own toggles (listChoices)
const swKey = x => x.dataset.sw ?? `${x.closest("[data-lst]")?.dataset.lst}|${x.dataset.lch}`;
let lastVis = { sec: null, keys: new Set() };
const pickedFiles = {}; // images chosen with a file picker, kept for this visit only
const KID_TURN_MS = 280; // a sub-settings pill changing its look: as long as its arrow takes to turn (workbench.css)
const foldingKids = new Map(); // sub-option groups still folding away: their old rows, and until when
// peekPar: a parent whose locked sub-settings are shown, locked, after a tap on its lock pill (Max, Nov 20:
// the pill looked like a button and did nothing). Each one says what unlocks it.
let peekKid = null, peekPar = null, lastOpen = new Set(), lastDis = { sec: null, keys: new Set() };
function setPeekKid(v) { return (peekKid = v); } // set from another file
function setPeekPar(v) { return (peekPar = v); } // set from another file
const collapsed = new Set();
// a screen whose settings come from all over (SECTIONS entry with byPlace) lists them under where each one lives
const byPlaceOf = id => !!SECTIONS.find(s => s.id === id)?.byPlace;
function renderList() {
  if (searching) return renderSearch();
  const m = MEMBERS[section];
  const parts = []; // a heading's markup, or a group as an array of its cards' markup (see paintList)
  const isLive = k => m.live.includes(k);
  const wantOpen = new Set();
  const withKids = k => {
    if (k.startsWith("@area:")) return areaCard(+k.slice(6), isLive);
    let out = rowHTML(k, isLive(k));
    const ks = KIDS[k];
    if (ks) {
      const any = ks.some(x => kidVisible(x) || peeking(x));
      if (any && (!collapsed.has(k) || ks.some(peeking))) wantOpen.add(k);
      // parent and its sub-options travel as one unit, so in two columns they stay in the same column
      // a sub-option of a sub-option (Audio time stretching needs Audio pitch controls) sits right under
      // the one it depends on, one step further in
      const deep = x => DIRECT_PARENT[x] && DIRECT_PARENT[x] !== k && ks.includes(DIRECT_PARENT[x]);
      const flat = byPosition(ks).filter(x => !deep(x) && !inlineSwOf(x)), order = []; // (a switch drawn among a list's toggles has no row)
      const put = x => { order.push(x); byPosition(ks.filter(y => deep(y) && DIRECT_PARENT[y] === x)).forEach(put); };
      flat.forEach(put); ks.forEach(x => { if (!order.includes(x) && !inlineSwOf(x)) order.push(x); });
      out = `<div class="unit">${out}<div class="kids ${lastOpen.has(k) ? "open" : ""}" data-kids-of="${k}"><div class="kin${compactWord(k) ? " duo2" : ""}">${order.map(x => { const h = rowHTML(x, isLive(x)); return deep(x) ? h.replace('class="row ', 'class="row deep ') : h; }).join("")}</div></div></div>`;
    }
    return out;
  };
  // Settings Morphe added that have not been reviewed for the editor yet (isNewKey, core.js) are pinned to the top
  // of their screen under "New settings", with their sub-settings, instead of going to the end under "More
  // settings", which holds the reviewed ones without an animation (Max, Dec 2: the New tag is part of the editor
  // for good: whenever Morphe adds settings, they are first on their screen until reviewed).
  const isNewTop = k => isNewKey(k) && !PARENT_OF[k];
  const unreviewed = byPlaceOf(section) ? [] : [...m.live, ...m.misc].filter(isNewTop);
  // (the note says "no preview yet" only while none of them has one: a new setting given its animation stays here
  // until Max has reviewed it)
  if (unreviewed.length) parts.push(`<div class="sechead newhead" data-h="new">New settings<span class="nolive">${unreviewed.some(k => m.live.includes(k)) ? "Added by Morphe" : "Added by Morphe, no preview yet"}</span></div>`, shareCards(unreviewed.map(withKids)));
  const notNew = k => !unreviewed.includes(k);
  if (byPlaceOf(section)) {
    // a screen listing settings from all over (byPlace): each group is headed by where its settings live
    const groups = Object.groupBy(m.misc.filter(k => !PARENT_OF[k] || !m.misc.includes(PARENT_OF[k])), k => placeLabel(sectionOf(k)));
    for (const g of Object.keys(groups).sort()) parts.push(`<div class="gtitle" data-h="${esc(g)}">${esc(g)} · <span class="gn">${groups[g].length}</span></div>`, shareCards(groups[g].map(withKids)));
  } else if (section !== "misc") {
    const top = m.live.filter(k => !PARENT_OF[k] && notNew(k));
    // in the clean design a setting whose title can't be converted keeps Morphe's look, at the end
    const ordered0 = byPosition(top), ordered = [...ordered0.filter(k => !cleanBroken(k)), ...ordered0.filter(cleanBroken)];
    const rest = m.misc.filter(k => !PARENT_OF[k] && notNew(k));
    relate(ordered, rest);
    gatherAreas(ordered, rest);
    // settings a screen opens with, whatever their preview (SCREEN_TOP)
    const first = (SCREEN_TOP[section] || []).map(x => "morphe_" + x).filter(x => ordered.includes(x) || rest.includes(x));
    first.forEach(x => [ordered, rest].forEach(a => { const i = a.indexOf(x); if (i >= 0) a.splice(i, 1); }));
    let live = [];
    const lay = LAYOUT[section];
    if (lay) {
      // screens with a lot of related settings get small captions so it is clear what belongs together
      // a caption can take settings without a preview too: they leave "More settings" for it
      const used = new Set(), caps = lay.map(([cap, ks]) => [cap, ks.map(x => "morphe_" + x).filter(x => ordered.includes(x) || rest.includes(x))]);
      caps.forEach(([, inSec]) => inSec.forEach(x => { const i = rest.indexOf(x); if (i >= 0) rest.splice(i, 1); }));
      caps.forEach(([, inSec]) => inSec.forEach(x => used.add(x)));
      // settings not in a caption join the related ones (see placeDependents); only the rest go first
      const left = placeDependents(caps.map(c => c[1]), ordered.filter(x => !used.has(x))).map(withKids);
      for (const [cap, inSec] of caps) {
        const body = inSec.map(withKids);
        if (body.length) live.push(`<div class="subhead" data-h="${esc(cap)}">${esc(cap)}</div>`, ...body);
      }
      live = [...left, ...live];
    } else live = ordered.map(withKids);
    live = [...first.map(withKids), ...live];
    if (live.length) parts.push(shareCards(live));
    if (unreviewed.length && live.length) parts.splice(parts.length - 1, 0, `<div class="sechead" data-h="all">Settings</div>`);
    if (rest.length) { if (ordered.length || unreviewed.length) parts.push(`<div class="sechead" data-h="more">More settings<span class="nolive">No live preview or animation</span></div>`); parts.push(shareCards(rest.map(withKids))); }
  } else {
    // (the screen you are on is not named again: Max, Dec 1, "Miscellaneous › PoToken provider" on Miscellaneous;
    // its own settings lead without a heading, each of its sub-screens is headed by its own name)
    const here = placeLabel(section).split(" › ").pop();
    // (settings Morphe places on no screen go without a heading too: Max, Dec 1, remove "Unplaced · 5")
    // (settings with a story are on this screen too, in Morphe's order: Max, Dec 3, engine+ round 2, Show in-app
    // notification for patch updates and Change share links to youtu.be were given stories and left the list)
    const at = k => CAT.preferences.findIndex(p => p.key === k), mine = [...m.misc, ...m.live].sort((a, b) => at(a) - at(b));
    const groups = Object.groupBy(mine.filter(k => !PARENT_OF[k] && notNew(k)), k => { const sc = PREF[k].screenTitle, sub = PREF[k].subScreenTitle; return !sc ? "" : sc === here ? sub || "" : sc + (sub ? " › " + sub : ""); });
    if (unreviewed.length && groups[""]) parts.push(`<div class="sechead" data-h="all">Settings</div>`); // (after New settings, the screen's own ones)
    for (const g of Object.keys(groups).sort()) parts.push(...(g ? [`<div class="gtitle" data-h="${esc(g)}">${esc(g)} · <span class="gn">${groups[g].length}</span></div>`] : []), shareCards(groups[g].map(withKids)));
  }
  const list = $("list");
  // sub-options that are about to fold away keep their old look (no locks popping in) while they
  // close; the new state is swapped in once they are out of sight
  // (a second render during the fold, e.g. from the selection that follows the toggle, keeps them too)
  const closingOld = new Map(), now0 = performance.now();
  if (lastVis.sec !== section) foldingKids.clear();
  foldingKids.forEach((v, grp) => { if (v.until > now0 && !wantOpen.has(grp)) closingOld.set(grp, v.old); else foldingKids.delete(grp); });
  if (lastVis.sec === section) list.querySelectorAll(".kids.open").forEach(b => { if (!wantOpen.has(b.dataset.kidsOf)) { const old = b.querySelector(".kin").innerHTML, btn = kidBtnHTML(list.querySelector(`[data-row="${b.dataset.kidsOf}"] .kidbtn`)); closingOld.set(b.dataset.kidsOf, old); foldingKids.set(b.dataset.kidsOf, { old, btn, until: now0 + 320 }); } });
  // a lock pill that stays a lock pill through the redraw (its locked sub-settings shown or hidden again by a tap
  // on it) keeps its old look for a frame, so its change eases like the count pill of a parent that is on
  const kidWas = new Map(); if (lastVis.sec === section) list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => kidWas.set(x.dataset.kidpeek, [x.getAttribute("aria-expanded"), getComputedStyle(x).opacity]));
  // switches keep their old position for a frame so the change slides instead of snapping
  const swWas = new Map(); list.querySelectorAll("[data-sw], [data-lch]").forEach(x => swWas.set(swKey(x), [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone]));
  // groups caught mid-fold by this render: their new box carries on from the height it had
  const midFold = new Map(); list.querySelectorAll(".kids:not(.open)").forEach(b => { const h = b.getBoundingClientRect().height; if (h > .5 && foldingKids.has(b.dataset.kidsOf)) midFold.set(b.dataset.kidsOf, h); });
  // descriptions that were unfolded stay unfolded through the redraw, without playing the unfold again
  // (one caught mid-unfold, e.g. by the switch tap that selected its card, carries on from its height)
  // a sub-option that folds away inside a group that stays open keeps its old look while it folds:
  // drawn in its new state it showed a lock and its "Needs ..." line, grew, then shrank
  const oldKidRows = new Map(); list.querySelectorAll(".kids .row:not(.hide)").forEach(r => oldKidRows.set(r.dataset.row, r.outerHTML));
  const wasOpen = new Map([...list.querySelectorAll(".row > .txt > .sum.open")].map(e => [e.closest(".row").dataset.row, e.getBoundingClientRect().height]));
  const headsWere = list.dataset.view === section ? shownHeads(list) : null;
  // a locked card that unlocks loses its "Take me there" and its "needs ..." line: the card eases to its new
  // height and the two fade where they were, instead of the card snapping shorter (Max, Nov 23)
  const lockedWas = new Map(); if (list.dataset.view === section) list.querySelectorAll(".row.dis[data-row]").forEach(r => { const sd = r.querySelector(":scope > .side"); if (!sd || !r.offsetHeight || sd.offsetParent !== r) return; lockedWas.set(r.dataset.row, { h: r.offsetHeight, side: sd.cloneNode(true), x: sd.offsetLeft, y: sd.offsetTop, w: sd.offsetWidth }); });
  const textsWere = list.dataset.view === section ? rowTexts(list) : null;
  // cards whose lock may come or go keep where their title's words were (titleReflow)
  const titlesWere = new Map(); if (list.dataset.view === section) list.querySelectorAll(".row.dis[data-row], .row[data-row]:has(> .txt > .ttl.tfit)").forEach(r => { const w = titleWords(r); if (w) titlesWere.set(r.dataset.row, w); });
  // an info note leaves its group: the cards before and after it stay groups of their own (isNote)
  for (let i = parts.length - 1; i >= 0; i--) {
    const g = parts[i]; if (!Array.isArray(g) || !g.some(c => NOTE_CARD.test(c))) continue;
    const out = []; let run = [];
    for (const c of g) { if (NOTE_CARD.test(c)) { if (run.length) out.push(run); run = []; out.push(c); } else run.push(c); }
    if (run.length) out.push(run);
    parts.splice(i, 1, ...out);
  }
  const fresh = paintList(list, parts, mergeZonePreview); list.dataset.view = section;
  if (textsWere) requestAnimationFrame(() => { if (list.dataset.view === section) swapRowTexts(list, textsWere); });
  const goneNow = listQuiet(() => { fitOpts(fresh); fitLines(list); return hideLocked(list); });
  growTrim(list);
  midFold.forEach((h, grp) => {
    const box = list.querySelector(`[data-kids-of="${grp}"]`), left = (foldingKids.get(grp)?.until ?? 0) - performance.now(); if (!box || left < 30) return;
    box.classList.remove("open");
    box.animate([{ height: h + "px", gridTemplateRows: "1fr" }, { height: "0px", gridTemplateRows: "1fr" }], { duration: left, easing: "cubic-bezier(.2,0,0,1)" });
  });
  list.querySelectorAll("[data-sw], [data-lch]").forEach(x => {
    const was = swWas.get(swKey(x)), now = [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone];
    if (!was || was[0] === now[0]) return;
    const put = v => { x.setAttribute("aria-checked", v[0]); if (v[1]) x.dataset.at = v[1]; else delete x.dataset.at; if (v[2]) x.dataset.tone = v[2]; else delete x.dataset.tone; };
    toggleGlide(x, was, now, put); // a switch or the two-way toggle: the thumb glides like every other choice
  });
  closingOld.forEach((old, grp) => {
    // the parent's sub-options pill keeps its count until the fold is over, then turns into the
    // lock pill: switching it at once drew the lock mid-fold. It fades in to its own resting opacity (the
    // lock pill is dimmed): fading to full and dropping to the dim value made it flash (Max, Nov 24)
    const fold = foldingKids.get(grp), nb = list.querySelector(`[data-row="${grp}"] .kidbtn`);
    // (a lock pill that stays one never leaves: swapped out and faded in from nothing it flashed, Max, Nov 28;
    // it eases between its two looks below, see kidWas)
    if (fold && fold.btn && nb && nb.outerHTML !== fold.btn && !(nb.matches(".kidoff") && /class="kidbtn kidoff"/.test(fold.btn))) {
      const fresh = nb.outerHTML; nb.outerHTML = fold.btn;
      setTimeout(() => { const cur = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (cur && !list.querySelector(`[data-kids-of="${grp}"]`)?.classList.contains("open")) { cur.outerHTML = fresh; const n = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (n) n.animate([{ opacity: 0 }, { opacity: getComputedStyle(n).opacity }], { duration: 160 }); } }, Math.max(0, fold.until - performance.now()) + 20);
    }
    const kin = list.querySelector(`[data-kids-of="${grp}"] > .kin`); if (!kin) return;
    // (taken clean: a card that stayed through this redraw may still wear an unlock that is playing)
    const now = kin.cloneNode(true); stripUnlock(now); const fresh = now.innerHTML; kin.innerHTML = old; stripUnlock(kin);
    kin.querySelectorAll(".row").forEach(r => r.classList.remove("sel", "attn", "nudge"));
    const left = Math.max(0, (foldingKids.get(grp)?.until ?? now0) - performance.now());
    setTimeout(() => { if (kin.isConnected && !kin.parentElement.classList.contains("open")) kin.innerHTML = fresh; }, left + 20);
  });
  list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => {
    const was = kidWas.get(x.dataset.kidpeek), now = x.getAttribute("aria-expanded"); if (!was || was[0] === now) return;
    // the icon turns through its own transition (old state for one style pass), the pill's strength eases with it
    x.setAttribute("aria-expanded", was[0]); void getComputedStyle(x.querySelector("svg") || x).transform; x.setAttribute("aria-expanded", now);
    x.animate([{ opacity: was[1] }, { opacity: getComputedStyle(x).opacity }], { duration: KID_TURN_MS, easing: "cubic-bezier(.2,0,0,1)" });
  });
  const keepOpen = [...list.querySelectorAll(".row > .txt > .sum")].filter(e => wasOpen.has(e.closest(".row").dataset.row));
  keepOpen.forEach(e => { e.style.transition = "none"; e.style.maxHeight = wasOpen.get(e.closest(".row").dataset.row) + "px"; });
  listQuiet(() => fitSums(fresh, new Set(keepOpen)));
  // the unfold carries on once the redraw and everything after it is done (two frames on), so it
  // doesn't start inside that busy stretch and skip its first frames
  if (keepOpen.length) { void list.offsetHeight; afterBusy(() => keepOpen.forEach(e => { e.style.transition = ""; e.style.maxHeight = ""; })); }
  // animate sub-option groups and rows from their previous state to the new one
  void list.offsetHeight;
  const sameSec = lastVis.sec === section;
  const nowVis = new Set();
  list.querySelectorAll(".kids .row").forEach(r => {
    const k = r.dataset.row, vis = !r.classList.contains("hide"), box = r.closest(".kids"), grp = box.dataset.kidsOf;
    if (vis) nowVis.add(k);
    if (!sameSec) return;
    const was = lastVis.keys.has(k);
    if (was && !vis) {
      // keep it on screen while it folds away, then hide it
      r.classList.remove("hide");
      if (wantOpen.has(grp) && lastOpen.has(grp) && oldKidRows.has(k)) { const t = document.createElement("div"); t.innerHTML = oldKidRows.get(k); const o = t.firstElementChild; o.classList.remove("sel", "attn", "nudge"); stripUnlock(o); r.replaceWith(o); r = o; }
      if (wantOpen.has(grp) && lastOpen.has(grp)) { const an = sizeAnim(r, false); const end = () => { r.classList.add("hide"); r.getAnimations().forEach(a => a.cancel()); }; if (an) an.onfinish = end; else end(); }
      else setTimeout(() => r.classList.add("hide"), 300);
    } else if (!was && vis && lastOpen.has(grp) && wantOpen.has(grp)) sizeAnim(r, true);
  });
  // (a card just drawn takes the open state into the markup it is kept by: the next draw writes it open from the
  // start, and the card is the same one, not drawn new)
  // Max, Dec 3 (card opens hitch): a screen drawn new (another screen, a card opened) had its open sub-options
  // unfold from nothing, 280 ms of the list changing height at every frame while the card grew out of the menu
  // (layout and a repaint of the whole list each frame; Watch page from 1900 to 3600 px). A new screen shows them
  // open at once; only a change on the same screen unfolds them.
  const drawnNow = new Set(fresh), still = [];
  list.querySelectorAll(".kids").forEach(e => {
    const k = e.dataset.kidsOf, on = wantOpen.has(k);
    if (!sameSec && on !== e.classList.contains("open")) { e.style.transition = "none"; still.push(e); }
    e.classList.toggle("open", on);
    const c = cardOf(e); if (c && drawnNow.has(c)) c.__src = c.__src.replace(`<div class="kids ${lastOpen.has(k) ? "open" : ""}" data-kids-of="${k}"`, `<div class="kids ${on ? "open" : ""}" data-kids-of="${k}"`);
  });
  if (still.length) { void list.offsetHeight; still.forEach(e => (e.style.transition = "")); } // (in place before the transition comes back)
  lastOpen = wantOpen; lastVis = { sec: section, keys: nowVis };
  // locked settings that came or went fold in and out like sub-options
  if (lastGone.sec === section) {
    list.querySelectorAll(".row[data-row]").forEach(r => {
      const k = r.dataset.row, box = r.closest(".gunit") || r;
      if (lastGone.keys.has(k) && !goneNow.has(k)) sizeAnim(box, true);
      else if (!lastGone.keys.has(k) && goneNow.has(k)) { box.classList.add("going"); foldAway(box, () => syncGroups(list)); }
    });
    syncGroups(list);
    syncHeads(list, headsWere);
  }
  lastGone = { sec: section, keys: goneNow };
  // rows that just became available on this screen get the unlock animation
  // read from the settings, not the drawn rows: a sub-option folding away keeps its unlocked look
  // while it folds, and read from the DOM it never counted as locked, so it unlocked only once
  const dis = new Set([...list.querySelectorAll(".row[data-row]")].map(r => r.dataset.row).filter(k => PREF[k] && !parentsOk(k)));
  if (lastDis.sec === section) unlockBatch(() => { carryUnlocks(list); lastDis.keys.forEach(k => { if (!dis.has(k)) { const r = list.querySelector(`[data-row="${k}"]`); if (r && !r.dataset.ulk && !r.classList.contains("hide")) unlockFx(r); } }); });
  else unlocking.clear();
  lastDis = { sec: section, keys: dis };
  lockedWas.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]:not(.dis)`); if (r) unlockMorph(r, w); });
  titlesWere.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]`); if (r && !r.classList.contains("hide")) titleReflow(r, w); });
  // the classes and styles these steps gave the cards just drawn (a sub-option box open, a locked card hidden, the
  // columns packed) are how those cards are drawn, not a change to them: counted, every card holding sub-options was
  // drawn new again at the next tap (Max, Dec 2: the list flashed when a Swipe gesture was changed). Content they
  // swapped (a closing fold showing its old rows) and anything still moving keeps the card from being kept.
  listNote(listSeen.takeRecords().filter(r => r.type !== "attributes" || !drawnNow.has(cardOf(r.target))));
}
// the unlocking card: height from the locked card's to its own, the old side column fading in place
function unlockMorph(r, w) {
  const h1 = r.offsetHeight;
  if (!h1) return;
  const ghost = w.side; ghost.classList.add("sidefade"); ghost.querySelectorAll("button").forEach(b => { b.disabled = true; b.tabIndex = -1; });
  ghost.style.cssText = `position:absolute;left:${w.x}px;top:${w.y}px;width:${w.w}px;margin:0;pointer-events:none;z-index:3`;
  r.appendChild(ghost);
  ghost.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "scale(.92)" }], { duration: ULK_MS * .45, easing: "ease-out", fill: "forwards" }).onfinish = () => ghost.remove();
  if (Math.abs(h1 - w.h) > 1) r.animate([{ height: w.h + "px", minHeight: "0px", overflow: "hidden" }, { height: h1 + "px", minHeight: "0px", overflow: "hidden" }], { duration: ULK_MS * .6, easing: "cubic-bezier(.4,0,.2,1)" });
}
// "Swipe zone preview" is one column on the right of the left, right and top zone rows, its title
// running vertically, since it previews all three
// A locked setting (its parent is off) isn't listed until the parent is on; one reached by search or
// "Take me there" stays while it is selected, with its lock and the way to unlock it.
let lastGone = { sec: null, keys: new Set() };
// selecting a locked setting (from search) unfolds it; selecting something else folds it away again
function syncLocked(k) {
  const list = $("list"); if (!list || searching) return;
  const before = shownHeads(list); let changed = false;
  list.querySelectorAll(".gunit").forEach(box => {
    const row = box.classList.contains("row") ? box : box.querySelector(":scope > .row"); if (!row) return;
    const want = row.dataset.row === k || !row.classList.contains("dis"), out = isOut(box);
    if (want && out) {
      box.getAnimations().forEach(a => a.cancel()); box.classList.remove("gone", "going"); lastGone.keys.delete(row.dataset.row); changed = true;
      syncGroups(list); fitOpts(box); listQuiet(() => fitLines(box)); sizeAnim(box, true);
    } else if (!want && !out) {
      lastGone.keys.add(row.dataset.row); changed = true;
      foldAway(box, () => syncGroups(list));
    }
  });
  if (changed) syncHeads(list, before);
}
// Option pills: as many columns as the longest label allows on this screen width, then the rows evened
// out (6 speeds a row, 5 qualities, all pitches on one line when they fit), worked out again whenever
// the list is drawn or the window changes size. Nothing is fixed per setting.
let optCtx = null;
// Every pill in a box gets the width of the one with the longest text. When an even row would stretch
// them far past that (a few long options, one per line), they keep that width instead of filling the line.
// What fitPills reads from the page, read for every box before any box is changed: reading after each
// write made the browser lay the whole list out again once per box (Max, Nov 22: performance).
function pillsMeasure(box, pills) {
  const W = box.clientWidth; if (!W || !pills.length) return null;
  const cs = getComputedStyle(pills[0]);
  return { W, fontSize: cs.fontSize, font: `${cs.fontWeight} ${cs.fontSize} ${cs.fontFamily}`, gap: parseFloat(getComputedStyle(box).columnGap) || 6 };
}
function fitPills(box, pills, textOf, chrome, tight = false, pre) {
  box.style.removeProperty("--lcenter");
  if (!pre) { box.classList.remove("tight"); box.style.removeProperty("--tight-fs"); pre = pillsMeasure(box, pills); }
  if (!pre) return;
  const { W, gap } = pre, cs = { fontSize: pre.fontSize };
  optCtx = optCtx || document.createElement("canvas").getContext("2d"); optCtx.font = pre.font;
  let need = Math.ceil(Math.max(...pills.map(o => optCtx.measureText(textOf(o)).width)) + chrome), colCap = Infinity;
  // A few long labels (Chinese (Simplified)) take two lines when that gains a column, so one long name
  // does not halve the grid (Max, Nov 20). Each label's best two-line width is its widest half.
  if (!tight || pills.length > 8 || pills.some(o => /\s/.test(textOf(o).trim()))) {
    const w = t => optCtx.measureText(t).width;
    const two = t => { const p = t.split(/\s+/); let b = w(t); for (let i = 1; i < p.length; i++) b = Math.min(b, Math.max(w(p.slice(0, i).join(" ")), w(p.slice(i).join(" ")))); return b; };
    const need2 = Math.ceil(Math.max(...pills.map(o => two(textOf(o)))) + chrome);
    const wraps = pills.filter(o => w(textOf(o)) + chrome > need2).length;
    // Labels of two words or more may take two lines whenever one more column saves a line of pills
    // (Max, Nov 23 PM: Player icon style, 2 columns of 5 lines became 3 of 4), every word kept whole.
    // (columns past the number of pills gain nothing: every pill already fitting on one line keeps its words on one
    // line; Max, Dec 1: "Google Translate" took two lines beside DeepL with half the card empty)
    const colsAt = nd => Math.min(pills.length, Math.max(1, Math.floor((W + gap) / (nd + gap)))), rowsAt = c => Math.ceil(pills.length / Math.min(pills.length, c));
    const c1 = colsAt(need), c2 = Math.min(colsAt(need2), c1 + 1);
    if (colsAt(need2) > c1 && wraps <= Math.max(1, Math.floor(pills.length / 4))) need = need2; // a few long labels: as many columns as fit
    else if (c2 > c1 && rowsAt(c2) < rowsAt(c1)) { need = need2; colCap = c2; } // many: one more column, one line less
  }
  const maxCols = Math.min(colCap, Math.max(1, Math.floor((W + gap) / (need + gap))));
  const n = pills.length, rows = Math.ceil(n / Math.min(n, maxCols)), cols = Math.ceil(n / rows);
  // fill the line only when that stretches the pills by at most a quarter; otherwise each keeps the
  // widest pill's width (three long options one per line stay that long, not the whole card wide)
  // One line beats equal widths: when equal pills would wrap but the pills at their own widths fit
  // on one line (Off · Volume · Brightness · Speed), they share the line in proportion to their text.
  if (maxCols < n) {
    const own = pills.map(o => Math.ceil(optCtx.measureText(textOf(o)).width + chrome)), sum = own.reduce((a, b) => a + b, 0) + gap * (n - 1);
    // (the room left over goes to the shorter pills, evenly: a long label keeps its own width instead of taking most
    // of it, Max, Nov 30: "Default (160)" in Volume steps was wide and its six numbers narrow)
    if (sum <= W) { box.style.gridTemplateColumns = own.map(w => `minmax(${w}px, 1fr)`).join(" "); box.style.justifyContent = ""; return; }
    // Short values that only just miss one line (Auto · 2160p · … · 240p) get a smaller text and the
    // least padding to stay on it, down to 10.5 px text; past that they wrap as usual.
    if (tight) {
      const fs = parseFloat(cs.fontSize), texts = pills.map(o => optCtx.measureText(textOf(o)).width), T = texts.reduce((a, b) => a + b, 0), TC = 8;
      const sc = Math.min(1, (W - TC * n - gap * (n - 1)) / T);
      if (fs * sc >= 10.5) {
        box.classList.add("tight"); box.style.setProperty("--tight-fs", (fs * sc).toFixed(2) + "px");
        box.style.gridTemplateColumns = texts.map(w => { const px = Math.ceil(w * sc + TC); return `minmax(${px}px, ${px}fr)`; }).join(" "); box.style.justifyContent = ""; return;
      }
    }
  }
  const even = (W - gap * (cols - 1)) / cols;
  const fill = cols > 1 && (even <= need * 1.25 || colCap === cols); // a column gained by wrapping: the pills share the line
  box.style.gridTemplateColumns = fill ? `repeat(${cols}, minmax(0, 1fr))` : `repeat(${cols}, ${Math.min(need, W)}px)`;
  box.style.justifyContent = fill ? "" : "center"; // pills that don't fill the line sit in its middle
  // A list's add field stays where it starts, at the box's left, however the entries above it are laid out
  // (Max, Nov 30, Custom filter: the field jumped to the middle when a third entry made one centred column).
  if (box.classList.contains("lst")) box.style.setProperty("--lcenter", fill ? "0px" : Math.max(0, (W - cols * Math.min(need, W) - gap * (cols - 1)) / 2).toFixed(1) + "px");
}
function fitOpts(root = $("list")) {
  const all = q => (Array.isArray(root) ? root : [root]).flatMap(r => [...r.querySelectorAll(q)]); // one box, or the cards just drawn
  const jobs = all(".ctl.optgrid").map(box => [box, [...box.querySelectorAll(".opt")], o => o.textContent, 2 * OPT_PAD + 2, true])
    // list chips (speeds, words): text, then the remove button; the add field takes its own line
    .concat(all(".ctl.lst").map(box => [box, [...box.querySelectorAll(".lchip")], o => o.firstChild ? o.firstChild.textContent : "", LCHIP_CHROME, false]));
  // all writes undone, then all reads, then all writes: one layout for the whole list instead of one per box
  jobs.forEach(([box]) => { box.classList.remove("tight"); box.style.removeProperty("--tight-fs"); });
  const pre = jobs.map(([box, pills]) => pillsMeasure(box, pills));
  jobs.forEach((j, i) => { if (pre[i]) fitPills(...j, pre[i]); });
}
// ---------- Glide: one motion for every picked thumb ----------
// Option grids, the three-way toggles in the menu, the two-way Hide/Show toggles and the tabs all move
// their colour from the old choice to the new one through glideRun(), so they always move alike and a
// new motion is one change here. The motion is drawn by temporary blobs in a .glayer laid over the box
// (under the labels): the control's own thumb or picked fill is hidden while they run (.gliding) and
// shows again, in place, when they finish. Each motion is sampled once into keyframes (transform, size,
// corner, opacity) and played by the compositor-friendly Web Animations engine: no per-frame script.
// A tap during a glide carries on from where the colour is (glideNow).
// The motions are the five iterations from Nov 23 (option-glide/iterations); the preview page can switch
// between them (inspector, "Glide style").
const GLIDE_STYLES = [["pour", "Smooth pour (D1, chosen)"], ["goo", "Goo drop"], ["spring", "Spring slide"], ["lens", "Liquid lens"], ["worm", "Worm"], ["grow", "Grow in place"]];
let glideStyle = (() => { try { const v = localStorage.getItem(LS + "-glide"); return GLIDE_STYLES.some(s => s[0] === v) ? v : "pour"; } catch { return "pour"; } })();
function setGlideStyle(v) { glideStyle = v; try { localStorage.setItem(LS + "-glide", v); } catch { /* storage unavailable */ } }
const GLIDE_REDUCED = matchMedia("(prefers-reduced-motion: reduce)");
// a damped spring from 0 to 1 after t ms: [position, speed] (k stiffness, z damping ratio)
function gSpring(t, k, z) {
  const w0 = Math.sqrt(k), s = t / 1000; if (s <= 0) return [0, 0];
  if (z < 1) { const wd = w0 * Math.sqrt(1 - z * z), e = Math.exp(-z * w0 * s), c = Math.cos(wd * s), sn = Math.sin(wd * s); return [1 - e * (c + (z * w0 / wd) * sn), e * (w0 * w0 / wd) * sn / w0]; }
  const e = Math.exp(-w0 * s); return [1 - e * (1 + w0 * s), w0 * s * e];
}
const gLerp = (a, b, p) => a + (b - a) * p;
// each motion: the blobs at d ms from the old place f to the new place t ({x, y, w, h} in the box)
const GLIDE_MOTION = {
  // D1 "Smooth pour" (Max chose it, Nov 23): the drop travels on a critically damped spring; the old
  // fill drains into a drop as it leaves and the drop melts into the new fill as it lands, so the colour
  // is always somewhere. Its goo neck is a little wider than goo's (stdDeviation 7, alpha 18 -7).
  // iOS-like landing (Max, Nov 24): the new fill grows on its own spring from the moment the drop is 40% of the
  // way (113 ms); since Dec 1 it stops at its size instead of swelling 6% past it (it spilled over the pill's border).
  pour: { goo: [7, 18, -7], end: 800, draw: (f, t, d) => {
    const sm = x => { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); };
    const [p, v0] = gSpring(d, 150, 1), v = v0 * 1.6, oldK = 1 - sm(p / .55), newK = d < 113 ? 0 : Math.min(1, gSpring(d - 113, 180, .66)[0]);
    const fx = f.x + f.w / 2, fy = f.y + f.h / 2, tx = t.x + t.w / 2, ty = t.y + t.h / 2, hor = Math.abs(tx - fx) >= Math.abs(ty - fy);
    const bell = Math.pow(Math.max(0, 1 - Math.abs(2 * p - 1)), .35), s0 = Math.min(f.h, t.h) * .95 * bell, sp = Math.min(1, Math.abs(v) * .6);
    // the landing stays inside the pill it lands in (Max, Dec 1, Translation provider: the bubble swelled past the
    // pill's border at the end of the glide, which broke the motion): the new fill grows to its size without
    // overshooting, and the drop is never wider or taller than the pill it reaches
    const dw = Math.min(s0 * (hor ? 1 + sp * .8 : 1 - sp * .2), p > .5 ? t.w : Infinity), dh = Math.min(s0 * (hor ? 1 - sp * .2 : 1 + sp * .8), p > .5 ? t.h : Infinity), on = p > .005 && p < .995 ? 1 : 0;
    return [{ x: t.x + t.w * (1 - newK) / 2, y: t.y + t.h * (1 - newK) / 2, w: t.w * newK, h: t.h * newK },
      { x: gLerp(fx, tx, p) - dw * on / 2, y: gLerp(fy, ty, p) - dh * on / 2, w: dw * on, h: dh * on },
      { x: f.x + f.w * (1 - oldK) / 2, y: f.y + f.h * (1 - oldK) / 2, w: f.w * oldK, h: f.h * oldK }]; } },
  spring: { end: 520, draw: (f, t, d) => { const [p] = gSpring(d, 560, .78); return [{ x: gLerp(f.x, t.x, p), y: gLerp(f.y, t.y, p), w: gLerp(f.w, t.w, p), h: gLerp(f.h, t.h, p) }]; } },
  lens: { end: 600, draw: (f, t, d) => {
    const [p, v] = gSpring(d, 480, .74), lift = Math.max(0, Math.min(1, Math.abs(v) * 1.2)), dist = Math.hypot(t.x - f.x, t.y - f.y), hor = Math.abs(t.x - f.x) >= Math.abs(t.y - f.y) || !dist;
    const st = 1 + Math.min(.35, lift * .35 * Math.min(1, dist / 60)), sq = 1 - (st - 1) * .45, up = 1 + lift * .1;
    const w = gLerp(f.w, t.w, p) * (hor ? st : sq) * up, h = gLerp(f.h, t.h, p) * (hor ? sq : st) * up, cx = gLerp(f.x + f.w / 2, t.x + t.w / 2, p), cy = gLerp(f.y + f.h / 2, t.y + t.h / 2, p);
    return [{ x: cx - w / 2, y: cy - h / 2, w, h, o: 1 - lift * .25 }]; } },
  worm: { end: 560, draw: (f, t, d) => {
    const fast = gSpring(d, 760, .8)[0], slow = gSpring(Math.max(0, d - 20), 400, .84)[0], right = t.x + t.w / 2 >= f.x + f.w / 2, down = t.y + t.h / 2 >= f.y + f.h / 2;
    const l = gLerp(f.x, t.x, right ? slow : fast), r = gLerp(f.x + f.w, t.x + t.w, right ? fast : slow), tp = gLerp(f.y, t.y, down ? slow : fast), bt = gLerp(f.y + f.h, t.y + t.h, down ? fast : slow);
    return [{ x: l, y: tp, w: r - l, h: bt - tp }]; } },
  // metaball liquid: the old fill shrinks, a drop pulls away from it, travels stretched by its speed and
  // melts into the new fill as it swells (the blobs are joined by the goo filter on the layer)
  goo: { goo: [5, 20, -8], end: 620, draw: (f, t, d) => {
    const [p, v] = gSpring(d, 400, .82), old = Math.max(0, 1 - Math.pow(Math.min(1, d / 270), 1.3)), nw = gSpring(Math.max(0, d - 70), 520, .72)[0];
    const fx = f.x + f.w / 2, fy = f.y + f.h / 2, tx = t.x + t.w / 2, ty = t.y + t.h / 2, hor = Math.abs(tx - fx) >= Math.abs(ty - fy);
    const s0 = Math.min(f.h, t.h) * .9, sp = Math.min(1, Math.abs(v) * .6), dw = s0 * (hor ? 1 + sp * 1.4 : 1 - sp * .25), dh = s0 * (hor ? 1 - sp * .25 : 1 + sp * 1.4), on = p < .97 ? 1 : 0;
    return [{ x: t.x + t.w * (1 - nw) / 2, y: t.y + t.h * (1 - nw) / 2, w: t.w * nw, h: t.h * nw },
      { x: gLerp(fx, tx, p) - dw * on / 2, y: gLerp(fy, ty, p) - dh * on / 2, w: dw * on, h: dh * on },
      { x: f.x + f.w * (1 - old) / 2, y: f.y + f.h * (1 - old) / 2, w: f.w * old, h: f.h * old }]; } },
  // Material 3 Expressive: nothing crosses the other choices; the old fill melts, the new springs out
  grow: { end: 520, draw: (f, t, d) => {
    const out = Math.max(0, 1 - d / 160), g = gSpring(d, 620, .62)[0], w = t.w * g, h = t.h * (.4 + .6 * g);
    return [{ x: t.x + (t.w - w) / 2, y: t.y + (t.h - h) / 2, w, h, r: gLerp(t.h * .2, t.h / 2, Math.min(1, d / 260)) },
      { x: f.x + f.w * (1 - out) * .15, y: f.y + f.h * (1 - out) * .15, w: f.w * (1 - (1 - out) * .3), h: f.h * (1 - (1 - out) * .3), o: out }]; } },
};
// the goo filter of a motion ([blur, alpha gain, alpha offset]), made once per motion
// Nov 24 round 3 (Max: a toggle's travelling pill lost the reflective glass edge, which came back only
// when the glide ended): the goo filter turns every box-shadow into nothing, so the filter now draws the
// landing part's own rim itself (its inset shadows: a ring of n px, a highlight shifted by x/y px) around
// the merged shape, wherever it is. The colour then looks like the part it lands on all the way.
function rimParts(sh) {
  if (!sh || sh === "none") return [];
  return sh.split(/,(?![^(]*\))/).map(x => x.trim()).filter(x => /\binset\b/.test(x)).map(x => {
    const c = (/rgba?\([^)]*\)/.exec(x) || [""])[0], n = x.replace(c, "").replace("inset", "").trim().split(/\s+/).map(parseFloat);
    const m = /rgba?\(([^,]+),([^,]+),([^,)]+)(?:,([^)]+))?\)/.exec(c.replace(/\s/g, ""));
    return m && { rgb: [+m[1] / 255, +m[2] / 255, +m[3] / 255], a: m[4] === undefined ? 1 : +m[4], x: n[0] || 0, y: n[1] || 0, b: n[2] || 0, s: n[3] || 0 };
  }).filter(q => q && !q.b && q.a > 0 && (q.s > 0 || q.x || q.y));
}
function gooFilter([sd, a, b], rim) {
  const parts = rimParts(rim), tag = parts.length ? "_r" + [...JSON.stringify(parts)].reduce((h, ch) => (h * 31 + ch.charCodeAt(0)) >>> 0, 7).toString(36) : "";
  const id = `gGoo${sd}_${a}_${-b}${tag}`;
  if (!document.getElementById(id)) {
    const fx = parts.map((q, i) => (q.s > 0 ? `<feMorphology in="g" operator="erode" radius="${q.s}" result="e${i}"/>` : "")
      + (q.x || q.y ? `<feOffset in="${q.s > 0 ? "e" + i : "g"}" dx="${q.x}" dy="${q.y}" result="e${i}"/>` : "")
      + `<feComposite in="g" in2="e${i}" operator="out" result="b${i}"/><feColorMatrix in="b${i}" type="matrix" values="0 0 0 0 ${q.rgb[0]}  0 0 0 0 ${q.rgb[1]}  0 0 0 0 ${q.rgb[2]}  0 0 0 ${q.a} 0" result="w${i}"/>`).join("");
    const merge = parts.length ? `<feMerge><feMergeNode in="c"/>${parts.map((q, i) => `<feMergeNode in="w${i}"/>`).join("")}</feMerge>` : "";
    document.body.insertAdjacentHTML("beforeend", `<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="${id}" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur in="SourceGraphic" stdDeviation="${sd}"/><feColorMatrix mode="matrix" values="1 0 0 0 0  0 1 0 0 0  0 0 1 0 0  0 0 0 ${a} ${b}" result="g"/><feComposite in="SourceGraphic" in2="g" operator="atop" result="c"/>${fx}${merge}</filter></svg>`);
  }
  return id;
}
// a part's place in a box, in the box's own coordinates (padding box, scrolled content included)
function gRect(el, box) { const b = box.getBoundingClientRect(), r = el.getBoundingClientRect(); return { x: r.left - b.left - box.clientLeft + box.scrollLeft, y: r.top - b.top - box.clientTop + box.scrollTop, w: r.width, h: r.height }; }
// where a running glide's colour is now (the largest blob), or null
function glideNow(box) {
  const g = box._glide; if (!g || !g.layer.isConnected) return null;
  let best = null; g.layer.querySelectorAll("i").forEach(e => { const r = gRect(e, box); if (r.w > 1 && r.h > 1 && (!best || r.w * r.h > best.w * best.h)) best = r; });
  return best;
}
const GLIDE_HANDOFF = 140;
// Nov 28 (Max: "the last frames the round colour transitions to the static squircle positions. this happens
// abruptly, almost feels like a frame drop or hitch"): the goo filter draws the landed colour rounder and a
// little larger than the part's own fill, and that difference went in one short fade after the colour had
// stopped. Now the colour lands while it settles: over the glide's last GLIDE_LAND ms an unfiltered copy of
// the part's own fill (its exact place, corners, colour and rim) comes in under the moving colour, which
// then fades away, so the round merged shape melts into the part's own shape and the part takes over unseen.
const GLIDE_LAND = 240;
// The layer is its own element type, never a span or a b: a toggle's labels are spans styled by their place
// (".lt7[data-at=l] > span:first-of-type"), and a span layer put first made the new label wait for the end.
const GLIDE_TAG = "glide-layer";
// what a part's fill carries besides its colour, for the landing copy: a background image (a Morphe switch
// knob's check or cross) and a border (a Glass option pill's green edge)
function fillPaint(cs) {
  const o = {};
  if (cs.backgroundImage && cs.backgroundImage !== "none") Object.assign(o, { backgroundImage: cs.backgroundImage, backgroundSize: cs.backgroundSize, backgroundPosition: cs.backgroundPosition, backgroundRepeat: cs.backgroundRepeat });
  if (parseFloat(cs.borderTopWidth) > 0 && cs.borderTopStyle !== "none") Object.assign(o, { boxSizing: "border-box", borderWidth: cs.borderWidth, borderStyle: cs.borderStyle, borderColor: cs.borderColor });
  return Object.keys(o).length ? o : null;
}
// the same for an element, read without its transitions (a value caught mid-change would land wrong)
function settledPaint(el) { const keep = el.style.transition; el.style.transition = "none"; const p = fillPaint(getComputedStyle(el)); void el.offsetWidth; el.style.transition = keep; return p; }
// Something that redraws the list from outside a press (the app's answers that come in after a change: Morphe's
// availability, a value it kept) waits until the controls' motions have landed: drawn over them it cut the glide and
// the glass lens off half way (Max, Dec 2: Custom playback speed menu and App refresh rate had neither on the phone,
// Speed change notifications, which unlocks nothing, had both). At most GLIDE_WAIT_MAX ms.
const GLIDE_WAIT_MAX = 1200;
const glidesBusy = () => !!document.querySelector("#list .gliding, #list .glanding, #dlgBox .gliding, #list glide-layer, #list .glayer, #list .lqhold, #dlgBox .lqhold")
  || [...document.querySelectorAll("#list .sw")].some(x => x._swAnim && x._swAnim.playState === "running");
function afterGlides(fn, t0 = performance.now()) {
  if (!glidesBusy() || performance.now() - t0 > GLIDE_WAIT_MAX) { fn(); return; }
  setTimeout(() => afterGlides(fn, t0), 80);
}
function glideStop(box) { if (box._handoff) { box._handoff.remove(); box._handoff = null; } const g = box._glide; if (g) { box._glide = null; inkClear(box); g.anims.forEach(a => a.cancel()); g.layer.remove(); if (g.settle) g.settle.remove(); box.classList.remove("gliding", "glanding"); if (g.to) g.to.classList.remove("glto"); (g.path || []).forEach(c => c.classList.remove("gpath")); } }
// o: bg (the new colour), fromBg (the old one, if it differs), rim (the part's box-shadow), paint (fillPaint:
// its background image), radius (the thumb's corner), z (layer stacking), to (the element landed on, when it
// has a look of its own while the colour moves), done (called once the colour has landed or the glide was
// replaced)
// Every glide takes the chosen element's final colour, never a value caught mid-transition (Max, Nov 24:
// "there's a delay before it turns white"). settled(els, fn) runs a state change with the elements'
// transitions off for that frame; settledBg(el) reads an element's settled background.
// Only colours are held: a pressed part still eases back from its press (transform), it used to snap.
function settled(els, fn) {
  const list = [...els]; list.forEach(e => { e.style.transitionProperty = "transform"; });
  fn(); list.forEach(e => void e.offsetWidth);
  requestAnimationFrame(() => list.forEach(e => { e.style.transitionProperty = ""; }));
}
function settledBg(el) {
  const keep = el.style.transition; el.style.transition = "none";
  const bg = getComputedStyle(el).backgroundColor; void el.offsetWidth; el.style.transition = keep; return bg;
}
// the part's settled rim (its box-shadow), drawn around the moving colour by the goo filter
function settledRim(el) {
  const keep = el.style.transition; el.style.transition = "none";
  const sh = getComputedStyle(el).boxShadow; void el.offsetWidth; el.style.transition = keep; return sh;
}
// A tab's label is dark exactly where the white fill is under it (Max, Nov 30, and the phone recordings: quick
// taps left labels white on the white fill for 100 to 300 ms; then, with colours set every frame from the
// page's own script, still light on the fill in 35 of 48 pairs, as the page is busy drawing the new tab's
// screen while the fill moves by itself). The colours now run on the fill's own clock, where the fill does:
// every label gets a dark copy on top, whose strength follows the share of the label the fill covers, frame
// by frame, as an animation of the same length (worked out in advance from the fill's frames); the labels
// themselves stay light meanwhile. Nothing waits for the page.
const INK_STRIP = 6;
function inkPrep(box, frames, f) {
  const tabs = [...box.querySelectorAll(":scope > .tab7")], cur = tabs.find(b => b.getAttribute("aria-selected") === "true");
  if (!cur) return null;
  // the colour off the fill: an unpicked tab's, one the fill does not start on (not mid-change)
  const plain = tabs.find(b => b !== cur && (() => { const r = gRect(b, box); return r.x + r.w < f.x || r.x > f.x + f.w; })());
  const off = plain && getComputedStyle(plain.querySelector(".tx")).color;
  if (!off) return null;
  const last = frames.length - 1;
  const cover = (fr, r) => r.w > 0 ? Math.min(1, fr.reduce((k, q) => q.w > 1 && q.h > 1 ? k + Math.max(0, Math.min(q.x + q.w, r.x + r.w) - Math.max(q.x, r.x)) / r.w * Math.max(0, Math.min(1, q.o ?? 1)) : k, 0)) : 0;
  // in narrow strips (INK_STRIP px), each cut out of a whole copy and faded by its own share: the fill's edge
  // crosses a label strip by strip, so the letters under it are dark and the ones beside it light (one copy
  // per label faded by the share of the whole label left a quarter of a label light under the fill's edge)
  // all the places are read first and every copy is written after (reads between writes made the browser lay the
  // row out again for each strip: about 100 style and layout passes on every tab tap on the phone, Max, Dec 2: "card
  // opening ... continue optimizing"), and only the labels the fill passes over get strips (the others stay light)
  const B = box.getBoundingClientRect(), at = el => { const r = el.getBoundingClientRect(); return { x: r.left - B.left - box.clientLeft + box.scrollLeft, w: r.width }; };
  const plan = [];
  for (const b of tabs) {
    const tx = b.querySelector(".ol > .tx"); if (!tx) continue;
    const r = at(tx), W = tx.offsetWidth, n = Math.max(1, Math.ceil(W / INK_STRIP)), strips = [];
    if (frames.some(fr => cover(fr, r) > 0)) for (let i = 0; i < n; i++) {
      const a = W * i / n, z = W * (i + 1) / n, rs = { x: r.x + a * (r.w / (W || 1)), w: (z - a) * (r.w / (W || 1)) };
      strips.push({ a, z, kf: frames.map((fr, j) => ({ opacity: +cover(fr, rs).toFixed(3), offset: j / last })) });
    }
    plan.push({ tx, W, left: tx.offsetLeft, top: tx.offsetTop, strips });
  }
  const items = [];
  for (const { tx, W, left, top, strips } of plan) {
    tx.style.transition = "none"; tx.style.color = off;
    for (const { a, z, kf } of strips) {
      const c = tx.cloneNode(true); c.classList.add("inkc"); c.removeAttribute("id"); c.setAttribute("aria-hidden", "true");
      // (the strips overlap by half a pixel, so no hairline shows between two dark ones; each copy keeps the
      // label's own width on one line: given the label's width rounded to whole pixels, a two-word label a
      // fraction of a pixel wider wrapped to two lines inside its pill for the whole glide, Max Nov 30)
      c.style.cssText = `position:absolute;left:${left}px;top:${top}px;width:max-content;white-space:nowrap;margin:0;color:var(--tab-ink);opacity:${kf[0].opacity};transition:none;pointer-events:none;clip-path:inset(-4px ${Math.max(0, W - z - .5).toFixed(2)}px -4px ${Math.max(0, a - .5).toFixed(2)}px)`;
      tx.parentNode.appendChild(c); items.push({ c, kf });
    }
  }
  return items;
}
// the dark copies run (also the lens copy's, the words seen while the glass lens bends them)
function inkRun(box, items, copy, dur) {
  const anims = [], cs = copy ? [...copy.querySelectorAll(".inkc")] : [];
  items.forEach((it, i) => {
    anims.push(it.c.animate(it.kf, { duration: dur, easing: "linear", fill: "forwards" }));
    if (cs[i]) anims.push(cs[i].animate(it.kf, { duration: dur, easing: "linear", fill: "forwards" }));
  });
  return anims;
}
function inkClear(box) {
  if (!box.matches(".tabs7")) return;
  box.querySelectorAll(":scope > .tab7 .inkc").forEach(c => c.remove());
  const txs = [...box.querySelectorAll(":scope > .tab7 > .ol > .tx")]; if (!txs.some(tx => tx.style.color || tx.style.transition)) return;
  // back to their own colours in this frame (a label easing from light to dark after the fill landed popped)
  txs.forEach(tx => { tx.style.transition = "none"; tx.style.color = ""; }); txs.forEach(tx => void getComputedStyle(tx).color);
  requestAnimationFrame(() => txs.forEach(tx => { if (!box.querySelector(".inkc")) tx.style.transition = ""; }));
}
// Glass: the picked control's shading goes with its colour (Max, Dec 2: the tabs' shading in light mode appeared at
// once): it grows under the new pick and fades from the old one over the glide's visible time, from the shading an
// unpicked one of its row wears. (A pick changes with transitions off, settled(), so this is its only motion.)
const GLIDE_SHADE_MS = 460;
function glideShade(to, from) {
  if (!to || !to.isConnected || !to.closest(".theme-glass") || GLIDE_REDUCED.matches) return;
  const plain = e => e.getAttribute("aria-selected") !== "true" && e.getAttribute("aria-pressed") !== "true" && e.getAttribute("aria-checked") !== "true";
  const ref = [...to.parentElement.children].find(e => e !== to && e !== from && e.tagName === to.tagName && plain(e) && e.offsetWidth);
  const end = getComputedStyle(to).boxShadow, rest = ref ? getComputedStyle(ref).boxShadow : "none";
  if (end === rest) return;
  const T = { duration: GLIDE_SHADE_MS, easing: "cubic-bezier(.2, 0, 0, 1)" };
  to.animate([{ boxShadow: rest }, { boxShadow: end }], T);
  if (from && from !== to && from.isConnected) from.animate([{ boxShadow: end }, { boxShadow: rest }], T);
}
// glideWords: how many frames (60 a second) the picked part's words take to turn from the unpicked colour to their own
const GLIDE_WORDS_FRAMES = 8;
function glideWords(to, from, a, z, ms) {
  if (!to.isConnected || !to.parentElement) return null;
  const plain = e => e.getAttribute("aria-selected") !== "true" && e.getAttribute("aria-pressed") !== "true" && e.getAttribute("aria-checked") !== "true";
  const ref = [...to.parentElement.children].find(e => e !== to && e !== from && e.tagName === to.tagName && plain(e) && e.offsetWidth);
  if (!ref) return null;
  const rest = getComputedStyle(ref).color, end = getComputedStyle(to).color;
  if (rest === end) return null;
  return to.animate([{ color: rest }, { color: rest, offset: a }, { color: end, offset: Math.max(a, z) }, { color: end }], { duration: ms, easing: "linear" });
}
function glideRun(box, f, t, o) {
  const prev = box._glide; glideStop(box); if (prev && prev.done) prev.done(true);
  if (o.to) glideShade(o.to, o.from);
  // the Glass design's controls move by the liquid glass instead (liquid.js: HushFeed's press, Max, Dec 2)
  if (liquidGlide(box, f, t, o)) return;
  if (GLIDE_REDUCED.matches || Math.hypot(t.x - f.x, t.y - f.y) < 1 && Math.abs(t.w - f.w) < 1) { if (o.done) o.done(false); return; }
  const M = GLIDE_MOTION[glideStyle] || GLIDE_MOTION.pour, goo = M.goo && gooFilter(M.goo, o.rim);
  const STEP = 1000 / 60, frames = [];
  for (let d = 0; d < M.end; d += STEP) frames.push(M.draw(f, t, d));
  frames.push([{ x: t.x, y: t.y, w: t.w, h: t.h }]);
  // a motion's last frames that no longer move (under half a pixel from the end) are dropped: the control's
  // own fill takes over as soon as the colour has landed, not a quarter second later
  // (a blob melting inside the landed fill can't be seen either)
  const near = (b, e) => Math.abs(Math.max(0, b.w) - Math.max(0, e.w)) < .5 && Math.abs(Math.max(0, b.h) - Math.max(0, e.h)) < .5 && (b.w < .5 || b.h < .5 || Math.abs(b.x - e.x) < .5 && Math.abs(b.y - e.y) < .5) && (b.o ?? 1) > .98;
  const inside = b => b.w < .5 || b.h < .5 || b.x >= t.x - .5 && b.y >= t.y - .5 && b.x + b.w <= t.x + t.w + .5 && b.y + b.h <= t.y + t.h + .5;
  const still = fr => { const landed = fr.some(b => near(b, t)); return fr.every((b, i) => near(b, frames[frames.length - 1][i] || { x: 0, y: 0, w: 0, h: 0 }) || landed && inside(b)); };
  while (frames.length > 3 && still(frames[frames.length - 2])) frames.splice(frames.length - 2, 1);
  // a colour that grows into its place without swelling past it covers it only on its last frames: the landing
  // (below) still gets its 150 ms, the colour standing in place meanwhile, so the part's rim fades in under it
  // instead of popping in after it (Max, Dec 1, Translation provider)
  const covers = fr => fr.some(b => (b.o ?? 1) > .98 && b.x <= t.x + 2 && b.y <= t.y + 2 && b.x + b.w >= t.x + t.w - 2 && b.y + b.h >= t.y + t.h - 2); // (the goo draws a colour about 2 px past its blob)
  if (goo) { let L = frames.length - 1; while (L > 0 && covers(frames[L - 1])) L--; for (let k = frames.length - 1 - L; k < 9; k++) frames.push(frames[frames.length - 1]); }
  // the goo filter turns a see-through colour (a glass switch's off thumb) to nothing: the blobs are
  // drawn opaque and the layer carries the colour's own see-through instead
  const split = c => { const m = /^rgba?\(([^,]+),([^,]+),([^,)]+)(?:,\s*([\d.]+))?\)$/.exec(String(c || "").replace(/\s/g, "")); return m ? [`rgb(${m[1]},${m[2]},${m[3]})`, m[4] === undefined ? 1 : +m[4]] : [c, 1]; };
  const [bgO, aTo] = split(o.bg), [fromO, aFrom] = o.fromBg ? split(o.fromBg) : [null, aTo];
  const bgRest = o.bg; // the part's own colour, see-through included (the landing copy wears it)
  if (goo && (aTo < 1 || aFrom < 1)) o = { ...o, bg: bgO, fromBg: fromO, alpha: [aFrom, aTo] };
  const layer = document.createElement(GLIDE_TAG); layer.className = goo ? "glayer goo" : "glayer"; layer.setAttribute("aria-hidden", "true");
  layer.style.cssText = `z-index:${o.z ?? 0};width:${box.scrollWidth}px;height:${box.scrollHeight}px${goo ? `;filter:url(#${goo})` : ""}`;
  // Only transform and opacity move, so the compositor plays the glide by itself: a phone draws the new
  // screen on the main thread while a tab's glide runs, and a glide that animated sizes and corners froze
  // there and skipped half its way (Max, Nov 24: "changed but not fixed"). Each blob is drawn once at its
  // resting size (or its largest, if it melts away) and scaled from there; a colour change is a second
  // blob in the old colour fading out on top.
  const n = Math.max(...frames.map(fr => fr.length)), R = o.radius ?? 999, last = frames.length - 1, mid = Math.round(last * .4);
  const anims = [], twin = o.fromBg && o.fromBg !== o.bg;
  for (let i = 0; i < n; i++) {
    const at = fr => fr[i] || { x: t.x + t.w / 2, y: t.y + t.h / 2, w: 0, h: 0 };
    const rest = at(frames[last]); let W = Math.max(0, rest.w), H = Math.max(0, rest.h), rr = rest.r;
    if (W < 1 || H < 1) frames.forEach(fr => { const b = at(fr); if (b.w * b.h > W * H) { W = b.w; H = b.h; rr = b.r; } });
    if (W < 1 || H < 1) continue;
    const css = `width:${W}px;height:${H}px;border-radius:${Math.max(0, Math.min(rr ?? R, W / 2, H / 2))}px`;
    const kf = frames.map(fr => { const b = at(fr), w = Math.max(0, b.w), h = Math.max(0, b.h); return { transform: `translate(${b.x}px,${b.y}px) scale(${w / W},${h / H})`, opacity: b.o ?? 1 }; });
    const e = document.createElement("i"); e.style.cssText = css; e.style.backgroundColor = o.bg; layer.appendChild(e);
    anims.push(e.animate(kf, { duration: last * STEP, easing: "linear", fill: "forwards" }));
    if (twin) {
      const e2 = document.createElement("i"); e2.style.cssText = css; e2.style.backgroundColor = o.fromBg; layer.appendChild(e2);
      anims.push(e2.animate(kf.map((k, j) => ({ ...k, opacity: k.opacity * Math.max(0, 1 - j / mid) })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    }
  }
  if (!anims.length) { if (o.done) o.done(false); return; }
  // (the Glass design's motion lens that bent the words of a moving colour is replaced by the liquid glass, liquid.js)
  const ink = box.matches(".tabs7") ? inkPrep(box, frames, f) : null;
  // the landing (GLIDE_LAND): it starts once the colour covers its resting place for good, and no earlier
  // than GLIDE_LAND ms before the end. Its first third brings the copy in under the still opaque colour (only
  // an outer shadow of the part shows), the rest fades the moving colour out. A see-through colour keeps the
  // same strength where the two overlap: the copy's share s makes (1 - a s)(1 - a g) = 1 - a at every frame.
  let land = -1, settle = null;
  if (goo) {
    let L = last; while (L > 0 && covers(frames[L - 1])) L--;
    L = Math.max(L, last - Math.round(GLIDE_LAND / STEP));
    if (last - L >= 6) land = L;
  }
  const alphaAt = j => !o.alpha ? 1 : j < last * .4 ? gLerp(o.alpha[0], o.alpha[1], j / (last * .4)) : o.alpha[1];
  if (land >= 0) {
    const P = land + (last - land) / 3, sm = x => { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); };
    const g = j => 1 - sm((j - P) / (last - P));
    const s = j => aTo < 1 ? (g(j) >= 1 ? 0 : (1 - (1 - aTo) / (1 - aTo * g(j))) / aTo) : sm((j - land) / (P - land));
    settle = document.createElement(GLIDE_TAG); settle.className = "glayer"; settle.setAttribute("aria-hidden", "true");
    settle.style.cssText = `z-index:${o.z ?? 0};width:${box.scrollWidth}px;height:${box.scrollHeight}px`;
    const e = document.createElement("i");
    e.style.cssText = `width:${t.w}px;height:${t.h}px;border-radius:${Math.max(0, Math.min(R, t.w / 2, t.h / 2))}px;left:${t.x}px;top:${t.y}px;transform:none;will-change:auto;contain:none`;
    e.style.backgroundColor = bgRest; e.style.boxShadow = o.rim || "none"; if (o.paint) Object.assign(e.style, o.paint); settle.appendChild(e);
    const js = frames.map((fr, j) => j);
    anims.push(layer.animate(js.map(j => ({ opacity: alphaAt(j) * g(j), offset: j / last })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    anims.push(e.animate(js.map(j => ({ opacity: Math.max(0, Math.min(1, s(j))), offset: j / last })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    // the part it lands on (o.to: a pill or tab drawn unpicked while the colour moves) loses that look as the
    // colour fades in over it (.glanding, motion.css), on the glide's own clock
    if (o.to) {
      o.to.classList.add("glto");
      const cue = new Animation(new KeyframeEffect(null, null, P * STEP), document.timeline); anims.push(cue); cue.play();
      cue.onfinish = () => { if (box._glide && box._glide.anims === anims) { box.style.setProperty("--land", Math.round((last - P) * STEP) + "ms"); box.classList.add("glanding"); } };
    }
  } else if (o.alpha) anims.push(layer.animate([{ opacity: o.alpha[0] }, { opacity: o.alpha[1], offset: .4 }, { opacity: o.alpha[1] }], { duration: last * STEP, fill: "forwards" }));
  // The goo filter draws the colour a little larger and rounder than its blobs, and it merged with the landed fill
  // past the border of the pill it lands in (Max, Dec 1, Translation provider: "the bubble expands and it surrounds
  // over the borders of the static pill"). The layer is clipped to the pill as the colour arrives: each frame's clip
  // reaches past the pill as far as the blobs still do (twice that, so nothing still on its way is cut), and is the
  // pill's own shape once every blob is inside it. (Only transform, opacity and clip-path move: all three run on
  // the compositor.)
  if (goo) {
    const W = box.scrollWidth, H = box.scrollHeight, rr = Math.max(0, Math.min(R, t.w / 2, t.h / 2)), cut = [];
    const reach = fr => { let l = 0, r = 0, u = 0, d = 0; fr.forEach(q => { if (q.w < .5 || q.h < .5 || (q.o ?? 1) < .02) return; l = Math.max(l, t.x - q.x); r = Math.max(r, q.x + q.w - t.x - t.w); u = Math.max(u, t.y - q.y); d = Math.max(d, q.y + q.h - t.y - t.h); }); return [l, r, u, d].map(v => v > 0 ? v + Math.min(v, 8) : 0); };
    frames.forEach((fr, j) => { const [l, r, u, d] = reach(fr), m = Math.max(l, r, u, d); cut.push({ offset: j / last, clipPath: `inset(${(t.y - u).toFixed(1)}px ${(W - t.x - t.w - r).toFixed(1)}px ${(H - t.y - t.h - d).toFixed(1)}px ${(t.x - l).toFixed(1)}px round ${(rr + m).toFixed(1)}px)` }); });
    anims.push(layer.animate(cut, { duration: last * STEP, easing: "linear", fill: "forwards" }));
  }
  // the parts the colour passes over lose their glass lens while it moves (a lens bends the fill into
  // streaks and lifts the part above it); the others keep theirs, so nothing else flickers when it ends
  const x0 = Math.min(f.x, t.x) - 4, x1 = Math.max(f.x + f.w, t.x + t.w) + 4, y0 = Math.min(f.y, t.y) - 4, y1 = Math.max(f.y + f.h, t.y + t.h) + 4;
  const path = [...box.children].filter(c => { if (c.classList.contains("glayer")) return false; const r = gRect(c, box); return r.x < x1 && r.x + r.w > x0 && r.y < y1 && r.y + r.h > y0; });
  path.forEach(c => c.classList.add("gpath"));
  box.prepend(layer); if (settle) box.prepend(settle); // the copy under the moving colour
  box.classList.add("gliding");
  // the words of the part it lands on keep an unpicked part's colour until the colour covers them for good, then
  // turn to their picked colour as it lands (Max, Dec 2, Dark theme background: the picked pill's words turned green
  // at the tap, while the colour was still on its way); tabs have their own strip-by-strip ink (inkPrep)
  if (o.to && !ink) { let L = last; while (L > 0 && covers(frames[L - 1])) L--; const a = glideWords(o.to, o.from, L / last, Math.min(last, L + GLIDE_WORDS_FRAMES) / last, last * STEP); if (a) anims.push(a); }
  const g = box._glide = { layer, settle, anims, done: o.done, path, to: settle && o.to };
  if (ink) anims.push(...inkRun(box, ink, null, last * STEP));
  // the control's own fill comes back without its transitions (done turns them off for a frame)
  // Nov 24 (Max: the static part popped in at the end, and a glass thumb got its rim back at once): the
  // control's own fill, rim and label colour come back under the landed colour, which then fades out over
  // GLIDE_HANDOFF ms instead of vanishing in one frame
  anims[0].onfinish = () => {
    if (box._glide !== g) return; box._glide = null;
    // Nov 24 round 3: the part's own fill must be in place in this very frame. A finished animation's
    // event runs just before the frame's rAF callbacks, so a "transitions off until the next rAF" in done
    // was undone before the style was worked out, and a glass tab faded from see-through grey to white
    // (and its label from light to dark) after the colour had landed: settled() works the style out at once.
    settled([...box.children].filter(c => c !== layer && c !== settle), () => { if (o.done) o.done(false); inkClear(box); box.classList.remove("gliding", "glanding"); if (g.to) g.to.classList.remove("glto"); path.forEach(c => c.classList.remove("gpath")); });
    if (box._handoff) box._handoff.remove();
    // landed: the moving colour is gone and the copy looks exactly like the part now drawn under it
    if (settle) { layer.remove(); settle.remove(); return; }
    // a see-through colour (a glass tab's white) over the same colour adds up to a brighter one while it
    // fades: it goes at once, as the colour now carries the part's rim and matches it
    if (aTo < 1) { layer.remove(); return; }
    box._handoff = layer;
    layer.animate([{ opacity: 1 }, { opacity: 0 }], { duration: GLIDE_HANDOFF, easing: "ease-out", fill: "forwards" }).onfinish = () => { layer.remove(); if (box._handoff === layer) box._handoff = null; };
  };
}
// Every two-state toggle glides like the other choices (Max, Nov 23: "Group screens into tabs" and the
// Original/Morphe toggle still slid on their own). One helper for all of them: a switch (.sw, its thumb is
// ::after), the Original/Morphe toggle (.seg and the tutorial's .tseg, ::before) and the two-way toggle
// (.lt7 > i). put(v) sets the control to a state; was and now are the two states. Used by the list, the
// screen menu, the top bar and the tutorial.
function thumbBox(x) {
  const th = x.matches(".lt7") && x.querySelector(":scope > i");
  const cs = th ? getComputedStyle(th) : getComputedStyle(x, x.matches(".seg, .tseg") ? "::before" : "::after");
  let r;
  if (th) r = gRect(th, x);
  else { const m = cs.transform && cs.transform !== "none" ? new window.DOMMatrixReadOnly(cs.transform) : null; r = { x: parseFloat(cs.left) + (m ? m.e : 0), y: parseFloat(cs.top) + (m ? m.f : 0), w: parseFloat(cs.width), h: parseFloat(cs.height) }; }
  return { r, bg: cs.backgroundColor, rim: cs.boxShadow, rad: parseFloat(cs.borderTopLeftRadius) || 0, paint: fillPaint(cs) };
}
function toggleGlide(x, was, now, put) {
  if (!x || !x.isConnected || !x.offsetWidth || String(was) === String(now)) { put(now); return; }
  const running = glideNow(x); glideStop(x);
  x.classList.add("still"); put(was); void x.offsetWidth; const f = thumbBox(x);
  put(now); void x.offsetWidth; const t = thumbBox(x); // read at once: the style object is live
  if (running) f.r = running;
  put(was); void x.offsetWidth; x.classList.remove("still"); void x.offsetWidth; put(now); // the labels' colour still eases
  if (x.matches(".sw") && x.closest(".theme-glass")) { glassSwitchGlide(x, f, t); return; }
  glideRun(x, f.r, t.r, { bg: t.bg, fromBg: f.bg, rim: t.rim, paint: t.paint, radius: t.rad, z: x.matches(".sw") ? 1 : -1, done: () => thumbSettle(x) });
}
// The thumb moves by its own transition while the glide hides it, and the springy one outlasts the glide (the top
// bar's Original/Morphe: 560 ms under a 467 ms glide), so it was still swinging past its place when it showed
// again: once the colour has landed the thumb is put where it rests.
function thumbSettle(x) {
  const th = x.matches(".lt7") && x.querySelector(":scope > i");
  x.getAnimations({ subtree: true }).forEach(a => { if (!(a instanceof CSSTransition) || a.transitionProperty !== "transform") return; const e = a.effect; if (th ? e.target === th : (e.target === x && /^::(before|after)$/.test(e.pseudoElement || ""))) a.finish(); });
}
// A glass switch's thumb travels as a lens (Max, Dec 1: the glass switch showed no effect): the thumb itself moves
// (no glide copy), swells past the track as it goes, turns clear so the track shows through it, lifted and ringed
// by a brighter rim, and settles back to its resting size. Transform, colour and rim only, on the thumb (::after).
// A tap during the motion carries on from where the thumb is.
const SW_SWELL = [1.55, 1.45], SW_GLIDE_MS = 520;
function glassSwitchGlide(x, f, t) {
  const cur = x._swAnim; let from = f.r.x - t.r.x;
  if (cur && cur.playState === "running") { const m = new DOMMatrixReadOnly(getComputedStyle(x, "::after").transform); from = (x._swTo ?? t.r.x) + m.e - t.r.x; cur.cancel(); }
  x._swTo = t.r.x;
  if (GLIDE_REDUCED.matches || Math.abs(from) < 1) return;
  const rest = getComputedStyle(x, "::after"), bg = rest.backgroundColor, rim = rest.boxShadow;
  const lens = "rgba(255,255,255,.04)", ring = "inset 0 0 0 1.5px rgba(255,255,255,.95), inset 0 2px 2px rgba(255,255,255,1), inset 0 -3px 5px rgba(255,255,255,.55), 0 6px 16px rgba(0,0,0,.4)";
  const a = x._swAnim = x.animate([
    { transform: `translateX(${from.toFixed(1)}px) scale(1)`, backgroundColor: bg, boxShadow: rim },
    { offset: .18, transform: `translateX(${(from * .8).toFixed(1)}px) scale(${SW_SWELL[0]}, ${SW_SWELL[1]})`, backgroundColor: lens, boxShadow: ring },
    { offset: .62, transform: `translateX(${(from * .06).toFixed(1)}px) scale(${SW_SWELL[0]}, ${SW_SWELL[1]})`, backgroundColor: lens, boxShadow: ring },
    // at rest a moment before the end: the last sub-pixel of the shrink left one row of the lit track showing at the
    // thumb's top edge until the very end, a 1 px flick once the track's green got deeper (Max, Dec 2: glass contrast)
    { offset: .985, transform: "translateX(0px) scale(1)", backgroundColor: bg, boxShadow: rim },
    { transform: "translateX(0px) scale(1)", backgroundColor: bg, boxShadow: rim },
  ], { pseudoElement: "::after", duration: SW_GLIDE_MS, easing: "cubic-bezier(.3, .7, .25, 1)" });
  a.onfinish = a.oncancel = () => { if (x._swAnim === a) x._swAnim = null; };
}
// The Original/Morphe toggle in the top bar
function modeButtons(was, now) {
  toggleGlide(document.querySelector(".appbar .seg"), was, now, m => { $("btnOrig").setAttribute("aria-pressed", String(m === "orig")); $("btnMod").setAttribute("aria-pressed", String(m === "mod")); });
}
// A row of choices whose picked one carries the fill itself (the tutorial's small menu pickers and tabs):
// pickSnap before the change, pickGlide after it.
function pickSnap(box, sel = ".on") {
  const o = box && box.querySelector(`:scope > ${sel}`); if (!o) return null;
  const cs = getComputedStyle(o), r = glideNow(box) || gRect(o, box); glideStop(box);
  return { r, bg: cs.backgroundColor, rad: parseFloat(cs.borderTopLeftRadius) || 0 };
}
function pickGlide(box, f, sel = ".on", z = -1) {
  const n = box && box.querySelector(`:scope > ${sel}`); if (!f || !n) return;
  glideRun(box, f.r, gRect(n, box), { bg: settledBg(n), fromBg: f.bg, rim: settledRim(n), paint: settledPaint(n), radius: f.rad, z, to: n });
}
// Option pills: optSnap runs before the state changes (the grid is redrawn), optGlide once the new grid
// is laid out, in every option grid (list rows and the "needs" popup).
let optFrom = null;
function optSnap(btn) {
  optFrom = null;
  const box = btn.closest(".ctl.optgrid"); if (!box || GLIDE_REDUCED.matches) return;
  const old = box.querySelector('.opt[aria-pressed="true"]'), now = glideNow(box);
  const r = now || (old ? gRect(old, box) : gRect(btn, box));
  const f = optFrom = { k: btn.dataset.set, pop: !!box.closest(".dlglist"), ...r, bg: box._glide ? box._glide.layer.firstChild.style.backgroundColor : old ? getComputedStyle(old).backgroundColor : null };
  // good for the press that took it however long the change takes (on a slow phone a change that redraws a
  // comparison took over 0.4 s, and the glide was dropped: Max, Dec 2, Left swipe gesture and Fullscreen video
  // scale had no animation); a press that never calls optGlide doesn't leave it to a later one
  setTimeout(() => { if (optFrom === f) optFrom = null; });
  glideStop(box);
}
function optGlide() {
  const f = optFrom; optFrom = null;
  if (!f) return;
  const scope = f.pop ? document.querySelector("#dlgBox .dlglist") : $("list");
  const on = scope && [...scope.querySelectorAll(`.opt[data-set="${f.k}"][aria-pressed="true"]`)].find(o => o.offsetParent);
  const box = on && on.parentElement; if (!box || !box.classList.contains("optgrid")) return;
  const cs = getComputedStyle(on), t = gRect(on, box);
  // nothing was picked before: the colour grows out of the tapped pill
  const from = f.bg ? f : { x: t.x + t.w * .3, y: t.y + t.h * .25, w: t.w * .4, h: t.h * .5 };
  glideRun(box, from, t, { bg: settledBg(on), fromBg: f.bg, rim: settledRim(on), paint: settledPaint(on), radius: parseFloat(cs.borderTopLeftRadius) || 0, z: 1, to: on, done: () => {
    // hand back to the pill without its background transition flashing it on the last frame
    on.style.transitionProperty = "transform"; requestAnimationFrame(() => { on.style.transitionProperty = ""; }); } });
}
const OPT_PAD = 6; // the least room beside a pill's text
const LCHIP_CHROME = 8 + 2 + 22 + 2; // left padding, gap, remove button, right padding (4 speeds a row in a ~300px card)
addEventListener("resize", () => { clearTimeout(fitOpts._t); fitOpts._t = setTimeout(() => listQuiet(() => { fitOpts(); fitLines($("list")); }), 120); });
if (document.fonts) document.fonts.ready.then(() => listQuiet(() => fitLines($("list"))));
function hideLocked(list) {
  const gone = new Set();
  list.querySelectorAll(".row.dis[data-row]").forEach(r => {
    const k = r.dataset.row; if (k === selected || r.closest(".kids") || editorRuleUnmet(k)?.keepShown) return;
    const unit = r.parentElement.classList.contains("unit") && r.parentElement.firstElementChild === r ? r.parentElement : r;
    unit.classList.add("gone", "gunit"); gone.add(k);
  });
  syncHeads(list, null);
  return gone;
}
// Captions and headings ("Swipe zones", "More settings", a Miscellaneous group) only show while
// something under them does, in every tab and list design: worked out from the rows, never fixed in
// the markup. A row folding away ("going") already counts as gone, so its heading folds with it.
// before: the headings shown before the change (headId), to fold the ones that came or went; null
// just sets them.
const HEADS = ".subhead, .sechead, .gtitle";
const isOut = n => n.classList.contains("gone") || n.classList.contains("going");
const headId = h => h.dataset.h || h.textContent;
const shownHeads = list => new Set([...list.querySelectorAll(HEADS)].filter(h => !isOut(h)).map(headId));
function headBody(h) {
  if (h.classList.contains("subhead")) { const out = []; for (let n = h.nextElementSibling; n && !n.matches(HEADS); n = n.nextElementSibling) out.push(n); return out; }
  const g = h.nextElementSibling; return g && g.classList.contains("group") ? [...g.children].filter(n => !n.matches(HEADS)) : [];
}
function syncHeads(list, before) {
  // a shared card goes once every row in it is gone
  list.querySelectorAll(".shared").forEach(c => c.classList.toggle("gone", ![...c.querySelectorAll(":scope > .row, :scope > .kin > .row")].some(n => !isOut(n)))); // a family card's rows sit in its grid
  list.querySelectorAll(HEADS).forEach(h => {
    const items = headBody(h).filter(n => !isOut(n)), show = items.length > 0, going = h.classList.contains("going");
    const gn = h.querySelector(".gn"); if (gn && show) gn.textContent = items.length;
    const was = before ? before.has(headId(h)) : show;
    if (was === show && !(going && show)) { if (!going) h.classList.toggle("gone", !show); return; }
    h.getAnimations().forEach(a => a.cancel()); h.classList.remove("going", "gone", "sizing", "sizew", "sizei");
    if (show) sizeAnim(h, true);
    else foldAway(h);
  });
  syncGroups(list);
}
// a card group stays while a row in it is still folding away
const syncGroups = list => list.querySelectorAll(".group").forEach(g => g.classList.toggle("gone", ![...g.children].some(n => !n.matches(HEADS) && !n.classList.contains("gone"))));
// folds a row or heading away, then hides it for good
function foldAway(el, then) {
  el.classList.remove("gone"); el.classList.add("going");
  const an = sizeAnim(el, false);
  const end = () => { el.classList.remove("going"); el.classList.add("gone"); el.getAnimations().forEach(a => a.cancel()); if (then) then(); };
  if (an) an.onfinish = end; else end();
}
function mergeZonePreview(list) {
  const pv = list.querySelector('.row[data-row="morphe_swipe_zone_preview"]'); if (!pv) return;
  const zs = ["left", "right", "top"].map(s => list.querySelector(`.row[data-row="morphe_swipe_${s}_zone"]`)).filter(Boolean)
    .map(r => r.parentElement.classList.contains("unit") ? r.parentElement : r).filter(e => e.parentElement === pv.parentElement);
  if (zs.length < 2) return;
  const g = document.createElement("div"); g.className = "zgrid";
  const col = document.createElement("div"); col.className = "zcol";
  zs[0].before(g); zs.forEach(e => col.appendChild(e)); g.append(col, pv); pv.classList.add("zprev");
}
// One unlock animation per setting, on one clock. Every tap redraws the list, which threw the running
// badge away with the old rows (it vanished, or a stale copy of the row brought it back from the start:
// the flicker on a quick second tap). Now a redraw picks the animation up where it was instead.
const ULK_MS = 560, unlocking = new Map(); // setting -> when its unlock animation started
// Several unlocks in one redraw (a main switch turned on unlocks every row under it) are done in
// passes over all the rows: read what is moving, write every row, then find the started animations
// in one look and move them to their time. Row by row, each read after a write made the browser
// work out the whole page's styles again (25 rows: 50 times), which was most of that redraw's cost.
let ulkBatch = null; // row -> out, while unlockBatch collects
function unlockBatch(fn) {
  if (ulkBatch) return fn();
  ulkBatch = new Map();
  let rows;
  try { fn(); } finally { rows = [...ulkBatch]; ulkBatch = null; }
  const writes = rows.map(([row, out]) => unlockPlan(row, out));
  const seeks = new Map(writes.map(w => w()).filter(Boolean).map(x => [x.row, x]));
  if (!seeks.size) return;
  // openings picked up after a redraw carry on from where they were: those rows' own animations are moved there in the
  // next frame, before it is drawn (asking for the page's animations right in the tap made the browser work out the
  // whole new list's styles once more: the biggest part of what tapping a parent setting on and off quickly cost, Max,
  // Dec 2, Niconico comments)
  const t0 = performance.now();
  requestAnimationFrame(() => {
    const late = performance.now() - t0, hits = [];
    for (const x of seeks.values()) if (x.row.isConnected) x.row.getAnimations({ subtree: true }).forEach(a => {
      const n = a.animationName || ""; if (!/^(unlock|lk)/.test(n)) return;
      const t = a.effect && a.effect.target; if (!t || t.closest(".row") !== x.row) return;
      if (/^unlock/.test(n) ? t === x.row && !a.effect.pseudoElement : !!x.host && x.host.contains(t)) hits.push([a, x.el + late]);
    });
    hits.forEach(([a, el]) => { a.currentTime = el; });
  });
}
function unlockFx(row, out = false) {
  if (!ulkBatch) return unlockBatch(() => unlockFx(row, out));
  if (!ulkBatch.has(row)) ulkBatch.set(row, out);
}
// reads only; returns the row's writes. When the row resumes an opening they return { row, host, el }:
// its animations are then moved to el, where the opening was
function unlockPlan(row, out) {
  const k = row.dataset.row, t0 = unlocking.get(k), resume = t0 !== undefined && performance.now() - t0 < ULK_MS;
  if (!resume) unlocking.set(k, performance.now());
  // A row that just appeared (a sub-option unfolding) is still growing from zero height with its
  // overflow clipped: measuring it then put the badge in the wrong place, clipped, between two cards.
  // So a new badge waits until the row and its sub-option group have finished moving, and it is placed
  // inside the control's own box (centred by CSS), so it can't drift from it whatever the layout does.
  const moving = resume ? [] : [row, row.closest(".kids")].filter(Boolean).flatMap(e => e.getAnimations())
    .filter(a => { const t = a.effect && a.effect.getComputedTiming(); return t && isFinite(t.endTime); });
  const go = () => {
    if (!row.isConnected) return null;
    if (!resume && moving.length) unlocking.set(k, performance.now()); // the opening plays whole once the row stops moving
    const el = performance.now() - unlocking.get(k); if (el >= ULK_MS) return null;
    // locked again mid-opening: the row's own locked cover stays, the opening fades over it
    row.querySelectorAll(out ? ".ulk, .lk7.go" : ".ulk, .lk7").forEach(e => e.remove());
    row.classList.add("unlock");
    // the locked cover comes back on the now unlocked control and plays its opening (lockOpening)
    const host = lockHost(row), u = host && lockOpening(host); if (u) lockLens(host, u, el);
    if (!host) setTimeout(() => row.classList.remove("unlock"), ULK_MS - el);
    // locked again mid-animation (the parent tapped off): the badge fades from where it is, no jump
    else if (out) { unlocking.delete(k); u.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 150, fill: "forwards" }).onfinish = () => { lockClosed(host, u); row.classList.remove("unlock"); }; }
    else setTimeout(() => { lockClosed(host, u); row.classList.remove("unlock"); }, ULK_MS - el);
    return resume ? { row, host, el } : null; // a new opening starts at zero by itself
  };
  return () => {
    row.dataset.ulk = "1";
    // the control stays locked (greyed, gold lock) until its opening starts, so it never shows unlocked first
    if (!resume && !out) { const h = lockHost(row); if (h && !h.querySelector(".lk7")) h.insertAdjacentHTML("beforeend", LOCK_COVER); }
    if (!moving.length) return go();
    let done = false; const once = () => { if (!done) { done = true; go(); } };
    Promise.all(moving.map(a => a.finished.catch(() => {}))).then(once); setTimeout(once, 700);
    return null;
  };
}
// after a redraw: running unlocks carry on on the new rows (only while the setting is still unlocked)
function carryUnlocks(list) {
  const now = performance.now();
  unlocking.forEach((t, k) => {
    if (now - t >= ULK_MS) return unlocking.delete(k);
    const r = list.querySelector(`.row[data-row="${k}"]`);
    if (!r || r.dataset.ulk || r.classList.contains("hide")) return;
    unlockFx(r, r.classList.contains("dis") || !parentsOk(k));
  });
}
// copies of old rows (kept on screen while they fold away) must not bring a finished or running badge back
// ---- The lock on a locked setting's control, and its opening
// The gold lock (same colour as the "Parent setting must be…" line) is drawn in two parts, the shackle
// and the body, so it can open and break.
const LOCK_SVG = `<svg class="lki" viewBox="0 0 24 24" aria-hidden="true"><path class="lks" d="M8 11V8a4 4 0 0 1 8 0v3"/><rect class="lkb" x="5.5" y="10.5" width="13" height="10" rx="2.4"/><circle class="lkk" cx="12" cy="15.5" r="1.5"/></svg>`;
// a <b>, not a <span>: the toggle styles its own spans (its two words)
const LOCK_COVER = `<b class="lk7" aria-hidden="true">${LOCK_SVG}</b>`;
// the cover goes inside the control's own box (a toggle, a switch, a state chip, a box of options)
const withLock = html => html.replace(/<\/(\w+)>\s*$/, `${LOCK_COVER}</$1>`);
const lockHost = row => row.querySelector(".side > .lt7, .side > .sw") || row.querySelector(".txt > .ctl");
// The opening (Max, Nov 23: design A "Doors"), in ULK_MS like the rest of the unlock: the shackle swings
// open on the left door, the lock cracks down the middle and its two halves slide out to both ends with
// the grey, like sliding doors. As they part, each door casts a shadow on the control behind it and shows
// a lit edge, and a shade over the control lifts, so the doors read as in front of it. The control itself
// is never moved, scaled or filtered: that made it settle and shift at the end (Max, Nov 23).
function lockOpening(host) {
  const u = document.createElement("b");
  u.className = "lk7 go"; u.setAttribute("aria-hidden", "true");
  const half = side => `<span class="lkh ${side}"><span class="lkc">${LOCK_SVG}</span><i class="lkab"></i></span>`;
  u.innerHTML = `<span class="lkshade"></span>` + half("l") + half("r");
  host.appendChild(u);
  return u;
}
const lockClosed = (host, u) => u.remove();
// Glass (Max, Dec 1: "the glass effect on setting unlock ... doesn't have glass like refraction on the animation, just
// looks frosted. we want a similar glass effect you did for toggles and tabs"): each door is clear glass that shows
// the control behind it, bent at the door's rim by the same motion lens as the toggles (layout.js lensMap,
// lensInstance). Each door holds a copy of the control, kept still over the control while the door slides away; the
// copy's lens follows the door. It shows once the doors start to part and bends only while they move. One frame
// loop serves every opening at once (reads first, then writes).
const ulkLens = new Set(), ULK_LENS = .5; let ulkLensRaf = 0;
const ULK_SPLIT = 1, ULK_SPLIT_MAX = 12; // (red and blue bent 0 and 2 times as far as green: the doors bend gently, so the liquid glass's 0.36 did not show)
// The doors are made in the next frame, for every opening at once (Max, Dec 2: tapping Niconico comments on and off
// quickly froze the page: a dozen rows unlocking, each door measured right after the last one was written, made the
// browser lay the whole page out about 25 times per tap), and only for controls on screen.
const ulkLensQ = [];
function lockLens(host, u, el = 0) {
  if (!motionLensOK()) return;
  ulkLensQ.push({ host, u, t0: performance.now() - el });
  if (!ulkLensRaf) ulkLensRaf = requestAnimationFrame(ulkLensFrame);
}
function lockLensBuild() {
  const vh = innerHeight;
  // reads, for every opening
  const plans = ulkLensQ.splice(0).map(({ host, u, t0 }) => {
    if (!host.isConnected || !u.isConnected || !host.offsetWidth) return null;
    const r = host.getBoundingClientRect(); if (r.bottom < 0 || r.top > vh) return null;
    const cs = getComputedStyle(host);
    return { host, t0, rad: parseFloat(cs.borderTopLeftRadius) || 0, col: cs.color, w: host.offsetWidth, h: host.offsetHeight, doors: [...u.querySelectorAll(".lkh")].map(d => [d, d.offsetWidth, d.offsetHeight]) };
  }).filter(Boolean);
  // then the writes. On Full glass the doors split red and blue as the liquid glass does (ULK_SPLIT of the bend), for
  // the first ULK_SPLIT_MAX doors on screen; more at once (a parent with dozens of sub-settings) bend in one pass
  let split = +($("phone").dataset.gt || 0) >= 2 ? ULK_SPLIT_MAX : 0;
  for (const P of plans) for (const [d, dw, dh] of P.doors) {
    const c = P.host.cloneNode(true);
    c.querySelectorAll(".lk7, glide-layer, .glayer, .lqbub").forEach(e => e.remove()); c.querySelectorAll("[id]").forEach(e => e.removeAttribute("id"));
    c.removeAttribute("id"); c.classList.add("lkcopy"); c.classList.remove("gliding", "glanding", "lqhold", "lensing", "lqflat"); c.setAttribute("aria-hidden", "true"); c.inert = true;
    c.style.width = P.w + "px"; c.style.height = P.h + "px"; c.style.color = P.col;
    d.prepend(c);
    ulkLens.add({ host: P.host, d, c, t0: P.t0, rim: split > 0 ? d.querySelector(".lkab") : null, inst: lensInstance(c, lensMap(dw, dh, P.rad, LENS_MOTION), P.w, P.h, { split: split-- > 0 ? ULK_SPLIT : 0, idle: true }) });
  }
}
function ulkLensFrame() {
  ulkLensRaf = 0; if (ulkLensQ.length) lockLensBuild(); const now = performance.now(), live = [];
  for (const L of ulkLens) {
    if (!L.c.isConnected || now - L.t0 > ULK_MS + 40) { L.inst.remove(); ulkLens.delete(L); continue; }
    live.push([L, L.host.getBoundingClientRect(), L.d.getBoundingClientRect(), L.host.offsetWidth || 1, L.d.offsetWidth || 1]);
  }
  for (const [L, h, d, w, dw] of live) {
    const k = h.width / w || 1, s = d.width / (dw * k) || 1, p = (now - L.t0) / ULK_MS; // k: the page's zoom, s: the door's own scale
    L.c.style.transform = `translate(${((h.left - d.left) / (k * s)).toFixed(2)}px, ${((h.top - d.top) / (k * s)).toFixed(2)}px) scale(${(1 / s).toFixed(4)})`;
    L.inst.place((d.left - h.left) / k, (d.top - h.top) / k);
    // bent as strongly as a toggle's glass at a brisk pace (ULK_LENS), easing in as the doors start to part (30 %) and
    // out as they leave: at full strength all the way the words melted at the crack
    const bend = Math.max(0, Math.sin(Math.PI * Math.min(1, Math.max(0, (p - .3) / .65))));
    L.inst.set(ULK_LENS * bend);
    if (L.rim) { const v = bend.toFixed(2); if (L.ab !== v) { L.ab = v; const o = (2 * v).toFixed(2); L.rim.style.boxShadow = v > 0 ? `inset ${o}px ${o}px 0 0 rgba(255,40,40,${(.8 * v).toFixed(2)}), inset -${o}px -${o}px 0 0 rgba(40,120,255,${(.85 * v).toFixed(2)})` : "none"; } } // (the rim's colour split)
  }
  if (ulkLens.size) ulkLensRaf = requestAnimationFrame(ulkLensFrame);
}
const stripUnlock = root => { root.querySelectorAll(".ulk, .lk7.go").forEach(e => e.remove()); (root.matches?.(".row") ? [root] : []).concat([...root.querySelectorAll(".row")]).forEach(r => { r.classList.remove("unlock"); delete r.dataset.ulk; }); };

// ------------------------------------------------------------------ search
let searching = false, query = "";
function setQuery(v) { return (query = v); } // set from another file
// A search started on the screen menu and closed without opening a result goes back to the menu (Max,
// Nov 24: it opened the screen of the last card used); search closes the menu while it is open.
let searchFromMenu = false;
function setSearch(on) {
  if (on === searching) return;
  if (on) searchFromMenu = pickerOpen;
  searching = on;
  // the bar grows out of the search button to both sides, and shrinks back into it
  { const bar = $("searchBar"), b = bar.getBoundingClientRect(), r = $("btnSearch").getBoundingClientRect();
    if (b.width && r.width) { bar.style.setProperty("--cl", Math.max(0, r.left - b.left) + "px"); bar.style.setProperty("--cr", Math.max(0, b.right - r.right) + "px"); } }
  $("app").classList.toggle("searching", on);
  $("btnSearch").setAttribute("aria-expanded", String(on));
  $("q").tabIndex = on ? 0 : -1; $("qClose").tabIndex = on ? 0 : -1;
  if (on) { stopDemo(); stopScenario(); setPicker(false); $("q").value = query; setTimeout(() => { $("q").focus(); $("q").select(); }, 60) /* a remembered search is selected, so one key replaces or clears it */; $("scroller").scrollTop = 0; renderList(); }
  else { $("q").blur(); renderStage(); renderList(); if (searchFromMenu) { searchFromMenu = false; setPicker(true); } }
}
const SEARCH_LITTLE = new Set(["a", "an", "the", "to", "in", "on", "of", "for", "and", "or", "into", "at", "by", "with"]);
// words that stand for each other in a search (Max, Dec 1: "volume" and "sound" should find the same settings); a
// group's words only count as "the same" when typed whole, so a short prefix doesn't pull in a whole group
const SEARCH_SAME = [["swipe", "pull", "slide", "drag", "flick"], ["zoom", "pinch"], ["hide", "remove"], ["button", "btn"], ["fullscreen", "full"],
  ["volume", "sound", "audio", "loud", "loudness", "mute"], ["brightness", "bright", "dim"], ["speed", "rate", "fast", "slow"],
  ["quality", "resolution", "hd", "1080p", "4k"], ["comment", "chat"], ["subtitle", "caption", "cc"], ["notification", "alert"],
  ["thumbnail", "cover"], ["colour", "color", "tint"], ["theme", "dark", "light", "night"], ["ad", "ads", "advert", "advertisement", "promotion", "sponsor"],
  ["download", "offline"], ["seek", "scrub", "skip", "jump"], ["loop", "repeat"], ["navigation", "nav"], ["landscape", "fullscreen", "rotate", "orientation"],
  ["translate", "translation", "language"], ["keyword", "word", "filter"], ["channel", "creator"], ["pip", "picture", "miniplayer", "mini"],
  ["transparency", "opacity", "transparent", "see"], ["size", "scale"], ["restart", "reboot"], ["autoplay", "auto"], ["short", "shorts", "reel"],
  ["playlist", "queue"], ["like", "dislike", "vote"], ["haptic", "vibration", "vibrate"], ["clock", "time", "timestamp"]];
const searchStem = w => { w = w.replace(/(?:ing|ed|es|s)$/, ""); if (w.length > 3) w = w.replace(/e$/, ""); return w.replace(/([b-df-hj-np-tv-z])\1$/, "$1"); };
const searchStems = t => String(t).toLowerCase().replace(/[-_/·›.,:;()"“”']+/g, " ").split(/\s+/).filter(Boolean).map(searchStem);
// the typed words, each as the stems that may stand for it: [stem, how far from what was typed (0 typed, 2 a word
// of its group)]
function searchTerms(q) {
  const raw = String(q).toLowerCase().replace(/[-_/·›.,:;()"“”']+/g, " ").split(/\s+/).filter(Boolean);
  const kept = raw.filter(w => !SEARCH_LITTLE.has(w));
  return (kept.length ? kept : raw).map(w => { const st = searchStem(w), grp = SEARCH_SAME.filter(g => g.some(x => searchStem(x) === st)).flat();
    return [[st, 0], ...[...new Set(grp.map(searchStem))].filter(x => x !== st).map(x => [x, 2])]; });
}
// typos: two words at most n edits apart (a letter missed, added, changed or two swapped), or null past n
function searchEdits(a, b, n) {
  if (Math.abs(a.length - b.length) > n) return null;
  let p2 = null, p = Array.from({ length: b.length + 1 }, (_, j) => j);
  for (let i = 1; i <= a.length; i++) {
    const c = [i]; let lo = i;
    for (let j = 1; j <= b.length; j++) {
      let v = Math.min(p[j] + 1, c[j - 1] + 1, p[j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1));
      if (p2 && i > 1 && j > 1 && a[i - 1] === b[j - 2] && a[i - 2] === b[j - 1]) v = Math.min(v, p2[j - 2] + 1);
      c.push(v); lo = Math.min(lo, v);
    }
    if (lo > n) return null; p2 = p; p = c;
  }
  return p[b.length] <= n ? p[b.length] : null;
}
// how well one typed stem w meets a word h of a setting: 0 the word, 1 its start, 3 inside it ("wap" in swap),
// 4 a typo of the word or its start ("thumbnial", "queu"); null when it doesn't
function searchMeet(w, h) {
  if (h === w) return 0;
  if (h.startsWith(w)) return 1;
  if (w.length >= 3 && h.includes(w)) return 3;
  if (w.length >= 4) { const n = w.length >= 7 ? 2 : 1; if (searchEdits(w, h, n) != null || h.length > w.length && searchEdits(w, h.slice(0, w.length), n) != null) return 4; }
  return null;
}
// the best a typed word (its stems) does among a field's words, or null
const searchBest = (alts, hay) => { let best = null; for (const [w, d] of alts) for (const h of hay) { const m = searchMeet(w, h); if (m != null && (best == null || m + d < best)) best = m + d; } return best; };
function renderSearch() {
  $("list").dataset.view = "search";
  const q = query.trim().toLowerCase();
  // settings this device leaves out of the lists (offDevice) are still found, locked, with the reason
  const all = CAT.preferences.filter(p => inYtVersion(p.key) && p.locationConfidence !== "root" && !(p.type === "screen" && offDevice(p.key)));
  if (!q) { paint($("list"), `<div class="shint">Type to search all ${all.length} settings.</div>`); return; }
  const words = q.split(/\s+/).filter(Boolean);
  // a search reads words the way a person types them (Max, Nov 24: "Pull up to fullscreen" found nothing):
  // hyphens and underscores are spaces ("swipe-up", the key's "pulled_up"), word endings don't matter
  // (pulled, pulling, pull), the gesture verbs stand for each other (swipe, pull, slide, drag, flick),
  // and little words (to, the, in...) only count when nothing else is typed. Every setting's own title,
  // the title the list shows (the clean design drops Hide / Disable), its descriptions, sub-screen, tab,
  // group heading and key are searched.
  // Dec 1 (Max: "wap thumbnail queue actions" found nothing; "volume" and "sound" should find the same): a word also
  // meets a setting inside one of its words, with a typo, or through a word of its group (SEARCH_SAME). Results are
  // ranked: the typed title first, then by how closely the words were met, those in the title ahead of the rest.
  const terms = searchTerms(q);
  const hits = [];
  for (const p of all) {
    const sec = SECTIONS.find(s => s.id === resSection(p.key));
    const tHay = searchStems(`${title(p.key)} ${shownTitle(p.key)}`);
    const tw = textOf(p.key), hay = searchStems(`${p.summary || ""} ${p.summaryOn || ""} ${p.summaryOff || ""} ${tw ? [tw.on, tw.off, tw.summary].filter(Boolean).join(" ") : ""} ${p.subScreenTitle || ""} ${placeLabel(resSection(p.key))} ${p.key}`);
    let near = 0, ok = true;
    for (const alts of terms) {
      const inTitle = searchBest(alts, tHay), inRest = searchBest(alts, hay);
      const m = inTitle == null ? inRest == null ? null : inRest + 1.5 : inRest == null ? inTitle : Math.min(inTitle, inRest + 1.5);
      if (m == null) { ok = false; break; } near += m;
    }
    if (!ok) continue;
    const t = shownTitle(p.key).toLowerCase(); // the title the result shows (Clean's own; Morphe's in the other designs)
    hits.push({ p, sec, score: (t.startsWith(q) ? 0 : t.includes(q) ? 1 : 2), near });
  }
  // a sub-screen and its own main switch with the same name (Voice over translation) are one result: the setting
  for (let i = hits.length - 1; i >= 0; i--) { const s = hits[i].p; if (s.type === "screen" && hits.some(h => h.p.subScreen === s.key && shownTitle(h.p.key) === shownTitle(s.key))) hits.splice(i, 1); }
  hits.sort((a, b) => a.score - b.score || a.near - b.near || SECTIONS.indexOf(a.sec) - SECTIONS.indexOf(b.sec));
  // the typed words are found in the plain title and only then escaped: marking the escaped text found a short
  // word inside "&amp;" or inside an earlier <mark> (Max, Nov 30: "Help &amp;amp; feedback" in a result)
  const mark = t => {
    t = String(t); const low = t.toLowerCase(), on = new Array(t.length).fill(false);
    for (const w of words) { const lw = String(w).toLowerCase(); if (!lw) continue; for (let i = low.indexOf(lw); i >= 0; i = low.indexOf(lw, i + 1)) on.fill(true, i, i + lw.length); }
    let h = "", i = 0; while (i < t.length) { let j = i; while (j < t.length && on[j] === on[i]) j++; h += on[i] ? `<mark>${esc(t.slice(i, j))}</mark>` : esc(t.slice(i, j)); i = j; }
    return h;
  };
  // a result reads as the row it opens: the Clean design's own titles and descriptions there, Morphe's in the
  // Morphe and Switches designs (Max, Dec 1: "compact banners" found "Hide compact banners" in Clean)
  paint($("list"), hits.length
    ? `<div class="sechead">${hits.length} result${hits.length > 1 ? "s" : ""}</div><div class="group">${hits.slice(0, 120).map(({ p, sec }) => {
        const par = PARENT_OF[p.key];
        const where = p.type === "screen" ? `Screen · ${placeLabel(resSection(p.key))}` : `${placeLabel(resSection(p.key))}${par ? ` › ${shownTitle(par)}` : ""}`;
        const off = offDevice(p.key);
        return `<div class="sres${off ? " soff" : ""}" data-res="${p.key}" tabindex="0"><div class="ttl">${mark(shownTitle(p.key))}${off ? I("lock", "lk") : ""}</div><div class="where">${esc(where)}</div>${off ? `<div class="sum need">${esc(deviceWhy(p.key))}</div>` : summaryFor(p.key) ? `<div class="sum">${sumHtml(summaryFor(p.key))}</div>` : ""}</div>`;
      }).join("")}</div>`
    : `<div class="shint">No settings match “${esc(query)}”.</div>`);
}
$("btnSearch").onclick = () => setSearch(true);
$("qClose").onclick = () => { query = ""; setSearch(false); };
$("q").addEventListener("input", e => { query = e.target.value; renderSearch(); });
$("q").addEventListener("keydown", e => { if (e.key === "Escape") { query = ""; setSearch(false); } if (e.key === "Enter") { const f = $("list").querySelector("[data-res]"); if (f) openResult(f.dataset.res); } });
// a setting this device leaves out has no row to open: its result stays, and its reason pulses
function openResult(k) {
  if (offDevice(k)) { const r = $("list").querySelector(`[data-res="${k}"] .need`); if (r) r.animate([{ opacity: .35 }, { opacity: 1 }, { opacity: .35 }, { opacity: 1 }], { duration: 700 }); return; }
  searchFromMenu = false; chooseCard(); setSearch(false); setReturnTo(null); goToSetting(k);
}
hook("openResult", f => { openResult = f; }); // set from another file
// the tab a result belongs to; a setting left out on this device keeps the tab it would be in
const resSection = k => offDevice(k) && A[k] && SECTIONS.some(s => s.id === A[k].section) ? A[k].section : sectionOf(k);

function renderInspector() {
  // the in-app editor never shows the inspector (app.css): drawing it there was a third of every change's work
  if (document.documentElement.classList.contains("inapp")) return;
  const k = selected, p = k && PREF[k];
  if (!p) $("selCard").innerHTML = `<h2>Selected</h2><p>Nothing selected. Tap a component in the preview or a row in the list.</p>`;
  else {
    const a = A[k];
    const src = p.sourceFile ? `<a href="https://github.com/MorpheApp/morphe-patches/blob/main/${esc(p.sourceFile)}" target="_blank" rel="noopener">${esc(p.sourceFile.split("/").pop())}</a>` : "–";
    $("selCard").innerHTML = `<h2>Selected</h2><h3>${esc(shownTitle(k))}</h3><p>${esc(cleanSum(k, fmtSum(k, typedLinesOut(k, p.summary || ""))) || summaryFor(k) || "")}</p>
      <dl class="kv">
        <dt>Key</dt><dd>${esc(k)}</dd>
        <dt>Adapter</dt><dd><span class="pill">${a ? (a.kind === "scenario" ? "ScenarioAnimation" : KIND_NAME[a.kind]) : KIND_NAME.fallback}</span></dd>
        <dt>Type</dt><dd>${esc(p.type || p.widget)}${p.rebootApp ? ' · <span style="color:var(--m-warning)">restarts app</span>' : ""}</dd>
        <dt>Default</dt><dd>${esc(JSON.stringify(defaults[k]))}</dd>
        <dt>Current</dt><dd>${esc(JSON.stringify(state[k]))}</dd>
        <dt>Stock</dt><dd>${esc(JSON.stringify(stockOf(k)))}</dd>
        <dt>Screen</dt><dd>${esc([p.screenTitle, p.subScreenTitle].filter(Boolean).join(" › ") || "–")}</dd>
        <dt>Patch</dt><dd>${esc(p.patch || "(internal)")}</dd>
        <dt>Source</dt><dd>${src}</dd>
        ${p.parents && p.parents.length ? `<dt>Depends on</dt><dd>${p.parents.map(x => esc((x.mode === "not" ? "!" : "") + x.key)).join("<br>")}</dd>` : ""}
      </dl>`;
  }
  const total = CAT.preferences.length;
  // Every setting is in the editor; what differs is how much the preview does for it. Three kinds,
  // the same in the totals, each tab's bar and its list: animated (plays a demo or an Off / On
  // comparison), shown (drawn in the preview, changes it, no animation), no preview (a plain row under
  // the tab's "More settings", or in Miscellaneous when it has no tab).
  const okNone = k => NO_PREVIEW_OK.has(k) || NO_PREVIEW_OK.has(sectionOf(k));
  // a setting without its own entry that still lights up a part of the preview counts as shown: it
  // acts on another setting's element (NEEDS), flashes a named one (PROXY_K) or its parent's element in the preview (a
  // sub-option such as "Tap Playback speed button to cycle speeds")
  const lights = k => { if (NEEDS[k] || PROXY_K[k]) return true; const seen = new Set(); for (let p = PARENT_OF[k]; p && !seen.has(p); p = PARENT_OF[p]) { seen.add(p); if ((A[p] && A[p].kind !== "scenario") || NEEDS[p] || PROXY_K[p]) return true; } return false; };
  const kindOf = k => A[k] && A[k].kind !== "list" ? (isAnimated(k) ? "anim" : "shown") : NO_PREVIEW_OK.has(k) ? "ok" : lights(k) ? "shown" : okNone(k) ? "ok" : "none";
  const count = keys => { const c = { anim: 0, shown: 0, ok: 0, none: 0 }; keys.forEach(k => c[kindOf(k)]++); return c; };
  const bar = (c, t) => `<div class="bar3">${["anim", "shown", "ok", "none"].map(x => c[x] ? `<i class="${x}" style="width:${c[x] / t * 100}%"></i>` : "").join("")}</div>`;
  const all = count(CAT.preferences.map(p => p.key));
  const tabs = SECTIONS.filter(s => s.id !== "misc").map(s => { const m = MEMBERS[s.id], keys = [...m.live, ...m.misc]; return { s, keys, c: count(keys) }; });
  const miscN = MEMBERS.misc ? MEMBERS.misc.live.length + MEMBERS.misc.misc.length : 0;
  const openTabs = new Set([...$("covCard").querySelectorAll("details[open]")].map(d => d.dataset.s)); // stays open through redraws
  $("covCard").innerHTML = `<h2>Coverage</h2>
    <p class="covlead">All ${total} settings in Morphe are in the editor. The bars show how much the preview does for them.</p>
    <div class="covkey"><span><i class="anim"></i><b>${all.anim}</b> animated</span><span><i class="shown"></i><b>${all.shown}</b> shown, not animated</span><span><i class="ok"></i><b>${all.ok}</b> no preview, approved</span><span><i class="none"></i><b>${all.none}</b> no preview</span></div>
    <div class="covhelp">Animated: plays a demo or an Off / On comparison. Shown: drawn in the preview, or lights up the part of it it changes, without an animation. Approved: no preview, and fine that way. No preview: a plain setting row, under its tab's "More settings" (or in Miscellaneous when it has no tab). Tap a tab to see its settings without a preview.</div>
    <div class="cov">${tabs.map(({ s, keys, c }) => `<details class="r3" data-s="${s.id}"${openTabs.has(s.id) ? " open" : ""}><summary><span>${esc(s.title)}</span>${bar(c, keys.length)}<span class="num">${c.anim}<i>·</i>${c.shown}<i>·</i>${c.ok}<i>·</i>${c.none}</span></summary>
      <div class="covmiss">${c.none || c.ok ? keys.filter(k => /none|ok/.test(kindOf(k))).map(k => `<div>${esc(shownTitle(k))}${kindOf(k) === "ok" ? " <i>(approved)</i>" : ""}</div>`).join("") : "Every setting here has a preview."}</div></details>`).join("")}</div>
    <div class="covhelp">Numbers per tab: animated · shown · approved without preview · no preview. ${miscN ? `Miscellaneous holds ${miscN} more with no tab of their own.` : ""}</div>
    <p style="margin-top:12px;font-size:12px">Source: <span style="font-family:var(--mono)">${esc(CAT.source)}</span></p>`;
  const ch = changedOnly(); const n = Object.keys(ch).length;
  $("chgCard").innerHTML = `<h2>Changed settings</h2><p>${n ? `${n} setting${n > 1 ? "s" : ""} differ from Morphe's defaults. Saved in this browser only.` : "All settings are at Morphe's defaults."}</p>
    ${n ? `<pre class="json" id="json">${esc(JSON.stringify(ch, null, 1))}</pre>` : ""}
    <div class="btnrow">${n ? `<button class="btn" id="copyJson">Copy as JSON</button><button class="btn danger" id="resetAll">Reset all</button>` : ""}</div>`;
  const cp = $("copyJson");
  if (cp) cp.onclick = () => { const txt = JSON.stringify(ch, null, 1); (navigator.clipboard ? navigator.clipboard.writeText(txt) : Promise.reject()).then(() => snack("Copied changed settings"), () => selectPre()); };
  const rs = $("resetAll");
  if (rs) rs.onclick = () => { const before = { ...state }; setPrefs(defaults); commit(); snack("Reset all settings to defaults", () => { setPrefs(before); commit(); }); };
}
function selectPre() { const pre = $("json"); if (!pre) return; const r = document.createRange(); r.selectNodeContents(pre); const s = getSelection(); s.removeAllRanges(); s.addRange(r); snack("Press Ctrl+C to copy"); }

function renderAll() { renderBar(); renderStage(); renderList(); renderInspector(); applyLayout(); store.save(); }
function commit() { window.__drawBehind = null; applyAppColors(); renderBar(); renderStage(); renderList(); renderInspector(); store.save(); }
// Morphe's answer after a change (the availability of every row, app-post.js morpheAvailability) redraws the list and
// the bar, and the preview only when its own picture changes: drawn again over a running animation, the animation
// started over half way, which on the phone flashed Left swipe gesture's overlay and cut its bar short (Max, Dec 2)
function stageDiffers() { const st = $("stage"), sc = SCENES[section]; if (!sc) return false; if (st.dataset.sec !== section || st._scene === undefined) return true; try { return sc() !== st._scene; } catch { return true; } }
function commitAnswer() { window.__drawBehind = null; applyAppColors(); renderBar(); if (stageDiffers()) renderStage(); renderList(); renderInspector(); store.save(); }

// ------------------------------------------------------------------ restart handling
// (with the values that have no row of their own but need a restart too: the Settings menu filter's list)
const RESTART_EXTRA = ["morphe_settings_menu_filter_strings"];
const pendingRestart = () => [...Object.keys(PREF).filter(k => PREF[k].rebootApp), ...RESTART_EXTRA.filter(k => !PREF[k] && k in state)].filter(k => JSON.stringify(state[k]) !== JSON.stringify(baseline[k]));
// iOS-like cards (Max, Nov 24, every design): a popup grows out of the row, button or preview part that
// was just tapped and shrinks back into it when it closes. It starts clipped to that part's size and
// place and opens on the shared spring (--spring), so its text never squashes. Without a tap just before
// it (the Back key, a timer, a popup opened from another popup) it springs up in place (CSS). Closing
// finds the row again by its key when the list was redrawn meanwhile (a choice was made).
let cardTap = null, cardOrigin = null, cardAnim = null;
function setCardTap(v) { return (cardTap = v); } // set from another file
// Nov 24 round 3 (Max: "too slow, increase animation by 50%"): 520 and 300 ms played 1.5x as fast
const DLG_OPEN_MS = 350, DLG_CLOSE_MS = 200;
document.addEventListener("pointerdown", e => {
  const el = e.target.closest && e.target.closest("#app .row, #app button, #app .c, #app .pick");
  // the button or pill itself when one was tapped (Max, Nov 24: it grew from the whole row, not the button),
  // the row when the row was; a part too small or too wide to read as a source falls back to its row
  const row = el && el.closest(".row"), r = el && el.getBoundingClientRect();
  const own = el && (el.matches("button, .c, .pick") && r.width >= 16 && r.height >= 12 && (r.width < 300 || el.matches(".selbtn")) || !row); // a dropdown pill is the source however wide
  // (a menu card's place and corners are kept too: the menu may be drawn again before its screen grows from it)
  const card = el && el.closest("#picker .pick");
  cardTap = el && !el.closest("#dlg") ? { el: own ? el : row, key: el.closest("[data-row]")?.dataset.row, cls: own && el !== row ? el.classList[0] : null, t: performance.now(), card: card ? { rect: card.getBoundingClientRect(), radius: getComputedStyle(card).borderRadius } : null } : null;
}, true);
// a press the system took over (a Back swipe from the screen's edge starts as a press on whatever is
// under the finger) is no tap: nothing grows from that button later
document.addEventListener("pointercancel", () => { cardTap = null; }, true);
const cssVar = n => getComputedStyle(document.documentElement).getPropertyValue(n).trim();
function cardRect(o) {
  if (!o) return null;
  let el = o.el;
  if (!el.isConnected && o.key) { const row = document.querySelector(`#list [data-row="${CSS.escape(o.key)}"]`); el = row && (o.cls && row.querySelector("." + CSS.escape(o.cls)) || row); }
  if (!el || !el.isConnected) return null;
  const r = el.getBoundingClientRect();
  return r.width > 4 && r.height > 4 ? r : null;
}
// [the part's frame, the popup's own frame] (page px are turned into the popup's px: the preview phone is scaled).
// Nov 24 round 2 (Max: "not very smooth or refined"): transform and opacity only, so the phone's compositor
// draws every frame (a moving clip was repainted each frame); the popup is scaled evenly, never squashed,
// from about the size of the part, centred on it.
function cardFrames(box, r) {
  const b = box.getBoundingClientRect(), k = b.width / box.offsetWidth || 1, w = box.offsetWidth || 1, h = box.offsetHeight || 1;
  // a long, flat part (a dropdown pill across the card) starts the popup no taller than about three times the
  // part: sized by its width, the popup began at 60% of its height around the pill and seemed to rise from the
  // bottom of the screen (Max, Dec 1: Post translation language)
  const s0 = Math.max(.12, Math.min(.6, Math.max(r.width / k / w, r.height / k / h), 3 * r.height / k / h));
  const dx = (r.left + r.width / 2 - b.left - b.width / 2) / k, dy = (r.top + r.height / 2 - b.top - b.height / 2) / k;
  return [{ transform: `translate(${dx.toFixed(1)}px, ${dy.toFixed(1)}px) scale(${s0.toFixed(3)})` }, { transform: "translate(0px, 0px) scale(1)" }];
}
function cardStop() {
  const a = cardAnim; cardAnim = null; if (a) a.cancel();
  $("dlg").classList.remove("closing"); $("dlgBox").style.transition = "";
}
// the CSS transition is held while the frames play: a running transition would win over them
function cardPlay(frames, o, done) {
  const box = $("dlgBox"); box.style.transition = "none";
  const a = cardAnim = box.animate(frames, o);
  a.onfinish = () => { if (cardAnim !== a) return; cardAnim = null; box.style.transition = ""; if (done) done(); };
}
// What a dialog does when it is left without one of its buttons (the scrim, Back, Escape, or another dialog
// taking its place): a question that was asked before a change counts as answered "no" (confirmChange).
let dlgOnClose = null;
function setDlgOnClose(v) { return (dlgOnClose = v); } // set from another file
function dlgLeft() { const f = dlgOnClose; dlgOnClose = null; if (f) f(); }
// o.low: the dialog sits under the preview, which stays in view and undimmed (the colour picker: the colour is
// followed in the preview while it is picked)
function openDialog(html, o = {}) {
  dlgLeft();
  const dlg = $("dlg"), box = $("dlgBox"), was = dlg.classList.contains("open");
  dlg.classList.toggle("low", !!o.low);
  if (o.low) {
    // the preview above the list: the dialog under it; the preview beside the list (wide layouts): over the list's column
    const D = dlg.getBoundingClientRect(), S = $("stick").getBoundingClientRect(), L = $("list").getBoundingClientRect(), k = D.height / (dlg.offsetHeight || 1) || 1, side = L.left >= S.right - 1;
    dlg._lowTop = side ? 0 : Math.max(0, Math.round((S.bottom - D.top) / k)); dlg.style.setProperty("--dlg-top", dlg._lowTop + "px");
    dlg.style.setProperty("--dlg-left", side ? Math.max(0, Math.round((L.left - D.left) / k)) + "px" : "0px");
  }
  let r = null;
  if (!was) {
    cardStop();
    cardOrigin = cardTap && performance.now() - cardTap.t < 1500 ? cardTap : null; cardTap = null;
    r = !GLIDE_REDUCED.matches && cardRect(cardOrigin);
    if (r) box.style.transition = "none"; // measured at its open size, not mid-transition
  }
  paint(box, html); dlg.classList.add("open"); box._openT = performance.now(); dlg._kbp = o.low && o.typing ? kbPredict() : 0; if (o.low) lowFit(); glassSample();
  if (r) { const [from, to] = cardFrames(box, r); cardPlay([{ ...from, opacity: 0 }, { offset: .25, opacity: 1 }, { ...to, opacity: 1 }], { duration: DLG_OPEN_MS, easing: cssVar("--spring") || "ease-out" }); }
  setTimeout(() => { if (!box.contains(document.activeElement)) box.querySelector("button")?.focus(); }, 50); // (a field that took the keyboard keeps it: typeNow)
}
// A low dialog with too little room under the preview (a tall preview, a short screen): its colour square gives
// up height first (list.css), then it rises over the preview's lower part until all of it fits, instead of
// opening with its buttons cut off (Max, Dec 2: "make the boxes/pop up adjust correctly based on space")
// It also ends on the keyboard's top edge while the keyboard is up (the colour's hex box; a browser's keyboard
// covers the page instead of shrinking it) and goes back down when it goes.
function lowFit() {
  const dlg = $("dlg"), box = $("dlgBox"), top = dlg._lowTop || 0, D = dlg.getBoundingClientRect(), k = D.height / (dlg.offsetHeight || 1) || 1;
  const vv = window.visualViewport, kb = Math.max(vv ? Math.max(0, Math.round((D.bottom - vv.offsetTop - vv.height) / k)) : 0, Math.round((dlg._kbp || 0) / k));
  dlg.style.setProperty("--dlg-kb", kb + "px"); dlg.style.setProperty("--dlg-top", top + "px"); dlg.style.setProperty("--dlg-dim", top + "px");
  const over = box.scrollHeight - box.clientHeight;
  if (over > 0 && top > 0) dlg.style.setProperty("--dlg-top", Math.max(0, Math.round(top - over)) + "px");
}
function closeDialog() {
  const dlg = $("dlg"), box = $("dlgBox");
  if (!dlg.classList.contains("open")) return;
  dlgLeft();
  cardStop(); // measured at its open place, not mid-spring
  const r = !GLIDE_REDUCED.matches && cardRect(cardOrigin), f = r && cardFrames(box, r);
  cardOrigin = null;
  dlg.classList.remove("open");
  if (!f) return;
  dlg.classList.add("closing"); // stays visible while it shrinks back (taps already go through)
  cardPlay([{ ...f[1], opacity: 1 }, { offset: .55, opacity: .85 }, { ...f[0], opacity: 0 }], { duration: DLG_CLOSE_MS, easing: "cubic-bezier(.4, 0, .2, 1)" }, () => dlg.classList.remove("closing"));
}
// The same grow-from-the-button motion for every other popup (Max, Nov 25: the Reset dialog's popup is
// perfect, give it to every popup menu): the screen menu from the button that opened it, the preview's
// tray of buttons that are off from its pill. open: it grows out of src; closing: it shrinks back into src.
// Transform and opacity only, the dialogs' timing and spring; the popup's own CSS transition is held.
function popFrom(el, src, open, done, spring = "--spring") {
  const r = !GLIDE_REDUCED.matches && el && el.isConnected && src && src.isConnected && src.getBoundingClientRect();
  if (!r || r.width < 4 || r.height < 4) { if (done) done(); return null; }
  // one motion per popup (motion.js): a pop still running hands over where it is now, and the new one is
  // measured once it has stopped
  const a = el._pop = motion.play(el, "pop", () => {
    el.style.transition = "none"; el.style.transformOrigin = "50% 50%"; // cardFrames scales about the middle
    const [from, to] = cardFrames(el, r);
    return open ? [{ ...from, opacity: 0 }, { offset: .25, opacity: 1 }, { ...to, opacity: 1 }] : [{ ...to, opacity: 1 }, { offset: .55, opacity: .85 }, { ...from, opacity: 0 }];
  }, { duration: open ? DLG_OPEN_MS : DLG_CLOSE_MS, easing: open ? cssVar(spring) || cssVar("--spring") || "ease-out" : "cubic-bezier(.4, 0, .2, 1)" });
  const reset = () => { el._pop = null; el.style.transition = el.style.transformOrigin = ""; };
  a.onfinish = () => { if (el._pop !== a) return; reset(); if (done) done(); };
  a.oncancel = () => { if (el._pop === a) reset(); };
  return a;
}
// Changes that only apply after YouTube restarts (Max, Nov 20). Values are saved as soon as they are
// changed; leaving asks what to do with these: restart now, keep them for later, or reset them to the
// values YouTube runs with. Opening the editor again with some still waiting asks the same in reverse.
// leaveHost holds what each answer does: the web demo's versions here, the in-app editor's in app-post.js.
const pendingList = keys => `<ul>${keys.map(k => `<li>${esc(shownTitle(k))}</li>`).join("")}</ul>`;
const nSettings = n => `${n} setting${n > 1 ? "s" : ""}`;
const leaveHost = {
  restart() { $("restarting").classList.add("on"); setTimeout(() => { setBaseline({ ...state }); storeBaseline(); savedPending(null); renderBar(); $("restarting").classList.remove("on"); snack("YouTube restarted. All changes are applied."); }, 1400); },
  saveForLater() { savedPending(pendingRestart()); webLeave("Saved. They apply the next time YouTube restarts"); },
  reset(leaving) { for (const k of pendingRestart()) setPref(k, baseline[k]); savedPending(null); commit(); if (leaving) webLeave("Changes reset"); else snack("Changes reset"); },
};
function webLeave(msg) {
  const app = $("app"); app.classList.remove("exitflash"); void app.offsetWidth; app.classList.add("exitflash");
  setTimeout(() => snack(`${msg} (demo: the editor reopens)`), 350);
}
function savedPending(keys) { try { if (keys && keys.length) localStorage.setItem(LS + "-pending", JSON.stringify(keys)); else localStorage.removeItem(LS + "-pending"); } catch { /* storage unavailable */ } }
function resetConfirm(n, leaving, back) {
  openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Reset these changes?</h2>
    <p>${nSettings(n)} go${n > 1 ? "" : "es"} back to the value${n > 1 ? "s" : ""} YouTube is running with now.</p>
    <div class="acts"><button class="dbtn primary neg" id="dReset">Reset</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  $("dReset").onclick = () => { closeDialog(); leaveHost.reset(leaving); };
  $("dBack").onclick = back;
}
// leaving the editor
function restartDialog() {
  const keys = pendingRestart();
  openDialog(`<div class="di">${I("restart")}</div><h2 id="dlgTitle">Restart to apply</h2>
    <p>${nSettings(keys.length)} only take${keys.length > 1 ? "" : "s"} effect after YouTube restarts. They are saved.</p>
    ${pendingList(keys)}
    <div class="acts"><button class="dbtn primary" id="dRestart">Restart now</button><button class="dbtn tonal" id="dLater">Save for later</button><button class="dbtn text neg" id="dReset">Reset changes</button></div>`);
  $("dRestart").onclick = () => { closeDialog(); leaveHost.restart(); };
  $("dLater").onclick = () => { closeDialog(); leaveHost.saveForLater(); };
  $("dReset").onclick = () => resetConfirm(keys.length, true, restartDialog);
}
// opening the editor with changes saved earlier that still wait for a restart
// (saved: the keys the app kept from the last visit; the App view stand-in has no live values, so it
// can only list those)
function pendingDialog(saved = []) {
  const now = pendingRestart(), keys = now.length ? now : saved.filter(k => PREF[k]); if (!keys.length) return;
  openDialog(`<div class="di">${I("restart")}</div><h2 id="dlgTitle">Changes not applied yet</h2>
    <p>You saved ${nSettings(keys.length)} last time. YouTube hasn't restarted since, so ${keys.length > 1 ? "they aren't" : "it isn't"} applied yet.</p>
    ${pendingList(keys)}
    <div class="acts"><button class="dbtn primary" id="dRestart">Apply and restart</button><button class="dbtn tonal" id="dGo">Continue changes</button><button class="dbtn text neg" id="dReset">Reset changes</button></div>`);
  $("dRestart").onclick = () => { closeDialog(); leaveHost.restart(); };
  $("dGo").onclick = closeDialog;
  $("dReset").onclick = () => resetConfirm(keys.length, false, () => pendingDialog(saved));
}
// The menu's three-way toggles: one thumb slides to the picked option (Max, Nov 22). The picker
// is drawn again on every change, so the thumb starts from where the old one was (seg3From) and glides.
// Picking a Settings list design opens a sample of it in a popup (Max, Nov 23 PM: the sample under the
// toggle showed all the time; it now shows when the design is picked, says what it is, and closes with
// OK). A real card of the list drawn in the picked design: two settings, so a switch and a choice both
// show; it is drawn by rowHTML itself, so it always matches the list. It doesn't react to taps.
const DESIGN_SAMPLE = ["morphe_hide_cast_button", "morphe_hide_autoplay_button"];
// Two designs (Max, Dec 4): the press-and-hold "Morphe" design (Shown / Hidden chips) is gone, and the switch
// design took its name, since Morphe's own settings are plain switches. Its id stays "toggles", so saved
// choices keep working; a saved "classic" opens as it (boot.js).
const LIST_DESIGNS = [["toggles", "Morphe"], ["clean", "Clean"]];
const SEG3_KEEP = ["Morphe", "Switches", "Clean"]; // the three choices Settings design had: its length stays theirs (placeSeg3)
function designPreview() {
  const ks = DESIGN_SAMPLE.filter(k => PREF[k] && inVersion(k));
  if (!ks.length) return "";
  let rows = ks.map(k => rowHTML(k, true)).join("");
  rows = rows.replace(/\s(data-row|data-k|data-also|data-set|data-sw|tabindex|data-kidtoggle|data-goto)="[^"]*"/g, "").replace(/\b(sel|dis|peek)\b(?=[^"]*")/g, "");
  return `<div class="dprev" aria-hidden="true" inert><div class="group">${rows}</div></div>`;
}
function designPopup() {
  const name = (LIST_DESIGNS.find(([id]) => id === design) || [, design])[1], sample = designPreview();
  if (!sample) return;
  openDialog(`<div class="di">${I("list")}</div><h2 id="dlgTitle">${esc(name)} list design</h2>
    <p>A sample of how settings look in the list with this design. These two are examples only and can't be changed here.</p>
    ${sample}
    <div class="acts"><button class="dbtn primary" id="dOk">OK</button></div>`);
  $("dOk").onclick = closeDialog;
}
// Every three-way toggle in the menu (UI design, Settings list design) works the same way.
// off: choices this device can't use, drawn greyed out; tapping one says why instead of picking it
const seg3 = (label, attr, opts, cur, off = []) => `<div class="seg3" role="radiogroup" aria-label="${label}" data-seg="${attr}"><i class="seg3-th"></i>${opts.map(([id, t]) => `<button role="radio" data-${attr}="${id}" aria-checked="${cur === id}"${off.includes(id) ? ' aria-disabled="true"' : ""}>${t}</button>`).join("")}</div>`;
let seg3From = {};
// only: the toggle that was tapped. The others keep still: a glide from where they already are still plays the Glass
// design's liquid press on them (Max, Dec 4: switching Settings or UI design in Glass, both toggles reacted)
function seg3Snap(root = $("pickGrid"), only = null) { root.querySelectorAll(".seg3.th").forEach(seg => { if (only && seg !== only) return; const th = seg.querySelector(".seg3-th"), now = glideNow(seg); seg3From[seg.dataset.seg] = now ? [now.x, now.w] : [th.offsetLeft, th.offsetWidth]; glideStop(seg); }); }
let seg3Ruler = null;
function seg3KeepWidth(seg) {
  const b = seg.querySelector("button"); if (!b) return 0;
  const bs = getComputedStyle(b), ss = getComputedStyle(seg), px = v => parseFloat(v) || 0;
  const cx = (seg3Ruler ||= document.createElement("canvas").getContext("2d")); cx.font = bs.font; cx.letterSpacing = bs.letterSpacing;
  return SEG3_KEEP.reduce((w, n) => w + cx.measureText(n).width + px(bs.paddingLeft) + px(bs.paddingRight) + px(bs.borderLeftWidth) + px(bs.borderRightWidth), 0)
    + px(ss.paddingLeft) + px(ss.paddingRight) + px(ss.borderLeftWidth) + px(ss.borderRightWidth);
}
function placeSeg3(root = $("pickGrid")) {
  // UI design and Settings design: one length for both three-way toggles, the longer one's (Max, Nov 30)
  // Settings design lost its third choice on Dec 4; Max: the toggles keep their length, for symmetry. So the
  // length is also never under that of the three choices it had (SEG3_KEEP, measured as text in the buttons' own
  // font and padding, so nothing is added to the menu to measure it).
  const twins = [...root.querySelectorAll(".themerow.uirow .seg3")];
  if (twins.length > 1 && twins[0].offsetWidth) {
    twins.forEach(t => { t.style.width = ""; });
    const w = Math.max(Math.round(seg3KeepWidth(twins[0])), ...twins.map(t => t.offsetWidth));
    twins.forEach(t => { t.style.width = Math.ceil(w) + "px"; });
  }
  root.querySelectorAll(".seg3").forEach(seg => {
    const th = seg.querySelector(".seg3-th"), on = seg.querySelector('[aria-checked="true"]');
    if (!th || !on || !on.offsetWidth) return; // hidden: the picked button keeps its own fill (CSS)
    let to = [on.offsetLeft, on.offsetWidth], from = seg3From[seg.dataset.seg]; delete seg3From[seg.dataset.seg];
    if (from && Math.abs(from[0] - to[0]) < 1 && Math.abs(from[1] - to[1]) < 1) from = null; // its thumb stays: no glide, no glass
    seg.classList.add("th"); // shown first, so its starting place is drawn and the move animates
    th.style.transition = "none"; th.style.left = to[0] + "px"; th.style.width = to[1] + "px";
    if (from) { const cs = getComputedStyle(th), y = th.offsetTop, h = th.offsetHeight; glideRun(seg, { x: from[0], y, w: from[1], h }, { x: to[0], y, w: to[1], h }, { bg: cs.backgroundColor, rim: cs.boxShadow, paint: fillPaint(cs), radius: parseFloat(cs.borderTopLeftRadius) || 0, z: -1 }); }
    requestAnimationFrame(() => { th.style.transition = ""; });
  });
}
function storeBaseline() { try { localStorage.setItem(LS + "-baseline", JSON.stringify(baseline)); } catch { /* storage unavailable */ } }
// with the search bar open, the back arrow closes search (like its cross), it doesn't leave the editor;
// this runs before any other handler of the arrow, the in-app one too
$("btnBack").addEventListener("click", e => { if (searching) { e.stopImmediatePropagation(); e.preventDefault(); $("qClose").click(); } }, true);
$("btnBack").onclick = () => {
  // web frame: the menu's bar has no room for the screen pill beside Disable redesign (base.css), so the
  // arrow puts the menu away first, as the pill did; the app's menu is its own page and Back leaves it
  if (pickerOpen && !document.documentElement.classList.contains("inapp")) return setPicker(false);
  if (pendingRestart().length) return restartDialog();
  webLeave("Back to Morphe settings");
};
// Morphe's own dialog texts in the editor's dialogs: paragraphs, and lines that start with a bullet as a list.
function dialogBody(t) {
  const out = []; let items = [];
  const flush = () => { if (items.length) { out.push(`<ul>${items.map(i => `<li>${esc(i)}</li>`).join("")}</ul>`); items = []; } };
  for (const l of String(t ?? "").split("\n")) { const m = /^\s*[\u2022\u00b7]\s*(.*)$/.exec(l); if (m) items.push(m[1]); else { flush(); if (l.trim()) out.push(`<p>${esc(l.trim())}</p>`); } }
  flush(); return out.join("");
}
// Some settings ask before they leave their default (Morphe's userDialogMessage: Spoof video streams, Change
// form factor, the launcher icon...). Morphe shows its own dialog for that, a plain box in the phone's colours;
// in the app the editor showed Android's (Max, Nov 28: every such box should follow the redesign). The question
// is asked here, in the editor's dialog and with Morphe's text, before the change is drawn or saved: OK goes on
// with it, anything else puts the value back. confirmedKeys: changes already confirmed here, so the app saves
// them without asking a second time (app-post.js). Returns true while it is asking.
const confirmedKeys = new Set();
function confirmChange(k, before, go) {
  const p = PREF[k];
  if (!p || !p.dialog || sameVal(state[k], defaults[k]) || sameVal(state[k], before)) return false;
  openDialog(`<h2 id="dlgTitle">${esc(window.__confirmTitle || "Do you wish to proceed?")}</h2><div class="dbody">${dialogBody(p.dialog)}</div>
    <div class="acts"><button class="dbtn primary" data-dlg-ok>OK</button><button class="dbtn tonal" data-dlg-cancel>Cancel</button></div>`);
  const box = $("dlgBox"); box.onclick = box.onchange = null; box.dataset.confirm = k;
  dlgOnClose = () => { delete box.dataset.confirm; setPref(k, before); changedPrefs.delete(k); commit(); };
  box.querySelector("[data-dlg-cancel]").onclick = closeDialog;
  box.querySelector("[data-dlg-ok]").onclick = () => { dlgOnClose = null; delete box.dataset.confirm; closeDialog(); confirmedKeys.add(k); go(); };
  return true;
}
// The question waits until the card is left (Max, Dec 2, App icon: "the toggles only trigger the warning window if
// the user a) leaves the card/changes tab or b) taps on another setting card ... this avoids the spam while the user
// is deciding"; for every setting Morphe asks about). A choice is drawn and kept on the card at once; the question
// comes when another card is selected, the screen changes, the menu opens or the editor is left, about the value the
// card ends on, and only if that still needs it (back on the default, or on the value it had, asks nothing). OK
// keeps it, anything else puts back the value the card had before. In the app the value reaches Morphe only once it
// is confirmed (heldKeys: app-post.js keeps it back meanwhile, so Morphe asks nothing of its own).
let warnHeld = null;
const heldKeys = new Set();
function holdWarning(k, before, card = k) {
  const p = PREF[k]; if (!p || !p.dialog) return false;
  if (warnHeld && warnHeld.k !== k) flushWarning();
  const from = warnHeld && warnHeld.k === k ? warnHeld.before : before;
  if (sameVal(state[k], defaults[k]) || sameVal(state[k], from)) {
    // back where Morphe still is (it never got the held value): nothing to send; on the default: sent, Morphe asks nothing
    if (warnHeld && warnHeld.k === k) { warnHeld = null; heldKeys.delete(k); if (sameVal(state[k], from)) changedPrefs.delete(k); }
    return false;
  }
  warnHeld = { k, before: from, card }; heldKeys.add(k); return true;
}
// Asks the held question, if any; then() runs once it is answered OK. Returns true while it is asking.
function flushWarning(then) {
  const w = warnHeld; if (!w) return false;
  warnHeld = null;
  const { k, before } = w;
  // (still held while it asks: nothing reaches Morphe until OK)
  if (!confirmChange(k, before, () => { heldKeys.delete(k); changedPrefs.add(k); commit(); if (then) then(); })) { heldKeys.delete(k); changedPrefs.add(k); commit(); return false; }
  const back = dlgOnClose; dlgOnClose = () => { heldKeys.delete(k); back(); };
  return true;
}
const warnCard = () => warnHeld && warnHeld.card, heldWarnKey = () => warnHeld && warnHeld.k;
// Settings from other screens changed through the popup count as part of this screen for Reset.
const borrowed = {};
// Every setting it still needs is in the popup, in the order Morphe's rule names them (Max, Dec 2, round 14: Glass
// miniplayer's popup offered only the glass navigation bar; Minimal or Minimal 2 in Miniplayer type comes first).
function borrowPopup(k, target) {
  const un = parentsOk(k) || !classicParentsOk(k) ? [] : unmetClauses(k);
  const keys = [...new Set([...un.flatMap(c => [...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1])), target])].filter(x => PREF[x] && inVersion(x) && x !== k);
  if (!keys.includes(target)) keys.push(target);
  const rows = () => keys.map(x => rowHTML(x, false).replace('class="row', 'class="row inpop')).join("");
  const sec = SECTIONS.find(z => z.id === sectionOf(target)), p = PREF[target];
  const where = [p.screenTitle, p.subScreenTitle].filter(Boolean).join(" › ");
  openDialog(`<h2 id="dlgTitle">${esc(keys.length > 1 ? shownTitle(k) : shownTitle(target))}</h2>
    <p class="dlgwhere">${keys.length > 1 ? `Needs ${keys.map(x => `<b>${esc(shownTitle(x))}</b>`).join(" and ")}.` : `Lives on the <b>${esc(sec ? sec.title : "Miscellaneous")}</b> screen${where ? ` · in Morphe: ${esc(where)}` : ""}. “${esc(shownTitle(k))}” needs it.`}</p>
    <div class="dlglist">${rows()}</div>
    <div class="acts"><button class="dbtn tonal" id="dDone">Done</button></div>`);
  const box = $("dlgBox");
  const was = {}; keys.forEach(x => { was[x] = state[x]; });
  const after = (x, sure) => {
    if (sure !== true && confirmChange(x, was[x], () => after(x, true))) return; // asks first (the question takes the popup's place)
    if (sectionOf(x) !== section) (borrowed[section] = borrowed[section] || new Set()).add(x);
    const r = box.querySelector(".dlglist"); if (r) r.innerHTML = rows();
    commit();
    if (parentsOk(k)) setTimeout(() => { closeDialog(); const row = document.querySelector(`[data-row="${k}"]`); if (row) { scrollRowIntoView(k); unlockFx(row); } select(k); }, 350);
  };
  box.onclick = e => {
    if (e.target.id === "dDone") return closeDialog();
    const sw = e.target.closest("[data-sw]"), opt = e.target.closest("button.opt[data-set]");
    if (sw && keys.includes(sw.dataset.sw)) { const x = sw.dataset.sw; ensureMod(); was[x] = state[x]; setPref(x, !state[x]); after(x); }
    else if (opt && keys.includes(opt.dataset.set)) { const x = opt.dataset.set; ensureMod(); was[x] = state[x]; optSnap(opt); setPref(x, coerce(x, opt.dataset.val)); after(x); optGlide(); }
  };
  box.onchange = e => { const t = e.target, x = t.dataset && t.dataset.set; if (!x || !keys.includes(x)) return; ensureMod(); was[x] = state[x]; setPref(x, t.type === "range" || t.type === "number" ? Number(t.value) : coerce(x, t.value)); after(x); };
}
// Reset sits next to search and asks whether to reset this preview's screen or every setting.
const changedKeys = keys => keys.filter(k => JSON.stringify(state[k]) !== JSON.stringify(defaults[k]));
const screenChanges = () => changedKeys([...new Set([...sectionKeys(), ...(borrowed[section] || [])])]);
const allChanges = () => changedKeys(Object.keys(PREF));
function doReset(keys, all, label) {
  if (!keys.length) return;
  const before = {}; keys.forEach(k => { before[k] = state[k]; setPref(k, defaults[k]); });
  const lent = all ? { ...borrowed } : { [section]: borrowed[section] };
  if (all) Object.keys(borrowed).forEach(x => delete borrowed[x]); else delete borrowed[section];
  commit(); snack(`Reset ${keys.length} setting${keys.length > 1 ? "s" : ""} ${label}`, () => { setPrefs(before); Object.entries(lent).forEach(([x, v]) => { if (v) borrowed[x] = v; }); commit(); });
}
$("btnReset").onclick = () => {
  const scr = screenChanges(), all = allChanges(), name = SECTIONS.find(x => x.id === section)?.title || "this screen";
  if (!all.length) return; // nothing to reset: no popup, nothing happens (it is greyed out too)
  const n = x => `${x} change${x === 1 ? "" : "s"}`;
  openDialog(`<h2 id="dlgTitle">Reset settings?</h2><p>Put settings back to Morphe's defaults.</p>
    <div class="choice"><button data-reset="screen" ${scr.length ? "" : "disabled"}><span>Only ${esc(name)}</span><small>${n(scr.length)}</small></button>
    <button data-reset="all"><span>Everything</span><small>${n(all.length)}</small></button></div>
    <div class="acts"><button class="dbtn tonal" id="dCancel">Cancel</button></div>`);
  $("dlgBox").onclick = e => {
    const b = e.target.closest("[data-reset]");
    if (e.target.id === "dCancel") return closeDialog();
    if (!b || b.disabled) return;
    closeDialog();
    if (b.dataset.reset === "all") doReset(allChanges(), true, "everywhere"); else doReset(screenChanges(), false, `on ${name}`);
  };
};
// hide the top bar while scrolling down, show it again on the way up
var progScrollUntil = 0;
function setProgScrollUntil(v) { return (progScrollUntil = v); } // set from another file
// Tablets and desktops have room to spare, so there the bar always stays (phone portrait and
// landscape still hide it). Based on the app's own size, so the in-app WebView follows the device.
const barStays = () => { const a = $("app"); return a.clientWidth >= 600 && a.clientHeight >= 600; };
window.addEventListener("resize", () => { if (barStays()) $("app").classList.remove("barhidden"); });
// crossing the tablet size changes which settings Morphe offers or that do anything (offDevice): rebuild the lists then
{ let wasTab = null; window.addEventListener("resize", () => { const t = previewIsTablet(); if (wasTab !== null && t !== wasTab) { buildMembers(); renderBar(); renderList(); renderInspector(); } wasTab = t; }); }
// the editor sits one bar lower than the top (see .app > .editor): keep --abh at the bar's real height
{ const bar = document.querySelector(".appbar"); if (bar && window.ResizeObserver) new ResizeObserver(() => $("app").style.setProperty("--abh", bar.offsetHeight + "px")).observe(bar); }
{
  let lastY = 0, acc = 0, barMoveUntil = 0;
  // Nov 24 (Max: after Show on Mute button the top bar stayed hidden at the top of the list; only a small
  // scroll down and up again brought it back): a hidden bar at the top, or over a list too short to
  // scroll past it, is never right. Scrolls that came during a jump, a hold or the bar's own move were
  // ignored, and once the list sits at its top no scroll can come any more (pulling past the end only
  // stretches it), so the bar stayed hidden. barCheck brings it back from any of those, on every screen:
  // at every scroll (before anything is ignored), when a scroll or fling ends, when a finger lifts and
  // when the list changes size.
  const barCheck = () => {
    const sc = $("scroller"), app = $("app"); if (!app.classList.contains("barhidden") || window.vEditing) return; // typing a value keeps it hidden
    const bar = document.querySelector(".appbar"), abh = bar ? bar.offsetHeight : 56;
    if (sc.scrollTop < 8 || sc.scrollHeight - sc.clientHeight <= abh + 24) { app.classList.remove("barhidden"); acc = 0; barMoveUntil = performance.now() + 320; }
  };
  window.barCheck = barCheck;
  $("scroller").addEventListener("scrollend", barCheck, { passive: true });
  ["pointerup", "pointercancel", "touchend", "touchcancel"].forEach(t => document.addEventListener(t, () => { barCheck(); setTimeout(barCheck, 360); }, { passive: true, capture: true }));
  if (window.ResizeObserver) new ResizeObserver(() => requestAnimationFrame(barCheck)).observe($("content"));
  // A text field's caret is drawn by the phone above everything: a focused field scrolled up under the
  // pinned preview showed its blinking caret over the preview (Max, Nov 25). Its caret is hidden while
  // the field is under the preview (or the top bar), and comes back when it scrolls out again.
  const caretCheck = () => {
    const f = document.activeElement;
    if (!f || !f.matches || !f.matches("#list input, #list textarea")) return;
    if (f.closest(".typing7")) { f.classList.remove("caretoff"); return; } // (its card is lifted over the preview while you type, press.js)
    const r = f.getBoundingClientRect(), sr = $("stick")?.getBoundingClientRect();
    // the preview covers the field only where they share columns (beside the list in landscape, it doesn't)
    const over = sr && sr.left < r.right && sr.right > r.left ? sr.bottom : 0, cover = Math.max(over, $("scroller").getBoundingClientRect().top);
    f.classList.toggle("caretoff", r.top < cover - 2 || r.bottom > innerHeight);
  };
  window.caretCheck = caretCheck;
  document.addEventListener("focusin", caretCheck);
  document.addEventListener("focusout", e => e.target.classList && e.target.classList.remove("caretoff"));
  // The bar follows the way you scroll: d px of your own scrolling (down positive). Shared by the finger
  // (rubberBand hands over each of its moves, interactions.js) and wheels or trackpads (the scroll events).
  const barFollow = d => {
    const sc = $("scroller"), y = sc.scrollTop, app = $("app");
    if (window.vEditing) return;
    if (app.classList.contains("searching") || pickerOpen || barStays()) { if (app.classList.contains("barhidden")) app.classList.remove("barhidden"); acc = 0; return; } // (written only when it changes: see layout.js mc)
    // only your own scrolling moves the bar: jumps to a setting (and holds) leave it where it is
    if (performance.now() < progScrollUntil || press) { acc = 0; return; }
    acc = Math.sign(d) === Math.sign(acc) ? acc + d : d;
    const bar = document.querySelector(".appbar"), hid = app.classList.contains("barhidden");
    if (bar && !hid) app.style.setProperty("--abh", bar.offsetHeight + "px");
    const room = sc.scrollHeight - sc.clientHeight - y, abh = bar ? bar.offsetHeight : 56;
    let want = hid;
    if (y < 8) want = false;
    // hidden, the list grows by the bar's height: it must still scroll past the bar then, or barCheck brings it back
    else if (acc > 24 && room > abh + 24 && sc.scrollHeight - sc.clientHeight - abh > abh + 24) want = true;
    else if (acc < -24 && sc.__fromStage) want = false; // only from the preview (Max, Dec 2): scrolling up in the list leaves it hidden
    if (want !== hid) { app.classList.toggle("barhidden", want); acc = 0; barMoveUntil = performance.now() + 320; }
  };
  $("scroller").__barHidden = () => $("app").classList.contains("barhidden");
  $("scroller").__barShow = () => { const app = $("app"); if (!app.classList.contains("barhidden") || window.vEditing) return; app.classList.remove("barhidden"); acc = 0; barMoveUntil = performance.now() + 320; };
  // a wheel or trackpad over the preview counts as the preview's, as a finger there does
  $("scroller").addEventListener("wheel", e => { $("scroller").__fromStage = !!(e.target.closest && e.target.closest("#stick")); }, { passive: true, capture: true });
  // On a touch screen the list moves under the finger (and its fling) through rubberBand, which tells the bar
  // each move it makes, in the moment it makes it. Max saw the bar hide and come back on one swipe (Nov 25,
  // Miscellaneous; again Nov 26): the scroll events it read also carried the page's own adjustments (a card
  // above growing or shrinking, the end of the list coming closer) and those read as scrolling the other way.
  $("scroller").__ownMove = barFollow;
  $("scroller").addEventListener("scroll", () => {
    caretCheck();
    const sc = $("scroller"), y = sc.scrollTop, d = y - lastY; lastY = y;
    if (window.vEditing) return;
    barCheck();
    if (sc.__touchOwn) return; // the finger's moves come through __ownMove
    // Wheels and trackpads: the scroll events are all there is. Showing or hiding the bar resizes the
    // scroller; near the end of the list that moves the scroll position by itself, which read as scrolling
    // the other way and flipped the bar back, so scrolls during the bar's own move are ignored.
    if (performance.now() < barMoveUntil) { acc = 0; return; }
    barFollow(d);
  }, { passive: true });
}
$("dlg").addEventListener("click", e => { if (e.target.id === "dlg") closeDialog(); });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { listQuiet, growWaitArm, growRelease, renderBar, pickDirty, setPickLeaving, chooseCard, groupTogglePut,
  paintPicker, markTab, customOrder, setCustomOrder, applyOrder, groupOrder, setGroupOrder, pickSuppress, setPicker,
  stageHold, setStageHold, renderCount, stageStale, setStageStale, renderStage, hugWidth, sameVal, listNumeric,
  listJSON, listItems, lchPeek, setLchPeek, inlineSwOf, listChoose, listAdd, listRemove, listSet, needText,
  unmetClauses, blockerOf, availKeys, dependsOn, isNote, choiceDialog, textDialog, orderDialog, colCss, colorPop,
  runActionRow, FILE_PICK, slideLine, pickedFiles, lastOpen, peekKid, peekPar, setPeekKid, setPeekPar, collapsed,
  renderList, syncLocked, fitOpts, GLIDE_STYLES, glideStyle, setGlideStyle, GLIDE_REDUCED, afterGlides, glideStop,
  toggleGlide, modeButtons, pickSnap, pickGlide, optSnap, optGlide, unlockFx, searching, setQuery, setSearch,
  openResult, renderInspector, renderAll, commit, commitAnswer, pendingRestart, setCardTap, DLG_CLOSE_MS, DLG_OPEN_MS,
  cssVar, setDlgOnClose, openDialog, lowFit, closeDialog, popFrom, leaveHost, restartDialog, pendingDialog,
  LIST_DESIGNS, designPopup, seg3, seg3Snap, placeSeg3, dialogBody, confirmedKeys, heldKeys, holdWarning, flushWarning,
  warnCard, heldWarnKey, borrowed, borrowPopup, progScrollUntil, setProgScrollUntil, barStays };
expose({ listTouched: () => listTouched, cardOf: () => cardOf, listNote: () => listNote, fitLinesRaf: () => fitLinesRaf,
  listSeen: () => listSeen, SEL_FADE_MS: () => SEL_FADE_MS, selOut: () => selOut, selSeen: () => selSeen,
  listQuiet: () => listQuiet, cardKey: () => cardKey, srcKey: () => srcKey, lockedCard: () => lockedCard,
  growArm: () => growArm, growHeld: () => growHeld, growTrimAt: () => growTrimAt, growWaitArm: () => growWaitArm,
  growBelow: () => growBelow, growHold: () => growHold, growTrim: () => growTrim, growKeep: () => growKeep,
  growRelease: () => growRelease, paintList: () => paintList, secInfo: () => secInfo, renderBar: () => renderBar,
  pickDirty: () => pickDirty, pickLater: () => pickLater, pickLeaving: () => pickLeaving, PICK_QUIET: () => PICK_QUIET,
  paintPickerLater: () => paintPickerLater, setPickLeaving: () => setPickLeaving, menuChosen: () => menuChosen,
  chooseCard: () => chooseCard, markCurrent: () => markCurrent, groupToggle: () => groupToggle,
  groupTogglePut: () => groupTogglePut, paintPicker: () => paintPicker, ICON_INK: () => ICON_INK,
  inkOffset: () => inkOffset, centreIcons: () => centreIcons, screenMark: () => screenMark,
  NO_PREVIEW_OK: () => NO_PREVIEW_OK, ampBreak: () => ampBreak, markLast: () => markLast, DEV_WEB: () => DEV_WEB,
  tourKeys: () => tourKeys, tourAt: () => tourAt, tourGo: () => tourGo, tourLabel: () => tourLabel,
  tourOpen: () => tourOpen, renderTabs: () => renderTabs, markTab: () => markTab, customOrder: () => customOrder,
  morpheOrder: () => morpheOrder, setCustomOrder: () => setCustomOrder, computeMorpheOrder: () => computeMorpheOrder,
  applyOrder: () => applyOrder, groupOrder: () => groupOrder, setGroupOrder: () => setGroupOrder,
  orderedGroups: () => orderedGroups, pickDrag: () => pickDrag, pickSuppress: () => pickSuppress,
  pickSlot: () => pickSlot, pickMove: () => pickMove, pickFrame: () => pickFrame, endPickDrag: () => endPickDrag,
  pickFrom: () => pickFrom, setPicker: () => setPicker, MENU_ZOOM: () => MENU_ZOOM, GTS_MAX: () => GTS_MAX,
  GTS_MIN: () => GTS_MIN, fitMenu: () => fitMenu, FIT_WORDS: () => FIT_WORDS, MENU_ONE_LINE: () => MENU_ONE_LINE,
  fitCtx: () => fitCtx, fitWords: () => fitWords, fitRaf: () => fitRaf, fitMenuSoon: () => fitMenuSoon,
  stageHold: () => stageHold, setStageHold: () => setStageHold, renderCount: () => renderCount,
  stageStale: () => stageStale, setStageStale: () => setStageStale, SCENE_H: () => SCENE_H, ownHeight: () => ownHeight,
  renderStage: () => renderStage, FLY_ROW: () => FLY_ROW, FLY_MS: () => FLY_MS, flyTransition: () => flyTransition,
  FIXED_SEL: () => FIXED_SEL, fillFingers: () => fillFingers, markFixed: () => markFixed, MARGINS: () => MARGINS,
  hugComponents: () => hugComponents, hugsNarrow: () => hugsNarrow, hugWidth: () => hugWidth, sumHtml: () => sumHtml,
  SPOOF_FX: () => SPOOF_FX, DYN_SUMMARY: () => DYN_SUMMARY, summaryFor: () => summaryFor, capFirst: () => capFirst,
  PLAIN_WORDS: () => PLAIN_WORDS, warnApart: () => warnApart, plainWords: () => plainWords,
  listBullets: () => listBullets, dropTitleLead: () => dropTitleLead, YT_NEED_LINES: () => YT_NEED_LINES,
  ytNeedOut: () => ytNeedOut, normSum: () => normSum, namedKid: () => namedKid, typedLinesOut: () => typedLinesOut,
  cleanSum: () => cleanSum, FMT_FILL: () => FMT_FILL, fmtSum: () => fmtSum, RANGES: () => RANGES,
  sameVal: () => sameVal, controlFor: () => controlFor, LIST_MAX: () => LIST_MAX, wordLine: () => wordLine,
  isListBox: () => isListBox, listNumeric: () => listNumeric, listJSON: () => listJSON, jsonEntries: () => jsonEntries,
  listItems: () => listItems, lchPeek: () => lchPeek, setLchPeek: () => setLchPeek, lchOff: () => lchOff,
  LIST_NAMES: () => LIST_NAMES, LIST_SWITCHES: () => LIST_SWITCHES, sameParents: () => sameParents,
  inlineSwOf: () => inlineSwOf, listNames: () => listNames, listChoices: () => listChoices,
  listChoose: () => listChoose, listBox: () => listBox, listFlip: () => listFlip, listNope: () => listNope,
  WHOLE_WORDS: () => WHOLE_WORDS, KW_LIST: () => KW_LIST, wwWanted: () => wwWanted, wwQuoted: () => wwQuoted,
  wholeWordsOn: () => wholeWordsOn, setWholeWords: () => setWholeWords, wwToggle: () => wwToggle,
  listAdd: () => listAdd, channelIdIn: () => channelIdIn, listAdd0: () => listAdd0, listRemove: () => listRemove,
  listRemove0: () => listRemove0, listSet: () => listSet, whereOf: () => whereOf, entryLabelOf: () => entryLabelOf,
  shortNeed: () => shortNeed, partLine: () => partLine, needText: () => needText,
  editorRuleUnmet: () => editorRuleUnmet, splitAnd: () => splitAnd, unmetClauses: () => unmetClauses,
  clauseText: () => clauseText, blockerOf: () => blockerOf, NEEDS_SAID: () => NEEDS_SAID, plainT: () => plainT,
  namedIn: () => namedIn, availKeys: () => availKeys, dependsOn: () => dependsOn, borrowedParent: () => borrowedParent,
  ACTION_ROWS: () => ACTION_ROWS, NOTE_KEY: () => NOTE_KEY, isNote: () => isNote, NOTE_CARD: () => NOTE_CARD,
  IE_KINDS: () => IE_KINDS, ieKeys: () => ieKeys, exportText: () => exportText, importText: () => importText,
  SEL_ENTS: () => SEL_ENTS, choiceDialog: () => choiceDialog, resetGuard: () => resetGuard,
  drawsPicture: () => drawsPicture, textDialog: () => textDialog, MF_FOUND: () => MF_FOUND, MF_LIST: () => MF_LIST,
  MF_SAMPLE: () => MF_SAMPLE, menuFilterRows: () => menuFilterRows, menuFilterDialog: () => menuFilterDialog,
  orderDialog: () => orderDialog, slideFrom: () => slideFrom, dragSort: () => dragSort, isColor: () => isColor,
  colCss: () => colCss, hsv2rgb: () => hsv2rgb, rgb2hsv: () => rgb2hsv, hex2: () => hex2, colorPop: () => colorPop,
  importExportDialog: () => importExportDialog, SERIES_KEYS: () => SERIES_KEYS, seriesSetting: () => seriesSetting,
  seriesBackupDialog: () => seriesBackupDialog, seriesCompletionDialog: () => seriesCompletionDialog,
  actionFor: () => actionFor, runActionRow: () => runActionRow, LINK_PAGES: () => LINK_PAGES, TAP_LINK: () => TAP_LINK,
  linkFor: () => linkFor, deepKidPill: () => deepKidPill, peeking: () => peeking, kidBtnHTML: () => kidBtnHTML,
  kidLock: () => kidLock, COMPACT_MIN: () => COMPACT_MIN, lastWord: () => lastWord, compactWord: () => compactWord,
  dropWord: () => dropWord, withWord: () => withWord, AREAS: () => AREAS, AREA_WORDS: () => AREA_WORDS,
  areaTitle: () => areaTitle, FAMILY: () => FAMILY, AREA_BOX: () => AREA_BOX, AREA_OVER: () => AREA_OVER,
  boxable: () => boxable, gatherAreas: () => gatherAreas, soloLast: () => soloLast, areaCard: () => areaCard,
  FILE_PICK: () => FILE_PICK, FIT_LINE: () => FIT_LINE, overflows: () => overflows, PACK_COLS: () => PACK_COLS,
  packCols: () => packCols, TWO_COLS: () => TWO_COLS, packTry: () => packTry, packBullets: () => packBullets,
  fitLines: () => fitLines, LOCK_EDGE: () => LOCK_EDGE, fitLocks: () => fitLocks, TITLE_GAP: () => TITLE_GAP,
  FIT_TITLE: () => FIT_TITLE, titlePill: () => titlePill, titleSet: () => titleSet,
  titlePillPlace: () => titlePillPlace, LENS_NODES: () => LENS_NODES, titleInk: () => titleInk,
  titleClear: () => titleClear, titleFits: () => titleFits, titleSig: () => titleSig, titleUse: () => titleUse,
  fitTitles: () => fitTitles, titleTokens: () => titleTokens, titleWords: () => titleWords, REFLOW_MS: () => REFLOW_MS,
  titleReflow: () => titleReflow, MQ_FADE: () => MQ_FADE, mqLast: () => mqLast, slideLine: () => slideLine,
  resumeSlide: () => resumeSlide, rowTitle: () => rowTitle, soleList: () => soleList, lresetHTML: () => lresetHTML,
  rowHTML: () => rowHTML, twinTitled: () => twinTitled, OVER_AWAY: () => OVER_AWAY, subTwins: () => subTwins,
  subTwinsOf: () => subTwinsOf, subTwin: () => subTwin, overRaw: () => overRaw, overOf: () => overOf,
  shareCards: () => shareCards, ttlHTML: () => ttlHTML, posCache: () => posCache, SCREEN_TOP: () => SCREEN_TOP,
  LAYOUT: () => LAYOUT, stagePositions: () => stagePositions, SAME_SLOT: () => SAME_SLOT, byPosition: () => byPosition,
  RELATED: () => RELATED, relate: () => relate, NEXT_TO: () => NEXT_TO, keepTogether: () => keepTogether,
  condOf: () => condOf, alike: () => alike, placeDependents: () => placeDependents, swKey: () => swKey,
  lastVis: () => lastVis, pickedFiles: () => pickedFiles, KID_TURN_MS: () => KID_TURN_MS,
  foldingKids: () => foldingKids, peekKid: () => peekKid, peekPar: () => peekPar, lastOpen: () => lastOpen,
  lastDis: () => lastDis, setPeekKid: () => setPeekKid, setPeekPar: () => setPeekPar, collapsed: () => collapsed,
  byPlaceOf: () => byPlaceOf, renderList: () => renderList, unlockMorph: () => unlockMorph, lastGone: () => lastGone,
  syncLocked: () => syncLocked, optCtx: () => optCtx, pillsMeasure: () => pillsMeasure, fitPills: () => fitPills,
  fitOpts: () => fitOpts, GLIDE_STYLES: () => GLIDE_STYLES, glideStyle: () => glideStyle,
  setGlideStyle: () => setGlideStyle, GLIDE_REDUCED: () => GLIDE_REDUCED, gSpring: () => gSpring, gLerp: () => gLerp,
  GLIDE_MOTION: () => GLIDE_MOTION, rimParts: () => rimParts, gooFilter: () => gooFilter, gRect: () => gRect,
  glideNow: () => glideNow, GLIDE_HANDOFF: () => GLIDE_HANDOFF, GLIDE_LAND: () => GLIDE_LAND,
  GLIDE_TAG: () => GLIDE_TAG, fillPaint: () => fillPaint, settledPaint: () => settledPaint,
  GLIDE_WAIT_MAX: () => GLIDE_WAIT_MAX, glidesBusy: () => glidesBusy, afterGlides: () => afterGlides,
  glideStop: () => glideStop, settled: () => settled, settledBg: () => settledBg, settledRim: () => settledRim,
  INK_STRIP: () => INK_STRIP, inkPrep: () => inkPrep, inkRun: () => inkRun, inkClear: () => inkClear,
  GLIDE_SHADE_MS: () => GLIDE_SHADE_MS, glideShade: () => glideShade, GLIDE_WORDS_FRAMES: () => GLIDE_WORDS_FRAMES,
  glideWords: () => glideWords, glideRun: () => glideRun, thumbBox: () => thumbBox, toggleGlide: () => toggleGlide,
  thumbSettle: () => thumbSettle, SW_SWELL: () => SW_SWELL, SW_GLIDE_MS: () => SW_GLIDE_MS,
  glassSwitchGlide: () => glassSwitchGlide, modeButtons: () => modeButtons, pickSnap: () => pickSnap,
  pickGlide: () => pickGlide, optFrom: () => optFrom, optSnap: () => optSnap, optGlide: () => optGlide,
  OPT_PAD: () => OPT_PAD, LCHIP_CHROME: () => LCHIP_CHROME, hideLocked: () => hideLocked, HEADS: () => HEADS,
  isOut: () => isOut, headId: () => headId, shownHeads: () => shownHeads, headBody: () => headBody,
  syncHeads: () => syncHeads, syncGroups: () => syncGroups, foldAway: () => foldAway,
  mergeZonePreview: () => mergeZonePreview, ULK_MS: () => ULK_MS, unlocking: () => unlocking, ulkBatch: () => ulkBatch,
  unlockBatch: () => unlockBatch, unlockFx: () => unlockFx, unlockPlan: () => unlockPlan,
  carryUnlocks: () => carryUnlocks, LOCK_SVG: () => LOCK_SVG, LOCK_COVER: () => LOCK_COVER, withLock: () => withLock,
  lockHost: () => lockHost, lockOpening: () => lockOpening, lockClosed: () => lockClosed, ulkLens: () => ulkLens,
  ULK_LENS: () => ULK_LENS, ulkLensRaf: () => ulkLensRaf, ULK_SPLIT: () => ULK_SPLIT,
  ULK_SPLIT_MAX: () => ULK_SPLIT_MAX, ulkLensQ: () => ulkLensQ, lockLens: () => lockLens,
  lockLensBuild: () => lockLensBuild, ulkLensFrame: () => ulkLensFrame, stripUnlock: () => stripUnlock,
  searching: () => searching, query: () => query, setQuery: () => setQuery, searchFromMenu: () => searchFromMenu,
  setSearch: () => setSearch, SEARCH_LITTLE: () => SEARCH_LITTLE, SEARCH_SAME: () => SEARCH_SAME,
  searchStem: () => searchStem, searchStems: () => searchStems, searchTerms: () => searchTerms,
  searchEdits: () => searchEdits, searchMeet: () => searchMeet, searchBest: () => searchBest,
  renderSearch: () => renderSearch, openResult: () => openResult, resSection: () => resSection,
  renderInspector: () => renderInspector, selectPre: () => selectPre, renderAll: () => renderAll, commit: () => commit,
  stageDiffers: () => stageDiffers, commitAnswer: () => commitAnswer, RESTART_EXTRA: () => RESTART_EXTRA,
  pendingRestart: () => pendingRestart, cardTap: () => cardTap, cardOrigin: () => cardOrigin, cardAnim: () => cardAnim,
  setCardTap: () => setCardTap, DLG_OPEN_MS: () => DLG_OPEN_MS, DLG_CLOSE_MS: () => DLG_CLOSE_MS, cssVar: () => cssVar,
  cardRect: () => cardRect, cardFrames: () => cardFrames, cardStop: () => cardStop, cardPlay: () => cardPlay,
  dlgOnClose: () => dlgOnClose, setDlgOnClose: () => setDlgOnClose, dlgLeft: () => dlgLeft,
  openDialog: () => openDialog, lowFit: () => lowFit, closeDialog: () => closeDialog, popFrom: () => popFrom,
  pendingList: () => pendingList, nSettings: () => nSettings, leaveHost: () => leaveHost, webLeave: () => webLeave,
  savedPending: () => savedPending, resetConfirm: () => resetConfirm, restartDialog: () => restartDialog,
  pendingDialog: () => pendingDialog, DESIGN_SAMPLE: () => DESIGN_SAMPLE, LIST_DESIGNS: () => LIST_DESIGNS,
  SEG3_KEEP: () => SEG3_KEEP, designPreview: () => designPreview, designPopup: () => designPopup, seg3: () => seg3,
  seg3From: () => seg3From, seg3Snap: () => seg3Snap, seg3Ruler: () => seg3Ruler, seg3KeepWidth: () => seg3KeepWidth,
  placeSeg3: () => placeSeg3, storeBaseline: () => storeBaseline, dialogBody: () => dialogBody,
  confirmedKeys: () => confirmedKeys, confirmChange: () => confirmChange, warnHeld: () => warnHeld,
  heldKeys: () => heldKeys, holdWarning: () => holdWarning, flushWarning: () => flushWarning, warnCard: () => warnCard,
  heldWarnKey: () => heldWarnKey, borrowed: () => borrowed, borrowPopup: () => borrowPopup,
  changedKeys: () => changedKeys, screenChanges: () => screenChanges, allChanges: () => allChanges,
  doReset: () => doReset, progScrollUntil: () => progScrollUntil, setProgScrollUntil: () => setProgScrollUntil,
  barStays: () => barStays },
  { fitLinesRaf: v => (fitLinesRaf = v), selOut: v => (selOut = v), listQuiet: v => (listQuiet = v),
  growArm: v => (growArm = v), growHeld: v => (growHeld = v), growTrimAt: v => (growTrimAt = v),
  growWaitArm: v => (growWaitArm = v), growBelow: v => (growBelow = v), growHold: v => (growHold = v),
  growTrim: v => (growTrim = v), growKeep: v => (growKeep = v), growRelease: v => (growRelease = v),
  paintList: v => (paintList = v), renderBar: v => (renderBar = v), pickDirty: v => (pickDirty = v),
  pickLater: v => (pickLater = v), pickLeaving: v => (pickLeaving = v), paintPickerLater: v => (paintPickerLater = v),
  setPickLeaving: v => (setPickLeaving = v), menuChosen: v => (menuChosen = v), paintPicker: v => (paintPicker = v),
  inkOffset: v => (inkOffset = v), centreIcons: v => (centreIcons = v), screenMark: v => (screenMark = v),
  tourKeys: v => (tourKeys = v), tourAt: v => (tourAt = v), tourGo: v => (tourGo = v), tourLabel: v => (tourLabel = v),
  tourOpen: v => (tourOpen = v), renderTabs: v => (renderTabs = v), markTab: v => (markTab = v),
  customOrder: v => (customOrder = v), morpheOrder: v => (morpheOrder = v), setCustomOrder: v => (setCustomOrder = v),
  computeMorpheOrder: v => (computeMorpheOrder = v), applyOrder: v => (applyOrder = v),
  groupOrder: v => (groupOrder = v), setGroupOrder: v => (setGroupOrder = v), pickDrag: v => (pickDrag = v),
  pickSuppress: v => (pickSuppress = v), pickMove: v => (pickMove = v), pickFrame: v => (pickFrame = v),
  endPickDrag: v => (endPickDrag = v), pickFrom: v => (pickFrom = v), setPicker: v => (setPicker = v),
  fitMenu: v => (fitMenu = v), fitCtx: v => (fitCtx = v), fitWords: v => (fitWords = v), fitRaf: v => (fitRaf = v),
  stageHold: v => (stageHold = v), setStageHold: v => (setStageHold = v), renderCount: v => (renderCount = v),
  stageStale: v => (stageStale = v), setStageStale: v => (setStageStale = v), renderStage: v => (renderStage = v),
  flyTransition: v => (flyTransition = v), markFixed: v => (markFixed = v), hugComponents: v => (hugComponents = v),
  hugsNarrow: v => (hugsNarrow = v), hugWidth: v => (hugWidth = v), summaryFor: v => (summaryFor = v),
  normSum: v => (normSum = v), typedLinesOut: v => (typedLinesOut = v), cleanSum: v => (cleanSum = v),
  fmtSum: v => (fmtSum = v), controlFor: v => (controlFor = v), jsonEntries: v => (jsonEntries = v),
  listItems: v => (listItems = v), lchPeek: v => (lchPeek = v), setLchPeek: v => (setLchPeek = v),
  listNames: v => (listNames = v), listChoices: v => (listChoices = v), listChoose: v => (listChoose = v),
  listBox: v => (listBox = v), listFlip: v => (listFlip = v), listNope: v => (listNope = v),
  wwWanted: v => (wwWanted = v), wholeWordsOn: v => (wholeWordsOn = v), setWholeWords: v => (setWholeWords = v),
  wwToggle: v => (wwToggle = v), listAdd: v => (listAdd = v), listAdd0: v => (listAdd0 = v),
  listRemove: v => (listRemove = v), listRemove0: v => (listRemove0 = v), listSet: v => (listSet = v),
  shortNeed: v => (shortNeed = v), needText: v => (needText = v), splitAnd: v => (splitAnd = v),
  unmetClauses: v => (unmetClauses = v), clauseText: v => (clauseText = v), blockerOf: v => (blockerOf = v),
  exportText: v => (exportText = v), importText: v => (importText = v), choiceDialog: v => (choiceDialog = v),
  resetGuard: v => (resetGuard = v), textDialog: v => (textDialog = v), menuFilterRows: v => (menuFilterRows = v),
  menuFilterDialog: v => (menuFilterDialog = v), orderDialog: v => (orderDialog = v), slideFrom: v => (slideFrom = v),
  dragSort: v => (dragSort = v), rgb2hsv: v => (rgb2hsv = v), colorPop: v => (colorPop = v),
  importExportDialog: v => (importExportDialog = v), seriesBackupDialog: v => (seriesBackupDialog = v),
  seriesCompletionDialog: v => (seriesCompletionDialog = v), actionFor: v => (actionFor = v),
  runActionRow: v => (runActionRow = v), linkFor: v => (linkFor = v), deepKidPill: v => (deepKidPill = v),
  kidBtnHTML: v => (kidBtnHTML = v), compactWord: v => (compactWord = v), areaTitle: v => (areaTitle = v),
  FAMILY: v => (FAMILY = v), AREA_BOX: v => (AREA_BOX = v), AREA_OVER: v => (AREA_OVER = v),
  gatherAreas: v => (gatherAreas = v), areaCard: v => (areaCard = v), packCols: v => (packCols = v),
  packTry: v => (packTry = v), packBullets: v => (packBullets = v), fitLines: v => (fitLines = v),
  fitLocks: v => (fitLocks = v), titleSet: v => (titleSet = v), titlePillPlace: v => (titlePillPlace = v),
  titleInk: v => (titleInk = v), titleClear: v => (titleClear = v), titleUse: v => (titleUse = v),
  fitTitles: v => (fitTitles = v), titleWords: v => (titleWords = v), titleReflow: v => (titleReflow = v),
  mqLast: v => (mqLast = v), slideLine: v => (slideLine = v), resumeSlide: v => (resumeSlide = v),
  rowTitle: v => (rowTitle = v), rowHTML: v => (rowHTML = v), subTwins: v => (subTwins = v),
  subTwinsOf: v => (subTwinsOf = v), shareCards: v => (shareCards = v), ttlHTML: v => (ttlHTML = v),
  posCache: v => (posCache = v), stagePositions: v => (stagePositions = v), byPosition: v => (byPosition = v),
  relate: v => (relate = v), keepTogether: v => (keepTogether = v), placeDependents: v => (placeDependents = v),
  lastVis: v => (lastVis = v), peekKid: v => (peekKid = v), peekPar: v => (peekPar = v), lastOpen: v => (lastOpen = v),
  lastDis: v => (lastDis = v), setPeekKid: v => (setPeekKid = v), setPeekPar: v => (setPeekPar = v),
  renderList: v => (renderList = v), unlockMorph: v => (unlockMorph = v), lastGone: v => (lastGone = v),
  syncLocked: v => (syncLocked = v), optCtx: v => (optCtx = v), pillsMeasure: v => (pillsMeasure = v),
  fitPills: v => (fitPills = v), fitOpts: v => (fitOpts = v), glideStyle: v => (glideStyle = v),
  setGlideStyle: v => (setGlideStyle = v), gSpring: v => (gSpring = v), rimParts: v => (rimParts = v),
  gooFilter: v => (gooFilter = v), gRect: v => (gRect = v), glideNow: v => (glideNow = v),
  fillPaint: v => (fillPaint = v), settledPaint: v => (settledPaint = v), afterGlides: v => (afterGlides = v),
  glideStop: v => (glideStop = v), settled: v => (settled = v), settledBg: v => (settledBg = v),
  settledRim: v => (settledRim = v), inkPrep: v => (inkPrep = v), inkRun: v => (inkRun = v),
  inkClear: v => (inkClear = v), glideShade: v => (glideShade = v), glideWords: v => (glideWords = v),
  glideRun: v => (glideRun = v), thumbBox: v => (thumbBox = v), toggleGlide: v => (toggleGlide = v),
  thumbSettle: v => (thumbSettle = v), glassSwitchGlide: v => (glassSwitchGlide = v),
  modeButtons: v => (modeButtons = v), pickSnap: v => (pickSnap = v), pickGlide: v => (pickGlide = v),
  optFrom: v => (optFrom = v), optSnap: v => (optSnap = v), optGlide: v => (optGlide = v),
  hideLocked: v => (hideLocked = v), headBody: v => (headBody = v), syncHeads: v => (syncHeads = v),
  foldAway: v => (foldAway = v), mergeZonePreview: v => (mergeZonePreview = v), ulkBatch: v => (ulkBatch = v),
  unlockBatch: v => (unlockBatch = v), unlockFx: v => (unlockFx = v), unlockPlan: v => (unlockPlan = v),
  carryUnlocks: v => (carryUnlocks = v), lockOpening: v => (lockOpening = v), ulkLensRaf: v => (ulkLensRaf = v),
  lockLens: v => (lockLens = v), lockLensBuild: v => (lockLensBuild = v), ulkLensFrame: v => (ulkLensFrame = v),
  searching: v => (searching = v), query: v => (query = v), setQuery: v => (setQuery = v),
  searchFromMenu: v => (searchFromMenu = v), setSearch: v => (setSearch = v), searchTerms: v => (searchTerms = v),
  searchEdits: v => (searchEdits = v), searchMeet: v => (searchMeet = v), renderSearch: v => (renderSearch = v),
  openResult: v => (openResult = v), renderInspector: v => (renderInspector = v), selectPre: v => (selectPre = v),
  renderAll: v => (renderAll = v), commit: v => (commit = v), stageDiffers: v => (stageDiffers = v),
  commitAnswer: v => (commitAnswer = v), cardTap: v => (cardTap = v), cardOrigin: v => (cardOrigin = v),
  cardAnim: v => (cardAnim = v), setCardTap: v => (setCardTap = v), cardRect: v => (cardRect = v),
  cardFrames: v => (cardFrames = v), cardStop: v => (cardStop = v), cardPlay: v => (cardPlay = v),
  dlgOnClose: v => (dlgOnClose = v), setDlgOnClose: v => (setDlgOnClose = v), dlgLeft: v => (dlgLeft = v),
  openDialog: v => (openDialog = v), lowFit: v => (lowFit = v), closeDialog: v => (closeDialog = v),
  popFrom: v => (popFrom = v), webLeave: v => (webLeave = v), savedPending: v => (savedPending = v),
  resetConfirm: v => (resetConfirm = v), restartDialog: v => (restartDialog = v),
  pendingDialog: v => (pendingDialog = v), designPreview: v => (designPreview = v), designPopup: v => (designPopup = v),
  seg3From: v => (seg3From = v), seg3Snap: v => (seg3Snap = v), seg3Ruler: v => (seg3Ruler = v),
  seg3KeepWidth: v => (seg3KeepWidth = v), placeSeg3: v => (placeSeg3 = v), storeBaseline: v => (storeBaseline = v),
  dialogBody: v => (dialogBody = v), confirmChange: v => (confirmChange = v), warnHeld: v => (warnHeld = v),
  holdWarning: v => (holdWarning = v), flushWarning: v => (flushWarning = v), borrowPopup: v => (borrowPopup = v),
  doReset: v => (doReset = v), progScrollUntil: v => (progScrollUntil = v),
  setProgScrollUntil: v => (setProgScrollUntil = v) });
