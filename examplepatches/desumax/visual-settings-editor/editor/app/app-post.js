"use strict";
// In-app mode, part 2 (loaded after boot.js). Every change the editor stores is sent to Morphe's
// own settings; Back and Restart go to the app.
import "./app-pre.js"; import "./boot.js"; // run first: the files keep their old order (tools/esm/convert.js)
import { INAPP, ext } from "./env.js";
import { override } from "./hooks.js";
import { $ } from "./dom.js";
import { cssNum, motion } from "./motion.js";
import {
  CAT,
  PREF,
  bulkPrefs,
  changedPrefs,
  classicParentsOk,
  esc,
  fromOutside,
  groupOf,
  grouped,
  isCompanion,
  loadPrefs,
  noteRead,
  openingTab,
  parentsOk,
  section,
  selected,
  state,
  store,
  tabsOf,
} from "./core.js";
import { baseline } from "./scenes/sections.js";
import { evalRule, ruleVal } from "./stories/version.js";
import { playScenario, stopScenario } from "./stories/section-order.js";
import { MEMBERS } from "./demos/more.js";
import { sectionOf } from "./stories/members.js";
import { growDrip, growHeld, growPause, growRelease, growWaitArm, paintPicker, pickDirty, renderBar } from "./list.js";
import { orderedGroups, setPicker } from "./list-menu.js";
import { choicesDialog } from "./list-dialogs.js";
import { GLIDE_REDUCED, afterGlides } from "./list-glide.js";
import { pin } from "./list-pin.js";
import { readyNext, readyRoom } from "./ready.js";
import { popIds, rehearseNext, rehearseStop, trial } from "./rehearse.js";
import { backToResults, commit, commitAnswer, openResult, resultsBack, searching } from "./list-search.js";
import {
  DLG_OPEN_MS,
  closeDialog,
  cssVar,
  leaveHost,
  openDialog,
  pendingDialog,
  pendingRestart,
  restartDialog,
  setDlgOnClose,
} from "./list-popups.js";
import { askFirst, confirmedKeys, dialogBody, flushWarning, heldKeys, placeSeg3 } from "./list-changes.js";
import { snack } from "./interactions.js";
import { goToSetting, quickSection, select, switching } from "./select.js";
import { kbComing } from "./keyboard.js";
import { appBg, glassLowEnd, glassTier, layoutPos, liquidSync } from "./layout.js";
import { stillMoving } from "./liquid.js";
import { bloomCarry } from "./bloom.js";
import { LIVE } from "./app-pre.js";
import { nav } from "./nav.js";
if (INAPP) {
  // Every change goes through setPref (core.js), which lists the key in changedPrefs; each save
  // sends exactly those keys to Morphe. The first save only ends the start-up (values the editor
  // fitted to this YouTube version are not changes the user made).
  let started = false;
  const fileSave = store.save;
  store.save = function () {
    const keys = [...changedPrefs];
    changedPrefs.clear();
    fileSave();
    if (!Object.keys(PREF).length) return;
    if (!started) { started = true; ext.snapCat && ext.snapCat(); carryPending(); return; }
    if (MorpheApp.preview && keys.length && ext.simAnswer) setTimeout(ext.simAnswer, SIM_ANSWER_MS); // (the App view: Morphe's answer, simulated below)
    let batch = {}; // the values of a reset, an undo or an import, which the app saves with one write of its settings file (setBulkAll)
    const sendBatch = () => {
      const all = batch, ks = Object.keys(all); batch = {};
      if (!ks.length) return;
      if (typeof MorpheApp.setBulkAll === "function") try { MorpheApp.setBulkAll(JSON.stringify(all)); return; } catch (e) { /* one by one */ }
      for (const mk of ks) try { MorpheApp.setBulk(mk, JSON.stringify(all[mk])); } catch (e) { /* ignore */ }
    };
    for (const k of keys) {
      if (!(k in LIVE.values)) continue;
      if (heldKeys.has(k)) { changedPrefs.add(k); continue; } // waits for its question (holdWarning, list-changes.js), keeping its batch mark
      const bulk = bulkPrefs.delete(k) && typeof MorpheApp.setBulk === "function"; // a reset, an undo or an import (setPrefs)
      if (bulk) { confirmedKeys.delete(k); batch[ext.morpheKey(k)] = state[k]; continue; }
      sendBatch(); // (the app hears every change in the order it was made)
      // a change the editor already asked about in its own dialog (confirmChange) is saved without Morphe
      // asking again; every other change of such a setting still gets the app's question
      const sure = confirmedKeys.delete(k) && typeof MorpheApp.setConfirmed === "function";
      try { if (sure) MorpheApp.setConfirmed(ext.morpheKey(k), JSON.stringify(state[k])); else MorpheApp.set(ext.morpheKey(k), JSON.stringify(state[k])); } catch (e) { /* ignore */ }
    }
    sendBatch();
  };
  // Changes saved earlier that still wait for a restart (Morphe keeps the values YouTube runs with):
  // they count as changed from the start, so the restart prompt on leaving lists them again, and
  // pendingAtOpen holds them for the prompt shown when the editor opens.
  const pendingAtOpen = [];
  function carryPending() {
    let p = {};
    try { p = JSON.parse(MorpheApp.pending ? MorpheApp.pending() : "{}") || {}; } catch (e) { /* older app */ }
    for (const mk in p) { const k = ext.editorKey(mk); if (k in PREF || isCompanion(k)) { baseline[k] = fromOutside(k, p[mk]); pendingAtOpen.push(k); } }
    if (pendingAtOpen.length) { renderBar(); pendingDialog(pendingAtOpen); } // "Changes not applied yet": apply and restart, continue, or reset
  }
  // Leaving with "Save for later": the values are already saved; Morphe keeps the list for next time.
  window.savePendingForLater = () => {
    const o = {}; for (const k of pendingRestart()) o[ext.morpheKey(k)] = baseline[k];
    try { MorpheApp.savePending(JSON.stringify(o)); } catch (e) { /* older app */ }
  };
  // "Reset": every change waiting for a restart goes back to the value YouTube runs with.
  window.resetPendingChanges = () => {
    // Morphe puts the values back itself (resetPending), so they are loaded, not sent again
    loadPrefs(Object.fromEntries(pendingRestart().map(k => [k, baseline[k]])));
    try { MorpheApp.resetPending(); } catch (e) { /* older app */ }
    commit();
  };
  // Morphe kept another value (a confirmation was declined, or the value was refused).
  // all: {Morphe's key: the value as JSON}, for one setting or for all that were changed together.
  window.morpheSetValues = all => {
    let any = false;
    for (const mk in all) {
      const k = ext.editorKey(mk); // Morphe's key for a setting the editor knows under another (app-pre.js)
      if (!(k in PREF || isCompanion(k))) continue;
      try { loadPrefs({ [k]: JSON.parse(all[mk]) }); any = true; } catch (e) { /* not a value */ }
    }
    if (any) afterGlides(commit);
  };
  // Availability as Morphe's own list has it. Available natively: unlocked whatever the catalogue's
  // parents say. Not available: the catalogue's parents explain it if they can, otherwise the
  // availability rule (which reads the native value, see applyLive) locks it.
  const catalogueParentsOk = classicParentsOk;
  // The guess (Channel tab filter opened only once its parent's toggle had landed, about 0.6 s after the
  // tap, in the App view and on the phone; Morphe's answer is waited for, and the redraw then waits for the glide):
  // a change that turns the catalogue's verdict on a row (its rule and parents) around unlocks or locks that row at
  // once, in the same redraw as the tap, as the web preview does. Morphe's answer still has the last word: where it
  // agrees nothing is drawn again, where it differs the row follows it. A row the catalogue reads wrongly on this build
  // keeps Morphe's value until a change turns the catalogue's verdict on it.
  const catVerdict = k => { const r = (ext.catRules || {})[k]; let ok = true; try { ok = !r || !!evalRule(r, ruleVal); } catch (e) { /* a rule of another build */ } return ok && catalogueParentsOk(k); };
  // A bridge answer changes native availability, not preference values or catalogue
  // parents. Share each rule's result only within this one synchronous comparison.
  let answering = null;
  const catNow = k => answering ? (answering[k] ??= catVerdict(k)) : catVerdict(k);
  const ansCat = {}; // the catalogue's verdict on each row when Morphe last answered
  const guessing = k => k in ansCat && catNow(k) !== ansCat[k];
  const snapCat = () => { for (const k in ext.liveAvail) ansCat[k] = catNow(k); };
  ext.snapCat = snapCat;
  ext.lockOf = k => ext.liveAvail[k] + "|" + ansCat[k] + "|" + JSON.stringify(ext.liveWhy[k]);
  ext.availLive = k => (noteRead(k), ext.liveAvail[k] === undefined ? true : guessing(k) ? catNow(k) : ext.liveAvail[k] !== false);
  override("classicParentsOk", k => (noteRead(k), ext.liveAvail[k] === true && !guessing(k) ? true : catalogueParentsOk(k)));
  // (why: what holds each locked row locked now, list-needs.js liveNeeds; a lock whose reason changed is drawn again)
  window.morpheAvailability = (map, why) => {
    const shown = k => [ext.availLive(k), classicParentsOk(k), JSON.stringify(ext.liveWhy[k])].join();
    const before = new Map();
    let changed;
    answering = Object.create(null);
    try {
      for (const mk in map) {
        const k = ext.editorKey(mk); if (!(k in ext.liveAvail)) continue;
        if (!before.has(k)) before.set(k, shown(k));
        ext.liveAvail[k] = map[mk];
      }
      if (why) { ext.liveWhy = {}; for (const mk in why) ext.liveWhy[ext.editorKey(mk)] = why[mk]; }
      snapCat();
      changed = false;
      for (const [k, was] of before) if (shown(k) !== was) { changed = true; break; }
    } finally { answering = null; }
    if (changed) afterGlides(commitAnswer); // (arrives a moment after the change: the control's glide lands first, and a running animation of the preview carries on, list.js)
  };
  // The App view's stand-in answers like Morphe (app-pre.js simulateAvailability): the whole map, SIM_ANSWER_MS after
  // every saved change (store.save above) (the phone's answer comes back through the bridge a moment later)
  const SIM_ANSWER_MS = 120;
  if (MorpheApp.preview) {
    const simMap = () => { const m = {}; for (const k in ext.simRules || {}) m[k] = !!(evalRule(ext.simRules[k], ruleVal) && catalogueParentsOk(k)); return m; };
    ext.simAnswer = () => window.morpheAvailability(simMap());
    ext.simSeed = () => { for (const [k, v] of Object.entries(simMap())) ext.liveAvail[k] = v; snapCat(); };
    // a value set without a save (the checks set values straight) gets its answer too, once per change: on the phone
    // every change is saved, and Morphe answers each
    let simSeen = "", simDue = 0;
    (function simWatch() {
      const sig = changedPrefs.size ? [...changedPrefs].map(k => k + "=" + JSON.stringify(state[k])).join("|") : "";
      if (sig && sig !== simSeen && !simDue) { simSeen = sig; simDue = setTimeout(() => { simDue = 0; ext.simAnswer(); }, SIM_ANSWER_MS); }
      if (!sig) simSeen = "";
      requestAnimationFrame(simWatch);
    })();
  }
  // The leave and reopen prompts (restartDialog, pendingDialog in list-popups.js) run Morphe's own actions here.
  leaveHost.restart = () => { lookLeft(); try { MorpheApp.restart(); } catch (e) { /* ignore */ } };
  leaveHost.saveForLater = () => { savePendingForLater(); try { MorpheApp.close(); } catch (e) { /* ignore */ } };
  leaveHost.reset = leaving => { resetPendingChanges(); if (leaving) { try { MorpheApp.close(); } catch (e) { /* ignore */ } } else snack("Changes reset"); };
  // Navigation in the app: the editor opens on the screen menu, shown as a page of cards. A card
  // opens its live preview screen; Back (key, gesture or arrow) from a screen returns to the menu,
  // Back from the menu leaves the editor. The restart prompt only comes when leaving the editor.
  // Where the page is (the menu, a screen, the motions between them) is one state, app/nav.js: nav.menu
  // says whether the menu is the page, and nav.go moves the state and writes its <html> classes.
  const pickerToggle = setPicker;
  const menuTitle = document.createElement("div");
  menuTitle.className = "menutitle"; menuTitle.setAttribute("aria-hidden", "true"); // no title; it stays as the space that keeps Reset order at the right
  $("secPill").before(menuTitle);
  // Reset order (list.js, shown while the menu is open) sits between the title and search
  menuTitle.after($("barOrd"));
  $("secPill").onclick = null; $("secPill").removeAttribute("aria-haspopup"); $("secPill").tabIndex = -1;
  // One owner for every motion between the menu page and a screen (App > Miscellaneous, Back,
  // then Browsing quickly flashed the main menu over the new screen, and the opening animation was skipped).
  // The screen's growth took its card from the press recorded at pointerdown (cardTap). A tap that landed
  // while the Back motion was still finishing had no card (the menu behind a sliding screen takes no
  // presses, and the menu page taking over cleared the record), so the screen appeared at once and the
  // menu, still above it, faded out over it. Now:
  // - a press while a Back motion is still finishing ends that motion at once (settle), so the page under
  //   the finger is still and the tap goes to what is there;
  // - the card is the one the click reaches, measured on the still page (opened), so every card tap grows;
  // - a growth still running is put in place before the next motion starts (stopGrow).
  // - what each input does while one of these motions runs is one cell of nav.js's table (NAV_TABLE).
  let opened = null, resettled = false;
  const quiet = () => nav.quiet(); // a few frames without transitions (nav.js)
  // where a card rests: without the press look that scales it under the finger, and without the few px
  // it still rises while the menu comes in (.pick, base.css)
  const stillRect = el => {
    const r = el.getBoundingClientRect(), t = getComputedStyle(el).transform, m = t && t !== "none" ? new DOMMatrixReadOnly(t) : null, sink = parseFloat(getComputedStyle(el).scale) || 1; // (sink: bloom.js)
    const w = r.width / (m && m.a > 0 ? m.a : 1) / sink, h = r.height / (m && m.d > 0 ? m.d : 1) / sink;
    return { left: r.left - (m ? m.e : 0) + (r.width - w) / 2, top: r.top - (m ? m.f : 0) + (r.height - h) / 2, width: w, height: h };
  };
  function stopGrow() { const e = document.querySelector(".editor"); if (e._grow) { const a = e._grow; e._growEnd(); a.cancel(); } }
  // The finish verb (nav.js): the motion running now reaches its end at once. True when one did.
  const finish = () => {
    if (nav.is("leaving", "landed", "springBack")) { const done = peek.done; clearTimeout(peek.timer); peek.timer = 0; __trace.mark("settle", "the Back " + (nav.is("springBack") ? "swipe's spring back" : "slide") + " ends at once (the screen was " + Math.round(peekGone() * 100) + "% away)"); done(); return true; } // the screen sliding away after a Back swipe, or springing back after a cancelled one
    if (nav.is("menuGrow")) { const pop = $("picker")._pop; __trace.mark("settle", "the menu's growth ends at once"); if (pop) pop.finish(); nav.go("menu", "its growth ended at once"); return true; } // the menu growing out of the Back arrow
    if (nav.is("growing", "grown")) { stopGrow(); return true; } // a screen growing out of its card is in place at once
    return false;
  };
  const menuPart = x => (x && x.closest ? x.closest("#picker button, #picker [data-sec], #picker [data-group], #picker input, #picker a, #picker label") : null);
  // From the moment a Back swipe is let go the menu is the page, also where the old screen still slides
  // over it: a quick tap is aimed at the card that is about to be there.
  // A press does not end the motion (the phone, recorded with the trace: it did, so the old
  // screen vanished in one step and the plain menu, with its own top bar, was drawn for as long as the finger
  // was down, one frame, before the next screen began to grow: the flash). The motion goes on under the
  // finger; when the finger lifts, the click ends it, is aimed, and starts the growth in the same step, so
  // no frame of the plain menu is drawn between the sliding screen and the growing one.
  // The press hurries the motion to its end (HURRY_MS), so the old screen is out of the way by the time the
  // finger lifts and the next screen is drawn (on the phone it was a quarter of the way off and then gone in
  // one step). While the finger is down the menu does not take over (it would show its own top bar for
  // those frames): it does when the finger lifts without a tap.
  const HURRY_MS = 90, HURRY_MIN = 40;
  const hurryTime = left => Math.max(HURRY_MIN, Math.round(HURRY_MS * left));
  const hurryEase = "cubic-bezier(.3, .7, .4, 1)";
  // (nav.js backKey: Back from the key or the button, no finger on the edge. The app sends its start and then
  // the Back itself; on the phone the two came 104 ms apart over two slow frames, and a tap between them was
  // a plain tap on the old screen. From the key's start the screen is leaving: a tap waits for the Back.)
  // the Back slide, from where the screen is now, to its end in HURRY_MS
  const hurry = () => {
    if (!nav.is("leaving") || peek.hurried) return;
    const done = peek.done, es = getComputedStyle(ed), ps = getComputedStyle(pk), now = [es.transform, es.boxShadow, ps.transform, ps.opacity];
    const parts = [...barParts(), ...(bm ? bm.fades : [])].map(x => [x, getComputedStyle(x).opacity]);
    const searchTransform = bm && getComputedStyle(bm.sr).transform;
    clearTimeout(peek.timer);
    ed.style.transition = pk.style.transition = "none"; [ed.style.transform, ed.style.boxShadow, pk.style.transform, pk.style.opacity] = now;
    parts.forEach(([x, opacity]) => { x.style.transition = "none"; x.style.opacity = opacity; });
    if (bm) { bm.sr.style.transition = "none"; bm.sr.style.transform = searchTransform; }
    void ed.offsetWidth; peek.hurried = true;
    // the rest of the way takes its share of HURRY_MS: a screen that is nearly gone does not leave the
    // menu standing still for the full time before the card grows (the phone: a pause of 5 to 8 frames)
    peekTo(1, hurryTime(1 - peekGone()), hurryEase, done);
  };
  // the slide is over: the menu takes over, and a tap that waited for it (the click below) goes on at once,
  // in the same step, so the plain menu is not drawn in between
  const peekOver = () => { const p = peek, tap = p && p.tap; if (!p) return; p.tap = null; p.done(); if (tap) tap(); };
  document.addEventListener("pointerdown", e => {
    opened = null;
    const v = nav.verb("press"); resettled = v !== "run"; // (hurry, queue or ignore: the tap is aimed when the finger lifts)
    if (!resettled) return;
    if (v === "ignore") { e.stopPropagation(); return; } // (nav.js: a second finger under a Back swipe, the editor leaving)
    __trace.mark("press", "during a Back motion: it hurries on, the tap is aimed when the finger lifts");
    e.stopPropagation(); // no press look or hold on a part that only passes under the finger
    if (v === "queue") peek.rush = peek.held = true; // the Back key's slide hurries from its start (morpheBack)
    else if (nav.is("leaving")) {
      // Let touchstart through before reading and freezing the moving layers.
      // A quick click can still hurry immediately. Never hurry a later gesture.
      const p = peek; p.held = true;
      requestAnimationFrame(() => { if (peek === p) hurry(); });
    }
    else if (nav.is("menuGrow")) { const pop = $("picker")._pop; if (pop) pop.updatePlaybackRate(2.5); }
    // (landed: the slide is over already, and the menu takes over when the finger lifts)
  }, true);
  const lifted = () => {
    if (nav.verb("lift") !== "run" || !peek || !peek.held) return;
    peek.held = false;
    // (a tap's click comes right after and takes over itself, finish)
    const p = peek;
    if (nav.is("landed")) setTimeout(() => { if (peek === p && nav.is("landed")) peekOver(); }, 80);
  };
  document.addEventListener("pointerup", lifted, true); document.addEventListener("pointercancel", lifted, true);
  document.addEventListener("click", e => {
    // A quick tap lifts while the old screen is still on its way out (the phone: the click came 30 to 45 ms
    // after the press, the screen was 40% away and gone in one step). The tap waits the few frames the slide
    // still takes, then goes to what rests under the finger there.
    const v = nav.verb(e.isTrusted ? "tap" : "click");
    if (v === "ignore") { e.stopPropagation(); e.preventDefault(); return; }
    if (v === "queue") {
      const x = e.clientX, y = e.clientY; hurry(); peek.rush = true; resettled = false;
      __trace.mark("aim", "the tap waits for the old screen to leave (" + Math.round(peekGone() * 100) + "% away)");
      peek.tap = () => { const real = menuPart(document.elementFromPoint(x, y)); __trace.mark("aim", real ? "the tap goes to what rests under the finger" : "nothing to tap rests under the finger: the tap is dropped"); if (real) real.click(); };
      e.stopPropagation(); e.preventDefault(); return;
    }
    const was = resettled || v === "finish"; resettled = false;
    if (v === "finish") finish();
    if (was && e.isTrusted) {
      // the tap belongs to what rests under the finger now, not to what was passing there (a card of the
      // menu while it grew, a row of the screen that was leaving)
      const at = document.elementFromPoint(e.clientX, e.clientY), real = menuPart(at);
      if (real ? real !== menuPart(e.target) : !(at && (at === e.target || e.target.contains(at)))) {
        __trace.mark("aim", real ? "the tap goes to what rests under the finger" : "nothing to tap rests under the finger: the tap is dropped");
        e.stopPropagation(); e.preventDefault(); if (real) real.click(); return;
      }
    }
    const c = nav.menu && e.target.closest && e.target.closest("#picker .pick");
    opened = c ? { rect: stillRect(c), radius: getComputedStyle(c).borderRadius, t: performance.now() } : null;
    if (c) growWaitArm(readyRoom || $("scroller").clientHeight || innerHeight, c); // (its screen is drawn as far as its first page: list.js growHold)
  }, true);
  // src (opening): the button the menu grows from, null when it is already in place (after a Back swipe)
  // A comparison playing on the screen behind stops once the menu has covered it for a moment, and plays again when that
  // screen comes back (it went on drawing unseen for as long as the menu stood there)
  let rested = null, restT = 0;
  function menuRest(on) {
    clearTimeout(restT); getReady();
    if (on) { restT = setTimeout(() => { if (nav.is("menu") && $("canvas").classList.contains("show")) { rested = selected; stopScenario(); } }, 600); return; }
    const k = rested; rested = null;
    if (k && k === selected && section === sectionOf(k) && !$("canvas").classList.contains("show")) playScenario(k);
  }
  function setMenu(on, src) {
    if (on && !nav.menu) flushWarning(); // the menu covers the card: its question now (holdWarning, list-changes.js)
    if (!on && ext.drawBehind) ext.drawBehind(); // the screen behind the menu, not drawn yet at start (boot.js)
    stopGrow(); // a screen still growing out of its card is in place at once
    if (on) growPause();
    if ($("picker")._pop) $("picker")._pop.finish(); // and so is a menu still growing out of the Back arrow
    // the card just tapped, before the menu goes: its screen grows out of it (cardGrow)
    const tap = !on && nav.menu && opened && performance.now() - opened.t < 1000 && opened;
    // the page does not change (the menu closed again while a screen is already the page, as a tab tap
    // does right after its card's tap): the top bar is already that page's, and fading its parts in again
    // dropped them back to nothing halfway through their fade (found by tools/fuzz, Dec 1)
    const same = on === nav.menu;
    __trace.mark("nav", on ? `the menu takes over${src ? " (grows out of " + (src.id || "a button") + ")" : src === null ? " (already in place)" : ""}` : nav.menu ? `the menu is left for ${section}${tap ? ", growing out of its card" : " WITHOUT a card to grow from"}` : "the menu is closed (it was not the page)");
    opened = null;
    // a bar morph still running (the arrow's, below) is in place at once
    barArrowN++; if (bm && !peek) { barMorphEnd(); barParts().forEach(x => { x.style.opacity = x.style.transition = ""; }); }
    // the Back arrow: the screen's bar parts fade and the menu's bar comes in while the menu grows out of the
    // arrow, as they do with the Back slide (the phone, Nov 30: they went in one frame, then search jumped)
    const arrow = on && !nav.menu && src && !GLIDE_REDUCED.matches;
    if (arrow) barMorphStart();
    // (straight to its growth: hidden for the menu and shown again under it, the whole screen was styled twice in the
    // arrow's tap, 1100 elements each time, 12 ms headless)
    nav.go(arrow ? "menuGrow" : on ? "menu" : "screen", on ? "the menu takes over" : "the menu is left");
    menuRest(on);
    if (on) { $("scroller").scrollTop = 0; $("app").classList.remove("barhidden"); }
    // opening: from the Back arrow when it was tapped, else no growth (Back key, swipe: the menu is the page
    // underneath). Closing: the menu doesn't shrink into a button, the screen grows from its card instead.
    pickerToggle(on, on ? (src === undefined ? null : src) : null);
    // the menu growing out of the Back arrow grows over the screen, which stays drawn under it until the menu
    // covers it (the phone, recorded: the screen went at once, an empty frame, then the menu grew)
    const pop = on && $("picker")._pop;
    if (pop) { growPop = pop; if (!arrow) nav.go("menuGrow", "out of " + (src.id || "a button")); pop.finished.catch(() => {}).then(() => { if (nav.is("menuGrow") && growPop === pop) nav.go("menu", "its growth ended"); /* (unless a newer one runs) */ }); }
    else if (arrow) nav.go("menu", "nothing grew");
    $("app").style.setProperty("--abh", document.querySelector(".appbar").offsetHeight + "px");
    // The top bar's parts that have just appeared fade in: with the screen's growth when there is one (they
    // stood there at full strength while the screen was still unseen), else over a few frames. On the phone
    // (Nov 28, recorded) a part shown at once was sometimes drawn half-made on its first frame, as a
    // blurred blob without its icon; at no strength that frame is not seen.
    if (arrow && bm) {
      const t = `${BAR_ARROW_MS}ms cubic-bezier(.2, .8, .3, 1)`, parts = barParts().filter(x => x.offsetWidth);
      barMorphDraw(0); parts.forEach(x => { x.style.transition = "none"; x.style.opacity = getComputedStyle(x).opacity; }); void document.querySelector(".appbar").offsetWidth;
      const sw = barSwap(BAR_ARROW_MS, "cubic-bezier(.2, .8, .3, 1)", true);
      barMorphGo(t, sw.fresh); barMorphDraw(1); parts.forEach(x => { x.style.transition = sw.old; x.style.opacity = "0"; });
      // over when its own move ends (motion.js), not on a clock guessed beside it
      const n = ++barArrowN;
      motion.transition(bm.sr, "transform", BAR_ARROW_MS).then(() => { if (n !== barArrowN || !bm || peek) return; barMorphEnd(); parts.forEach(x => { x.style.opacity = x.style.transition = ""; }); quiet(); });
    }
    // (after a Back slide or the arrow the menu's bar is already in place: src null, or the morph above)
    const bar = GLIDE_REDUCED.matches || same || (on && (src === null || arrow)) ? [] : [...document.querySelectorAll(on ? ".appbar .menutitle, .appbar > .barord, .appbar > .baroff" : ".appbar .secpill, .appbar #btnReset, .appbar .seg")].filter(x => x.offsetWidth)
      .map(x => motion.play(x, "fade", [{ opacity: 0, offset: 0 }], { duration: tap ? BAR_IN_MS + 40 : BAR_IN_MS, easing: "ease-out", fill: "backwards" }));
    if (tap) cardGrow(tap.rect, tap.radius, bar); else if (!on && !same) growRelease();
  }
  const BAR_IN_MS = 140, BAR_ARROW_MS = 260, GROWN_AT = .7, GROW_STEPS = 24, CUT_END = .94;
  let barArrowN = 0, growPop = null; // (share of the growth's time after which the screen covers the menu; the menu's growth out of the arrow)
  // A card opens its screen the way a popup opens from its button ("cards on the main menu also
  // have a pop-in animation with the appropriate morph effect"): the screen starts as the card, in its
  // place and with its round corners, and grows to the whole page with the soft spring while the menu stays
  // still underneath. Going back stays the Back swipe (or the arrow).
  // The list's parts that start below the first screen (top-level rows and group parts, one level into a group that
  // runs past it): marked growlater (app.css: not drawn) while a card grows, given back when it ends.
  // (all places are read first and the marks written after: a mark written between two reads made the next read lay
  // the page out again, 30 to 40 ms on a slow emulator's Feed and Player opens, Dec 3)
  function growLater(limit) {
    const ct = $("content"), out = [];
    const walk = (box, depth) => { for (const el of box.children) { const p = layoutPos(el, ct), hh = el.offsetHeight; if (!p || !hh) continue;
      if (p.y >= limit) out.push(el); else if (depth < 2 && p.y + hh > limit) walk(el, depth + 1); } };
    walk($("list"), 0); out.forEach(el => el.classList.add("growlater")); return out;
  }
  // How a card opens on this device ("the glass intensity gets automatically adjusted ... the output of
  // this decision can also influence this part of the drawing work by performing cheapening tricks on lower end
  // devices"; he chose all levels). It follows the glass level the page already picked for the device (layout.js,
  // glassTier, lowered when frames are slow) in every design, and the low-end device check:
  //   full   Full glass: the growth as it is
  //   light  Light glass: the same growth, but the glass lenses of the moving screen and the top bar rest while it
  //          grows (they bend what is under them again at every frame); they come back as it lands
  //   flat   Flat glass: a shorter growth without the spring's overshoot (260 ms against 380 ms): fewer frames
  //   low    a low-end device: no growth; the screen fades in from 96% in 200 ms
  const GROW_LEVEL_MS = { flat: 260, low: 200 };
  function growLevel() {
    if (glassLowEnd()) return "low";
    const t = typeof glassTier === "number" ? glassTier : 2;
    return t >= 2 ? "full" : t === 1 ? "light" : "flat";
  }
  function cardGrow(r, radius, bar = []) {
    const ed = document.querySelector(".editor");
    if (GLIDE_REDUCED.matches || !r || r.width < 8 || __trace.flag("nogrow")) { growRelease(); quiet(); __trace.mark("grow", "none (reduced motion, no card, or switched off): the screen is in place at once"); return; }
    if (ed._grow) ed._grow.cancel();
    nav.go("growing", "out of its card");
    const lvl = growLevel(), app = $("app"); app.dataset.grow = lvl; if (lvl !== "full") app.dataset.lite = ""; // (app.css: what rests while it grows)
    // the top two cards began their growth at the top edge of the menu, not at their
    // own. The screen started at the card's width but at its own tall shape, centred on the card: far taller
    // than the card, so over the top cards it ran past the menu's top (and past the bottom over the lowest).
    // It now starts as the card exactly: scaled to the card's width, centred on it, and cut to the card's
    // height and corners (below), then opens out to the whole screen.
    const b = ed.getBoundingClientRect(), k = b.width / (ed.offsetWidth || 1) || 1, w = ed.offsetWidth || 1, h = ed.offsetHeight || 1;
    const s0 = Math.max(.12, Math.min(1, r.width / k / w)), rad = parseFloat(radius) || 20;
    const dx = (r.left + r.width / 2 - b.left - b.width / 2) / k, dy = (r.top + r.height / 2 - b.top - b.height / 2) / k;
    const cut = Math.max(0, (h - r.height / k / s0) / 2) / h; // (the share of the screen's height cut off at the top and at the bottom)
    ed.style.transformOrigin = "50% 50%";
    // The card's shape is not a clip that changes every frame ("opening most of the cards appears
    // sluggish"; the emulator, measured: the rounded clip-path made the WebView raster the whole screen again at
    // every frame of the growth, 33 to 50 ms frames). Only transforms and opacity move; the cut ends a little
    // before the growth (CUT_END) so the soft spring's overshoot past the end does not open a gap.
    // (card opens still hitch, App on its Snackbar tab most): the content's stretch (#scroller scaleY up to
    // about 2) made the WebView draw it again and again at new sizes while it grew (headless: twice the raster work
    // of the same growth without it; the emulator: 2.5 times the GPU images on a later App open). The card's shape
    // is now cut by two clips that only slide: the screen (overflow, its bottom corners) slides up by half the cut and
    // its content, #scroller (overflow, its top corners), slides down by the whole cut, so the window between them is
    // the card's height around the screen's middle, and shows the top of the screen, which then opens downwards.
    // Nothing is stretched: the screen scales evenly (scale(sx)) and the content moves with #scroller in one piece,
    // so every moving part keeps one shape and is drawn once (headless: App 199 -> 141 raster tasks per open, Feed
    // 216 -> 112, Player 220 -> 191, Watch 332 -> 229).
    const sc = $("scroller"), D = GROW_LEVEL_MS[lvl] || DLG_OPEN_MS + 30;
    const timing = { duration: D, easing: lvl === "flat" ? "cubic-bezier(.2, .8, .25, 1)" : lvl === "low" ? "ease-out" : cssVar("--spring-soft") || "ease-out" };
    const kfEd = [], kfSc = [];
    if (lvl === "low") { kfEd.push({ transform: "scale(.96)", opacity: 0 }, { transform: "none", opacity: 1 }); kfSc.push({ transform: "none" }, { transform: "none" }); }
    else for (let i = 0; i <= GROW_STEPS; i++) {
      const p = i / GROW_STEPS, q = Math.min(1, p / CUT_END), sx = s0 + (1 - s0) * p, t = Math.round(cut * h * (1 - q) * 10) / 10;
      kfEd.push({ offset: p, transform: `translate(${(dx * (1 - p)).toFixed(1)}px, ${(dy * (1 - p)).toFixed(1)}px) scale(${sx.toFixed(4)}) translateY(${-t}px)`,
        opacity: Math.min(.999, p / .22) }); // (just under 1: a solid part in a screen at 1 counts as covering the menu, its round corners too, and they were black at full size)
      kfSc.push({ offset: p, transform: `translateY(${2 * t}px)` });
    }
    // The corners stay the card's own size for the whole growth, so they are drawn once (still not smooth;
    // the emulator, measured: the corners opening out frame by frame made the WebView paint and raster the screen
    // again at every frame, about 200 ms of GPU work per open, 33 to 117 ms frames). They go when it ends. (The top
    // two on the content's clip, the bottom two on the screen.)
    if (lvl !== "low") ed.style.borderRadius = sc.style.borderRadius = rad + "px";
    // ("229 drawings per open sounds extreme ... animation/smoothness has priority, other things can load
    // immediately after it ends"): the list below the first screen was drawn too, while the screen grew (headless:
    // the list's layer was most of each open's raster work, Watch page 176 of 261 tiles, though the growth shows the
    // top of the screen only). The parts of the list that start below the screen are left undrawn until it ends.
    const later = growLater(sc.clientHeight || h), pending = growHeld;
    const a = ed._grow = motion.play(ed, "grow", kfEd, timing);
    const clip = motion.play(sc, "clip", kfSc, timing);
    a._clip = clip;
    // (every card: "animates open and then pops/flashes"). The new screen is drawn in the same
    // moment, so the first frame came late and the growth was already halfway (46% -> 82% in one frame):
    // it now waits, as the card, until the first frame is drawn and starts from there.
    __trace.mark("grow", `waits as the card at ${Math.round(r.left)},${Math.round(r.top)} ${Math.round(r.width)}x${Math.round(r.height)}`);
    if (lvl !== "low") bar = [...bar, ...bloomCarry(D)]; // (the tap's light goes on in the screen, on the growth's clock)
    a.pause(); clip.pause(); bar.forEach(x => x.pause());
    liquidSync(0); // the new screen's glass, dealt now while it waits as the card (layout.js liquidSoon waits for the end)
    requestAnimationFrame(() => requestAnimationFrame(() => { if (ed._grow === a) { bar.forEach(x => x.play()); a.play(); clip.play(); __trace.mark("grow", "plays"); covered(); } }));
    // (recorded with debug off, then traced): a tap within about 0.6 s of a Back showed
    // the whole menu for one frame near the end of the growth. At about 92% the WebView makes a new mask for
    // the screen's card-shaped clip, and after a Back it was sometimes drawn before it was ready: for that
    // frame the screen was not drawn and the menu under it showed through. By GROWN_AT the screen covers the
    // menu, which then is put away (html.grown, app.css), so nothing is left to show through.
    // (the preview's top two corners flashed twice next to its rounded top): the soft spring takes the
    // screen past the whole page and back, so its round corners came into view once on the way out and once on the
    // way back, and after GROWN_AT the menu behind them is put away, so they showed the black page under it. The
    // corners now go square as soon as the screen first reaches the page's whole width (it is the page's size then,
    // its top at the top bar), and at the latest when the menu is put away.
    const square = () => { if (ed.style.borderRadius) { ed.style.borderRadius = sc.style.borderRadius = ""; __trace.mark("grow", "corners go square"); } };
    const covered = () => {
      if (ed._grow !== a) return;
      if (a.playState === "running" && ed.style.borderRadius) { const wd = ed.getBoundingClientRect().width; if (wd + 2 * Math.max(0, wd - (covered.w || wd)) >= b.width - 1) square(); covered.w = wd; } // (ahead of it, even over a slow frame: square on the frame it gets there)
      if (a.playState === "running" && a.currentTime >= (lvl === "low" ? 2 : GROWN_AT) * D) { square(); nav.go("grown", "covers the menu"); __trace.mark("grow", "covers the menu, which is put away"); } else if (a.playState === "running" || a.playState === "paused") requestAnimationFrame(covered);
    };
    // And at the end the menu under it (closed, but held in place while the screen grew) faded out over
    // the screen for 200 ms. It goes at once instead, the way the Back swipe puts it away (peekreset).
    const end = () => {
      if (ed._grow !== a) return;
      // Back can interrupt the bar before the first frame, or while it is almost opaque.
      // Retire only this opening's fades so the next one starts with its own opacity.
      bar.forEach(x => x.cancel());
      ed._grow = ed._growEnd = null;
      ed.style.transformOrigin = ed.style.borderRadius = sc.style.borderRadius = ""; clip.cancel(); later.forEach(x => x.classList.remove("growlater")); delete app.dataset.grow; delete app.dataset.lite;
      // A newer tab owns its own settling timer if it replaced this screen mid-growth.
      if (growHeld === pending) growRelease(true);
      __trace.mark("grow", a.playState === "finished" ? "ended" : "stopped early at " + Math.round(a.currentTime || 0) + " ms");
      quiet(); if (nav.is("growing", "grown")) nav.go("screen", "in place");
    };
    a.onfinish = end; a.oncancel = end; ed._growEnd = end; // (stopGrow ends it early: Back, or another motion, while it grows)
  }
  // Every caller that closed the dropdown (a card, search, the scrim) now leaves the menu page.
  override("setPicker", (open, src) => setMenu(open, src));
  const searchOpen = openResult;
  override("openResult", k => {
    if (nav.menu) {
      const s = sectionOf(k);
      if (s && s !== section) quickSection(s);
      setMenu(false);
    }
    searchOpen(k);
  });

  // Leaving the editor ("too abrupt", the window went white and then animated): the editor
  // shrinks a little and fades into the dark background first, and the app then closes Morphe's settings
  // over a dark screen (WebEditorDialog.leaveSettings). A Back swipe on the menu page (leavePeek below)
  // follows the finger the same way before it lets go.
  const phone = $("app"); // (#phone and #devwrap are pinned with transform: none !important in app.css)
  // Timing ("match the official YouTube app navigation timing"): YouTube opens and closes its screens with
  // Android's own activity motion (frameworks/base core/res/res/anim activity_open_enter / activity_close_exit): the
  // move runs 450 ms on fast_out_extra_slow_in, and the screen fades in 50 to 133 ms in (out 35 to 118 ms in on
  // closing), linearly. The editor keeps its own shape (it grows from 90% with round corners, shrinks back on
  // leaving) on those clocks. Leaving hands over to the app once it has faded out: Android then closes the settings
  // screen with that same close motion. (Before: 170 ms both ways.)
  const MOVE_MS = cssNum("--enter-ms"), FADE_IN = { delay: 50, duration: 83 }, FADE_OUT = { delay: 35, duration: 83 };
  // fast_out_extra_slow_in (Android's path interpolator, two cubic curves) as a CSS linear() curve, sampled
  const EXTRA_SLOW_IN = (() => {
    const segs = [[[0, 0], [.05, 0], [.133333, .06], [.166666, .4]], [[.166666, .4], [.208333, .82], [.25, 1], [1, 1]]], pts = [];
    const bz = (q, t) => [0, 1].map(i => (1 - t) ** 3 * q[0][i] + 3 * (1 - t) ** 2 * t * q[1][i] + 3 * (1 - t) * t * t * q[2][i] + t ** 3 * q[3][i]);
    segs.forEach((q, n) => { for (let i = n ? 1 : 0; i <= 24; i++) pts.push(bz(q, i / 24)); });
    return "linear(" + pts.map(([x, y]) => `${+y.toFixed(4)} ${+(x * 100).toFixed(2)}%`).join(", ") + ")";
  })();
  const AWAY = { transform: "scale(.9)", opacity: 0, borderRadius: "28px" };
  let entered = false, closing = false;
  // A second Back while the editor is already leaving (Back twice in quick succession) changes nothing: it
  // started a second shrink over the first and told the app to close twice (found by tools/fuzz, Dec 1).
  // (nav.js: the state is exiting until the app is told to close)
  const leaveOut = done => {
    if (closing) return;
    closing = true; // survives the handoff to native, including the 600 ms fallback below
    lookLeft();
    nav.go("exiting", "the editor leaves");
    if (GLIDE_REDUCED.matches) { nav.go("menu", "the app closes it"); return done(); }
    const { transform, opacity, borderRadius } = getComputedStyle(phone);
    const from = transform && transform !== "none" ? transform : "scale(1)";
    phone.style.transformOrigin = "50% 50%";
    motion.play(phone, "inout", [{ transform: from, borderRadius }, { transform: AWAY.transform, borderRadius: AWAY.borderRadius }], { duration: MOVE_MS, easing: EXTRA_SLOW_IN, fill: "forwards" });
    const a = motion.play(phone, "inoutfade", [{ opacity }, { opacity: 0 }], { ...FADE_OUT, easing: "linear", fill: "both" });
    a.onfinish = a.oncancel = () => { if (!nav.is("exiting")) return; nav.go("menu", "the app closes it"); done(); }; // (once, also when the fade is cut short)
  };
  // Entering: the page waits drawn but out of sight (AWAY) until the app shows its window
  // (WebEditorDialog.reveal calls morpheEnter), then grows in on the same clocks. An app that never calls it (older
  // build: its state() has no picture) gets it after 600 ms.
  // The app may show the menu's picture already (state().picture, MenuPicture.java): the page takes its place where it stands.
  const inPlace = GLIDE_REDUCED.matches || !!LIVE.picture;
  // (not at opacity 0: that is never drawn, so every card was drawn for the first time in the middle of the growth, 0.4 s on the emulator)
  // The wallpaper comes in with the page: until then it is covered with the colour of the empty screen the app shows.
  const cover = inPlace ? null : document.createElement("div");
  if (!inPlace) {
    phone.style.transformOrigin = "50% 50%"; Object.assign(phone.style, AWAY, { opacity: .01 });
    cover.style.cssText = "position:fixed;inset:0;background:" + appBg(); phone.before(cover);
  }
  // While the page rests, the screens the next tap can open are drawn ahead, unseen, one per idle moment (ready.js): on the
  // menu the one behind each card, on a screen its group's other tabs (not while a setting is selected: its preview plays).
  // The app keeps a picture of the resting menu for the next opening. What can change in the menu, as one text, the design first:
  // the app takes a new picture when it differs. A menu left before it rested keeps the old one (a switch may stand
  // the other way in it, until the next rest), unless it has another design now.
  // (the classes sorted: a screen opened and left puts them back in another order, which in a light theme read as another menu, Dec 31)
  let lookSent = null, touched = false, designShown = null;
  const design = () => [...$("picker").querySelectorAll('[data-ui][aria-checked="true"]')].map(e => e.dataset.ui).join();
  const menuLook = () => [design(), [...document.documentElement.classList].sort().join(" "), document.documentElement.style.cssText, $("barOrd").disabled, $("picker").textContent,
    ...[...$("picker").querySelectorAll("[aria-checked]")].map(e => e.getAttribute("aria-checked"))].join("|");
  const sendLook = look => { if (look === lookSent && !touched) return; lookSent = look; touched = false; designShown = design(); try { MorpheApp.menuLook(look); } catch (e) { /* older app */ } };
  const lookLeft = () => { if (designShown !== null && design() !== designShown) sendLook(""); };
  const menuRests = () => { if (nav.is("menu") && !$("picker").scrollTop && !$("snack").classList.contains("show") && !$("tut")?.classList.contains("on")) sendLook(menuLook()); };
  let lookT = 0;
  const lookSoon = () => { // (not with the drawing ahead below: that waits longer, for an idle moment, and the menu is often left sooner)
    clearTimeout(lookT); if (!entered) return;
    lookT = setTimeout(() => {
      if (closing || searching || !nav.is("menu") || $("dlg").classList.contains("open")) return;
      if (document.querySelector(".editor")._grow || growDrip || switching || stillMoving() || document.documentElement.matches(".peekback, .peekreset, .cardgrow")) return lookSoon();
      menuRests();
    }, 150);
  };
  const READY_REST = 500; // ms since the last finger
  const screenSize = id => MEMBERS[id] ? MEMBERS[id].live.length + MEMBERS[id].misc.length : 0; // (on the menu the slowest to draw come first)
  const readyIds = () => (!grouped ? [] : nav.is("menu") ? orderedGroups().map(openingTab).sort((a, b) => screenSize(b) - screenSize(a)) : selected ? [] : tabsOf(groupOf(section)).map(([id]) => id)).filter(id => id && id !== section);
  // A transition still running on the screen as the menu covers it (content-visibility, app.css) never ends for the
  // browser: the resting menu asked for a frame for ever, so no idle moment was longer than one, and at 120 Hz (8 ms)
  // nothing was made ready at all (Dec 25)
  const endCovered = () => document.querySelector(".editor").getAnimations({ subtree: true }).forEach(a => { if (a.playState === "finished" && a instanceof CSSTransition) a.cancel(); });
  let readyT = 0;
  function getReady() {
    lookSoon(); clearTimeout(readyT); if (!entered || !window.requestIdleCallback) return; // (a scroll of the page's own can ask before the app shows it)
    const mine = readyT = setTimeout(() => {
      let tries = 100, room = 10; // (a page that is never idle long enough is left alone: 10 ms, or as much of a shorter frame)
      const step = deadline => {
        if (mine !== readyT || closing || searching || document.hidden || $("dlg").classList.contains("open") || !trial && !--tries) return;
        if (!CAT || !nav.is("menu", "screen") || document.querySelector(".editor")._grow || growDrip || switching) return getReady();
        // (a motion ends soon: waiting the whole rest again, the next tab was not drawn yet when its tap came)
        if (trial || stillMoving() || pin && (pin.off || pin.k !== 1)) return setTimeout(() => requestIdleCallback(step), 150);
        if (nav.is("menu")) endCovered();
        // (beside a selected setting the whole 10 ms: its preview is playing, and a short frame's rest is not idle time then)
        if (deadline.timeRemaining() < (selected && !nav.is("menu") ? 10 : room) || readyNext(readyIds())) return requestIdleCallback(step);
        if (rehearseNext([...readyIds(), ...popIds(), ...(grouped ? orderedGroups().flatMap(g => tabsOf(g).map(([id]) => id)) : [])])) { tries = 100; requestIdleCallback(step); }
      };
      requestAnimationFrame(a => requestAnimationFrame(b => { room = Math.min(10, (b - a) * .6); requestIdleCallback(step, { timeout: 500 }); })); // (a busy phone may give no idle moment)
    }, READY_REST);
  }
  ["pointerdown", "touchmove", "touchend", "scroll"].forEach(t => $("app").addEventListener(t, e => { if (!trial?.box.contains(e.target)) getReady(); }, { capture: true, passive: true }));
  $("app").addEventListener("pointerdown", () => { touched = true; }, { capture: true, passive: true }); // (the app drops a picture a finger came down on: told again at the next rest)
  const settleEntry = () => {
    designShown = design();
    glassLowEnd(); getReady();
    if (!closing) { try { MorpheApp.entered(); } catch (e) { /* older app: its own timer does it */ } }
  };
  window.morpheEnter = () => {
    if (entered || closing) return;
    entered = true;
    if (inPlace) {
      phone.style.transform = phone.style.opacity = phone.style.borderRadius = phone.style.transformOrigin = "";
      drawBehindSoon(); // (not before: the app still waits for the page's own frames)
      return settleEntry();
    }
    const a = motion.play(phone, "inout", [{ transform: AWAY.transform, borderRadius: AWAY.borderRadius }, { transform: "scale(1)", borderRadius: "0px" }], { duration: MOVE_MS, easing: EXTRA_SLOW_IN });
    motion.play(phone, "inoutfade", [{ opacity: 0 }, { opacity: 1 }], { ...FADE_IN, easing: "linear", fill: "backwards" });
    phone.style.transform = phone.style.opacity = phone.style.borderRadius = "";
    const c = motion.play(cover, "fade", [{ opacity: 1 }, { opacity: 0 }], { ...FADE_IN, easing: "linear", fill: "both" }); c.onfinish = c.oncancel = () => cover.remove();
    a.onfinish = a.oncancel = () => { if (!lp && !closing) phone.style.transformOrigin = ""; drawBehindSoon(); };
    a.addEventListener("finish", settleEntry);
  };
  // The screen behind the menu (its preview and list, boot.js) is drawn once the editor has grown in, never during
  // the growth: drawn 400 ms after ready it landed in the growth's last frames as one 66-100 ms frame (phone rounds
  // entry2 to entry4, Dec 7), once the app began showing the editor a few frames after ready.
  const drawBehindSoon = (delay = 60) => {
    if (closing || !ext.drawBehind) return;
    // A gesture, a search or a dialog may have begun while we waited. The first real navigation
    // still draws on demand if the hidden screen wasn't needed here.
    const draw = () => {
      if (!closing && nav.is("menu") && !searching && !$("dlg").classList.contains("open") && ext.drawBehind) ext.drawBehind();
    };
    setTimeout(function queueHiddenDraw() {
      if (window.requestIdleCallback) requestIdleCallback(draw);
      else draw();
    }, delay);
  };
  const leave = () => {
    if (flushWarning(leave)) return; // a card's question first; OK goes on leaving (holdWarning, list-changes.js)
    if (pendingRestart().length) { leaveBack(); return restartDialog(); }
    leaveOut(() => { try { MorpheApp.close(); } catch (e) { /* ignore */ } });
  };
  $("btnBack").onclick = () => (nav.menu ? leave() : backToResults() || setMenu(true, $("btnBack"))); // (a setting opened from the search results goes back to them, list-search.js)
  $("btnBack").setAttribute("aria-label", "Back");
  // The phone's Back key: close what is open first, then go back like the arrow.
  window.morpheBack = () => {
    if ($("dlg").classList.contains("open")) { closeDialog(); return; }
    if ($("tut") && $("tut").classList.contains("on")) { $("tut").closeTutorial ? $("tut").closeTutorial() : $("tutOk") && $("tutOk").click(); return; }
    if (searching) { $("qClose").click(); return; }
    $("btnBack").click();
  };
  // Action rows (import / export, export logs, links...): a tap runs Morphe's own row, so its
  // dialog or screen opens exactly as in the regular settings. Search results lead to them too.
  const runAction = k => { try { MorpheApp.action(ext.morpheKey(k)); actionRan = true; } catch (e) { snack("Update the visual editor patch to use this"); } };
  ext.morpheAction = runAction;
  // Import / Export opens as one of the editor's dialogs, in the editor's design and motion
  // (Morphe's own dialog was plain white). Its text is Morphe's export of the current values and Save
  // applies through the same Setting API as every change here; the file buttons open Morphe's own row.
  const OWN_DIALOG = new Set(["morphe_pref_import_export", "morphe_settings_menu_filter", "morphe_caption_appearance_editor", "morphe_theme_colors"]); // (list-dialogs.js ACTION_ROWS run)
  // Morphe's own rows can change settings behind the editor: Import / Export applies the pasted or
  // imported text on Save (AbstractPreferenceFragment.importSettingsText, Setting.importFromJSON),
  // and Morphe may add more such rows. When the editor gets the screen back after one (its dialog or a
  // file picker closed), it reads Morphe's values again, so it shows what Morphe now has. They are not
  // edits made in the editor, so nothing is sent back. The ones that need a restart are noted by the
  // app (MorpheApp.pending) and count as changed here too, so leaving shows the editor's own restart
  // prompt and never Morphe's dialog. MorpheApp.state is the same read the editor starts with; the
  // app calls morpheReloadValues itself once it has noted them.
  // A simple dialog of Morphe's own (a row's "Reset?", a value to type), opened by one of its rows: the app
  // keeps it open but unseen and hands its title, texts, fields and buttons over, and the editor shows it as
  // one of its own dialogs, growing out of the row that was tapped ("Videos hidden, all time"
  // opened a plain white box; every such box should follow the redesign). A button here presses Morphe's
  // button with what was typed, so Morphe's own code does the work; leaving the dialog cancels Morphe's.
  // Returns true: the app shows Morphe's dialog itself when the page does not answer.
  let nativeDlg = 0;
  window.morpheNativeDialog = d => {
    if (!d || !Array.isArray(d.buttons) || !d.buttons.length) return false;
    // A pick list built on Morphe's shared MultiChoiceDialog (Known languages, Caption language order, the translation
    // menu, and any new one): the app hands over the dialog's own entries (NativeDialogMirror choices), the editor's
    // choices dialog shows them, and Save presses Morphe's Save with what was picked, so Morphe saves it as it always does.
    if (d.choices && Array.isArray(d.choices.choices)) {
      const save = Math.max(0, d.buttons.findIndex(b => b.primary));
      nativeDlg = d.id;
      choicesDialog({ title: d.title, ...d.choices }, r => { nativeDlg = 0; try { MorpheApp.dialogButton(d.id, save, JSON.stringify(r)); } catch (e) { /* older app */ } },
        { onCancel: () => { nativeDlg = 0; try { MorpheApp.dialogCancel(d.id); } catch (e) { /* older app */ } } });
      return true;
    }
    const fields = (d.inputs || []).map((f, i) => f.multi
      ? `<textarea class="ndin" data-ni="${i}" placeholder="${esc(f.hint || "")}" aria-label="${esc(f.hint || d.title || "")}">${esc(f.value || "")}</textarea>`
      : `<input class="ndin" data-ni="${i}" type="text" ${f.number ? 'inputmode="decimal"' : ""} value="${esc(f.value || "")}" placeholder="${esc(f.hint || "")}" aria-label="${esc(f.hint || d.title || "")}" autocomplete="off">`).join("");
    // the main action first, as in the editor's own dialogs
    const btns = d.buttons.map((b, i) => ({ label: String(b.label || ""), primary: !!b.primary, i })).sort((a, b) => b.primary - a.primary);
    const body = (d.texts || []).map(dialogBody).join("") + fields;
    openDialog(`<h2 id="dlgTitle">${esc(d.title || "")}</h2>${body ? `<div class="dbody">${body}</div>` : ""}<div class="acts">${btns.map(b => `<button class="dbtn ${b.primary ? "primary" : "tonal"}" data-nb="${b.i}">${esc(b.label)}</button>`).join("")}</div>`);
    const box = $("dlgBox"); box.onchange = null; nativeDlg = d.id;
    setDlgOnClose(() => { nativeDlg = 0; try { MorpheApp.dialogCancel(d.id); } catch (e) { /* older app */ } });
    box.onclick = e => {
      const b = e.target.closest("[data-nb]"); if (!b) return;
      const typed = [...box.querySelectorAll("[data-ni]")].map(x => x.value);
      setDlgOnClose(null); nativeDlg = 0; closeDialog();
      try { MorpheApp.dialogButton(d.id, +b.dataset.nb, JSON.stringify(typed)); } catch (e) { /* older app */ }
    };
    const first = box.querySelector("[data-ni]"); if (first) setTimeout(() => { first.focus(); try { first.setSelectionRange(first.value.length, first.value.length); } catch (e) { /* not a text field */ } }, 80);
    return true;
  };
  // Morphe closed its dialog itself: the editor's copy goes too
  window.morpheNativeDialogClosed = id => { if (nativeDlg !== id) return; nativeDlg = 0; setDlgOnClose(null); closeDialog(); };
  let actionRan = false;
  // a keyboard on its way up will take this many px of the page (0: it is not coming after all)
  window.morpheKeyboard = kbComing;
  window.morpheReloadValues = () => {
    let live; try { live = JSON.parse(MorpheApp.state()); } catch (e) { return; }
    const vals = (live && live.values) || {}, next = {};
    for (const mk in vals) { const k = ext.editorKey(mk), v = fromOutside(k, vals[mk]); if ((k in PREF || isCompanion(k)) && JSON.stringify(state[k]) !== JSON.stringify(v)) next[k] = v; }
    const any = Object.keys(next).length > 0;
    if (any) { loadPrefs(next); Object.assign(baseline, next); }
    // what now waits for a restart: the baseline is the value YouTube still runs with
    let p = {}, had = pendingRestart().length;
    try { p = JSON.parse(MorpheApp.pending ? MorpheApp.pending() : "{}") || {}; } catch (e) { /* older app */ }
    for (const mk in p) { const k = ext.editorKey(mk); if (k in PREF || isCompanion(k)) baseline[k] = fromOutside(k, p[mk]); }
    // a row of Morphe's own says something else now (Auto-export settings kept "Off" after its folder was picked)
    let said = false; const sums = (live && live.summaries) || {};
    for (const mk in sums) { const p = PREF[ext.editorKey(mk)], t = ext.cleanText(String(sums[mk])); if (p && !p.type && p.summary !== t) { p.summary = t; said = true; } }
    if (any || said) commit(); else if (pendingRestart().length !== had) renderBar();
  };
  const backFromAction = () => { if (!actionRan || document.hidden) return; actionRan = false; setTimeout(window.morpheReloadValues, 60); setTimeout(window.morpheReloadValues, 900); }; // (again: Morphe saves a picked folder a moment after the picker closes)
  // what a row of Morphe's answered with instead of opening something (Select music playlists without any playlist)
  window.morpheMessage = m => snack(esc(m));
  window.addEventListener("focus", backFromAction);
  document.addEventListener("visibilitychange", backFromAction);
  document.addEventListener("click", e => {
    const row = e.target.closest("#list [data-row]");
    if (!row || !ext.liveActions.has(row.dataset.row) || OWN_DIALOG.has(row.dataset.row)) return;
    // a locked row is not run (Morphe's row is greyed out too and only answered "Not available right now":
    // Custom font file): the tap goes on as on any locked card, which says what unlocks it
    if (!parentsOk(row.dataset.row)) return;
    e.stopPropagation(); const k = row.dataset.row; askFirst(k, () => { select(k, "list"); runAction(k); });
  }, true);
  // Back swipe, iOS-like (every design): while the Back gesture is held on a screen, the
  // screen follows the finger sideways with a shadow on its edge, and the card menu comes in behind it
  // from a little to the side (parallax) and brightens. Letting go slides the screen the rest of the way
  // and the menu takes over; swiping back in springs it back (--spring). The app forwards the system
  // gesture (Android 14+ predictive back) with the finger's place (x, in page px); a swipe in from the
  // left edge of the page does the same where the system leaves that edge to the app (three-button
  // navigation, older Android). Without x (an older app) the progress stands in for the finger.
  let peek = null;
  const ed = document.querySelector(".editor"), pk = $("picker");
  // the screen's width, measured once per Back: read on every move of the finger, it made the page work out
  // its styles again mid-swipe after the last move's writes (the emulator, Dec 1: 22 ms of script and 23 ms of
  // style in one frame)
  const peekW = () => (peek && peek.w) || ed.offsetWidth || innerWidth;
  // f: how far the screen has gone (0 = in place, 1 = gone)
  // the screen's own top bar parts (its icon, Reset, Original / Morphe) leave with the screen: they fade as it
  // slides away, on the same clock, the way they fade in with its growth (on Back they stood still
  // for the whole slide and then swapped in one step)
  const barParts = () => [...document.querySelectorAll(".appbar .secpill, .appbar #btnReset, .appbar .seg")];
  // ...and the menu's own top bar comes in on that clock (leaving a card, the main menu's bar
  // changed out of time with the slide; the phone: search jumped to the right edge in one frame after it).
  // barMorph holds the bar in the screen's layout (.barmorph, app.css) while search moves to where the menu
  // puts it and Reset order fades in at its menu place; at f = 1 it looks exactly like the menu's bar, which
  // takes over when the morph ends.
  let bm = null;
  // Where the menu puts them is worked out from the bar alone (search last at its right edge, Reset order just
  // before it, both centred in the bar), with the class on the bar only: trying the menu's layout on the
  // whole page (classes on html) restyled every row of the screen at the swipe's first frame, a hitch at the
  // start of every Back on a long screen (the App card, also when swiping slowly).
  const barMorphStart = () => {
    barMorphEnd();
    const bar = document.querySelector(".appbar"), sr = $("btnSearch"), o = $("barOrd");
    if (!bar || !sr || !o || !sr.offsetWidth) return;
    const cs = getComputedStyle(bar), gap = parseFloat(cs.columnGap) || 0, pr = parseFloat(cs.paddingRight) || 0, pt = parseFloat(cs.paddingTop) || 0, pb = parseFloat(cs.paddingBottom) || 0;
    const b = bar.getBoundingClientRect(), s0 = sr.getBoundingClientRect(), k = b.width / (bar.offsetWidth || 1) || 1;
    const ss = getComputedStyle(sr), s1 = b.right - (pr + (parseFloat(ss.marginRight) || 0)) * k - s0.width; // search's left in the menu
    bar.classList.add("barmorph");
    const os = getComputedStyle(o), ml = parseFloat(os.marginLeft) || 0, mr = parseFloat(os.marginRight) || 0, ow = o.offsetWidth, oh = o.offsetHeight;
    o.style.left = ((s1 - b.left) / k - (parseFloat(ss.marginLeft) || 0) - gap - mr - ow - ml).toFixed(2) + "px";
    o.style.top = (pt + (bar.clientHeight - pt - pb - oh - (parseFloat(os.marginTop) || 0) - (parseFloat(os.marginBottom) || 0)) / 2).toFixed(2) + "px";
    // Disable redesign (list.js #barOff) fades in at its menu place too: just right of the back arrow
    const f = $("barOff"), bk = $("btnBack");
    if (f && bk) { const fs = getComputedStyle(f); f.style.left = (bk.offsetLeft + bk.offsetWidth + (parseFloat(getComputedStyle(bk).marginRight) || 0) + gap + (parseFloat(fs.marginLeft) || 0)).toFixed(2) + "px";
      f.style.top = (pt + (bar.clientHeight - pt - pb - f.offsetHeight - (parseFloat(fs.marginTop) || 0) - (parseFloat(fs.marginBottom) || 0)) / 2).toFixed(2) + "px"; }
    bm = { sr, o, bar, dx: (s1 - s0.left) / k, base: +os.opacity || 1, fades: f && bk ? [o, f] : [o] }; bm.fades.forEach(x => { x._bmBase = +getComputedStyle(x).opacity || 1; }); /* each from its own look: a greyed Reset order stays greyed */
    sr.style.transition = "none"; bm.fades.forEach(x => { x.style.transition = "none"; }); // it follows the finger itself (its press spring made it trail)
  };
  // The screen's parts and the menu's parts take turns, never both at once ("top bar animation is
  // broken when leaving a card back to main menu"; the emulator, recorded: Disable redesign faded in over the
  // half-faded screen pill at the same place, Reset order over Original / Morphe, and search slid over Reset
  // while it was still there, three labels stacked for 5 frames). The screen's parts are gone by BAR_OUT of
  // the way, the menu's come in from BAR_IN; search slides the whole way.
  const BAR_OUT = .45, BAR_IN = .55;
  const barOldAt = f => Math.max(0, 1 - f / BAR_OUT), barNewAt = f => Math.min(1, Math.max(0, (f - BAR_IN) / (1 - BAR_IN)));
  // the same turns for a move left to a CSS transition of ms with ease: toward the menu (leaving) the screen's
  // parts fade in the first BAR_OUT of the time and the menu's in the rest; back toward the screen the other way
  const barSwap = (ms, ease, leaving) => {
    const a = `opacity ${Math.round(ms * BAR_OUT)}ms ${ease}`, b = `opacity ${Math.round(ms * (1 - BAR_IN))}ms ${ease} ${Math.round(ms * BAR_IN)}ms`;
    return leaving ? { old: a, fresh: b } : { old: b, fresh: a };
  };
  const barMorphDraw = f => { if (!bm) return; bm.sr.style.transform = `translateX(${(bm.dx * f).toFixed(2)}px)`; const v = barNewAt(f); bm.fades.forEach(x => { x.style.opacity = String(x._bmBase * v); }); };
  const barMorphGo = (t, fresh) => { if (!bm) return; bm.sr.style.transition = `transform ${t}`; bm.fades.forEach(x => { x.style.transition = fresh || `opacity ${t}`; }); };
  function barMorphEnd(flush = true) {
    if (!bm) return; const { sr, o, bar, fades } = bm; bm = null;
    // in place in this frame: search's own press spring (a transform transition) would carry it back
    sr.style.transition = "none"; sr.style.transform = "";
    fades.forEach(x => { x.style.transition = "none"; x.style.left = x.style.top = x.style.opacity = ""; });
    bar.classList.remove("barmorph");
    if (flush) { void getComputedStyle(sr).transform; void getComputedStyle(o).opacity; }
    requestAnimationFrame(() => { if (!bm) { sr.style.transition = ""; fades.forEach(x => { x.style.transition = ""; }); } });
  }
  const peekDraw = f => {
    const s = peek.edge === 1 ? -1 : 1, w = peekW();
    peek.f = f;
    barParts().forEach(x => { if (x._peekBase == null) x._peekBase = +getComputedStyle(x).opacity; x.style.opacity = String(x._peekBase * barOldAt(f)); }); // (from its own look: a greyed Reset stays greyed)
    barMorphDraw(f);
    ed.style.transform = `translateX(${s * f * w}px)`;
    ed.style.boxShadow = `${-s * 6}px 0 24px rgba(0,0,0,${(.45 * (1 - f * .6)).toFixed(3)})`;
    pk.style.transform = `translateX(${-s * 30 * (1 - f)}%)`;
    pk.style.opacity = String(.7 + .3 * f);
  };
  // how far the screen is right now (its slide is a transition): 0 in place, 1 gone
  const peekGone = () => { const m = /matrix\(([^)]+)\)/.exec(getComputedStyle(ed).transform); return m ? Math.min(1, Math.abs(+m[1].split(",")[4]) / peekW()) : 0; };
  const peekAt = (p, x) => {
    if (typeof x === "number" && isFinite(x)) return Math.min(1, Math.max(0, (peek.edge === 1 ? peek.x - x : x - peek.x) / peekW()));
    return Math.min(1, Math.max(0, p)) * .45; // an older app: the progress only
  };
  // Back to the plain page in one frame, with nothing transitioning (a back swipe started and
  // then cancelled flashed the screen, and a see-through copy of the menu faded out over it: the menu went
  // back above the screen while its closing fade, and its cards' fades, still ran). closeMenu: the menu
  // behind is put away at once (a cancelled swipe); otherwise it stays as the page (the swipe went through).
  const peekEnd = closeMenu => {
    quiet();
    if (closeMenu) pk.classList.remove("open");
    nav.go("screen", closeMenu ? "the Back swipe is undone" : "the slide is over");
    ed.style.transition = ed.style.transform = ed.style.boxShadow = ed.style.opacity = pk.style.opacity = pk.style.transform = pk.style.transition = "";
    barParts().forEach(x => { x.style.opacity = x.style.transition = ""; x._peekBase = null; });
    // On commit setMenu follows synchronously and measures the finished bar with
    // transitions off. Measuring here too laid out the outgoing editor in between.
    barMorphEnd(!!closeMenu);
    if (closeMenu) { void pk.offsetWidth; void ed.offsetWidth; }
    peek = null;
  };
  // from where the screen is to f, then done (the spring when it comes back, a quick glide when it leaves)
  // The slide's own end is the signal that it is over (its transition ending), not a clock started beside
  // it: on the phone a slow frame (46 to 75 ms) as the hurried slide began made the slide start late, the
  // clock ran out first, and the last 4 to 9% of the old screen went in one step. The clock stays as a net,
  // for a slide that never ends by itself; a slide with no way to go is over at once.
  const peekTo = (f, ms, ease, done) => {
    __trace.mark("peek", `${f ? "slides away" : "springs back"} over ${ms} ms from ${peek.f.toFixed(2)}`);
    if (__trace.flag("nogrow")) ms = 0;
    const t = `${ms}ms ${ease}`, still = !ms || Math.abs(peekGone() - f) < .004, p = peek;
    ed.style.transition = `transform ${t}, box-shadow ${t}`; pk.style.transition = `transform ${t}, opacity ${t}`;
    const sw = barSwap(ms, ease, f > peek.f || f === 1);
    barParts().forEach(x => { x.style.transition = sw.old; }); barMorphGo(t, sw.fresh);
    peekDraw(f); p.done = done;
    if (ed._peekEnd) ed.removeEventListener("transitionend", ed._peekEnd);
    const over = () => {
      if (peek !== p || !p.timer) return;
      clearTimeout(p.timer); ed.removeEventListener("transitionend", ed._peekEnd); ed._peekEnd = null;
      // the slide is over while the finger that hurried it is still down: the menu takes over when it lifts
      if (p.held && nav.is("leaving")) { p.timer = 0; nav.go("landed", "the finger is still down"); __trace.mark("peek", "over; the menu takes over when the finger lifts"); return; }
      if (p.tap) { p.timer = 0; peekOver(); } else done();
    };
    ed._peekEnd = e => { if (e.target === ed && e.propertyName === "transform") over(); };
    ed.addEventListener("transitionend", ed._peekEnd);
    p.timer = setTimeout(over, still ? 0 : ms + 150);
  };
  // The menu page under a Back swipe: the whole editor shrinks toward the finger with round corners (as
  // Android shows the screen it goes back to), and letting go leaves (leaveOut). Not while a restart waits:
  // then Back asks first.
  let lp = null;
  const lpDraw = f => {
    lp.f = f; const s = lp.edge === 1 ? -1 : 1;
    const dx = lp.dx * (1 - f) + s * f * 24, scale = lp.scale * (1 - f) + .9 * f;
    phone.style.transformOrigin = "50% 50%";
    phone.style.transform = `translateX(${dx.toFixed(1)}px) scale(${scale.toFixed(4)})`;
    phone.style.borderRadius = (lp.radius * (1 - f) + 28 * f).toFixed(1) + "px"; phone.style.overflow = "hidden";
  };
  // the editor back in place (a cancelled swipe, or a restart prompt instead of leaving)
  function leaveBack() {
    const was = nav.is("exitPeek");
    if (!was && !phone.style.transform) return;
    lp = null; if (was) nav.go("menu", "the editor is back in place");
    phone.style.transition = "transform 280ms cubic-bezier(.2, .8, .3, 1), border-radius 280ms";
    phone.style.transform = ""; phone.style.borderRadius = "";
    motion.transition(phone, "transform", 280).then(() => { if (!nav.is("exitPeek")) phone.style.transition = phone.style.overflow = phone.style.transformOrigin = ""; });
  }
  const leaveAt = (p, x) => typeof x === "number" && isFinite(x) ? Math.min(1, Math.max(0, (lp.edge === 1 ? lp.x - x : x - lp.x) / lp.w)) : Math.min(1, Math.max(0, p));
  const backStart = (edge, x) => {
    const v = nav.verb("backStart");
    // a Back that already went through is the menu page now, so this one starts from it; a screen still
    // growing out of its card is in place before it follows the finger
    if (v === "finish") { finish(); return backStart(edge, x); }
    if (v !== "run") return;
    if (nav.menu) {
      if (!entered || closing) return; // before reveal there's nothing to drag; Back can still close it
      if (pendingRestart().length || $("dlg").classList.contains("open")) return; // Back asks first (the restart prompt), or answers the question that is open
      // Take over a growing editor (or a previous swipe springing back) from its visible pose.
      // Measure only at the start, and leave the independent entrance fade running.
      const w = peekW(), style = getComputedStyle(phone);
      const pose = style.transform === "none" ? null : new DOMMatrixReadOnly(style.transform);
      lp = { edge: edge === 1 ? 1 : 0, w, x: typeof x === "number" && isFinite(x) ? x : (edge === 1 ? w : 0), f: 0,
        dx: pose ? pose.e : 0, scale: pose ? pose.a : 1, radius: parseFloat(style.borderTopLeftRadius) || 0 };
      motion.cancel(phone, "inout");
      nav.go("exitPeek", "a Back swipe on the menu"); phone.style.transition = "none"; lpDraw(0); return;
    }
    if (resultsBack()) return; // a setting opened from the search results: no menu behind it, Back returns to the results (morpheBack, the arrow)
    if (peek) { clearTimeout(peek.timer); peekEnd(true); } // (a new swipe over one still on the screen)
    const w = ed.offsetWidth || innerWidth;
    peek = { edge: edge === 1 ? 1 : 0, key: edge === 2, w, x: typeof x === "number" && isFinite(x) ? x : (edge === 1 ? w : 0), f: 0 };
    if (pickDirty) paintPicker(); // (left undrawn when its last card was tapped, list.js renderBar)
    pk.classList.add("open"); // the menu, drawn behind the screen
    nav.go(peek.key ? "backKey" : "peeking", peek.key ? "the Back key is down" : "a Back swipe");
    // The menu is complete from the swipe's first frame: its three-way toggles get their thumbs (they can
    // be measured now) and the glass its lenses, worked out where the menu rests, before it is put beside
    // the screen. Under the swipe it starts 30% to one side, so a thumb near that edge counted as off the
    // screen and got its lens only when the menu took over: in the very frames a tapped card began to grow,
    // and on the phone the UI design toggle was drawn without its words and thumb for one of them.
    ed.style.transition = pk.style.transition = "none"; pk.style.transform = "none";
    placeSeg3(); liquidSync(0, true);
    barMorphStart();
    peekDraw(0);
  };
  window.morpheBackStart = backStart;
  window.morpheBackProgress = (p, x) => {
    if (nav.verb("backMove") !== "run") return;
    if (nav.is("exitPeek")) lpDraw(leaveAt(p, x)); else peekDraw(peekAt(p, x));
  };
  window.morpheBackCancel = () => {
    if (nav.verb("backCancel") !== "run") return;
    if (nav.is("exitPeek")) return leaveBack();
    // no overshoot: a spring past the start showed a strip of the menu at the other edge for a moment
    nav.go("springBack", "the Back swipe is cancelled");
    peekTo(0, 320, "cubic-bezier(.2, .8, .3, 1)", () => { if (!peek) return; peekEnd(true); });
  };
  const keyBack = window.morpheBack;
  window.morpheBack = () => {
    const v = nav.verb("back");
    if (v === "finish") finish(); // (the menu growing out of the arrow is in place, then Back goes on from the menu)
    else if (v !== "run") return;
    if (nav.is("exitPeek")) { lp = null; return leave(); }
    if (!nav.is("peeking", "backKey")) return keyBack(); // what is open closes first, then the arrow
    // the gesture was let go: the screen slides the rest of the way, then the menu page takes over
    const left = 1 - peek.f;
    nav.go("leaving", "the Back swipe is let go"); // from here the menu is the page: a press hurries the slide (nav.js)
    growPause();
    // A tap between the key's start and Back is already waiting. Start the short
    // slide directly instead of committing and immediately freezing a long slide.
    const done = () => { peekEnd(); setMenu(true, null); };
    if (peek.rush) { peek.hurried = true; peekTo(1, hurryTime(left), hurryEase, done); }
    else peekTo(1, Math.round(140 + 160 * left), "cubic-bezier(.2, .8, .3, 1)", done);
  };
  // every call from the app is noted when it arrives (the Back gesture's progress only once per gesture)
  let steps = 0;
  for (const name of ["morpheBack", "morpheBackStart", "morpheBackCancel", "morpheBackProgress", "morpheEnter", "morpheReloadValues", "morpheNativeDialog", "morpheNativeDialogClosed"]) {
    const real = window[name]; if (typeof real !== "function") continue;
    window[name] = function (...a) {
      if (name === "morpheBackStart") steps = 0;
      rehearseStop();
      if (name !== "morpheBackProgress") __trace.mark("java", `${name}(${a.map(x => typeof x === "number" ? Math.round(x * 100) / 100 : typeof x).join(", ")})`);
      else if (!steps++) __trace.mark("java", "morpheBackProgress (the first of this gesture)");
      return real.apply(this, a);
    };
  }
  // the page's own edge swipe (where the system doesn't take the edge)
  (() => {
    let sw = null;
    document.addEventListener("touchstart", e => {
      if (sw && sw.on) { sw = null; window.morpheBackCancel(); return; } // a second finger: the swipe goes back (it was left half way, with nothing to end it)
      sw = null;
      const t = e.touches[0];
      if (e.touches.length !== 1 || t.clientX > 20 || nav.verb("edge") !== "run" || (nav.menu && pendingRestart().length)) return;
      sw = { x: t.clientX, y: t.clientY, on: false, lx: t.clientX, lt: performance.now(), v: 0 };
    }, { capture: true, passive: true });
    document.addEventListener("touchmove", e => {
      if (!sw) return;
      const t = e.touches[0], dx = t.clientX - sw.x, dy = t.clientY - sw.y;
      if (!sw.on) {
        if (Math.abs(dy) > 10 && Math.abs(dy) > dx) { sw = null; return; }
        if (dx < 10) return;
        sw.on = true; window.morpheBackStart(0, t.clientX);
        if (!nav.is("peeking", "exitPeek") && !resultsBack()) { sw = null; return; } // (back to the results or to New: no menu comes in, the swipe only counts when let go)
      }
      if (e.cancelable) e.preventDefault();
      const now = performance.now(); if (now > sw.lt) sw.v = (t.clientX - sw.lx) / (now - sw.lt) * 1000;
      sw.lx = t.clientX; sw.lt = now;
      window.morpheBackProgress(0, t.clientX);
    }, { capture: true, passive: false });
    const end = e => {
      const s = sw; sw = null;
      const g = nav.is("exitPeek") ? lp : nav.is("peeking") ? peek : null;
      if (!s || !s.on || !(g || resultsBack())) return;
      if (e.type === "touchend" && ((g ? g.f : (s.lx - s.x) / innerWidth) > .33 || s.v > 500)) window.morpheBack(); else window.morpheBackCancel();
    };
    document.addEventListener("touchend", end, true); document.addEventListener("touchcancel", end, true);
  })();
  setMenu(true);
  // A button in YouTube asked for one screen of Morphe's (Niconico comments' and Ghost mode's "All settings"): the editor opens there
  if (LIVE.screen) ext.booted.then(() => {
    const kids = CAT.preferences.filter(p => p.subScreen === LIVE.screen && sectionOf(p.key)).map(p => p.key); if (!kids.length) return;
    quickSection(sectionOf(kids[0])); setMenu(false);
    const first = [...document.querySelectorAll("#list [data-row]")].find(el => kids.includes(el.dataset.row)); goToSetting(first ? first.dataset.row : kids[0]);
  });
  // Tell the app the first screen is drawn, so it can fade the editor in (no loading frames).
  // The screen behind the menu is drawn after the app has faded the editor in (boot.js).
  // (finally: a start-up that failed still shows the editor at once, not after the app's own 2.5 s wait)
  ext.booted.finally(() => requestAnimationFrame(() => requestAnimationFrame(() => {
    // (an app that never calls it. One with the picture always does, on a slow phone later than this: the page then grew in
    // unseen)
    if (LIVE.picture === undefined) setTimeout(() => window.morpheEnter(), 600);
    // The colours fading to their first values started with the page. They stand when the app shows it. (picker: app-pre.js)
    $("picker").style.transition = "";
    document.getAnimations().forEach(a => { if (a instanceof CSSTransition) a.finish(); });
    try { MorpheApp.ready(); } catch (e) { /* older app */ }
    drawBehindSoon(GLIDE_REDUCED.matches ? 400 : 2000); // (no growth with reduced motion; 2 s: an app that never shows the editor)
  })));
}
