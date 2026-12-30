"use strict";
// Drawing the list: rows, shared cards, order by place in the preview, renderList, unlocking.
import "./list-fit.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, rowTexts, swapRowTexts } from "./dom.js";
import { cssNum } from "./motion.js";
import {
  A,
  CAT,
  I,
  LS_STATE,
  NEW_TAG,
  PREF,
  ROW_TOGGLES,
  SECTIONS,
  cleanBroken,
  cleanOf,
  defaults,
  design,
  esc,
  isHideKey,
  isNewKey,
  parentsOk,
  prefValues,
  rowOf,
  section,
  selected,
  shownTitle,
  state,
  stateWord,
  title,
  toggleHTML,
} from "./core.js";
import { LAYOUT, MISC_GROUP, NEXT_TO, RELATED, SAME_SLOT, SCREEN_TOP } from "./list-layout.js";
import { OFF_LIST } from "./stories/version.js";
import { inkOn, sbColor } from "./stories/sponsorblock.js";
import { MEMBERS } from "./demos/more.js";
import {
  DIRECT_PARENT,
  KIDS,
  PARENT_OF,
  kidVisible,
  mainSwitch,
  placeLabel,
  sectionOf,
  underMain,
} from "./stories/members.js";
import {
  cardOf,
  fitCards,
  fitLinesSoon,
  growRoom,
  growTrim,
  listNote,
  listQuiet,
  listSeen,
  paintList,
} from "./list.js";
import { DYN_SUMMARY, sumHtml, summaryFor } from "./list-words.js";
import {
  controlFor,
  fmtSum,
  inlineSwOf,
  isListBox,
  listItems,
  listNames,
  pickControl,
  wwToggle,
} from "./list-controls.js";
import { availKeys, blockerOf, borrowedParent, editorRuleUnmet, needText, partLine, shortNeed } from "./list-needs.js";
import { ACTION_ROWS, LINK_PAGES, NOTE_CARD, TAP_LINK, actionFor, isNote, linkFor, pickable } from "./list-dialogs.js";
import {
  AREA_BOX,
  AREA_OVER,
  AREA_WIDE,
  FAMILY,
  KIDWORD_MIN,
  PART_WORDS,
  areaCard,
  areaRowTitle,
  areaWordOf,
  compactWord,
  deepKidPill,
  dropWord,
  endWord,
  fitLines,
  gatherAreas,
  kidBtnHTML,
  kidLock,
  kidTitle,
  peeking,
  titleReflowAll,
  titleWords,
  withWord,
} from "./list-fit.js";
import {
  BAND_PILL,
  GLIDE_REDUCED,
  GLIDE_WAIT_MAX,
  ULK_MS,
  applyFolds,
  bandAttrs,
  carryUnlocks,
  fitOpts,
  foldAway,
  glidesBusy,
  hideLocked,
  holdsCard,
  isOut,
  lockedFromAfar,
  mergeZonePreview,
  offScreen,
  relockFx,
  shownHeads,
  syncGroups,
  syncHeads,
  toggleGlide,
  unlockBatch,
  unlockFx,
  unlocking,
} from "./list-glide.js";
import { stripUnlock, withLock } from "./list-lock.js";
import { pinDrawn } from "./list-pin.js";
import { readyClear } from "./ready.js";
import { renderSearch, searching } from "./list-search.js";
import { afterBusy, fitSums } from "./interactions.js";
import { SIZE_MS, sizeAnim, sizeSnap } from "./select.js";

// the title a row shows in the list: shortened in a two-column family, the family's word added to its parent
function rowTitle(k) {
  if (underMain(k)) return shownTitle(k);
  if (FAMILY[k]) return AREA_OVER[k] || areaRowTitle(k);
  if (AREA_WIDE[k] && areaWordOf(k)) return areaRowTitle(k); // (a box's full-width card: only the box's part word goes)
  const sw = SHARE_WORD[k], st = shownTitle(k); if (sw && endWord(st) === sw && (st.match(new RegExp(`\\b${sw}s?\\b`, "gi")) || []).length === 1) return dropWord(st, sw).trim() || st;
  // a sub-setting Morphe titles like the switch it sits under ("Library / You bottom menu filter" twice, once
  // as "Enable ..."): it holds what the switch filters, so it is called that (titles repeated)
  const up = DIRECT_PARENT[k]; if (up && !FAMILY[up] && shownTitle(up) === shownTitle(k)) return listNames(k) ? "" : "Filter"; // the toggles under it need no title of their own (remove "Items")
  const pw = DIRECT_PARENT[k] && compactWord(DIRECT_PARENT[k]); if (pw) return dropWord(shownTitle(k), pw);
  const kt = kidTitle(k); if (kt) return kt; // (the word most of its group's titles end in, said by none of them)
  const w = compactWord(k); return w ? withWord(shownTitle(k), w) : shownTitle(k);
}
// A list sub-option with no title of its own (its switch's card names it, "Comments carousel filter"): its
// Reset sits under that switch's Off / On toggle instead of on a row of its own, sliding in while the
// toggle rises to keep the pair centred, in step with the drop-down, only while the switch is on and its
// drop-down open (.sreset in list.css, every such card)
const soleList = par => !underMain(par) && PREF[par] && PREF[par].type === "boolean" ? (KIDS[par] || []).find(x => isListBox(x) && DIRECT_PARENT[x] === par && !rowTitle(x)) : undefined;
const lresetHTML = (k, dis) => { const same = String(state[k] ?? "") === String(defaults[k] ?? "") || JSON.stringify(listItems(k)) === JSON.stringify(listItems(k, defaults[k])); return `<button class="resetbtn lreset" data-lreset="${k}" ${same || dis ? "disabled" : ""} title="Restore the default list" aria-label="Restore the default list">${I("reset")}Reset</button>`; };
// (pop: the settings of the pop-up the row is drawn in, borrowPopup. What locks one of them is a row of the same pop-up,
// so none is drawn locked there, and none leads anywhere: "it has a more button in this popup that does nothing")
function rowHTML(k, live, pop) {
  const p = PREF[k]; const a = A[k];
  const under = underMain(k), dis = !under && !parentsOk(k) && !(pop && pop.has(k)); // (under a tab's main switch: drawn as usable, greyed by markUnder)
  const isBool = p.type === "boolean";
  // an info row Morphe still stores a value for (a picked file, a channel whitelist) keeps its editor
  // (Morphe draws these with its own slider, picker or list dialog; any one with a value type has an editor here)
  const editInfo = p.widget === "NonInteractivePreference" && !!p.type && p.type !== "screen";
  const info = !editInfo && (!p.type || p.type === "screen" || p.widget === "NonInteractivePreference" || p.widget === "IntentPreference");
  let right = "", ctl = "";
  const swHTML = () => `<button class="sw" role="switch" data-sw="${k}" aria-checked="${!!state[k]}" aria-label="${esc(shownTitle(k))}"></button>`;
  if (OFF_LIST.has(k)) { right = `<button class="sw" role="switch" data-sw="${k}" aria-checked="${String(state[k]) !== "off"}" aria-label="${esc(shownTitle(k))}"></button>`; ctl = controlFor(k); }
  else if (pickable(k)) ctl = pickControl(k, dis ? "disabled" : ""); // (one of Morphe's pick lists, list-dialogs.js pickDialog)
  else if (isBool && design === "clean" && cleanOf(k)) right = toggleHTML(k);
  else if (isBool) right = swHTML(); // the Morphe design, and a setting the Clean design can't read: a switch
  else if (info && ACTION_ROWS[k]) right = actionFor(k); // a compact pill on the right, where the toggles sit
  else if (live && a.kind !== "scenario") ctl = controlFor(k);
  else if (!info) ctl = controlFor(k);
  else ctl = linkFor(k);
  if (ROW_TOGGLES[k]) { ctl = ""; right = wwToggle(k); }
  // A list setting (speeds, filter words): the chips are the control, so nothing sits on the right and
  // they get the card's full width. Its Reset is a small pill beside the title, greyed out like the
  // screen's Reset until the list differs from Morphe's own (it asks before restoring).
  // locked: the control is greyed out under a cover that shows only the gold lock; when the
  // setting unlocks, the lock breaks and the cover opens from the middle to both ends (unlockFx)
  if (dis) { if (right) right = withLock(right); else if (ctl) ctl = withLock(ctl); }
  let lreset = "";
  const sole = !info && isListBox(k) && DIRECT_PARENT[k] && soleList(DIRECT_PARENT[k]) === k;
  if (!info && isListBox(k)) { right = ""; if (!sole) lreset = lresetHTML(k, dis); }
  const lk = right && soleList(k); if (lk) right += `<div class="sreset"><div>${lresetHTML(lk, !parentsOk(lk))}</div></div>`;
  const note = isNote(k);
  const cls = note ? ["row", "note", live ? "live" : "fallback"] : ["row", live ? "live" : "fallback"];
  if (sole) cls.push("lsole");
  if (under) cls.push("under"); else if (k === mainSwitch()) cls.push("mainsw");
  if (selected === k) cls.push("sel");
  if (dis) cls.push("dis");
  if (dis && relockQuiet.has(k)) cls.push("closing"); // (its lock still closing: holdRelocks)
  if (PARENT_OF[k] && !under) { if (peeking(k)) cls.push("peek"); else if (!kidVisible(k) && !relockHeld(k)) cls.push("hide"); }
  if (live && (a.kind === "vis" || a.kind === "overlay") && isHideKey(k) === !!state[k]) cls.push("offstate");
  let sum = info ? (fmtSum(k, String(p.summary || (DYN_SUMMARY[k] ? DYN_SUMMARY[k]() : ""))).replace(LINK_PAGES[k] ? TAP_LINK : /\s*Tap here to open \S+\s*$/, "") || (p.type === "screen" ? "Opens a sub-screen in Morphe settings" : "")) : summaryFor(k); // (no "Information" filler: Dec 11, Max: "pointless?") // the link has its own button (linkFor)
  if (sbColor(k) && sum === SB_SUM) sum = ""; // (said once over the categories: SB_SAYS)
  const more = under && underNeed.get(k); // (what else it needs)
  const blk = dis ? blockerOf(k) : null;
  const bp = dis || pop ? null : borrowedParent(k);
  // a lock on one of YouTube's own settings leads there too ("there's no button to take the user to the
  // correct setting"): in the app it opens YouTube's settings, elsewhere it says where the setting is (press.js)
  const ytLock = dis && !blk ? editorRuleUnmet(k) : null;
  const quiet = dis && relockQuiet.has(k); // (its lock still closing: holdRelocks)
  const goto = quiet ? "" : more && more.away ? `<button class="goto" data-goto="${k}">Take me ${I("arrow")}</button>` : ytLock && ytLock.yt ? `<button class="goto" data-ytgo="${k}" title="${esc(ytLock.need)}">Take me ${I("arrow")}</button>`
    // ("Take me" wherever the setting that unlocks it is: Dec 11, Max: "I like take me better because it's shorter")
    : blk && !groupLocked(k) ? `<button class="goto" data-goto="${k}">Take me ${I("arrow")}</button>`
    : bp ? `<button class="goto more" data-more="${k}" data-target="${bp}" title="${esc(shownTitle(bp))}">More ${I("arrow")}</button>` : "";
  // locked: a short line under the title and description (the full reason is its tooltip). It sat between the locked
  // control and Take me and made the card tall (Dec 11, Max: "moving the orange/yellow sentence to under the
  // title/description ... to recover excessive vertical space on the setting pill"). None on a sub-setting that its
  // group's notice already explains (groupLocked).
  const need = more ? `<div class="need3" title="${esc(more.text.replace(/<[^>]*>/g, ""))}">${more.short}</div>` : dis && !quiet && !groupLocked(k) ? `<div class="need3" title="${esc(needText(k).replace(/<[^>]*>/g, ""))}">${shortNeed(k)}</div>` : "";
  const tags = isNewKey(k) ? NEW_TAG : "";
  const ownKids = !under && k !== mainSwitch() && KIDS[k], kids = ownKids ? ownKids.filter(x => kidVisible(x) || (x === peekKid && peekPar !== k)).length : 0;
  const kidbtn = kids ? `<button class="kidbtn" data-kidtoggle="${k}" aria-expanded="${!collapsed.has(k)}" aria-label="${kids} sub-options">${kids}${I("expand")}</button>`
    : ownKids ? kidLock(k, ownKids.length)
    : under || k === mainSwitch() ? "" : deepKidPill(k); // same footprint as the open/close button, so the card never changes width
  const over = overOf(k) ? `<div class="over">${esc(overOf(k))}</div>` : "";
  // (a locked card shows its lock once, on its control's cover; only a card with no control to cover keeps it beside
  // the title. two locks on Resolution on Quality button were redundant)
  const segCol = sbColor(k); if (segCol) cls.push("segcol");
  return `<div class="${cls.join(" ")}" data-row="${k}" data-k="${k}" tabindex="0"${segCol ? ` style="--seg-col:${segCol};--seg-ink:${inkOn(segCol)}"` : ""}>
    <div class="txt">${over}${lreset ? '<div class="ttlrow">' : ""}<div class="ttl">${note ? I("info", "noteico") : ""}${ttlHTML(rowTitle(k), (dis && !right && !ctl ? I("lock", "lk") : "") + tags + kidbtn)}</div>${lreset ? lreset + "</div>" : ""}
      ${sum ? `<div class="sum">${sumHtml(sum)}</div>` : ""}${need}${partLine(k)}${ctl}</div>${right || goto ? `<div class="side">${right}${goto}</div>` : ""}</div>`;
}
// "Hide in comments" alone does not say what is hidden: the row carries its Morphe sub-screen's title
// ("Filter bar") above its own. Rows of one such family that end up next to each other share one card
// with that title once (five small "Filter bar" titles in a row were redundant). Any family
// Morphe groups this way gets it (shareCards), wherever its rows land; a lone row keeps its small title.
// Rows Morphe tells apart only by the category heading above them ("Hide videos in Home" under Blocklist and
// again under Warnlist: titles repeated) carry that heading the same way.
// (asked for every card drawn and it read every setting each time: worked out once for the catalogue)
let titleTwins = null, titleTwinsOf = null;
const twinTitled = k => {
  if (titleTwinsOf !== PREF) {
    titleTwinsOf = PREF; titleTwins = new Set(); const by = {};
    for (const [q, p] of Object.entries(PREF)) if (p.categoryTitle) (by[JSON.stringify([p.screen, p.subScreen, p.title])] ||= []).push(q);
    for (const ks of Object.values(by)) if (new Set(ks.map(q => PREF[q].categoryTitle)).size > 1) ks.forEach(q => titleTwins.add(q));
  }
  return titleTwins.has(k);
};
// (Shorts' "Hide in Home feed & related videos" sits in Feed > Home, away from the other Shorts places: it says "Shorts")
const OVER_AWAY = { morphe_hide_shorts_home: "Shorts", morphe_liquid_glass_navigation_bar: "Liquid glass", morphe_liquid_glass_miniplayer: "Liquid glass" };
// SponsorBlock's categories all said "What SponsorBlock does with this kind of segment": once, over the first (Dec 11, Max, UX review)
const SB_SUM = "What SponsorBlock does with this kind of segment", SB_SAYS = "What SponsorBlock does with each kind of segment";
// Locked sub-settings say what unlocks them once, at the top of their group, when that is the card right above them
// (Dec 11, Max, UX review, approved: "one notice instead of one per row"; 26 rows of Flying comments each said
// Needs "Niconico comments" On with its own Take me): "These 26 settings need Niconico comments On" with a button that
// turns it on. Their rows keep their grey look and lock and lose the line and the button. Rows locked by something
// else (another setting, another tab) keep their own line.
const GROUP_MIN = 2;
const parentNeed = k => { const P = PARENT_OF[k]; if (!P || PREF[P]?.type !== "boolean") return null; return (PREF[k].parents || []).find(x => x.key === P) || { key: P, mode: "" }; }; // (a Morphe availability rule names it too: DeepL API key)
// (and only while that setting is not yet as they need it: a notice never asks to turn on what is on, whatever else locks them, Dec 28)
const lockedByParent = k => { if (!PREF[k] || parentsOk(k)) return false; const n = parentNeed(k); return !!n && !!state[n.key] === (n.mode === "not") && blockerOf(k) === n.key; };
// (and their notice is only there where the setting that unlocks them is: the New tab lists Discord's new settings
// without Discord Rich Presence, and they had neither line nor button, Dec 27)
const listsKey = k => [...MEMBERS[section].live, ...MEMBERS[section].misc].includes(k);
const groupLocked = k => lockedByParent(k) && listsKey(PARENT_OF[k]) && KIDS[PARENT_OF[k]].filter(lockedByParent).length >= GROUP_MIN;
function groupNotice(par, order) {
  const ks = order.filter(x => PARENT_OF[x] === par && groupLocked(x)); if (!ks.length) return "";
  // (a lock still closing on them, holdRelocks: the notice comes in once it has shut and the cards have folded, as a
  // card's own line does. Dec 11 17:09, Max: it spawned in the middle of the fold again)
  if (ks.some(x => relockQuiet.has(x))) return "";
  const shown = ks.filter(x => kidVisible(x) || peeking(x) || relockHeld(x)).length || ks.length, want = parentNeed(ks[0]).mode !== "not", word = stateWord(par, want);
  return `<div class="kidnote" data-kidnote="${par}">${I("lock", "kidnote-ico")}<span class="kidnote-t">${shown === 1 ? "This setting needs" : `These ${shown} settings need`} <b>${esc(shownTitle(par))}</b> ${esc(word)}</span><button class="kidnote-go" data-turnon="${par}" data-want="${want ? 1 : 0}">${word === "On" ? "Turn on" : word === "Off" ? "Turn off" : "Set to " + esc(word)}</button></div>`;
}
// Rows of two Morphe sub-screens with the same title on one editor screen ("Hide Create button" in Navigation bar
// and again in Toolbar: "I don't understand") carry their sub-screen's title, so each says which bar
// (compared by the title the row shows, so "Show Search button" and "Hide Search button" count as one; a row
// whose title already names its sub-screen needs no caption; worked out once per design)
let subTwins = null, subTwinsOf = "";
const subTwin = k => {
  if (!subTwins || subTwinsOf !== design) {
    subTwinsOf = design; subTwins = new Set(); const by = {};
    for (const q of Object.keys(PREF)) { const p = PREF[q]; if (!p.subScreen || !p.subScreenTitle || FAMILY[q]) continue; const id = p.screen + "|" + rowTitle(q).toLowerCase(); (by[id] = by[id] || []).push(q); }
    for (const ks of Object.values(by)) if (new Set(ks.map(q => PREF[q].subScreen)).size > 1) ks.forEach(q => { if (!rowTitle(q).toLowerCase().includes(PREF[q].subScreenTitle.toLowerCase())) subTwins.add(q); });
  }
  return subTwins.has(k);
};
// A title that only names a place ("Home", "Subscriptions", "Search results", "Channel pages" under Unwatched videos) says
// nowhere what it does there: Morphe tells it by the heading above it ("Show the toggle and filter on"), and the card
// carries that heading over its title, where the On / Off read clear ("this setting card title is just 'Home' with no
// explanation ... we are removing context and the user can't understand well what off or on mean", Max, Dec 10)
const PLACE_WORDS = /^(?:(?:the|in|on|and|&|,|tab|tabs|page|pages|feed|feeds|results?|videos?|related|home|subscriptions?|search(?=\s+results)|channels?|library|you|player|shorts|comments|posts|playlists?|watch|history|explore|trending|notifications|recommendations|live|music|movies|gaming|news|sports)\s*)+$/i;
const barePlace = t => !!t && PLACE_WORDS.test(String(t).trim());
const placeContext = k => barePlace(shownTitle(k)) && PREF[k] ? PREF[k].categoryTitle || PREF[k].subScreenTitle || "" : "";
const overRaw = k => OVER_AWAY[k] || (/^(hide|show) in /i.test(title(k)) && PREF[k] && PREF[k].subScreenTitle ? PREF[k].subScreenTitle : twinTitled(k) ? PREF[k].categoryTitle : subTwin(k) ? PREF[k].subScreenTitle : placeContext(k));
// The line over a title says where a setting acts when another card has the same title ("Toolbar" over Toolbar's
// Notifications button). A card inside a parent of that very name doesn't repeat it ("Navigation bar"
// over Notifications button and Settings button, under the Navigation bar card).
// (a title's place never changes while the editor is open: worked out once per design, not three times per card drawn)
const overMemo = new Map(); let overMemoOf = "";
const overOf = k => {
  if (overMemoOf !== design) { overMemoOf = design; overMemo.clear(); }
  let o = overMemo.get(k); if (o === undefined) overMemo.set(k, o = overFor(k));
  return o;
};
const overFor = k => { const o = overRaw(k); if (!o) return ""; for (let p = DIRECT_PARENT[k] || PARENT_OF[k], n = 0; p && n < 6; p = DIRECT_PARENT[p] || PARENT_OF[p], n++) if (shownTitle(p) === o || title(p) === o) return ""; return o; };
// A run of cards under one heading (shareCards) says the part word most of their titles end in once, as a card's
// sub-settings do (kidWord): "Home tab", "Subscriptions tab", "Search tab" under DeArrow thumbnails read Home,
// Subscriptions, Search (Max, Dec 9: the clean design drops a word repeated across a group). Worked out on the keys
// before they are drawn; anything that is not a key (a caption) ends a run, as in shareCards.
let SHARE_WORD = {};
function shareWords(list) {
  const ks = list.map(c => typeof c === "string" && PREF[c] ? c : null); ks.forEach(k => { if (k) delete SHARE_WORD[k]; });
  if (design !== "clean") return;
  for (let i = 0; i < ks.length;) {
    const o = ks[i] && overOf(ks[i]); let j = i + 1;
    if (o) while (j < ks.length && ks[j] && overOf(ks[j]) === o) j++;
    const run = ks.slice(i, j); i = j; if (run.length < KIDWORD_MIN) continue;
    const n = {}; run.forEach(k => { const w = endWord(shownTitle(k)); if (PART_WORDS.has(w)) n[w] = (n[w] || 0) + 1; });
    const [w, c] = Object.entries(n).sort((a, b) => b[1] - a[1])[0] || [];
    if (c >= KIDWORD_MIN) run.forEach(k => { SHARE_WORD[k] = w; });
  }
}
function shareCards(cards) {
  const keyOf = t => { const r = /^<div class="row[^"]*" data-row="([^"]+)"/.exec(t); return r ? r[1] : null; };
  const out = [];
  for (let i = 0; i < cards.length;) {
    const k = keyOf(cards[i]), o = k && overOf(k);
    let j = i + 1;
    if (o) while (j < cards.length && keyOf(cards[j]) && overOf(keyOf(cards[j])) === o) j++;
    if (j - i < 2) { out.push(cards[i]); i = j; continue; }
    const drop = `<div class="over">${esc(o)}</div>`;
    out.push(`<div class="shared" data-share="${esc(o)}"><div class="shead">${esc(o)}</div>${cards.slice(i, j).map(t => t.replace(drop, "")).join("")}</div>`);
    i = j;
  }
  return out;
}
// A "Disable X" card shown as "X" with Off | On keeps Morphe's description as written, with no
// "When Off:" lead-in (dropped on every such card).
// The last word of a title and the badges after it never wrap apart, so a sub-options pill can't end up alone on a line.
// (the pieces after the title stay with its last word; fitTitles may put them on a line of their own, .tico)
function ttlHTML(t, after) { if (!after) return esc(t); const i = t.lastIndexOf(" "); return `${esc(t.slice(0, i + 1))}<span class="nw">${esc(t.slice(i + 1))}<span class="tico">${after}</span></span>`; }

// Rows follow the order their components appear in the preview, top to bottom, left to right
// (doodle and top bar first). Settings without a component (scenarios) keep their order after them.
// Measured once per screen with every hidden component drawn, so toggling never reshuffles the list.
let posCache = { sec: null, pos: {} };
function stagePositions() {
  const st = $("stage");
  if (posCache.sec === section || st.dataset.sec !== section) return posCache.pos;
  const pos = {}, sr = st.getBoundingClientRect();
  st.classList.add("measure");
  const scroll = new Map();
  st.querySelectorAll("[data-k], [data-also]").forEach(e => {
    const k = e.dataset.k || (e.dataset.also || "").split(" ")[0], r = e.getBoundingClientRect(); if (!r.width && !r.height) return;
    let y = r.top - sr.top, x = r.left - sr.left;
    for (let q = e.parentElement; q && q !== st; q = q.parentElement) {
      if (!scroll.has(q)) scroll.set(q, [q.scrollTop, q.scrollLeft]);
      const delta = scroll.get(q); y += delta[0]; x += delta[1];
    }
    const v = Math.round(y / 14) * 10000 + Math.max(0, Math.round(x));
    if (pos[k] === undefined || v < pos[k]) pos[k] = v;
    if (e.dataset.also && e.dataset.k && (pos[e.dataset.k] === undefined || v < pos[e.dataset.k])) pos[e.dataset.k] = v;
  });
  st.classList.remove("measure");
  // a part drawn in another part's slot takes that slot's place in the list when it isn't drawn (SAME_SLOT, list-layout.js)
  for (const [k, like] of Object.entries(SAME_SLOT)) if (pos[k] === undefined && pos[like] !== undefined) pos[k] = pos[like] + 1;
  posCache = { sec: section, pos };
  return pos;
}
// pos: the preview's places, when already measured (planList)
function byPosition(keys, pos) {
  if (keys.length < 2) return keys.slice();
  if (pos === undefined) pos = stagePositions();
  const idx = new Map(keys.map((k, i) => [k, i]));
  const at = k => pos[k] !== undefined ? pos[k] : null;
  const placed = keys.filter(k => at(k) !== null).sort((a, b) => at(a) - at(b) || idx.get(a) - idx.get(b));
  const rest = placeDependents([placed], keys.filter(k => at(k) === null));
  return keepTogether([...placed, ...rest]);
}
// related settings together, in their RELATED order (list-layout.js)
function relate(list, rest) {
  for (const g of RELATED) {
    const ks = [...new Set(g.map(rowOf))].filter(k => !PARENT_OF[k] && (list.includes(k) || rest.includes(k))); if (ks.length < 2) continue;
    const at = Math.min(...ks.map(k => list.indexOf(k)).filter(i => i >= 0)), into = isFinite(at) ? list : rest;
    const where = isFinite(at) ? at : Math.min(...ks.map(k => rest.indexOf(k)));
    ks.forEach(k => [list, rest].forEach(l => { const i = l.indexOf(k); if (i >= 0) l.splice(i, 1); }));
    into.splice(where, 0, ...ks);
  }
}
// a setting right after the one it belongs with (NEXT_TO, list-layout.js)
function keepTogether(list) {
  for (const [k, after] of Object.entries(NEXT_TO)) {
    const i = list.indexOf(k); if (i < 0 || !list.includes(after)) continue;
    list.splice(i, 1); list.splice(list.indexOf(after) + 1, 0, k);
  }
  return list;
}
// A setting that only matters once another one is set up (Speed step needs a Speed swipe zone) and has
// nothing of its own in the preview goes right after the related settings: after the one that unlocks
// under the same condition and is most alike by name (Overlay timeout after the overlay settings), else
// after the setting it depends on. Not at the top or the bottom of the screen. One rule for every tab,
// the captioned ones and sub-options included.
// lists: the arrays the rows are placed into (changed in place); returns the rows with nothing related.
const condMemo = new Map(); // (compared for every pair of cards on a tab)
const condOf = k => { if (!PREF[k]) return "@"; let c = condMemo.get(k); if (c === undefined) condMemo.set(k, c = String(PREF[k].availability || "") + "|" + (PREF[k].parents || []).map(x => x.key + x.mode).join(",")); return c; }; // (an area box, "@area:<n>", is no setting)
const alike = (a, b) => { let n = 0; while (n < a.length && a[n] === b[n]) n++; return n; };
function placeDependents(lists, movable) {
  const rest = [];
  for (const k of movable) {
    if (!PREF[k]) { rest.push(k); continue; }
    const c = condOf(k); let at = null, best = -1;
    if (c !== "|") lists.forEach(l => l.forEach((x, i) => { if (x !== k && condOf(x) === c && alike(x, k) >= best) { best = alike(x, k); at = [l, i]; } }));
    if (!at) { const deps = new Set([...(PREF[k].parents || []).map(x => x.key), ...availKeys(k)]); lists.forEach(l => l.forEach((x, i) => { if (deps.has(x)) at = [l, i]; })); }
    if (at) at[0].splice(at[1] + 1, 0, k); else rest.push(k);
  }
  return rest;
}
// a switch's identity across a redraw: its setting, or its list and name for a list's own toggles (listChoices)
const swKey = x => x.dataset.sw ?? `${x.closest("[data-lst]")?.dataset.lst}|${x.dataset.lch}`;
let lastVis = { sec: null, keys: new Set() };
const pickedFiles = {}; // images chosen with a file picker, kept for this visit only
const KID_TURN_MS = cssNum("--kid-turn"); // a sub-settings pill changing its look: as long as its arrow takes to turn (workbench.css)
const foldingKids = new Map(); // sub-option groups still folding away: their old rows, and until when
// peekPar: a parent whose locked sub-settings are shown, locked, after a tap on its lock pill
// (the pill looked like a button and did nothing). Each one says what unlocks it.
let peekKid = null, peekPar = null, lastOpen = new Set(), lastDis = { sec: null, keys: new Set() };
function setPeekKid(v) { return (peekKid = v); } // set from another file
function setPeekPar(v) { return (peekPar = v); } // set from another file
// What the user folds, a card's sub-settings (collapsed) or a section under its name (list-glide.js folded), stays folded
// on every later visit, after a restart and after an update (Dec 28, Max: "dropdown state should be remembered locally").
// A card that is sought (search, Take me, a part pressed in the preview) opens what it is in for that visit only: the
// next screen opened puts back what the user chose (foldsBack).
const FOLDS_KEY = LS_STATE + "-folded", keptFolds = { kids: [], bands: [] };
try { const kept = JSON.parse(localStorage.getItem(FOLDS_KEY)) || {}; for (const n in keptFolds) if (Array.isArray(kept[n])) keptFolds[n] = kept[n]; } catch { /* storage unavailable */ }
const collapsed = new Set(keptFolds.kids), folded = new Set(keptFolds.bands);
function keepFold(which, id, shut) {
  const live = which === "kids" ? collapsed : folded; shut ? live.add(id) : live.delete(id);
  keptFolds[which] = keptFolds[which].filter(x => x !== id).concat(shut ? id : []);
  try { localStorage.setItem(FOLDS_KEY, JSON.stringify(keptFolds)); } catch { /* storage unavailable */ }
}
// true when something was put back
function foldsBack() {
  return [[collapsed, keptFolds.kids], [folded, keptFolds.bands]].filter(([live, kept]) => {
    if (live.size === kept.length && kept.every(x => live.has(x))) return false;
    live.clear(); kept.forEach(x => live.add(x)); return true;
  }).length > 0;
}
// a screen whose settings come from all over (SECTIONS entry with byPlace) lists them under where each one lives
const byPlaceOf = id => !!SECTIONS.find(s => s.id === id)?.byPlace;
// A tab with one main switch (MAIN_SWITCH): the switch first, then its notes, the settings it unlocks in the order they
// had as sub-options, and the rest. underNeed: what a setting needs besides the main switch, worked out as if that were
// on, so a tap on it changes no card's text or height: said once for cards in a row that need the same.
const underNeed = new Map();
function mainPlan(sec, pos) {
  const m = mainSwitch(sec), all = [...MEMBERS[sec].live, ...MEMBERS[sec].misc], under = byPosition(all.filter(k => PARENT_OF[k] === m && !inlineSwOf(k)), pos), ks = [];
  const put = k => { if (ks.includes(k)) return; ks.push(k); under.filter(x => DIRECT_PARENT[x] === k).forEach(put); };
  under.filter(k => !under.includes(DIRECT_PARENT[k])).forEach(put); under.forEach(put);
  const rest = all.filter(k => k !== m && !ks.includes(k) && !PARENT_OF[k]);
  const was = prefValues[m]; underNeed.clear(); prefValues[m] = !isHideKey(m);
  try {
    let last = null;
    for (const k of ks) {
      const by = parentsOk(k) ? null : blockerOf(k) || "?";
      if (by && by !== last && by !== m) underNeed.set(k, { short: shortNeed(k), text: needText(k), away: PREF[by] && sectionOf(by) !== sec });
      last = by;
    }
  } finally { prefValues[m] = was; }
  const cap = ks.findIndex(k => sbColor(k)), cards = [...rest.filter(isNote), ...ks, ...byPosition(rest.filter(k => !isNote(k)), pos)];
  if (cap >= 0) cards.splice(cards.indexOf(ks[cap]), 0, { cap: SB_SAYS });
  return [{ cards: [m] }, { cards }];
}
// The cards under a main switch are the same markup on or off: only this turns them grey (.asleep), so the switch redraws
// one card instead of all of them. Neither .dis nor inert: both restyle every part of every control (260 ms
// to answer a tap instead of 200, Dec 26); a press on a grey control is stopped in press.js instead.
function markUnder(list) {
  const m = mainSwitch(), out = !!m && !!state[m] === isHideKey(m); // (off: all of them, also one Morphe leaves usable)
  list.querySelectorAll(".row.under").forEach(r => { const off = out || !parentsOk(r.dataset.row); r.classList.toggle("asleep", off); r.setAttribute("aria-disabled", off); });
  pinDrawn(); // (before the redraw measures what is in view: the switch held there glides)
}
// Settings Morphe added that have not been reviewed for the editor yet (isNewKey, core.js) are pinned to the top
// of their screen under "New settings", with their sub-settings, instead of going to the end under "More
// settings", which holds the reviewed ones without an animation (the New tag is part of the editor
// for good: whenever Morphe adds settings, they are first on their screen until reviewed).
function planNew(sec) {
  const m = MEMBERS[sec];
  return byPlaceOf(sec) || mainSwitch(sec) ? [] : [...m.live, ...m.misc].filter(k => isNewKey(k) && !PARENT_OF[k]);
}
// New settings that Morphe keeps on a small screen of its own stand under that screen's name while they are New, as they do
// at their place once they left it (LAYOUT): "Height" and "Photo size" say little alone (Shorts seekbar, Shorts liked heart)
const smallScreen = k => (LAYOUT[sectionOf(k)] || []).some(([cap]) => cap === PREF[k].subScreenTitle) ? PREF[k].subScreenTitle : "";
function capNew(ks) {
  const groups = Map.groupBy(ks, smallScreen);
  return [...groups].sort(([a], [b]) => !!a - !!b).flatMap(([cap, g]) => cap ? [{ cap, still: true }, ...g] : g);
}
// The order of a screen's list below its New settings (unreviewed, planNew), without drawing anything or
// touching the page: the parts renderList draws, in order. A part is a heading ({ head: "all" } Settings,
// { head: "more" } More settings, { place, n } a place's title and count) or a run of cards ({ cards }: a
// setting's key, "@area:<n>" for an area box, or { cap } for a caption). pos: the preview's places
// (stagePositions) for the screens ordered by them. sec is the screen being drawn (gatherAreas notes its area
// boxes, list-fit.js).
function planList(sec, unreviewed, pos) {
  if (mainSwitch(sec)) return mainPlan(sec, pos);
  const m = MEMBERS[sec], plan = [];
  const notNew = k => !unreviewed.includes(k);
  if (byPlaceOf(sec)) {
    // a screen listing settings from all over (byPlace): each group is headed by where its settings live
    const groups = Object.groupBy(m.misc.filter(k => !PARENT_OF[k] || !m.misc.includes(PARENT_OF[k])), k => placeLabel(sectionOf(k)));
    for (const g of Object.keys(groups).sort()) plan.push({ place: g, n: groups[g].length }, { cards: capNew(groups[g]) });
  } else if (sec !== "misc") {
    const top = m.live.filter(k => !PARENT_OF[k] && notNew(k));
    // in the clean design a setting whose title can't be converted keeps Morphe's look, at the end
    const ordered0 = byPosition(top, pos), ordered = [...ordered0.filter(k => !cleanBroken(k)), ...ordered0.filter(cleanBroken)];
    const rest = m.misc.filter(k => !PARENT_OF[k] && notNew(k));
    relate(ordered, rest);
    gatherAreas(ordered, rest);
    // settings a screen opens with, whatever their preview (SCREEN_TOP)
    const first = (SCREEN_TOP[sec] || []).filter(x => ordered.includes(x) || rest.includes(x));
    first.forEach(x => [ordered, rest].forEach(a => { const i = a.indexOf(x); if (i >= 0) a.splice(i, 1); }));
    let live = [];
    const lay = LAYOUT[sec];
    if (lay) {
      // screens with a lot of related settings get small captions so it is clear what belongs together
      // a caption can take settings without a preview too: they leave "More settings" for it
      const used = new Set(), caps = lay.map(([cap, ks]) => [cap, [...new Set(ks.map(rowOf))].filter(x => ordered.includes(x) || rest.includes(x))]);
      caps.forEach(([, inSec]) => inSec.forEach(x => { const i = rest.indexOf(x); if (i >= 0) rest.splice(i, 1); }));
      caps.forEach(([, inSec]) => inSec.forEach(x => used.add(x)));
      // settings not in a caption join the related ones (see placeDependents); only the rest go first
      const left = placeDependents(caps.map(c => c[1]), ordered.filter(x => !used.has(x)));
      for (const [cap, inSec] of caps) if (inSec.length) live.push({ cap }, ...inSec);
      live = [...left, ...live];
    } else live = ordered;
    live = notesFirst(mergeRest([...first, ...live], rest), first);
    if (unreviewed.length && live.length) plan.push({ head: "all" });
    if (live.length) plan.push({ cards: live });
  } else {
    // (the screen you are on is not named again: "Miscellaneous › PoToken provider" on Miscellaneous;
    // its own settings lead without a heading, each of its sub-screens is headed by its own name)
    const here = placeLabel(sec).split(" › ").pop();
    // (settings Morphe places on no screen go without a heading too: remove "Unplaced · 5")
    // (settings with a story are on this screen too, in Morphe's order: engine+ round 2, Show in-app
    // notification for patch updates and Change share links to youtu.be were given stories and left the list)
    const at0 = new Map(); CAT.preferences.forEach((p, i) => { if (!at0.has(p.key)) at0.set(p.key, i); });
    const at = k => at0.has(k) ? at0.get(k) : -1, mine = [...m.misc, ...m.live].sort((a, b) => at(a) - at(b));
    const groups = Object.groupBy(mine.filter(k => !PARENT_OF[k] && notNew(k)), k => { const sc = PREF[k].screenTitle, sub = PREF[k].subScreenTitle; return !sc ? "" : sc === here ? sub || "" : sc + (sub ? " › " + sub : ""); });
    if (unreviewed.length && groups[""]) plan.push({ head: "all" }); // (after New settings, the screen's own ones)
    // (Dec 11, Max, UX review: the three debug cards Morphe lists among the screen's own go in Debugging)
    for (const [k, g] of Object.entries(MISC_GROUP)) for (const [g0, ks] of Object.entries(groups)) { const i = ks.indexOf(k); if (i >= 0 && g0 !== g) { ks.splice(i, 1); (groups[g] ||= []).push(k); } }
    for (const g of Object.keys(groups).sort()) if (groups[g].length) plan.push(...(g ? [{ place: g, n: groups[g].length }] : []), { cards: notesFirst(groups[g]) });
  }
  return plan;
}
// No "More settings" heading (Dec 11, Max, UX review: "the 'no preview/animation' listing at the bottom rule should be
// ignored and removed ... settings should be grouped by logic and related behaviour"): a card without a preview goes
// right after the card it is most related to, wherever that one sits (in a box: after the box). Related = the same Morphe
// sub-screen, or the most words of their keys in common (Default Shorts quality under Default video quality); a card
// related to nothing on the tab goes at the end. list: the screen's ordered cards (keys, "@area:<n>", { cap }).
const KEY_SKIP = new Set(["morphe", "hide", "show", "disable", "enable", "enabled", "button", "the", "in", "of", "on", "to", "change", "custom", "default", "remember", "force", "restore", "use", "open", "set", "auto", "about", "info"]);
const keyWordsOf = new Map(); // key -> its words: relatedness compares each card without a preview with every card of the tab
const keyWords = k => keyWordsOf.get(k) || (keyWordsOf.set(k, new Set(String(k).replace(/:.*/, "").split("_").filter(w => w && !KEY_SKIP.has(w)))), keyWordsOf.get(k));
function relatedness(a, b) {
  if (!PREF[a] || !PREF[b]) return 0;
  const sa = PREF[a].subScreenTitle, sb = PREF[b].subScreenTitle;
  if (sa && sa === sb) return 2;
  const wa = keyWords(a), wb = keyWords(b); let n = 0; wa.forEach(w => { if (wb.has(w)) n++; });
  // (the same feature word first, "ryd_attribution" and "ryd_enabled", is related whatever follows)
  const [fa] = wa, [fb] = wb, same = fa && fa === fb && fa.length >= 3 ? .4 : 0;
  return Math.max(same, n / Math.max(1, wa.size + wb.size - n));
}
const REL_MIN = .34;
// the keys an entry of the plan stands for: a card and its sub-settings, or every card of a box
const entryKeys = x => typeof x !== "string" ? [] : x.startsWith("@area:") ? [...(AREA_BOX[+x.slice(6)]?.keys || []), ...(AREA_BOX[+x.slice(6)]?.wide || [])] : [x, ...(KIDS[x] || [])];
const noteEntry = x => typeof x === "string" && !x.startsWith("@area:") && isNote(x);
function mergeRest(list, rest) {
  const out = [...list], lastVia = new Map(), tail = [];
  for (const k of rest) {
    let best = REL_MIN - 1e-9, at = null;
    for (const x of out) if (!noteEntry(x)) for (const o of entryKeys(x)) { const r = relatedness(k, o); if (r > best) { best = r; at = x; } }
    if (at === null) { tail.push(k); continue; }
    // after its anchor, and after the cards already placed after that anchor (they keep their order)
    out.splice(out.indexOf(lastVia.get(at) ?? at) + 1, 0, k); lastVia.set(at, k);
  }
  return [...out, ...tail];
}
// An info note goes ABOVE the cards it explains (Dec 11, Max, UX review: "the 'About' info areas ... should spawn before the
// setting list, after the section name/title. This is for this redesign and all others"; under the card: rejected,
// "above is best"): before the first card related to it on the tab (the same Morphe sub-screen, or its key's words), so
// under that group's caption when it has one. A note about the whole screen (related to nothing) goes first.
// keep: notes that stay where they are (a screen's own About at its top, SCREEN_TOP)
function notesFirst(list, keep = []) {
  const out = [...list];
  for (const n of list.filter(x => noteEntry(x) && !keep.includes(x))) {
    out.splice(out.indexOf(n), 1);
    let best = REL_MIN - 1e-9, at = -1;
    out.forEach((x, i) => { if (!noteEntry(x) && !keep.includes(x)) for (const k of entryKeys(x)) { const r = relatedness(n, k); if (r > best) { best = r; at = i; } } });
    // (about the whole screen: first, after the notes and the cards the screen keeps at its top, SCREEN_TOP: DeArrow's
    // API endpoint stays right under its About, Max, Dec 1; the guidelines note went between them)
    if (at < 0) { at = 0; while (at < out.length && (noteEntry(out[at]) || keep.includes(out[at]))) at++; }
    out.splice(at, 0, n);
  }
  return out;
}
// Sub-settings that lock again stay on screen while their locks close (relockFx), then fold away: the unlock (they
// unfold, then their doors open) backwards. Held for ULK_MS from the redraw that locked them; one more redraw then
// folds them as before.
const relockHold = new Map(); // setting -> until when its row stays drawn
let relockRedraw = 0, relockFolds = 0; // the redraw to come; until when the sub-settings that locked fold
const relockHeld = k => (relockHold.get(k) || 0) > performance.now();
function holdRelocks(m) {
  if (lastVis.sec !== section) { relockHold.clear(); relockQuiet.clear(); relockWoke.clear(); return; }
  const now = performance.now(); let any = false;
  relockHold.forEach((t, k) => { if (t <= now || parentsOk(k)) relockHold.delete(k); });
  for (const k of [...m.live, ...m.misc]) {
    const ks = KIDS[k]; if (!ks || !lastOpen.has(k)) continue;
    for (const x of ks) if (lastVis.keys.has(x) && !lastDis.keys.has(x) && PREF[x] && !parentsOk(x) && !kidVisible(x) && !relockHold.has(x)) { relockHold.set(x, now + ULK_MS); any = true; }
  }
  // Every card locking again keeps its unlocked look while its lock closes: the orange line, Take me and the toggle's
  // move come only once the lock is shut (and a sub-setting folding away never gets them). They spawned mid-fold.
  // (a card of its own too, not only a sub-setting: it grew by its line in one frame, then folded away)
  const own = [...$("list").querySelectorAll(".row[data-row]")].filter(r => !r.closest(".kids") && !r.matches(".under")).map(r => r.dataset.row);
  for (const x of new Set([...lastVis.keys, ...own])) if (!lastDis.keys.has(x) && PREF[x] && !parentsOk(x) && !relockQuiet.has(x)) { relockQuiet.set(x, now + ULK_MS); any = true; }
  relockWoke.clear(); relockQuiet.forEach((t, k) => { if (t <= now || parentsOk(k)) { relockQuiet.delete(k); if (!parentsOk(k)) relockWoke.add(k); } });
  if (any) { clearTimeout(relockRedraw); relockRedraw = setTimeout(relockFold, ULK_MS + 30); }
}
// The locks have shut: the sub-settings that locked fold at once, at the same pace they unfold (--kid-turn), and the
// list is drawn anew once they have folded. The redraw came first and the fold waited for it, then ran in its last few
// frames on a busy phone (Dec 11 17:11, Max: "the lock fold animation speed does not match the speed when a sub setting
// is unlocked, it's slower").
function relockFold(waited = false) {
  relockRedraw = 0; if (searching) return;
  const list = $("list"), now = performance.now(); let shut = false;
  // (the doors still closing, on a phone busy with the redraw that started them: the fold waits for them to meet)
  const doors = !waited && list ? list.getAnimations({ subtree: true }).filter(a => a.playState === "running" && a.effect?.target?.closest?.(".lk7.go.back")) : [];
  if (doors.length) { Promise.race([Promise.all(doors.map(a => a.finished.catch(() => {}))), new Promise(r => setTimeout(r, ULK_MS))]).then(() => relockFold(true)); return; }
  list && list.querySelectorAll(".kids.open[data-kids-of]").forEach(b => {
    const P = b.dataset.kidsOf, ks = KIDS[P] || [];
    if (!ks.some(x => relockHold.has(x)) || ks.some(x => kidVisible(x) || peeking(x) || (relockHold.get(x) || 0) > now + 40)) return;
    b.classList.remove("open"); lastOpen.delete(P); b.closest(".unit")?.querySelector(`[data-row="${P}"] .kidbtn`)?.setAttribute("aria-expanded", "false"); shut = true;
  });
  if (list && list.querySelector(".gunit.going")) shut = true; // (a card of its own folding away: drawn anew mid-fold it was gone at once)
  if (shut) { relockFolds = now + KID_TURN_MS; relockRedraw = setTimeout(relockDraw, KID_TURN_MS + 30); }
  else relockDraw();
}
// (waits as afterGlides does, for whatever was tapped meanwhile: its glide or fold jumped to the end. relockRedraw stays
// set, so a next lock can still take the redraw over)
function relockDraw(t0 = performance.now()) {
  relockRedraw = 0; if (searching) return;
  if (glidesBusy() && performance.now() - t0 < GLIDE_WAIT_MAX) relockRedraw = setTimeout(relockDraw, 80, t0);
  else renderList();
}
// (.hide hides a sub-setting only inside its parent's fold: on its own, as in the New tab, the card is on screen)
const rowHid = r => r.matches(".kids .row.hide");
const relockQuiet = new Map(), relockWoke = new Set(); // setting -> until when its lock is closing; settings whose lock just shut
// What the list shows before it is drawn anew, for the steps after the drawing to carry on from (settle...).
// (two tests of the same screen, on purpose: out of a search the list holds results, while what was drawn of the screen is still known)
function readList(list, wantOpen) {
  // sub-options that are about to fold away keep their old look (no locks popping in) while they
  // close; the new state is swapped in once they are out of sight
  // (a second render during the fold, e.g. from the selection that follows the toggle, keeps them too)
  const closingOld = new Map(), now0 = performance.now();
  if (lastVis.sec !== section) foldingKids.clear();
  foldingKids.forEach((v, grp) => { if (v.until > now0 && !wantOpen.has(grp)) closingOld.set(grp, v.old); else foldingKids.delete(grp); });
  if (lastVis.sec === section) list.querySelectorAll(".kids.open").forEach(b => { if (!wantOpen.has(b.dataset.kidsOf)) { const old = b.querySelector(".kin").innerHTML, btn = kidBtnHTML(list.querySelector(`[data-row="${b.dataset.kidsOf}"] .kidbtn`)); closingOld.set(b.dataset.kidsOf, old); foldingKids.set(b.dataset.kidsOf, { old, btn, until: now0 + 320 }); } });
  // a lock pill that stays a lock pill through the redraw (its locked sub-settings shown or hidden again by a tap
  // on it) keeps its old look for a frame, so its change eases like the count pill of a parent that is on
  const kidWas = new Map(); if (lastVis.sec === section) list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => kidWas.set(x.dataset.kidpeek, [x.getAttribute("aria-expanded"), getComputedStyle(x).opacity]));
  // switches keep their old position for a frame so the change slides instead of snapping
  // (only of the same screen: another screen's cards are thrown away, and reading their sizes laid them out once more)
  const shownHere = list.dataset.view === section;
  const swWas = new Map(); if (shownHere) list.querySelectorAll("[data-sw], [data-lch]").forEach(x => swWas.set(swKey(x), [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone]));
  // groups caught mid-fold by this render: their new box carries on from the height it had
  const midFold = new Map(); if (foldingKids.size) list.querySelectorAll(".kids:not(.open)").forEach(b => { const h = b.getBoundingClientRect().height; if (h > .5 && foldingKids.has(b.dataset.kidsOf)) midFold.set(b.dataset.kidsOf, h); });
  // a locked card caught folding away (syncLocked, by the tap that also changed something) carries on from its height too
  const midGone = new Map(); if (shownHere && lastGone.sec === section) list.querySelectorAll(".gunit.going").forEach(b => { sizeSnap(b); if (!b._sizeFrom) return; const k = (b.dataset.row ? b : b.firstElementChild).dataset.row; midGone.set(k, b._sizeFrom); lastGone.keys.delete(k); });
  // descriptions that were unfolded stay unfolded through the redraw, without playing the unfold again
  // (one caught mid-unfold, e.g. by the switch tap that selected its card, carries on from its height)
  // a sub-option that folds away inside a group that stays open keeps its old look while it folds:
  // drawn in its new state it showed a lock and its "Needs ..." line, grew, then shrank
  const oldKidRows = new Map(); if (shownHere) list.querySelectorAll(".kids .row:not(.hide)").forEach(r => oldKidRows.set(r.dataset.row, r.outerHTML));
  const wasOpen = new Map([...list.querySelectorAll(".row > .txt > .sum.open")].map(e => [e.closest(".row").dataset.row, e.getBoundingClientRect().height]));
  // and one just let go (this tap selected another card) still folds: its card drawn new carries on from there (it was short at once)
  const folding = new Map(); if (shownHere) list.querySelectorAll(".row > .txt > .sum.long:not(.open)").forEach(e => { if (e.getAnimations().length) folding.set(e.closest(".row").dataset.row, [e, e.getBoundingClientRect().height]); });
  const headsWere = shownHere ? shownHeads(list) : null;
  const onesWere = new Set(); if (shownHere) list.querySelectorAll(".shared[data-area] > .kin.fit1").forEach(b => onesWere.add(b.parentElement.dataset.area));
  // a locked card that unlocks loses its "Take me there" and its "needs ..." line: the card eases to its new
  // height and the two fade where they were, instead of the card snapping shorter
  const lockedWas = new Map(); if (shownHere) list.querySelectorAll(".row.dis[data-row]").forEach(r => { const sd = r.querySelector(":scope > .side"); if (!sd || !r.offsetHeight || sd.offsetParent !== r) return; lockedWas.set(r.dataset.row, { h: r.offsetHeight, side: sd.cloneNode(true), x: sd.offsetLeft, y: sd.offsetTop, w: sd.offsetWidth }); });
  // and the reverse: an unlocked card that locks again eases to its locked height, its "needs ..." column fading in
  const quietWas = new Map(); relockWoke.forEach(k => { const r = list.querySelector(`.row[data-row="${k}"]`); if (r && r.offsetHeight) quietWas.set(k, r.offsetHeight); });
  const unlockedWas = new Map(); if (shownHere) list.querySelectorAll(".row[data-row]:not(.dis, .under)").forEach(r => { const k = r.dataset.row; if (PREF[k] && !parentsOk(k) && r.offsetHeight) unlockedWas.set(k, r.offsetHeight); });
  // a group's notice and the places of toggles in two columns, for the changes eased below
  const notesWere = new Map(), duoWere = shownHere ? duoPlaces(list) : null;
  if (shownHere) list.querySelectorAll(".kids.open[data-kids-of]").forEach(b => notesWere.set(b.dataset.kidsOf, b.querySelector(":scope > .kin > .kidnote:not(.sizing)")));
  const textsWere = shownHere ? rowTexts(list) : null;
  // cards whose lock may come or go keep where their title's words were (titleReflowAll)
  const titlesWere = new Map(); if (shownHere) list.querySelectorAll(".row.dis[data-row], .row[data-row]:has(> .txt > .ttl.tfit)").forEach(r => { const w = titleWords(r); if (w) titlesWere.set(r.dataset.row, w); });
  return { now0, closingOld, kidWas, swWas, midFold, midGone, oldKidRows, wasOpen, folding, headsWere, onesWere, lockedWas, quietWas, unlockedWas, notesWere, duoWere, textsWere, titlesWere };
}
// (those off the screen are at their new place already: Original / Morphe glided every toggle of the list, 18 on Feed;
// and those not drawn yet, below it)
const unseen = e => !!e.closest(".growwait") || offScreen(e);
function settleMidFolds(list, { midFold }) {
  midFold.forEach((h, grp) => {
    const box = list.querySelector(`[data-kids-of="${grp}"]`), left = (foldingKids.get(grp)?.until ?? 0) - performance.now(); if (!box || left < 30) return;
    box.classList.remove("open");
    box.animate([{ height: h + "px", gridTemplateRows: "1fr" }, { height: "0px", gridTemplateRows: "1fr" }], { duration: left, easing: "cubic-bezier(.2,0,0,1)" });
  });
}
function settleSwitches(list, { swWas }) {
  const swMoved = [...list.querySelectorAll("[data-sw], [data-lch]")].map(x => [x, swWas.get(swKey(x)), [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone]])
    .filter(([x, was, now]) => was && was[0] !== now[0] && !unseen(x));
  swMoved.forEach(([x, was, now]) => {
    const put = v => { x.setAttribute("aria-checked", v[0]); if (v[1]) x.dataset.at = v[1]; else delete x.dataset.at; if (v[2]) x.dataset.tone = v[2]; else delete x.dataset.tone; };
    toggleGlide(x, was, now, put); // a switch or the two-way toggle: the thumb glides like every other choice
  });
}
function settleFolds(list, { closingOld, kidWas, now0 }) {
  closingOld.forEach((old, grp) => {
    // the parent's sub-options pill keeps its count until the fold is over, then turns into the
    // lock pill: switching it at once drew the lock mid-fold. It fades in to its own resting opacity (the
    // lock pill is dimmed): fading to full and dropping to the dim value made it flash
    const fold = foldingKids.get(grp), nb = list.querySelector(`[data-row="${grp}"] .kidbtn`);
    // (a lock pill that stays one never leaves: swapped out and faded in from nothing it flashed;
    // it eases between its two looks below, see kidWas)
    if (fold && fold.btn && nb && nb.outerHTML !== fold.btn && !(nb.matches(".kidoff") && /class="kidbtn kidoff"/.test(fold.btn))) {
      const fresh = nb.outerHTML; nb.outerHTML = fold.btn;
      setTimeout(() => { const cur = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (cur && !list.querySelector(`[data-kids-of="${grp}"]`)?.classList.contains("open")) { cur.outerHTML = fresh; const n = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (n) n.animate([{ "--op": 0 }, { "--op": getComputedStyle(n).opacity }], { duration: GLIDE_REDUCED.matches ? 0 : 160 }); } }, Math.max(0, fold.until - performance.now()) + 20);
    }
    const kin = list.querySelector(`[data-kids-of="${grp}"] > .kin`); if (!kin) return;
    // (taken clean: a card that stayed through this redraw may still wear an unlock that is playing)
    const now = kin.cloneNode(true); stripUnlock(now); const fresh = now.innerHTML; kin.innerHTML = old; stripUnlock(kin);
    kin.querySelectorAll(".row").forEach(r => r.classList.remove("sel", "attn", "nudge"));
    const left = Math.max(0, (foldingKids.get(grp)?.until ?? now0) - performance.now());
    setTimeout(() => { if (kin.isConnected && !kin.parentElement.classList.contains("open")) kin.innerHTML = fresh; }, left + 20);
  });
  list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => {
    const was = kidWas.get(x.dataset.kidpeek), now = x.getAttribute("aria-expanded"); if (!was || was[0] === now) return;
    // the icon turns through its own transition (old state for one style pass), the pill's strength eases with it
    x.setAttribute("aria-expanded", was[0]); void getComputedStyle(x.querySelector("svg") || x).transform; x.setAttribute("aria-expanded", now);
    x.animate([{ "--op": was[1] }, { "--op": getComputedStyle(x).opacity }], { duration: GLIDE_REDUCED.matches ? 0 : KID_TURN_MS, easing: "cubic-bezier(.2,0,0,1)" });
  });
}
function settleSums(list, { wasOpen, folding }, visibleFresh) {
  const keepOpen = [...list.querySelectorAll(".row > .txt > .sum")].filter(e => { const k = e.closest(".row").dataset.row, f = folding.get(k); if (f && f[0] !== e) wasOpen.set(k, f[1]); return wasOpen.has(k); });
  keepOpen.forEach(e => { e.style.transition = "none"; e.style.maxHeight = wasOpen.get(e.closest(".row").dataset.row) + "px"; });
  listQuiet(() => fitSums(visibleFresh, new Set(keepOpen)));
  // the unfold carries on once the redraw and everything after it is done (two frames on), so it
  // doesn't start inside that busy stretch and skip its first frames
  if (keepOpen.length) { void list.offsetHeight; afterBusy(() => keepOpen.forEach(e => { e.style.transition = ""; e.style.maxHeight = ""; })); }
}
function settleKids(list, { oldKidRows }, wantOpen, isOpen, drawnNow) {
  // animate sub-option groups and rows from their previous state to the new one
  void list.offsetHeight;
  const sameSec = lastVis.sec === section;
  const nowVis = new Set();
  list.querySelectorAll(".kids .row").forEach(r => {
    const k = r.dataset.row, vis = !r.classList.contains("hide"), box = r.closest(".kids"), grp = box.dataset.kidsOf;
    if (vis) nowVis.add(k);
    if (!sameSec) return;
    const was = lastVis.keys.has(k);
    if (was && !vis) {
      // keep it on screen while it folds away, then hide it
      r.classList.remove("hide");
      if (wantOpen.has(grp) && lastOpen.has(grp) && oldKidRows.has(k)) { const t = document.createElement("div"); t.innerHTML = oldKidRows.get(k); const o = t.firstElementChild; o.classList.remove("sel", "attn", "nudge"); stripUnlock(o); r.replaceWith(o); r = o; }
      if (wantOpen.has(grp) && lastOpen.has(grp)) { const an = sizeAnim(r, false); const end = () => { r.classList.add("hide"); r.getAnimations().forEach(a => a.cancel()); }; if (an) an.onfinish = end; else end(); }
      else setTimeout(() => r.classList.add("hide"), 300);
    } else if (!was && vis && lastOpen.has(grp) && wantOpen.has(grp)) sizeAnim(r, true);
  });
  // (a card just drawn takes the open state into the markup it is kept by: the next draw writes it open from the
  // start, and the card is the same one, not drawn new)
  // (card opens hitch): a screen drawn new (another screen, a card opened) had its open sub-options
  // unfold from nothing, 280 ms of the list changing height at every frame while the card grew out of the menu
  // (layout and a repaint of the whole list each frame; Watch page from 1900 to 3600 px). A new screen shows them
  // open at once; only a change on the same screen unfolds them.
  const still = [];
  list.querySelectorAll(".kids").forEach(e => {
    const k = e.dataset.kidsOf, on = wantOpen.has(k);
    if (!sameSec && on !== e.classList.contains("open")) { e.style.transition = "none"; still.push(e); }
    e.classList.toggle("open", on);
    const c = cardOf(e); if (c && drawnNow.has(c)) c.__src = c.__src.replace(`<div class="kids ${isOpen(k) ? "open" : ""}" data-kids-of="${k}"`, `<div class="kids ${on ? "open" : ""}" data-kids-of="${k}"`);
  });
  if (still.length) { void list.offsetHeight; still.forEach(e => (e.style.transition = "")); } // (in place before the transition comes back)
  lastOpen = wantOpen; lastVis = { sec: section, keys: nowVis };
}
function settleGone(list, { headsWere, midGone }, goneNow) {
  // locked settings that came or went fold in and out like sub-options
  if (lastGone.sec === section) {
    list.querySelectorAll(".row[data-row]").forEach(r => {
      const k = r.dataset.row, box = r.closest(".gunit") || r;
      if (lastGone.keys.has(k) && !goneNow.has(k)) sizeAnim(box, true);
      else if (!lastGone.keys.has(k) && goneNow.has(k)) {
        box.classList.add("going"); if (midGone.has(k)) box._sizeFrom = midGone.get(k);
        // a card that locks again closes its lock first, then folds away: the unlock (unfold, then the doors open) backwards
        const relock = lastDis.sec === section && !lastDis.keys.has(k) && PREF[k] && !parentsOk(k) && !unseen(r);
        if (relock) { box.classList.remove("gone"); if (relockFx(r)) { setTimeout(() => { if (box.isConnected && box.classList.contains("going")) foldAway(box, () => syncGroups(list)); }, ULK_MS); return; } }
        foldAway(box, () => syncGroups(list));
      }
    });
    syncGroups(list);
    syncHeads(list, headsWere);
  }
  lastGone = { sec: section, keys: goneNow };
}
function settleLocks(list, { lockedWas, quietWas, unlockedWas, notesWere }) {
  // rows that just became available on this screen get the unlock animation
  // read from the settings, not the drawn rows: a sub-option folding away keeps its unlocked look
  // while it folds, and read from the DOM it never counted as locked, so it unlocked only once
  const dis = new Set([...list.querySelectorAll(".row[data-row]:not(.under)")].map(r => r.dataset.row).filter(k => PREF[k] && !parentsOk(k)));
  if (lastDis.sec === section) unlockBatch(() => { carryUnlocks(list); lastDis.keys.forEach(k => { if (!dis.has(k)) { const r = list.querySelector(`[data-row="${k}"]`); if (r && !r.dataset.ulk && !rowHid(r) && !r.closest(".growwait")) unlockFx(r); } }); });
  else unlocking.clear();
  // rows that just lost their parent's go-ahead lock again: the unlock played backwards
  // (every card read first, then every card written: read card by card between the writes, a dozen sub-settings locking at
  // once laid the page out a dozen more times per tap, Niconico comments tapped quickly)
  const relocks = lastDis.sec !== section ? [] : [...dis].filter(k => !lastDis.keys.has(k)).map(k => list.querySelector(`.row.dis[data-row="${k}"]`))
    .filter(r => r && !rowHid(r) && !isOut(r.closest(".gunit") || r)).map(r => ({ r, k: r.dataset.row, seen: !unseen(r), h1: r.offsetHeight }));
  const woke = [...relockWoke].map(k => [list.querySelector(`.row.dis[data-row="${k}"]`), quietWas.get(k)])
    .filter(([r, h0]) => r && h0 && !rowHid(r) && !isOut(r.closest(".gunit") || r)).map(([r, h0]) => [r, h0, r.offsetHeight]);
  relocks.forEach(({ r, k, seen, h1 }) => { if (seen) relockFx(r, true); const h0 = unlockedWas.get(k); if (h0 && !relockQuiet.has(k)) relockMorph(r, h0, h1); });
  // a lock just shut: its line and Take me come in now, the card easing to its locked height
  woke.forEach(([r, h0, h1]) => relockMorph(r, h0, h1, true));
  // and a group's notice, held back the same way, unfolds, or folds away
  // (only one on screen: each lays the list out twice, on a tap that unlocks a whole screen; all read before the first moves)
  [...notesWere].map(([par, was]) => { const kin = list.querySelector(`.kids.open[data-kids-of="${par}"] > .kin`), now = kin?.querySelector(":scope > .kidnote"); return [kin, was, now, kin && !was !== !now && !offScreen(now || kin)]; }).forEach(([kin, was, now, turn]) => {
    if (!turn) return;
    if (now) sizeAnim(now, true);
    else { const old = was.cloneNode(true); old.inert = true; kin.prepend(old); const an = sizeAnim(old, false); if (an) an.onfinish = () => old.remove(); else old.remove(); }
  });
  lastDis = { sec: section, keys: dis };
  // (all heights read first, then every card written: read card by card after the last one's writes, each read made the
  // browser lay the whole list out again, 19 times for Settings button unlocking YouTube's entries)
  const morphs = []; lockedWas.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]:not(.dis)`); if (r) morphs.push([r, w, r.offsetHeight]); });
  morphs.forEach(([r, w, h1]) => unlockMorph(r, w, h1));
}
function renderList() {
  if (searching) return renderSearch();
  if (lastVis.sec === section) readyClear(); // (something changed: the screens drawn ahead may show it too)
  const m = MEMBERS[section];
  holdRelocks(m);
  const parts = []; // a heading's markup, or a group as an array of its cards' markup (see paintList)
  const isLive = k => m.live.includes(k);
  const wantOpen = new Set();
  // (a screen drawn new has its sub-settings open from the start; on the same screen they unfold from how they were)
  const isOpen = k => (lastVis.sec === section ? lastOpen : wantOpen).has(k);
  const withKids = k => {
    if (k.startsWith("@area:")) return areaCard(+k.slice(6), isLive, withKids);
    let out = rowHTML(k, isLive(k));
    const ks = k === mainSwitch() || underMain(k) ? null : KIDS[k];
    if (ks) {
      const any = ks.some(x => kidVisible(x) || peeking(x) || relockHeld(x));
      if (any && (!collapsed.has(k) || ks.some(peeking))) wantOpen.add(k);
      // parent and its sub-options travel as one unit, so in two columns they stay in the same column
      // a sub-option of a sub-option (Audio time stretching needs Audio pitch controls) sits right under
      // the one it depends on, one step further in
      const deep = x => DIRECT_PARENT[x] && DIRECT_PARENT[x] !== k && ks.includes(DIRECT_PARENT[x]);
      const flat = byPosition(ks).filter(x => !deep(x) && !inlineSwOf(x)), order = []; // (a switch drawn among a list's toggles has no row)
      const put = x => { order.push(x); byPosition(ks.filter(y => deep(y) && DIRECT_PARENT[y] === x)).forEach(put); };
      flat.forEach(put); ks.forEach(x => { if (!order.includes(x) && !inlineSwOf(x)) order.push(x); });
      // (sub-settings under one heading show it once, over the first: Home, Subscriptions, Search results and Channel
      // pages under "Show the toggle and filter on"; shareCards does the same for cards)
      out = `<div class="unit">${out}<div class="kids ${isOpen(k) ? "open" : ""}" data-kids-of="${k}"><div class="kin${compactWord(k) ? " duo2" : ""}">${groupNotice(k, order)}${order.map((x, i) => { let h = (sbColor(x) && !order.slice(0, i).some(sbColor) ? `<div class="subhead kidcap${bandAttrs(SB_SAYS)}">${esc(SB_SAYS)}${BAND_PILL}</div>` : "") + rowHTML(x, isLive(x)); const o = overOf(x); if (o && i && overOf(order[i - 1]) === o) h = h.replace(`<div class="over">${esc(o)}</div>`, ""); return deep(x) ? h.replace('class="row ', 'class="row deep ') : h; }).join("")}</div></div></div>`;
    }
    return out;
  };
  // the New settings first (planNew), drawn before planList notes the screen's area boxes (gatherAreas): their
  // rows are drawn with the boxes of the screen drawn before, as they always were
  const unreviewed = planNew(section);
  // (the note says "no preview yet" only while none of them has one: a new setting given its animation stays here
  // until it has been reviewed)
  const capped = c => typeof c === "string" ? withKids(c) : c.still ? `<div class="subhead" data-h="${esc(c.cap)}">${esc(c.cap)}</div>` : `<div class="subhead${bandAttrs(c.cap)}" data-h="${esc(c.cap)}">${esc(c.cap)}${BAND_PILL}</div>`;
  if (unreviewed.length) parts.push(`<div class="sechead newhead" data-h="new">New settings<span class="nolive">${unreviewed.some(k => m.live.includes(k)) ? "Added by Morphe" : "Added by Morphe, no preview yet"}</span></div>`, (shareWords(unreviewed), shareCards(capNew(unreviewed).map(capped))));
  // the preview's places, measured here for the screens ordered by them (stagePositions reads the page)
  const pos = !byPlaceOf(section) && section !== "misc" ? stagePositions() : null;
  for (const pt of planList(section, unreviewed, pos)) {
    if (pt.cards) shareWords(pt.cards), parts.push((mainSwitch() ? x => x : shareCards)(pt.cards.map(capped)));
    else if (pt.head === "all") parts.push(`<div class="sechead" data-h="all">Settings</div>`);
    else if (pt.head === "more") parts.push(`<div class="sechead" data-h="more">More settings<span class="nolive">No live preview or animation</span></div>`);
    else parts.push(`<div class="gtitle${bandAttrs(pt.place)}" data-h="${esc(pt.place)}">${esc(pt.place)} · <span class="gn">${pt.n}</span>${BAND_PILL}</div>`);
  }
  const list = $("list");
  const was = readList(list, wantOpen), { headsWere, onesWere, duoWere, textsWere, titlesWere } = was;
  // an info note leaves its group: the cards before and after it stay groups of their own (isNote)
  for (let i = parts.length - 1; i >= 0; i--) {
    const g = parts[i]; if (!Array.isArray(g) || !g.some(c => NOTE_CARD.test(c))) continue;
    const out = []; let run = [];
    for (const c of g) { if (NOTE_CARD.test(c)) { if (run.length) out.push(run); run = []; out.push(c); } else run.push(c); }
    if (run.length) out.push(run);
    parts.splice(i, 1, ...out);
  }
  const fresh = paintList(list, parts, mergeZonePreview, markUnder); list.dataset.view = section;
  applyFolds(list); // (folded section bands stay folded through the redraw)
  if (textsWere) requestAnimationFrame(() => { if (list.dataset.view === section) swapRowTexts(list, textsWere); });
  // (on the screen already shown only the cards just drawn are fitted here; the whole list is fitted once more before this
  // frame is shown, fitLinesSoon, as after any change: both passes went over every card at every tap)
  // Hidden cards are fitted by growShow at their real width. Reading
  // their pill and description sizes now would only measure zeroes.
  const visibleFresh = fresh.filter(n => !n.closest(".growwait"));
  // (locked cards are hidden before the fit, but for those about to fold away: one nobody sees kept its box in two
  // columns, the names cut. A box one to a line stays so while they fold, drawn anew too: it went to two and back)
  const goneNow = listQuiet(() => {
    fitOpts(visibleFresh); const gone = hideLocked(list); if (!headsWere) { fitLines(list); return gone; }
    const folds = [...list.querySelectorAll(".gunit.gone")].filter(b => !lastGone.keys.has((b.dataset.row ? b : b.firstElementChild).dataset.row));
    folds.forEach(b => { b.classList.remove("gone"); if (onesWere.has(b.parentElement.parentElement.dataset.area)) b.parentElement.classList.add("one", "fit1"); }); fitCards(visibleFresh); folds.forEach(b => b.classList.add("gone"));
    return gone;
  });
  if (headsWere) fitLinesSoon();
  growTrim(list); growRoom();
  settleMidFolds(list, was);
  settleSwitches(list, was);
  settleFolds(list, was);
  settleSums(list, was, visibleFresh);
  const drawnNow = new Set(fresh);
  settleKids(list, was, wantOpen, isOpen, drawnNow);
  settleGone(list, was, goneNow);
  settleLocks(list, was);
  const reflows = []; titlesWere.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]`); if (r && !rowHid(r)) reflows.push([r, w]); });
  titleReflowAll(reflows);
  if (duoWere) duoGlide(list, duoWere);
  // the classes and styles these steps gave the cards just drawn (a sub-option box open, a locked card hidden, the
  // columns packed) are how those cards are drawn, not a change to them: counted, every card holding sub-options was
  // drawn new again at the next tap (the list flashed when a Swipe gesture was changed). Content they
  // swapped (a closing fold showing its old rows) and anything still moving keeps the card from being kept.
  listNote(listSeen.takeRecords().filter(r => r.type !== "attributes" || !drawnNow.has(cardOf(r.target))));
}
// Toggles in two columns go one to a line, or back, when a locked or long-named one comes or goes (DeArrow titles On
// showed two more settings and its toggles jumped a line or two): each glides from where it was, its toggle from its
// old side, and what is under them moves along. Rows only pushed down by one unfolding are left to that.
const DUO = ".kids.open > .kin.duo2, .shared[data-share] > .kin.duo2";
const duoRead = b => {
  const o = b.getBoundingClientRect();
  return { h: b.offsetHeight + (parseFloat(getComputedStyle(b).marginBottom) || 0), rows: new Map([...b.children].filter(r => r.dataset.row && r.offsetHeight).map(r => { const q = r.getBoundingClientRect(); return [r.dataset.row, { r, x: q.left - o.left, y: q.top - o.top, w: q.width }]; })) };
};
const duoGoing = b => b.getAnimations({ subtree: true }).filter(a => a.id === "duo");
const duoId = b => b.parentElement.dataset.kidsOf || b.parentElement.dataset.share;
const duoPlaces = list => new Map([...list.querySelectorAll(DUO)].filter(b => b.offsetHeight && !offScreen(b)).map(b => [duoId(b), duoRead(b)]));
function duoGlide(list, were) {
  if (GLIDE_REDUCED.matches || !were.size) return;
  const go = [...list.querySelectorAll(DUO)].filter(b => were.has(duoId(b)) && b.offsetHeight).map(b => { duoGoing(b).forEach(a => a.cancel()); return [b, were.get(duoId(b)), duoRead(b), getComputedStyle(b).paddingBottom]; })
    .filter(([, was, now]) => [...now.rows].some(([k, n]) => { const w = was.rows.get(k); return w && (Math.abs(w.w - n.w) > 2 || Math.abs(w.x - n.x) > 2); }));
  const t = { id: "duo", duration: SIZE_MS, easing: "cubic-bezier(.2,0,0,1)" };
  go.forEach(([b, was, now, pad]) => {
    now.rows.forEach((n, k) => {
      const w = was.rows.get(k); if (!w) return;
      const dx = w.x - n.x, dy = w.y - n.y, side = n.r.querySelector(":scope > .side");
      if (Math.abs(dx) > 1 || Math.abs(dy) > 1) n.r.animate([{ transform: `translate(${dx}px, ${dy}px)` }, { transform: "none" }], t);
      if (side && Math.abs(w.w - n.w) > 1) side.animate([{ transform: `translateX(${w.w - n.w}px)` }, { transform: "none" }], t);
    });
    // (room added under them, or taken: the rows' own sizes are left alone, one may be unfolding among them)
    const d = was.h - now.h;
    if (d > 1) b.animate([{ paddingBottom: `calc(${pad} + ${d}px)` }, { paddingBottom: pad }], t);
    else if (d < -1) b.animate([{ marginBottom: d + "px" }, { marginBottom: "0px" }], t);
  });
}
// the unlocking card: height from the locked card's to its own, the old side column fading in place
function unlockMorph(r, w, h1 = r.offsetHeight) {
  if (!h1 || GLIDE_REDUCED.matches) return;
  const ghost = w.side; ghost.classList.add("sidefade"); ghost.querySelectorAll("button").forEach(b => { b.disabled = true; b.tabIndex = -1; });
  ghost.style.cssText = `position:absolute;left:${w.x}px;top:${w.y}px;width:${w.w}px;margin:0;pointer-events:none;z-index:3`;
  r.appendChild(ghost);
  ghost.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "scale(.92)" }], { duration: ULK_MS * .45, easing: "ease-out", fill: "forwards" }).onfinish = () => ghost.remove();
  if (Math.abs(h1 - w.h) > 1) r.animate([{ height: w.h + "px", minHeight: "0px", overflow: "hidden" }, { height: h1 + "px", minHeight: "0px", overflow: "hidden" }], { duration: ULK_MS * .6, easing: "cubic-bezier(.4,0,.2,1)" });
}
// the card locking again: unlockMorph backwards (its height from the unlocked card's to the locked one's, the locked
// side column coming in where it sits, both in the part of ULK_MS where unlockMorph ran, mirrored)
// (after: the lock has already shut, holdRelocks: only its line and Take me come in, at once)
function relockMorph(r, h0, h1 = r.offsetHeight, after = false) {
  if (!h1 || GLIDE_REDUCED.matches) return;
  const ease = "cubic-bezier(.4,0,.2,1)", wait = after ? 0 : 1;
  // (the line sits under the title now, .txt > .need3: Dec 11; it came in at once, mid-fold)
  const line = r.querySelector(":scope > .txt > .need3");
  const parts = after ? [...r.querySelectorAll(":scope > .txt > .need3, :scope > .side > .need3, :scope > .side > .goto")] : [r.querySelector(":scope > .side.need, :scope > .side"), line].filter(sd => sd && sd.offsetParent);
  if (r.classList.contains("dis")) parts.forEach(e => e.animate([{ opacity: 0, transform: "scale(.92)" }, { opacity: 1, transform: "none" }], { duration: ULK_MS * .45, delay: ULK_MS * .55 * wait, easing: after ? "ease-out" : "ease-in", fill: "backwards" }));
  if (Math.abs(h1 - h0) > 1) r.animate([{ height: h0 + "px", minHeight: "0px", overflow: "hidden" }, { height: h1 + "px", minHeight: "0px", overflow: "hidden" }], { duration: ULK_MS * .6, delay: ULK_MS * .4 * wait, easing: ease, fill: "backwards" });
}
// "Swipe zone preview" is one column on the right of the left, right and top zone rows, its title
// running vertically, since it previews all three
// A locked setting (its parent is off) isn't listed until the parent is on; one reached by search or
// "Take me there" stays while it is selected, with its lock and the way to unlock it.
let lastGone = { sec: null, keys: new Set() };
// (what the last draw noted of its screen, taken down and put back: ready.js)
function drawnState(s) { if (s) [lastVis, lastOpen, lastDis, lastGone, posCache, SHARE_WORD] = s; return [lastVis, lastOpen, lastDis, lastGone, posCache, { ...SHARE_WORD }]; }
// selecting a locked setting (from search) unfolds it; selecting something else folds it away again
function syncLocked(k) {
  const list = $("list"); if (!list || searching) return;
  const before = shownHeads(list); let changed = false;
  list.querySelectorAll(".gunit").forEach(box => {
    const row = box.classList.contains("row") ? box : box.querySelector(":scope > .row"); if (!row) return;
    const want = row.dataset.row === k || holdsCard(box, k) || !row.classList.contains("dis") || lockedFromAfar(row.dataset.row), out = isOut(box);
    if (want && out) {
      box.getAnimations().forEach(a => a.cancel()); box.classList.remove("gone", "going"); lastGone.keys.delete(row.dataset.row); changed = true;
      syncGroups(list); fitOpts(box); listQuiet(() => fitLines(box)); sizeAnim(box, true);
    } else if (!want && !out) {
      lastGone.keys.add(row.dataset.row); changed = true;
      foldAway(box, () => syncGroups(list));
    }
  });
  if (changed) syncHeads(list, before);
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  byPlaceOf,
  collapsed,
  drawnState,
  duoGlide,
  duoGoing,
  duoPlaces,
  folded,
  foldsBack,
  keepFold,
  lastOpen,
  lockedByParent,
  overOf,
  peekKid,
  peekPar,
  pickedFiles,
  relockFolds,
  relockRedraw,
  renderList,
  rowHTML,
  rowHid,
  setPeekKid,
  setPeekPar,
  smallScreen,
  syncLocked,
};
expose({
  DUO: () => DUO,
  FOLDS_KEY: () => FOLDS_KEY,
  GROUP_MIN: () => GROUP_MIN,
  KEY_SKIP: () => KEY_SKIP,
  KID_TURN_MS: () => KID_TURN_MS,
  OVER_AWAY: () => OVER_AWAY,
  PLACE_WORDS: () => PLACE_WORDS,
  REL_MIN: () => REL_MIN,
  SB_SAYS: () => SB_SAYS,
  SB_SUM: () => SB_SUM,
  SHARE_WORD: () => SHARE_WORD,
  alike: () => alike,
  barePlace: () => barePlace,
  byPlaceOf: () => byPlaceOf,
  byPosition: () => byPosition,
  capNew: () => capNew,
  collapsed: () => collapsed,
  condMemo: () => condMemo,
  condOf: () => condOf,
  drawnState: () => drawnState,
  duoGlide: () => duoGlide,
  duoGoing: () => duoGoing,
  duoId: () => duoId,
  duoPlaces: () => duoPlaces,
  duoRead: () => duoRead,
  entryKeys: () => entryKeys,
  folded: () => folded,
  foldingKids: () => foldingKids,
  foldsBack: () => foldsBack,
  groupLocked: () => groupLocked,
  groupNotice: () => groupNotice,
  holdRelocks: () => holdRelocks,
  keepFold: () => keepFold,
  keepTogether: () => keepTogether,
  keptFolds: () => keptFolds,
  keyWords: () => keyWords,
  keyWordsOf: () => keyWordsOf,
  lastDis: () => lastDis,
  lastGone: () => lastGone,
  lastOpen: () => lastOpen,
  lastVis: () => lastVis,
  listsKey: () => listsKey,
  lockedByParent: () => lockedByParent,
  lresetHTML: () => lresetHTML,
  mainPlan: () => mainPlan,
  markUnder: () => markUnder,
  mergeRest: () => mergeRest,
  noteEntry: () => noteEntry,
  notesFirst: () => notesFirst,
  overFor: () => overFor,
  overMemo: () => overMemo,
  overMemoOf: () => overMemoOf,
  overOf: () => overOf,
  overRaw: () => overRaw,
  parentNeed: () => parentNeed,
  peekKid: () => peekKid,
  peekPar: () => peekPar,
  pickedFiles: () => pickedFiles,
  placeContext: () => placeContext,
  placeDependents: () => placeDependents,
  planList: () => planList,
  planNew: () => planNew,
  posCache: () => posCache,
  readList: () => readList,
  relate: () => relate,
  relatedness: () => relatedness,
  relockDraw: () => relockDraw,
  relockFold: () => relockFold,
  relockFolds: () => relockFolds,
  relockHeld: () => relockHeld,
  relockHold: () => relockHold,
  relockMorph: () => relockMorph,
  relockQuiet: () => relockQuiet,
  relockRedraw: () => relockRedraw,
  relockWoke: () => relockWoke,
  renderList: () => renderList,
  rowHTML: () => rowHTML,
  rowHid: () => rowHid,
  rowTitle: () => rowTitle,
  setPeekKid: () => setPeekKid,
  setPeekPar: () => setPeekPar,
  settleFolds: () => settleFolds,
  settleGone: () => settleGone,
  settleKids: () => settleKids,
  settleLocks: () => settleLocks,
  settleMidFolds: () => settleMidFolds,
  settleSums: () => settleSums,
  settleSwitches: () => settleSwitches,
  shareCards: () => shareCards,
  shareWords: () => shareWords,
  smallScreen: () => smallScreen,
  soleList: () => soleList,
  stagePositions: () => stagePositions,
  subTwin: () => subTwin,
  subTwins: () => subTwins,
  subTwinsOf: () => subTwinsOf,
  swKey: () => swKey,
  syncLocked: () => syncLocked,
  titleTwins: () => titleTwins,
  titleTwinsOf: () => titleTwinsOf,
  ttlHTML: () => ttlHTML,
  twinTitled: () => twinTitled,
  underNeed: () => underNeed,
  unlockMorph: () => unlockMorph,
  unseen: () => unseen,
}, {
  SHARE_WORD: v => (SHARE_WORD = v),
  lastDis: v => (lastDis = v),
  lastGone: v => (lastGone = v),
  lastOpen: v => (lastOpen = v),
  lastVis: v => (lastVis = v),
  overMemoOf: v => (overMemoOf = v),
  peekKid: v => (peekKid = v),
  peekPar: v => (peekPar = v),
  posCache: v => (posCache = v),
  relockFolds: v => (relockFolds = v),
  relockRedraw: v => (relockRedraw = v),
  renderList: v => (renderList = v),
  subTwins: v => (subTwins = v),
  subTwinsOf: v => (subTwinsOf = v),
  titleTwins: v => (titleTwins = v),
  titleTwinsOf: v => (titleTwinsOf = v),
});
