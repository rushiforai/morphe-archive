"use strict";
// The keyboard and typing: where its top edge is, and what rides up to stay in view (a text box's card in the list, a pop-up's field).
import "./select.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { motion } from "./motion.js";
import { listAdd } from "./list-controls.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { DLG_CLOSE_MS, dlgFit, dlgGlide } from "./list-popups.js";
import { listMsg, vEdit, vEditClose } from "./press.js";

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
const kbGuess = (share = .4) => kbKnown || (matchMedia("(pointer: coarse)").matches ? Math.round(innerHeight * share) : 0);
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
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  TEXT_FIELD,
  afterTyping,
  dlgTyping,
  kbComing,
  kbEdge,
  kbGuess,
  kbPredict,
  kbUp,
  typeNow,
  typing,
  typingAddNow,
  typingRebind,
  typingTop,
};
expose({
  DLG_FIELDS: () => DLG_FIELDS,
  KB_KEY: () => KB_KEY,
  KB_MIN: () => KB_MIN,
  KB_WAIT: () => KB_WAIT,
  TEXT_FIELD: () => TEXT_FIELD,
  TYPE_FIELDS: () => TYPE_FIELDS,
  TYPE_FILL: () => TYPE_FILL,
  TYPE_GAP: () => TYPE_GAP,
  afterTyping: () => afterTyping,
  cssLayers: () => cssLayers,
  dlgTypeDrop: () => dlgTypeDrop,
  dlgTypeLift: () => dlgTypeLift,
  dlgTyping: () => dlgTyping,
  kbBase: () => kbBase,
  kbCheck: () => kbCheck,
  kbComing: () => kbComing,
  kbEdge: () => kbEdge,
  kbGone: () => kbGone,
  kbGuess: () => kbGuess,
  kbKnown: () => kbKnown,
  kbMoved: () => kbMoved,
  kbOver: () => kbOver,
  kbPage: () => kbPage,
  kbPredict: () => kbPredict,
  kbResized: () => kbResized,
  kbSoon: () => kbSoon,
  kbTold: () => kbTold,
  kbUp: () => kbUp,
  typeGoal: () => typeGoal,
  typeNow: () => typeNow,
  typedDown: () => typedDown,
  typedHeld: () => typedHeld,
  typing: () => typing,
  typingAddNow: () => typingAddNow,
  typingAfter: () => typingAfter,
  typingCard: () => typingCard,
  typingDrop: () => typingDrop,
  typingFill: () => typingFill,
  typingLift: () => typingLift,
  typingMark: () => typingMark,
  typingPlace: () => typingPlace,
  typingRebind: () => typingRebind,
  typingTop: () => typingTop,
}, {
  dlgTyping: v => (dlgTyping = v),
  kbBase: v => (kbBase = v),
  kbKnown: v => (kbKnown = v),
  kbOver: v => (kbOver = v),
  kbPage: v => (kbPage = v),
  kbSoon: v => (kbSoon = v),
  kbTold: v => (kbTold = v),
  kbUp: v => (kbUp = v),
  typedDown: v => (typedDown = v),
  typedHeld: v => (typedHeld = v),
  typing: v => (typing = v),
  typingAfter: v => (typingAfter = v),
});
