"use strict";
// Selecting a setting (focus path), ghosts, toggling and navigating to a setting.
import "./interactions.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ext, expose } from "./env.js";
import { $, stageSel } from "./dom.js";
import { esc, SECTIONS, grouped, lastTab, groupOf, A, PLAYER_BUTTONS, selected, section, mode, PREF, CAT, setSelected,
  setModeValue, setSection, changedPrefs, state, setPref, ghosts, NEEDS, lentTo, defaults, isHideKey, shown, parentsOk,
  title, shownTitle, ROW_TOGGLES, clock, tapFeel } from "./core.js";
import { SCENES, SCENE_SEL, SCENE_ABSENT } from "./scenes/shared.js";
import { CUSTOM_KEYS } from "./scenes/player.js";
import { trayOpen, fading, returnTo, setReturnTo, setTrayOpen } from "./scenes/sections.js";
import { SCN } from "./stories/kit.js";
import { inVersion, OFF_LIST, offListPick, entriesFor } from "./stories/version.js";
import { playScenario, stopScenario } from "./stories/section-order.js";
import { stopDemo, label } from "./demos/engine.js";
import { DEMOS, startDemo } from "./demos/gestures.js";
import { buildMembers, DIRECT_PARENT, PARENT_OF, kidVisible, underMain, sectionKeys,
  sectionOf } from "./stories/members.js";
import { growRelease, growPause, drawTab, setPickLeaving } from "./list.js";
import { markTab, stageHold, setStageHold, renderCount, setStageStale, renderStage } from "./list-menu.js";
import { hugWidth } from "./list-words.js";
import { sameVal, inlineSwOf } from "./list-controls.js";
import { needText, dependsOn } from "./list-needs.js";
import { lastOpen, peekKid, peekPar, setPeekKid, setPeekPar, collapsed, foldsBack, relockRedraw, renderList,
  duoGoing } from "./list-render.js";
import { GLIDE_REDUCED, modeButtons, unfoldFor, unlockFx } from "./list-glide.js";
import { searching, renderInspector, renderAll, commit } from "./list-search.js";
import { holdWarning, flushWarning, warnCard, heldWarnKey, progScrollUntil,
  setProgScrollUntil } from "./list-changes.js";
import { snack, unsupported, previewToast, previewToastOff, proxyEls, highlight, setSkipReveal, lastFlash,
  parentFlashFor, setQuietFlashUntil, setParentFlashFor, flashStage, flashRow, flashTarget, flashParents, revealInStage,
  fitRing, wakeRings, guideLock, scrollRowIntoView } from "./interactions.js";
import { setMode } from "./press.js";

// ------------------------------------------------------------------ focus: select, scroll, flash
// The one path from "this setting is selected" to "you can see it". Every way of getting to a
// setting (a tap in the preview, a tap on its card, search, "Take me there") comes through here,
// and every step runs on the clock's "focus" track, so selecting something else cancels whatever
// is still queued for the previous setting:
//   1. open:    a sub-option whose parent is folded (or that is still locked) is shown first
//   2. reveal:  its preview element scrolls into view inside its feed or strip, then flashes
//   3. card:    its card scrolls to the middle of the list (after a tap in the preview, or on arrival)
//   4. parents: the settings that block it flash together with it
const fT = (fn, ms) => clock.after("focus", ms, fn);
// step 1: unfold the parent of a sub-option, or show a locked one for a moment; true when it had to
function openFor(k) {
  const par = underMain(k) ? null : PARENT_OF[k], hidden = !!par && !kidVisible(k);
  if (underMain(k) && !kidVisible(k)) setPeekKid(k); // (on the list already, greyed: only remembered, for the way back to it, afterChange)
  if (!par || !(hidden || collapsed.has(par))) return false;
  collapsed.delete(par);
  if (hidden) { setPeekKid(k); renderList(); }
  else { lastOpen.add(par); document.querySelector(`[data-kids-of="${par}"]`)?.classList.add("open"); document.querySelector(`[data-kidtoggle="${par}"]`)?.setAttribute("aria-expanded", "true"); }
  return true;
}
// selQuiet: the setting is already selected and only its value moved (a wheel coming to rest, the next
// press on the same wheel, a typed value): no green flash (the part flashed at the end of
// every turn of a wheel; it flashes on the first press and when the card is pressed, not after each change)
let selQuiet = false;
function selectQuiet(k, from) { selQuiet = true; try { select(k, from); } finally { selQuiet = false; } }
function focusSetting(k, { from, arrive = false } = {}) {
  const par = underMain(k) ? null : PARENT_OF[k], hidden = !!par && !kidVisible(k);
  const bring = from === "stage" || arrive, opened = bring && openFor(k);
  if (bring) unfoldFor(k);
  const blocked = hidden || !parentsOk(k);
  if (arrive) setQuietFlashUntil(Date.now() + 700); // one synced flash on arrival instead of a first one mid-scroll
  highlight(k, !selQuiet, from !== "stage" && !selQuiet);
  if (selQuiet) return;
  if (bring) fT(() => scrollRowIntoView(k, true), opened ? 300 : 0);
  // arriving: the card, its element and its blockers flash together once everything is in place
  if (arrive) fT(() => blocked ? flashParents(k) : flashTarget(k), par ? 520 : 380);
  else if (from === "stage" && hidden) fT(() => flashParents(k), 700);
  else if (blocked) pointToParents(k);
}
let drawnSel = null; // the preview was just drawn with this setting selected (afterChange)
function select(k, from, arrive = false) {
  const prevSel = selected;
  if (warnCard() && k !== warnCard() && k !== heldWarnKey()) flushWarning(); // another card: the left card's question (holdWarning)
  if (!unsupported(k)) previewToastOff(); // its picture is drawn: an earlier toast goes
  else if (from && !selQuiet) previewToast(); // pressing a setting the preview isn't drawn for yet
  setSelected(k);
  clock.start("focus");
  const dropGhost = prevSel && prevSel !== k && ghosts.has(prevSel) ? prevSel : null, renders = renderCount;
  // A comparison that opens at once covers the preview: the preview is not redrawn under it for the
  // new selection (a sub-option of a player button drew that button in place, a sub-screen switched).
  // That redraw showed through the comparison as it faded in, a jump just as the card was tapped
  // ("Show only in fullscreen": "an awkward hitch or pre-animation"), and cost a frame. The
  // preview catches up when the comparison closes (stopScenario).
  const covered = !!(SCN[k] && from);
  const redraw = how => { if (covered && how !== "now") setStageStale(true); else renderStage(); };
  // the tray of 13 buttons only opens from its own pill; selecting a hidden one previews it in place
  if (section === "player" && mode === "mod" && trayOpen && from !== "stage") setTrayOpen(false);
  // a scene that draws from the selection is drawn again when it changes its picture (SCENE_SEL, next to each scene)
  const how = SCENE_SEL[section] && SCENE_SEL[section](k, prevSel); if (how && !(drawnSel === k && !covered)) redraw(how);
  // a hidden setting stays revealed while it is selected; it collapses once you move to another one
  // (unless the new selection needs it, such as the hidden seekbar for Tap to seek)
  if (dropGhost && lentTo(k, dropGhost)) { ghosts.delete(dropGhost); stageEls(dropGhost).forEach(e => e.classList.remove("sel", "selx")); wakeRings(); }
  else if (dropGhost) { if (renders === renderCount) unghost(dropGhost); else { clearGhost(dropGhost); renderStage(); } }
  lend(prevSel, k);
  focusSetting(k, { from, arrive });
  renderInspector();
  if (from === "list" && mode === "mod" && A[k] && (A[k].kind === "vis" || A[k].kind === "overlay") && !shown(k) && document.querySelector(`#stage [data-k="${k}"]`)) ghost(k);
  // any move to another setting ends a running animation (also a change made through a value pill,
  // which selects without a "from"); stopped before a demo starts, as stopping may close the preview area
  if (!(SCN[k] && from) && k !== prevSel) stopScenario();
  if (DEMOS[k]) startDemo(k); else stopDemo();
  if (SCN[k] && from) playScenario(k);
  // Swap Create button with Notifications button: pressing its card draws the arrow between the two buttons that trade
  // places, as turning it on or off does (Dec 11, Max: "should also appear on settings card press")
  if (from && k === "morphe_swap_create_with_notifications_button") requestAnimationFrame(() => window.swapArrows && window.swapArrows());
  const a = A[k];
  const notApplicable = a && (a.kind === "vis" || a.kind === "overlay") && a.section === section && !CUSTOM_KEYS.has(k) && !document.querySelector(stageSel(k));
  if (notApplicable && SCENES[section]) {
    const why = (SCENE_ABSENT[section] && SCENE_ABSENT[section](k)) || "Not shown in the current layout.";
    label(why, true, 2600, true);
  }
}
function pointToParents(k) {
  // wait for the element's own flash (it may first scroll into view), then flash everything together
  const onStage = document.querySelector(stageSel(k));
  if (!onStage || underMain(k) || selected !== k || (lastFlash.k === k && Date.now() - lastFlash.t < 200)) return flashParents(k);
  setParentFlashFor(k);
  fT(() => { if (parentFlashFor === k) flashParents(k); }, 1500);
}
// elements a setting needs (NEEDS) show as ghosts while it is selected, and go again when it isn't
function lend(prev, k) {
  const was = (NEEDS[prev] || []).filter(x => !ghosts.has(x) && !fading.has(x)), now = (NEEDS[k] || []).filter(x => lentTo(k, x));
  was.filter(x => !now.includes(x)).forEach(x => stageEls(x).forEach(e => e.classList.remove("ghost")));
  now.forEach(x => stageEls(x).forEach(e => { if (!e.classList.contains("ghost")) { e.classList.add("ghost"); hugWidth(e); fitRing(e); } }));
}
const ghostTimers = new Map();
const stageEls = k => document.querySelectorAll(`#stage [data-k="${k}"]`);
function clearGhost(k) { (ghostTimers.get(k) || []).forEach(clearTimeout); ghostTimers.delete(k); ghosts.delete(k); fading.delete(k); stageEls(k).forEach(e => { e.classList.remove("leaving", "ghost-out"); e.getAnimations().forEach(a => a.cancel()); }); }
function ghost(k, grow = true) {
  // a part still folding away (you came back quickly) unfolds again from where it is, not from nothing
  // or at full size at once (quick switching made the previews clip each other)
  const already = ghosts.has(k);
  stageEls(k).forEach(sizeSnap);
  clearGhost(k);
  ghosts.add(k);
  stageEls(k).forEach(e => { e.getAnimations().forEach(a => a.cancel()); e.classList.remove("ghost-out", "leaving"); e.classList.add("ghost"); hugWidth(e); fitRing(e); if (grow && !already && !e.classList.contains("intray")) sizeAnim(e, true); });
}
function unghost(k) {
  (ghostTimers.get(k) || []).forEach(clearTimeout);
  ghosts.delete(k); fading.add(k);
  stageEls(k).forEach(e => { e.classList.remove("sel", "selx", "flash"); if (e.classList.contains("intray")) e.classList.add("ghost-out"); else { e.classList.add("leaving"); sizeAnim(e, false, 420); } }); wakeRings();
  const t2 = setTimeout(() => { fading.delete(k); ghostTimers.delete(k); stageEls(k).forEach(e => { e.classList.remove("ghost", "ghost-out", "leaving", "sizing", "sizew", "sizei"); e.getAnimations().forEach(a => a.cancel()); }); }, 440);
  ghostTimers.set(k, [t2]);
}

// Settings with a value (number, colour, text) can't flip on a hold: jump to their control instead.
function focusControl(k) {
  if (selected !== k) select(k);
  scrollRowIntoView(k);
  const row = document.querySelector(`[data-row="${k}"]`); if (!row) return;
  const ctl = row.querySelector("input,select,textarea,button.opt");
  row.classList.remove("nudge"); void row.offsetWidth; row.classList.add("nudge");
  // (a text box is not given the keyboard: that takes a press on the box itself)
  if (ctl && !ctl.matches("input[type=text], input.lin, textarea")) setTimeout(() => ctl.focus({ preventScroll: true }), 250);
}
const canToggle = k => { const p = PREF[k]; return !!p && (OFF_LIST.has(k) || p.type === "boolean" || entriesFor(k).length > 0); };
function toggle(k) {
  const p = PREF[k];
  if (mode === "orig") setMode("mod");
  if (ROW_TOGGLES[k]) { ROW_TOGGLES[k].flip(); return; }
  if (!parentsOk(k)) { tapFeel("lock"); pointToParents(k); snack(needText(k)); return; }
  const before = state[k];
  if (OFF_LIST.has(k)) { if (String(state[k]) === "off") setPref(k, offListPick[k] || entriesFor(k).find(e => e.value !== "off" && e.value !== "en").value); else { offListPick[k] = state[k]; setPref(k, "off"); } }
  else if (p.type === "boolean") setPref(k, !state[k]);
  else if (entriesFor(k).length && !p.entries) { const vals = entriesFor(k).map(e => e.value); const i = vals.findIndex(x => String(x) === String(state[k]) || Number(x) === Number(state[k])); setPref(k, coerce(k, vals[(i + 1) % vals.length])); }
  else if (p.entries && p.entries.length) { const vals = entriesFor(k).map(e => e.value); const i = vals.indexOf(String(state[k])); setPref(k, coerce(k, vals[(i + 1) % vals.length])); }
  else { focusControl(k); return; }
  const visual = A[k] && (A[k].kind === "vis" || A[k].kind === "overlay");
  const wasShown = visual ? (isHideKey(k) ? !before : !!before) : null;
  const wasGhost = ghosts.has(k) || fading.has(k);
  clearGhost(k);
  const nowShown = visual ? shown(k) : null;
  // a setting with a demo of its own doesn't fold its part away first: the demo shows it going, and the
  // fold made the demo start late and then start again when the preview was redrawn (the finger flickered)
  if (visual && wasShown && !nowShown && !DEMOS[k]) {
    // collapse the visible component first, then draw the new layout
    const els = [...stageEls(k)].filter(e => !e.classList.contains("intray") && e.offsetParent);
    if (els.length) {
      setStageHold(stageHold + 1);
      const done = () => { if (!stageHold) return; setStageHold(0); renderStage(); if (selected) highlight(selected); if (selected && DEMOS[selected]) startDemo(selected); };
      els.forEach(e => e.classList.remove("pressing", "charging"));
      // scroll the component into view first so you see it go
      const wait = revealInStage(els) ? 360 : 0; setSkipReveal(true);
      setTimeout(() => { els.forEach(e => sizeAnim(e, false)); setTimeout(done, SIZE_MS + 20); }, wait);
    }
  }
  if (visual && !wasShown && nowShown && !DEMOS[k]) setQuietFlashUntil(Date.now() + SIZE_MS); // (its one flash comes once it has unfolded, below)
  afterChange(k, before);
  if (visual && !wasShown && nowShown) stageEls(k).forEach(e => { if (wasGhost || e.closest(".tray")) { e.classList.remove("reveal"); void e.offsetWidth; e.classList.add("reveal"); } else if (!DEMOS[k]) sizeAnim(e, true); }); // a part with a demo is brought in by the demo itself: unfolding it at the same time clipped it as the demo began (Seekbar thumbnails, round 139)
  // a part shown again lights up once it has unfolded, as a newly picked one does (the item brought
  // back on the Explore menu never flashed)
  if (visual && !wasShown && nowShown && !DEMOS[k]) setTimeout(() => { if (selected === k && shown(k)) stageEls(k).forEach(e => { if (!e.classList.contains("flash")) flashStage(e); }); }, SIZE_MS + 60);
}
// Collapse or expand a component along the axis it takes space in.
const SIZE_MS = 280;
function axisOf(el) {
  const cs = getComputedStyle(el);
  if (cs.position === "absolute" || cs.position === "fixed") return "none";
  const ps = el.parentElement ? getComputedStyle(el.parentElement) : null;
  if (ps && ps.display.includes("flex") && !ps.flexDirection.startsWith("column")) return "w";
  if (ps && !ps.display.includes("flex") && !ps.display.includes("grid") && cs.display.startsWith("inline")) return "w";
  return "h";
}
// One size motion per part at a time. A new one starts from where the running one has the part now
// (sizeSnap reads that before anything cancels it), and only the latest motion may lift the clipping:
// an unfold that finished under a fold used to drop overflow:hidden, and the folding part's content
// painted over its neighbours (quick switching between Shorts settings).
function sizeSnap(el) {
  const a = el._sizeA; if (!a || a.playState !== "running" || el._sizeFrom) return;
  const r = el.getBoundingClientRect(); el._sizeFrom = { w: r.width, h: r.height, o: +getComputedStyle(el).opacity };
}
// (The open size stays measured, not auto: many stage parts have a set height of their own, and an
// unfold to auto would end at their content's height and then jump to the set one.)
// A part's own transitions (the navigation bar's tabs glide their flex for Narrow navigation buttons) never run
// when its size motion starts or ends: the tab's share of the bar glided from 0 to all while the fold set its
// width, so Create button grew to twice its size before folding, and came back half way, shrank and grew again
// (also every Swap Create button with Notifications button turn)
function noFlexGlide(el, change) { el.style.transition = "none"; change(); void el.offsetWidth; el.style.transition = ""; }
function sizeAnim(el, show, ms = SIZE_MS) {
  sizeSnap(el); const from = el._sizeFrom; el._sizeFrom = null;
  if (el._sizeA) { const p = el._sizeA; el._sizeA = null; p.cancel(); }
  const ax = axisOf(el), r = el.getBoundingClientRect(), cs = getComputedStyle(el);
  let full, zero;
  if (ax === "w") {
    // in a flex row the gap would stay behind and jump away at the end, so pull it in with a negative margin
    const gap = parseFloat(getComputedStyle(el.parentElement).columnGap) || 0;
    full = { width: r.width + "px", marginLeft: cs.marginLeft, marginRight: cs.marginRight, opacity: 1 }; zero = { width: "0px", marginLeft: "0px", marginRight: -gap + "px", opacity: 0 };
    el.classList.add("sizew");
    if (cs.display === "inline") el.classList.add("sizei");
  }
  // padding and a minimum height would keep a folding card from reaching zero, then it jumped shut at the end
  else if (ax === "h") { full = { height: r.height + "px", minHeight: "0px", marginTop: cs.marginTop, marginBottom: cs.marginBottom, paddingTop: cs.paddingTop, paddingBottom: cs.paddingBottom, opacity: 1 }; zero = { height: "0px", minHeight: "0px", marginTop: "0px", marginBottom: "0px", paddingTop: "0px", paddingBottom: "0px", borderTopWidth: "0px", opacity: 0 }; }
  else { full = { opacity: 1, transform: cs.transform === "none" ? "scale(1)" : cs.transform }; zero = { opacity: 0, transform: (cs.transform === "none" ? "" : cs.transform + " ") + "scale(.8)" }; }
  if (!r.width && !r.height && ax !== "none") return null;
  noFlexGlide(el, () => el.classList.add("sizing"));
  let start = show ? zero : full;
  if (from && ax !== "none") { start = { ...start, opacity: from.o }; if (ax === "w") start.width = from.w + "px"; else start.height = from.h + "px"; }
  const a = el.animate([start, show ? full : zero], { duration: ms, easing: "cubic-bezier(.4,0,.2,1)", fill: show ? "none" : "forwards" });
  el._sizeA = a;
  // a collapsed element keeps overflow:hidden until it is hidden for good, otherwise its content
  // would paint at full size for a frame between the end of the animation and display:none
  if (show) a.onfinish = a.oncancel = () => { if (el._sizeA !== a && el._sizeA) return; if (el._sizeA === a) el._sizeA = null; noFlexGlide(el, () => el.classList.remove("sizing", "sizew", "sizei")); };
  return a;
}
// A card changed through its own control stays where it is on screen: whatever else moves (the preview
// above changing height, the list redrawn), the scroll follows it, and if the card itself grows or
// shrinks (a list gaining a line of chips) it does so smoothly instead of jumping.
function unfoldedHeight(row) {
  const folds = row.classList.contains("sel") ? [...row.querySelectorAll(":scope > .txt > .sum.long:not(.open)")] : [];
  if (!folds.length) return [row.offsetHeight, 0];
  folds.forEach(e => { e.style.transition = "none"; e.classList.add("open"); });
  const h = row.offsetHeight;
  folds.forEach(e => e.classList.remove("open")); void row.offsetHeight; folds.forEach(e => { e.style.transition = ""; });
  return [h, SUM_UNFOLD_MS];
}
// the description's own unfold (list.css .sum: 280 ms) plus the two frames unfold waits: the card's growth lasts
// until the description is whole, or the card let go of its height a moment early and dipped a pixel
const SUM_UNFOLD_MS = 330;
function holdRow(k) {
  // Rebuilding the list can clamp or nudge the scroll position for a moment. That must not read as
  // the user scrolling, or the hidden top bar slides back in and pushes the whole list down.
  setProgScrollUntil(Math.max(progScrollUntil, performance.now() + 950));
  const row = document.querySelector(`#list [data-row="${k}"]`), sc = $("scroller"); if (!row || !sc || searching) return () => {};
  const top = row.getBoundingClientRect().top, h = row.offsetHeight, bar0 = $("stick").getBoundingClientRect().bottom;
  return () => {
    const r0 = document.querySelector(`#list [data-row="${k}"]`); if (!r0) return;
    // the height it grows to is the one it ends at: a description the change made long unfolds two frames later
    // (unfold), so it is measured unfolded here; measured folded, the card grew to the short height and then
    // jumped the rest at the end (App name's Custom adds a line to the description)
    const [h2, unfoldMs] = unfoldedHeight(r0); if (Math.abs(h2 - h) > .5) r0.animate([{ height: h + "px", overflow: "hidden" }, { height: h2 + "px", overflow: "hidden" }], { duration: Math.max(220, unfoldMs), easing: "cubic-bezier(.2,0,0,1)" });
    // held for a moment, frame by frame: the preview resizing, a demo or comparison starting and late
    // redraws all land after this call; a finger or wheel on the list lets go at once
    const until = performance.now() + 900; let stop = false;
    const ears = new AbortController(), off = () => { stop = true; ears.abort(); };
    setTimeout(() => ["wheel", "touchstart", "pointerdown"].forEach(t => sc.addEventListener(t, off, { passive: true, signal: ears.signal })), 0); // after the tap or key that made the change
    // (read after each layout, when the list's parts change size, not at the start of every frame: a read there laid the
    // whole list out a second time each frame while cards folded, Feed flyout menu filter's lock and unlock dropped frames)
    let slack = 0; // how far under the bar it stays: a short list could not scroll it all the way up, and let go of that at once when more settings unfolded, back up over the push down
    const keep = () => {
      if (stop) return;
      const r = document.querySelector(`#list [data-row="${k}"]`);
      // (a preview that opens over the card, as in the New tab, moves it down: covered, its switch was out of reach)
      const bar = $("stick").getBoundingClientRect().bottom;
      if (r) {
        const opens = bar > bar0 + 1, d = r.getBoundingClientRect().top - (opens ? Math.max(top, bar) + slack : top), was = sc.scrollTop;
        if (Math.abs(d) > .5) { setProgScrollUntil(Math.max(progScrollUntil, performance.now() + 100)); sc.scrollTop += d; const left = d - (sc.scrollTop - was); if (opens && left > 1) slack += left; }
      }
    };
    keep();
    const list = $("list"), ro = list && new ResizeObserver(keep);
    if (ro) { ro.observe($("stick")); ro.observe(list); for (const c of list.children) ro.observe(c); r0.closest("#list > *") && ro.observe(r0.closest("#list > *")); }
    // (and until cards that locked have folded and the toggles beside them have found their places)
    const end = () => { if ((performance.now() < until || relockRedraw || duoGoing(list).length) && !stop) return requestAnimationFrame(end); ears.abort(); if (ro) ro.disconnect(); }; // (a phone never sends a wheel: one listener stayed behind per change)
    requestAnimationFrame(end);
  };
}
// Morphe's own rows check some values and say why they refuse one, or that they took it ("All toasts
// morphe settings natively shows should show in our redesign menus too"). The catalogue names the row's class and
// its messages (extract_catalogue.py change_messages, "onChange"); each class's check is ported here from its Java.
// A refused value goes back to what it was, as Morphe's row keeps the old one; the message is Morphe's own text.
// Rows that run in Morphe itself in the app (file pickers, actions) show their messages there and need no port.
const CHANGE_CHECKS = {
  // DeArrowTimeStepPreference: Integer.parseInt(v) > 0
  DeArrowTimeStepPreference: { ok: v => /^[+-]?\d+$/.test(String(v).trim()) && parseInt(v, 10) > 0, bad: "morphe_positive_number_invalid" },
  // SponsorBlockSegmentStepPreference: Integer.parseInt(v) != 0 (a negative step is taken)
  SponsorBlockSegmentStepPreference: { ok: v => /^[+-]?\d+$/.test(String(v).trim()) && parseInt(v, 10) !== 0, bad: "morphe_positive_number_invalid" },
  // SponsorBlockPrivateUserIdPreference: SponsorBlockHelpers.isValidSBUserID, at least 30 characters
  SponsorBlockPrivateUserIdPreference: { ok: v => String(v).length >= 30, bad: "morphe_private_user_id_invalid" },
  // SponsorBlockApiUrlPreference: SponsorBlockHelpers.isValidSBServerAddress (a web address with nothing after its
  // last dot's part but a port: "https://sponsor.ajay.app", not ".../api/"); then "changed", or "reset" for the default
  SponsorBlockApiUrlPreference: {
    ok: v => /^(https?:\/\/)?(([a-z0-9]([a-z0-9-]*[a-z0-9])?\.)+[a-z0-9-]{2,}|\d{1,3}(\.\d{1,3}){3})(:\d{1,5})?$/i.test(String(v).trim()),
    bad: "morphe_sb_api_url_invalid", done: (k, v) => sameVal(v, defaults[k]) ? "morphe_sb_api_url_reset" : "morphe_sb_api_url_changed" },
  // ColorPickerPreference: Color.parseColor fails -> "Invalid color" and the default comes back
  ColorPickerPreference: { ok: v => /^#([0-9a-f]{6}|[0-9a-f]{8})$/i.test(String(v)), bad: "morphe_settings_color_invalid", toDefault: true },
  // the file pickers run in Morphe in the app; the web preview checks the picked name as Morphe's import would fail
  CustomFontFilePreference: { ok: v => !v || /\.(ttf|otf)$/i.test(String(v)), bad: "morphe_custom_font_file_invalid" },
  CustomSeekbarThumbPreference: { ok: v => !v || /\.(png|jpe?g|webp|gif|bmp)$/i.test(String(v)), bad: "morphe_custom_seekbar_thumb_file_invalid" },
};
// the classes whose messages come from rows that run in Morphe (the app) or the editor's copy of them (the web)
const CHANGE_NATIVE = new Set(["SavedPushNotificationsPreference", "WatchLaterPlaylistPreference", "GetCaptionCookiesPreference", "LoopCountClearPreference"]);
// a change Morphe's row refuses: put the value back (or Morphe's default), say why; true when refused
function changeRefused(k, before) {
  const oc = PREF[k] && PREF[k].onChange, chk = oc && CHANGE_CHECKS[oc.check];
  if (!chk || sameVal(state[k], before)) return false;
  const say = key => (oc.messages && oc.messages[key]) || "";
  if (chk.ok(state[k])) { const m = chk.done && say(chk.done(k, state[k])); if (m) setTimeout(() => snack(esc(m)), 0); return false; }
  setPref(k, chk.toDefault ? defaults[k] : before);
  if (sameVal(state[k], before)) changedPrefs.delete(k);
  commit(); renderList();
  tapFeel("lock"); snack(esc(say(chk.bad)));
  return true;
}
// A setting whose story ends in something the preview's own screen draws (a button added to the player): turned on, the
// story stops and the screen shows the result, marked; a tap on its card or turning it off plays the story again
// (Show Replay slower button turned on still only played its story, and the button was nowhere on the player)
// (the cards that add or remove a button on a screen the preview draws for their tab; the player's: core.js PLAYER_BUTTONS result)
const SHOWS_RESULT = new Set([...PLAYER_BUTTONS.filter(b => b.result).map(b => "morphe_" + b.key), "morphe_ghost_play_toolbar_button", "morphe_comment_search"]);
const resultShown = k => SHOWS_RESULT.has(k) && shown(k) && !!document.querySelector(`#stage [data-k="${CSS.escape(k)}"]`);
const ancestorsOf = k => { const out = []; for (let p = PARENT_OF[k], n = 0; p && n < 8; p = PARENT_OF[p], n++) out.push(p); return out; };
function afterChange(k, before, sure) {
  if (changeRefused(k, before)) return;
  // a setting Morphe asks about before it leaves its default: the editor asks in its own dialog once the card is
  // left (holdWarning, list-changes.js)
  if (sure !== true) holdWarning(k, before, inlineSwOf(k) || k);
  // a setting the user went to while it was still locked (a search, Take me there: shown for a moment, peekKid) and that this
  // change unlocked: once unlocked it is the one card selected, centred and lit, not the switch that unlocked it (Max,
  // Dec 11: Activity name under a locked Discord Rich Presence, "unlocking it brings a bunch of new settings into view and
  // then I lose track of activity name")
  // (a Take me there trip has its own way back below, guided so nothing interrupts it: that one leads, not this)
  const sought = peekKid && peekKid !== k && !(returnTo && returnTo.key === peekKid) && (dependsOn(peekKid, k) || ancestorsOf(peekKid).includes(k)) && kidVisible(peekKid) ? peekKid : null;
  if (peekKid && kidVisible(peekKid)) setPeekKid(null);
  if (peekPar && sectionKeys().filter(x => PARENT_OF[x] === peekPar || DIRECT_PARENT[x] === peekPar).every(kidVisible)) setPeekPar(null); // unlocked: shown as usual
  const settle = holdRow(k);
  if (k === "morphe_change_form_factor") buildMembers(); // a Tablet layout brings back tablet-only settings (offDevice)
  const own = inlineSwOf(k); // a switch drawn among a list's toggles (LIST_SWITCHES): its list's card stays selected and its picture shows it
  // a value or setting the preview isn't drawn for yet says so, and plays and lights up nothing (interactions.js unsupported)
  const unsup = unsupported(k);
  // a preview that draws from the selection is drawn once, for the setting selected next, not once before and once after
  // (not while a hidden part is shown for the last selection, the button tray is open or a fold holds the preview: those
  // steps of select() start from the picture before)
  const next = own || k, once = !sought && !stageHold && !trayOpen && !(selected && selected !== next && ghosts.has(selected)) && !!SCENE_SEL[section] && SCENE_SEL[section](next, selected);
  commit(once ? next : undefined);
  // (the switch's own row is not held in place: the centring glide follows the sought card while the unlocked cards open)
  if (sought) { tapFeel("toggle"); select(sought, "list", true); return; }
  drawnSel = once ? next : null;
  try { (unsup ? selectQuiet : select)(next); } finally { drawnSel = null; }
  settle();
  tapFeel("toggle");
  // a comparison still up shows the value picked before, under its label (Startup animation: Glow, not drawn, left the
  // last pair up and read as Disabled picked): it closes, and the preview says the value isn't drawn
  if (unsup) { if (SCN[k] || (own && SCN[own])) stopScenario(); previewToast(); }
  else {
    // the whole preview only pulses when nothing in it stands for this setting
    const sb = document.querySelector(".stagebox"); if (sb && !document.querySelector(stageSel(k)) && !proxyEls(k).length) { sb.classList.remove("changed"); void sb.offsetWidth; sb.classList.add("changed"); }
    if (own) { if (SCN[own]) playScenario(own); } else if (SCN[k]) { if (resultShown(k)) stopScenario(); else playScenario(k, before); }
  }
  // teleport back to the setting that was waiting on this one
  if (returnTo && parentsOk(returnTo.key) && dependsOn(returnTo.key, k)) {
    const back = returnTo; setReturnTo(null);
    guideLock(true); // nothing the user does can stop the way back (interactions.js), until the card is in place
    setTimeout(() => goToSetting(back.key, () => {
      const row = document.querySelector(`[data-row="${back.key}"]`);
      if (row) unlockFx(row);
      snack(`<b>${esc(shownTitle(back.key))}</b> is unlocked`);
      setTimeout(() => guideLock(false), 700); // the centring glide's end (glideScrollTo: 620 ms, then settling)
    }), 650);
  }
}
// Colour inputs only take #RRGGBB; keep the alpha byte of Morphe's #AARRGGBB values.
function fromColor(k, hex) { const cur = String(state[k] || ""); const alpha = cur.length === 9 ? cur.slice(1, 3) : ""; return ("#" + alpha + hex.slice(1)).toUpperCase(); }
function ensureMod() { if (mode === "orig") { setModeValue("mod"); modeButtons("orig", "mod"); } }
function coerce(k, v) { const t = PREF[k].type; if (t === "integer" || t === "long" || t === "float") return Number(v); if (t === "boolean") return v === true || v === "true"; return v; }

// a screen opened fresh: nothing selected or peeked, the tray closed, and it is its group's last tab
function resetToSection(id) { foldsBack(); setSection(id); setSelected(null); setPeekKid(null); setPeekPar(null); setTrayOpen(false); lastTab[groupOf(id).id] = id; }

// Opening a screen from a menu that covers the editor (the app's card menu): the new screen is drawn
// at once, before the menu goes, so nothing of the screen that was open before shows for a moment
// (Player > back > App flashed the Player preview's frame, a hitch on every card).
function quickSection(id) {
  cancelSwitch();
  if (id === section) { if (foldsBack()) renderList(); return; }
  stopDemo(); stopScenario(); stageStop();
  resetToSection(id);
  ext.drawBehind = null; // drawn here, not the old screen first (boot.js)
  setPickLeaving(true); try { renderAll(); } finally { setPickLeaving(false); } // the menu itself is drawn again once it is out of sight
  $("scroller").scrollTop = 0; // (after the draw: before it, the browser worked out the look of the old screen for this)
}
const menuCovers = () => document.documentElement.classList.contains("menupage");
const parts0 = () => [$("stage"), $("list")];
// A switch still waiting for its screen (the 120 ms the old one takes to slide out): a newer one replaces it,
// so only the last tab tapped is drawn (quick taps between Fullscreen and Seekbar & gestures made
// the tabs flip back and forth, every queued switch re-marking its own tab as it was drawn).
let switching = null, previewResize = null;
// The frame around the preview eases from height h0 to h1 (left out: the height it now has), fading in from nothing or
// out to it. A tab with no preview opens it for a comparison and closes it after: it came and went in one frame, and
// the whole list jumped. then: called when it is over or replaced.
function stageEase(h0, h1, then) {
  const box = document.querySelector(".stagebox"), o = h0 ? getComputedStyle(box).opacity : 0; previewResize?.cancel();
  // (a story in it keeps the full height while the frame opens over it: laid out again at every height, its phones grew
  // from nothing and their labels stood beside them until it was tall enough, then jumped on top, Dec 27)
  const full = Math.max(h0, h1 ?? box.offsetHeight), cv = $("canvas");
  const a = previewResize = box.animate([{ height: h0 + "px", opacity: o }, { height: (h1 ?? box.offsetHeight) + "px", opacity: h1 === 0 ? 0 : 1 }], { duration: GLIDE_REDUCED.matches ? 0 : 300, easing: "cubic-bezier(.2,0,0,1)" });
  box.classList.add("sizing"); cv.style.height = full + "px";
  a.onfinish = a.oncancel = () => { if (previewResize === a) { previewResize = null; box.classList.remove("sizing"); cv.style.height = ""; } if (then) then(); };
}
// (.stageshut while it closes: renderStage leaves the preview alone until then)
function stageShut() {
  const stick = $("stick"); stick.classList.add("stageshut");
  stageEase(document.querySelector(".stagebox").offsetHeight, 0, () => {
    if (!stick.classList.contains("stageshut")) return; // (opened again meanwhile)
    stick.classList.remove("stageshut"); if (!SCENES[section]) { stick.hidden = !grouped; stick.classList.add("noscene"); $("stage").innerHTML = ""; }
  });
}
function stageStop() { previewResize?.cancel(); $("stick").classList.remove("stageshut"); }
function cancelSwitch() {
  if (switching) { clearTimeout(switching.timer); switching = null; markTab(section); }
  previewResize?.cancel();
  parts0().forEach(p => p.classList.remove("swap-out", "swap-in"));
}
function switchSection(id, after, resultKey) {
  if (id !== section) flushWarning(); // another screen: the left card's question first (holdWarning)
  const was = switching; switching = null;
  if (was) clearTimeout(was.timer);
  if (id === section && !was) { if (after) { growRelease(); after(); } return; } // (back to the screen still shown before a replaced switch: it is drawn again, as its preview was stopped)
  growPause();
  const from = SECTIONS.findIndex(s => s.id === section), to = SECTIONS.findIndex(s => s.id === id);
  // The tabs stay put. The preview and the settings slide out and in together, and the preview
  // frame grows or shrinks smoothly to the new screen's height.
  const content = $("content"), box = document.querySelector(".stagebox"), parts = parts0();
  const way = () => parts.forEach(p => p.classList.toggle("swap-l", to > from)); // (which way: a class of theirs, base.css --dir)
  way();
  const shown = el => el && el.offsetParent !== null;
  const h0 = was ? was.h0 : shown(box) ? box.offsetHeight : 0; // (a replaced switch: the frame has not changed yet)
  if (!was) parts.forEach(p => { p.classList.remove("swap-in"); p.classList.add("swap-out"); });
  stopDemo(); stopScenario();
  const me = switching = { h0, timer: 0 };
  me.timer = setTimeout(() => {
    if (switching !== me) return; switching = null;
    const h0 = previewResize && shown(box) ? box.offsetHeight : me.h0; stageStop(); // (a frame still closing carries on from where it is)
    resetToSection(id);
    $("scroller").scrollTop = 0;
    // (going to a card: the tab as far as that card and a screen more, its place is needed at once)
    if (after && (!resultKey || PARENT_OF[resultKey])) renderAll(); else drawTab(renderAll, 320, after && resultKey);
    const h1 = shown(box) ? box.offsetHeight : 0;
    if (h0 && h1 && Math.abs(h1 - h0) > 2) {
      previewResize?.cancel();
      // the new preview is drawn at its full height at once: while the frame grows to it, what does not fit
      // yet is cut at the frame (Fullscreen to Player menu drew the preview's text through the
      // tab row under it for about 80 ms)
      const a = box.animate([{ height: h0 + "px" }, { height: h1 + "px" }], { duration: 260, easing: "cubic-bezier(.2,0,0,1)" });
      // Only a real change in preview height blocks taps. A pending slide can
      // still be superseded, and a cancelled animation cannot unlock a later one.
      previewResize = a;
      box.classList.add("sizing"); $("tabs").inert = true;
      a.onfinish = a.oncancel = () => {
        if (previewResize !== a) return;
        previewResize = null;
        box.classList.remove("sizing"); $("tabs").inert = false;
      };
    }
    parts.forEach(p => p.classList.remove("swap-out")); way(); // (drawing the preview took its class off)
    void content.offsetWidth; // restart both animations after a single layout
    parts.forEach(p => p.classList.add("swap-in"));
    after && setTimeout(() => { if (!switching && section === id) after(); }, 120); // (not once another tab was tapped meanwhile)
  }, 120);
}
// A sub-screen (Voice over translation, Loop count, ...) is reached through its first setting, normally its
// main switch: arriving there plays its animation and flash like any setting, instead of an empty landing.
// A sub-screen of Morphe's menu (a search result such as "Post buttons") opens at the setting that stands
// for it: one with the screen's own name, else one whose name starts with it ("Post buttons layout"), else
// its main switch. Every setting of that screen flashes on arrival, so the result reads as the whole
// screen and not as the one card it landed on ("Post buttons" led to "Comment button").
const screenKids = k => CAT.preferences.filter(p => p.subScreen === k && p.type && p.type !== "screen" && inVersion(p.key) && sectionOf(p.key));
// null when no setting carries the screen's name: then no single card stands for it (goToSetting)
function screenLead(k) {
  const kids = screenKids(k), t = String(title(k)).toLowerCase();
  return (kids.find(p => title(p.key) === title(k)) || kids.find(p => String(title(p.key)).toLowerCase().startsWith(t)) || {}).key || null;
}
function goToSetting(k, after) {
  if (inlineSwOf(k)) k = inlineSwOf(k); // a switch drawn among a list's toggles (LIST_SWITCHES): that list's card
  const isScreen = PREF[k] && PREF[k].type === "screen", kids = isScreen ? screenKids(k) : [];
  const flashKids = () => kids.forEach(p => document.querySelectorAll(`#list [data-row="${p.key}"]`).forEach(el => { if (el.offsetParent) flashRow(el); }));
  const lead = isScreen ? screenLead(k) : null;
  if (lead) return goToSetting(lead, () => { flashKids(); after && after(); });
  // A screen with no setting of its own name ("Action buttons", "Shorts player", "Navigation bar"): it used
  // to land on its first on/off setting in Morphe's order, an arbitrary card ("Disable Like and Subscribe
  // glow" for Action buttons). Now it opens the tab that holds most of the screen's settings, at the
  // topmost of them in the editor's own order, and all of them flash (round 139 audit: 22 of 31 screens).
  if (isScreen && kids.length) {
    const count = {}; kids.forEach(p => { const sec = sectionOf(p.key); count[sec] = (count[sec] || 0) + 1; });
    const sec = Object.keys(count).sort((x, y) => count[y] - count[x])[0], set = new Set(kids.map(p => p.key));
    switchSection(sec, () => {
      const first = [...document.querySelectorAll("#list [data-row]")].find(el => set.has(el.dataset.row) && (el.offsetParent || el.closest(".secfold")));
      if (first) select(first.dataset.row, "list", true);
      fT(() => { flashKids(); after && after(); }, 380);
    });
    return;
  }
  if (PREF[k] && PREF[k].type === "screen") { // a sub-screen: open the editor screen and show it from the top
    switchSection(sectionOf(k), () => { $("scroller").scrollTo({ top: 0 }); const pill = $("secPill"); if (pill) { pill.classList.remove("attn"); void pill.offsetWidth; pill.classList.add("attn"); } after && after(); });
    return;
  }
  switchSection(sectionOf(k), () => {
    // arriving (a search result, Take me there, a popup) plays what tapping the card plays: its
    // animation or comparison, and the reveal of a hidden part
    select(k, "list", true);
    if (after) fT(after, PARENT_OF[k] ? 520 : 380);
  }, k);
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { fT, openFor, selectQuiet, select, ghostTimers, ghost, unghost, canToggle, toggle, SIZE_MS, sizeAnim,
  changeRefused, afterChange, fromColor, ensureMod, coerce, quickSection, menuCovers, previewResize, switching,
  stageEase, stageShut, cancelSwitch, switchSection, goToSetting };
expose({ fT: () => fT, openFor: () => openFor, selQuiet: () => selQuiet, selectQuiet: () => selectQuiet,
  focusSetting: () => focusSetting, drawnSel: () => drawnSel, select: () => select,
  pointToParents: () => pointToParents, lend: () => lend, ghostTimers: () => ghostTimers, stageEls: () => stageEls,
  clearGhost: () => clearGhost, ghost: () => ghost, unghost: () => unghost, focusControl: () => focusControl,
  canToggle: () => canToggle, toggle: () => toggle, SIZE_MS: () => SIZE_MS, axisOf: () => axisOf,
  sizeSnap: () => sizeSnap, noFlexGlide: () => noFlexGlide, sizeAnim: () => sizeAnim,
  unfoldedHeight: () => unfoldedHeight, SUM_UNFOLD_MS: () => SUM_UNFOLD_MS, holdRow: () => holdRow,
  CHANGE_CHECKS: () => CHANGE_CHECKS, CHANGE_NATIVE: () => CHANGE_NATIVE, changeRefused: () => changeRefused,
  SHOWS_RESULT: () => SHOWS_RESULT, resultShown: () => resultShown, ancestorsOf: () => ancestorsOf,
  afterChange: () => afterChange, fromColor: () => fromColor, ensureMod: () => ensureMod, coerce: () => coerce,
  resetToSection: () => resetToSection, quickSection: () => quickSection, menuCovers: () => menuCovers,
  parts0: () => parts0, switching: () => switching, previewResize: () => previewResize, stageEase: () => stageEase,
  stageShut: () => stageShut, stageStop: () => stageStop, cancelSwitch: () => cancelSwitch,
  switchSection: () => switchSection, screenKids: () => screenKids, screenLead: () => screenLead,
  goToSetting: () => goToSetting },
  { openFor: v => (openFor = v), selQuiet: v => (selQuiet = v), selectQuiet: v => (selectQuiet = v),
  focusSetting: v => (focusSetting = v), drawnSel: v => (drawnSel = v), select: v => (select = v),
  pointToParents: v => (pointToParents = v), lend: v => (lend = v), clearGhost: v => (clearGhost = v),
  ghost: v => (ghost = v), unghost: v => (unghost = v), focusControl: v => (focusControl = v),
  toggle: v => (toggle = v), axisOf: v => (axisOf = v), sizeSnap: v => (sizeSnap = v),
  noFlexGlide: v => (noFlexGlide = v), sizeAnim: v => (sizeAnim = v), unfoldedHeight: v => (unfoldedHeight = v),
  holdRow: v => (holdRow = v), changeRefused: v => (changeRefused = v), afterChange: v => (afterChange = v),
  fromColor: v => (fromColor = v), ensureMod: v => (ensureMod = v), coerce: v => (coerce = v),
  resetToSection: v => (resetToSection = v), quickSection: v => (quickSection = v), switching: v => (switching = v),
  previewResize: v => (previewResize = v), stageEase: v => (stageEase = v), stageShut: v => (stageShut = v),
  stageStop: v => (stageStop = v), cancelSwitch: v => (cancelSwitch = v), switchSection: v => (switchSection = v),
  screenLead: v => (screenLead = v), goToSetting: v => (goToSetting = v) });
