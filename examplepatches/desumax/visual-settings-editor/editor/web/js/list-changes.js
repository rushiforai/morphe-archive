"use strict";
// The design sample popup, change confirmations and warnings, resets, and the bar that hides on scroll.
import "./list-popups.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose, ext } from "./env.js";
import { $ } from "./dom.js";
import {
  CAT,
  I,
  LS_STATE,
  PREF,
  SECTIONS,
  changedPrefs,
  defaults,
  design,
  esc,
  parentsOk,
  rowless,
  section,
  setPref,
  setPrefs,
  shownTitle,
  state,
  stateWord,
} from "./core.js";
import { baseline, pickerOpen } from "./scenes/sections.js";
import { entriesFor, evalRule, inVersion, previewIsTablet, ruleVal } from "./stories/version.js";
import { buildMembers, sectionKeys, sectionOf } from "./stories/members.js";
import { renderBar } from "./list.js";
import { setPicker } from "./list-menu.js";
import { entryLabelOf, sameVal } from "./list-controls.js";
import { blockerOf, liveNeeds, toldOtherwise, unmetClauses } from "./list-needs.js";
import { renderList, rowHTML } from "./list-render.js";
import {
  fillPaint,
  glideNow,
  glideRun,
  glideStop,
  optGlide,
  optSnap,
  toggleGlide,
  ulkMust,
  unlockFx,
} from "./list-glide.js";
import { backToResults, commit, renderInspector, searching } from "./list-search.js";
import {
  DESIGN_SAMPLE,
  DLG_CLOSE_MS,
  LIST_DESIGNS,
  SEG3_KEEP,
  closeDialog,
  dlgOnClose,
  openDialog,
  pendingRestart,
  restartDialog,
  setDlgOnClose,
  webLeave,
} from "./list-popups.js";
import { scrollRowIntoView, snack } from "./interactions.js";
import { coerce, ensureMod, goToSetting, select } from "./select.js";
import { press } from "./press.js";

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
// design's liquid press on them (switching Settings or UI design in Glass, both toggles reacted)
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
  // UI design and Settings design: one length for both three-way toggles, the longer one's
  // Settings design lost its third choice on Dec 4; the toggles keep their length, for symmetry. So the
  // length is also never under that of the three choices it had (SEG3_KEEP, measured as text in the buttons' own
  // font and padding, so nothing is added to the menu to measure it).
  const twins = [...root.querySelectorAll(".themerow.uirow .seg3")];
  if (twins.length > 1 && twins[0].offsetWidth) {
    twins.forEach(t => { t.style.width = ""; });
    const w = Math.max(Math.round(seg3KeepWidth(twins[0])), ...twins.map(t => t.offsetWidth));
    twins.forEach(t => { t.style.width = Math.ceil(w) + "px"; });
    // measured before the buttons' font was in (the catalogue loading early can win that race): the text was measured in
    // the fallback font (a pixel off), so the toggles are placed again once the fonts are ready
    const b = twins[0].querySelector("button");
    if (b && document.fonts && !document.fonts.check(getComputedStyle(b).font)) document.fonts.ready.then(() => { if (root.isConnected) placeSeg3(root); });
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
function storeBaseline() { try { localStorage.setItem(LS_STATE + "-baseline", JSON.stringify(baseline)); } catch { /* storage unavailable */ } }
// with the search bar open, the back arrow closes search (like its cross), it doesn't leave the editor;
// this runs before any other handler of the arrow, the in-app one too
$("btnBack").addEventListener("click", e => { if (searching) { e.stopImmediatePropagation(); e.preventDefault(); $("qClose").click(); } }, true);
$("btnBack").onclick = () => {
  // web frame: the menu's bar has no room for the screen pill beside Disable redesign (base.css), so the
  // arrow puts the menu away first, as the pill did; the app's menu is its own page and Back leaves it
  if (pickerOpen && !document.documentElement.classList.contains("inapp")) return setPicker(false);
  if (backToResults()) return; // a setting opened from the search results: back to them (list-search.js)
  if (flushWarning(() => $("btnBack").onclick())) return; // (as the app's leave, app-post.js)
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
// in the app the editor showed Android's (every such box should follow the redesign). The question
// is asked here, in the editor's dialog and with Morphe's text, before the change is drawn or saved: OK goes on
// with it, anything else puts the value back. confirmedKeys: changes already confirmed here, so the app saves
// them without asking a second time (app-post.js). Returns true while it is asking.
const confirmedKeys = new Set();
const valueWord = k => PREF[k].type === "boolean" ? stateWord(k, !!state[k]) : entriesFor(k) ? entryLabelOf(k, String(state[k])) : "";
function confirmChange(k, before, go) {
  const p = PREF[k];
  if (!p || !p.dialog || sameVal(state[k], defaults[k]) || sameVal(state[k], before)) return false;
  // (which setting and choice it is about: it comes when the card is left, so another screen may be up by then)
  openDialog(`<h2 id="dlgTitle">${esc(ext.confirmTitle || "Do you wish to proceed?")}</h2><div class="dbody"><p><b>${esc(shownTitle(k))}</b>${valueWord(k) && `: ${esc(valueWord(k))}`}</p>${dialogBody(p.dialog)}</div>
    <div class="acts"><button class="dbtn primary" data-dlg-ok>OK</button><button class="dbtn tonal" data-dlg-cancel>Cancel</button></div>`);
  const box = $("dlgBox"); box.onclick = box.onchange = null; box.dataset.confirm = k;
  setDlgOnClose(() => { delete box.dataset.confirm; setPref(k, before); changedPrefs.delete(k); commit(); showCancelled(k); });
  box.querySelector("[data-dlg-cancel]").onclick = closeDialog;
  box.querySelector("[data-dlg-ok]").onclick = () => { setDlgOnClose(null); delete box.dataset.confirm; closeDialog(); confirmedKeys.add(k); go(); };
  return true;
}
// Answered no (Cancel, Back, the scrim): the change is undone, and it shows (Max, Dec 27: "if I cancel, what happens? the
// user can't see the action being canceled"; and leaving right after, no restart prompt came, as nothing was left to
// restart for): the card comes back where the menu or another screen took its place, and a message names what it is on.
function showCancelled(k) {
  const word = valueWord(k), msg = `Cancelled. <b>${esc(shownTitle(k))}</b> ${word ? `is back on ${esc(word)}` : "is back as it was"}`;
  setTimeout(() => { if ($("dlg").classList.contains("open")) return; if (pickerOpen || sectionOf(k) !== section) { setPicker(false); goToSetting(k); } snack(msg); }, 0);
}
// The question waits until the card is left (App icon: "the toggles only trigger the warning window if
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
  const back = dlgOnClose; setDlgOnClose(() => { heldKeys.delete(k); back(); });
  return true;
}
const leavesHeld = k => !!warnHeld && k !== warnHeld.card && k !== warnHeld.k; // k is another card than the one with the held question
// What opens a pop-up from card k: a question another card holds comes first, the pop-up after its OK (opened over the
// question, the pop-up answered it with no, unseen)
const askFirst = (k, go) => { if (!leavesHeld(k) || !flushWarning(go)) go(); };
// Settings from other screens changed through the popup count as part of this screen for Reset.
const borrowed = {};
// Every setting it still needs is in the popup, in the order Morphe's rule names them (Glass
// miniplayer's popup offered only the glass navigation bar; Minimal or Minimal 2 in Miniplayer type comes first).
function borrowPopup(k, target) {
  const un = parentsOk(k) ? [] : unmetClauses(k), inRule = c => [...new Set([...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1]))].filter(x => PREF[x] && inVersion(x) && x !== k);
  const classic = (toldOtherwise(k) ? [] : PREF[k].parents).filter(x => x.key === target || x.mode !== "any" && PREF[x.key] && (x.mode === "not") === !!state[x.key]);
  // (a setting newer than the catalogue has no rule here: Morphe's own answer names all it needs and the side of each)
  const live = classic.length || un.some(c => inRule(c).length) || parentsOk(k) ? [] : liveNeeds(k), side = Object.fromEntries(live.map(([x, want]) => [x, want ?? !state[x]]));
  const keys = [...new Set([...classic.map(x => x.key), ...un.flatMap(inRule), ...live.map(n => n[0]), target])];
  // (what locks one of these comes first, in the same pop-up)
  for (let i = 0; i < keys.length && keys.length < 9; i++) { const b = parentsOk(keys[i]) ? null : blockerOf(keys[i]); if (b && b !== k && !keys.includes(b)) keys.splice(i--, 0, b); }
  // The choices of x that unlock k. Only these are offered (Max, Dec 27, Custom activity name: "the feature only enables if
  // "custom" is selected so why are the other options presented?"); all of them where the rule doesn't tell them apart
  const fits = Object.fromEntries(keys.map(x => { const cs = un.filter(c => inRule(c).includes(x)), all = (entriesFor(x) || []).map(e => String(e.value));
    const ok = all.filter(v => cs.every(c => { try { return evalRule(c, y => y === x ? coerce(x, v) : ruleVal(y)); } catch { return true; } }));
    return [x, cs.length && ok.length && ok.length < all.length ? ok : null]; }));
  // The side of a switch that k, or another setting of this pop-up, needs (Dec 27, Player and miniplayer buttons: it said
  // "Player controls background Hide", the very thing that kept Glass player controls background locked in it)
  const clauses = Object.fromEntries([k, ...keys].map(y => [y, y === k ? un : unmetClauses(y)]));
  const needOn = Object.fromEntries(keys.map(x => {
    for (const y of [k, ...keys]) { if (y === x) continue;
      const q = PREF[y].parents.find(q => q.key === x), c = clauses[y].find(c => inRule(c).includes(x));
      if (q && (y !== k || classic.includes(q))) return [x, q.mode !== "not"];
      if (c) try { return [x, !!evalRule(c, z => z === x ? true : ruleVal(z))]; } catch { /* On */ } }
    return [x, side[x] ?? true]; }));
  // (one choice that doesn't do is shorter said than all that do)
  const choice = x => { const no = (entriesFor(x) || []).filter(e => !fits[x].includes(String(e.value))), n = no.length === 1 && fits[x].length > 1; return `set to ${n ? "anything but " : ""}${esc((n ? [no[0].value] : fits[x]).map(v => entryLabelOf(x, v)).join(" or "))}`; };
  const wants = x => PREF[x].type === "boolean" ? esc(stateWord(x, needOn[x])) : fits[x] && fits[x].length < 4 ? choice(x) : "";
  // One choice of a list unlocks it: a two-way toggle from the choice it has to that one, like the switches here (a lone
  // pill that is not lit says neither what is set now nor what to do with it: Max, Dec 27, "I didn't like the fix")
  const first = Object.fromEntries(keys.map(x => [x, state[x]]));
  const oneHTML = x => { const on = String(state[x]) === fits[x][0], [l0, l1] = [first[x], fits[x][0]].map(v => esc(entryLabelOf(x, v)));
    return `<button class="lt7" role="switch" data-one="${x}" aria-checked="${on}" data-at="${on ? "r" : "l"}" data-tone="pos" aria-label="${esc(shownTitle(x))}: ${on ? l1 : l0}"><i></i><span>${l0}</span><span>${l1}</span></button>`; };
  const rows = () => { const d = document.createElement("div"), pop = new Set(keys); d.innerHTML = keys.map(x => rowHTML(x, false, pop).replace('class="row', 'class="row inpop')).join("");
    d.querySelectorAll(".opt[data-set]").forEach(o => { const f = fits[o.dataset.set]; if (f && !f.includes(o.dataset.val)) o.remove(); });
    keys.forEach(x => { const c = fits[x] && fits[x].length === 1 && d.querySelector(`[data-row="${x}"] .ctl`); if (c) { c.className = "ctl onelt"; c.innerHTML = oneHTML(x); } });
    return d.innerHTML; };
  // Several of which one is enough are in the list below, not named again (Max, Dec 28, Unblurred thumbnails: "description of
  // this pop up is gigantic")
  const either = un.length === 1 && un[0].includes("||") || live.length > 1 && live.every(n => n[1] == null), say = x => `<b>${esc(shownTitle(x))}</b> ${wants(x)}`.trim();
  const must = either ? keys.filter(x => classic.some(q => q.key === x)) : keys, any = keys.filter(x => !must.includes(x)), how = [...new Set(any.map(x => wants(x).replace(/^set to (?=anything but).*|^set to /, "")))];
  const one = how.length === 1 && how[0] ? ` to <b>${how[0]}</b>` : "", few = any.length < 3 && any.map(say).join(" or ");
  const needs = few === false && !must.length ? (one ? `Set any one of these${one}` : "Change any one of these") : "Needs " + [...must.map(say), few === false ? `any one of the others${one && " set" + one}` : few].filter(Boolean).join(" and ");
  // (where it lives is said only when that is another screen than k's own)
  const away = keys.length === 1 && sectionOf(target) !== sectionOf(k) && SECTIONS.find(z => z.id === sectionOf(target));
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2>
    <p class="dlgwhere">${needs}.${away ? ` It is on the <b>${esc(away.title)}</b> screen.` : ""}</p>
    <div class="dlglist">${rows()}</div>
    <div class="acts"><button class="dbtn tonal" id="dDone">Done</button></div>`);
  const box = $("dlgBox");
  // A switch set here to the side k needs takes along what still locks it, in the same pop-up (Glass player controls
  // background went On under a hidden player controls background: it stayed locked, and k opened with nothing to show)
  const free = x => { if (!!state[x] !== needOn[x]) return; for (let n = 0; n < keys.length && !parentsOk(x); n++) {
    const b = blockerOf(x); if (!keys.includes(b) || PREF[b].type !== "boolean" || PREF[b].dialog || !!state[b] === needOn[b]) return;
    setPref(b, needOn[b]); if (sectionOf(b) !== section) (borrowed[section] = borrowed[section] || new Set()).add(b); } };
  const was = {}; keys.forEach(x => { was[x] = state[x]; });
  const after = (x, sure) => {
    if (sure !== true && confirmChange(x, was[x], () => after(x, true))) return; // asks first (the question takes the popup's place)
    if (sectionOf(x) !== section) (borrowed[section] = borrowed[section] || new Set()).add(x);
    const r = box.querySelector(".dlglist"), tgs = () => r ? [...r.querySelectorAll(".lt7")] : [], look = b => [b.dataset.at, b.dataset.tone].join(), old = tgs().map(look); if (r) r.innerHTML = rows();
    tgs().forEach((b, i) => { if (old[i] && old[i] !== look(b)) toggleGlide(b, old[i], look(b), v => { [b.dataset.at, b.dataset.tone] = v.split(","); }); });
    // The list behind takes the change once the popup has gone: redrawn under it, every card it unlocked (all of
    // YouTube's entries for Settings button) opened behind the popup's frosted glass, which had to blur the moving
    // list again on every frame (dropped frames, Glass design). Now the cards open in plain sight.
    if (!parentsOk(k) || keys.some(y => PREF[y].type === "boolean" && !!state[y] === needOn[y] && !parentsOk(y))) { commit(); return; }
    setTimeout(() => { // (the unlocked setting shows in the popup a moment first)
      closeDialog();
      setTimeout(() => { // (once the popup has shrunk away)
        const row0 = document.querySelector(`[data-row="${k}"]`); if (row0) scrollRowIntoView(k);
        ulkMust.add(k); commit(); // (the card asked for opens even while the scroll is still bringing it into view)
        const row = document.querySelector(`[data-row="${k}"]`); if (row) unlockFx(row); ulkMust.delete(k); select(k);
      }, DLG_CLOSE_MS + 20);
    }, 350);
  };
  box.onclick = e => {
    if (e.target.id === "dDone") return closeDialog();
    const sw = e.target.closest("[data-sw]"), one = e.target.closest("[data-one]"), opt = e.target.closest("button.opt[data-set]:not([data-txtbtn])");
    if (sw && keys.includes(sw.dataset.sw)) { const x = sw.dataset.sw; ensureMod(); was[x] = state[x]; setPref(x, !state[x]); free(x); after(x); }
    else if (one) { const x = one.dataset.one; ensureMod(); was[x] = state[x]; setPref(x, coerce(x, String(state[x]) === fits[x][0] ? first[x] : fits[x][0])); after(x); }
    else if (opt && keys.includes(opt.dataset.set)) { const x = opt.dataset.set; ensureMod(); was[x] = state[x]; optSnap(opt); setPref(x, coerce(x, opt.dataset.val)); after(x); optGlide(); }
  };
  box.onchange = e => { const t = e.target, x = t.dataset && t.dataset.set; if (!x || !keys.includes(x)) return; ensureMod(); was[x] = state[x]; setPref(x, t.type === "range" || t.type === "number" ? Number(t.value) : coerce(x, t.value)); after(x); };
}
// Reset sits next to search and asks whether to reset this preview's screen or every setting.
const changedKeys = keys => keys.filter(k => JSON.stringify(state[k]) !== JSON.stringify(defaults[k]));
const screenChanges = () => { const ks = new Set([...sectionKeys(), ...(borrowed[section] || [])]);
  for (const [k, r] of rowless()) if (ks.has(r.owner)) ks.add(k); // what its rows' dialogs save (the caption editor's size)
  return changedKeys([...ks]); };
const allChanges = () => changedKeys(Object.keys(defaults));
function doReset(keys, all, label) {
  if (!keys.length) return;
  const before = {}; keys.forEach(k => { before[k] = state[k]; });
  setPrefs(Object.fromEntries(keys.map(k => [k, defaults[k]])));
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
// (a window resized, or another device picked beside the preview: applyDevice)
let wasTab = null;
function tabletCheck() { if (!CAT) return; const t = previewIsTablet(), was = wasTab; wasTab = t; if (was !== null && t !== was) { buildMembers(); renderBar(); renderList(); renderInspector(); } }
window.addEventListener("resize", tabletCheck);
// the editor sits one bar lower than the top (see .app > .editor): keep --abh at the bar's real height
{ const bar = document.querySelector(".appbar"); if (bar && window.ResizeObserver) new ResizeObserver(() => $("app").style.setProperty("--abh", bar.offsetHeight + "px")).observe(bar); }
{
  let lastY = 0, acc = 0, barMoveUntil = 0;
  // Nov 24 (after Show on Mute button the top bar stayed hidden at the top of the list; only a small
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
  // pinned preview showed its blinking caret over the preview. Its caret is hidden while
  // the field is under the preview (or the top bar), and comes back when it scrolls out again.
  const caretCheck = () => {
    const f = document.activeElement;
    if (!f || !f.matches || !f.matches("#list input, #list textarea")) return;
    if (f.closest(".typing7")) { f.classList.remove("caretoff"); return; } // (its card is lifted over the preview while you type, keyboard.js)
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
    else if (acc < -24 && sc.__fromStage) want = false; // only from the preview: scrolling up in the list leaves it hidden
    if (want !== hid) { app.classList.toggle("barhidden", want); acc = 0; barMoveUntil = performance.now() + 320; }
  };
  $("scroller").__barHidden = () => $("app").classList.contains("barhidden");
  $("scroller").__barShow = () => { const app = $("app"); if (!app.classList.contains("barhidden") || window.vEditing) return; app.classList.remove("barhidden"); acc = 0; barMoveUntil = performance.now() + 320; };
  // a wheel or trackpad over the preview counts as the preview's, as a finger there does
  $("scroller").addEventListener("wheel", e => { $("scroller").__fromStage = !!(e.target.closest && e.target.closest("#stick")); }, { passive: true, capture: true });
  // On a touch screen the list moves under the finger (and its fling) through rubberBand, which tells the bar
  // each move it makes, in the moment it makes it. The bar hid and came back on one swipe (in
  // Miscellaneous): the scroll events it read also carried the page's own adjustments (a card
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
// A held question comes up as the finger lifts from another card (up, press.js): the click of that same tap lands on the
// question, and is no answer to it (detail: a key's or a script's click has no press), nor is the second tap of a quick two
let dlgPressed = false;
addEventListener("pointerdown", e => { const box = $("dlgBox"); dlgPressed = $("dlg").contains(e.target) && !(box.dataset.confirm && performance.now() - box._openT < 400); }, true);
$("dlg").addEventListener("click", e => { if (e.detail && !dlgPressed) { e.stopPropagation(); e.preventDefault(); } }, true);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  askFirst,
  barStays,
  borrowPopup,
  borrowed,
  confirmedKeys,
  designPopup,
  dialogBody,
  flushWarning,
  heldKeys,
  holdWarning,
  leavesHeld,
  placeSeg3,
  progScrollUntil,
  seg3,
  seg3Snap,
  setProgScrollUntil,
  storeBaseline,
  tabletCheck,
};
expose({
  allChanges: () => allChanges,
  askFirst: () => askFirst,
  barStays: () => barStays,
  borrowPopup: () => borrowPopup,
  borrowed: () => borrowed,
  changedKeys: () => changedKeys,
  confirmChange: () => confirmChange,
  confirmedKeys: () => confirmedKeys,
  designPopup: () => designPopup,
  designPreview: () => designPreview,
  dialogBody: () => dialogBody,
  dlgPressed: () => dlgPressed,
  doReset: () => doReset,
  flushWarning: () => flushWarning,
  heldKeys: () => heldKeys,
  holdWarning: () => holdWarning,
  leavesHeld: () => leavesHeld,
  placeSeg3: () => placeSeg3,
  progScrollUntil: () => progScrollUntil,
  screenChanges: () => screenChanges,
  seg3: () => seg3,
  seg3From: () => seg3From,
  seg3KeepWidth: () => seg3KeepWidth,
  seg3Ruler: () => seg3Ruler,
  seg3Snap: () => seg3Snap,
  setProgScrollUntil: () => setProgScrollUntil,
  showCancelled: () => showCancelled,
  storeBaseline: () => storeBaseline,
  tabletCheck: () => tabletCheck,
  valueWord: () => valueWord,
  warnHeld: () => warnHeld,
  wasTab: () => wasTab,
}, {
  dlgPressed: v => (dlgPressed = v),
  progScrollUntil: v => (progScrollUntil = v),
  seg3From: v => (seg3From = v),
  seg3Ruler: v => (seg3Ruler = v),
  warnHeld: v => (warnHeld = v),
  wasTab: v => (wasTab = v),
});
