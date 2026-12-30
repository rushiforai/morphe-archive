"use strict";
// Pointer handling (tap, hold, drag), list controls, tabs and the menus.
import "./keyboard.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, textSwap } from "./dom.js";
import {
  A,
  DRAWS_NOTHING,
  GROUPS,
  I,
  PREF,
  SHOWS_NOTHING_UNLESS,
  V,
  colCss,
  defaults,
  design,
  entryLabel,
  esc,
  groupOf,
  grouped,
  mode,
  openingTab,
  parentsOk,
  section,
  selected,
  setDesign,
  setGrouped,
  setModeValue,
  setPref,
  setSelected,
  shown,
  shownTitle,
  state,
  store,
  tabOrder,
  tapFeel,
} from "./core.js";
import { pickerOpen, returnTo, setReturnTo, setTrayOpen, trayOpen } from "./scenes/sections.js";
import { SCN } from "./stories/kit.js";
import { YT_APP, inVersion } from "./stories/version.js";
import { glideFresh, glides, liveScenario, playScenario, stopScenario } from "./stories/section-order.js";
import { stopDemo } from "./demos/engine.js";
import { DEMOS, LIVE_HUD, startDemo } from "./demos/gestures.js";
import { sectionOf } from "./stories/members.js";
import { chooseCard, groupTogglePut, renderBar } from "./list.js";
import {
  applyOrder,
  markTab,
  menuSwap,
  pickSuppress,
  renderStage,
  setCustomOrder,
  setGroupOrder,
  setPicker,
  setStageStale,
} from "./list-menu.js";
import {
  inlineSwOf,
  listChoose,
  listItems,
  listJSON,
  listNumeric,
  listRemove,
  listSet,
  rangeLabel,
  sameVal,
  setLchPeek,
} from "./list-controls.js";
import { availKeys, blockerOf } from "./list-needs.js";
import { choiceDialog, colorPop, orderDialog, pickDialog, runActionRow, textDialog } from "./list-dialogs.js";
import { FILE_PICK, slideLine } from "./list-fit.js";
import {
  byPlaceOf,
  collapsed,
  keepFold,
  lastOpen,
  peekPar,
  pickedFiles,
  renderList,
  setPeekPar,
} from "./list-render.js";
import { GLIDE_REDUCED, bandBody, modeButtons, optGlide, optSnap, toggleBand, toggleGlide } from "./list-glide.js";
import { commit, openResult, searching, setFromResults, setQuery, setSearch } from "./list-search.js";
import { closeDialog, openDialog, popFrom, setCardTap } from "./list-popups.js";
import { askFirst, borrowPopup, designPopup, seg3Snap } from "./list-changes.js";
import { flashRow, highlight, scrollRowIntoView, snack, takeMeHigh, touchSel } from "./interactions.js";
import {
  afterChange,
  canToggle,
  changeRefused,
  coerce,
  ensureMod,
  fromColor,
  ghost,
  ghostTimers,
  goToSetting,
  menuCovers,
  openFor,
  quickSection,
  select,
  selectQuiet,
  switchSection,
  toggle,
} from "./select.js";
import { afterTyping, kbEdge, typing, typingAddNow } from "./keyboard.js";
import { LENS_WHEEL, lensInstance, lensMap, motionLensOK, theme, uiNo, uiPick } from "./layout.js";
import { ABERR, TAB_GLASS_HOLD, liquidCancel, liquidTier } from "./liquid.js";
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
const OWN_PRESS = ".sw,.lt7,input,select,textarea,button.opt,.selbtn,.lst,.lreset,.filepick,.goto,.kidbtn,[data-tray],.wheel,.actpill:enabled,.colpill:enabled";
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
$("list").addEventListener("click", e => { const b = e.target.closest("[data-act]"); if (b && !b.disabled) { e.stopPropagation(); const k = b.dataset.act; askFirst(k, () => { select(k, "list"); runActionRow(k); }); } });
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
    askFirst(k, () => {
      openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Restore the default list?</h2><p>${esc(shownTitle(k))} goes back to Morphe's own list${def.length ? ":" : "."}</p>${def.length ? `<p class="t2">${def.map(t => esc(t) + (num ? "×" : "")).join(", ")}</p>` : ""}<div class="acts"><button class="dbtn tonal" data-dlg-cancel>Cancel</button><button class="dbtn primary" data-dlg-ok>Restore</button></div>`);
      $("dlgBox").onclick = null;
      $("dlgBox").querySelector("[data-dlg-cancel]").onclick = closeDialog;
      $("dlgBox").querySelector("[data-dlg-ok]").onclick = () => { closeDialog(); if (listJSON(k)) { ensureMod(); touchSel(k); const before = state[k]; setPref(k, defaults[k] ?? ""); afterChange(k, before); } else listSet(k, def); };
    });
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
  if (mo) { const { more, target } = mo.dataset; askFirst(more, () => borrowPopup(more, target)); return; }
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
    if (sectionOf(target) !== section && PREF[target].type) { askFirst(k, () => borrowPopup(k, target)); return; }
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
$("list").addEventListener("click", e => { const b = e.target.closest("[data-color]"); if (b && !b.disabled) { e.stopPropagation(); const k = b.dataset.color; askFirst(k, () => { select(k, "list"); colorPop(k); }); } });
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
$("list").addEventListener("click", e => { const b = e.target.closest("[data-selbtn]"); if (b && !b.disabled) { const k = b.dataset.selbtn; askFirst(k, () => { select(k, "list"); choiceDialog(k); }); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-pickbtn]"); if (b && !b.disabled) { const k = b.dataset.pickbtn; askFirst(k, () => { select(k, "list"); pickDialog(k); }); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-txtbtn]"); if (b && !b.disabled) { const k = b.dataset.txtbtn; askFirst(k, () => { select(k, "list"); textDialog(k); }); } });
$("list").addEventListener("click", e => { const b = e.target.closest("[data-ordbtn]"); if (b && !b.disabled) { const k = b.dataset.ordbtn; askFirst(k, () => { select(k, "list"); orderDialog(k); }); } });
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
    if (box.inert || e.button > 0 || st && st.mode === "lift" && st.id !== e.pointerId) return; // (a second finger: the lifted tab stays the first one's)
    const t = e.target.closest("[data-tab]");
    if (st) clearTimeout(st.hold);
    // In the Glass design a hold drives the liquid glass along the row (liquid.js; at the row's ends it scrolls it), so
    // it does not pick the tab up to move it: both at once moved the tabs under the glass, the words jumped and the
    // picked-up tab's outline stayed
    const glass = liquidTier() >= 0;
    st = { x: e.clientX, sl: box.scrollLeft, t, mode: null, id: e.pointerId, glass };
    if (t) st.hold = setTimeout(() => { if (!st || st.mode) return; if (st.glass) { st.mode = "glass"; return; } st.mode = "lift"; t.classList.add("lift"); box.setPointerCapture(st.id); tapFeel("lift"); }, glass ? TAB_GLASS_HOLD : 450);
  });
  box.addEventListener("pointermove", e => {
    if (!st || e.pointerId !== st.id) return;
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
  const end = e => {
    if (!st || e.pointerId !== st.id) return; clearTimeout(st.hold);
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
// what a finger can still place (1.5 px) and what still turns at all (40 px); an open-ended number, or one running into
// the thousands, counts as 0 to 100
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
// some sliders Morphe shows divided (15 is 1.5x: range.divisor); what is shown and typed is Morphe's figure
const wheelDiv = k => PREF[k]?.range?.divisor || 1;
const wheelShown = (w, v) => wheelDiv(w.k) > 1 ? (v / wheelDiv(w.k)).toFixed(1) : wheelFmt(v, w.step);
const wheelTyped = (w, t) => { const d = wheelDiv(w.k), n = Number(String(t).replace(",", ".")); return d > 1 ? Math.round(n * d) : n; };
const wheelTxt = (w, v) => rangeLabel(w.k, v) || (w.scale ? COUNT_TXT.format(Number(v)) : wheelShown(w, v));
// a typed count between two of the round ones: the wheel rests on the nearer one and shows the typed number there
const offScale = (w, pos) => w.scale && Math.abs(pos - Math.round(pos)) > 1e-6;
const wheelPx = w => Math.max(1.5, Math.min(40, 9 * 100 / (w.n > 0 && w.n <= 600 ? w.n : 100)));
function wheelHTML(k, min, max, step, v, dis) {
  const w = { k, min, max, step, scale: COUNT_WHEEL.test(k), n: isFinite(max) ? Math.round((max - min) / step) : Infinity }, p0 = wheelIdx(w, v), pos = offScale(w, p0) ? Math.round(p0) : p0, exact = pos !== p0 ? Number(v) : null, items = wheelItems(w, pos, exact);
  return `<div class="wheel${dis ? " off" : ""}" data-wheel="${k}" data-min="${min}" data-max="${max}" data-step="${step}"${w.scale ? ' data-scale="count"' : ""} data-pos="${pos}" tabindex="${dis ? -1 : 0}" role="slider" aria-orientation="vertical" aria-label="${esc(shownTitle(k))}" aria-valuenow="${esc(String(v))}" aria-valuetext="${esc(wheelTxt(w, v))}"${isFinite(max) ? ` aria-valuemin="${min}" aria-valuemax="${max}"` : ""}><i class="wlens"></i><div class="wtrack">${items}</div><b class="wmag" aria-hidden="true"><div class="wtrack">${items}</div></b></div>`;
}
// the values around pos (a fractional index): each placed on the drum (y = R sin a), squeezed and faded
// toward the top and bottom; the glass design blurs them too
function wheelItem(i, pos, w, exact = null) {
  const a = (i - pos) * WHEEL_DEG, rad = a * Math.PI / 180, c = Math.cos(rad), y = WHEEL_R * Math.sin(rad);
  const near = Math.max(0, 1 - Math.abs(i - pos)), txt = wheelTxt(w, exact != null && i === pos ? exact : wheelVal(w, i));
  // (words, "No limit", smaller: at the numbers' size they stuck out of the band)
  return { txt, css: `transform:translateY(${y.toFixed(1)}px) scaleY(${Math.max(.05, c).toFixed(3)});opacity:${Math.abs(a) >= 90 ? 0 : (.2 + .8 * c * c * c).toFixed(3)};--wb:${(Math.min(1, Math.abs(a) / 70) * 2.2).toFixed(2)}px;--wn:${near.toFixed(2)}${/[a-z]{4}/i.test(txt) ? ";font-size:calc(11px * var(--tx, 1))" : ""}` };
}
function wheelItems(w, pos, exact) {
  const n = w.n, out = [];
  for (let i = Math.round(pos) - WHEEL_SIDE; i <= Math.round(pos) + WHEEL_SIDE; i++) {
    if (i < 0 || i > n) { out.push(`<span class="wi gone"></span>`); continue; }
    const it = wheelItem(i, pos, w, exact); out.push(`<span class="wi" style="${it.css}">${esc(it.txt)}</span>`);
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
  if (src.value !== v) { src.value = v; el.setAttribute("aria-valuenow", v); el.setAttribute("aria-valuetext", wheelTxt(w, v)); tapFeel("tick"); src.dispatchEvent(new Event("input", { bubbles: true })); }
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
    if (g && g.id !== e.pointerId && g.el.isConnected) return; // a second finger: the wheel in hand keeps its turn, and saves it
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
  const div = wheelDiv(w.k), range = isFinite(w.max) ? `${wheelShown(w, w.min)} to ${wheelShown(w, w.max)}` : `${wheelShown(w, w.min)} or more`;
  pill.innerHTML = `<div class="vpt"><b>${esc(shownTitle(w.k))}</b><span>${esc(range)}</span></div><input class="vpin" type="text" inputmode="${w.step < 1 || div > 1 ? "decimal" : "numeric"}" enterkeyhint="done" value="${esc(div > 1 ? wheelShown(w, src.value) : src.value)}" aria-label="${esc(shownTitle(w.k))}"><button class="vpok" aria-label="Done">${I("check")}</button>`;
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
    const v = wheelTyped(w, inp.value), ok = inp.value.trim() !== "" && isFinite(v) && v >= w.min && v <= w.max;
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
  let val = wheelTyped(w, inp.value);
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
export {
  LONG,
  askEditorOff,
  askOrderReset,
  cancelPress,
  colorLive,
  listMsg,
  liveDrop,
  press,
  pressWait,
  setMode,
  vEdit,
  vEditClose,
  wheelHTML,
};
expose({
  COUNT_STEPS: () => COUNT_STEPS,
  COUNT_TXT: () => COUNT_TXT,
  COUNT_WHEEL: () => COUNT_WHEEL,
  LONG: () => LONG,
  OWN_PRESS: () => OWN_PRESS,
  PRESS_LEAD: () => PRESS_LEAD,
  WHEEL_AB: () => WHEEL_AB,
  WHEEL_DEG: () => WHEEL_DEG,
  WHEEL_H: () => WHEEL_H,
  WHEEL_R: () => WHEEL_R,
  WHEEL_SETTLE: () => WHEEL_SETTLE,
  WHEEL_SIDE: () => WHEEL_SIDE,
  WHEEL_SPLIT: () => WHEEL_SPLIT,
  askEditorOff: () => askEditorOff,
  askOrderReset: () => askOrderReset,
  backFor: () => backFor,
  backPeak: () => backPeak,
  cancelPress: () => cancelPress,
  colNext: () => colNext,
  colRaf: () => colRaf,
  colorLive: () => colorLive,
  countAt: () => countAt,
  countIdx: () => countIdx,
  down: () => down,
  downOn: () => downOn,
  drag: () => drag,
  goToPlace: () => goToPlace,
  lastTap: () => lastTap,
  listMsg: () => listMsg,
  liveDrop: () => liveDrop,
  move: () => move,
  offScale: () => offScale,
  press: () => press,
  pressWait: () => pressWait,
  pressWaits: () => pressWaits,
  scrollTargets: () => scrollTargets,
  setMode: () => setMode,
  setTray: () => setTray,
  tabDrag: () => tabDrag,
  up: () => up,
  vEdit: () => vEdit,
  vEditClose: () => vEditClose,
  valueEdit: () => valueEdit,
  wentPlace: () => wentPlace,
  wheelClamp: () => wheelClamp,
  wheelDiv: () => wheelDiv,
  wheelFmt: () => wheelFmt,
  wheelGlide: () => wheelGlide,
  wheelHTML: () => wheelHTML,
  wheelIdx: () => wheelIdx,
  wheelItem: () => wheelItem,
  wheelItems: () => wheelItems,
  wheelLens: () => wheelLens,
  wheelOf: () => wheelOf,
  wheelPaint: () => wheelPaint,
  wheelPx: () => wheelPx,
  wheelRest: () => wheelRest,
  wheelRim: () => wheelRim,
  wheelSet: () => wheelSet,
  wheelShown: () => wheelShown,
  wheelTxt: () => wheelTxt,
  wheelTyped: () => wheelTyped,
  wheelVal: () => wheelVal,
}, {
  colNext: v => (colNext = v),
  colRaf: v => (colRaf = v),
  downOn: v => (downOn = v),
  drag: v => (drag = v),
  lastTap: v => (lastTap = v),
  press: v => (press = v),
  pressWaits: v => (pressWaits = v),
  vEdit: v => (vEdit = v),
  wentPlace: v => (wentPlace = v),
});
