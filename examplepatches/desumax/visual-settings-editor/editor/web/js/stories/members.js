"use strict";
// Which settings each tab holds (buildMembers), sub-options (buildKids) and each setting's tab (sectionOf).
import "./new-posts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ext, expose } from "../env.js";
import { SECTIONS, grouped, groupOf, A, PREF, CAT, section, state, isHideKey, replaced,
  classicParentsOk } from "../core.js";
import { MISC_HOME, MANUAL_PARENT, MAIN_SWITCH, NO_NEST, RELATED } from "../list-layout.js";
import { inVersion, availOk } from "./version.js";
import { NEW_TAB } from "./misc.js";
import { MEMBERS, setMEMBERS } from "../demos/more.js";
import { unmetClauses, availKeys } from "../list-needs.js";

function inScope(p, scopes) { return scopes.some(([s, sub]) => p.screen === s && (p.subScreen || null) === sub); }
let goneTo = new Map();
function buildMembers() {
  setMEMBERS({});
  SECTIONS.forEach(s => (MEMBERS[s.id] = { live: [], misc: [] }));
  const assigned = new Set();
  // scenarios are written for "playback"; the ones of Morphe's Player screen belong to the Behaviour tab
  for (const k in A) if (A[k].section === "playback" && PREF[k] && PREF[k].screen !== "VIDEO") A[k].section = "behaviour";
  for (const k in A) if (PREF[k] && MEMBERS[A[k].section] && inVersion(k)) { MEMBERS[A[k].section].live.push(k); assigned.add(k); }
  for (const p of CAT.preferences) {
    if (assigned.has(p.key) || !inVersion(p.key) || p.type === "screen") continue; // sub-screen links are navigation, not settings
    // the settings' own top row (Morphe's "About": version and links, above every screen) is no setting of
    // any tab; the catalogue had filed it under Shorts, where it did nothing
    if (p.locationConfidence === "root") continue;
    // a Morphe sub-screen no screen here names yet (Morphe 2.5.0-dev.8 added Hold gesture, Casting, Ghost mode, Duration
    // filter...) goes where its Morphe screen's own settings are (Player: Behaviour, Feed: Home, General: App look), as
    // in Morphe, not to Miscellaneous (check the new settings sit where Morphe puts them)
    // a setting that sits beside its parent on the parent's Morphe screen goes where that parent went (Glass navigation
    // bar edge, new in Morphe 2.5.0-dev.8, follows Enable glass navigation bar to the Navigation bar tab; it had
    // landed in App look, where the parent is not: it looked missing)
    const par = (p.parents || []).find(x => !x.covered && x.mode !== "not" && A[x.key] && assigned.has(x.key) && PREF[x.key].screen === p.screen && PREF[x.key].subScreen === p.subScreen);
    const s = (par && SECTIONS.find(s => s.id === A[par.key].section)) || SECTIONS.find(s => s.id === MISC_HOME[p.key]) || SECTIONS.find(s => s.scopes && inScope(p, s.scopes))
      || (p.subScreen ? SECTIONS.find(s => s.scopes && inScope({ screen: p.screen, subScreen: null }, s.scopes)) : null);
    (s ? MEMBERS[s.id].misc : MEMBERS.misc.misc).push(p.key);
  }
  // a screen that lists settings of other screens again (a SECTIONS entry with keys(): they keep their own screen)
  for (const s of SECTIONS) if (s.keys) MEMBERS[s.id].misc = s.keys().filter(k => PREF[k] && inVersion(k));
  // A row the newest Morphe no longer has is not listed either: a Morphe that still has it, or has it again, brings it back by
  // itself (app-pre.js applyLive takes removedIn off), with its story, which stays (DECISIONS.md, Dec 19)
  goneTo = new Map(); // (no row, but their stories and the search for their screen still know where they were)
  for (const s of SECTIONS) for (const part of ["live", "misc"]) MEMBERS[s.id][part] = MEMBERS[s.id][part].filter(k => { if (!replaced(k) && (!PREF[k].removedIn || ext.everyRow)) return true; if (!s.keys) goneTo.set(k, s.id); return false; });
  buildKids();
  secIndexOf = null; // membership changed: sectionOf0 indexes it again
}
// Sub-options: a setting that depends on another setting of the same screen sits under it,
// offset, and only shows while that dependency is met. MANUAL_PARENT adds groupings that
// Morphe does not express as a dependency, NO_NEST settings never nest (list-layout.js).
let DIRECT_PARENT = {};
// several settings that are the places of one feature: their keys share a stem (hide_videos_by_duration_home / _search)
// (after a verb any setting may start with: hide_watched_videos and hide_videos_by_duration_home are not one feature)
const samePlaces = ks => { const w = ks.map(x => x.replace(/^morphe_(?:(?:hide|show|disable|enable|remove)_)?/, "").split("_")[0]); return w.every(a => a === w[0]); };
let PARENT_OF = {}, KIDS = {};
function buildKids() {
  PARENT_OF = {}; KIDS = {};
  const peersOf = {};
  for (const s of SECTIONS) {
    // (New lists settings of every tab together: what unlocks what is read in their own tabs. The player's switches under
    // Liquid glass, General, hung under Hide control buttons background, Player, once both were new)
    if (s.id === NEW_TAB) continue;
    const keys = [...MEMBERS[s.id].live, ...MEMBERS[s.id].misc], set = new Set(keys);
    const avOf = k => { const av = String(PREF[k].availability || ""); return [av, [...new Set([...(PREF[k].availabilityParents || []), ...[...av.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1])])].filter(x => x !== k && set.has(x))]; };
    // Peers: settings that together unlock something ("any swipe zone is on"). When only ONE of the peers
    // also has a dependent of its own (the top zone's height), nesting it would give that peer a lock pill
    // the others lack although they unlock the same menu, so that dependent stays a plain greyed row too.
    const families = [], soloKids = {};
    for (const k of keys) {
      const [av, ks] = avOf(k);
      if (ks.length > 1 && av.includes("||")) families.push(ks);
      else if (ks.length === 1) (soloKids[ks[0]] = soloKids[ks[0]] || []).push(k);
    }
    const lonePeerKid = k => { const [av, ks] = avOf(k); if (ks.length !== 1 || av.includes("||")) return false; const p = ks[0];
      return soloKids[p].length === 1 && families.some(f => f.includes(p) && f.every(m => m === p || !soloKids[m])); };
    for (const k of keys) {
      const ok = x => x !== k && set.has(x);
      const av = String(PREF[k].availability || "");
      const avKeys = lonePeerKid(k) ? [] : avOf(k)[1].filter(ok);
      // a setting that unlocks when ANY of several settings is on (DeArrow titles in any place, any swipe
      // zone) is not a sub-option of one of them: nesting it under the first made it pop up under a
      // parent that was never touched. It stays a normal row that is greyed out until one is on.
      const shared = avKeys.length > 1 && av.includes("||");
      // with several required parents, the nearest one is the one that itself needs the others
      // (Audio time stretching needs the speed menu and Audio pitch controls: it belongs under the latter)
      // Morphe's "any of these" parents work the same way: Keywords to hide is used when any of the four keyword
      // switches is on, so it hangs under none of them (it was nested under Comments by keywords alone and stayed
      // locked with Home videos by keywords on)
      // Unless Morphe names it as one of them's sub-setting: a key that extends one parent's key belongs under that
      // parent, whichever of the others can unlock it too (Use on any external display,
      // morphe_change_form_factor_car_display_any, is Automotive layout on car displays' sub-setting; the same for
      // Avoid display cutout under Hide status bar, and any new setting Morphe names so)
      const anyAll = (PREF[k].parents || []).filter(x => x.mode === "any").map(x => x.key).filter(ok);
      const named = anyAll.filter(x => k.startsWith(x + "_"));
      const anyPs = named.length ? [] : anyAll;
      const peers = anyPs.length > 1;
      if (peers) peersOf[k] = anyPs;
      // a switch the setting needs Off doesn't hold it, unless the switch hides something (its On shows the part, as the
      // clean design says it): Narrow navigation buttons needs Glass navigation bar Off, and sat under it, locked as soon
      // as its parent was switched on; it belongs under Navigation bar, whose Show it does need
      const offOnly = x => (PREF[k].parents || []).some(z => z.key === x && z.mode === "not") && !isHideKey(x);
      const ps = named.length ? named : (PREF[k].parents || []).map(x => x.key).filter(ok).filter(x => !peers || !anyPs.includes(x)).filter(x => !offOnly(x));
      // and of a chain, the deepest: the one that needs the most of the others (Display area in portrait needs
      // Niconico comments, Show in portrait and Separate settings for portrait: it belongs under the last, which
      // needs both others; picking the first match put it under Show in portrait, above its real parent)
      // The same goes for a rule that needs several settings at once: DeepL API key needs Translate live chat
      // AND Translation provider set to DeepL, and belongs under the provider, which itself needs the switch
      // (it spawned under the switch, far from the menu that unlocks it)
      const upOf = x => new Set([...(PREF[x]?.parents || []).map(z => z.key), ...(PREF[x] ? avOf(x)[1] : [])]);
      const deepest = list => { const needs = x => list.filter(y => y !== x && upOf(x).has(y)).length; return list.reduce((b, x) => needs(x) > (b ? needs(b) : 0) ? x : b, null) || list[0]; };
      const near = ps.length ? deepest(ps) : null;
      // Peers that are different settings, not the places of one feature (Watched videos and Toolbar toggle both unlock
      // Home, Subscriptions, Search results, Channel pages and Watched percentage): what they unlock is theirs, a
      // sub-setting of the last of them, where it sits ("'Watched videos' and 'Toolbar toggle' appear to unlock several
      // settings but these are not listed as sub settings ... this cannot keep happening", Max, Dec 10). Place switches
      // of one feature share their key's stem (Home / Search results / Subscriptions videos by duration, the swipe zones,
      // DeArrow's places, the keyword switches): what they unlock is shared by all the places and stays a plain row, as
      // approved. Its lock still follows Morphe's "any of them" (classicParentsOk).
      const fam = peers ? anyPs : shared ? avKeys : null;
      const pairPar = fam && !samePlaces(fam) ? fam.reduce((a, x) => keys.indexOf(x) > keys.indexOf(a) ? x : a) : null;
      const par = MANUAL_PARENT[k] && set.has(MANUAL_PARENT[k].key) ? MANUAL_PARENT[k].key : near || pairPar || (shared || peers ? null : deepest(avKeys));
      if (par && !NO_NEST.has(k)) PARENT_OF[k] = par;
    }
  }
  // A setting unlocked by any of several peers comes after the last of them, as a sub-option comes after its parent
  // (Use on any external display, used with Automotive layout or Auto-hide navigation bar on car
  // displays, sat between the two, above the second; every such setting, new ones included, follows its peers)
  for (const s of SECTIONS) for (const part of ["live", "misc"]) {
    const arr = MEMBERS[s.id][part];
    for (const k of [...arr]) {
      const ps = peersOf[k]; if (!ps) continue;
      const last = Math.max(...ps.map(x => arr.indexOf(x))), i = arr.indexOf(k);
      if (last > i) { arr.splice(i, 1); arr.splice(last, 0, k); }
    }
  }
  DIRECT_PARENT = { ...PARENT_OF };
  for (const k in PARENT_OF) { let r = PARENT_OF[k], g = 0; while (PARENT_OF[r] && g++ < 6) r = PARENT_OF[r]; PARENT_OF[k] = r; }
  for (const k in PARENT_OF) (KIDS[PARENT_OF[k]] = KIDS[PARENT_OF[k]] || []).push(k);
  // (one parent's related sub-settings in their RELATED order, where the first of them stands)
  for (const g of RELATED) {
    const ks = KIDS[PARENT_OF[g[0]]], own = ks ? g.filter(k => ks.includes(k)) : [];
    if (own.length > 1) ks.splice(0, ks.length, ...ks.flatMap(k => !own.includes(k) ? [k] : k === ks.find(x => own.includes(x)) ? own : []));
  }
}
function availBlockedByParent(k) {
  const up = new Set(); let d = DIRECT_PARENT[k], g = 0; while (d && g++ < 8) { up.add(d); d = DIRECT_PARENT[d]; } if (PARENT_OF[k]) up.add(PARENT_OF[k]);
  const keys = unmetClauses(k).flatMap(c => [...c.matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1]));
  return !keys.length || keys.some(x => up.has(x)) || !keys.some(x => PREF[x] && inVersion(x));
}
function kidVisible(k, depth = 0, from = null) {
  const m = MANUAL_PARENT[k];
  if (m && m.always) return true;
  if (m && (m.mode === "not" ? !!state[m.key] : !state[m.key])) return false;
  // a parent that is unavailable only because of the sub-option asking does not take that sub-option with
  // it: Navigation bar style sits in the glass bar's card, and its Opaque makes the glass bar unavailable,
  // which hid the style itself, so it could not be set back
  if (!classicParentsOk(k)) return false;
  // unavailable because of a setting beside it, not above it (the glass bar while Navigation bar style is
  // Opaque): the card stays, locked, and leads to that setting; only a parent's state folds a card away
  if (!availOk(k) && !(from && availKeys(k).includes(from)) && availBlockedByParent(k)) return false;
  // a sub-sub-option also hides with its own parent
  const d = DIRECT_PARENT[k];
  return !d || !PARENT_OF[d] || depth > 6 || kidVisible(d, depth + 1, k);
}
// on a tab with one main switch (MAIN_SWITCH): is k one of the settings it unlocks, drawn as a card of its own there
const underMain = k => !!PARENT_OF[k] && PARENT_OF[k] === MAIN_SWITCH[section];
// and that switch itself (none where this version of Morphe hasn't got it)
const mainSwitch = (sec = section) => KIDS[MAIN_SWITCH[sec]] ? MAIN_SWITCH[sec] : undefined;
const sectionKeys = (id = section) => MEMBERS[id] ? [...MEMBERS[id].live, ...MEMBERS[id].misc] : [];
// a key's screen: the first screen (in SECTIONS order, leaving out the ones that list other screens' settings
// again) whose members hold it. Indexed once per membership (buildMembers) instead of a scan per call
// (search, the list's grouping and locks look it up for every row).
let secIndex = null, secIndexOf = null;
const sectionOf0 = k => {
  if (secIndexOf !== MEMBERS) {
    secIndex = new Map(); secIndexOf = MEMBERS;
    for (const s of SECTIONS) if (!s.keys) for (const x of [...MEMBERS[s.id].live, ...MEMBERS[s.id].misc]) if (!secIndex.has(x)) secIndex.set(x, s.id); for (const [x, id] of goneTo) if (!secIndex.has(x)) secIndex.set(x, id);
  }
  return secIndex.get(k) || "misc";
};
// A Morphe sub-screen (Captions, Miniplayer...) is not a row: it leads to the editor screen that
// holds most of its settings.
const screenSecCache = {};
function screenSection(k) {
  if (screenSecCache[k]) return screenSecCache[k];
  const n = {};
  for (const p of CAT.preferences) if (p.subScreen === k && p.type !== "screen" && inVersion(p.key)) { const s = sectionOf0(p.key); n[s] = (n[s] || 0) + 1; }
  const best = Object.entries(n).sort((a, b) => b[1] - a[1])[0];
  return (screenSecCache[k] = best ? best[0] : "misc");
}
const sectionOf = k => PREF[k] && PREF[k].type === "screen" ? screenSection(k) : sectionOf0(k);
// Where a screen is, in the words of the current layout: "Captions", or "Playback › Captions" with tabs.
function placeLabel(id) {
  if (grouped) { const g = groupOf(id), t = g.tabs.find(([x]) => x === id); return `${g.title} › ${t ? t[1] : id}`; }
  return SECTIONS.find(s => s.id === id)?.title || "Other";
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { buildMembers, DIRECT_PARENT, PARENT_OF, KIDS, kidVisible, underMain, mainSwitch, sectionKeys, sectionOf,
  placeLabel };
expose({ inScope: () => inScope, goneTo: () => goneTo, buildMembers: () => buildMembers,
  DIRECT_PARENT: () => DIRECT_PARENT, samePlaces: () => samePlaces, PARENT_OF: () => PARENT_OF, KIDS: () => KIDS,
  buildKids: () => buildKids, availBlockedByParent: () => availBlockedByParent, kidVisible: () => kidVisible,
  underMain: () => underMain, mainSwitch: () => mainSwitch, sectionKeys: () => sectionKeys, secIndex: () => secIndex,
  secIndexOf: () => secIndexOf, sectionOf0: () => sectionOf0, screenSecCache: () => screenSecCache,
  screenSection: () => screenSection, sectionOf: () => sectionOf, placeLabel: () => placeLabel },
  { inScope: v => (inScope = v), goneTo: v => (goneTo = v), buildMembers: v => (buildMembers = v),
  DIRECT_PARENT: v => (DIRECT_PARENT = v), PARENT_OF: v => (PARENT_OF = v), KIDS: v => (KIDS = v),
  buildKids: v => (buildKids = v), availBlockedByParent: v => (availBlockedByParent = v),
  kidVisible: v => (kidVisible = v), secIndex: v => (secIndex = v), secIndexOf: v => (secIndexOf = v),
  screenSection: v => (screenSection = v), placeLabel: v => (placeLabel = v) });
