#!/usr/bin/env node
// esm/waits: Phase 9 of the ES modules plan. A wait guessed in milliseconds that ends before or after the
// motion it waits for was one shape of the bugs that kept coming back. So every plain timer in the editor
// (setTimeout, setInterval outside the clock's tracks and lifetimes, web/js/motion.js) is listed here with
// what it is, and this exits 1 when a new one appears that is not listed (CI):
//   pause   a deliberate wait: a hold that becomes a long press, a debounce, how long a message stays, a
//           focus or a step after the tap that caused it, a fallback for an app call that may never come
//   net     the clock only catches an end signal that never came (the motion's own end is the signal)
//   task    the next task, not a time (an error thrown outside, a listener added after this event)
//   motion  waits for a CSS animation or transition by its length: what it then cleans up shows nothing on
//           screen by that time. Move it onto motion.done / motion.transition when that code is next changed.
// A motion of the page should be waited for with motion.done(el, slot) or motion.transition(el, prop, ms),
// and a timer that belongs to a story, a demo or a pass of a comparison goes on its clock track.
//
//   node tools/esm/waits.js
"use strict";
const fs = require("fs"), path = require("path");
const VE = path.join(__dirname, "..", "..");

// [file, a piece of the line, kind, why]
const LISTED = [
  ["web/js/core.js", "setTimeout(() => { throw err", "task", "a hint's error is thrown outside, so the redraw goes on"],
  ["web/js/list-glide.js", "setTimeout(() => { if (optFrom === f) optFrom = null; })", "task", "an option pill's glide start is good for the press that took it only"],
  ["web/js/interactions.js", "toastTimer = setTimeout(() => t.classList.remove(\"show\"), 2200)", "pause", "the preview's \"unsupported\" toast stays long enough to read"],
  ["web/js/stories/kit.js", "setTimeout(() => { throw e", "task", "a step's error is thrown outside, so the other steps run"],
  ["web/js/stories/kit.js", "g._pillRest = setTimeout(again, 400)", "pause", "a pair's pills are matched once more after the pair has settled in its layout (fitDev); matching is idempotent, so early or late only re-measures"],
  ["web/js/list.js", "if (growHeld === els) growRelease(true); }, ms)", "motion", "a long tab's first page slides in (--dur-axis), then the parts below it are drawn"],
  ["web/js/list.js", "r._selOut = setTimeout(() => r.classList.remove(\"selout\"), SEL_FADE_MS + 40)", "motion", "a card that lost the selection drops its fading look once the fade is over"],
  ["web/js/press.js", "setTimeout(() => goToPlace(el))", "task", "a double tapped heading in New leaves once its own click has folded it back"],
  ["web/js/press.js", "setTimeout(show, lead)", "pause", "the press look waits a moment, so a scroll is not a press"],
  ["web/js/keyboard.js", "if (!kbUp) setTimeout(() => { if (typing === t && !kbUp) { t.waited = true; typingPlace(false); } }, KB_WAIT)", "pause", "a box being typed in waits for the keyboard to take its space before it goes under the top bar"],
  ["web/js/keyboard.js", "setTimeout(() => { const dlg = $(\"dlg\"); if (!kbUp && dlg._kbp) { dlg._kbp = 0; if (dlg.classList.contains(\"low\")) dlgGlide(); } }, KB_WAIT)", "pause", "a low dialog keeps the keyboard's room under it while the keyboard is on its way, and gives it back if none came"],
  ["web/js/keyboard.js", "if (!kbUp) setTimeout(() => { if (dlgTyping === f && !kbUp) { box._typeWaited = true; $(\"dlg\")._kbp = 0; dlgGlide(); } }, KB_WAIT)", "pause", "a dialog being typed in waits for the keyboard to take its space before it goes under the top bar"],
  ["web/js/keyboard.js", "go = () => setTimeout(() => { if (typing === t) typingDrop(); }, 0)", "task", "a lifted text box drops after the click of its own + button has run"],
  ["web/js/keyboard.js", "const go = () => setTimeout(() => { // (after the click)", "task", "a dialog's lifted text field decides after the click of the press that took its keyboard"],
  ["web/js/list-captions.js", "setTimeout(() => { if (!box.classList.contains(\"capdlg\")) capUnpin(); }, DLG_CLOSE_MS + 40)", "motion", "Customize captions lets go of its pinned top once it has shrunk back into its card"],
  ["web/js/keyboard.js", "setTimeout(() => { if (dlgTyping === f) dlgTypeDrop(true); }, DLG_CLOSE_MS + 40)", "motion", "a closed dialog clears its lift once it has shrunk back into its box"],
  ["web/js/keyboard.js", "{ once: true, capture: true }); setTimeout(go, 700)", "net", "a press on the + button whose click never comes still drops the lifted box"],
  ["web/js/press.js", "press.peek = setTimeout(", "pause", "a hold on the preview selects its row after a moment"],
  ["web/js/press.js", "scrollRowIntoView(k, true), o ? 300 : 0)", "pause", "after the list has opened the row's group"],
  ["web/js/press.js", "press.t = setTimeout(", "pause", "the long press (LONG)"],
  ["web/js/press.js", "scrollRowIntoView(k, true), 30)", "pause", "after the long press toggled the row"],
  ["web/js/press.js", "setTimeout(end, PRESS_LEAD)", "pause", "no press looks until a touch has stayed still a moment"],
  ["web/js/press.js", "setTimeout(go, 60); setTimeout(go, 400)", "pause", "a title slides once the layout has settled"],
  ["web/js/press.js", "st.hold = setTimeout(", "pause", "a hold picks a tab up to move it"],
  ["web/js/press.js", "tabDrag.justDragged = false; }, 300); }", "pause", "the click that ends a drag is not a tap"],
  ["web/js/press.js", "store.save(); tabDrag.justDragged = true; setTimeout(", "pause", "the click that ends a drag is not a tap"],
  ["web/js/press.js", "editOnClick = null; }, 600)", "pause", "a second tap within the double-tap time edits"],
  ["web/js/press.js", "setTimeout(() => document.addEventListener(\"pointerdown\", vEdit", "task", "after the tap that opened the editor"],
  ["web/js/stories/fullscreen.js", "Object.assign(el.style, saved), 950)", "motion", "the attention ring's 950 ms animation, then its styles go back"],
  ["web/js/stories/fullscreen.js", "if (!e.matches(NEW_SEL)) setTimeout(() => flash7(e), NEW_FLASH_MS)", "pause", "a new part flashes once it has appeared"],
  ["web/js/stories/fullscreen.js", "forEach(e => setTimeout(() => flash7(e), NEW_FLASH_MS))", "pause", "a new part flashes once it has appeared"],
  ["web/js/tutorial.js", "setTimeout(() => runTutorial(id), 400)", "pause", "the tutorial starts after the page has appeared"],
  ["web/js/tutorial.js", "demo._morphT = setTimeout(", "motion", "the morph's ms, then the demo's held height goes"],
  ["web/js/boot.js", "setInterval(tick, 30000)", "pause", "the preview's clock, every 30 s"],
  ["web/js/demos/engine.js", "n.style.opacity = \"0\"; setTimeout(", "motion", "a demo's note fades out, then goes"],
  ["web/js/demos/engine.js", "d.style.opacity = \"0\"; setTimeout(", "motion", "a demo's note fades out, then goes"],
  ["web/js/interactions.js", "if (on) guideT = setTimeout(() => guideLock(false), GUIDE_MAX)", "pause", "the uninterruptible way back after Take me ends at the latest after GUIDE_MAX"],
  ["web/js/select.js", "setTimeout(() => guideLock(false), 700)", "motion", "the way back's centring glide (620 ms, then settling), then input is let through again"],
  ["web/js/select.js", "const t2 = setTimeout(", "motion", "a ghost's fade, then its classes go"],
  ["web/js/select.js", "ctl.focus({ preventScroll: true }), 250)", "pause", "focus after the row has scrolled in"],
  ["web/js/select.js", "setTimeout(done, SIZE_MS + 20)", "motion", "the size change, then done"],
  ["web/js/select.js", "flashStage(e); }); }, SIZE_MS + 60)", "motion", "a part shown again unfolds, then it flashes"],
  ["web/js/select.js", "els.forEach(e => sizeAnim(e, false)); setTimeout(", "pause", "the size change starts after its wait"],
  ["web/js/select.js", "setTimeout(() => [\"wheel\", \"touchstart\", \"pointerdown\"]", "task", "after the tap or key that made the change"],
  ["web/js/select.js", "setTimeout(() => goToSetting(back.key", "pause", "back to the setting after the screen changed"],
  ["web/js/select.js", "me.timer = setTimeout(", "pause", "the scroll to a row waits for the list to be drawn"],
  ["web/js/select.js", "after && setTimeout(() => { if (!switching && section === id) after(); }, 120)", "pause", "after the scroll has landed"],
  ["web/js/layout.js", "setTimeout(glassSlowWarn, 450)", "pause", "the warning after the toggle's thumb has moved"],
  ["web/js/layout.js", "setTimeout(glassSlowWarn, 1500)", "pause", "the warning after the dialog open now"],
  ["web/js/layout.js", "setTimeout(liquidSoon, 420)", "motion", "the glass lenses again once a class change's transitions are over"],
  ["web/js/layout.js", "setTimeout(liquidSoon, 40)", "pause", "a menu or dialog's lens once it shows"],
  ["web/js/interactions.js", "$(\"snack\").classList.remove(\"show\"), 3200)", "pause", "how long a message stays"],
  ["web/js/interactions.js", "e._flashT = setTimeout(", "motion", "a flash's CSS animation, then its class goes"],
  ["web/js/interactions.js", "el._attnT = setTimeout(", "motion", "the row's attention animation, then its class goes"],
  ["web/js/interactions.js", "setTimeout(eatEnd, 400)", "pause", "the click right after a drag is eaten, for a moment"],
  ["web/js/list.js", "pickLater = setTimeout(paintPickerLater, pickLeaving ? 900 : PICK_QUIET)", "pause", "the menu is drawn later while it is away"],
  ["web/js/list.js", "pickLater = setTimeout(paintPickerLater, 300)", "pause", "the unseen menu waits until the screen has grown out of its card"],
  ["web/js/list-glide.js", "setTimeout(() => afterGlides(fn, t0), 80)", "pause", "a redraw from the app waits until the controls' glides have landed"],
  ["web/js/list-menu.js", "pickDrag = { card, id: e.pointerId, x: e.clientX, y: e.clientY, cx: e.clientX, cy: e.clientY, on: false, raf: 0, t: setTimeout(", "pause", "a hold picks a card up to move it"],
  ["web/js/list-menu.js", "pickSuppress = false; }, 50)", "pause", "the click that ends a card's move is not a tap"],
  ["web/js/list-menu.js", "setTimeout(fitMenu, 700); setTimeout(fitMenu, 1600)", "pause", "the menu fits again once late styles and fonts are in"],
  ["web/js/list-menu.js", "forEach(ms => setTimeout(ring, ms))", "net", "the rings follow the motion; a.onfinish is the signal"],
  ["web/js/list-dialogs.js", "setTimeout(() => { closeDialog(); ensureMod();", "pause", "the choice shows as picked before the dialog closes"],
  ["web/js/stage-glass.js", "bendRest = setTimeout(bendAll, 90, true)", "pause", "a glass being resized gets its own lens once its size stands still"],
  ["web/js/list-pin.js", "p.t = setTimeout(go, wait)", "pause", "the switch just turned on is seen before its card slides away"],
  ["web/js/list-dialogs.js", "setTimeout(() => ta.focus(), 60)", "pause", "focus once the dialog shows"],
  ["web/js/list-dialogs.js", "pickT = setTimeout(save, 140)", "pause", "a single choice shows as picked before Morphe's pick list closes"],
  ["web/js/list-render.js", "new Promise(r => setTimeout(r, ULK_MS))", "motion", "a relock's doors meet (ULK_MS at most), then its sub-settings fold"],
  ["web/js/list-render.js", "relockRedraw = setTimeout(", "motion", "the locks close over sub-settings that locked again (ULK_MS), then the list is drawn without them"],
  ["web/js/list-render.js", "relockRedraw = setTimeout(relockDraw, 80, t0)", "pause", "that redraw waits until a glide or a fold started meanwhile has ended"],
  ["web/js/list-render.js", "if (relockFx(r)) { setTimeout(", "motion", "a card that locks again closes its lock (ULK_MS), then folds away"],
  ["web/js/list-dialogs.js", "URL.revokeObjectURL(a.href), 1000)", "pause", "after the download has started"],
  ["web/js/list-render.js", "setTimeout(() => { const cur = list.querySelector(`[data-row=\"${grp}\"] .kidbtn`)", "motion", "the group's closing, then its button is drawn again"],
  ["web/js/list-render.js", "setTimeout(() => { if (kin.isConnected", "motion", "the group's closing, then its rows are drawn again"],
  ["web/js/list-render.js", "setTimeout(() => r.classList.add(\"hide\"), 300)", "motion", "a row hides after its fade"],
  ["web/js/list-glide.js", "fitOpts._t = setTimeout(", "pause", "after resizing stops"],
  ["web/js/list-glide.js", "row.classList.remove(\"unlock\"), ULK_MS - el)", "motion", "the unlock animation's rest, then its class goes"],
  ["web/js/list-glide.js", "setTimeout(() => { lockClosed(host, u)", "motion", "the unlock animation's rest, then the lock closes"],
  ["web/js/list-glide.js", "setTimeout(once, 700)", "net", "the moving rows' finished promises are the signal"],
  ["web/js/list-search.js", "setTimeout(() => { $(\"q\").focus()", "pause", "focus once search shows"],
  ["web/js/list-popups.js", "dlgFocusT = setTimeout(", "pause", "focus once the dialog shows"],
  ["web/js/list-popups.js", "setTimeout(() => { setBaseline({ ...state })", "pause", "the web demo's restart takes a moment"],
  ["web/js/list-popups.js", "(demo: the editor reopens)`), 350)", "pause", "the web demo's message after the dialog"],
  ["web/js/list-changes.js", "setTimeout(() => { // (the unlocked setting shows in the popup a moment first)", "pause", "the unlocked setting shows before the dialog closes"],
  ["web/js/list-changes.js", "setTimeout(() => { if ($(\"dlg\").classList.contains(\"open\")) return; if (pickerOpen", "pause", "a cancelled change is told after the tap that left the card has done its own work"],
  ["web/js/list-changes.js", "setTimeout(() => { // (once the popup has shrunk away)", "motion", "the list takes the unlock once the popup has shrunk away (DLG_CLOSE_MS)"],
  ["web/js/liquid.js", "lqWait = { ...p, axis: kind.name === \"tabs\" ? \"x\" : \"y\", t: setTimeout(", "pause", "a finger on a toggle or pills waits TAP_SLOP_MS (Android's tap timeout) before the glass shows, so a scroll never wakes it"],
  ["web/js/slider-glass.js", "w.t = setTimeout(", "pause", "a finger on a slider waits KNOB_WAIT before its glass shows, so a scroll of the pop-up never wakes it"],
  ["web/js/liquid.js", "liquidWarmT = setTimeout(", "pause", "work ahead looks again a moment later while something on screen still moves"],
  ["web/js/list-changes.js", "setTimeout(barCheck, 360)", "pause", "the top bar checks again once a fling has slowed"],
  ["app/app-post.js", "const backFromAction = () => { if (!actionRan || document.hidden) return; actionRan = false; setTimeout(window.morpheReloadValues, 60); setTimeout(window.morpheReloadValues, 900); }", "pause", "Morphe saves what was picked on its own screen a moment after the editor is back"],
  ["app/app-post.js", "if (peek === p && nav.is(\"landed\")) peekOver(); }, 80)", "pause", "a lifted finger's click comes first; without one the menu takes over"],
  ["app/app-post.js", "if (on) { restT = setTimeout(", "pause", "a comparison behind the menu stops once the menu has covered it"],
  ["app/app-post.js", "lookT = setTimeout(", "pause", "the menu tells its look once it has rested for 0.15 s"],
  ["app/app-post.js", "if (trial || stillMoving() || pin && (pin.off || pin.k !== 1)) return setTimeout(", "pause", "drawing ahead looks again a moment later while something on screen still moves"],
  ["web/js/rehearse.js", "const pause = ms => new Promise(", "pause", "each step of the unseen run-through stands as long as the motion it shows"],
  ["app/app-post.js", "const mine = readyT = setTimeout(", "pause", "the next screens are drawn ahead once no finger has touched the page for a moment"],
  ["app/app-post.js", "setTimeout(() => window.morpheEnter(), 600)", "pause", "an older app never calls morpheEnter"],
  ["app/app-post.js", "if (first) setTimeout(() => { first.focus()", "pause", "focus once the dialog shows"],
  ["app/app-post.js", "setTimeout(window.morpheReloadValues, 60)", "pause", "after the app has saved what its own row changed"],
  ["app/app-post.js", "p.timer = setTimeout(over, still ? 0 : ms + 150)", "net", "the slide's transitionend is the signal"],
  ["app/app-post.js", "setTimeout(function queueHiddenDraw()", "pause", "the screen behind the menu is drawn after the editor has faded in"],
  ["app/app-post.js", "setTimeout(ext.simAnswer, SIM_ANSWER_MS)", "pause", "the App view in the preview answers like Morphe, a moment after a change"],
  ["app/app-post.js", "simDue = setTimeout(() => { simDue = 0; ext.simAnswer(); }, SIM_ANSWER_MS)", "pause", "a value set without a save gets the simulated answer a moment later too"],
  ["app/app-pre.js", "setTimeout(() => ext.simSeed && ext.simSeed(), 0)", "task", "the simulated answer is seeded once the values are loaded"],
  ["app/app-pre.js", "quietT = setTimeout(", "pause", "the trace goes to the log once things are still"],
  ["app/app-pre.js", "burst.end = setTimeout(", "pause", "a scroll burst ends after 140 ms without scrolling"],
  ["web/js/list.js", "setTimeout(() => { growArm = 0; }, 0)", "task", "a card's tap arms the first-page draw for the draw in this task only"],
  ["web/js/list.js", "setTimeout(() => { if (growHeld === els) growRelease(); }, 2000)", "net", "the parts below a new screen's first page are drawn at the latest then, if the growth's end never came"],
  ["web/js/select.js", "if (m) setTimeout(() => snack(esc(m)), 0)", "task", "Morphe's taken-value message shows after the change's own redraw"],
];

const files = [];
const walk = d => { for (const e of fs.readdirSync(d, { withFileTypes: true })) { const p = path.join(d, e.name); if (e.isDirectory()) walk(p); else if (e.name.endsWith(".js")) files.push(p); } };
walk(path.join(VE, "web", "js"));
for (const f of fs.readdirSync(path.join(VE, "app"))) if (f.endsWith(".js")) files.push(path.join(VE, "app", f));
const bad = [], used = new Set(), kinds = {};
for (const p of files) {
  const f = path.relative(VE, p).split(path.sep).join("/");
  if (f === "web/js/motion.js") continue; // the lifetimes and the nets themselves
  fs.readFileSync(p, "utf8").split(/\r?\n/).forEach((l, i) => {
    const n = (l.match(/\bset(?:Timeout|Interval)\(/g) || []).length;
    if (!n) return;
    const hits = LISTED.filter(([lf, piece]) => lf === f && l.includes(piece));
    // a line with two timers needs both listed, or one entry whose piece holds both
    const covered = hits.reduce((s, [, piece]) => s + Math.max(1, (piece.match(/\bset(?:Timeout|Interval)\(/g) || []).length), 0);
    hits.forEach(h => { used.add(h); kinds[h[2]] = (kinds[h[2]] || 0) + 1; });
    if (covered < n) bad.push(`${f}:${i + 1}: a timer that is not listed in tools/esm/waits.js (wait for the motion with motion.done or motion.transition, put a story's timer on its clock track, or list a deliberate pause there)`);
  });
}
for (const e of LISTED) if (!used.has(e)) bad.push(`tools/esm/waits.js: ${e[0]} has no line with "${e[1]}" any more (remove the entry)`);
if (bad.length) { console.log(bad.join("\n")); process.exit(1); }
console.log(`waits: ${LISTED.length} plain timers, each listed (${Object.entries(kinds).map(([k, v]) => v + " " + k).join(", ")})`);
