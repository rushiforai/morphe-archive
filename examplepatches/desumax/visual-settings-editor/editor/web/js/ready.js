"use strict";
// Screens drawn ahead (Dec 23).
// A card's tap built its screen from nothing: every card's markup, its fitting and several layouts of the list, over
// half of the time between the finger and the first moving frame. The screens a tap can open are drawn while the page
// rests instead (readyDraw, app-post.js getReady), out of sight and by the same renderStage and renderList, and the tap
// only puts the finished parts in place (readyTake). A screen is used once, and only if nothing it was drawn from has
// changed since (readySig, and the settings and locks read while it was drawn: readyValid); else it is drawn in the tap as before.
import "./list-pin.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose, ext } from "./env.js";
import { $ } from "./dom.js";
import {
  design,
  ghosts,
  grouped,
  mode,
  noteReads,
  prefValues,
  section,
  selected,
  setSection,
  setSelected,
  tabOrder,
} from "./core.js";
import { SCENES } from "./scenes/shared.js";
import { fading } from "./scenes/sections.js";
import { ytVersion } from "./stories/version.js";
import { MEMBERS } from "./demos/more.js";
import { growDrip, growState, growTake, listTake, setGrowArm } from "./list.js";
import { customOrder, groupOrder, morpheOrder, renderStage, stageHold, stageTake } from "./list-menu.js";
import { areasState } from "./list-fit.js";
import { collapsed, drawnState, folded, peekKid, peekPar, renderList, setPeekKid, setPeekPar } from "./list-render.js";
import { pinDrawn } from "./list-pin.js";
import { searching } from "./list-search.js";
import { borrowed } from "./list-changes.js";
import { device_, theme, uiScale, ytDark } from "./layout.js";
const ready = new Map(); // section -> { sig, list, stage: what holds its parts, state: what the list's files know of it }
let readyRoom = 0; // px: the height a screen is seen through, 0 when not known
addEventListener("resize", () => { readyRoom = 0; });
const readyClear = () => ready.clear();
const readySig = () => JSON.stringify([mode, design, theme, $("phone").dataset.gt, ytDark(), ytVersion, device_, uiScale,
  innerWidth, innerHeight, grouped, tabOrder, customOrder, morpheOrder, groupOrder, Object.entries(borrowed).map(([s, ks]) => [s, [...ks]]), [...collapsed], [...folded], document.fonts?.status]);
// (of: which settings each tab holds is worked out anew with no value changed, a tablet layout: buildMembers)
const readyValid = (r, sig = readySig()) => !!r && r.sig === sig && r.of === MEMBERS && r.reads.every(([k, v, lock]) => Object.is(prefValues[k], v) && ext.lockOf?.(k) === lock);
const listState = s => [areasState(s && s[0]), drawnState(s && s[1]), growState(s && s[2])];
// draws section id into a list and a preview of its own beside the real ones (first in the page, so $ finds them), then
// puts everything back as it was
function readyDraw(id) {
  const sig = readySig(); if (id === section || searching || stageHold || growDrip) return;
  ready.delete(id);
  const was = [section, selected, peekKid, peekPar], state = listState(), stick = $("stick"), hid = stick.hidden, bare = stick.classList.contains("noscene");
  const sc = $("scroller"), at = sc.scrollTop, unseen = [ghosts, fading].map(s => [...s]); // (hidden parts shown faintly on the real screen: renderStage forgets them)
  const [stage, list] = ["stage", "list"].map(x => { const e = $(x), n = e.cloneNode(false); delete n.dataset.sec; delete n.dataset.view; e.before(n); return n; });
  const reads = new Set();
  try {
    noteReads(reads);
    setSection(id); setSelected(null); setPeekKid(null); setPeekPar(null);
    renderStage();
    setGrowArm(($("scroller").clientHeight || innerHeight) + stage.nextElementSibling.offsetHeight); // (as far as the first page, below both previews)
    renderList();
    noteReads(null);
    ready.set(id, { sig, of: MEMBERS, reads: [...reads].map(k => [k, prefValues[k], ext.lockOf?.(k)]), list, stage, state: listState() });
  } finally {
    noteReads(null);
    list.remove(); stage.remove(); stick.hidden = hid; stick.classList.toggle("noscene", bare);
    setSection(was[0]); setSelected(was[1]); setPeekKid(was[2]); setPeekPar(was[3]); listState(state);
    [ghosts, fading].forEach((s, i) => { s.clear(); unseen[i].forEach(k => s.add(k)); });
    if (sc.scrollTop !== at) sc.scrollTop = at; // (two lists for a moment, or no preview: the browser moved the one in view)
    readyRoom = sc.clientHeight; // (read here, or the next tap would lay out the screen behind the menu for it)
  }
}
// draws the first of these that is not there yet; false when all are
function readyNext(ids) {
  const sig = readySig(), id = ids.find(x => !readyValid(ready.get(x), sig));
  try { if (id) readyDraw(id); } catch { return false; } // (its tap draws it)
  return !!id;
}
// the screen drawn ahead takes its place; false when there is none, or it is out of date
function readyTake() {
  const r = ready.get(section); if (!r) return false;
  ready.delete(section);
  if (searching || stageHold || selected || $("list").dataset.view === section || !readyValid(r)) return false;
  if (SCENES[section] && SCENES[section]() !== r.stage._scene) return false;
  stageTake(r.stage); listTake(r.list); listState(r.state); growTake(); pinDrawn();
  return true;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ready, readyDraw, readyNext, readyRoom, readyTake };
expose({
  listState: () => listState,
  ready: () => ready,
  readyClear: () => readyClear,
  readyDraw: () => readyDraw,
  readyNext: () => readyNext,
  readyRoom: () => readyRoom,
  readySig: () => readySig,
  readyTake: () => readyTake,
  readyValid: () => readyValid,
}, { readyNext: v => (readyNext = v), readyRoom: v => (readyRoom = v) });
