"use strict";
// The main menu: tabs, the screens' and groups' order, the menu's frame and zoom, the preview stage's redraws.
import "./list.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { hook } from "./hooks.js";
import { $, paint } from "./dom.js";
import { motion } from "./motion.js";
import { I, esc, SECTIONS, GROUPS, grouped, groupOf, tabsOf, section, PREF, mode, selected, ghosts, store, V,
  tapFeel } from "./core.js";
import { SCENES } from "./scenes/shared.js";
import { pickerOpen, fading, setPickerOpen } from "./scenes/sections.js";
import { flySub } from "./scenes/extras.js";
import { NEW_TAB, newOrigin } from "./stories/misc.js";
import { MEMBERS } from "./demos/more.js";
import { sectionKeys } from "./stories/members.js";
import { pickDirty, paintPicker, screenMark } from "./list.js";
import { hugComponents } from "./list-words.js";
import { GLIDE_REDUCED, gRect, glideNow, settledPaint, glideStop, settled, settledBg, settledRim,
  glideRun } from "./list-glide.js";
import { forgetResults } from "./list-search.js";
import { cardTap, setCardTap, popFrom } from "./list-popups.js";
import { placeSeg3, flushWarning } from "./list-changes.js";
import { fitRing, watchRing, wakeRings } from "./interactions.js";
import { LONG } from "./press.js";
import { glassSample } from "./layout.js";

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
    const m = MEMBERS[id], all = m ? [...m.live, ...m.misc] : [];
    if (!all.length) return "~~";
    // counted over the settings of the tab's own Morphe screens (its scopes) where it has any: settings placed in a tab
    // from other screens (by where they act) moved it in the list (Seekbar&Gestures went before Miniplayer once
    // more player settings sat in it than seekbar ones)
    const sc = SECTIONS.find(s => s.id === id)?.scopes, own = sc ? all.filter(k => sc.some(([a, b]) => PREF[k].screen === a && (b === null ? !PREF[k].subScreen : PREF[k].subScreen === b))) : [];
    const keys = own.length ? own : all;
    const count = {}; keys.forEach(k => { const p = PREF[k]; const t = titleOf(p.screen) + "|" + (p.subScreenTitle || ""); count[t] = (count[t] || 0) + 1; });
    return Object.entries(count).sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0]))[0][0];
  };
  // Morphe lists its screens by key (morphe_settings_screen_01_ads … 12_video, the same order as their ids), their
  // sub-screens by title; Miscellaneous is placed like Morphe's own Miscellaneous screen (it came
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
// The group cards have an order of their own (dragging them snapped back, as their order was kept nowhere)
let groupOrder = null;
function setGroupOrder(v) { return (groupOrder = v); } // set from another file
const orderedGroups = () => !groupOrder ? GROUPS : [...groupOrder.map(id => GROUPS.find(x => x.id === id)).filter(Boolean), ...GROUPS.filter(x => !groupOrder.includes(x.id))];
// Hold a card, then drag it (cards snapped unpredictably, didn't follow the finger and stuttered). The card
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
// growth at all, the menu is already in place (the app's Back swipe drew it behind the screen:
// it popped in a second time, from whatever button the swipe started on)
function setPicker(open, src) {
  if (open && !pickerOpen) flushWarning(); // the menu covers the card: its question now (holdWarning)
  if (open) forgetResults(); // Back no longer returns to the search results (list-search.js)
  const was = pickerOpen; setPickerOpen(open);
  if (open && pickDirty) paintPicker(); // a change made in a screen, not drawn yet
  if (open && !was) { const t = cardTap && performance.now() - cardTap.t < 1500 && cardTap.el; pickFrom = src !== undefined ? src : t && t.matches("button") && !t.closest("#picker") ? t : $("secPill"); setCardTap(null); }
  $("picker").classList.toggle("open", open); $("pickScrim").classList.toggle("open", open);
  if (!open) document.documentElement.classList.remove("pickopen"); // the screen pill is back before the menu shrinks into it (base.css hides it while open)
  if (open !== was && src !== null && !(open && !pickFrom)) popFrom($("picker"), pickFrom || $("secPill"), open, null, "--spring-soft");
  if (open) { placeSeg3(); glassSample(); } // drawn while hidden: its thumb is placed once it can be measured
  $("secPill").setAttribute("aria-expanded", String(open));
  document.documentElement.classList.toggle("pickopen", open);
  if (open) fitMenu(true);
}
hook("setPicker", f => { setPicker = f; }); // set from another file
// The card menu fills its space without scrolling while screens are grouped into tabs (on
// a 6.8" phone it was a little longer than the screen; the web view's menu the same). The group cards take the height the rows under
// them leave, split evenly, and their contents are zoomed to it: smaller on a shorter screen (or larger
// text), a little larger on a taller one, never below MENU_ZOOM[0] (then the menu scrolls) or above [1].
const MENU_ZOOM = [.7, 1.2], GTS_MAX = 1.5, GTS_MIN = .7; // (the tab lines at most half as large again; smaller only while the longest line would be cut)
function fitMenu(reopening = false) {
  const grid = $("pickGrid"), pk = $("picker"), pg = grid.querySelector(".pg.pgroups");
  if (!pg || !pk.clientHeight) { if (!pg) { grid.classList.remove("gfit"); if (pk.clientHeight) fitWords(grid); } return; }
  // Back often reveals the same fitted grid. Only reuse it on reopening.
  // A rebuild, font event or resize still runs the full measurement.
  const signature = () => {
    const cs = getComputedStyle(pk);
    return [pk.clientWidth, pk.clientHeight, grid.clientWidth, innerWidth, innerHeight,
      devicePixelRatio, cs.paddingTop, cs.paddingBottom, cs.getPropertyValue("--tx"),
      cs.font, $("phone").className, document.fonts?.status, grid.__pickHtml?.replace(/ aria-current="(?:true|false)"/g, "")].join("|");
  };
  if (reopening === true && pg._fitKey && grid.classList.contains("gfit") && pg._fitKey === signature() + "|" + grid.style.cssText) return;
  pg._fitKey = null;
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
  // every card's longest line fits its width ("Seekbar & ge…", "Flying comm…" were cut): the
  // one zoom for all cards is never more than the narrowest fit allows, even below the usual smallest
  const want = fit / nat, z0 = Math.max(.5, Math.min(want < 1 ? Math.max(MENU_ZOOM[0], want) : want, wide * .99));
  // a refit that only differs by rounding keeps the zoom it has: no visible resize of the menu's text
  const z = was && Math.abs(z0 - was) < .012 && z0 >= was - .012 && was <= wide * .99 ? was : z0;
  const rowH = Math.max(nat * MENU_ZOOM[0], fit);
  // height the zoom leaves over goes between the lines (up to 4.5 px each), the rest stays below them
  const spare = Math.max(0, rowH / z - nat), most = Math.max(...cards.map(c => c.querySelectorAll(".gc-tabs > span").length), 1);
  // The tab lines grow, the same for every card, to the largest size at which the longest of them (Seekbar&Gestures)
  // still fits its line at this zoom and the lines still fit the card's height ("increase the sub-menu
  // size for all to a default max that doesn't cause cut-off text"), smaller than the base size when even that one would be cut on
  // a narrow phone; the height left after that goes between them.
  const L = most * 16.5, gts = Math.max(GTS_MIN, Math.min(GTS_MAX, subs.length ? subFit(z) * .97 : 1, 1 + spare / L));
  grid.style.setProperty("--gts", gts.toFixed(3));
  grid.style.setProperty("--gcl", (16.5 * gts + Math.min(4.5, Math.max(0, spare - (gts - 1) * L) / (most + 1))).toFixed(2) + "px");
  grid.style.setProperty("--gch", Math.floor(rowH) + "px"); grid.style.setProperty("--gz", z.toFixed(4));
  grid.classList.add("gfit");
  fitWords(grid);
  // The first fit after rotation can resize the footer labels, changing
  // the height left for the cards. Reuse only a confirmed stable layout.
  const layoutKey = signature() + "|" + grid.style.cssText;
  if (pg._lastFit === layoutKey) pg._fitKey = layoutKey;
  pg._lastFit = layoutKey;
}
// A word too long for its line is never split: the text gets smaller, to the largest size at which its longest word
// fits ("Miscellaneous" broke before its last "s" on a menu card). Two words on two lines are fine.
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
    // Group screens into tabs stays on one line: the whole label gets smaller until it fits ("Group screens
    // into tabs" took two lines). The canvas width can differ a little from the line the page draws (a machine's
    // font rendering), so the drawn line is counted too and the label gets smaller still while it wraps.
    if (el.matches(MENU_ONE_LINE)) {
      const all = fitCtx.measureText(words.join(" ")).width * ls, size = parseFloat(cs.fontSize);
      let f = all > room ? room / all * .97 : 1;
      if (f < 1) { el.style.fontSize = (size * f).toFixed(2) + "px"; el.dataset.fw = "1"; }
      const rg = document.createRange(); rg.selectNodeContents(el);
      for (let i = 0; i < 6 && el.firstChild && new Set([...rg.getClientRects()].map(r => Math.round(r.top))).size > 1; i++) { f *= .97; el.style.fontSize = (size * f).toFixed(2) + "px"; el.dataset.fw = "1"; }
      return;
    }
    if (longest > room) { el.style.fontSize = (parseFloat(cs.fontSize) * room / longest * .97).toFixed(2) + "px"; el.dataset.fw = "1"; }
  });
}
// (paintPicker fits, and once more on the next frame: the cards' words can still change width after the first layout)
let fitRaf = 0;
const fitMenuSoon = () => { fitMenu(); cancelAnimationFrame(fitRaf); fitRaf = requestAnimationFrame(fitMenu); };
window.addEventListener("load", () => { fitMenu(); setTimeout(fitMenu, 700); setTimeout(fitMenu, 1600); }); // and once the page has settled (late styles and fonts)
if (window.ResizeObserver) new ResizeObserver(() => fitMenu()).observe($("picker"));
if (document.fonts) { document.fonts.addEventListener("loadingdone", () => fitMenu()); document.fonts.ready.then(() => fitMenu()); } // words measured in the final font

// The menu's screens change as a whole (grouped into tabs or not, Morphe's order back): the old cards fade out where
// they stood (sooner, so the two are not read over each other) while the new ones fade in, and a row under them that
// moved glides to its new place. They changed in one frame. change: draws the menu anew.
function menuSwap(change) {
  const grid = $("pickGrid"), pk = $("picker"), old = grid.querySelector(".pg"), rows = () => [...grid.querySelectorAll(".themerow")];
  if (!old || !pk.classList.contains("open") || GLIDE_REDUCED.matches) return change();
  // (a copy of the grid without its cards: its id and the sizes fitMenu gave it style the old cards)
  const ghost = grid.cloneNode(false), at = old.getBoundingClientRect(), o = getComputedStyle(old).opacity, tops = rows().map(r => r.getBoundingClientRect().top);
  const back = pk.querySelector(".pgout"), from = back ? getComputedStyle(back).opacity : 0; // (tapped again mid-change: the cards coming back carry on from there)
  change();
  const now = grid.querySelector(".pg"); if (now === old) return;
  back?.remove();
  const t = { duration: 280, easing: "cubic-bezier(.2,0,0,1)" }, box = pk.getBoundingClientRect();
  ghost.classList.add("pgout"); ghost.inert = true; ghost.append(old);
  ghost.style.left = at.left - box.left - pk.clientLeft + "px"; ghost.style.top = at.top - box.top - pk.clientTop + pk.scrollTop + "px"; ghost.style.width = at.width + "px"; ghost.style.height = at.height + "px";
  grid.after(ghost);
  ghost.animate([{ opacity: o }, { opacity: 0 }], { ...t, duration: 130, fill: "forwards" }).onfinish = () => ghost.remove();
  now.animate([{ opacity: from }, { opacity: 1 }], t);
  rows().forEach((r, i) => { const d = tops[i] - r.getBoundingClientRect().top; if (Math.abs(d) > 1) motion.play(r, "swap", [{ transform: `translateY(${d}px)` }, { transform: "none" }], t); });
}

let stageHold = 0;
function setStageHold(v) { return (stageHold = v); } // set from another file
let renderCount = 0;
let stageStale = false; // the preview skipped a redraw while a comparison covered it (select.js)
function setStageStale(v) { return (stageStale = v); } // set from another file
// One preview height (the previews' heights differed from tab to tab). The player-type previews
// (a 16:9 video: Player, SponsorBlock, Flying comments, Seekbar, Fullscreen, Captions, End screen) and Shorts
// (a full phone screen) keep their own; every other preview is SCENE_H tall, the tallest of them before.
const SCENE_H = 350;
const ownHeight = root => root.matches(".video") || root.id === "shortsStage";
const stickFor = scene => { $("stick").hidden = !scene && !grouped; $("stick").classList.toggle("noscene", !scene); $("stick").classList.remove("stageshut"); };
// a preview drawn ahead (ready.js) takes the place of the last screen's
function stageTake(from) {
  if (!SCENES[section]) return renderStage();
  const st = $("stage"); stageStale = false; renderCount++; ghosts.clear(); fading.clear(); stickFor(true);
  st.className = from.className; st.style.cssText = from.style.cssText; st._scene = from._scene;
  for (const k in { ...st.dataset }) delete st.dataset[k];
  Object.assign(st.dataset, from.dataset); st.replaceChildren(...from.childNodes); wakeRings();
}
function renderStage() {
  if (stageHold) return;
  stageStale = false;
  const st = $("stage");
  const scene = SCENES[section];
  // a tab without a preview (Ghost mode) shows its stage only while a comparison plays in it: a value picked then
  // (a list setting's option) must not fold the stage away under the comparison (Dec 3: the comparison of Videos opened
  // from other apps went to 0 px on picking Ask every time); the redraw waits for the comparison to close
  if (!scene && ($("canvas").classList.contains("show") || $("stick").classList.contains("stageshut"))) { stageStale = true; return; }
  stickFor(scene);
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
  // every redraw faded the greyed parts (times, seekbar, Cast): Player icon style
  const swapFrom = same ? slotParts(st) : null, moveFrom = same ? movable(st) : null;
  const src = scene(); st._scene = src; // (what it was drawn from: commitAnswer compares)
  paint(st, src.replace(/background:#0f0f0f/g, "background:var(--yt-bg,#0f0f0f)"), markFixed, fillFingers, stage => {
    // Set the final height before paint flushes styles for the transition.
    const root = stage.firstElementChild;
    if (root && !ownHeight(root)) root.style.height = SCENE_H + "px";
  });
  if (section === "flyout") { st.dataset.flysub = flySub || ""; if (flyFrom && flyFrom.html && flyFrom.sub !== (flySub || "")) flyTransition(st, flyFrom, flySub || ""); }
  st.querySelectorAll(".inner-scroll").forEach((e, i) => { if (scrollers[i]) e.scrollTop = scrollers[i]; });
  st.querySelectorAll(".hs7").forEach((e, i) => { e.dataset.hs = ""; if (hscroll[i]) e.scrollLeft = hscroll[i]; });
  hugComponents(st);
  if (swapFrom) slotSwap(st, swapFrom);
  if (moveFrom) barMove(st, moveFrom);
  // A new preview has no visible rings on ordinary, unselected parts.
  // Selection, ghost reveal and flash fit those parts when they are used.
  st.querySelectorAll(".c.sel, .c.ghost, .c.flash").forEach(fitRing);
  const sel = st.querySelector(".c.sel"); if (sel) watchRing(sel); wakeRings();
  // a part the selected setting just added but that is no part of its own (the action buttons of Feed card
  // layout's longest option) is scrolled into the preview, or the change happens below its edge unseen
  const fo = selected && st.querySelector(`[data-focus="${selected}"]`);
  if (fo) { const sc = fo.closest(".inner-scroll"); if (sc) { const r = fo.getBoundingClientRect(), b = sc.getBoundingClientRect(); if (r.top < b.top + 4 || r.bottom > b.bottom - 4) sc.scrollTo({ top: sc.scrollTop + (r.top + r.height / 2) - (b.top + b.height / 2), behavior: "smooth" }); } }
}
// A part that takes another part's place (Swap Create button with Notifications button: the navigation bar's middle
// button and the top bar's button trade Create and Notifications) turns into it where it stands: the old icon fades and
// shrinks away as the new one grows in, on the same spot. It changed in one frame, and the ring jumped with it.
// The parts are known by sharing a setting in data-also (C's also) on the same spot, under another data-k.
const SLOT_MS = 240;
function slotParts(st) {
  const s = st.getBoundingClientRect(), out = [];
  st.querySelectorAll(".c[data-also]").forEach(e => { const r = e.getBoundingClientRect(); if (r.width < 2 || e.classList.contains("leaving")) return;
    out.push({ k: e.dataset.k, also: e.dataset.also.split(" "), x: r.left - s.left, y: r.top - s.top, w: r.width, h: r.height, html: e.outerHTML }); });
  return out;
}
function slotSwap(st, before) {
  const s = st.getBoundingClientRect();
  st.querySelectorAll(".c[data-also]").forEach(e => {
    const r = e.getBoundingClientRect(); if (r.width < 2) return;
    const x = r.left - s.left, y = r.top - s.top, also = e.dataset.also.split(" ");
    const old = before.find(o => o.k !== e.dataset.k && o.also.some(a => also.includes(a)) && Math.abs(o.x + o.w / 2 - (x + r.width / 2)) < 12 && Math.abs(o.y + o.h / 2 - (y + r.height / 2)) < 12);
    if (!old || st.querySelector(`.c[data-k="${old.k}"]`)?.getClientRects().length) return; // (only a part that is gone was replaced)
    const t = document.createElement("div"); t.innerHTML = old.html; const ghost = t.firstElementChild;
    ghost.classList.remove("sel", "selx", "flash", "fit", "c"); ghost.removeAttribute("data-k"); ghost.removeAttribute("data-also"); ghost.setAttribute("aria-hidden", "true");
    Object.assign(ghost.style, { position: "absolute", left: old.x + "px", top: old.y + "px", width: old.w + "px", height: old.h + "px", margin: "0", pointerEvents: "none", zIndex: 4, flex: "none" });
    st.appendChild(ghost);
    const ease = "cubic-bezier(.4,0,.2,1)";
    ghost.animate([{ opacity: 1, scale: "1" }, { opacity: 0, scale: ".6" }], { duration: SLOT_MS * .7, easing: ease, fill: "forwards" }).onfinish = () => ghost.remove();
    e.animate([{ opacity: 0, scale: ".6" }, { opacity: 0, scale: ".6", offset: .3 }, { opacity: 1, scale: "1" }], { duration: SLOT_MS, easing: ease });
  });
}
// A button that goes to the other bar (Move You button to toolbar) travels there, and the buttons of both bars glide to their
// new places with it. All of them jumped in one frame (Max, Dec 28: "smooth out the UI icon live preview animation, it has
// hitches"). Only the compositor's own properties move, over the final layout.
const BAR_MOVE = { duration: 420, easing: "cubic-bezier(.3,0,.1,1)", fill: "backwards" };
const iconOf = e => e.querySelector("svg, .av") || e;
function movable(st) {
  const out = new Map(), s = st.getBoundingClientRect();
  st.querySelectorAll(".pbtn, .ntab").forEach(b => { const e = b.closest(".c[data-k]"); if (!e || e.classList.contains("leaving")) return;
    const r = iconOf(e).getBoundingClientRect(); if (r.width > 2) out.set(e.dataset.k, { x: r.left + r.width / 2 - s.left, y: r.top + r.height / 2 - s.top, e }); });
  return out;
}
function barMove(st, was) {
  const now = movable(st), far = [...now].filter(([k, n]) => was.has(k) && Math.abs(was.get(k).y - n.y) > 100); if (!far.length) return;
  for (const [k, n] of now) { const o = was.get(k); if (!o) continue;
    const dx = o.x - n.x, dy = o.y - n.y, goes = Math.abs(dy) > 100; if (Math.abs(dx) < .5 && !goes) continue;
    // (over the page it crosses, whose list is drawn after the top bar)
    const over = goes ? [n.e.closest(".fitrow"), n.e].filter(Boolean) : []; over.forEach(x => { x.style.position ||= "relative"; x.style.zIndex = 6; });
    n.e.animate([{ translate: `${dx.toFixed(1)}px ${goes ? dy.toFixed(1) : 0}px` }, { translate: "0px 0px" }], BAR_MOVE).onfinish = () => over.forEach(x => { x.style.zIndex = ""; });
    // (its name comes in once it is nearly there)
    if (goes) n.e.querySelectorAll("span:not(:has(svg))").forEach(x => x.closest("svg, .av") || x.animate([{ opacity: 0 }, { opacity: 0, offset: .6 }, { opacity: 1 }], BAR_MOVE)); }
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
  // (New shows the preview of the selected setting's own tab: its parts count as they do there)
  const mine = new Set(sectionKeys(section === NEW_TAB ? newOrigin(selected) : section)), ours = e => mine.has(e.dataset.k) || (e.dataset.also || "").split(" ").some(x => mine.has(x));
  const lives = e => { const l = e.closest("[data-live]"); return !!l && mine.has(l.dataset.live); }; // (no setting of its own, changed by one of this tab: the player's pause button)
  const cs = [...st.querySelectorAll(".c[data-k]")];
  cs.forEach(c => { if (!ours(c) && !(selected && lives(c) && c.closest("[data-live]").dataset.live === selected) && !c.classList.contains("ghost") && !c.querySelector("[data-k], [data-also]") && !c.closest(".finger")) c.classList.add("fixed7"); });
  st.querySelectorAll(FIXED_SEL).forEach(e => {
    if (lives(e)) return;
    const host = e.closest(".c[data-k]");
    if (host) return; // inside a component: it follows that component (greyed above if it isn't ours)
    if ([...e.querySelectorAll("[data-k], [data-also]")].some(ours)) return;
    if (e.parentElement.closest(".fixed7")) return;
    e.classList.add("fixed7");
  });
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { renderTabs, markTab, customOrder, morpheOrder, setCustomOrder, applyOrder, groupOrder, setGroupOrder,
  orderedGroups, pickSuppress, setPicker, fitMenuSoon, menuSwap, stageHold, setStageHold, renderCount, stageStale,
  setStageStale, stageTake, renderStage };
expose({ renderTabs: () => renderTabs, markTab: () => markTab, customOrder: () => customOrder,
  morpheOrder: () => morpheOrder, setCustomOrder: () => setCustomOrder, computeMorpheOrder: () => computeMorpheOrder,
  applyOrder: () => applyOrder, groupOrder: () => groupOrder, setGroupOrder: () => setGroupOrder,
  orderedGroups: () => orderedGroups, pickDrag: () => pickDrag, pickSuppress: () => pickSuppress,
  pickSlot: () => pickSlot, pickMove: () => pickMove, pickFrame: () => pickFrame, endPickDrag: () => endPickDrag,
  pickFrom: () => pickFrom, setPicker: () => setPicker, MENU_ZOOM: () => MENU_ZOOM, GTS_MAX: () => GTS_MAX,
  GTS_MIN: () => GTS_MIN, fitMenu: () => fitMenu, FIT_WORDS: () => FIT_WORDS, MENU_ONE_LINE: () => MENU_ONE_LINE,
  fitCtx: () => fitCtx, fitWords: () => fitWords, fitRaf: () => fitRaf, fitMenuSoon: () => fitMenuSoon,
  menuSwap: () => menuSwap, stageHold: () => stageHold, setStageHold: () => setStageHold,
  renderCount: () => renderCount, stageStale: () => stageStale, setStageStale: () => setStageStale,
  SCENE_H: () => SCENE_H, ownHeight: () => ownHeight, stickFor: () => stickFor, stageTake: () => stageTake,
  renderStage: () => renderStage, SLOT_MS: () => SLOT_MS, slotParts: () => slotParts, slotSwap: () => slotSwap,
  BAR_MOVE: () => BAR_MOVE, iconOf: () => iconOf, movable: () => movable, barMove: () => barMove,
  FLY_ROW: () => FLY_ROW, FLY_MS: () => FLY_MS, flyTransition: () => flyTransition, FIXED_SEL: () => FIXED_SEL,
  fillFingers: () => fillFingers, markFixed: () => markFixed },
  { renderTabs: v => (renderTabs = v), markTab: v => (markTab = v), customOrder: v => (customOrder = v),
  morpheOrder: v => (morpheOrder = v), setCustomOrder: v => (setCustomOrder = v),
  computeMorpheOrder: v => (computeMorpheOrder = v), applyOrder: v => (applyOrder = v),
  groupOrder: v => (groupOrder = v), setGroupOrder: v => (setGroupOrder = v), pickDrag: v => (pickDrag = v),
  pickSuppress: v => (pickSuppress = v), pickMove: v => (pickMove = v), pickFrame: v => (pickFrame = v),
  endPickDrag: v => (endPickDrag = v), pickFrom: v => (pickFrom = v), setPicker: v => (setPicker = v),
  fitMenu: v => (fitMenu = v), fitCtx: v => (fitCtx = v), fitWords: v => (fitWords = v), fitRaf: v => (fitRaf = v),
  menuSwap: v => (menuSwap = v), stageHold: v => (stageHold = v), setStageHold: v => (setStageHold = v),
  renderCount: v => (renderCount = v), stageStale: v => (stageStale = v), setStageStale: v => (setStageStale = v),
  stageTake: v => (stageTake = v), renderStage: v => (renderStage = v), slotParts: v => (slotParts = v),
  slotSwap: v => (slotSwap = v), movable: v => (movable = v), barMove: v => (barMove = v),
  flyTransition: v => (flyTransition = v), markFixed: v => (markFixed = v) });
