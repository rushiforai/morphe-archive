"use strict";
// Which settings each tab holds (buildMembers), sub-options (buildKids) and each setting's tab (sectionOf).
import "./playback.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { SECTIONS, grouped, groupOf, A, PREF, CAT, section, state, classicParentsOk } from "../core.js";
import { inVersion, availOk } from "./version.js";
import { MEMBERS, setMEMBERS } from "../demos/more.js";
import { unmetClauses, availKeys } from "../list.js";

function inScope(p, scopes) { return scopes.some(([s, sub]) => p.screen === s && (p.subScreen || null) === sub); }
// Settings without a preview or animation that sit in the main list of a Morphe screen but belong with
// another tab's settings (Max, Nov 20: organised by where they act, not by Morphe's menu)
const MISC_HOME = {
  morphe_seek_notification_media_fast_forward_length: "miniplayer", morphe_seek_notification_media_rewind_length: "miniplayer",
  // Ghost mode's buttons: "Play in Ghost mode" in a video's three-dot menu (the Home feed's menu) and the top bar toggle;
  // the player button already sits with the player's overlay buttons (Max, Dec 3: own tab + buttons where they show)
  morphe_ghost_play_flyout_button: "feed", morphe_ghost_play_toolbar_button: "nav",
};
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
    // any tab; the catalogue had filed it under Shorts, where it did nothing (Max, Nov 25)
    if (p.locationConfidence === "root") continue;
    // a Morphe sub-screen no screen here names yet (Morphe 2.5.0-dev.8 added Hold gesture, Casting, Ghost mode, Duration
    // filter...) goes where its Morphe screen's own settings are (Player: Behaviour, Feed: Home, General: App look), as
    // in Morphe, not to Miscellaneous (Max, Dec 2: check the new settings sit where Morphe puts them)
    // a setting that sits beside its parent on the parent's Morphe screen goes where that parent went (Glass navigation
    // bar edge, new in Morphe 2.5.0-dev.8, follows Enable glass navigation bar to the Navigation bar tab; it had
    // landed in App look, where the parent is not: Max, Dec 2, it looked missing)
    const par = (p.parents || []).find(x => !x.covered && x.mode !== "not" && A[x.key] && assigned.has(x.key) && PREF[x.key].screen === p.screen && PREF[x.key].subScreen === p.subScreen);
    const s = (par && SECTIONS.find(s => s.id === A[par.key].section)) || SECTIONS.find(s => s.id === MISC_HOME[p.key]) || SECTIONS.find(s => s.scopes && inScope(p, s.scopes))
      || (p.subScreen ? SECTIONS.find(s => s.scopes && inScope({ screen: p.screen, subScreen: null }, s.scopes)) : null);
    (s ? MEMBERS[s.id].misc : MEMBERS.misc.misc).push(p.key);
  }
  // a screen that lists settings of other screens again (a SECTIONS entry with keys(): they keep their own screen)
  for (const s of SECTIONS) if (s.keys) MEMBERS[s.id].misc = s.keys().filter(k => PREF[k] && inVersion(k));
  buildKids();
}
// Sub-options: a setting that depends on another setting of the same screen sits under it,
// offset, and only shows while that dependency is met. MANUAL_PARENT adds groupings that
// Morphe does not express as a dependency.
const MANUAL_PARENT = {
  // the list of speeds is what the custom speed menu shows
  morphe_custom_playback_speeds: { key: "morphe_custom_speed_menu" },
  // restoring free pinch zoom means nothing while pinch is switched off altogether
  morphe_restore_pinch_to_zoom: { key: "morphe_disable_fullscreen_zoom_gesture", mode: "not" },
  morphe_player_overlay_opacity: { key: "morphe_hide_player_control_buttons_background", always: true },
  // the clear button belongs with Loop count (Morphe has them on one screen); it works whether or not the
  // loop count is on, so it always shows in that card (Max, Nov 24)
  morphe_loop_count_clear: { key: "morphe_loop_count", always: true },
  // with the swap on, Create lives in the top bar (its own toggle there); this one only acts on the bottom bar
  morphe_hide_create_button: { key: "morphe_swap_create_with_notifications_button", mode: "not" },
  morphe_hide_toolbar_notification_button: { key: "morphe_swap_create_with_notifications_button", mode: "not" },
};
// Navigation bar style is its own card above Glass navigation bar (Max, Nov 25): nested in the glass card,
// its Opaque made the glass bar unavailable and took the glass bar and Narrow navigation buttons with it
const NOT_PARENT = {};
// Two settings that are alternatives, not a setting and its sub-option: the second stays its own row,
// greyed out (with its lock) while the first is on. Enhanced Ambient mode takes the place of Ambient mode,
// so nesting "Ambient mode" under "Enhanced Ambient mode" read as one of Enhanced's options (Max, Nov 23 PM).
// The top bar's Create and Notifications buttons depend on the swap, a navigation bar card, but they sit with the other
// top bar cards, not inside the Navigation bar group (Max, Dec 1: "Notifications button" in the navigation bar
// group said "Toolbar")
const NO_NEST = new Set(["morphe_disable_ambient_mode", "morphe_hide_toolbar_create_button", "morphe_hide_toolbar_notification_button"]);
let DIRECT_PARENT = {};
let PARENT_OF = {}, KIDS = {};
function buildKids() {
  PARENT_OF = {}; KIDS = {};
  const peersOf = {};
  for (const s of SECTIONS) {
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
      const ok = x => x !== k && x !== NOT_PARENT[k] && set.has(x);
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
      // locked with Home videos by keywords on, Max, Dec 1)
      // Unless Morphe names it as one of them's sub-setting: a key that extends one parent's key belongs under that
      // parent, whichever of the others can unlock it too (Max, Dec 2, round 14: Use on any external display,
      // morphe_change_form_factor_car_display_any, is Automotive layout on car displays' sub-setting; the same for
      // Avoid display cutout under Hide status bar, and any new setting Morphe names so)
      const anyAll = (PREF[k].parents || []).filter(x => x.mode === "any").map(x => x.key).filter(ok);
      const named = anyAll.filter(x => k.startsWith(x + "_"));
      const anyPs = named.length ? [] : anyAll;
      const peers = anyPs.length > 1;
      if (peers) peersOf[k] = anyPs;
      const ps = named.length ? named : (PREF[k].parents || []).map(x => x.key).filter(ok).filter(x => !peers || !anyPs.includes(x));
      // and of a chain, the deepest: the one that needs the most of the others (Display area in portrait needs
      // Niconico comments, Show in portrait and Separate settings for portrait: it belongs under the last, which
      // needs both others; picking the first match put it under Show in portrait, above its real parent, Max, Nov 24)
      // The same goes for a rule that needs several settings at once: DeepL API key needs Translate live chat
      // AND Translation provider set to DeepL, and belongs under the provider, which itself needs the switch
      // (it spawned under the switch, far from the menu that unlocks it, Max, Dec 1)
      const upOf = x => new Set([...(PREF[x]?.parents || []).map(z => z.key), ...(PREF[x] ? avOf(x)[1] : [])]);
      const deepest = list => { const needs = x => list.filter(y => y !== x && upOf(x).has(y)).length; return list.reduce((b, x) => needs(x) > (b ? needs(b) : 0) ? x : b, null) || list[0]; };
      const near = ps.length ? deepest(ps) : null;
      const par = MANUAL_PARENT[k] && set.has(MANUAL_PARENT[k].key) ? MANUAL_PARENT[k].key : near || (shared || peers ? null : deepest(avKeys));
      if (par && !NO_NEST.has(k)) PARENT_OF[k] = par;
    }
  }
  // A setting unlocked by any of several peers comes after the last of them, as a sub-option comes after its parent
  // (Max, Dec 2: Use on any external display, used with Automotive layout or Auto-hide navigation bar on car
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
  // which hid the style itself, so it could not be set back (Max, Nov 25)
  if (!classicParentsOk(k)) return false;
  // unavailable because of a setting beside it, not above it (the glass bar while Navigation bar style is
  // Opaque): the card stays, locked, and leads to that setting; only a parent's state folds a card away
  if (!availOk(k) && !(from && availKeys(k).includes(from)) && availBlockedByParent(k)) return false;
  // a sub-sub-option also hides with its own parent
  const d = DIRECT_PARENT[k];
  return !d || !PARENT_OF[d] || depth > 6 || kidVisible(d, depth + 1, k);
}
const sectionKeys = () => MEMBERS[section] ? [...MEMBERS[section].live, ...MEMBERS[section].misc] : [];
const sectionOf0 = k => SECTIONS.find(s => !s.keys && (MEMBERS[s.id].live.includes(k) || MEMBERS[s.id].misc.includes(k)))?.id || "misc";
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
export { buildMembers, DIRECT_PARENT, PARENT_OF, KIDS, kidVisible, sectionKeys, sectionOf, placeLabel };
expose({ inScope: () => inScope, MISC_HOME: () => MISC_HOME, buildMembers: () => buildMembers,
  MANUAL_PARENT: () => MANUAL_PARENT, NOT_PARENT: () => NOT_PARENT, NO_NEST: () => NO_NEST,
  DIRECT_PARENT: () => DIRECT_PARENT, PARENT_OF: () => PARENT_OF, KIDS: () => KIDS, buildKids: () => buildKids,
  availBlockedByParent: () => availBlockedByParent, kidVisible: () => kidVisible, sectionKeys: () => sectionKeys,
  sectionOf0: () => sectionOf0, screenSecCache: () => screenSecCache, screenSection: () => screenSection,
  sectionOf: () => sectionOf, placeLabel: () => placeLabel },
  { inScope: v => (inScope = v), buildMembers: v => (buildMembers = v), DIRECT_PARENT: v => (DIRECT_PARENT = v),
  PARENT_OF: v => (PARENT_OF = v), KIDS: v => (KIDS = v), buildKids: v => (buildKids = v),
  availBlockedByParent: v => (availBlockedByParent = v), kidVisible: v => (kidVisible = v),
  screenSection: v => (screenSection = v), placeLabel: v => (placeLabel = v) });
