"use strict";
// What a locked setting needs: its lock line and the rule's unmet parts.
import "./list-controls.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ext, expose } from "./env.js";
import { I, esc, PREF, section, state, SHOWS_NOTHING_UNLESS, classicParentsOk, shownTitle, stateWord } from "./core.js";
import { needsTablet, evalRule, inVersion, deviceWhy, ruleVal } from "./stories/version.js";
import { sectionOf } from "./stories/members.js";
import { whereOf, entryLabelOf, fewNames } from "./list-controls.js";
import { borrowed } from "./list-changes.js";

function shortNeed(k) {
  if (parentsSay(k)) {
    // Morphe's "any of these" parents are all named (Use on any external display named only Automotive
    // layout, though Auto-hide navigation bar on car displays unlocks it too), when none of them is on
    const anyPs = PREF[k].parents.filter(x => x.mode === "any" && PREF[x.key]), offAll = PREF[k].parents.filter(x => x.mode !== "any").every(x => x.mode === "not" ? !state[x.key] : !!state[x.key]);
    if (anyPs.length > 1 && offAll) return `Needs ${anyPs.map(x => `“${shownTitle(x.key)}”`).join(" or ")} ${stateWord(anyPs[0].key, true)}`;
    const b = PREF[k].parents.find(x => x.mode === "not" ? !!state[x.key] : !state[x.key]) || PREF[k].parents[0]; return `Needs “${shownTitle(b.key)}” ${stateWord(b.key, b.mode !== "not")}`; // the setting named, not "Parent setting"
  }
  if (needsTablet(k)) return "Only on tablets and large screens";
  { const er = editorRuleUnmet(k); if (er && er.short) return er.short; } // (one of YouTube's own settings: core.js ytAppRules)
  // what unlocks it, named ("Parent setting must be enabled" under a theme whose custom colour
  // needs the choice Custom read as a switch somewhere else)
  const c = unmetClauses(k)[0], keys = c ? [...new Set([...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1]))].filter(x => PREF[x] && inVersion(x)) : [];
  if (keys.length === 1) {
    const x = keys[0], vals = [...new Set([...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => m[1]))];
    const ls = vals.map(v => entryLabelOf(x, v)).filter(Boolean);
    if (ls.length) return `Needs ${ls.map(l => `“${l}”`).join(" or ")} in “${shownTitle(x)}”`;
    const nl = notVals(c, x).map(v => entryLabelOf(x, v)).filter(Boolean);
    if (nl.length) return `Needs “${shownTitle(x)}” other than ${nl.map(l => `“${l}”`).join(" or ")}`;
    if (PREF[x].type === "boolean") return `Needs “${shownTitle(x)}” ${stateWord(x, !new RegExp(`!\\s*\\(?S\\("${x}"`).test(c))}`;
  } else if (keys.length > 1 && c.includes("||")) {
    // one value in any of several settings (a Speed swipe zone on the left, right or top): they are marked
    const ls = [...new Set(keys.flatMap(x => [...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => entryLabelOf(x, m[1]))))];
    if (ls.length === 1 && ls[0]) return `Needs “${ls[0]}” in one of the marked settings`;
    // any choice but one in any of several settings (a swipe gesture other than Off on the left, right or top)
    const nl = [...new Set(keys.flatMap(x => notVals(c, x).map(v => entryLabelOf(x, v))))];
    // any of several switches on (a DeArrow title place)
    if (!ls.length && !nl.length && keys.every(x => PREF[x].type === "boolean") && !/!\s*\(?S\(/.test(c)) { const on = stateWord(keys[0], true);
      return keys.some(x => sectionOf(x) === section) ? `Needs one of the marked settings ${on}` : `Needs ${fewNames(keys)} ${on}`; }
    if (!ls.length && nl.length === 1 && nl[0]) return keys.some(x => sectionOf(x) === section) ? `Needs one of the marked settings other than “${nl[0]}”` : `Needs ${fewNames(keys)} other than “${nl[0]}”`;
  }
  { const ln = liveNeeds(k); if (!keys.length && ln.length === 1 && typeof ln[0][1] === "boolean") return `Needs “${shownTitle(ln[0][0])}” ${stateWord(ln[0][0], ln[0][1])}`; }
  // the setting to change, named, never "Parent setting must be enabled" (the lock with no named setting)
  const b = blockerOf(k); if (b) return `Needs a change in “${shownTitle(b)}”`;
  return "Not available with the current settings";
}
// Part of what the setting does is done by a patch this build doesn't have (app-pre.js markPartPatches:
// "Hide movies section" On, movies still on Home without "Hide ads"): the card says so in the warning colour,
// so the switch doesn't promise more than it does. Only in the app, where Morphe says which rows exist.
const partLine = k => { const m = PREF[k] && PREF[k].partMissing; return m && m.length ? `<div class="sum need part">${I("info")}<span>Works only in part: needs the ${m.map(n => `“${esc(n)}”`).join(" and ")} patch${m.length > 1 ? "es" : ""}, which this build doesn't have</span></div>` : ""; };
function needText(k) {
  if (parentsSay(k)) { const any = PREF[k].parents.filter(x => x.mode === "any"), all = PREF[k].parents.filter(x => x.mode !== "any"), say = x => `“${esc(shownTitle(x.key))}” set to ${stateWord(x.key, x.mode !== "not")}${whereOf(x.key)}`;
    return "Needs " + [...all.map(say), ...(any.length ? [any.map(say).join(" or ")] : [])].join(", "); } // Morphe's "any of these": one of them is enough
  if (needsTablet(k)) return deviceWhy(k); // one wording for every device lock
  const er = editorRuleUnmet(k); if (er) return er.need;
  const un = unmetClauses(k).map(clauseText).filter(Boolean);
  if (un.length) return "Needs " + un.join(" and ");
  const ln = liveNeeds(k), say = ([x, want]) => `“${esc(shownTitle(x))}”${typeof want === "boolean" ? ` set to ${stateWord(x, want)}` : ""}${whereOf(x)}`;
  if (ln.length) { const sure = ln.filter(n => typeof n[1] === "boolean"), open = ln.filter(n => typeof n[1] !== "boolean");
    return "Needs " + [...sure.map(say), ...(open.length ? ["a change in " + open.map(say).join(" or ")] : [])].join(" and "); }
  const ap = (PREF[k].availabilityParents || []).filter(x => PREF[x]);
  return ap.length ? `Not available with the current ${ap.map(x => `“${esc(shownTitle(x))}”`).join(", ")}` : "Not available here";
}
// What Morphe itself says holds k locked now, in the app (LiveSettings.blockedBy, sent with every availability answer):
// the settings of the parts of its rule that are not met, each with the value it needs, or null where only Morphe's
// code knows. It names the lock of a setting the catalogue doesn't know or reads differently on this build (Dec 18,
// Glass player controls background, new in Morphe: "Not available with the current settings", a toast "Not available
// here" and no way to Hide player controls background, which locked it). The catalogue's own rule is named first.
// (what a row of its own sets: logging in to Discord stores the token Morphe's rules ask for)
const SET_BY = { morphe_discord_rpc_refresh_token: "morphe_discord_rpc_account" };
// What is said holds for any rule a later Morphe brings, whatever its settings are called (Dec 28: "refine the logic for future
// settings so they don't have these issues when users patch with new morphe patches versions"): nothing that already is as it
// must be is asked for, and what only may be the cause comes after what must be.
const isSwitch = x => PREF[x].type === "boolean", met = ([x, want]) => typeof want === "boolean" && isSwitch(x) && !!state[x] === want;
function liveNeeds(k) {
  const all = Object.entries((ext.liveWhy || {})[k] || {}).map(([x, want]) => [SET_BY[x] || ext.editorKey(x), want]).filter(([x]) => PREF[x] && x !== k);
  let out = all.filter(n => !met(n)); if (!out.length) out = all; // (Morphe's answer to a change made just now is still on its way)
  // named without a value: a switch that is on is not what is missing while another is off (Player and miniplayer buttons,
  // held by Glass player controls background, was said to need Liquid glass, which was on); else a list goes before it
  const open = ([x, want]) => want == null, on = n => open(n) && isSwitch(n[0]) && !!state[n[0]];
  if (out.some(n => open(n) && isSwitch(n[0]) && !state[n[0]])) out = out.filter(n => !on(n));
  out.sort((a, b) => on(a) - on(b));
  // (the only one named, a switch: what it needs is its other side)
  if (out.length === 1 && open(out[0]) && isSwitch(out[0][0])) out = [[out[0][0], !state[out[0][0]]]];
  return out;
}
// an editor rule (core.js SHOWS_NOTHING_UNLESS) that keeps k locked now: its own words and the setting to change
const editorRuleUnmet = k => { const r = SHOWS_NOTHING_UNLESS[k]; return r && !evalRule(r.rule, ruleVal) ? r : null; };
// A Morphe availability rule split at its top-level "and"s, keeping the parts that are not met now
// (Glass miniplayer needs a bar miniplayer AND the glass navigation bar; it said "one of these", led
// to the first only, and setting it left the card locked with nothing more to do). Each part names its
// settings and the values that unlock it, and the lock leads to the first part still unmet.
function splitAnd(rule, op = "&") {
  let r = String(rule).trim();
  const wraps = t => { if (t[0] !== "(") return false; let d = 0, q = null; for (let i = 0; i < t.length; i++) { const c = t[i]; if (q) { if (c === q && t[i - 1] !== "\\") q = null; continue; } if (c === '"' || c === "'") q = c; else if (c === "(") d++; else if (c === ")" && --d === 0 && i < t.length - 1) return false; } return true; };
  while (wraps(r)) r = r.slice(1, -1).trim();
  const out = []; let d = 0, q = null, from = 0;
  for (let i = 0; i < r.length; i++) { const c = r[i]; if (q) { if (c === q && r[i - 1] !== "\\") q = null; continue; } if (c === '"' || c === "'") q = c; else if (c === "(") d++; else if (c === ")") d--; else if (!d && c === op && r[i + 1] === op) { out.push(r.slice(from, i).trim()); from = i + 2; i++; } }
  out.push(r.slice(from).trim());
  return out.filter(Boolean);
}
// In the app the row's rule is Morphe's live answer wrapped around the catalogue's (app-pre.js applyLive and
// simulateAvailability); the words come from the catalogue's own rule, kept in ext.catRules (on the phone
// a lock that needs two settings said only "Parent setting must be enabled": the wrapper hid the rule's "and"s)
const ruleText = k => { const c = ext.catRules; return c && k in c ? c[k] : PREF[k] && PREF[k].availability; };
const unmetClauses = k => toldOtherwise(k) ? [] : catClauses(k);
// The catalogue's rule or parents are of another Morphe than the app's: what they miss is none of what Morphe names. Then
// Morphe's answer is what is said and led to (a later release may give a setting it has long had another condition).
const badParents = k => (PREF[k].parents || []).filter(x => PREF[x.key] && (x.mode === "not") === !!state[x.key]).map(x => x.key);
function toldOtherwise(k) {
  const live = liveNeeds(k); if (!live.length) return false;
  const cat = [...(classicParentsOk(k) ? [] : badParents(k)), ...catClauses(k).flatMap(c => [...c.matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1]))];
  return cat.length > 0 && !cat.some(x => live.some(n => n[0] === x));
}
const parentsSay = k => !classicParentsOk(k) && !toldOtherwise(k); // the catalogue's parents name the lock
function catClauses(k) {
  const av = ruleText(k); if (!av) return [];
  return splitAnd(av).filter(isUnmet).flatMap(c => splitAnd(easiest(c)));
}
const isUnmet = c => { try { return !evalRule(c, ruleVal); } catch { return true; } };
// Of an "or", the ways that take the fewest changes, without what they already have: Icon to show original title & thumbnail
// opens with one title place On, or with a thumbnail place changed and Restore original titles On; all eleven were named as
// needed, and the first one touched opened it (Max, Dec 28: "while all the other settings listed were not touched")
function easiest(c) {
  const ways = splitAnd(c, "|"); if (ways.length < 2) return c;
  const todo = ways.map(w => splitAnd(w).filter(isUnmet).map(easiest)), cost = todo.map(t => t.every(x => /S\("/.test(x)) ? t.length : Infinity), least = Math.min(...cost);
  const kept = [...new Set(todo.filter((t, i) => cost[i] === least).map(t => t.join(" && ")))];
  return least === Infinity ? c : kept.length > 1 && least > 1 ? kept.map(t => `(${t})`).join(" || ") : kept.join(" || ");
}
// the values a rule says a setting must NOT have (S("x") != "OFF")
const notVals = (c, x) => [...new Set([...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*!==?\\s*"([^"]*)"`, "g"))].map(m => m[1]))];
function clauseText(c) {
  const keys = [...new Set([...c.matchAll(/S\("([^"]+)"\)/g)].map(m => m[1]))].filter(x => PREF[x] && inVersion(x));
  if (!keys.length) return "";
  const label = (x, v) => entryLabelOf(x, v);
  const one = x => {
    const vals = [...new Set([...c.matchAll(new RegExp(`S\\("${x}"\\)\\)?\\s*===?\\s*"([^"]*)"`, "g"))].map(m => m[1]))];
    if (vals.length) { const ls = vals.map(v => label(x, v)).filter(Boolean); return `“${esc(shownTitle(x))}” set to ${ls.length ? ls.join(" or ") : vals.join(" or ")}${whereOf(x)}`; }
    const nv = notVals(c, x); if (nv.length) { const ls = nv.map(v => label(x, v) || v); return `“${esc(shownTitle(x))}” set to anything but ${ls.join(" or ")}${whereOf(x)}`; }
    if (PREF[x].type === "boolean") return `“${esc(shownTitle(x))}” ${stateWord(x, !new RegExp(`!\\s*\\(?S\\("${x}"`).test(c))}${whereOf(x)}`;
    return `a different “${esc(shownTitle(x))}”${whereOf(x)}`;
  };
  // several settings, one of which is enough: what they share is said once, and of many only the first are named (Max, Dec 28)
  if (keys.length === 1 || !c.includes("||")) return keys.map(one).join(" and ");
  const name = x => `“${esc(shownTitle(x))}”`, rest = keys.map(x => one(x).replace(name(x), "").trimEnd()), same = rest.every(r => r === rest[0]), few = keys.length < 4;
  if (!same) return "one of " + (few ? keys.map(one).join(" or ") : `${one(keys[0])} or ${keys.length - 1} others`);
  return `one of ${few ? keys.map(name).join(", ").replace(/, ([^,]*)$/, " or $1") : `${keys.slice(0, 2).map(name).join(", ")} or ${keys.length - 2} others`}${rest[0]}`;
}
// The setting to visit so that k becomes available.
function blockerOf(k) {
  const p = PREF[k];
  if (parentsSay(k)) return (p.parents.find(x => x.mode === "not" ? !!state[x.key] : !state[x.key]) || p.parents[0]).key;
  const er = editorRuleUnmet(k); if (er && PREF[er.lead]) return er.lead;
  const un = unmetClauses(k), first = un.length ? [...un[0].matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1]) : [];
  // (where the catalogue's rule has nothing unmet, Morphe's own answer leads: a switch that is off first, which is
  // the one to change whether its rule wants all or any of several)
  // (liveNeeds has them in that order; a switch that is on is led to only where nothing else is named)
  const named = first.length ? [] : liveNeeds(k), ons = named.filter(([x, want]) => want == null && isSwitch(x) && !!state[x]), live = (ons.length < named.length ? named.filter(n => !ons.includes(n)) : named).map(n => n[0]);
  const cands = [...new Set(live.length ? live : [...first, ...availKeys(k)])].filter(x => PREF[x] && inVersion(x));
  // the setting Morphe's own description names first ("Requires the glass navigation bar": Glass
  // miniplayer took him to Miniplayer type), then one on this screen (e.g. a DeArrow title place) over one on
  // another screen
  return cands.find(x => namedIn(k, x)) || cands.find(x => sectionOf(x) === section) || cands[0] || null;
}
// a setting named where k's description says what it needs ("Requires the glass navigation bar"), by its title
// without a leading "Enable"
const NEEDS_SAID = /\b(?:requires?|needs?|only (?:works|available) (?:with|when)|depends on)\b[^.\n]*/gi;
const plainT = t => String(t || "").toLowerCase().replace(/['"‘’“”]/g, "").replace(/^enable\s+/, "").trim();
const namedIn = (k, x) => { const t = plainT(PREF[x]?.title), said = plainT((String(PREF[k].summary || "").match(NEEDS_SAID) || []).join(" ")); return t.length > 3 && said.includes(t); };
const availKeys = k => [...new Set([...(PREF[k].availabilityParents || []), ...[...String(PREF[k].availability || "").matchAll(/[SD]\("([^"]+)"\)/g)].map(m => m[1]), ...liveNeeds(k).map(n => n[0])])].filter(x => x !== k);
const dependsOn = (k, parent) => PREF[k].parents.some(x => x.key === parent) || availKeys(k).includes(parent);
// The setting on another screen that k was unlocked through (via the popup): k then offers "More" to reach it again.
const borrowedParent = k => [...PREF[k].parents.map(x => x.key), ...availKeys(k)].find(x => borrowed[section] && borrowed[section].has(x) && sectionOf(x) !== section);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { shortNeed, partLine, needText, liveNeeds, editorRuleUnmet, unmetClauses, toldOtherwise, blockerOf, availKeys,
  dependsOn, borrowedParent };
expose({ shortNeed: () => shortNeed, partLine: () => partLine, needText: () => needText, SET_BY: () => SET_BY,
  isSwitch: () => isSwitch, met: () => met, liveNeeds: () => liveNeeds, editorRuleUnmet: () => editorRuleUnmet,
  splitAnd: () => splitAnd, ruleText: () => ruleText, unmetClauses: () => unmetClauses, badParents: () => badParents,
  toldOtherwise: () => toldOtherwise, parentsSay: () => parentsSay, catClauses: () => catClauses,
  isUnmet: () => isUnmet, easiest: () => easiest, notVals: () => notVals, clauseText: () => clauseText,
  blockerOf: () => blockerOf, NEEDS_SAID: () => NEEDS_SAID, plainT: () => plainT, namedIn: () => namedIn,
  availKeys: () => availKeys, dependsOn: () => dependsOn, borrowedParent: () => borrowedParent },
  { shortNeed: v => (shortNeed = v), needText: v => (needText = v), liveNeeds: v => (liveNeeds = v),
  splitAnd: v => (splitAnd = v), toldOtherwise: v => (toldOtherwise = v), catClauses: v => (catClauses = v),
  easiest: v => (easiest = v), clauseText: v => (clauseText = v), blockerOf: v => (blockerOf = v) });
