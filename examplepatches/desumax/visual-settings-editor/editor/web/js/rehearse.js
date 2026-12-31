"use strict";
// First openings, rehearsed out of sight (Dec 24).
// The first time a look is drawn (a glass thumb, the unlock doors, a card growing open, a fold) the graphics side
// builds its drawing programs, 20 to 50 of them, in the middle of that very motion. Later showings find them ready, so
// after a fresh start every card, tab and dropdown stuttered on its first opening and never again. While the page
// rests, a copy of each screen drawn ahead (ready.js) is therefore shown once, too faint to see, and moves there as a
// tap would move it. A finger, a key or a call from the app takes the copy away at once (rehearseStop).
import "./ready.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { CAT, PREF, SECTIONS, design, prefValues, section } from "./core.js";
import { ORDER_KEYS } from "./btnorder.js";
import { SCENES } from "./scenes/shared.js";
import { SEL_ENTS, choiceDialog, colorPop, isColor, orderDialog, pickDialog, pickable } from "./list-dialogs.js";
import { BANDS, GLIDE_REDUCED, bandBody, foldFrames, foldPlan } from "./list-glide.js";
import { lockHost, lockLens, lockOpening } from "./list-lock.js";
import { ready, readyDraw } from "./ready.js";
import { setDlgOnClose } from "./list-popups.js";
import { CAP_FONT_CSS, captionDialog } from "./list-captions.js";
import { themeDialog } from "./list-theme.js";
import { liquidSoon, theme, ytDark } from "./layout.js";
import { liquidEnd, liquidKind, liquidSessions, liquidStart, liquidTier } from "./liquid.js";
import { knobPicture } from "./slider-glass.js";
const FAINT = ".004"; // (at 0 nothing is drawn at all)
// Characters the page's own font has not got: the browser loads the font of each script at its first one, in the middle
// of the motion that brings it (Flying comments on: 草, きれい, 진짜, 🔥). One of each kind the previews and stories show, and
// the languages of the long lists; then the fonts Customize captions offers.
const SCRIPTS = ["草", "き", "パ", "진", "تح", "पै", "🔥", "❄️", "✦", "𝗧",
  "ע", "ไ", "Ε", "Б", "ব", "த", "త", "ქ", "ភ", "ລ", "မ", "ස", "ગ", "ಕ", "മ", "አ"];
const rehearsed = new Set(); // what has been shown in this visit
let rehearsedLook = ""; // ...in this look: another design draws everything anew
let trial = null; // { box, s, did }: the copy on the page, the glass pressed in it, and what it shows
function rehearseStop() {
  const t = trial; if (!t) return; trial = null;
  t.did.forEach(x => rehearsed.delete(x)); // (cut short: once more at the next rest)
  if (t.s && liquidSessions.has(t.s)) liquidEnd(t.s);
  t.box.remove();
}
["pointerdown", "keydown", "click", "resize"].forEach(e => addEventListener(e, rehearseStop, { capture: true, passive: true }));
const pause = ms => new Promise(r => setTimeout(r, ms));
const nameless = box => box.querySelectorAll("*").forEach(e => { if (e.dataset.sw) e._sw = e.dataset.sw; for (const a of ["row", "k", "sw", "set", "tab"]) delete e.dataset[a]; }); // (no one looks a setting up here)
// a copy of screen id over the page, seen by nothing but the graphics side
function trialBox(id) {
  const r = ready.get(id), real = $("content"), box = document.querySelector(".editor").cloneNode(false), sc = $("scroller").cloneNode(false), ct = real.cloneNode(false);
  for (const c of real.children) ct.append(c.cloneNode(true));
  const put = (sel, e) => ct.querySelector(sel)?.replaceWith(e.cloneNode(true));
  if (r) { put("#list", r.list); put("#stage", r.stage); }
  [...ct.querySelectorAll("#list .unit")].slice(16).forEach(e => e.remove()); // (its first page is enough)
  nameless(ct);
  sc.append(ct); box.append(sc); box.inert = true; box.setAttribute("aria-hidden", "true"); box.classList.add("trial7"); box.style.opacity = FAINT;
  $("app").append(box);
  return box;
}
async function rehearse(id) {
  const t = trial = { box: trialBox(id), did: [] }, on = () => trial === t, list = t.box.querySelector("#list"), sc = t.box.firstElementChild, parts = [t.box.querySelector("#stage"), list];
  const look = e => { sc.scrollTop = Math.max(0, e.getBoundingClientRect().top - sc.getBoundingClientRect().top - sc.clientHeight / 2); }, once = what => !rehearsed.has(what) && rehearsed.add(what) && t.did.push(what);
  once(id);
  // a press of the glass on toggle sw, carried to its other end
  const press = sw => { const k = liquidTier() < 0 ? null : liquidKind(sw), s = t.s = k && liquidStart(sw, Object.assign(k, { find: () => sw })); if (s) { s.goneN = .5; s.tx = Math.abs(s.cx - s.minX) > 1 ? s.minX : Math.min(s.maxX, sw.clientWidth - s.mw / 2); } }; // (goneN: under the page's cards and out of a finger's reach, it would end at once, lqGone)
  const lift = () => { if (t.s) t.s.letGo = t.s.picked = true; };
  if (once("fonts")) for (const [x, font] of [...SCRIPTS.map(x => [x, ""]), ...Object.values(CAP_FONT_CSS).map(f => ["Aa", f])]) {
    const e = document.createElement("div"); e.style.cssText = "position:absolute;top:0;left:0;text-shadow:0 0 2px #000"; e.style.fontFamily = font; e.innerHTML = `${x} <b>${x}</b>`; t.box.append(e);
    await pause(30); if (!on()) return; e.remove();
  }
  // the tab changes: the glass on its name, its preview and its list slide in, and out again (base.css)
  const tabs = t.box.querySelector("#tabs"); if (tabs.offsetWidth && once("tabs")) { press(tabs); await pause(220); if (!on()) return; lift(); }
  parts.forEach(p => p.classList.add("swap-in")); await pause(340); if (!on()) return;
  parts.forEach(p => p.classList.replace("swap-in", "swap-out")); await pause(130); if (!on()) return;
  parts.forEach(p => p.classList.remove("swap-out"));
  // the first toggle with a closed group of settings is pressed, and the group opens
  const units = [...list.querySelectorAll(".unit")], u = units.find(u => u.querySelector(":scope > .kids:not(.open) .row.dis") && u.querySelector(".lt7"));
  if (u) {
    const kids = u.querySelector(":scope > .kids"); look(u); press(u.querySelector(".lt7"));
    // ... and the preview is drawn as the tap leaves it (Flying comments: a dozen comments, each a layer of its own)
    const k = u.querySelector(".lt7")._sw, was = prefValues[k];
    if (SCENES[id] && typeof was === "boolean") try { prefValues[k] = !was; parts[0].innerHTML = SCENES[id](); nameless(parts[0]); } finally { prefValues[k] = was; }
    u.querySelector(".row").classList.add("sel"); kids.querySelectorAll(".row.hide").forEach(x => x.classList.remove("hide", "dis")); kids.classList.add("open");
    await pause(220); if (!on()) return; lift();
    [...kids.querySelectorAll(".row")].slice(0, 6).forEach(x => { x.classList.add("unlock"); const h = lockHost(x); if (h) { h.querySelectorAll(".lk7").forEach(e => e.remove()); lockLens(h, lockOpening(h)); } });
    await pause(650); if (!on()) return;
  }
  // a toggle that is on goes off
  const off = [...list.querySelectorAll(".unit .lt7")].find(e => e.matches("[aria-checked=true], .on") && e.offsetWidth && !e.closest(".dis"));
  if (off && once("off")) { look(off.closest(".unit")); press(off); await pause(220); if (!on()) return; lift(); await pause(400); if (!on()) return; }
  // a pill of a row of pills is picked
  const pills = [...list.querySelectorAll(".ctl.optgrid")].find(e => e.offsetWidth && !e.closest(".dis"));
  if (pills && once("pills")) { look(pills); press(pills); await pause(220); if (!on()) return; lift(); await pause(400); if (!on()) return; }
  // a section folds: a card with an area's name in it, and cards of their own under a heading
  for (const what of ["area", "heading"]) {
    const h = [...list.querySelectorAll(BANDS)].find(h => h.matches(".shead") === (what === "area") && h.offsetHeight && bandBody(h).some(e => e.offsetHeight)), els = h && bandBody(h); if (!h || !once(what)) continue;
    look(h); const P = foldPlan(h, els, list, false), F = foldFrames(P, h, els, true), o = { duration: 300, fill: "both" };
    (P.box || P.last).animate(F.last, o); if (!P.box) { h.animate(F.band, o); els.forEach((e, i) => e.animate(F.cards[i], o)); }
    await pause(340); if (!on()) return;
  }
  // a pop-up opens
  if (once("pop")) {
    const d = $("dlg").cloneNode(false), b = $("dlgBox").cloneNode(false); d.append(b); d.classList.add("open");
    b.innerHTML = `<h2>Aa</h2><div class="chlist">${[0, 1, 2].map(i => `<button class="chopt" aria-selected="${!i}"><span>Aa</span></button>`).join("")}</div><div class="acts"><button class="dbtn tonal">Aa</button><button class="dbtn primary">Aa</button></div>`;
    t.box.append(d); b.animate([{ transform: "scale(.6)", opacity: 0 }, { transform: "none", opacity: 1 }], 200); await pause(260); if (!on()) return; d.remove();
  }
  // the screen goes back to the menu
  if (once("back")) { t.box.animate([{ transform: "none", boxShadow: "-6px 0 24px rgba(0,0,0,.45)" }, { transform: "translateX(100%)", boxShadow: "-6px 0 24px rgba(0,0,0,.18)" }], { duration: 260 }); await pause(270); if (!on()) return; }
  t.did = []; rehearseStop();
}
// The pop-ups themselves, one of each kind: the first one built its glass, its fonts, its layout and (Customize captions)
// the picture of its sliders' pill in the middle of growing open (Max, Dec 30). [its button in a list, the setting, what opens it,
// a part made on its own before it]
const POPS = {
  captions: ['[data-act="morphe_caption_appearance_editor"]', () => PREF.morphe_caption_appearance_editor && CAT?.captionEditor, () => captionDialog(), () => knobPicture()],
  theme: ['[data-act="morphe_theme_colors"]', () => PREF.morphe_theme_colors, () => themeDialog()],
  choice: ["[data-selbtn]", () => Object.keys(SEL_ENTS)[0], k => choiceDialog(k)],
  color: ["[data-color]", () => Object.keys(PREF).find(isColor), k => colorPop(k)],
  pick: ["[data-pickbtn]", () => Object.keys(PREF).find(pickable), k => pickDialog(k)],
  order: ["[data-ordbtn]", () => [...ORDER_KEYS].find(k => PREF[k]), k => orderDialog(k)],
};
const popIds = () => Object.keys(POPS).map(x => "pop-" + x);
async function rehearsePop(id) {
  const [, key, open, first] = POPS[id.slice(4)], real = $("dlg"), k = key(); rehearsed.add(id); if (!k || real.matches(".open, .closing")) return;
  const box = document.querySelector(".editor").cloneNode(false), d = real.cloneNode(false), b = $("dlgBox").cloneNode(false), t = trial = { box, did: [id] };
  box.inert = d.inert = true; box.setAttribute("aria-hidden", "true"); box.classList.add("trial7"); box.style.opacity = FAINT;
  if (first) { first(); await pause(30); if (trial !== t) return; }
  // (first in the page while it is drawn, so $ finds it and not the real one; what it would do when closed is dropped)
  d.append(b); real.before(d); try { open(k); } finally { setDlgOnClose(null); box.append(d); $("app").append(box); }
  liquidSoon(); b.animate([{ transform: "scale(.6)", opacity: FAINT }, { transform: "none", opacity: 1 }], 200); await pause(350); if (trial !== t) return;
  t.did = []; rehearseStop();
}
// shows the first screen that has not been shown yet, these first; false when all have. One only drawn to be shown here
// is not kept for a tap (readyClear would have them all drawn again after every change)
function rehearseNext(ids) {
  if (GLIDE_REDUCED.matches) return false;
  const look = [theme, $("phone").dataset.gt, ytDark(), design].join(); if (look !== rehearsedLook) { rehearsedLook = look; rehearsed.clear(); }
  const here = $("list").dataset.view === section, near = here ? Object.keys(POPS).filter(x => $("list").querySelector(POPS[x][0])).map(x => "pop-" + x) : [];
  const id = [here && section, ...near, ...ids, ...SECTIONS.map(s => s.id)].find(x => x && !rehearsed.has(x) && (here || x !== section)); if (!id) return false;
  if (id.startsWith("pop-")) { rehearsePop(id).catch(() => { if (trial) trial.did = []; rehearseStop(); }); return true; }
  const kept = id === section || ready.has(id); if (!kept) readyDraw(id);
  if (id === section || ready.has(id)) rehearse(id).catch(() => { if (trial) trial.did = []; rehearseStop(); }); else rehearsed.add(id); // (the search has begun, or the like)
  if (!kept) ready.delete(id);
  return true;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { popIds, rehearseNext, rehearseStop, trial };
expose({
  FAINT: () => FAINT,
  POPS: () => POPS,
  SCRIPTS: () => SCRIPTS,
  nameless: () => nameless,
  pause: () => pause,
  popIds: () => popIds,
  rehearse: () => rehearse,
  rehearseNext: () => rehearseNext,
  rehearsePop: () => rehearsePop,
  rehearseStop: () => rehearseStop,
  rehearsed: () => rehearsed,
  rehearsedLook: () => rehearsedLook,
  trial: () => trial,
  trialBox: () => trialBox,
}, { rehearseNext: v => (rehearseNext = v), rehearsedLook: v => (rehearsedLook = v), trial: v => (trial = v) });
