"use strict";
// Pointer handling (tap, hold, drag), list controls, tabs and the menus.
import "./select.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, textSwap } from "./dom.js";
import { motion } from "./motion.js";
import { I, esc, GROUPS, grouped, setGrouped, groupOf, tabOrder, openingTab, A, section, mode, selected, PREF,
  setSelected, setModeValue, state, setPref, store, defaults, V, shown, SHOWS_NOTHING_UNLESS, parentsOk, design,
  setDesign, shownTitle, DRAWS_NOTHING, entryLabel, tapFeel } from "./core.js";
import { trayOpen, returnTo, pickerOpen, setReturnTo, setTrayOpen } from "./scenes/sections.js";
import { SCN } from "./stories/kit.js";
import { inVersion, YT_APP } from "./stories/version.js";
import { glideFresh, glides, liveScenario, playScenario, stopScenario } from "./stories/section-order.js";
import { stopDemo } from "./demos/engine.js";
import { DEMOS, LIVE_HUD, startDemo } from "./demos/gestures.js";
import { sectionOf } from "./stories/members.js";
import { renderBar, chooseCard, groupTogglePut } from "./list.js";
import { markTab, setCustomOrder, applyOrder, setGroupOrder, pickSuppress, setPicker, menuSwap, setStageStale,
  renderStage } from "./list-menu.js";
import { sameVal, listNumeric, listJSON, listItems, setLchPeek, inlineSwOf, listChoose, listAdd, listRemove,
  listSet } from "./list-controls.js";
import { blockerOf, availKeys } from "./list-needs.js";
import { choiceDialog, pickDialog, textDialog, orderDialog, colCss, colorPop, runActionRow } from "./list-dialogs.js";
import { FILE_PICK, slideLine } from "./list-fit.js";
import { pickedFiles, peekPar, lastOpen, setPeekPar, collapsed, keepFold, byPlaceOf,
  renderList } from "./list-render.js";
import { GLIDE_REDUCED, toggleGlide, modeButtons, optSnap, optGlide, bandBody, toggleBand } from "./list-glide.js";
import { searching, setQuery, setFromResults, setSearch, openResult, commit } from "./list-search.js";
import { setCardTap, DLG_CLOSE_MS, openDialog, dlgFit, dlgGlide, closeDialog, popFrom } from "./list-popups.js";
import { designPopup, seg3Snap, borrowPopup } from "./list-changes.js";
import { snack, touchSel, highlight, flashRow, takeMeHigh, scrollRowIntoView } from "./interactions.js";
import { openFor, selectQuiet, select, ghostTimers, ghost, canToggle, toggle, changeRefused, afterChange, fromColor,
  ensureMod, coerce, quickSection, menuCovers, switchSection, goToSetting } from "./select.js";
import { theme, uiNo, uiPick, lensMap, lensInstance, LENS_WHEEL, motionLensOK } from "./layout.js";
import { ABERR, liquidTier, TAB_GLASS_HOLD, liquidCancel } from "./liquid.js";
import { tutOnce } from "./tutorial.js";

// press handling (tap vs hold), shared by stage and list
let press = null;
const LONG = 480, PRESS_LEAD = 120; // hold length; with touch, how long a finger stays put before the hold shows
// Mouse drag scrolls the preview's feeds and strips, like a finger would on the phone.
let drag = null;
function scrollTargets(t) {
  const out = []; const stage = $("stage");
  for (let p = t; p && p !== stage && p.nodeType === 1; p = p.parentElement) {
    const cs = getComputedStyle(p);
    if (!p.classList.contains("inner-scroll") && p.scrollWidth > p.clientWidth + 1 && /auto|scroll/.test(cs.overflowX)) out.push([p, "x"]);
    if (p.scrollHeight > p.clientHeight + 1 && /auto|scroll/.test(cs.overflowY)) out.push([p, "y"]);
  }
  return out;
}
// a card's own controls: a press on them is theirs, not the card's
const OWN_PRESS = ".sw,.lt7,input,select,textarea,button.opt,.selbtn,.lst,.lreset,.filepick,.goto,.kidbtn,[data-tray],.wheel";
function down(e) {
  if (e.button > 0) return;
  // a second finger is no hold: it ends the first one's (its press took the first's place, whose hold look then stayed)
  if (e.isPrimary === false) { cancelPress(); return; }
  if (e.pointerType === "mouse" && e.target.closest("#stage")) drag = { x: e.clientX, y: e.clientY, t: e.target, on: false };
  // tapping a switch flips it straight away (the row itself keeps tap = select, hold = switch)
  if (e.target.closest(OWN_PRESS) && !e.target.closest(".bandbtn")) return; // (a value wheel selects on its own press)
  const go = byPlaceOf(section) && !!e.target.closest("#list");
  const el = e.target.closest(go ? "[data-k], .band" : "[data-k]"); if (!el) return;
  const k = el.dataset.k; const from = el.closest("#stage") ? "stage" : "list";
  // holding only does something for settings it can switch (on/off, or a short list it can step
  // through); for a slider, colour or text field the hold ring would charge up to nothing
  if (!go && !canToggle(k)) { press = { el, k, from, x: e.clientX, y: e.clientY, long: false }; return; }
  // A finger that lands to scroll the list must not light up the hold (the hold ring flashed
  // on every fling). With touch the ring shows only once the finger has stayed put a moment; it then
  // runs the rest of the hold from nothing (--press-dur), so it still completes at LONG. (It used to start a
  // quarter of the way in: a swipe that began slowly popped a quarter of the hold line, and of a hidden part
  // in the preview, into view and out again, the flashing seen while scrolling.)
  const lead = e.pointerType === "touch" ? PRESS_LEAD : 0;
  const show = () => {
    if (!press || press.el !== el) return;
    el.style.setProperty("--press-dur", LONG - lead + "ms"); el.classList.add("pressing");
    if (from === "stage" && el.classList.contains("off")) { (ghostTimers.get(k) || []).forEach(clearTimeout); ghostTimers.delete(k); el.classList.remove("ghost-out"); el.classList.add("charging"); }
  };
  press = { el, k, from, x: e.clientX, y: e.clientY, long: false };
  if (lead) press.vis = setTimeout(show, lead); else show();
  // holding a preview element brings its setting into view while the hold is still charging
  if (from === "stage") press.peek = setTimeout(() => { if (!press || press.k !== k) return; document.querySelectorAll(".row.sel").forEach(r => r.classList.remove("sel")); document.querySelector(`[data-row="${k}"]`)?.classList.add("sel"); const o = openFor(k); setTimeout(() => scrollRowIntoView(k, true), o ? 300 : 0); }, 160);
  press.t = setTimeout(() => { if (!press) return; press.long = true; el.classList.remove("pressing"); if (go) { goToPlace(el); return; } touchSel(k); toggle(k); if (from === "stage") setTimeout(() => scrollRowIntoView(k, true), 30); }, LONG);
}
// Press looks (:active scale, tint, the toggle's stretching thumb) wait the same moment with touch: until
// then the parts under the finger have .touchwait and the CSS :active rules don't apply. A finger that starts scrolling
// keeps them off until it lifts (pointercancel comes without a pointerup, so touchend ends it).
// (On <html> the class made the browser style every button and card of the page anew as the finger came down and again
// as it lifted, inside the tap: 134 to 181 parts, Dec 23.)
let pressWaits = [];
function pressWait(el) {
  pressWaits.forEach(e => { e.classList.remove("touchwait"); if (!e.classList.length) e.removeAttribute("class"); }); pressWaits = [];
  for (; el && !el.matches("#list, #picker, #dlg, #app"); el = el.parentElement) { el.classList.add("touchwait"); pressWaits.push(el); }
}
(() => {
  let t = 0, x0 = 0, y0 = 0;
  const end = () => { clearTimeout(t); pressWait(null); };
  document.addEventListener("pointerdown", e => { if (e.pointerType !== "touch") return; x0 = e.clientX; y0 = e.clientY; clearTimeout(t); pressWait(e.target); t = setTimeout(end, PRESS_LEAD); }, true);
  document.addEventListener("pointermove", e => { if (e.pointerType === "touch" && Math.hypot(e.clientX - x0, e.clientY - y0) > 10) clearTimeout(t); }, true);
  document.addEventListener("pointercancel", e => { if (e.pointerType === "touch") clearTimeout(t); }, true);
  document.addEventListener("pointerup", e => { if (e.pointerType === "touch") end(); }, true);
  document.addEventListener("touchend", end, true); document.addEventListener("touchcancel", end, true);
})();
function cancelPress() { if (press) { clearTimeout(press.t); clearTimeout(press.peek); clearTimeout(press.vis); press.el.classList.remove("pressing", "charging"); press = null; } }
function move(e) {
  if (press && Math.hypot(e.clientX - press.x, e.clientY - press.y) > 10) cancelPress();
  if (!drag || !(e.buttons & 1)) { drag = null; return; }
  const dx = e.clientX - drag.x, dy = e.clientY - drag.y;
  if (!drag.on && Math.hypot(dx, dy) < 8) return;
  if (!drag.on) { drag.on = true; const ts = scrollTargets(drag.t); drag.box = (ts.find(([, ax]) => ax === (Math.abs(dx) > Math.abs(dy) ? "x" : "y")) || ts[0] || [null])[0]; $("stage").classList.add("dragging"); }
  if (drag.box) { drag.box.scrollLeft -= dx; drag.box.scrollTop -= dy; }
  drag.x = e.clientX; drag.y = e.clientY;
}
document.addEventListener("pointerup", () => { if (drag) { drag = null; $("stage").classList.remove("dragging"); } });
function up() {
  if (!press) return;
  clearTimeout(press.t); clearTimeout(press.peek); clearTimeout(press.vis); press.el.classList.remove("pressing", "charging");
  const { k, from, long } = press; press = null;
  if (long || !k) return; // (no setting: a heading in New, its click folds it)
  const a = A[k];
  if (mode === "mod" && a && (a.kind === "vis" || a.kind === "overlay") && !shown(k)) {
    if (from === "stage") ghost(k, false);
    select(k, from);
    if (from !== "stage" && document.querySelector(`#stage [data-k="${k}"]`)) ghost(k);
  } else select(k, from);
}
// In New, a hold or a double tap goes to where the setting lives, on a heading to that tab (Dec 28, Max: "double click or
// click and hold the drop downs listing the new settings, it should take me to the target tab/setting"). Back returns to
// New where its list stood. Its cards' own hold (switch the setting) is left to their toggles there.
let lastTap = { at: 0 }, downOn = null, wentPlace = false;
function goToPlace(el) {
  const head = el.closest(".band"), rowIn = e => e.matches("[data-row]") ? e : e.querySelector("[data-row]");
  const k = (head ? bandBody(head).map(rowIn).find(Boolean) : el.closest("[data-row]"))?.dataset.row; if (!k) return;
  const back = { tab: section, top: $("scroller").scrollTop };
  wentPlace = true; if (head) switchSection(sectionOf(k)); else goToSetting(k);
  setFromResults(back);
}
window.addEventListener("pointerdown", e => {
  wentPlace = false; downOn = null; if (!byPlaceOf(section) || !e.target.closest("#list") || (e.target.closest(OWN_PRESS) && !e.target.closest(".band"))) return;
  downOn = e.target.closest(".band, [data-row]");
}, true);
$("list").addEventListener("click", e => { if (wentPlace) e.stopImmediatePropagation(); }, true); // (the finger lifting after the hold: not a tap on what is there)
// Two taps in the same spot mean the card the first one went down on: that one can open the preview over it, or move the list.
window.addEventListener("click", e => {
  if (wentPlace || !byPlaceOf(section)) return;
  const { el, at, x, y } = lastTap, twice = el && e.timeStamp - at < 350 && Math.hypot(e.clientX - x, e.clientY - y) < 24;
  lastTap = twice ? { at: 0 } : { at: e.timeStamp, el: downOn, x: e.clientX, y: e.clientY }; if (!twice) return;
  if (!el.contains(e.target)) e.stopImmediatePropagation();
  setTimeout(() => goToPlace(el)); // (after the heading's own second tap, which folds it back)
}, true);
// a section band folds and unfolds what it heads (list-glide.js toggleBand)
$("list").addEventListener("click", e => { const h = e.target.closest(".band"); if (h && !e.target.closest("button")) { e.stopPropagation(); toggleBand(h); } });
$("list").addEventListener("keydown", e => { const h = e.target.closest && e.target.closest(".band"); if (h && (e.key === "Enter" || e.key === " ")) { e.preventDefault(); toggleBand(h); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-act]"); if (b && !b.disabled) { e.stopPropagation(); select(b.dataset.act, "list"); runActionRow(b.dataset.act); } });
$("list").addEventListener("change", e => {
  const inp = e.target.closest("input[data-file]"); if (!inp || !inp.files || !inp.files[0]) return;
  const k = inp.dataset.file, file = inp.files[0], fp = FILE_PICK[k];
  if (fp && fp.only && !fp.only.test(file.name)) { inp.value = ""; snack(fp.bad); return; } // Morphe turns it down the same way
  if (pickedFiles[k]) URL.revokeObjectURL(pickedFiles[k]);
  pickedFiles[k] = URL.createObjectURL(file);
  const before = state[k]; setPref(k, file.name); afterChange(k, before);
});
["stage", "list"].forEach(id => {
  const el = $(id);
  el.addEventListener("pointerdown", down); el.addEventListener("pointermove", move);
  el.addEventListener("pointerup", up); el.addEventListener("pointercancel", cancelPress);
  el.addEventListener("pointerleave", e => { if (e.target === el) cancelPress(); });
  el.addEventListener("contextmenu", e => { if (e.target.closest("[data-k]")) e.preventDefault(); });
});
// The tray of buttons that are off grows out of its pill and shrinks back into it (popFrom), like a dialog:
// the stage is redrawn without it, so a copy of it shrinks over the new drawing and goes.
function setTray(open) {
  const old = !open && $("stage").querySelector(".tray"), ghost = old && old.cloneNode(true);
  // (the selection is only put back on the new drawing: no flash, or a part over the whole preview, such as
  // Player controls background, lit up the whole preview at every press of the pill)
  setTrayOpen(open); renderStage(); if (selected) highlight(selected, false);
  const pill = $("stage").querySelector("[data-tray]");
  if (open) { const t = $("stage").querySelector(".tray"); if (t) { t.style.animation = "none"; popFrom(t, pill, true); } }
  else if (ghost) {
    const host = $("stage").querySelector(".video") || $("stage"); ghost.style.animation = "none"; ghost.style.pointerEvents = "none"; ghost.setAttribute("aria-hidden", "true");
    ghost.querySelectorAll("[data-k]").forEach(x => { x.removeAttribute("data-k"); }); host.appendChild(ghost);
    if (!popFrom(ghost, pill, false, () => ghost.remove())) ghost.remove();
  }
}
$("stage").addEventListener("click", e => {
  if (e.target.closest("[data-tray]")) { setTray(!trayOpen); return; }
  if (trayOpen && !e.target.closest(".tray") && !e.target.closest("[data-k]")) setTray(false);
});
// mouse wheel scrolls horizontal strips (action bars, chips)
$("app").addEventListener("wheel", e => {
  if (!e.target.closest("#stage") || Math.abs(e.deltaY) <= Math.abs(e.deltaX)) return;
  const ts = scrollTargets(e.target);
  const y = ts.find(([b, ax]) => ax === "y" && (e.deltaY > 0 ? b.scrollTop + b.clientHeight < b.scrollHeight - 1 : b.scrollTop > 0));
  if (y) return; // native vertical scroll
  const x = ts.find(([, ax]) => ax === "x");
  if (x) { x[0].scrollLeft += e.deltaY; e.preventDefault(); }
}, { passive: false });
// the list editor's + comes up once there is something to add (list.css .ladd.has)
$("list").addEventListener("input", e => { const inp = e.target.closest && e.target.closest("[data-lin]"); if (inp) inp.closest(".ladd")?.classList.toggle("has", !!inp.value.trim()); });
$("list").addEventListener("keydown", e => {
  if (e.key === "Enter" && e.target.matches("[data-res]")) { openResult(e.target.dataset.res); e.preventDefault(); return; }
  const row = e.target.closest("[data-row]"); if (!row || e.target !== row) return;
  if (e.key === "Enter") { select(row.dataset.row, "list"); e.preventDefault(); }
  if (e.key === " ") { toggle(row.dataset.row); e.preventDefault(); }
});
// the shared list editor: remove a chip, add an entry with + or Enter
const listMsg = (k, msg) => { const box = document.querySelector(`[data-lst="${k}"]`); if (!box) return; box.querySelector(".lerr")?.remove(); if (msg) box.insertAdjacentHTML("beforeend", `<span class="lerr">${esc(msg)}</span>`); };
// a control greyed out under its tab's main switch (list-render.js markUnder): a press on it is a press on its card, which
// points at the switch it needs
["pointerdown", "mousedown", "click", "keydown"].forEach(type => addEventListener(type, e => {
  const row = e.target.closest?.(".row.asleep"); if (!row || e.key === "Tab" || !e.target.closest(".side > :not(.goto), .txt > .ctl, .lreset")) return;
  e.stopImmediatePropagation(); if (type !== "pointerdown") e.preventDefault();
  if (type === "click" || e.key === "Enter" || e.key === " ") select(row.dataset.row, "list");
}, true));
// a press on a cell whose title doesn't fit slides the title to show the rest (fitLines / slideLine)
// The press may select the card and redraw it (and scroll it), so the title is found again by its setting
// once that has happened, not by the old element or the point under the finger.
addEventListener("pointerdown", e => {
  const c = e.target.closest && e.target.closest("#list .kin.duo2 > .row, #list .lchc"); if (!c) return;
  const lst = c.matches(".lchc") && c.closest("[data-lst]")?.dataset.lst, lch = lst && c.querySelector("[data-lch]")?.dataset.lch;
  const sel = lst ? `[data-lst="${CSS.escape(lst)}"] .lchc:has([data-lch="${CSS.escape(lch || "")}"]) .lchn` : `.kin.duo2 > [data-row="${CSS.escape(c.dataset.row || "")}"] .ttl`;
  const go = () => { const t = $("list").querySelector(sel); if (t && t.scrollWidth > t.clientWidth + 1) { t.classList.add("ovf"); slideLine(t, sel); } };
  setTimeout(go, 60); setTimeout(go, 400); // slideLine ignores a title that is already sliding
}, true);
$("list").addEventListener("click", e => {
  const x = e.target.closest(".lx"); if (x) { listRemove(x.closest("[data-lst]").dataset.lst, Number(x.dataset.lx)); return; }
  const ch = e.target.closest("[data-lch]"); if (ch) { tapFeel("tick"); listChoose(ch.closest("[data-lst]").dataset.lst, ch.dataset.lch); return; }
  // a tap on a list name (not its toggle) shows where that item sits in the picture, without changing it
  const nm = e.target.closest(".lchc"); if (nm) { const k = nm.closest("[data-lst]").dataset.lst, name = nm.querySelector("[data-lch]")?.dataset.lch; if (name && SCN[k]) { setLchPeek({ k, name, t: performance.now() }); if (selected !== k) select(k, "list"); else playScenario(k); } return; }
  // restoring the default list asks first, so a stray tap can't wipe a list someone built up
  const rs = e.target.closest("[data-lreset]"); if (rs) {
    // the list already is Morphe's own: nothing to restore, so no question either
    if (rs.disabled || JSON.stringify(listItems(rs.dataset.lreset)) === JSON.stringify(listItems(rs.dataset.lreset, defaults[rs.dataset.lreset]))) return;
    const k = rs.dataset.lreset, def = listItems(k, defaults[k]), num = listNumeric(k);
    openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Restore the default list?</h2><p>${esc(shownTitle(k))} goes back to Morphe's own list${def.length ? ":" : "."}</p>${def.length ? `<p class="t2">${def.map(t => esc(t) + (num ? "×" : "")).join(", ")}</p>` : ""}<div class="acts"><button class="dbtn tonal" data-dlg-cancel>Cancel</button><button class="dbtn primary" data-dlg-ok>Restore</button></div>`);
    $("dlgBox").onclick = null;
    $("dlgBox").querySelector("[data-dlg-cancel]").onclick = closeDialog;
    $("dlgBox").querySelector("[data-dlg-ok]").onclick = () => { closeDialog(); if (listJSON(k)) { ensureMod(); touchSel(k); const before = state[k]; setPref(k, defaults[k] ?? ""); afterChange(k, before); } else listSet(k, def); };
    return;
  }
  const add = e.target.closest("[data-ladd]"); if (add) { const k = add.dataset.ladd, inp = document.querySelector(`[data-lin="${k}"]`), v = inp ? inp.value : ""; typingAddNow(k, v); }
});
// Enter adds the entry and puts the keyboard away: typing again takes a new press on the box
$("list").addEventListener("keydown", e => {
  const inp = e.target.closest("[data-lin], input[type=text][data-set]"); if (!inp || e.key !== "Enter") return;
  e.preventDefault();
  if (inp.dataset.lin) { const k = inp.dataset.lin, v = inp.value; typingAddNow(k, v); return; }
  inp.blur(); // (a text setting keeps its value on change, which the blur sends)
});

// ---- typing in the list ("you can never see where you're typing because the box gets covered by
// the keyboard ... the whole pill gets moved to the very top of the page, on top of the live preview, under the
// top bar ... It must all be nicely animated"). Every text box in the list (a text setting's box, a list's Add
// field): while it has the keyboard, its whole card glides up to just under the top bar, over the preview, and
// glides back when the keyboard goes. Only a press on the box itself opens the keyboard: a box that appears or
// slides under the finger (a switch above it opening it) or a hold does not take it (Add report
// entry to video menu opened the keyboard on Submitter name).
const TYPE_FIELDS = "#list input[type=text][data-set], #list input.lin";
let typing = null, typedDown = null, typedHeld = false, typingAfter = [];
document.addEventListener("pointerdown", e => { typedDown = e.target; typedHeld = true; }, true);
["pointerup", "pointercancel"].forEach(t => document.addEventListener(t, () => { typedHeld = false; }, true));
const typingCard = f => f.closest(".group > *") || f.closest(".row");
const typingTop = () => {
  const bar = document.querySelector(".appbar"), sc = $("scroller").getBoundingClientRect().top;
  return ($("app").classList.contains("barhidden") || !bar ? sc : Math.max(sc, bar.getBoundingClientRect().bottom)) + TYPE_GAP;
};
const TYPE_GAP = 8;
// ---- the keyboard ("instead of adjusting to top bar, they are adjusted to the keyboard top edge ...
// dynamic ... many different keyboard apps, keyboard heights" and "they don't go back down automatically on
// keyboard close"). The page learns the keyboard from the space it leaves: the app shrinks the page to end at the
// keyboard's top edge (WebEditorDialog's insets), a browser shrinks its visual viewport. So any keyboard app at any
// height is followed, and its height changing (a suggestion strip, another layout) moves the box with it. A box
// being typed in sits on the keyboard's top edge, never higher than just under the top bar; a keyboard that never
// takes space (a floating one, a computer) leaves the box under the top bar as before. A keyboard put away
// without leaving the box (the phone's Back) ends the typing as a tap beside the box would.
const KB_MIN = 120, KB_WAIT = 600; // px a keyboard takes at least; ms to wait for it before going under the top bar
// kbSoon: what a keyboard still rising will take, told by the app (WebEditorDialog's insets): the app keeps the page
// under it at its full height until the keyboard stands, or the page's end would show empty before the keyboard covers it
// (Dec 23, Max: "the background area where the keyboard will cover as it spawns briefly shows a white block of nothing")
// In the app only the page's own height and what the app tells count: Android's browser part also hears of the keyboard, and
// for a frame or two after the page was ended at its edge it takes the keyboard off a second time (visualViewport 213 px of
// a page of 526, filmed Dec 28): what was being typed in darted up and came back.
let kbSoon = 0, kbTold = !!(window.MorpheApp && !MorpheApp.preview), kbPage = innerHeight;
const kbEdge = () => { const vv = window.visualViewport; return (vv && !kbTold ? vv.offsetTop + vv.height : innerHeight) - kbSoon; };
const kbComing = px => { kbTold = true; kbSoon = px; kbCheck(); };
let kbBase = kbEdge(), kbUp = false;
const TEXT_FIELD = "input[type=text], input:not([type]), textarea";
function kbCheck() {
  const e = kbEdge(), f = document.activeElement, inText = !!f && !!f.matches && f.matches(TEXT_FIELD);
  // (a box riding up counts as typing even before its field holds the focus, so the resize carries its glide on)
  if (!kbUp && !inText && !typing && !dlgTyping) { kbBase = e; if ($("dlg").classList.contains("open")) $("dlgBox")._glide ? dlgGlide() : dlgFit(); return; } // the page's own height without a keyboard (a turn, a new window size)
  if (e < kbBase - KB_MIN) { kbUp = true; kbMoved(); }
  else if (kbUp) { kbUp = false; kbGone(f, inText); }
}
// The keyboard's height, learnt each time it comes up and kept for the next time (a text box popped up,
// then rode up again when the keyboard came, two motions): a dialog that takes the keyboard as it opens goes
// straight to where that keyboard will leave it, in the same motion as its pop, and only the difference is left when
// the keyboard arrives. Before any keyboard was seen, a touch screen guesses 40% of the page.
const KB_KEY = "morphe-visual-editor-kb-h";
let kbKnown = 0;
try { kbKnown = Number(localStorage.getItem(KB_KEY)) || 0; } catch { /* storage off */ }
const kbGuess = () => kbKnown || (matchMedia("(pointer: coarse)").matches ? Math.round(innerHeight * .4) : 0);
// A low dialog (under the preview) that takes the keyboard as it opens: the room the keyboard will take, kept under it
// from its first frame (openDialog), until the keyboard has taken it or has not come (KB_WAIT)
function kbPredict() {
  if (kbUp) return 0;
  const h = kbGuess(); if (!h) return 0;
  setTimeout(() => { const dlg = $("dlg"); if (!kbUp && dlg._kbp) { dlg._kbp = 0; if (dlg.classList.contains("low")) dlgGlide(); } }, KB_WAIT);
  return h;
}
function kbMoved() {
  $("dlg")._kbp = 0; // the keyboard has taken its room: the page or the visual viewport tells it from now on
  const h = Math.round(kbBase - kbEdge());
  if (h >= KB_MIN && Math.abs(h - kbKnown) > 2) { kbKnown = h; try { localStorage.setItem(KB_KEY, String(h)); } catch { /* storage off */ } }
  if (vEdit) vEdit.place(); if (typing) typingPlace(false); dlgGlide(); }
function kbGone(f, inText) {
  if (vEdit) vEditClose(true);
  if (inText && (typing?.f === f || dlgTyping === f || f.matches(".cphex"))) f.blur();
  else if (typing) typingPlace(false);
  dlgGlide();
}
const kbResized = () => { if (innerHeight !== kbPage) { kbPage = innerHeight; kbSoon = 0; } kbCheck(); };
window.addEventListener("resize", kbResized);
// a pop-up being typed in keeps itself above the keyboard: the app leaves the page its height under it
let kbOver = false;
document.addEventListener("focusin", e => {
  const over = !!e.target.closest("#dlg, .vpill");
  if (!e.target.matches("input, textarea") || over === kbOver) return;
  kbOver = over; try { MorpheApp.overKeyboard(over); } catch { /* the web, or an older app */ }
}, true);
window.visualViewport?.addEventListener("resize", kbResized);
// where a box being typed in is seen: on the keyboard's top edge once the keyboard has taken its space, under the
// top bar when no keyboard came, where it rests while the keyboard is on its way
// A card taller than the room between the top bar and the keyboard (Playback speed button speeds: the speed list and
// the two cards above it ride up together) keeps the box being typed in on the keyboard's edge and lets its top go
// under the top bar: the top is cut, never the box (fb: from the card's top to the bottom of that box's line).
function typeGoal(h, rest, waited, fb = h) {
  const top = typingTop(), fit = edge => Math.max(edge - TYPE_GAP - h, Math.min(top, edge - TYPE_GAP - fb));
  if (kbUp) return fit(kbEdge());
  return waited ? top : rest;
}
function typingPlace(still) {
  const t = typing; if (!t) return;
  // where it rests: its box less the lift seen now (mid-glide too: a second resize of the same keyboard came while it moved)
  const tr = getComputedStyle(t.card).transform, seen = tr && tr !== "none" ? new DOMMatrixReadOnly(tr).m42 : 0, r = t.card.getBoundingClientRect(), at = r.top - seen;
  if (still) t.card.classList.add("typestill");
  const line = t.f.closest(".lrow, .ladd, label, .row") || t.f, fb = Math.min(r.height, line.getBoundingClientRect().bottom - r.top);
  t.card.style.setProperty("--type-y", (typeGoal(r.height, t.y0 ?? at, t.waited, fb) - at).toFixed(1) + "px");
  if (still) requestAnimationFrame(() => t.card.classList.remove("typestill"));
}
// The card keeps its own look while it rides up (Speed whitelist: it turned another colour). A card is
// see-through: its colour is its own tint over the phone's background behind it. So the lifted card carries, under
// its own fill, the part of the phone's background it rests on (the phone's layers placed as seen from where the card
// rests), and looks the same over the preview as in its place.
const TYPE_FILL = ["background-image", "background-size", "background-position", "background-repeat"];
const cssLayers = v => { const out = []; let d = 0, cur = ""; for (const ch of String(v)) { if (ch === "(") d++; if (ch === ")") d--; if (ch === "," && !d) { out.push(cur.trim()); cur = ""; } else cur += ch; } if (cur.trim()) out.push(cur.trim()); return out; };
function typingFill(card) {
  const cs = getComputedStyle(card), ph = card.closest(".phone") || document.body, ps = getComputedStyle(ph), pr = ph.getBoundingClientRect(), cr = card.getBoundingClientRect();
  const imgs = [], sizes = [], pos = [], flat = c => `linear-gradient(${c}, ${c})`;
  const own = cs.backgroundImage !== "none" ? cssLayers(cs.backgroundImage) : [], ownSize = cssLayers(cs.backgroundSize), ownPos = cssLayers(cs.backgroundPosition);
  own.forEach((im, i) => { imgs.push(im); sizes.push(ownSize[i % ownSize.length] || "auto"); pos.push(ownPos[i % ownPos.length] || "0% 0%"); });
  imgs.push(flat(cs.backgroundColor)); sizes.push("100% 100%"); pos.push("0 0");
  const at = `${(pr.left - cr.left).toFixed(1)}px ${(pr.top - cr.top).toFixed(1)}px`, whole = `${pr.width.toFixed(1)}px ${pr.height.toFixed(1)}px`;
  if (ps.backgroundImage !== "none") cssLayers(ps.backgroundImage).forEach(im => { imgs.push(im); sizes.push(whole); pos.push(at); });
  const base = ps.backgroundColor && !/rgba\(0, 0, 0, 0\)|transparent/.test(ps.backgroundColor) ? ps.backgroundColor : "var(--m-bg)";
  imgs.push(flat(base)); sizes.push("100% 100%"); pos.push("0 0");
  card.style.setProperty("background-image", imgs.join(", "), "important"); card.style.setProperty("background-size", sizes.join(", "), "important");
  card.style.setProperty("background-position", pos.join(", "), "important"); card.style.setProperty("background-repeat", "no-repeat", "important");
}
// #list says that a card on it is typed in (base.css; as a class of its own: with #list:has(.typing7), every part put into
// the list or taken out made the browser work out the look of the whole list again, 1302 parts, Dec 23)
const typingMark = () => $("list").classList.toggle("typinglist", !!$("list").querySelector(".typing7"));
function typingLift(f) {
  const card = typingCard(f); if (!card) return;
  if (typing && typing.card === card) { typing.f = f; return; }
  typingDrop();
  card.classList.remove("typeback"); // (taken again while it drops: it rises from where it is)
  const t = typing = { card, f, group: card.closest(".group"), y0: card.getBoundingClientRect().top, waited: false };
  typing.group?.classList.add("typinggroup");
  typingFill(card);
  card.style.setProperty("--type-y", "0px"); card.classList.add("typing7"); typingMark(); void card.offsetWidth;
  typingPlace(false);
  if (!kbUp) setTimeout(() => { if (typing === t && !kbUp) { t.waited = true; typingPlace(false); } }, KB_WAIT);
  $("scroller").classList.add("typingon");
}
function typingDrop() {
  const t = typing; if (!t) { const q = typingAfter; typingAfter = []; q.forEach(fn => fn()); return; }
  typing = null;
  const card = t.card; $("scroller").classList.remove("typingon");
  card.classList.add("typeback"); card.style.setProperty("--type-y", "0px");
  const done = () => {
    if (typing && typing.card === card) return; // (its field was taken again meanwhile, typingLift)
    card.classList.remove("typing7", "typeback", "typestill"); card.style.removeProperty("--type-y"); TYPE_FILL.forEach(q => card.style.removeProperty(q)); t.group?.classList.remove("typinggroup"); typingMark();
    const q = typingAfter; typingAfter = []; q.forEach(fn => fn());
  };
  if (!card.isConnected || GLIDE_REDUCED.matches) { done(); return; }
  motion.transition(card, "transform", 460).then(done);
}
// what changes the card (adding the entry, keeping the text) waits until the card is back in its place, so the
// card is drawn again where it rests and not in mid-air
function afterTyping(fn) { if (typing || document.querySelector("#list .typeback")) typingAfter.push(fn); else fn(); }
// An entry added with "+" or Enter goes in at once, while the card is still up over the preview (Playback speed
// button speeds: the keyboard went, the card glided back and only then did the new speed come, a hitch). Drawing
// the list again makes a new card: it takes the lifted card's place and look, so the entry grows in up there and the
// card then glides back with it.
function typingRebind() {
  const t = typing; if (!t || t.card.isConnected) return;
  const sel = t.f.dataset.lin ? `[data-lin="${CSS.escape(t.f.dataset.lin)}"]` : t.f.dataset.set ? `[data-set="${CSS.escape(t.f.dataset.set)}"]` : null;
  const f = sel && $("list").querySelector(sel), card = f && typingCard(f); if (!card) { typing = null; $("scroller").classList.remove("typingon"); typingMark(); return; }
  const y = t.card.style.getPropertyValue("--type-y") || "0px";
  t.card = card; t.f = f; t.group = card.closest(".group"); t.group?.classList.add("typinggroup");
  card.classList.add("typing7", "typestill"); typingMark(); card.style.setProperty("--type-y", y); typingFill(card); void card.offsetWidth;
  card.classList.remove("typestill");
}
function typingAddNow(k, v) {
  const out = listMsg(k, listAdd(k, v)); typingRebind();
  const f = document.activeElement; if (f && f.matches && f.matches(TYPE_FIELDS)) f.blur();
  if (typing && !typing.card.contains(document.activeElement)) typingDrop(); // the keyboard goes as the entry comes in
  return out;
}
$("list").addEventListener("focusin", e => {
  const f = e.target; if (!f.matches || !f.matches(TYPE_FIELDS)) return;
  if (typedDown !== f) { f.blur(); return; } // (not pressed on itself)
  typingLift(f);
});
$("list").addEventListener("focusout", e => {
  const f = e.target; if (!typing || typing.f !== f) return;
  // a press on the card's own + button: the card stays until that press has done its click
  const next = e.relatedTarget;
  if (next && next.matches && next.matches(TYPE_FIELDS) && typing.card.contains(next)) return;
  // (on a touch screen the field loses the focus only at the click, after the finger is up: the last press decides)
  if (typedDown && typedDown !== f && typing.card.contains(typedDown)) {
    const t = typing, go = () => setTimeout(() => { if (typing === t) typingDrop(); }, 0); // (after the list's own click handler)
    document.addEventListener("click", go, { once: true, capture: true }); setTimeout(go, 700); return;
  }
  // (decided once the running script is done: the list drawn again takes the field away, which blurs it, and the new
  // card then carries the typing on, typingRebind)
  queueMicrotask(() => { if (typing && typing.f === f && !f.isConnected) return; if (typing && typing.f === f) typingDrop(); });
});
// A text field in one of the editor's dialogs (a text setting's dialog, Import / Export) gets the same snap to the
// top: while it has the keyboard the dialog glides up to just under the top bar and glides back when
// the keyboard goes. The dialog's own grow and shrink move `transform`; this moves `translate`, so the two add up.
// The colour picker's dialog sits under the preview on purpose: it ends on the keyboard's edge instead (dlgFit).
const DLG_FIELDS = "#dlg:not(.low) #dlgBox :is(input[type=text], input:not([type]), textarea)";
let dlgTyping = null;
function dlgTypeLift(f) {
  if (dlgTyping) { dlgTyping = f; return; }
  dlgTyping = f; const box = $("dlgBox"); box._typeWaited = false;
  const opening = performance.now() - (box._openT || 0) < 400; // taken as it opens (typeNow): one motion with the pop
  $("dlg")._kbp = opening ? kbPredict() : 0; box.classList.add("dtyping"); dlgGlide(opening);
  if (!kbUp) setTimeout(() => { if (dlgTyping === f && !kbUp) { box._typeWaited = true; $("dlg")._kbp = 0; dlgGlide(); } }, KB_WAIT);
}
function dlgTypeDrop(now) {
  if (!dlgTyping) return;
  dlgTyping = null; $("dlg")._kbp = 0; $("dlgBox").classList.remove("dtyping"); if (!now) dlgGlide();
}
// A text setting's dialog takes the keyboard as it opens (Music app package name: the box popped up, then
// a second press on the field was needed for the keyboard; "we can save a click"): the press that opened it counts as
// a press on the field, so the guard below lets the focus in, and the caret goes after the text. Focused in the same
// press, so the phone's keyboard is allowed to come up.
function typeNow(f) {
  if (!f || !f.isConnected) return;
  typedDown = f; f.focus({ preventScroll: true });
  const n = f.value.length; try { f.setSelectionRange(n, n); } catch { /* a field without a caret */ }
}
$("dlgBox").addEventListener("focusin", e => {
  const f = e.target; if (!f.matches || !f.matches(DLG_FIELDS)) return;
  if (typedDown !== f) { f.blur(); return; } // only a press on the field itself brings the keyboard
  dlgTypeLift(f);
});
$("dlgBox").addEventListener("focusout", e => {
  if (!dlgTyping || dlgTyping !== e.target) return;
  // decided after the press that took the keyboard away has done its click: the dialog still open (Default, a tap
  // on its text) glides back; closed (OK, Cancel, a tap beside it, Back) it shrinks back into its box from up
  // there, and only then is the lift cleared
  const f = dlgTyping; let done = false;
  const go = () => setTimeout(() => { // (after the click)
    if (done || dlgTyping !== f || document.activeElement === f) return; done = true;
    if ($("dlg").classList.contains("open")) dlgTypeDrop();
    else setTimeout(() => { if (dlgTyping === f) dlgTypeDrop(true); }, DLG_CLOSE_MS + 40);
  }, 0);
  if (typedHeld) { document.addEventListener("click", go, { once: true, capture: true }); setTimeout(go, 700); } else go();
});
// the list moves under the card (the phone scrolls it as the keyboard opens, or the finger does): the card
// stays under the top bar
$("scroller").addEventListener("scroll", () => { if (typing) typingPlace(true); }, { passive: true });
$("list").addEventListener("click", e => {
  const res = e.target.closest("[data-res]");
  if (res) { openResult(res.dataset.res); return; }
  const kp = e.target.closest("[data-kidpeek]");
  if (kp) { const k = kp.dataset.kidpeek; setPeekPar(peekPar === k ? null : k); collapsed.delete(k); renderList(); if (peekPar) select(k); return; }
  const kb = e.target.closest("[data-kidtoggle]");
  if (kb) {
    const k = kb.dataset.kidtoggle, open = collapsed.has(k);
    keepFold("kids", k, !open);
    kb.setAttribute("aria-expanded", String(open));
    const box = document.querySelector(`[data-kids-of="${k}"]`); if (box) box.classList.toggle("open", open);
    if (open) lastOpen.add(k); else lastOpen.delete(k);
    return;
  }
  const mo = e.target.closest("[data-more]");
  if (mo) { borrowPopup(mo.dataset.more, mo.dataset.target); return; }
  const yg = e.target.closest("[data-ytgo]");
  if (yg) {
    const r = SHOWS_NOTHING_UNLESS[yg.dataset.ytgo], info = r && YT_APP[r.yt]; if (!info) return;
    const where = `In YouTube: ${esc(info.where.replace(/\s*\(or [^)]*\)/, ""))}`;
    // the app opens YouTube's own settings (WebEditorDialog.ytSettings); the web preview and the App view can only say where
    const app = window.MorpheApp && !MorpheApp.preview && typeof MorpheApp.ytSettings === "function";
    try { if (app) { MorpheApp.ytSettings(); snack(where); return; } } catch { /* an older app */ }
    snack(where); return;
  }
  // a group's lock notice (list-render.js groupNotice): its button switches the card right above, as its toggle would
  const tn = e.target.closest("[data-turnon]");
  if (tn) { const k = tn.dataset.turnon, want = tn.dataset.want === "1"; if (!!state[k] !== want) { select(k); toggle(k); } return; }
  // (the lock itself too, where what opens it is not on this screen: it only said so in a toast, Dec 27)
  const go = e.target.closest("[data-goto]") || e.target.closest(".row.dis :has(> .lk7)")?.closest(".row").querySelector("[data-goto]");
  if (go && (go.contains(e.target) || sectionOf(blockerOf(go.dataset.goto)) !== section)) {
    const k = go.dataset.goto; const target = blockerOf(k); if (!target) return;
    if (sectionOf(target) !== section && PREF[target].type) { borrowPopup(k, target); return; }
    setReturnTo({ key: k });
    takeMeHigh(); // lands in the upper middle (interactions.js TAKE_ME_Y); the way back centres the unlocked card
    // "any of these" (brightness colour needs the left, right or top swipe on Brightness): every one
    // of them on this screen flashes and the note names them all, not just the first
    const av = String(PREF[k].availability || ""), any = av.includes("||") ? availKeys(k).filter(x => PREF[x] && inVersion(x) && sectionOf(x) === section) : [];
    if (any.length > 1) {
      goToSetting(target, () => any.forEach(x => document.querySelectorAll(`#list [data-row="${x}"]`).forEach(flashRow)));
      const val = (av.match(/===\s*"([^"]+)"/) || [])[1], names = any.map(x => `<b>${esc(shownTitle(x))}</b>`);
      const list = names.slice(0, -1).join(", ") + " or " + names[names.length - 1];
      snack(val ? `Set ${list} to <b>${esc(entryLabel(any[0], val) || val)}</b>, and you'll be brought back` : `Change ${list}, and you'll be brought back`);
      return;
    }
    goToSetting(target);
    snack(PREF[target].type === "boolean" ? `Switch <b>${esc(shownTitle(target))}</b> by holding it, and you'll be brought back` : `Change <b>${esc(shownTitle(target))}</b>, and you'll be brought back`);
    return;
  }
  const sw = e.target.closest("[data-sw]");
  if (sw) { const k = sw.dataset.sw, own = inlineSwOf(k);
    if (own) { touchSel(own); toggle(k); return; } // Downloads among the You menu filter's toggles: that card's picture shows it
    if (A[k]) { touchSel(k); toggle(k); } else { select(k); toggle(k); } return; }
  const opt = e.target.closest("button.opt[data-set]:not([data-txtbtn])"); // (Custom opens its text: the click below)
  if (opt) { ensureMod(); const k = opt.dataset.set; touchSel(k); const before = state[k]; optSnap(opt); setPref(k, coerce(k, opt.dataset.val)); afterChange(k, before); optGlide(); }
});
$("list").addEventListener("input", e => {
  const t = e.target; const k = t.dataset && t.dataset.set; if (!k || t.tagName === "SELECT") return;
  if (t.type === "range") { tapFeel("tick"); /* each input is a step: a light tick under the finger */ const f = t.max > t.min ? (t.value - t.min) / (t.max - t.min) : 0; t.style.setProperty("--pct", f * 100 + "%"); t.style.setProperty("--pf", f); } // the filled part of a styled track (it ends under the knob's middle)
  // a number box applies each keystroke straight away (the box keeps focus), like a slider does
  const num = t.type === "number" && t.value !== "" && isFinite(t.value);
  // a value wheel turns like a slider whether its hidden input is a range or (no range known) a number: its
  // comparison follows every value while it turns, not only once it rests (Tap and hold playback
  // speed showed the new speed only after the wheel stopped or the edit pill was accepted)
  const slid = t.type === "range" || (num && t.classList.contains("wsrc"));
  if (t.type === "range" || t.type === "color" || num) {
    ensureMod();
    if (!("before" in t.dataset)) t.dataset.before = JSON.stringify(state[k] ?? null);
    setPref(k, t.type === "color" ? fromColor(k, t.value) : Number(t.value));
    const lab = document.querySelector(`[data-val-of="${k}"]`); if (lab) { const was = lab.textContent; lab.textContent = t.value; textSwap(lab, was, 150); }
    // redrawn without the selection pop: it flashed the preview on every step of the slider
    // a slider with a live overlay (swipe overlay look, zone sizes) redraws only that overlay: redrawing
    // the whole preview on every step flashed parts of it
    if (LIVE_HUD[k] && selected === k) LIVE_HUD[k]();
    // (the preview under a comparison that follows the slider is covered by it, so it catches up when the
    // comparison closes, as for a selection (select.js): redrawing it at every value made the wheel lag,
    // Quick actions top margin)
    else if (SCN[k] && slid && selected === k && $("canvas").classList.contains("show")) setStageStale(true);
    else if (DRAWS_NOTHING.has(k)) { if (selected !== k) { stopScenario(); setSelected(k); } }
    else { if (selected !== k) stopScenario(); setSelected(k); renderStage(); highlight(k, false); if (LIVE_HUD[k]) LIVE_HUD[k](); }
    if (SCN[k] && slid) liveScenario(k, JSON.parse(t.dataset.before)); // its comparison follows the slider
  }
});
$("list").addEventListener("click", e => { const b = e.target.closest("[data-color]"); if (b && !b.disabled) { e.stopPropagation(); select(b.dataset.color, "list"); colorPop(b.dataset.color); } });
// A colour while it is picked (colorPop, list-dialogs.js): saved and drawn at once, like a slider's steps; done: the
// picker closed (OK, or the colour put back), which saves it for good and settles the preview.
// The other dialogs that hold a value until OK (text, buttons order) draw it the same way while it is edited
// (the preview must follow a value as it changes, not once it is accepted).
let colRaf = 0, colNext = null;
// a dialog that ends with its own afterChange drops the redraw still waiting for the next frame
function liveDrop() { cancelAnimationFrame(colRaf); colRaf = 0; colNext = null; }
function colorLive(k, v, before, done) {
  ensureMod(); setPref(k, v);
  const pill = document.querySelector(`#list [data-color="${CSS.escape(k)}"]`), lab = document.querySelector(`#list [data-val-of="${CSS.escape(k)}"]`);
  if (pill) pill.style.setProperty("--c", colCss(v)); if (lab) lab.textContent = v;
  const run = () => {
    colRaf = 0; const [kk, b] = colNext; colNext = null;
    // the setting's looping demo waits while the colour is picked, so the colour stays in view (it resumes on close)
    if (LIVE_HUD[kk] && selected === kk) { if (DEMOS[kk]) stopDemo(); LIVE_HUD[kk](); }
    else if (SCN[kk]) { setSelected(kk); liveScenario(kk, b); }
    else { if (selected !== kk) stopScenario(); setSelected(kk); renderStage(); highlight(kk, false); if (LIVE_HUD[kk]) LIVE_HUD[kk](); }
  };
  colNext = [k, before];
  if (done) { cancelAnimationFrame(colRaf); colRaf = 0; run(); commit(); if (selected === k && DEMOS[k]) startDemo(k); if (returnTo && !sameVal(before, v)) afterChange(k, before); return; }
  if (!colRaf) colRaf = requestAnimationFrame(run); // one redraw a frame, however fast the knob moves
}
$("list").addEventListener("click", e => { const b = e.target.closest("[data-selbtn]"); if (b && !b.disabled) { select(b.dataset.selbtn, "list"); choiceDialog(b.dataset.selbtn); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-pickbtn]"); if (b && !b.disabled) { select(b.dataset.pickbtn, "list"); pickDialog(b.dataset.pickbtn); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-txtbtn]"); if (b && !b.disabled) { select(b.dataset.txtbtn, "list"); textDialog(b.dataset.txtbtn); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-ordbtn]"); if (b && !b.disabled) { select(b.dataset.ordbtn, "list"); orderDialog(b.dataset.ordbtn); } });
$("list").addEventListener("change", e => {
  const t = e.target; const k = t.dataset && t.dataset.set; if (!k) return;
  if (t.type === "text" && (typing?.f === t || t.closest(".typing7"))) { const v = t.value; afterTyping(() => { t.value = v; t.dispatchEvent(new Event("change", { bubbles: true })); }); return; }
  ensureMod();
  const before = "before" in t.dataset ? JSON.parse(t.dataset.before) : state[k]; delete t.dataset.before;
  setPref(k, t.type === "range" || t.type === "number" ? Number(t.value) : t.type === "color" ? fromColor(k, t.value) : coerce(k, t.value));
  const slid = t.type === "range" || (t.type === "number" && t.classList.contains("wsrc") && !PREF[k].dialog); // (a wheel, input above; one Morphe asks about first keeps its question)
  // a wheel landing on a value Morphe's own row refuses (Time adjustment step at 0) is refused as a typed one is (afterChange)
  if (slid && !returnTo && changeRefused(k, before)) return;
  if (slid || t.type === "color") { commit(); if (DRAWS_NOTHING.has(k)) { /* nothing to draw */ } else if (slid && selected === k) selectQuiet(k); else select(k); if (SCN[k] && slid) liveScenario(k, before); if (returnTo) afterChange(k, before); } else afterChange(k, before);
});

$("secPill").onclick = () => setPicker(!pickerOpen);
$("tabs").addEventListener("click", e => { if ($("tabs").inert) return; if (tabDrag.justDragged) { tabDrag.justDragged = false; return; } const t = e.target.closest("[data-tab]"); if (!t || t.dataset.tab === ($("tabs").dataset.sel || section)) return; /* (the tab already marked: a switch to it may still be on its way) */ setReturnTo(null); markTab(t.dataset.tab); switchSection(t.dataset.tab); });
// Tabs scroll sideways (touch, mouse wheel, mouse drag). Holding a tab lifts it; drag it to reorder.
const tabDrag = { justDragged: false };
(() => {
  const box = $("tabs"); let st = null;
  box.addEventListener("wheel", e => { if (Math.abs(e.deltaY) > Math.abs(e.deltaX)) { box.scrollLeft += e.deltaY; e.preventDefault(); } }, { passive: false });
  box.addEventListener("pointerdown", e => {
    if (box.inert || e.button > 0) return;
    const t = e.target.closest("[data-tab]");
    // In the Glass design a hold drives the liquid glass along the row (liquid.js; at the row's ends it scrolls it), so
    // it does not pick the tab up to move it: both at once moved the tabs under the glass, the words jumped and the
    // picked-up tab's outline stayed
    const glass = liquidTier() >= 0;
    st = { x: e.clientX, sl: box.scrollLeft, t, mode: null, id: e.pointerId, glass };
    if (t) st.hold = setTimeout(() => { if (!st || st.mode) return; if (st.glass) { st.mode = "glass"; return; } st.mode = "lift"; t.classList.add("lift"); box.setPointerCapture(st.id); tapFeel("lift"); }, glass ? TAB_GLASS_HOLD : 450);
  });
  box.addEventListener("pointermove", e => {
    if (!st) return;
    const dx = e.clientX - st.x;
    if (!st.mode && Math.abs(dx) > 8) { clearTimeout(st.hold); st.mode = e.pointerType === "mouse" ? "scroll" : "native"; if (st.mode === "scroll") { box.setPointerCapture(st.id); if (st.glass) liquidCancel(); } } // (a quick drag scrolls the row: the glass lets go, as a finger's pan does)
    if (st.mode === "scroll") box.scrollLeft = st.sl - dx;
    if (st.mode === "lift") {
      const tabs = [...box.querySelectorAll(".tab7")], me = st.t;
      const over = tabs.find(o => { if (o === me) return false; const r = o.getBoundingClientRect(); return e.clientX > r.left && e.clientX < r.right; });
      if (over) { const r = over.getBoundingClientRect(), nx = me.nextSibling; over.parentNode.insertBefore(me, e.clientX < r.left + r.width / 2 ? over : over.nextSibling); if (me.nextSibling !== nx) tapFeel("snap"); }
      const br = box.getBoundingClientRect(); if (e.clientX > br.right - 24) box.scrollLeft += 8; else if (e.clientX < br.left + 24) box.scrollLeft -= 8;
    }
  });
  const end = () => {
    if (!st) return; clearTimeout(st.hold);
    if (st.mode === "lift") {
      st.t.classList.remove("lift");
      const g = groupOf(section), ids = [...box.querySelectorAll(".tab7")].map(b => b.dataset.tab), def = g.tabs.map(([t]) => t).filter(t => ids.includes(t));
      if (JSON.stringify(ids) === JSON.stringify(def)) delete tabOrder[g.id]; else tabOrder[g.id] = ids;
      store.save(); tabDrag.justDragged = true; setTimeout(() => { tabDrag.justDragged = false; }, 300);
    } else if (st.mode === "scroll") { tabDrag.justDragged = true; setTimeout(() => { tabDrag.justDragged = false; }, 300); }
    st = null;
  };
  box.addEventListener("pointerup", end); box.addEventListener("pointercancel", end);
  box.addEventListener("contextmenu", e => e.preventDefault());
  box.addEventListener("touchmove", e => { if (st && (st.mode === "lift" || st.mode === "glass")) e.preventDefault(); }, { passive: false }); // a lifted tab or the held glass moves, the strip doesn't
})();
// a selection left from before (a field, the export's JSON) goes as soon as the finger lands anywhere else, so its handles
// never stay over a card or menu opened next
$("phone").addEventListener("pointerdown", e => {
  const sel = getSelection(); if (!sel || sel.isCollapsed || !sel.rangeCount) return;
  if (e.target.closest && e.target.closest("input, textarea, [contenteditable], #json")) return;
  sel.removeAllRanges();
}, true);
$("pickScrim").onclick = () => setPicker(false);
$("pickGrid").addEventListener("click", e => {
  if (pickSuppress) return;
  const dz = e.target.closest("[data-design]");
  // the sample opens with the change, growing out of the picked option (it came 420 ms later)
  if (dz) { if (dz.dataset.design === design) return; seg3Snap(undefined, dz.closest(".seg3")); setDesign(dz.dataset.design); renderBar(); renderList(); store.save();
    const nb = document.querySelector(`#pickGrid [data-design="${design}"]`); if (nb) setCardTap({ el: nb, t: performance.now() }); designPopup(); return; }
  const ui = e.target.closest("[data-ui]");
  if (ui) { if (ui.dataset.ui === theme || uiNo(ui.dataset.ui)) return; seg3Snap(undefined, ui.closest(".seg3")); uiPick(ui.dataset.ui); return; }
  if (e.target.closest("[data-group-toggle]")) {
    const y0 = e.target.closest("[data-group-toggle]").getBoundingClientRect().top;
    const was = grouped;
    menuSwap(() => {
      setGrouped(!grouped); renderBar();
      const tog = document.querySelector("#pickGrid [data-group-toggle]"), sw = tog && tog.querySelector(".lt7"); // drawn again: it glides from the old state
      if (tog) $("picker").scrollTop += tog.getBoundingClientRect().top - y0; // the list of screens above changed length: the toggle stays under the finger
      if (sw) toggleGlide(sw, String(was), String(grouped), v => groupTogglePut(sw, v));
    });
    renderStage(); store.save(); if (grouped) tutOnce("groups"); return;
  }
  const gb = e.target.closest("[data-group]");
  if (gb) { const g = GROUPS.find(x => x.id === gb.dataset.group), id = openingTab(g); setReturnTo(null); chooseCard();
    if (menuCovers()) { quickSection(id); setPicker(false); } else { setPicker(false); switchSection(id); } return; }
  // leaves the new design for Morphe's own settings screen; in the app the patch's switch at the top
  // of Morphe's settings turns it back on
  if (e.target.closest("[data-editor-off]")) { askEditorOff(); return; }
  if (e.target.closest("[data-order-reset]")) { askOrderReset(); return; }
  const b = e.target.closest("[data-sec]"); if (!b) return; setReturnTo(null); chooseCard();
  if (menuCovers()) { quickSection(b.dataset.sec); setPicker(false); } else { setPicker(false); switchSection(b.dataset.sec); } });
// Disable: from the menu's top bar (list.js #barOff, outside the menu's grid: listening on the grid only, the button
// did nothing)
function askEditorOff() {
    openDialog(`<div class="di">${I("power")}</div><h2 id="dlgTitle">Disable the new design?</h2><p>Morphe's settings open in their original look. You can turn the new design back on from the top of Morphe's settings. Your settings are not changed.</p><div class="acts"><button class="dbtn primary" data-dlg-ok>Disable</button><button class="dbtn tonal" data-dlg-cancel>Cancel</button></div>`);
    $("dlgBox").querySelector("[data-dlg-cancel]").onclick = closeDialog;
    $("dlgBox").querySelector("[data-dlg-ok]").onclick = () => {
      closeDialog();
      if (typeof window.MorpheApp !== "undefined" && window.MorpheApp.disableEditor) { try { window.MorpheApp.disableEditor(); } catch (err) { /* ignore */ } }
      else snack("In the app this switches back to Morphe's original settings");
    };
}
// Reset order: from the menu's own row (web) or the top bar beside the menu's title (app)
function askOrderReset() {
    openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Reset screen order?</h2><p>The screens go back to Morphe's own order. Your settings are not changed.</p><div class="acts"><button class="dbtn primary" data-dlg-ok>Reset</button><button class="dbtn tonal" data-dlg-cancel>Cancel</button></div>`);
    $("dlgBox").querySelector("[data-dlg-cancel]").onclick = closeDialog;
    $("dlgBox").querySelector("[data-dlg-ok]").onclick = () => { menuSwap(() => { setCustomOrder(null); setGroupOrder(null); applyOrder(); renderBar(); }); store.save(); closeDialog(); snack("Screens are back in Morphe's order"); };
}
document.addEventListener("keydown", e => { 
  // Escape leaves what is on top, one layer at a time: the dialog, then the search, then the screen menu
  if (e.key !== "Escape" || e.defaultPrevented) return;
  if ($("dlg").classList.contains("open")) closeDialog(); else if (searching) { setQuery(""); setSearch(false); } else setPicker(false);
});
function setMode(m) {
  const was = mode; setModeValue(m);
  modeButtons(was, m); // glides like every other toggle
  commit(); if (selected) (parentsOk(selected) ? select : selectQuiet)(selected); // (a locked one would flash the cards that lock it)
}
// a two-way toggle: a tap anywhere on it switches between Original and Morphe
document.querySelector(".appbar .seg").onclick = () => setMode(mode === "orig" ? "mod" : "orig");

// ------------------------------------------------------------------ value wheels and the edit pill
// Settings that hold a number ("a list wheel / 3D rotating picker first", after detent.hayder.sh):
// the values sit on a drum turning about its level axis, standing at the right side of the setting's card and
// almost as tall as the card (upright on the right, not a new line that made every card taller).
// The value in the middle is the setting's value, smaller ones above, larger below. Drag up or down on it to
// turn it (it coasts and clicks into place, a light tick per value); the list scrolls everywhere else. How far
// a value is depends on the range: a 0 to 50 setting turns half as fast as a 0 to 100 one (wheelPx). Tap a
// value above or below to turn to it. Tap the middle value, or double tap, to type one: a pill with the field
// rides on top of the keyboard and the top bar hides so the preview stays in view.
// The wheel drives a hidden range / number input (.wsrc) with the same input and change events as before,
// so the preview, the stories and saving work unchanged.
const WHEEL_H = 17, WHEEL_DEG = 24, WHEEL_SIDE = 4, WHEEL_R = WHEEL_H / 2 / Math.tan(WHEEL_DEG / 2 * Math.PI / 180);
const wheelFmt = (v, step) => step < 1 ? String(Math.round(v * 100) / 100) : String(Math.round(v));
// finger px per value: 9 px over a 0 to 100 range, scaled with the range (twice as far for 0 to 50), within
// what a finger can still place (1.5 px) and what still turns at all (40 px); an open-ended number counts as 0 to 100
// A count that spans orders of magnitude (View count filter's Minimum / Maximum views: a few hundred views to
// millions) turns through round numbers: 0, then 1, 1.5, 2, 3, 5 and 7.5 of each power of ten from 100 up, so a turn
// of the wheel crosses real view counts (one value at a time, the wheel stood at 1,000 to 1,001: "a light rejection
// animation as I scroll the wheel" could never show). A number typed in the pill stays as typed, shown in the middle.
const COUNT_WHEEL = /_views_(minimum|maximum)$/, COUNT_STEPS = [1, 1.5, 2, 3, 5, 7.5];
const countAt = i => i <= 0 ? 0 : COUNT_STEPS[(i - 1) % 6] * 10 ** (2 + Math.floor((i - 1) / 6));
function countIdx(v) { if (!(v > 0)) return 0; let i = 0; while (countAt(i + 1) <= v) i++; const a = countAt(i), b = countAt(i + 1); return i + (v - a) / (b - a); }
const wheelVal = (w, i) => w.scale ? countAt(i) : w.min + i * w.step;
const wheelIdx = (w, v) => w.scale ? countIdx(Number(v)) : (Number(v) - w.min) / w.step;
const COUNT_TXT = new Intl.NumberFormat("en-US"); // (toLocaleString makes one per number)
const wheelTxt = (w, v) => w.scale ? COUNT_TXT.format(Number(v)) : wheelFmt(v, w.step);
// a typed count between two of the round ones: the wheel rests on the nearer one and shows the typed number there
const offScale = (w, pos) => w.scale && Math.abs(pos - Math.round(pos)) > 1e-6;
const wheelPx = w => Math.max(1.5, Math.min(40, 9 * 100 / (isFinite(w.n) && w.n > 0 ? w.n : 100)));
function wheelHTML(k, min, max, step, v, dis) {
  const w = { k, min, max, step, scale: COUNT_WHEEL.test(k), n: isFinite(max) ? Math.round((max - min) / step) : Infinity }, p0 = wheelIdx(w, v), pos = offScale(w, p0) ? Math.round(p0) : p0, exact = pos !== p0 ? Number(v) : null, items = wheelItems(w, pos, exact);
  return `<div class="wheel${dis ? " off" : ""}" data-wheel="${k}" data-min="${min}" data-max="${max}" data-step="${step}"${w.scale ? ' data-scale="count"' : ""} data-pos="${pos}" tabindex="${dis ? -1 : 0}" role="slider" aria-orientation="vertical" aria-label="${esc(shownTitle(k))}" aria-valuenow="${esc(String(v))}"${isFinite(max) ? ` aria-valuemin="${min}" aria-valuemax="${max}"` : ""}><i class="wlens"></i><div class="wtrack">${items}</div><b class="wmag" aria-hidden="true"><div class="wtrack">${items}</div></b></div>`;
}
// the values around pos (a fractional index): each placed on the drum (y = R sin a), squeezed and faded
// toward the top and bottom; the glass design blurs them too
function wheelItem(i, pos, w, exact = null) {
  const a = (i - pos) * WHEEL_DEG, rad = a * Math.PI / 180, c = Math.cos(rad), y = WHEEL_R * Math.sin(rad);
  const near = Math.max(0, 1 - Math.abs(i - pos));
  return { txt: wheelTxt(w, exact != null && i === pos ? exact : wheelVal(w, i)), css: `transform:translateY(${y.toFixed(1)}px) scaleY(${Math.max(.05, c).toFixed(3)});opacity:${Math.abs(a) >= 90 ? 0 : (.2 + .8 * c * c * c).toFixed(3)};--wb:${(Math.min(1, Math.abs(a) / 70) * 2.2).toFixed(2)}px;--wn:${near.toFixed(2)}` };
}
function wheelItems(w, pos, exact) {
  const n = w.n, out = [];
  for (let i = Math.round(pos) - WHEEL_SIDE; i <= Math.round(pos) + WHEEL_SIDE; i++) {
    if (i < 0 || i > n) { out.push(`<span class="wi gone"></span>`); continue; }
    const it = wheelItem(i, pos, w, exact); out.push(`<span class="wi" style="${it.css}">${it.txt}</span>`);
  }
  return out.join("");
}
const wheelOf = el => { const d = el.dataset; return { k: d.wheel, min: Number(d.min), max: Number(d.max), step: Number(d.step), scale: d.scale === "count", n: isFinite(Number(d.max)) ? Math.round((Number(d.max) - Number(d.min)) / Number(d.step)) : Infinity }; };
// The wheel's glass motion lens: while the numbers turn, its copy of the drum (.wmag) is bent at the band's
// edges, more the faster it turns, and the bend dies away within a moment of it stopping, so a resting
// number is never bent ("it's not supposed to refract when static"). layout.js lensMap/lensInstance.
// On Full glass the turning numbers also split red and blue, and the band's edge with them, as the liquid glass press
// does ("the same global chromatic aberration effect as values are scrolled"): WHEEL_SPLIT of the bend
// (red bent less, blue more than green, three passes) and the rim split at ABERR's strength. Both die with the bend.
// (the split and the rim colours at 24.5%: halved, then 30% less twice, as the bend grew)
const WHEEL_SPLIT = .245, WHEEL_AB = .245, WHEEL_SETTLE = 380; // (ms: the bend's ease-out into the resting number)
function wheelRim(L, band, k) {
  if (!L.rim) return; const o = (1.6 * ABERR * WHEEL_AB * k).toFixed(2);
  band.style.boxShadow = k > .004 ? `inset ${o}px ${o}px 0 0 rgba(255,40,40,${(.75 * ABERR * WHEEL_AB * k).toFixed(2)}), inset -${o}px -${o}px 0 0 rgba(40,120,255,${(.8 * ABERR * WHEEL_AB * k).toFixed(2)})${L.edge}` : "";
}
function wheelLens(el, pos) {
  const now = performance.now(), L = el._lens || (el._lens = { pos, t: now, k: 0, raf: 0, inst: null });
  const dt = Math.max(1, now - L.t), v = Math.abs(pos - L.pos) / dt; L.pos = pos; L.t = now;
  if (!motionLensOK() || el.classList.contains("off")) return;
  L.v = Math.min(1, v / .006); // a value every ~170 ms bends fully (an unhurried turn shows the bend too)
  if (L.raf) return;
  let band = el.querySelector(":scope > .wlens"), mag = el.querySelector(":scope > .wmag"); if (!band || !mag) return;
  const tick = () => {
    // the card drawn anew as the value is saved (the end of a turn): the bend carries on in the new wheel, so it
    // still fades out there instead of vanishing with the old one
    if (!el.isConnected) {
      const nw = document.querySelector(`#list .wheel[data-wheel="${CSS.escape(el.dataset.wheel)}"]`), nb = nw && nw.querySelector(":scope > .wlens"), nm = nw && nw.querySelector(":scope > .wmag");
      if (L.inst) { L.inst.remove(); L.inst = null; }
      if (!nw || !nb || !nm || nw._lens?.raf) { L.raf = 0; return; }
      nw._lens = L; el = nw; band = nb; mag = nm; L.carried = true;
    }
    const t = performance.now();
    // no turn this frame: the speed falls away. The bend follows a turn quickly and, once the wheel stops, eases out
    // into the resting number along a half cosine over WHEEL_SETTLE ms (it dropped off in ~150 ms and snapped onto
    // it)
    if (t - L.t > 40) L.v = 0;
    if (L.v > 0) { L.k += (L.v - L.k) * .3; L.fade = null; }
    else { if (!L.fade) L.fade = { k: L.k, t }; const x = Math.min(1, (t - L.fade.t) / WHEEL_SETTLE); L.k = L.fade.k * (1 + Math.cos(Math.PI * x)) / 2; if (x >= 1) L.k = 0; }
    if (L.k < .004 && L.v < .004) { L.fade = null; L.raf = 0; L.k = 0; el.classList.remove("wbend"); wheelRim(L, band, 0); if (L.inst) { L.inst.remove(); L.inst = null; } return; }
    if (!L.inst) { const full = +($("phone").dataset.gt || 0) >= 2, bs = getComputedStyle(band);
      L.map = lensMap(band.offsetWidth, band.offsetHeight, parseFloat(bs.borderTopLeftRadius) || 0, LENS_WHEEL); L.shown = 0;
      L.rim = full; L.edge = full && bs.boxShadow && bs.boxShadow !== "none" ? ", " + bs.boxShadow : "";
      L.inst = lensInstance(mag, L.map, undefined, undefined, { split: full ? WHEEL_SPLIT : 0 }); const rb = band.getBoundingClientRect(), rm = mag.getBoundingClientRect(), k = rm.width / (mag.offsetWidth || 1) || 1; L.inst.place((rb.left - rm.left) / k, (rb.top - rm.top) / k); }
    // the numbers swap to the bent copy only once its lens picture is decoded (lensMap ready), as in a glide
    if (!el.classList.contains("wbend") && L.map.ready && (++L.shown >= 2 || L.carried)) el.classList.add("wbend");
    L.inst.set(L.k); if (el.classList.contains("wbend")) wheelRim(L, band, L.k); L.raf = requestAnimationFrame(tick);
  };
  L.raf = requestAnimationFrame(tick);
}
function wheelPaint(el, pos) {
  const w = wheelOf(el); let exact = null;
  if (offScale(w, pos) && !el._turning) { exact = Number(el.parentElement.querySelector(".wsrc")?.value); pos = Math.round(pos); }
  el.dataset.pos = pos; wheelLens(el, pos);
  const base = Math.round(pos) - WHEEL_SIDE;
  for (const tr of el.querySelectorAll(".wtrack")) { // the wheel's own track and its glass lens's copy (lensCopy, layout.js)
  const spans = tr.children;
  for (let j = 0; j < spans.length; j++) {
    const i = base + j, s = spans[j];
    if (i < 0 || i > w.n) { if (!s.classList.contains("gone")) { s.className = "wi gone"; s.removeAttribute("style"); s.textContent = ""; } continue; }
    const it = wheelItem(i, pos, w, exact);
    if (s.classList.contains("gone")) s.className = "wi";
    if (s.textContent !== it.txt) s.textContent = it.txt;
    s.style.cssText = it.css;
  }
  }
}
// the hidden input takes the value: input while it turns, change once it rests
function wheelSet(el, idx, final) {
  const w = wheelOf(el), src = el.parentElement.querySelector(".wsrc"); if (!src) return;
  const v = wheelFmt(wheelVal(w, idx), w.step);
  if (src.value !== v) { src.value = v; el.setAttribute("aria-valuenow", v); tapFeel("tick"); src.dispatchEvent(new Event("input", { bubbles: true })); }
  if (final && "before" in src.dataset) src.dispatchEvent(new Event("change", { bubbles: true }));
}
// a value set from elsewhere (a check, Reset, the edit pill) turns the wheel to it
$("list").addEventListener("input", e => {
  const t = e.target; if (!t.classList || !t.classList.contains("wsrc")) return;
  const el = t.parentElement.querySelector(".wheel"); if (!el || el._turning) return;
  const w = wheelOf(el), i = wheelIdx(w, t.value); if (isFinite(i)) wheelPaint(el, i);
}, true);
const wheelClamp = (w, p) => Math.max(0, Math.min(w.n, p));
// over: how far (in values) a fling carries past the value it comes to rest on before it settles back
// (a little more overshoot from flings); always under half a value, so it never ticks on to
// the next one. The ease is a "back" curve whose peak is exactly that far: 4c^3 / (27 (c + 1)^2) of the turn.
const backPeak = c => 4 * c ** 3 / (27 * (c + 1) ** 2);
function backFor(frac) { let lo = 0, hi = 12; for (let i = 0; i < 30; i++) { const m = (lo + hi) / 2; if (backPeak(m) < frac) lo = m; else hi = m; } return lo; }
function wheelGlide(el, to, done, over = 0) {
  cancelAnimationFrame(el._raf); el._turning = true;
  const w = wheelOf(el), from = Number(el.dataset.pos), dist = to - from, t0 = performance.now();
  const c = over > 0 && Math.abs(dist) > .5 ? backFor(Math.min(.45, over) / Math.abs(dist)) : 0;
  const dur = Math.min(900, 260 + Math.min(14, Math.abs(dist)) * 45) * (c ? 1.18 : 1);
  const ease = c ? x => 1 + (c + 1) * (x - 1) ** 3 + c * (x - 1) ** 2 : x => 1 - Math.pow(1 - x, 3);
  const step = now => {
    const x = Math.max(0, Math.min(1, (now - t0) / dur)), pos = from + dist * ease(x);
    wheelPaint(el, pos); wheelSet(el, wheelClamp(w, Math.round(pos)), false);
    if (x < 1) el._raf = requestAnimationFrame(step); else { el._turning = false; wheelPaint(el, to); wheelSet(el, to, true); if (done) done(); }
  };
  el._raf = requestAnimationFrame(step);
}
// a wheel caught mid-turn by a press that then is not a turn (a sideways swipe, a cancelled touch) comes to rest on
// the nearest value and saves it; it stayed between two numbers, its change never saved
const wheelRest = el => { const p = Number(el.dataset.pos); if (p % 1) wheelGlide(el, wheelClamp(wheelOf(el), Math.round(p))); };
(() => {
  let g = null, lastTap = { el: null, t: 0 }, editOnClick = null;
  const list = $("list");
  list.addEventListener("pointerdown", e => {
    const el = e.target.closest(".wheel"); if (!el || el.classList.contains("off") || e.button > 0) return;
    cancelAnimationFrame(el._raf); el._turning = false;
    g = { el, id: e.pointerId, x: e.clientX, y: e.clientY, p0: Number(el.dataset.pos), on: false, pts: [[performance.now(), e.clientY]], t: performance.now() };
    // the first press on a wheel selects its setting and flashes its part; later presses on it don't
    // (a later press is not a tap on the card either: the comparison playing for it carries on, as it does while the
    // wheel turns, instead of starting over each time the wheel is taken again: Max comment length)
    const k = el.dataset.wheel, fresh = selected !== k; if (fresh) { select(k, "list"); glideFresh(k); } else selectQuiet(k);
    // (on its default the right phone shows an example, 50 % beside a wheel at 0: it goes to the wheel's own value as the
    // finger lands, or the picture ran back from the example while the wheel already turned away from 0, Max, Dec 28;
    // a story already playing goes on, unless its picture glides from value to value)
    if (SCN[k] && (fresh || glides(k)) && sameVal(V(k), defaults[k])) liveScenario(k);
  });
  list.addEventListener("pointermove", e => {
    if (!g || e.pointerId !== g.id) return;
    const dx = e.clientX - g.x, dy = e.clientY - g.y;
    if (!g.on) {
      if (Math.abs(dx) > 10 && Math.abs(dx) > Math.abs(dy) * 1.5) { wheelRest(g.el); g = null; return; } // a sideways swipe isn't for the wheel
      if (Math.abs(dy) < 5) return;
      g.on = true; g.y = e.clientY; try { g.el.setPointerCapture(g.id); } catch { /* gone */ }
      g.el.classList.add("turning"); g.el._turning = true;
    }
    const w = wheelOf(g.el), px = wheelPx(w); let pos = g.p0 - (e.clientY - g.y) / px;
    // past either end it gives a little and pulls back (in drum px, whatever the speed)
    const give = d => (1 - 1 / (d * .55 / 60 + 1)) * 30;
    if (pos < 0) pos = -give(-pos * WHEEL_H) / WHEEL_H; else if (pos > w.n) pos = w.n + give((pos - w.n) * WHEEL_H) / WHEEL_H;
    wheelPaint(g.el, pos); wheelSet(g.el, wheelClamp(w, Math.round(pos)), false);
    const now = performance.now(); g.pts.push([now, e.clientY]); while (g.pts.length > 2 && now - g.pts[0][0] > 100) g.pts.shift();
  });
  const end = e => {
    if (!g || e.pointerId !== g.id) return;
    const { el, on } = g, w = wheelOf(el), pts = g.pts; g = null;
    el.classList.remove("turning");
    if (on) {
      // it coasts on with the finger's speed, then rests on the nearest value
      const dt = (pts[pts.length - 1][0] - pts[0][0]) / 1000, v = dt > 0 && performance.now() - pts[pts.length - 1][0] < 60 ? -(pts[pts.length - 1][1] - pts[0][1]) / dt / wheelPx(w) : 0;
      const to = wheelClamp(w, Math.round(Number(el.dataset.pos) + v * .28));
      // a fling (not a slow drag let go) overshoots a little, more for a longer turn
      wheelGlide(el, to, null, Math.abs(v) > 3 ? Math.min(.42, .14 + .035 * Math.abs(to - Number(el.dataset.pos))) : 0);
      return;
    }
    if (e.type !== "pointerup") { wheelRest(el); return; }
    // a tap: a value above or below turns to it; the middle one (or a second tap) opens the field to type a value
    const r = el.getBoundingClientRect(), off = (e.clientY - r.top - r.height / 2) / WHEEL_R, d = Math.abs(off) >= 1 ? Math.sign(off) * 3 : Math.round(Math.asin(off) * 180 / Math.PI / WHEEL_DEG);
    const now = performance.now(), dbl = lastTap.el === el && now - lastTap.t < 320; lastTap = { el, t: now };
    // (opened on the click that follows, not here: the press would give the focus back to the wheel, and the
    // phone shows its keyboard only for a field focused in the tap itself)
    if (d === 0 || dbl) { lastTap = { el: null, t: 0 }; editOnClick = el; setTimeout(() => { editOnClick = null; }, 600); return; }
    wheelGlide(el, wheelClamp(w, Math.round(Number(el.dataset.pos)) + d));
  };
  list.addEventListener("pointerup", end); list.addEventListener("pointercancel", end);
  list.addEventListener("click", e => { const el = e.target.closest && e.target.closest(".wheel"); if (el && el === editOnClick) { editOnClick = null; valueEdit(el); } });
  list.addEventListener("keydown", e => {
    const el = e.target.closest && e.target.closest(".wheel"); if (!el || el.classList.contains("off")) return;
    const w = wheelOf(el), p = Math.round(Number(el.dataset.pos));
    if (e.key === "ArrowLeft" || e.key === "ArrowDown") { wheelGlide(el, wheelClamp(w, p - 1)); e.preventDefault(); }
    else if (e.key === "ArrowRight" || e.key === "ArrowUp") { wheelGlide(el, wheelClamp(w, p + 1)); e.preventDefault(); }
    else if (e.key === "Enter") { valueEdit(el); e.preventDefault(); }
  });
})();
// The edit pill: the setting's name, a field and Done, on top of the keyboard (visualViewport). Typing
// changes the preview at once; Done, Enter or a tap elsewhere keeps the value (held within the range).
let vEdit = null;
function valueEdit(el) {
  if (vEdit) vEditClose(true);
  const w = wheelOf(el), src = el.parentElement.querySelector(".wsrc"); if (!src) return;
  const app = $("app"), hadBar = app.classList.contains("barhidden");
  const pill = document.createElement("div"); pill.className = "vpill"; pill.setAttribute("role", "dialog"); pill.setAttribute("aria-label", shownTitle(w.k));
  const range = isFinite(w.max) ? `${wheelFmt(w.min, w.step)} to ${wheelFmt(w.max, w.step)}` : `${wheelFmt(w.min, w.step)} or more`;
  pill.innerHTML = `<div class="vpt"><b>${esc(shownTitle(w.k))}</b><span>${esc(range)}</span></div><input class="vpin" type="text" inputmode="${w.step < 1 ? "decimal" : "numeric"}" enterkeyhint="done" value="${esc(src.value)}" aria-label="${esc(shownTitle(w.k))}"><button class="vpok" aria-label="Done">${I("check")}</button>`;
  app.appendChild(pill);
  vEdit = { el, src, pill, k: w.k, hadBar, before: src.value };
  window.vEditing = true; app.classList.add("barhidden", "vediting"); document.body.classList.add("vediting"); // the preview stays in view above the keyboard
  const inp = pill.querySelector(".vpin");
  // (held from the top, so it glides up with the keyboard and stays when the page then ends at the keyboard's edge: it
  // stood behind the rising keyboard and jumped over it)
  const place = () => { const a = app.getBoundingClientRect(), k = a.height / (app.offsetHeight || 1) || 1; 
    const was = parseFloat(pill.style.top), y = Math.round((Math.min(a.bottom, kbEdge()) - a.top) / k - 10 - pill.offsetHeight); if (y === was) return;
    const from = isNaN(was) ? 0 : was + (parseFloat(String(getComputedStyle(pill).translate).split(/\s+/)[1]) || 0) - y;
    pill.style.top = y + "px"; if (from && !GLIDE_REDUCED.matches) pill.animate([{ translate: `0 ${from}px` }, { translate: "0 0" }], { duration: 460, easing: getComputedStyle(document.documentElement).getPropertyValue("--spring").trim() || "ease-out" }); };
  place(); vEdit.place = place;
  if (window.visualViewport) { visualViewport.addEventListener("resize", place); visualViewport.addEventListener("scroll", place); }
  popFrom(pill, el, true);
  inp.focus({ preventScroll: true }); inp.select();
  inp.addEventListener("input", () => {
    const v = Number(inp.value.replace(",", ".")), ok = inp.value.trim() !== "" && isFinite(v) && v >= w.min && v <= w.max;
    pill.classList.toggle("bad", inp.value.trim() !== "" && !ok);
    if (ok) { src.value = String(v); src.dispatchEvent(new Event("input", { bubbles: true })); }
  });
  inp.addEventListener("keydown", e => { if (e.key === "Enter") { e.preventDefault(); vEditClose(true); } else if (e.key === "Escape") { e.preventDefault(); vEditClose(false); } });
  pill.querySelector(".vpok").addEventListener("click", () => vEditClose(true));
  vEdit.outside = e => { if (vEdit && !pill.contains(e.target)) vEditClose(true); };
  setTimeout(() => document.addEventListener("pointerdown", vEdit && vEdit.outside, true), 0);
}
function vEditClose(keep) {
  const v = vEdit; if (!v) return; vEdit = null; window.vEditing = false;
  document.removeEventListener("pointerdown", v.outside, true);
  if (window.visualViewport) { visualViewport.removeEventListener("resize", v.place); visualViewport.removeEventListener("scroll", v.place); }
  const w = wheelOf(v.el), inp = v.pill.querySelector(".vpin");
  let val = Number(String(inp.value).replace(",", "."));
  if (!keep || inp.value.trim() === "" || !isFinite(val)) val = Number(v.before);
  val = Math.max(w.min, Math.min(w.max, Math.round((val - w.min) / w.step) * w.step + w.min));
  inp.blur();
  const app = $("app"); app.classList.remove("vediting"); document.body.classList.remove("vediting"); if (!v.hadBar) app.classList.remove("barhidden");
  const src = v.el.isConnected ? v.src : document.querySelector(`#list .wsrc[data-set="${CSS.escape(v.k)}"]`);
  if (src) {
    if (src.value !== wheelFmt(val, w.step)) { src.value = wheelFmt(val, w.step); src.dispatchEvent(new Event("input", { bubbles: true })); }
    if ("before" in src.dataset) src.dispatchEvent(new Event("change", { bubbles: true }));
  }
  const back = v.el.isConnected ? v.el : document.querySelector(`#list .wheel[data-wheel="${CSS.escape(v.k)}"]`);
  if (!popFrom(v.pill, back, false, () => v.pill.remove())) v.pill.remove();
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { press, LONG, pressWait, cancelPress, typingTop, kbEdge, kbComing, kbUp, kbPredict, typingRebind, dlgTyping,
  typeNow, liveDrop, colorLive, askEditorOff, askOrderReset, setMode, wheelHTML };
expose({ press: () => press, LONG: () => LONG, PRESS_LEAD: () => PRESS_LEAD, drag: () => drag,
  scrollTargets: () => scrollTargets, OWN_PRESS: () => OWN_PRESS, down: () => down, pressWaits: () => pressWaits,
  pressWait: () => pressWait, cancelPress: () => cancelPress, move: () => move, up: () => up, lastTap: () => lastTap,
  downOn: () => downOn, wentPlace: () => wentPlace, goToPlace: () => goToPlace, setTray: () => setTray,
  listMsg: () => listMsg, TYPE_FIELDS: () => TYPE_FIELDS, typing: () => typing, typedDown: () => typedDown,
  typedHeld: () => typedHeld, typingAfter: () => typingAfter, typingCard: () => typingCard, typingTop: () => typingTop,
  TYPE_GAP: () => TYPE_GAP, KB_MIN: () => KB_MIN, KB_WAIT: () => KB_WAIT, kbSoon: () => kbSoon, kbTold: () => kbTold,
  kbPage: () => kbPage, kbEdge: () => kbEdge, kbComing: () => kbComing, kbBase: () => kbBase, kbUp: () => kbUp,
  TEXT_FIELD: () => TEXT_FIELD, kbCheck: () => kbCheck, KB_KEY: () => KB_KEY, kbKnown: () => kbKnown,
  kbGuess: () => kbGuess, kbPredict: () => kbPredict, kbMoved: () => kbMoved, kbGone: () => kbGone,
  kbResized: () => kbResized, kbOver: () => kbOver, typeGoal: () => typeGoal, typingPlace: () => typingPlace,
  TYPE_FILL: () => TYPE_FILL, cssLayers: () => cssLayers, typingFill: () => typingFill, typingMark: () => typingMark,
  typingLift: () => typingLift, typingDrop: () => typingDrop, afterTyping: () => afterTyping,
  typingRebind: () => typingRebind, typingAddNow: () => typingAddNow, DLG_FIELDS: () => DLG_FIELDS,
  dlgTyping: () => dlgTyping, dlgTypeLift: () => dlgTypeLift, dlgTypeDrop: () => dlgTypeDrop, typeNow: () => typeNow,
  colRaf: () => colRaf, colNext: () => colNext, liveDrop: () => liveDrop, colorLive: () => colorLive,
  tabDrag: () => tabDrag, askEditorOff: () => askEditorOff, askOrderReset: () => askOrderReset, setMode: () => setMode,
  WHEEL_H: () => WHEEL_H, WHEEL_DEG: () => WHEEL_DEG, WHEEL_SIDE: () => WHEEL_SIDE, WHEEL_R: () => WHEEL_R,
  wheelFmt: () => wheelFmt, COUNT_WHEEL: () => COUNT_WHEEL, COUNT_STEPS: () => COUNT_STEPS, countAt: () => countAt,
  countIdx: () => countIdx, wheelVal: () => wheelVal, wheelIdx: () => wheelIdx, COUNT_TXT: () => COUNT_TXT,
  wheelTxt: () => wheelTxt, offScale: () => offScale, wheelPx: () => wheelPx, wheelHTML: () => wheelHTML,
  wheelItem: () => wheelItem, wheelItems: () => wheelItems, wheelOf: () => wheelOf, WHEEL_SPLIT: () => WHEEL_SPLIT,
  WHEEL_AB: () => WHEEL_AB, WHEEL_SETTLE: () => WHEEL_SETTLE, wheelRim: () => wheelRim, wheelLens: () => wheelLens,
  wheelPaint: () => wheelPaint, wheelSet: () => wheelSet, wheelClamp: () => wheelClamp, backPeak: () => backPeak,
  backFor: () => backFor, wheelGlide: () => wheelGlide, wheelRest: () => wheelRest, vEdit: () => vEdit,
  valueEdit: () => valueEdit, vEditClose: () => vEditClose },
  { press: v => (press = v), drag: v => (drag = v), scrollTargets: v => (scrollTargets = v), down: v => (down = v),
  pressWaits: v => (pressWaits = v), pressWait: v => (pressWait = v), cancelPress: v => (cancelPress = v),
  move: v => (move = v), up: v => (up = v), lastTap: v => (lastTap = v), downOn: v => (downOn = v),
  wentPlace: v => (wentPlace = v), goToPlace: v => (goToPlace = v), setTray: v => (setTray = v),
  typing: v => (typing = v), typedDown: v => (typedDown = v), typedHeld: v => (typedHeld = v),
  typingAfter: v => (typingAfter = v), kbSoon: v => (kbSoon = v), kbTold: v => (kbTold = v), kbPage: v => (kbPage = v),
  kbBase: v => (kbBase = v), kbUp: v => (kbUp = v), kbCheck: v => (kbCheck = v), kbKnown: v => (kbKnown = v),
  kbPredict: v => (kbPredict = v), kbMoved: v => (kbMoved = v), kbGone: v => (kbGone = v), kbOver: v => (kbOver = v),
  typeGoal: v => (typeGoal = v), typingPlace: v => (typingPlace = v), typingFill: v => (typingFill = v),
  typingLift: v => (typingLift = v), typingDrop: v => (typingDrop = v), afterTyping: v => (afterTyping = v),
  typingRebind: v => (typingRebind = v), typingAddNow: v => (typingAddNow = v), dlgTyping: v => (dlgTyping = v),
  dlgTypeLift: v => (dlgTypeLift = v), dlgTypeDrop: v => (dlgTypeDrop = v), typeNow: v => (typeNow = v),
  colRaf: v => (colRaf = v), colNext: v => (colNext = v), liveDrop: v => (liveDrop = v),
  colorLive: v => (colorLive = v), askEditorOff: v => (askEditorOff = v), askOrderReset: v => (askOrderReset = v),
  setMode: v => (setMode = v), countIdx: v => (countIdx = v), wheelHTML: v => (wheelHTML = v),
  wheelItem: v => (wheelItem = v), wheelItems: v => (wheelItems = v), wheelRim: v => (wheelRim = v),
  wheelLens: v => (wheelLens = v), wheelPaint: v => (wheelPaint = v), wheelSet: v => (wheelSet = v),
  backFor: v => (backFor = v), wheelGlide: v => (wheelGlide = v), vEdit: v => (vEdit = v),
  valueEdit: v => (valueEdit = v), vEditClose: v => (vEditClose = v) });
