"use strict";
// Search.
import "./rehearse.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose, ext } from "./env.js";
import { textOf } from "./text-plan.js";
import { hook } from "./hooks.js";
import { $, paint } from "./dom.js";
import {
  A,
  CAT,
  I,
  KIND_NAME,
  MERGED,
  NEEDS,
  PREF,
  SECTIONS,
  changedOnly,
  defaults,
  esc,
  replaced,
  section,
  selected,
  setPrefs,
  setSelected,
  shownTitle,
  state,
  stockOf,
  store,
  title,
} from "./core.js";
import { SCENES } from "./scenes/shared.js";
import { pickerOpen, setReturnTo } from "./scenes/sections.js";
import { deviceWhy, inYtVersion, offDevice } from "./stories/version.js";
import { stopScenario } from "./stories/section-order.js";
import { stopDemo } from "./demos/engine.js";
import { isAnimated } from "./demos/gestures.js";
import { MEMBERS } from "./demos/more.js";
import { PARENT_OF, placeLabel, sectionOf } from "./stories/members.js";
import { NO_PREVIEW_OK, chooseCard, discardPendingCards, drawTab, renderBar } from "./list.js";
import { renderStage, setPicker } from "./list-menu.js";
import { cleanSum, sumHtml, summaryFor, typedLinesOut } from "./list-words.js";
import { fmtSum } from "./list-controls.js";
import { renderList, smallScreen } from "./list-render.js";
import { readyTake } from "./ready.js";
import { PROXY_K, snack } from "./interactions.js";
import { cancelSwitch, goToSetting, switchSection } from "./select.js";
import { applyAppColors, applyLayout } from "./layout.js";

// ------------------------------------------------------------------ search
let searching = false, query = "";
function setQuery(v) { return (query = v); } // set from another file
// A search started on the screen menu and closed without opening a result goes back to the menu
// (it opened the screen of the last card used); search closes the menu while it is open.
let searchFromMenu = false;
// Back from a setting opened from the results returns to those results, where the list stood (Dec 9, Max: "pressing
// an item result, then going back should return the user to the search results"; Back went to the menu). The menu
// opening in between (list-menu.js setPicker) or another search forgets them. { q, top, menu }
// The same for a setting's own place opened from New (press.js goToPlace): { tab, top }
let fromResults = null;
const resultsBack = () => !!fromResults && !searching && !pickerOpen;
function forgetResults() { fromResults = null; }
function setFromResults(v) { return (fromResults = v); } // set from another file
function backToResults() {
  if (!resultsBack()) { fromResults = null; return false; }
  const { q, top, menu, tab } = fromResults; fromResults = null;
  if (tab) { switchSection(tab, () => { $("scroller").scrollTop = top; }); return true; }
  query = q; setSearch(true, true); searchFromMenu = menu; $("scroller").scrollTop = top;
  return true;
}
let searchFocus;
function setSearch(on, back = false) {
  if (on === searching) return;
  clearTimeout(searchFocus);
  if (on) {
    cancelSwitch(); discardPendingCards();
    // Search replaces the list. Closing it builds the actual destination, so an
    // early search never needs the boot-time draw queued behind the menu.
    ext.drawBehind = null;
    searchFromMenu = pickerOpen; fromResults = null;
  }
  searching = on;
  // the bar grows out of the search button to both sides, and shrinks back into it
  { const bar = $("searchBar"), b = bar.getBoundingClientRect(), r = $("btnSearch").getBoundingClientRect();
    if (b.width && r.width) { bar.style.setProperty("--cl", Math.max(0, r.left - b.left) + "px"); bar.style.setProperty("--cr", Math.max(0, b.right - r.right) + "px"); } }
  $("app").classList.toggle("searching", on);
  $("btnSearch").setAttribute("aria-expanded", String(on));
  $("q").tabIndex = on ? 0 : -1; $("qClose").tabIndex = on ? 0 : -1;
  if (on) {
    stopDemo(); stopScenario(); setPicker(false); $("q").value = query;
    // Returning to results keeps the keyboard closed.
    if (!back) searchFocus = setTimeout(() => { $("q").focus(); $("q").select(); }, 60);
    $("scroller").scrollTop = 0; renderList();
  } else {
    $("q").blur();
    // (a long screen comes back first page first, as in a tab switch: Feed was drawn whole in this one step, also when
    // only the menu was coming back over it)
    drawTab(() => { renderStage(); renderList(); }, 320, null, $("scroller").scrollTop);
    if (searchFromMenu) { searchFromMenu = false; setPicker(true); }
  }
}
const SEARCH_LITTLE = new Set(["a", "an", "the", "to", "in", "on", "of", "for", "and", "or", "into", "at", "by", "with"]);
// words that stand for each other in a search ("volume" and "sound" should find the same settings); a
// group's words only count as "the same" when typed whole, so a short prefix doesn't pull in a whole group
const SEARCH_SAME = [["swipe", "pull", "slide", "drag", "flick"], ["zoom", "pinch"], ["hide", "remove"], ["button", "btn"], ["fullscreen", "full"],
  ["volume", "sound", "audio", "loud", "loudness", "mute"], ["brightness", "bright", "dim"], ["speed", "rate", "fast", "slow"],
  ["quality", "resolution", "hd", "1080p", "4k"], ["comment", "chat"], ["subtitle", "caption", "cc"], ["notification", "alert"],
  ["thumbnail", "cover"], ["unblurred", "unblur", "uncensor"], ["colour", "color", "tint"], ["theme", "dark", "light", "night"], ["ad", "ads", "advert", "advertisement", "promotion", "sponsor"],
  ["download", "offline"], ["seek", "scrub", "skip", "jump"], ["loop", "repeat"], ["navigation", "nav"], ["landscape", "fullscreen", "rotate", "orientation"],
  ["translate", "translation", "language"], ["keyword", "word", "filter"], ["channel", "creator"], ["pip", "picture", "miniplayer", "mini"],
  ["transparency", "opacity", "transparent", "see"], ["size", "scale"], ["restart", "reboot"], ["autoplay", "auto"], ["short", "shorts", "reel"],
  ["playlist", "queue"], ["like", "dislike", "vote"], ["haptic", "vibration", "vibrate"], ["clock", "time", "timestamp"]];
const searchStem = w => { w = w.replace(/(?<=.)(?:ing|ed|es|s)$/, ""); if (w.length > 3) w = w.replace(/e$/, ""); return w.replace(/([b-df-hj-np-tv-z])\1$/, "$1"); };
// Typed plainly, a title in the app's own language is still found ("mas" finds "Más", "indirme" "İndirme"): accents are
// left off, one letter for one letter (toLowerCase alone makes two of "İ", which moved every mark after it by one). Only
// marks come off: a Korean syllable also splits into letters, and stays whole
const searchFold = t => String(t).replace(/[^\x00-\x7f]/g, c => { const b = c.normalize("NFD").replace(/\p{M}/gu, ""); return b.length === 1 ? b.toLowerCase()[0] : c; }).toLowerCase();
const searchStems0 = t => searchFold(t).replace(/[-_/·›.,:;()"“”']+/g, " ").split(/\s+/).filter(Boolean).map(searchStem);
// (the same text gives the same stems, and a search reads about 880 settings' text at every keystroke: remembered by
// the text itself, so a change in what a setting says, in its title or place, is simply another text)
const stemMemo = new Map();
const searchStems = t => { t = String(t); let r = stemMemo.get(t); if (!r) { if (stemMemo.size > 4000) stemMemo.clear(); stemMemo.set(t, r = searchStems0(t)); } return r; };
// the typed words, each as the stems that may stand for it: [stem, how far from what was typed (0 typed, 2 a word
// of its group)]
function searchTerms(q) {
  const raw = searchFold(q).replace(/[-_/·›.,:;()"“”']+/g, " ").split(/\s+/).filter(Boolean);
  const kept = raw.filter(w => !SEARCH_LITTLE.has(w));
  return (kept.length ? kept : raw).map(w => { const st = searchStem(w), grp = SEARCH_SAME.filter(g => g.some(x => searchStem(x) === st)).flat();
    return [[st, 0], ...[...new Set(grp.map(searchStem))].filter(x => x !== st).map(x => [x, 2])]; });
}
// typos: two words at most n edits apart (a letter missed, added, changed or two swapped), or null past n
function searchEdits(a, b, n) {
  if (Math.abs(a.length - b.length) > n) return null;
  let p2 = null, p = Array.from({ length: b.length + 1 }, (_, j) => j);
  for (let i = 1; i <= a.length; i++) {
    const c = [i]; let lo = i;
    for (let j = 1; j <= b.length; j++) {
      let v = Math.min(p[j] + 1, c[j - 1] + 1, p[j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1));
      if (p2 && i > 1 && j > 1 && a[i - 1] === b[j - 2] && a[i - 2] === b[j - 1]) v = Math.min(v, p2[j - 2] + 1);
      c.push(v); lo = Math.min(lo, v);
    }
    if (lo > n) return null; p2 = p; p = c;
  }
  return p[b.length] <= n ? p[b.length] : null;
}
// (each stem against each word of the settings is worked out once: a keystroke repeats most of them)
const meetMemo = new Map();
function searchMeet(w, h) {
  let m = meetMemo.get(w); if (!m) { if (meetMemo.size > 200) meetMemo.clear(); meetMemo.set(w, m = new Map()); }
  let r = m.get(h); if (r === undefined) m.set(h, r = searchMeet0(w, h));
  return r;
}
// Chinese and Japanese write no spaces (a whole title is one word) and Korean compounds; two letters are a word there
const NO_SPACES = /[\p{Script=Han}\p{Script=Hiragana}\p{Script=Katakana}\p{Script=Hangul}]/u;
// how well one typed stem w meets a word h of a setting: 0 the word, 1 its start, 3 inside it ("wap" in swap),
// 4 a typo of the word or its start ("thumbnial", "queu"); null when it doesn't
function searchMeet0(w, h) {
  if (h === w) return 0;
  if (h.startsWith(w)) return 1;
  if ((w.length >= 3 || NO_SPACES.test(w)) && h.includes(w)) return 3;
  if (w.length >= 4) { const n = w.length >= 7 ? 2 : 1; if (searchEdits(w, h, n) != null || h.length > w.length && searchEdits(w, h.slice(0, w.length), n) != null) return 4; }
  return null;
}
// the best a typed word (its stems) does among a field's words, or null
const searchBest = (alts, hay) => { let best = null; for (const [w, d] of alts) for (const h of hay) { const m = searchMeet(w, h); if (m != null && (best == null || m + d < best)) { best = m + d; if (!best) return 0; } } return best; };
// settings this device leaves out of the lists (offDevice) are still found, locked, with the reason
const searchable = () => CAT.preferences.filter(p => inYtVersion(p.key) && !replaced(p.key) && p.locationConfidence !== "root" && !(p.type === "screen" && offDevice(p.key)));
let searchAll = false; // a long list of results, shown whole ("Show all")
function renderSearch() {
  $("list").dataset.view = "search";
  const q = searchFold(query.trim());
  const all = searchable();
  if (!q) { paint($("list"), `<div class="shint">Type to search all ${all.length} settings.</div>`); return; }
  const words = q.split(/\s+/).filter(Boolean);
  // a search reads words the way a person types them ("Pull up to fullscreen" found nothing):
  // hyphens and underscores are spaces ("swipe-up", the key's "pulled_up"), word endings don't matter
  // (pulled, pulling, pull), the gesture verbs stand for each other (swipe, pull, slide, drag, flick),
  // and little words (to, the, in...) only count when nothing else is typed. Every setting's own title,
  // the title the list shows (the clean design drops Hide / Disable), its descriptions, sub-screen, tab,
  // group heading and key are searched.
  // Dec 1 ("wap thumbnail queue actions" found nothing; "volume" and "sound" should find the same): a word also
  // meets a setting inside one of its words, with a typo, or through a word of its group (SEARCH_SAME). Results are
  // ranked: the typed title first, then by how closely the words were met, those in the title ahead of the rest.
  const terms = searchTerms(q);
  if (!terms.length) { paint($("list"), `<div class="shint">No settings match “${esc(query)}”.</div>`); return; } // only signs ("-")
  const hits = [], sections = new Map(SECTIONS.map(s => [s.id, s]));
  // a switch Morphe replaced by a list has no card (replaced): its words find the list. By its key too: the app has no
  // row for it, so no title
  const was = {}; for (const k in MERGED) if (replaced(k)) (was[MERGED[k][0]] ||= []).push(k);
  for (const p of all) {
    const rs = resSection(p.key), sec = sections.get(rs);
    const old = was[p.key] || [], oldRows = old.filter(k => PREF[k]);
    const tHay = searchStems([p.key, ...oldRows].map(k => `${title(k)} ${shownTitle(k)}`).join(" "));
    const tw = textOf(p.key), hay = searchStems(`${p.summary || ""} ${p.summaryOn || ""} ${p.summaryOff || ""} ${tw ? [tw.on, tw.off, tw.summary].filter(Boolean).join(" ") : ""} ${p.subScreenTitle || ""} ${placeLabel(rs)} ${p.key} ${old.join(" ")} ${oldRows.map(k => `${PREF[k].summary || ""} ${PREF[k].summaryOn || ""} ${PREF[k].summaryOff || ""}`).join(" ")}`);
    let near = 0, ok = true;
    for (const alts of terms) {
      const inTitle = searchBest(alts, tHay), inRest = inTitle != null && inTitle <= 1.5 ? null : searchBest(alts, hay);
      const m = inTitle == null ? inRest == null ? null : inRest + 1.5 : inRest == null ? inTitle : Math.min(inTitle, inRest + 1.5);
      if (m == null) { ok = false; break; } near += m;
    }
    if (!ok) continue;
    const t = searchFold(shownTitle(p.key)); // the title the result shows (Clean's own; Morphe's in the other designs)
    hits.push({ p, sec, score: (t.startsWith(q) ? 0 : t.includes(q) ? 1 : 2), near });
  }
  // a sub-screen and its own main switch with the same name (Voice over translation) are one result: the setting
  for (let i = hits.length - 1; i >= 0; i--) { const s = hits[i].p; if (s.type === "screen" && hits.some(h => h.p.subScreen === s.key && shownTitle(h.p.key) === shownTitle(s.key))) hits.splice(i, 1); }
  hits.sort((a, b) => a.score - b.score || a.near - b.near || SECTIONS.indexOf(a.sec) - SECTIONS.indexOf(b.sec));
  // the typed words are found in the plain title and only then escaped: marking the escaped text found a short
  // word inside "&amp;" or inside an earlier <mark> ("Help &amp;amp; feedback" in a result)
  const mark = t => {
    t = String(t); const low = searchFold(t), on = new Array(t.length).fill(false);
    for (const w of words) { const lw = searchFold(w); if (!lw) continue; for (let i = low.indexOf(lw); i >= 0; i = low.indexOf(lw, i + 1)) on.fill(true, i, i + lw.length); }
    let h = "", i = 0; while (i < t.length) { let j = i; while (j < t.length && on[j] === on[i]) j++; h += on[i] ? `<mark>${esc(t.slice(i, j))}</mark>` : esc(t.slice(i, j)); i = j; }
    return h;
  };
  // a result reads as the row it opens: the Clean design's own titles and descriptions there, Morphe's in the
  // Morphe and Switches designs ("compact banners" found "Hide compact banners" in Clean)
  paint($("list"), hits.length
    ? `<div class="sechead">${hits.length} result${hits.length > 1 ? "s" : ""}</div><div class="group">${hits.slice(0, searchAll ? hits.length : 120).map(({ p }) => {
        const par = PARENT_OF[p.key];
        const where = p.type === "screen" ? `Screen · ${placeLabel(resSection(p.key))}` : `${[placeLabel(resSection(p.key)), smallScreen(p.key), par && shownTitle(par)].filter(Boolean).join(" › ")}`;
        const off = offDevice(p.key);
        return `<div class="sres${off ? " soff" : ""}" data-res="${p.key}" tabindex="0"><div class="ttl">${mark(shownTitle(p.key))}${off ? I("lock", "lk") : ""}</div><div class="where">${esc(where)}</div>${off ? `<div class="sum need">${esc(deviceWhy(p.key))}</div>` : summaryFor(p.key) ? `<div class="sum">${sumHtml(summaryFor(p.key))}</div>` : ""}</div>`;
      }).join("")}</div>${!searchAll && hits.length > 120 ? `<div class="btnrow"><button class="btn" data-resall>Show all ${hits.length} results</button></div>` : ""}`
    : `<div class="shint">No settings match “${esc(query)}”.</div>`);
}
$("btnSearch").onclick = () => setSearch(true);
$("qClose").onclick = () => { query = ""; setSearch(false); };
$("q").addEventListener("input", e => { query = e.target.value; searchAll = false; renderSearch(); });
$("q").addEventListener("keydown", e => { if (e.key === "Enter") { const f = $("list").querySelector("[data-res]"); if (f) openResult(f.dataset.res); } });
// a setting this device leaves out has no row to open: its result stays, and its reason pulses
$("list").addEventListener("click", e => { if (e.target.closest("[data-resall]")) { searchAll = true; renderSearch(); } });
function openResult(k) {
  if (offDevice(k)) { const r = $("list").querySelector(`[data-res="${k}"] .need`); if (r) r.animate([{ opacity: .35 }, { opacity: 1 }, { opacity: .35 }, { opacity: 1 }], { duration: 700 }); return; }
  const back = { q: query, top: $("scroller").scrollTop, menu: searchFromMenu };
  searchFromMenu = false; chooseCard(); setSearch(false); setReturnTo(null); goToSetting(k);
  fromResults = back;
}
hook("openResult", f => { openResult = f; }); // set from another file
// the tab a result belongs to; a setting left out on this device keeps the tab it would be in
const resSection = k => offDevice(k) && A[k] && SECTIONS.some(s => s.id === A[k].section) ? A[k].section : sectionOf(k);

function renderInspector() {
  // the in-app editor never shows the inspector (app.css): drawing it there was a third of every change's work
  if (document.documentElement.classList.contains("inapp")) return;
  const k = selected, p = k && PREF[k];
  if (!p) $("selCard").innerHTML = `<h2>Selected</h2><p>Nothing selected. Tap a component in the preview or a row in the list.</p>`;
  else {
    const a = A[k];
    const src = p.sourceFile ? `<a href="https://github.com/MorpheApp/morphe-patches/blob/main/${esc(p.sourceFile)}" target="_blank" rel="noopener">${esc(p.sourceFile.split("/").pop())}</a>` : "–";
    $("selCard").innerHTML = `<h2>Selected</h2><h3>${esc(shownTitle(k))}</h3><p>${esc(cleanSum(k, fmtSum(k, typedLinesOut(k, p.summary || ""))) || summaryFor(k) || "")}</p>
      <dl class="kv">
        <dt>Key</dt><dd>${esc(k)}</dd>
        <dt>Adapter</dt><dd><span class="pill">${a ? (a.kind === "scenario" ? "ScenarioAnimation" : KIND_NAME[a.kind]) : KIND_NAME.fallback}</span></dd>
        <dt>Type</dt><dd>${esc(p.type || p.widget)}${p.rebootApp ? ' · <span style="color:var(--m-warning)">restarts app</span>' : ""}</dd>
        <dt>Default</dt><dd>${esc(JSON.stringify(defaults[k]))}</dd>
        <dt>Current</dt><dd>${esc(JSON.stringify(state[k]))}</dd>
        <dt>Stock</dt><dd>${esc(JSON.stringify(stockOf(k)))}</dd>
        <dt>Screen</dt><dd>${esc([p.screenTitle, p.subScreenTitle].filter(Boolean).join(" › ") || "–")}</dd>
        <dt>Patch</dt><dd>${esc(p.patch || "(internal)")}</dd>
        <dt>Source</dt><dd>${src}</dd>
        ${p.parents && p.parents.length ? `<dt>Depends on</dt><dd>${p.parents.map(x => esc((x.mode === "not" ? "!" : "") + x.key)).join("<br>")}</dd>` : ""}
      </dl>`;
  }
  const total = CAT.preferences.length;
  // Every setting is in the editor; what differs is how much the preview does for it. Three kinds,
  // the same in the totals, each tab's bar and its list: animated (plays a demo or an Off / On
  // comparison), shown (drawn in the preview, changes it, no animation), no preview (a plain row under
  // the tab's "More settings", or in Miscellaneous when it has no tab).
  const okNone = k => NO_PREVIEW_OK.has(k) || NO_PREVIEW_OK.has(sectionOf(k));
  // a setting without its own entry that still lights up a part of the preview counts as shown: it
  // acts on another setting's element (NEEDS), flashes a named one (PROXY_K) or its parent's element in the preview (a
  // sub-option such as "Tap Playback speed button to cycle speeds")
  const lights = k => { if (NEEDS[k] || PROXY_K[k]) return true; const seen = new Set(); for (let p = PARENT_OF[k]; p && !seen.has(p); p = PARENT_OF[p]) { seen.add(p); if ((A[p] && A[p].kind !== "scenario") || NEEDS[p] || PROXY_K[p]) return true; } return false; };
  const kindOf = k => A[k] && A[k].kind !== "list" ? (isAnimated(k) ? "anim" : "shown") : NO_PREVIEW_OK.has(k) ? "ok" : lights(k) ? "shown" : okNone(k) ? "ok" : "none";
  const count = keys => { const c = { anim: 0, shown: 0, ok: 0, none: 0 }; keys.forEach(k => c[kindOf(k)]++); return c; };
  const bar = (c, t) => `<div class="bar3">${["anim", "shown", "ok", "none"].map(x => c[x] ? `<i class="${x}" style="width:${c[x] / t * 100}%"></i>` : "").join("")}</div>`;
  const all = count(CAT.preferences.map(p => p.key));
  const tabs = SECTIONS.filter(s => s.id !== "misc").map(s => { const m = MEMBERS[s.id], keys = [...m.live, ...m.misc]; return { s, keys, c: count(keys) }; });
  const miscN = MEMBERS.misc ? MEMBERS.misc.live.length + MEMBERS.misc.misc.length : 0;
  const openTabs = new Set([...$("covCard").querySelectorAll("details[open]")].map(d => d.dataset.s)); // stays open through redraws
  $("covCard").innerHTML = `<h2>Coverage</h2>
    <p class="covlead">All ${total} settings in Morphe are in the editor. The bars show how much the preview does for them.</p>
    <div class="covkey"><span><i class="anim"></i><b>${all.anim}</b> animated</span><span><i class="shown"></i><b>${all.shown}</b> shown, not animated</span><span><i class="ok"></i><b>${all.ok}</b> no preview, approved</span><span><i class="none"></i><b>${all.none}</b> no preview</span></div>
    <div class="covhelp">Animated: plays a demo or an Off / On comparison. Shown: drawn in the preview, or lights up the part of it it changes, without an animation. Approved: no preview, and fine that way. No preview: a plain setting row, under its tab's "More settings" (or in Miscellaneous when it has no tab). Tap a tab to see its settings without a preview.</div>
    <div class="cov">${tabs.map(({ s, keys, c }) => `<details class="r3" data-s="${s.id}"${openTabs.has(s.id) ? " open" : ""}><summary><span>${esc(s.title)}</span>${bar(c, keys.length)}<span class="num">${c.anim}<i>·</i>${c.shown}<i>·</i>${c.ok}<i>·</i>${c.none}</span></summary>
      <div class="covmiss">${c.none || c.ok ? keys.filter(k => /none|ok/.test(kindOf(k))).map(k => `<div>${esc(shownTitle(k))}${kindOf(k) === "ok" ? " <i>(approved)</i>" : ""}</div>`).join("") : "Every setting here has a preview."}</div></details>`).join("")}</div>
    <div class="covhelp">Numbers per tab: animated · shown · approved without preview · no preview. ${miscN ? `Miscellaneous holds ${miscN} more with no tab of their own.` : ""}</div>
    <p style="margin-top:12px;font-size:12px">Source: <span style="font-family:var(--mono)">${esc(CAT.source)}</span></p>`;
  const ch = changedOnly(); const n = Object.keys(ch).length;
  $("chgCard").innerHTML = `<h2>Changed settings</h2><p>${n ? `${n} setting${n > 1 ? "s" : ""} differ from Morphe's defaults. Saved in this browser only.` : "All settings are at Morphe's defaults."}</p>
    ${n ? `<pre class="json" id="json">${esc(JSON.stringify(ch, null, 1))}</pre>` : ""}
    <div class="btnrow">${n ? `<button class="btn" id="copyJson">Copy as JSON</button><button class="btn danger" id="resetAll">Reset all</button>` : ""}</div>`;
  const cp = $("copyJson");
  if (cp) cp.onclick = () => { const txt = JSON.stringify(ch, null, 1); (navigator.clipboard ? navigator.clipboard.writeText(txt) : Promise.reject()).then(() => snack("Copied changed settings"), () => selectPre()); };
  const rs = $("resetAll");
  if (rs) rs.onclick = () => { const before = { ...state }; setPrefs(defaults); commit(); snack("Reset all settings to defaults", () => { setPrefs(before); commit(); }); };
}
function selectPre() { const pre = $("json"); if (!pre) return; const r = document.createRange(); r.selectNodeContents(pre); const s = getSelection(); s.removeAllRanges(); s.addRange(r); snack("Press Ctrl+C to copy"); }

// (a screen drawn ahead goes in first: the bar's own layout would lay out the old screen once more)
function renderAll() { const there = readyTake(); renderBar(); if (!there) { renderStage(); renderList(); } renderInspector(); applyLayout(); store.save(); }
// sel: the setting about to be selected, when the preview draws from it: drawn for it straight away, so select() need not
// draw the preview a second time in the same tap (afterChange)
function commit(sel) {
  ext.drawBehind = null; applyAppColors(); renderBar();
  const was = selected; if (typeof sel === "string") setSelected(sel);
  try { renderStage(); } finally { setSelected(was); }
  renderList(); renderInspector(); store.save(); }
// Morphe's answer after a change (the availability of every row, app-post.js morpheAvailability) redraws the list and
// the bar, and the preview only when its own picture changes: drawn again over a running animation, the animation
// started over half way, which on the phone flashed Left swipe gesture's overlay and cut its bar short
function stageDiffers() { const st = $("stage"), sc = SCENES[section]; if (!sc) return false; if (st.dataset.sec !== section || st._scene === undefined) return true; try { return sc() !== st._scene; } catch { return true; } }
function commitAnswer() { ext.drawBehind = null; applyAppColors(); renderBar(); if (stageDiffers()) renderStage(); renderList(); renderInspector(); store.save(); }
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  backToResults,
  commit,
  commitAnswer,
  forgetResults,
  openResult,
  renderAll,
  renderInspector,
  renderSearch,
  resultsBack,
  searchable,
  searching,
  setFromResults,
  setQuery,
  setSearch,
};
expose({
  NO_SPACES: () => NO_SPACES,
  SEARCH_LITTLE: () => SEARCH_LITTLE,
  SEARCH_SAME: () => SEARCH_SAME,
  backToResults: () => backToResults,
  commit: () => commit,
  commitAnswer: () => commitAnswer,
  forgetResults: () => forgetResults,
  fromResults: () => fromResults,
  meetMemo: () => meetMemo,
  openResult: () => openResult,
  query: () => query,
  renderAll: () => renderAll,
  renderInspector: () => renderInspector,
  renderSearch: () => renderSearch,
  resSection: () => resSection,
  resultsBack: () => resultsBack,
  searchAll: () => searchAll,
  searchBest: () => searchBest,
  searchEdits: () => searchEdits,
  searchFocus: () => searchFocus,
  searchFold: () => searchFold,
  searchFromMenu: () => searchFromMenu,
  searchMeet: () => searchMeet,
  searchMeet0: () => searchMeet0,
  searchStem: () => searchStem,
  searchStems: () => searchStems,
  searchStems0: () => searchStems0,
  searchTerms: () => searchTerms,
  searchable: () => searchable,
  searching: () => searching,
  selectPre: () => selectPre,
  setFromResults: () => setFromResults,
  setQuery: () => setQuery,
  setSearch: () => setSearch,
  stageDiffers: () => stageDiffers,
  stemMemo: () => stemMemo,
}, {
  commit: v => (commit = v),
  fromResults: v => (fromResults = v),
  query: v => (query = v),
  searchAll: v => (searchAll = v),
  searchFocus: v => (searchFocus = v),
  searchFromMenu: v => (searchFromMenu = v),
  searching: v => (searching = v),
});
