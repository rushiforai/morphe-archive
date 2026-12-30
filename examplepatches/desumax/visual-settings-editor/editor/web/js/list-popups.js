"use strict";
// The restart prompt, and popups that grow out of what was tapped.
import "./list-search.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, paint } from "./dom.js";
import { motion } from "./motion.js";
import { I, LS_STATE, PREF, esc, rowless, setPrefs, shownTitle, state } from "./core.js";
import { baseline, setBaseline } from "./scenes/sections.js";
import { renderBar } from "./list.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { commit } from "./list-search.js";
import { storeBaseline } from "./list-changes.js";
import { snack } from "./interactions.js";
import { TEXT_FIELD, dlgTyping, kbEdge, kbGuess, kbPredict, kbUp, typingTop } from "./keyboard.js";
import { glassSample } from "./layout.js";

// ------------------------------------------------------------------ restart handling
// (with the values that have no row of their own but need a restart too: the Settings menu filter's list)
// (what Theme colors picks: none of it has a row on the phone, PREF names only the older ones)
const RESTART_EXTRA = ["morphe_settings_menu_filter_strings", "morphe_use_android_caption_style", ...["dark", "light"].flatMap(t => ["", "_custom", "_foreground", "_accent"].map(p => "morphe_theme_color_" + t + p))];
const pendingRestart = () => [...Object.keys(PREF).filter(k => PREF[k].rebootApp), ...RESTART_EXTRA.filter(k => !PREF[k] && k in state)].filter(k => JSON.stringify(state[k]) !== JSON.stringify(baseline[k]));
// iOS-like cards (every design): a popup grows out of the row, button or preview part that
// was just tapped and shrinks back into it when it closes. It starts clipped to that part's size and
// place and opens on the shared spring (--spring), so its text never squashes. Without a tap just before
// it (the Back key, a timer, a popup opened from another popup) it springs up in place (CSS). Closing
// finds the row again by its key when the list was redrawn meanwhile (a choice was made).
let cardTap = null, cardOrigin = null, cardAnim = null;
function setCardTap(v) { return (cardTap = v); } // set from another file
// Nov 24 round 3 ("too slow, increase animation by 50%"): 520 and 300 ms played 1.5x as fast
const DLG_OPEN_MS = 350, DLG_CLOSE_MS = 200, DLG_CLOSE_EASE = "cubic-bezier(.35, 0, .65, 1)"; // (list.css .closing: the dark layer goes with it)
document.addEventListener("pointerdown", e => {
  const el = e.target.closest && e.target.closest("#app .row, #app button, #app .c, #app .pick");
  // the button or pill itself when one was tapped (it grew from the whole row, not the button),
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
// Nov 24 round 2 ("not very smooth or refined"): transform and opacity only, so the phone's compositor
// draws every frame (a moving clip was repainted each frame); the popup is scaled evenly, never squashed,
// from about the size of the part, centred on it.
function cardFrames(box, r) {
  const b = box.getBoundingClientRect(), k = b.width / box.offsetWidth || 1, w = box.offsetWidth || 1, h = box.offsetHeight || 1;
  // a long, flat part (a dropdown pill across the card) starts the popup no taller than about three times the
  // part: sized by its width, the popup began at 60% of its height around the pill and seemed to rise from the
  // bottom of the screen (Post translation language)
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
  dlgLeft(); dlgGlideStop();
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
  paint(box, html); box.scrollTop = 0; dlg.classList.add("open"); box._openT = performance.now(); dlgRow(); dlg._kbp = o.low && o.typing ? kbPredict() : 0; dlgFit(); glassSample();
  if (r) { const [from, to] = cardFrames(box, r); cardPlay([{ ...from, opacity: 0 }, { offset: .25, opacity: 1 }, { ...to, opacity: 1 }], { duration: DLG_OPEN_MS, easing: cssVar("--spring") || "ease-out" }); }
  // (a field that took the keyboard keeps it: typeNow; a list opens on its picked choice, not back at its top)
  if (!was) dlgOpener = document.activeElement;
  clearTimeout(dlgFocusT);
  dlgFocusT = setTimeout(() => { if (!box.contains(document.activeElement)) (box.querySelector('.chopt[aria-selected="true"]') || box.querySelector("button"))?.focus({ preventScroll: true }); }, 50);
}
// The keyboard stays in the dialog while one is open (Tab went on to the page behind it), and goes back to what opened
// it when it closes (not to a text box: that would bring the phone's keyboard up).
let dlgOpener = null, dlgFocusT = 0;
document.addEventListener("keydown", e => {
  const box = $("dlgBox"); if (e.key !== "Tab" || !$("dlg").classList.contains("open")) return;
  const f = [...box.querySelectorAll("button, input, textarea, select, a[href], [tabindex]")].filter(x => !x.disabled && x.tabIndex >= 0 && x.offsetParent); if (!f.length) { e.preventDefault(); return; }
  const at = f.indexOf(document.activeElement), to = at < 0 ? (e.shiftKey ? f.length - 1 : 0) : e.shiftKey ? (at ? -1 : f.length - 1) : at === f.length - 1 ? 0 : -1;
  if (to >= 0) { e.preventDefault(); f[to].focus(); }
}, true);
function dlgFocusBack() {
  clearTimeout(dlgFocusT);
  const o = dlgOpener, a = document.activeElement; dlgOpener = null;
  if (a !== document.body && !$("dlgBox").contains(a)) return; // the dialog's own button moved it on
  if (o && o.isConnected && o !== document.body && !o.matches("input, textarea")) o.focus({ preventScroll: true }); else if (a !== document.body) a.blur();
}
// Where an open dialog rests and how tall its parts are, from the room the page has now. Everything is measured from the
// keyboard's edge, never from the page's height (--vh, the padding): the phone ends the page at that edge only when the
// keyboard has finished rising, and nothing may change at that moment (Max, Dec 28: "it bugs out/flickers at the end of the
// animation").
// A dialog being typed in ends on the keyboard's edge (.typeup), under the top bar while no keyboard came (.typetop), and
// its longest part gives up height until its buttons fit, as in any dialog too tall for the page (a small phone, a phone on
// its side); still too tall at that part's least height, its buttons go side by side (.dlgrow), and then it scrolls under them (.dlgover).
// A low dialog with too little room under the preview (a tall
// preview, a short screen): its colour square gives up height first (list.css), then it rises over the preview's lower part
// until all of it fits, instead of opening with its buttons cut off ("make the boxes/pop up adjust correctly based on
// space"). It also ends on the keyboard's top edge while the keyboard is up (the colour's hex box; a browser's keyboard
// covers the page instead of shrinking it) and goes back down when it goes.
const dlgPart = () => $("dlgBox").querySelector(".cpk, .chlist, .ordlist, .dbody, .capscroll, .dlglist, textarea, :scope > ul");
const partTall = p => (p.matches(".cpk") ? p.firstElementChild : p).offsetHeight;
// Side by side from the start where the keyboard of its text box will need it, and until it closes: they jumped from one
// under the other to side by side as the keyboard came, and back as it went (a keyboard never seen yet counts as a tall one)
function dlgRow() {
  const dlg = $("dlg"), box = $("dlgBox"), part = dlgPart(), kb = kbUp ? 0 : kbGuess(.55); dlg.classList.remove("dlgrow");
  if (!kb && !kbUp || !box.querySelector(TEXT_FIELD)) return;
  const least = box.scrollHeight - (part ? partTall(part) - Math.min(PART_MIN, part.scrollHeight) : 0);
  dlg.classList.toggle("dlgrow", least > kbEdge() - kb - (dlg.classList.contains("low") ? 20 : typingTop() + 8));
}
function dlgFit() {
  const part = dlgPart(), seen = [$("dlgBox"), part].map(e => e?.scrollTop);
  $("dlg").style.setProperty("--dlg-kb", "0px"); // (the last keyboard's room held the scrim taller than a page just ended at that keyboard)
  const dlg = $("dlg"), box = $("dlgBox"), low = dlg.classList.contains("low"), D = dlg.getBoundingClientRect(), k = D.height / (dlg.offsetHeight || 1) || 1, H = D.height / k;
  const typed = !low && !!dlgTyping && box.contains(dlgTyping), soon = dlg._kbp || 0, up = typed && (kbUp || !!soon), top = typed && !up && !!box._typeWaited;
  const kb = Math.max(0, Math.round((D.bottom - kbEdge()) / k), Math.round(soon / k));
  dlg.style.setProperty("--vh", (soon ? innerHeight - soon : kbUp ? kbEdge() : innerHeight) / 100 + "px");
  dlg.classList.toggle("typeup", up); dlg.classList.toggle("typetop", top);
  dlg.style.setProperty("--dlg-kb", (low || up ? kb : 0) + "px");
  const over = () => box.scrollHeight - box.clientHeight; dlg.classList.remove("dlgover");
  const lay = low ? () => {
    const at = dlg._lowTop || 0;
    dlg.style.setProperty("--dlg-top", at + "px"); dlg.style.setProperty("--dlg-dim", at + "px");
    // the room the dialog has under the preview, from the scrim's height (its padding: 8 above, 12 + the keyboard below), and
    // the height its contents need (scrollHeight counts them whole even while the box is squeezed). The colour square gives
    // up height first, down to SQ_MIN; then the dialog rises over the preview just as far as it must; risen all the way and
    // still too tall (a phone keyboard over half the screen: Comment font color's OK, Cancel and Default were cut off at the
    // keyboard's edge, and a text dialog under its picture, Button label, was squeezed to a sliver), the square goes on down
    // to SQ_LAST. (The rise was worked out from how far the squeezed box overflowed, which undercounts once it is squeezed
    // past its own padding; and in CSS the square kept its full 150 px.) A list to pick from or put in order gives way the
    // same, and so does a text field: LIST_MIN of it first, PART_MIN at the least (it gave up all of its height: the
    // buttons order had no rows, Button label's text was cut).
    const pk = part?.matches(".cpk") && part, li = part?.matches(".chlist, .ordlist, textarea") && part, short = t => box.scrollHeight - (H - kb - 20 - t);
    const shrink = (least, t) => { if (!pk || short(t) <= 0) return; const sq = partTall(pk); pk.style.gridTemplateRows = Math.max(least, Math.min(sq, sq - short(t))) + "px"; };
    if (pk) pk.style.gridTemplateRows = "";
    if (li) li.style.minHeight = Math.min(LIST_MIN, li.scrollHeight) + "px";
    shrink(SQ_MIN, at);
    const t = short(at) > 0 ? Math.max(0, Math.floor(at - short(at))) : at;
    dlg.style.setProperty("--dlg-top", t + "px");
    shrink(SQ_LAST, t);
    if (li && short(t) > 0) li.style.minHeight = Math.max(Math.min(PART_MIN, li.scrollHeight), parseFloat(li.style.minHeight) - short(t)) + "px";
  } : () => {
    dlg.style.setProperty("--dlg-top", typed ? Math.round((typingTop() - D.top) / k) + "px" : "");
    if (part) {
      part.style.maxHeight = part.style.minHeight = "";
      const more = over();
      if (more > 0) { const tall = partTall(part), least = Math.min(PART_MIN, tall); part.style.minHeight = least + "px"; part.style.maxHeight = Math.max(least, tall - more) + "px"; }
    }
  };
  lay(); if (over() > 1 && !dlg.classList.contains("dlgrow")) { dlg.classList.add("dlgrow"); lay(); }
  dlg.classList.toggle("dlgover", over() > 1); dlgScrolled(seen);
  const acts = box.querySelector(":scope > .acts"); // (the browser brings a focused field into view above them, where dlgFieldSeen has it)
  box.style.scrollPaddingBottom = over() > 1 && acts ? acts.offsetHeight + parseFloat(getComputedStyle(box).paddingBottom) + 4 + "px" : "";
  // where its lower edge rests in the scrim, to the part of a pixel (offsetTop is rounded: the end of a glide would shift it)
  const cs = getComputedStyle(dlg), a = parseFloat(cs.paddingTop), b = parseFloat(cs.paddingBottom), h = parseFloat(getComputedStyle(box).height);
  box._at = { bottom: top ? a + h : low || up ? H - b : (H + a - b + h) / 2, h, s: part ? partTall(part) : 0, H };
}
// (measured at their full height, the dialog and its long part lose their place: a field scrolled into view jumped out of it)
const dlgScrolled = ([a, b]) => { const box = $("dlgBox"), part = dlgPart(); if (a) box.scrollTop = a; if (b && part) part.scrollTop = b; };
// dlgFit when the keyboard comes, goes or changes its height: the dialog glides from where it is seen to its new place, its
// height and its longest part with it (Max, Dec 27: "if I press to type the code manually instead of nicely animating with
// the keyboard, it just snaps on top of it"). While it glides it hangs from its lower edge (.kbglide). A second step of the
// same keyboard (the page then ends at its edge) leaves the place as it is, and a glide under way goes on from where it is.
function dlgGlide(opening) {
  const dlg = $("dlg"), box = $("dlgBox"), at = box._at;
  if (!dlg.classList.contains("open")) { if (dlg.classList.contains("kbglide")) dlgHold(); return; }
  if (!at || GLIDE_REDUCED.matches) { dlgGlideStop(); dlgFit(); dlgFieldSeen(); return; }
  const was = box._glide, t = was && was[0].currentTime, { y, h, s } = glideSeen(), over = dlg.classList.contains("dlgover");
  const part = dlgPart(), acts = box.querySelector(":scope > .acts"), seen = [box, part].map(e => e?.scrollTop);
  dlgGlideStop(); dlgFit();
  const to = box._at, dy = at.bottom + y - to.bottom, still = dlg.classList.contains("dlgover"), bare = { backgroundColor: "transparent", boxShadow: "0 0 0 100vmax transparent" };
  if (Math.abs(dy) < 1 && Math.abs(h - to.h) < 1) return;
  const same = was && Math.abs(at.bottom - to.bottom) < 1 && Math.abs(at.h - to.h) < 1, tall = px => part.matches(".cpk") ? { gridTemplateRows: px + "px" } : { maxHeight: px + "px", minHeight: px + "px" };
  // (its buttons stay in view all the way, and what hides the text under them comes and goes with the glide)
  if (over) dlg.classList.add("dlgover");
  const o = same ? was.o : opening ? { duration: 460, easing: cssVar("--spring") || "ease-out" } : { duration: KB_GLIDE, easing: "cubic-bezier(.2, 0, 0, 1)" };
  const f = same ? was.f : [[box, [{ translate: `0 ${dy.toFixed(1)}px`, height: h + "px" }, { translate: "0 0", height: to.h + "px" }]],
    ...(s && Math.abs(s - to.s) >= 1 ? [[part, [tall(s), tall(to.s)]]] : []), ...(acts && over !== still ? [[acts, over ? [{}, bare] : [bare, {}]]] : [])];
  dlg.style.setProperty("--dlg-end", to.H - to.bottom + "px"); dlg.classList.add("kbglide");
  const run = box._glide = f.map(([e, frames]) => e.animate(frames, o)); Object.assign(run, { f, o });
  if (same) run.forEach(a => (a.currentTime = t));
  dlgScrolled(seen);
  run[0].onfinish = () => { if (box._glide === run) { dlgGlideStop(); dlg.classList.toggle("dlgover", still); dlgFieldSeen(); } };
  (function step() { if (box._glide !== run) return; dlgFieldSeen(); requestAnimationFrame(step); })();
}
// a field at the end of a long text that scrolls (.dbody) stays in view while that text gives up height, and so does the
// list a search field narrows down (it was all under the buttons while its search was typed)
function dlgFieldSeen() {
  const part = dlgPart(), f = dlgTyping, over = $("dlg").classList.contains("dlgover"); if (!f || part === f) return;
  const see = (el, edge, e = f) => { const under = e.getBoundingClientRect().bottom + 4 - edge.getBoundingClientRect()[el === edge ? "bottom" : "top"]; if (under > 0) el.scrollTop += under; };
  if (part?.contains(f)) see(part, part);
  if (over) see($("dlgBox"), $("dlgBox").querySelector(":scope > .acts") || $("dlgBox"), part?.matches(".chlist") ? part : f);
}
// what is seen now: how far off its place the dialog is, its height and its longest part's
function glideSeen() {
  const box = $("dlgBox"), at = box._at, part = dlgPart(); if (!box._glide) return { y: 0, h: at.h, s: at.s };
  const cs = getComputedStyle(box); return { y: parseFloat(String(cs.translate).split(/\s+/)[1]) || 0, h: parseFloat(cs.height), s: part ? partTall(part) : 0 };
}
function dlgGlideStop() { const dlg = $("dlg"), box = $("dlgBox"); (box._glide || []).forEach(a => a.cancel()); box._glide = null; box.style.height = ""; dlg.classList.remove("kbglide"); }
// A dialog that closes with the keyboard still up shrinks back from where it is seen: the page getting its height back under
// it (the keyboard goes at the same time) would take it down with it.
function dlgHold() {
  const dlg = $("dlg"), box = $("dlgBox"), at = box._at, { y, h, s } = glideSeen(), part = dlgPart(), H = dlg.offsetHeight;
  dlgGlideStop(); box.style.height = h + "px"; if (part && !part.matches(".cpk")) part.style.maxHeight = s + "px";
  Object.assign(at, { bottom: at.bottom + y, h, s, H }); dlg.style.setProperty("--dlg-end", H - at.bottom + "px"); dlg.classList.add("kbglide");
}
const KB_GLIDE = 300, PART_MIN = 72; // ms, about as long as Android's keyboard rises, and without the spring's bounce past it; px a list or text keeps at the least
const SQ_MIN = 96, SQ_LAST = 32, LIST_MIN = 192; // px the colour square keeps before the dialog rises, and at the least; px a list keeps before it rises (four rows)
function closeDialog() {
  const dlg = $("dlg"), box = $("dlgBox");
  if (!dlg.classList.contains("open")) return;
  dlgLeft(); if (kbUp || box._glide) dlgHold();
  cardStop(); // measured at its open place, not mid-spring
  const r = !GLIDE_REDUCED.matches && cardRect(cardOrigin), f = r && cardFrames(box, r);
  cardOrigin = null;
  dlg.classList.remove("open"); dlgFocusBack();
  if (!f) return;
  dlg.classList.add("closing"); // stays visible while it shrinks back (taps already go through)
  // an even pace over all of its 200 ms: the steep curve before did nearly all of it in four frames in the middle and spent
  // the last third unseen, so the pop-up looked cut off (Max, Dec 28: "doesn't have a smooth exit animation")
  cardPlay([{ ...f[1], opacity: 1 }, { ...f[0], opacity: 0 }], { duration: DLG_CLOSE_MS, easing: DLG_CLOSE_EASE }, () => dlg.classList.remove("closing"));
}
// The same grow-from-the-button motion for every other popup (the Reset dialog's popup is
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
// Changes that only apply after YouTube restarts. Values are saved as soon as they are
// changed; leaving asks what to do with these: restart now, keep them for later, or reset them to the
// values YouTube runs with. Opening the editor again with some still waiting asks the same in reverse.
// leaveHost holds what each answer does: the web demo's versions here, the in-app editor's in app-post.js.
// (what a pop-up of Morphe's saves has no row of its own: it is listed as the row that opens the pop-up, once: "Theme colors")
const pendingRows = keys => [...new Set(keys.map(k => PREF[k] ? k : rowless().get(k)?.owner || k))];
const pendingList = keys => `<ul>${keys.map(k => `<li>${esc(shownTitle(k))}</li>`).join("")}</ul>`;
const nSettings = n => `${n} setting${n > 1 ? "s" : ""}`;
const leaveHost = {
  restart() { $("restarting").classList.add("on"); setTimeout(() => { setBaseline({ ...state }); storeBaseline(); savedPending(null); renderBar(); $("restarting").classList.remove("on"); snack("YouTube restarted. All changes are applied."); }, 1400); },
  saveForLater() { savedPending(pendingRestart()); webLeave("Saved. They apply the next time YouTube restarts"); },
  reset(leaving) { setPrefs(Object.fromEntries(pendingRestart().map(k => [k, baseline[k]]))); savedPending(null); commit(); if (leaving) webLeave("Changes reset"); else snack("Changes reset"); },
};
function webLeave(msg) {
  const app = $("app"); app.classList.remove("exitflash"); void app.offsetWidth; app.classList.add("exitflash");
  setTimeout(() => snack(`${msg} (demo: the editor reopens)`), 350);
}
function savedPending(keys) { try { if (keys && keys.length) localStorage.setItem(LS_STATE + "-pending", JSON.stringify(keys)); else localStorage.removeItem(LS_STATE + "-pending"); } catch { /* storage unavailable */ } }
function resetConfirm(n, leaving, back) {
  openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Reset these changes?</h2>
    <p>${nSettings(n)} go${n > 1 ? "" : "es"} back to the value${n > 1 ? "s" : ""} YouTube is running with now.</p>
    <div class="acts"><button class="dbtn primary neg" id="dReset">Reset</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  $("dReset").onclick = () => { closeDialog(); leaveHost.reset(leaving); };
  $("dBack").onclick = back;
}
// leaving the editor
function restartDialog() {
  const keys = pendingRows(pendingRestart());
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
  const now = pendingRestart(), keys = pendingRows(now.length ? now : saved.filter(k => PREF[k] || rowless().has(k))); if (!keys.length) return;
  openDialog(`<div class="di">${I("restart")}</div><h2 id="dlgTitle">Changes not applied yet</h2>
    <p>You saved ${nSettings(keys.length)} last time. YouTube hasn't restarted since, so ${keys.length > 1 ? "they aren't" : "it isn't"} applied yet.</p>
    ${pendingList(keys)}
    <div class="acts"><button class="dbtn primary" id="dRestart">Apply and restart</button><button class="dbtn tonal" id="dGo">Continue changes</button><button class="dbtn text neg" id="dReset">Reset changes</button></div>`);
  $("dRestart").onclick = () => { closeDialog(); leaveHost.restart(); };
  $("dGo").onclick = closeDialog;
  $("dReset").onclick = () => resetConfirm(keys.length, false, () => pendingDialog(saved));
}
// The menu's three-way toggles: one thumb slides to the picked option. The picker
// is drawn again on every change, so the thumb starts from where the old one was (seg3From) and glides.
// Picking a Settings list design opens a sample of it in a popup (the sample under the
// toggle showed all the time; it now shows when the design is picked, says what it is, and closes with
// OK). A real card of the list drawn in the picked design: two settings, so a switch and a choice both
// show; it is drawn by rowHTML itself, so it always matches the list. It doesn't react to taps.
const DESIGN_SAMPLE = ["morphe_hide_cast_button", "morphe_hide_autoplay_button"];
// Two designs: the press-and-hold "Morphe" design (Shown / Hidden chips) is gone, and the switch
// design took its name, since Morphe's own settings are plain switches. Its id stays "toggles", so saved
// choices keep working; a saved "classic" opens as it (boot.js).
const LIST_DESIGNS = [["toggles", "Morphe"], ["clean", "Clean"]];
const SEG3_KEEP = ["Morphe", "Switches", "Clean"]; // the three choices Settings design had: its length stays theirs (placeSeg3)
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  DESIGN_SAMPLE,
  DLG_CLOSE_MS,
  DLG_OPEN_MS,
  LIST_DESIGNS,
  SEG3_KEEP,
  cardTap,
  closeDialog,
  cssVar,
  dlgFit,
  dlgGlide,
  dlgOnClose,
  leaveHost,
  openDialog,
  pendingDialog,
  pendingRestart,
  popFrom,
  restartDialog,
  setCardTap,
  setDlgOnClose,
  webLeave,
};
expose({
  DESIGN_SAMPLE: () => DESIGN_SAMPLE,
  DLG_CLOSE_EASE: () => DLG_CLOSE_EASE,
  DLG_CLOSE_MS: () => DLG_CLOSE_MS,
  DLG_OPEN_MS: () => DLG_OPEN_MS,
  KB_GLIDE: () => KB_GLIDE,
  LIST_DESIGNS: () => LIST_DESIGNS,
  LIST_MIN: () => LIST_MIN,
  PART_MIN: () => PART_MIN,
  RESTART_EXTRA: () => RESTART_EXTRA,
  SEG3_KEEP: () => SEG3_KEEP,
  SQ_LAST: () => SQ_LAST,
  SQ_MIN: () => SQ_MIN,
  cardAnim: () => cardAnim,
  cardFrames: () => cardFrames,
  cardOrigin: () => cardOrigin,
  cardPlay: () => cardPlay,
  cardRect: () => cardRect,
  cardStop: () => cardStop,
  cardTap: () => cardTap,
  closeDialog: () => closeDialog,
  cssVar: () => cssVar,
  dlgFieldSeen: () => dlgFieldSeen,
  dlgFit: () => dlgFit,
  dlgFocusBack: () => dlgFocusBack,
  dlgFocusT: () => dlgFocusT,
  dlgGlide: () => dlgGlide,
  dlgGlideStop: () => dlgGlideStop,
  dlgHold: () => dlgHold,
  dlgLeft: () => dlgLeft,
  dlgOnClose: () => dlgOnClose,
  dlgOpener: () => dlgOpener,
  dlgPart: () => dlgPart,
  dlgRow: () => dlgRow,
  dlgScrolled: () => dlgScrolled,
  glideSeen: () => glideSeen,
  leaveHost: () => leaveHost,
  nSettings: () => nSettings,
  openDialog: () => openDialog,
  partTall: () => partTall,
  pendingDialog: () => pendingDialog,
  pendingList: () => pendingList,
  pendingRestart: () => pendingRestart,
  pendingRows: () => pendingRows,
  popFrom: () => popFrom,
  resetConfirm: () => resetConfirm,
  restartDialog: () => restartDialog,
  savedPending: () => savedPending,
  setCardTap: () => setCardTap,
  setDlgOnClose: () => setDlgOnClose,
  webLeave: () => webLeave,
}, {
  cardAnim: v => (cardAnim = v),
  cardOrigin: v => (cardOrigin = v),
  cardTap: v => (cardTap = v),
  dlgFocusT: v => (dlgFocusT = v),
  dlgOnClose: v => (dlgOnClose = v),
  dlgOpener: v => (dlgOpener = v),
});
