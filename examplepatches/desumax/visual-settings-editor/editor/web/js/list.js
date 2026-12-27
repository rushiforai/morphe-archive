"use strict";
// Rendering the settings list: its paint, the main menu's paint, and the animation tour (web only).
import "./stories/ryd.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose } from "./env.js";
import { hook } from "./hooks.js";
import { $, textSwap, paint } from "./dom.js";
import { P, I, esc, SECTIONS, GROUPS, grouped, groupOf, tabsOf, section, selected, state, defaults, design,
  shownTitle } from "./core.js";
import { pickerOpen } from "./scenes/sections.js";
import { SCN } from "./stories/kit.js";
import { inVersion } from "./stories/version.js";
import { DEMOS } from "./demos/gestures.js";
import { MEMBERS } from "./demos/more.js";
import { sectionOf } from "./stories/members.js";
import { renderTabs, customOrder, groupOrder, orderedGroups, fitMenuSoon } from "./list-menu.js";
import { fitLines } from "./list-fit.js";
import { duoPlaces, duoGlide } from "./list-render.js";
import { fitOpts } from "./list-glide.js";
import { ready, readyRoom } from "./ready.js";
import { LIST_DESIGNS } from "./list-popups.js";
import { seg3, placeSeg3, progScrollUntil } from "./list-changes.js";
import { fitSums } from "./interactions.js";
import { goToSetting } from "./select.js";
import { askEditorOff, askOrderReset } from "./press.js";
import { theme, UI_DESIGNS, glassTier, glassForced, GLASS_TIER_NAMES, uiOff, layoutPos, glassOwns,
  liquidSoon } from "./layout.js";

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
//     observer), and nothing in it is animating. A selection, a flash, a fold or a glide touches it.
// Headings, notes and locked cards too (Dec 24: always new, 29 of the 30 cards one switch on Feed made): the steps
// that hide, fold and join them (hideLocked, syncHeads, applyFolds) set both ways, on a new card or a kept one.
// Returns the new cards: the steps that only measure what was just drawn (fitOpts, fitSums) go over those alone.
const listTouched = new Set();
const cardOf = n => { let e = n.nodeType === 1 ? n : n.parentElement; while (e && e.__src === undefined) e = e.parentElement; return e || null; };
// (an attribute that ends where it started is no change: classList.remove of a class the card does not have, or a
// grid reset and set to the same columns, still writes a record; counted, every card in a sub-option box was drawn
// new at each tap, the list flashed when a Swipe gesture was changed)
const listNote = recs => { recs = recs.filter(r => !bandDraws(r));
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
function fitLinesSoon() { if (!fitLinesRaf) fitLinesRaf = requestAnimationFrame(() => { fitLinesRaf = 0; if ($("list").dataset.view !== "search" && typeof fitLines === "function") { const were = duoPlaces($("list")); listQuiet(() => fitLines($("list"))); duoGlide($("list"), were); } }); }
// (not what the press glass writes: it draws, every frame of a press, and the title under it was fitted again every
// frame, moving the part the glass was drawn over: glassOwns)
// (nor what an unlock's doors write every frame, inside .lk7.go: the lens copies' places and the rim's colour; fitted
// again every frame of a mass unlock, Dec 7)
const lockDraws = r => r.target.nodeType === 1 ? !!r.target.closest(".lk7.go") && r.target.matches(".lk7.go *") : false;
// (nor a value wheel turning: its numbers, data-pos and lens are absolute inside a fixed-size overflow:hidden drum, so
// nothing fitLines measures depends on them; the cards are still noted as touched)
const wheelDraws = r => { const e = r.target.nodeType === 1 ? r.target : r.target.parentElement; return !!e && !!e.closest(".wheel"); };
// (nor how a section band joins the card under it, list-glide.js applyFolds: a class on the card that says where it
// sits, not a change to it; every card under a band was drawn anew at the next tap,
// a-tap-after-the-window-resized-redraws-only-the-tapped-card)
// The visibility marks and tab slide also leave card content and column widths alone.
// Deferred cards are measured explicitly when shown.
const BAND_CLS = /(^|\s)(bandjoin|bandshut|growwait|growlater|swap-in|swap-out|swap-l|typinglist)(?=\s|$)/g, clsSet = c => [...new Set(String(c || "").replace(BAND_CLS, " ").split(/\s+/).filter(Boolean))].sort().join(" ");
const bandDraws = r => r.type === "attributes" && r.attributeName === "class" && r.target.nodeType === 1 && clsSet(r.oldValue) === clsSet(r.target.className);
// (nor a glide's own marks: its layers, its classes, the styles it writes on the pills. fitLines went over the whole list
// again as the colour landed and once more after it, and changed nothing; the cards are still noted as touched)
const GLIDE_CLS = /^(gliding|glanding|glto|gpath)$/, names = c => new Set(String(c || "").split(/\s+/).filter(Boolean));
const glideDraws = r => {
  const e = r.target; if (e.nodeType !== 1) return false;
  if (r.type === "childList") return [...r.addedNodes, ...r.removedNodes].every(n => n.nodeType === 1 && n.matches(".glayer"));
  if (r.attributeName === "style") return e.matches(".optgrid, .optgrid > .opt");
  if (r.attributeName !== "class") return false;
  const was = names(r.oldValue), now = names(e.className);
  return [...was].filter(c => !now.has(c)).concat([...now].filter(c => !was.has(c))).every(c => GLIDE_CLS.test(c));
};
const listSeen = new MutationObserver(recs => { recs = recs.filter(r => !glassOwns(r) && !lockDraws(r) && !bandDraws(r)); if (!recs.length) return; listNote(recs); if (recs.every(r => wheelDraws(r) || glideDraws(r))) return; fitLinesSoon(); });
listSeen.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true });
// A card that stops being the selected one fades its tint out (the selection colour popped in and out):
// .selout keeps the selected look while --sel eases to 0 (list.css), whether the class was taken off the card or the
// card was drawn again without it (paintList)
const SEL_FADE_MS = 120;
function selOut(r) { r.classList.add("selout"); clearTimeout(r._selOut); r._selOut = setTimeout(() => r.classList.remove("selout"), SEL_FADE_MS + 40); }
const selSeen = new MutationObserver(recs => recs.forEach(m => { const e = m.target; if (e.classList.contains("row") && !e.classList.contains("sel") && /(^| )sel( |$)/.test(m.oldValue || "")) selOut(e); }));
selSeen.observe($("list"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
// a step that only finishes how new cards are drawn (fitting pills, clamping descriptions): what it sets is
// part of the card as drawn, not a change to it; anything noticed before it still counts
function listQuiet(fn) { listNote(listSeen.takeRecords().filter(r => !glassOwns(r) && !bandDraws(r))); const r = fn(); listSeen.takeRecords(); return r; }
// renderList hands over the screen in pieces, so an unchanged card is recognised from its text alone and is
// neither parsed nor compared in the page: a heading's markup, or a group as an array of its cards' markup.
// (a drawn card by its markup: fitting an area box can put another of its rows first)
const cardKey = e => e.__src !== undefined ? srcKey(e.__src) : e.matches(".unit") ? "u:" + (e.firstElementChild?.dataset.row || "") : e.matches(".shared") ? "s:" + (e.querySelector(".row")?.dataset.row || "") : e.dataset.row ? "r:" + e.dataset.row : e.dataset.h !== undefined ? "h:" + e.dataset.h : e.className;
const srcKey = t => { const r = /data-row="([^"]+)"/.exec(t); if (r) return (t.startsWith('<div class="unit"') ? "u:" : t.startsWith('<div class="shared"') ? "s:" : "r:") + r[1]; const h = /data-h="([^"]*)"/.exec(t); return h ? "h:" + h[1] : t.slice(0, 48); };
// ("I don't understand why there are dropped frames at all", even on the low-end opening): a card tapped
// in the menu drew its whole screen in the tap, and the page laid out the whole list several times (the draw, fitting
// the pills, the descriptions, the growth's first measure) before the growth's first frame: Feed about 250 ms of
// script and layout in the tap at a quarter of the speed (headless, CPU 4x: over 1 s), every frame in it dropped,
// whatever the opening level. The growth shows only the screen's first page, so the screen is drawn only that far
// in the tap: the parts below wait undrawn (growwait: no layout, no paint) and are drawn when the growth ends.
let growArm = 0, growHeld = null, growTrimAt = 0;
// the next draw of a new screen (a card's tap, in this task) lays out only parts that start above limit px
// The screen already drawn (the card of the screen shown last: it is not drawn again) waits below its first page too:
// laid out already, its places are all read first, then the parts below are marked (one layout, none after).
function growWaitArm(limit, card) {
  growArm = limit; setTimeout(() => { growArm = 0; }, 0);
  // A different destination replaces the hidden list. Only a return to
  // the same screen needs its existing rows measured and held.
  if (card?.dataset.group && card.dataset.group !== groupOf(section)?.id) return;
  if (card?.dataset.sec && card.dataset.sec !== section) return;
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
function setGrowArm(v) { return (growArm = v); } // set from another file
const GROW_ROW = 110; // px: about one card with its gap
function growHold(list, limit) {
  const ct = $("content"), top = el => (layoutPos(el, ct) || { y: 0 }).y;
  const wait = el => el.classList.add("growwait"), go = el => el.classList.remove("growwait");
  // The parts in order, a group followed by its cards, shown a page's worth at a time and read together: each read is a
  // layout, and shown one by one a page took one per heading and one per four cards. The first part that starts below
  // the page waits, with all after it; a group that does waits whole.
  const parts = [...list.children].flatMap(el => el.classList.contains("group") ? [el, ...el.children] : [el]);
  parts.forEach(wait);
  for (let i = 0, y = 0; i < parts.length;) {
    const some = parts.slice(i, i + Math.max(3, Math.ceil((limit - y) / GROW_ROW)));
    some.forEach(go);
    const at = some.map(top), past = at.findIndex(v => v >= limit);
    if (past >= 0) { some.slice(past).forEach(wait); break; }
    i += some.length; y = at.at(-1);
  }
  parts.forEach(el => { if (el.classList.contains("group") && el.classList.contains("growwait")) [...el.children].forEach(go); });
  const out = [...list.querySelectorAll(".growwait")]; if (out.length) growKeep(out);
}
// fitting the first page after the draw (pills in columns, descriptions, title lines) can make it taller: parts it
// pushed past the first page wait too (Dec 4: Player's Controls tab, two cards laid out at 794 and 903 px went to 994
// and 1274 px while the card grew)
function growTrim(list) {
  const limit = growTrimAt; growTrimAt = 0; if (!limit) return;
  const more = growBelow(list, limit); if (more.length) growKeep([...more, ...(growHeld || [])]);
}
function growKeep(els) { growHeld = els; setTimeout(() => { if (growHeld === els) growRelease(); }, 2000); } // (drawn at the latest then)
// the parts that waited are drawn, and fitted as every drawn card is (pills, descriptions, title lines)
// After a card's growth (soon) they are drawn a few at a time, nearest first, a slice of each frame (GROW_DRIP_MS)
// until all are: all of them were laid out, fitted and painted in the growth's last frame, so the screen landed and
// then stood still for that long ("animates and then hitches at the very last frames ... beyond the last frame",
// Dec 9; headless at a quarter of the speed: 120 to 280 ms in that one frame). They are all below the first page; a
// finger on the list, or anything drawing it again, draws the rest at once. (One card first, more as they prove quick:
// Watch page's next card holds a dozen sub-settings, and with three others it made one frame of 50 ms.)
const GROW_DRIP_MS = 4;
let growDrip = null;
function growRelease(soon) {
  if (!growDrip && !growHeld) return;
  let els = [...growDripStop(), ...(growHeld || [])];
  growHeld = tabHeld = null;
  // (a group that waited whole comes card by card too: Feed's 89 cards came in one frame, the longest after its card opened)
  if (soon) els = els.flatMap(el => { if (!el.classList.contains("group")) return [el]; const cs = [...el.children]; cs.forEach(c => c.classList.add("growwait")); el.classList.remove("growwait"); return cs; });
  if (soon && els.length) { growDrip = { els, batch: 1, ms: GROW_DRIP_MS, nodes: 180, raf: requestAnimationFrame(growDripStep) }; return; }
  growShow(els);
}
// A finger on the list just after it opened drew all that was left in that one frame (Feed: 97 cards, 47 to 64 ms at full
// speed), so the first scroll stuck. Drawn a few frames later instead, they still made it late (Dec 26: 28 late frames in
// a first fling at a quarter of the speed). So nothing is drawn while the list moves, or a finger has just landed on it, as
// long as a page of it is left below; with less left the parts come faster (growDripStep), and if the scroll does come
// near the end, the rest is drawn at once. (A finger on the preview may be a long press that goes to any card: faster,
// or all of it once a tap has left it waiting.)
const GROW_HURRY = { batch: 4, ms: 8, nodes: 500 }, GROW_QUIET = 150;
const growLeft = sc => sc.scrollHeight - sc.clientHeight - sc.scrollTop;
function growHurry(e) {
  const sc = $("scroller");
  if (growLeft(sc) < sc.clientHeight / 3 && sc.scrollTop > 0) return growRelease();
  if (!growDrip) growRelease(true);
  if (!growDrip) return;
  if (e.type === "scroll" || $("list").contains(e.target)) growDrip.quiet = performance.now() + GROW_QUIET;
  else if (growDrip.redrawn) growRelease(); else Object.assign(growDrip, GROW_HURRY);
}
// A redraw of the same screen leaves the parts still waiting to wait on (Dec 26: an Original / Morphe or a switch tapped
// while Feed was being drawn drew all of them in the tap, 429 to 602 ms at a quarter of the speed): a card drawn anew takes
// the place of the one that waited, and one that comes in among them waits as they do.
function growSwap(was, n) { const els = growDrip.els, i = els.indexOf(was); if (i >= 0) { n.classList.add("growwait"); els[i] = n; } }
function growJoin(box, n, next) {
  const by = next || box.lastElementChild, at = [by, next ? by.firstElementChild : by?.lastElementChild].find(e => e?.classList.contains("growwait")), i = growDrip.els.indexOf(at);
  if (i >= 0) { n.classList.add("growwait"); growDrip.els.splice(next ? i : i + 1, 0, n); }
}
// After it a page stands drawn below what is seen, for a card that is held where it was or folds others away; what
// folds more than that finds the rest drawn before the frame is shown (growDripStep, redrawn)
function growRoom() {
  const d = growDrip, sc = $("scroller"); if (!d) return;
  d.redrawn = true;
  for (let need; d.els.length && (need = sc.clientHeight - growLeft(sc)) > 0;) growShow(d.els.splice(0, Math.ceil(need / GROW_ROW) + 1).filter(el => el.isConnected));
  if (!d.els.length) growDripStop();
}
// Back and a tab switch do not need the outgoing list's scroll range. Keep its remaining
// work for a same-card return, with a new identity so old tab and safety timers cannot run.
function growPause() {
  if (!growDrip && !growHeld) return;
  growHeld = [...growDripStop(), ...(growHeld || [])];
  tabHeld = null;
}
function fitCards(cards, togglesReady = false) {
  fitLines({ querySelectorAll: q => cards.flatMap(n => [...n.querySelectorAll(q)]) }, togglesReady);
}
function growShow(els) {
  if (!els.length) return;
  listQuiet(() => {
    els.forEach(el => el.classList.remove("growwait"));
    fitOpts(els); fitCards(els, true); fitSums(els);
  });
  if (!growDrip?.els.length) liquidSoon(); // (their toggles and pills get their glass once all are drawn: showing a part is no change the glass watches for)
}
// A tab switch draws a long tab the same way: its first page in the switch, the rest once it has slid in (Feed, 131
// cards, stood still about half as long again before it showed). A finger on the screen draws the rest at once.
const TAB_LONG = 60; // cards; a shorter tab gains nothing, unless it was drawn ahead (ready.js): its first page is cut already
let tabHeld = null;
let growTarget = null;
// A search needs real positions through the hit. Keep one viewport of ordinary
// rows after it too, so centering it doesn't depend on when the next batch lands.
function growPastResult(list, key, limit) {
  const hit = list.querySelector(`[data-row="${key}"]`);
  if (!hit) return;
  const cards = [...list.children].flatMap(el => el.matches(".group") ? [...el.children] : [el]);
  const start = cards.findIndex(el => el.contains(hit));
  if (start < 0) return;
  let left = Math.ceil(limit / 36) + 2;
  for (let i = start + 1; i < cards.length; i++) {
    const el = cards[i];
    if (el.matches(".row:not(.dis), .unit:has(> .row:not(.dis))") && --left === 0) {
      const rest = cards.slice(i + 1);
      rest.forEach(c => c.classList.add("growwait"));
      if (rest.length) growKeep(rest);
      return;
    }
  }
}
// (from: how far down the list stands)
function drawTab(draw, ms, key = null, from = 0) {
  const m = MEMBERS[section];
  if (!INAPP || !m || (m.live.length + m.misc.length < TAB_LONG && !ready.has(section))) { draw(); return; }
  growArm = from + (readyRoom || $("scroller").clientHeight || innerHeight);
  growTarget = key;
  try { draw(); } finally { growArm = 0; growTarget = null; }
  const els = tabHeld = growHeld; if (els) setTimeout(() => { if (growHeld === els) growRelease(true); }, ms);
}
function growDripStep() {
  const d = growDrip; if (!d) return;
  const sc = $("scroller"), left = growLeft(sc), now = performance.now();
  if (sc.scrollTop !== d.at) { if (d.at !== undefined) { d.quiet = now + GROW_QUIET; d.ms = GROW_HURRY.ms; d.nodes = GROW_HURRY.nodes; } d.at = sc.scrollTop; } // (once it rests, the rest soon)
  const ends = d.redrawn || (sc.scrollTop > 0 && now >= progScrollUntil);
  if (ends && left < sc.clientHeight / 3) return growRelease();
  if (left > sc.clientHeight && now < d.quiet) { d.raf = requestAnimationFrame(growDripStep); return; }
  const { batch, ms, nodes: most } = left < sc.clientHeight && (ends || now < d.quiet) ? GROW_HURRY : d; d.batch = Math.max(d.batch, batch);
  // A single group can contain more controls than a dozen simple rows.
  // Give dense groups their own frame without reordering pending cards.
  const t0 = performance.now();
  let count = 0, nodes = 0;
  while (count < d.batch && count < d.els.length) {
    const size = d.els[count].getElementsByTagName("*").length + 1;
    if (count && nodes + size > most) break;
    nodes += size;
    count++;
  }
  growShow(d.els.splice(0, count).filter(el => el.isConnected));
  const cost = Math.max(.25, performance.now() - t0);
  d.batch = Math.max(1, Math.min(12, d.batch + 2, Math.floor(d.batch * ms / cost)));
  if (d.els.length) d.raf = requestAnimationFrame(growDripStep); else growDrip = null;
}
function growDripStop() { const d = growDrip; growDrip = null; if (!d) return []; cancelAnimationFrame(d.raf); return d.els.filter(el => el.isConnected); }
// A fling, focus traversal or accessibility scroll needs real geometry. A tap on
// navigation, a dialog or the menu does not. Wait for a committed switch to pause.
// (nor the focus a finger's own tap gives the control under it, which is drawn; any other focus, a key's or a screen
// reader's, still does. A tap that folds a section or a card's sub-settings finds all that will move)
const TAP_FOCUS_MS = 1000;
let fingerAt = -TAP_FOCUS_MS;
function growInput(e) {
  if (e.type === "pointerdown" && $("scroller").contains(e.target)) fingerAt = performance.now();
  if (!growDrip && !(growHeld && growHeld === tabHeld)) return;
  if (e.type === "keydown") {
    if (!["Tab", "ArrowUp", "ArrowDown", "PageUp", "PageDown", "Home", "End", " "].includes(e.key)) return;
    fingerAt = -TAP_FOCUS_MS;
  } else if (!$("scroller").contains(e.target) || $("tabs").contains(e.target)) return;
  else if (/^(touch|pointer|scroll|wheel)/.test(e.type)) return growHurry(e);
  else if (e.type === "focusin" ? performance.now() - fingerAt < TAP_FOCUS_MS : !e.target.closest(".band, .kidbtn")) return;
  growRelease();
}
["touchstart", "wheel", "pointerdown", "keydown", "focusin", "click"].forEach(t => document.addEventListener(t, growInput, { capture: true, passive: true }));
$("scroller").addEventListener("scroll", e => { if (e.target.scrollTop > 0 && performance.now() >= progScrollUntil) growInput(e); }, { passive: true });
function discardPendingCards() {
  growHeld = tabHeld = null; growDripStop();
  cancelAnimationFrame(fitLinesRaf); fitLinesRaf = 0;
}
function paintList(list, parts, ...marks) {
  const same = list.__cards === true && list.dataset.view === section;
  // (all of them, as before, for a list on its way in or behind the menu, and when the selected card is one of them: it is
  // about to be scrolled to)
  if (!same) discardPendingCards();
  else if ((growHeld && growHeld !== tabHeld) || (selected && list.querySelector(`[data-row="${CSS.escape(selected)}"]`)?.closest(".growwait"))) growRelease();
  else if (growHeld) growRelease(true);
  listNote(listSeen.takeRecords());
  if (same) list.getAnimations({ subtree: true }).forEach(a => { const t = a.effect && a.effect.target, c = t && cardOf(t); if (c) listTouched.add(c); });
  else list.textContent = "";
  const fresh = [], tpl = document.createElement("template");
  const make = t => { tpl.innerHTML = t; const n = tpl.content.firstElementChild; n.__src = t; fresh.push(n); return n; };
  const isGroup = e => e.classList.contains("group");
  // one level: what left the screen goes, what is unchanged stays, the rest is made new in its place
  const walk = (box, items) => {
    const keys = new Set(items.map(t => Array.isArray(t) ? "" : srcKey(t)));
    let cur = box.firstElementChild;
    for (const t of items) {
      while (cur && !isGroup(cur) && !keys.has(cardKey(cur))) { const nx = cur.nextElementSibling; cur.remove(); cur = nx; }
      if (Array.isArray(t)) {
        if (cur && isGroup(cur)) { walk(cur, t); cur = cur.nextElementSibling; }
        else { const g = document.createElement("div"); g.className = "group"; t.forEach(c => g.appendChild(make(c))); if (growDrip) growJoin(box, g, cur); box.insertBefore(g, cur); }
        continue;
      }
      if (cur && cur.__src === t && !listTouched.has(cur)) { cur = cur.nextElementSibling; continue; } // kept
      const n = make(t);
      if (cur && !isGroup(cur) && cardKey(cur) === cardKey(n)) {
        const nx = cur.nextElementSibling, was = (cur.matches(".row.sel") ? [cur] : [...cur.querySelectorAll(".row.sel")]).map(r => r.dataset.row);
        // (a toggle keeps the width its group had, evenToggles: without it the whole list was laid out twice)
        cur.querySelectorAll(".lt7[style]").forEach(o => { const w = o.style.getPropertyValue("--lt-half"), t = w && n.querySelector(`.lt7[data-sw="${o.dataset.sw}"]`); if (t && !t.closest(".row.hide")) t.style.setProperty("--lt-half", w); });
        if (growDrip) growSwap(cur, n);
        cur.replaceWith(n); cur = nx;
        was.forEach(k => { const r = n.matches(`.row[data-row="${k}"]`) ? n : n.querySelector(`.row[data-row="${k}"]`); if (r && !r.classList.contains("sel")) selOut(r); }); // (its tint fades out)
      } else { if (growDrip) growJoin(box, n, cur); box.insertBefore(n, cur); }
    }
    while (cur) { const nx = cur.nextElementSibling; cur.remove(); cur = nx; }
  };
  walk(list, parts);
  // (the marks go on before the browser first looks at the new cards, so nothing moves from how they were without them.
  // Cards of a redraw waited one pass as .painting for that: each was then styled twice at every tap, Dec 24)
  for (const m of marks) m(list);
  const held = growArm && !same ? growArm : 0;
  if (held && growTarget) growPastResult(list, growTarget, held);
  else if (held) growHold(list, held);
  growArm = 0;
  growTrimAt = growTarget ? 0 : held;
  list.__cards = true; listTouched.clear(); listSeen.takeRecords(); // the draw itself is not a change
  return fresh;
}
// the list's part in screens drawn ahead (ready.js): what it notes of the screen on show, taken down and put back, and
// the parts of one drawn ahead taking the place of the last screen's
function growState(s) { if (s) { [growHeld, tabHeld] = s; listTouched.clear(); s[2].forEach(c => listTouched.add(c)); } else listNote(listSeen.takeRecords()); return [growHeld, tabHeld, [...listTouched]]; }
function listTake(from) {
  const list = $("list"); discardPendingCards();
  list.replaceChildren(...from.childNodes); list.dataset.view = section; list.__cards = true; listSeen.takeRecords();
}
// (its parts below the first page wait as after any draw, only if the tap asked for that and goes to no card of it; a list of its own, or the timer
// that growKeep set as the screen was drawn ahead would draw them all in the middle of the growth)
function growTake() { if (growHeld) growKeep([...growHeld]); if (!growArm || growTarget) growRelease(); growArm = growTrimAt = 0; }
const secInfo = () => SECTIONS.find(s => s.id === section);

function renderBar() {
  const s = secInfo(), g = groupOf(section);
  const labWas = $("secLabel").textContent;
  $("secLabel").textContent = grouped ? g.title : s.title; textSwap($("secLabel"), labWas);
  $("secIcon").innerHTML = `<path d="${P[grouped ? g.icon : s.icon] || P.list}"/>`;
  renderTabs();
  $("btnReset").disabled = !Object.keys(defaults).some(k => state[k] !== defaults[k] && JSON.stringify(state[k]) !== JSON.stringify(defaults[k]));
  // the screen menu is drawn now only while it can be seen; a change made in a screen (every tap redraws
  // the bar) leaves it for a quiet moment instead, off the tap's own frames, and opening it draws it first
  // (and not while it is being left for a screen, select.js quickSection: on the phone, the menu
  // was built again on the very tap that left it, so the first frame of the screen's growth showed its pill
  // rows without their words, drawn a frame late, and the tap's frame took that much longer)
  if ((pickerOpen && !pickLeaving) || !$("pickGrid").firstChild) paintPicker(); else { pickDirty = true; clearTimeout(pickLater); pickLater = setTimeout(paintPickerLater, pickLeaving ? 900 : PICK_QUIET); }
}
let pickDirty = false, pickLater = 0, pickLeaving = false;
// how long the screen stays quiet before the unseen menu is drawn again (400 ms drew it between quick taps on one
// toggle: part of the freeze tapping Niconico comments on and off made; opening it draws it anyway)
const PICK_QUIET = 1200;
// (never while a screen still grows out of its card: building the unseen menu then took frames from the growth; the
// emulator, Dec 2)
function paintPickerLater() { if (!pickDirty) return; if (document.querySelector(".editor")?._grow) { pickLater = setTimeout(paintPickerLater, 300); return; } if (window.requestIdleCallback) requestIdleCallback(() => { if (pickDirty && !pickerOpen) paintPicker(); }, { timeout: 1000 }); else paintPicker(); }
function setPickLeaving(v) { return (pickLeaving = v); } // set from another file
// No card shows as the current one until a screen has been opened from the menu (or search):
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
  // a group card (design D): a rail on the left with the icon and the number of settings,
  // the group's name and one line per tab on the right
  const gpick = (x, i) => { const n = tabsOf(x).reduce((a, [t]) => a + MEMBERS[t].live.length + MEMBERS[t].misc.length, 0);
    return `<button class="pick gcard" role="menuitem" data-group="${x.id}" aria-current="${x === g}" style="transition-delay:${i * 12}ms"><span class="gc-rail"><span class="pi">${I(x.icon)}</span><span class="gc-n"><b>${n}</b><small>settings</small></span></span><span class="gc-body"><span class="gc-t">${esc(x.title)}${screenMark(x.id)}</span><span class="gc-tabs">${tabsOf(x).map(([id, t]) => `<span data-tab="${id}">${esc(t)}</span>`).join("")}</span></span></button>`; };
  const html = (grouped ? `<div class="pg pvis pgroups">${orderedGroups().map(gpick).join("")}</div>` : `<div class="pg pvis">${SECTIONS.map(pick).join("")}</div>`)
    // Settings design: the UI design and the list design, two rows of one look together, then
    // Group screens into tabs with the Off / On toggle used everywhere else, no description; Disable redesign
    // moved to the top bar (#barOff)
    + `<div class="themerow uirow"><span class="pi">${I("palette")}</span><div class="tt">UI design${theme === "glass" && glassTier !== null ? `<small>${GLASS_TIER_NAMES[glassTier]}${typeof glassForced === "number" ? " (forced)" : ""}</small>` : ""}</div>${seg3("UI design", "ui", UI_DESIGNS, theme, uiOff())}</div>`
    + `<div class="themerow uirow"><span class="pi">${I("list")}</span><div class="tt">Settings design</div>${seg3("Settings design", "design", LIST_DESIGNS, design)}</div>`
    + `<div class="themerow simrow"><div class="themetog" data-group-toggle role="menuitemcheckbox" aria-checked="${grouped}"><span class="pi">${I("layers")}</span><div class="tt">Group screens into tabs</div>${groupToggle(grouped)}</div></div>`;
  // Drawn again only when something in it changed (card opens hitch, more after visiting other cards;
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
// Reset order sits in the top bar while the menu is open, between its title and search (its own
// line under the cards cost them room; web and app alike). press.js askOrderReset; greyed out until the
// screens have been moved.
{ const b = document.createElement("button"); b.id = "barOrd"; b.className = "ordreset barord"; b.dataset.orderReset = ""; b.title = "Hold a screen to move it. This restores Morphe's order.";
  b.innerHTML = `${I("reset")}<span class="ofl">Reset order</span>`; b.onclick = () => askOrderReset(); $("btnSearch").before(b); }
// Disable redesign sits in the top bar while the menu is open, right of the back arrow, on one line
// (it took a corner of the menu's last row); press.js [data-editor-off] asks first
{ const b = document.createElement("button"); b.id = "barOff"; b.className = "offnew baroff"; b.dataset.editorOff = "";
  b.innerHTML = `${I("power")}<span class="ofl">Disable</span>`; b.onclick = () => askEditorOff(); $("btnBack").after(b); }
// An icon's drawing rarely fills its 24 px box evenly (a gear sits a little low, a play triangle to one
// side), so an icon centred by its box looks off centre in a round pill: each one is moved so the
// drawing itself is centred ("slightly offset downwards"). For any .pi icon, whatever the set.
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
// build puts its development checkmarks there (override("screenMark"), kept off this repo). A section
// id or a group id comes in; the mark's HTML goes out.
let screenMark = id => "";
hook("screenMark", f => { screenMark = f; });
// settings approved without a preview: a tab id approves all of its settings that have none, a key one setting
const NO_PREVIEW_OK = new Set(["fullscreen", "player", "morphe_custom_seekbar_thumb_file", "morphe_swipe_seek_sensitivity"]);
// A title's mark stays on the line of its last word: "Seekbar&Gestures" put its mark alone on a second line in
// the web menu. The last word and the mark share one unbreakable span; fitWords counts the mark.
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
// The tour keeps its own place (it jumped to random numbers): it used to start each step from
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
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { cardOf, listNote, fitLinesSoon, listSeen, listQuiet, growHeld, growWaitArm, setGrowArm, growTrim, growDrip,
  growRelease, growRoom, growPause, fitCards, drawTab, discardPendingCards, paintList, growState, listTake, growTake,
  renderBar, pickDirty, setPickLeaving, chooseCard, groupToggle, groupTogglePut, paintPicker, screenMark,
  NO_PREVIEW_OK };
expose({ listTouched: () => listTouched, cardOf: () => cardOf, listNote: () => listNote, fitLinesRaf: () => fitLinesRaf,
  fitLinesSoon: () => fitLinesSoon, lockDraws: () => lockDraws, wheelDraws: () => wheelDraws, BAND_CLS: () => BAND_CLS,
  clsSet: () => clsSet, bandDraws: () => bandDraws, GLIDE_CLS: () => GLIDE_CLS, names: () => names,
  glideDraws: () => glideDraws, listSeen: () => listSeen, SEL_FADE_MS: () => SEL_FADE_MS, selOut: () => selOut,
  selSeen: () => selSeen, listQuiet: () => listQuiet, cardKey: () => cardKey, srcKey: () => srcKey,
  growArm: () => growArm, growHeld: () => growHeld, growTrimAt: () => growTrimAt, growWaitArm: () => growWaitArm,
  growBelow: () => growBelow, setGrowArm: () => setGrowArm, GROW_ROW: () => GROW_ROW, growHold: () => growHold,
  growTrim: () => growTrim, growKeep: () => growKeep, GROW_DRIP_MS: () => GROW_DRIP_MS, growDrip: () => growDrip,
  growRelease: () => growRelease, GROW_HURRY: () => GROW_HURRY, GROW_QUIET: () => GROW_QUIET, growLeft: () => growLeft,
  growHurry: () => growHurry, growSwap: () => growSwap, growJoin: () => growJoin, growRoom: () => growRoom,
  growPause: () => growPause, fitCards: () => fitCards, growShow: () => growShow, TAB_LONG: () => TAB_LONG,
  tabHeld: () => tabHeld, growTarget: () => growTarget, growPastResult: () => growPastResult, drawTab: () => drawTab,
  growDripStep: () => growDripStep, growDripStop: () => growDripStop, TAP_FOCUS_MS: () => TAP_FOCUS_MS,
  fingerAt: () => fingerAt, growInput: () => growInput, discardPendingCards: () => discardPendingCards,
  paintList: () => paintList, growState: () => growState, listTake: () => listTake, growTake: () => growTake,
  secInfo: () => secInfo, renderBar: () => renderBar, pickDirty: () => pickDirty, pickLater: () => pickLater,
  pickLeaving: () => pickLeaving, PICK_QUIET: () => PICK_QUIET, paintPickerLater: () => paintPickerLater,
  setPickLeaving: () => setPickLeaving, menuChosen: () => menuChosen, chooseCard: () => chooseCard,
  markCurrent: () => markCurrent, groupToggle: () => groupToggle, groupTogglePut: () => groupTogglePut,
  paintPicker: () => paintPicker, ICON_INK: () => ICON_INK, inkOffset: () => inkOffset, centreIcons: () => centreIcons,
  screenMark: () => screenMark, NO_PREVIEW_OK: () => NO_PREVIEW_OK, ampBreak: () => ampBreak, markLast: () => markLast,
  DEV_WEB: () => DEV_WEB, tourKeys: () => tourKeys, tourAt: () => tourAt, tourGo: () => tourGo,
  tourLabel: () => tourLabel, tourOpen: () => tourOpen },
  { fitLinesRaf: v => (fitLinesRaf = v), fitLinesSoon: v => (fitLinesSoon = v), selOut: v => (selOut = v),
  listQuiet: v => (listQuiet = v), growArm: v => (growArm = v), growHeld: v => (growHeld = v),
  growTrimAt: v => (growTrimAt = v), growWaitArm: v => (growWaitArm = v), growBelow: v => (growBelow = v),
  setGrowArm: v => (setGrowArm = v), growHold: v => (growHold = v), growTrim: v => (growTrim = v),
  growKeep: v => (growKeep = v), growDrip: v => (growDrip = v), growRelease: v => (growRelease = v),
  growHurry: v => (growHurry = v), growSwap: v => (growSwap = v), growJoin: v => (growJoin = v),
  growRoom: v => (growRoom = v), growPause: v => (growPause = v), fitCards: v => (fitCards = v),
  growShow: v => (growShow = v), tabHeld: v => (tabHeld = v), growTarget: v => (growTarget = v),
  growPastResult: v => (growPastResult = v), drawTab: v => (drawTab = v), growDripStep: v => (growDripStep = v),
  growDripStop: v => (growDripStop = v), fingerAt: v => (fingerAt = v), growInput: v => (growInput = v),
  discardPendingCards: v => (discardPendingCards = v), paintList: v => (paintList = v), growState: v => (growState = v),
  listTake: v => (listTake = v), growTake: v => (growTake = v), renderBar: v => (renderBar = v),
  pickDirty: v => (pickDirty = v), pickLater: v => (pickLater = v), pickLeaving: v => (pickLeaving = v),
  paintPickerLater: v => (paintPickerLater = v), setPickLeaving: v => (setPickLeaving = v),
  menuChosen: v => (menuChosen = v), paintPicker: v => (paintPicker = v), inkOffset: v => (inkOffset = v),
  centreIcons: v => (centreIcons = v), screenMark: v => (screenMark = v), tourKeys: v => (tourKeys = v),
  tourAt: v => (tourAt = v), tourGo: v => (tourGo = v), tourLabel: v => (tourLabel = v),
  tourOpen: v => (tourOpen = v) });
