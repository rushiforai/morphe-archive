"use strict";
// In-app mode, part 1 (loaded after core.js, before boot.js). Active only inside YouTube, where the
// visual editor patch provides window.MorpheApp. The preview then edits the real Morphe settings:
//   - the list holds exactly the rows Morphe's own list has (adaptCatalogue), at the installed YouTube version
//   - the starting values are the live values, not localStorage
import "./tutorial.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose, ext, setInApp } from "./env.js";
import { LS, LS_STATE, STALE_VALUES, dropHints, store } from "./core.js";
import { RUNTIME_ENTRIES } from "./stories/version.js";
import { SB_CATS } from "./stories/sponsorblock.js";
import { hexHue } from "./stories/misc.js";
setInApp(typeof window.MorpheApp !== "undefined"); // env.js
let LIVE = { values: {}, version: "" };
if (INAPP) {
  // The menu stands from the start (until app-post.js tells the app it is ready). This class takes it from 95% of its size to all of
  // it: grown there, it stayed drawn at 95% for 0.15 s after the app showed the page, its texts 1 px off (Dec 30).
  const menu = document.getElementById("picker"); if (menu) menu.style.transition = "none";
  document.documentElement.classList.add("inapp");
  // The editor's flight recorder (the main menu still flashed on the phone after a fix that
  // passed every check in a desktop browser, so the cause is something only the phone has, and it has to be
  // seen there). window.__trace keeps the last events of the page: every change between the menu page and a
  // screen, every call from the app (Back, the Back gesture), presses, scroll bursts and slow frames, each
  // with its time. The few marks cost nothing; watching every frame (start) only runs in a debug run:
  //   adb shell setprop debug.morphe.ve 1   (the app then also allows chrome://inspect, WebEditorDialog)
  // tools/device/navcheck.js reads it from the PC, next to a screen recording of the same moments.
  //   __trace.dump()        the events as lines: time in ms, kind, text
  //   __trace.flags({...})  switches one suspect off on the phone (see FLAGS)
  //   BAD lines             a frame the page itself knows is wrong (the menu drawn over a screen)
  window.__trace = (() => {
    const MAX = 1500, buf = [], root = document.documentElement, T = () => Math.round(performance.now() * 10) / 10;
    const mark = (kind, text) => { buf.push(T() + "\t" + kind + "\t" + (text == null ? "" : text)); if (buf.length > MAX) buf.splice(0, buf.length - MAX); };
    // the suspects, each switched off by a class on <html> (styles below), kept for the next visits
    const FLAGS = { nowc: "no will-change anywhere", nobf: "no blur and no filters", keep: "the menu and the screen each keep a layer of their own", noscn: "no live preview", nogrow: "no growth and no Back slide: screens change at once" };
    let flags = {};
    try { flags = JSON.parse(localStorage.getItem(LS + "-dbg") || "{}") || {}; } catch (e) { /* none */ }
    const applyFlags = () => { for (const f in FLAGS) root.classList.toggle("dbg-" + f, !!flags[f]); };
    applyFlags();
    const st = document.createElement("style");
    st.textContent = `html.dbg-nowc *, html.dbg-nowc *::before, html.dbg-nowc *::after { will-change: auto !important; }
      html.dbg-nobf *, html.dbg-nobf *::before, html.dbg-nobf *::after { backdrop-filter: none !important; -webkit-backdrop-filter: none !important; filter: none !important; }
      html.dbg-keep .editor, html.dbg-keep #picker { will-change: transform, opacity !important; }
      html.dbg-noscn #stage, html.dbg-noscn #canvas { visibility: hidden !important; }
      #dbgSync { position: fixed; left: 0; top: 0; width: 24px; height: 12px; z-index: 99999; pointer-events: none; display: flex; }
      #dbgSync i { flex: 1; }`;
    document.head.appendChild(st);
    let on = false, sync = null, last = "", lastT = 0, sent = 0, quietT = 0;
    const short = s => { const x = /matrix\(([^)]+)\)/.exec(s); if (!x) return "-"; const a = x[1].split(",").map(Number); return a[0].toFixed(2) + "@" + Math.round(a[4]) + "," + Math.round(a[5]); };
    // What the page believes is on screen, as a colour: the recording shows it beside what was really drawn.
    //   blue: the menu page, green: a screen, red: a screen growing out of its card, yellow: a Back swipe
    const belief = c => c.contains("cardgrow") ? "#f00" : c.contains("peekback") ? "#ff0" : c.contains("menupage") ? "#00f" : "#0f0";
    const frame = () => {
      if (!on) return;
      const now = performance.now(), dt = lastT ? now - lastT : 0; lastT = now;
      const ed = document.querySelector(".editor"), pk = document.getElementById("picker"), sc = document.getElementById("scroller"), c = root.classList;
      if (ed && pk) {
        const es = getComputedStyle(ed), ps = getComputedStyle(pk), at = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
        const cls = root.className.replace(/\b(inapp|theme-\S+|touch\S*|dbg-\S+)\b/g, "").replace(/\s+/g, " ").trim();
        const s = `[${cls}] ed ${es.visibility[0]} o${(+es.opacity).toFixed(2)} ${short(es.transform)} z${es.zIndex}${ed._grow ? " grow:" + ed._grow.playState[0] : ""} | menu ${pk.classList.contains("open") ? "open" : "shut"} o${(+ps.opacity).toFixed(2)} ${short(ps.transform)} z${ps.zIndex}${pk._pop ? " pop" : ""} | top:${at ? (at.closest("#picker") ? "MENU" : at.closest(".editor") ? "screen" : at.id || String(at.className).split(" ")[0]) : "?"} | y${sc ? Math.round(sc.scrollTop) : 0}`;
        if (s !== last) { mark("frame", s); last = s; }
        // the menu drawn over a screen that is neither growing out of it nor being swiped away (search opened
        // from the menu fades it out over the results on purpose)
        if (!c.contains("cardgrow") && !c.contains("menupage") && !c.contains("peekback") && +ps.opacity > .02 && !document.getElementById("app").classList.contains("searching")) mark("BAD", "the menu is drawn over the screen (opacity " + (+ps.opacity).toFixed(2) + ")");
        if (sync) { sync.firstChild.style.background = belief(c); sync.lastChild.style.background = sync.lastChild.style.background === "rgb(255, 255, 255)" ? "#000" : "#fff"; }
      }
      if (dt > 34) mark("slow", Math.round(dt) + " ms between two frames");
      requestAnimationFrame(frame);
    };
    // to the app's log (adb logcat -s MorpheVE), once things have been still for half a second
    const flush = () => { clearTimeout(quietT); quietT = setTimeout(() => { if (!on || typeof MorpheApp.trace !== "function") return; const out = buf.slice(Math.max(0, buf.length - (api.count - sent))); sent = api.count; try { MorpheApp.trace(out.join("\n")); } catch (e) { /* older app */ } }, 500); };
    const api = {
      count: 0, FLAGS,
      get on() { return on; },
      mark(kind, text) { api.count++; mark(kind, text); if (on) flush(); },
      start() {
        if (on) return; on = true; last = ""; lastT = 0;
        if (!sync) { sync = document.createElement("div"); sync.id = "dbgSync"; sync.innerHTML = "<i></i><i></i>"; }
        (document.body || root).appendChild(sync); mark("trace", "watching every frame; flags " + JSON.stringify(flags)); requestAnimationFrame(frame);
      },
      stop() { on = false; if (sync) sync.remove(); },
      dump() { return buf.join("\n"); },
      clear() { buf.length = 0; last = ""; },
      flags(f) { if (f) { flags = Object.assign({}, flags, f); for (const k in flags) if (!flags[k] || !(k in FLAGS)) delete flags[k]; try { localStorage.setItem(LS + "-dbg", JSON.stringify(flags)); } catch (e) { /* none */ } applyFlags(); mark("flags", JSON.stringify(flags)); } return Object.assign({}, flags); },
      flag: f => !!flags[f],
    };
    // every class change on <html> (menupage, cardgrow, peekback, peekreset, pickopen...)
    let cls0 = null;
    new MutationObserver(() => { const c = root.className.replace(/\b(inapp|theme-\S+|touch\S*|dbg-\S+)\b/g, "").replace(/\s+/g, " ").trim(); if (c !== cls0) { cls0 = c; api.mark("class", c || "(none)"); } }).observe(root, { attributes: true, attributeFilter: ["class"] });
    // presses and taps, with what they landed on
    const what = t => { const e = t && t.closest ? t.closest("[data-group], [data-sec], [data-row], button, .pick") : null; return e ? (e.dataset.group || e.dataset.sec || e.dataset.row || e.id || String(e.className).split(" ")[0]) : t && t.id || t && String(t.className || t.nodeName).split(" ")[0]; };
    for (const ev of ["pointerdown", "pointerup", "pointercancel", "click"]) document.addEventListener(ev, e => api.mark(ev, `${what(e.target)} at ${Math.round(e.clientX)},${Math.round(e.clientY)}${e.isTrusted ? "" : " (made by the page)"}`), true);
    // scroll bursts of the list: start, top speed, end
    let burst = null;
    document.addEventListener("scroll", e => {
      const t = e.target; if (!t || t.id !== "scroller") return;
      const now = performance.now(), y = t.scrollTop;
      if (!burst) { burst = { y0: y, y, t: now, v: 0 }; api.mark("scroll", "starts at " + Math.round(y)); }
      else { const v = Math.abs(y - burst.y) / Math.max(1, now - burst.t) * 1000; burst.v = Math.max(burst.v, v); burst.y = y; burst.t = now; }
      clearTimeout(burst.end); burst.end = setTimeout(() => { api.mark("scroll", `ends at ${Math.round(burst.y)} (from ${Math.round(burst.y0)}, top speed ${Math.round(burst.v)} px/s)`); burst = null; }, 140);
    }, true);
    let dbg = false; try { dbg = typeof MorpheApp.debug === "function" && String(MorpheApp.debug()) === "1"; } catch (e) { /* older app */ }
    if (dbg) (document.body ? api.start() : document.addEventListener("DOMContentLoaded", () => api.start()));
    return api;
  })();
  // Morphe could not give its values or its rows: go back to its regular list rather than show an
  // editor that would look right but save nothing, or one with no rows at all (the empty state is
  // only for the standalone preview).
  let liveOk = false;
  const some = o => !!o && typeof o === "object" && Object.keys(o).length > 0;
  try { LIVE = JSON.parse(MorpheApp.state()); liveOk = !!LIVE && some(LIVE.values) && some(LIVE.meta); } catch (e) { /* handled below */ }
  if (liveOk && LIVE.confirmTitle) ext.confirmTitle = LIVE.confirmTitle; // Morphe's "Do you wish to proceed?", in the app's language
  // Whether YouTube is light or dark right now, and the phone's Material You accent (every design
  // follows YouTube's theme and accent colours; layout.js ytDark, misc.js youHue). An older app sends neither:
  // the page then follows the phone's light or dark setting, as YouTube does by default.
  if (LIVE && typeof LIVE.ytDark === "boolean") ext.ytDark = LIVE.ytDark;
  // the colour behind the page (the app's own guess of YouTube's background), worn at once until layout.js sets the exact one
  if (LIVE && /^#[0-9a-f]{6}$/i.test(LIVE.backdrop || "")) document.documentElement.style.setProperty("--app-bg", LIVE.backdrop);
  if (LIVE && LIVE.accent) { const h = hexHue(LIVE.accent); if (h !== null) ext.youHue = h; }
  // what the app knows about the phone, for the glass design's device check (glassclass.js): exact RAM, Android's
  // low-RAM flag, the media performance class, the chip. An older app sends none: the page judges by itself.
  if (LIVE && LIVE.device && typeof LIVE.device === "object") ext.device = LIVE.device;
  // how much of Customize captions works with this YouTube and Android (list-captions.js capFull); what the app doesn't say is shown
  if (!MorpheApp.preview) ext.captions = (LIVE && LIVE.captions) || {};
  const toOldList = () => { try { MorpheApp.fallback(); } catch (e) { try { MorpheApp.close(); } catch (e2) { /* ignore */ } } };
  if (!liveOk && !MorpheApp.preview) {
    LIVE = { values: {}, version: "" };
    window.MORPHE_STOP = true; // boot.js draws nothing while the app swaps in its regular list
    toOldList();
  }
  // the settings' catalogue could not be read (boot.js): Morphe's regular list too, not an empty editor
  if (!MorpheApp.preview) ext.loadFailed = () => { toOldList(); return true; };
  try { localStorage.removeItem(LS_STATE + "-baseline"); } catch (e) { /* storage unavailable */ }
  // Text read from Morphe's rows is cleaned before it is used: Morphe marks a new setting by appending
  // an invisible character (U+2060, with a dot drawn on it) to its title and to its screen's title,
  // which would end up in titles, in search and in the "Hide X" / "Show X" reading of the clean design.
  const cleanText = ext.cleanText = s => typeof s === "string" ? s.replace(/[\u200b-\u200d\u2060-\u2064\ufeff\ufffc]/g, "").trim() : s;
  for (const m of Object.values(LIVE.meta || {})) {
    if (!m || typeof m !== "object") continue;
    for (const f of ["title", "summary", "summaryOn", "summaryOff", "screenTitle", "subScreenTitle"]) if (typeof m[f] === "string") m[f] = cleanText(m[f]);
    if (Array.isArray(m.entries)) m.entries = m.entries.filter(e => Array.isArray(e) && e.length > 1).map(([label, value]) => [cleanText(String(label ?? value)), value]);
  }
  // A setting Morphe knows under another key than this editor's catalogue does. Inside the editor it
  // keeps the catalogue's key, so its preview, animation and place in the list stay; at the border to
  // Morphe (reading values, saving, availability, pending changes) the key is translated.
  //   catalogue key -> Morphe's key (RENAMED) and back (BACK)
  const RENAMED = {}, BACK = {};
  ext.morpheKey = k => RENAMED[k] || k;
  ext.editorKey = k => BACK[k] || k;
  const KIND = { boolean: "switch", enum: "text", string: "text", integer: "number", long: "number", float: "number" };
  function bridgeRenames(cat, skip) {
    const meta = LIVE.meta || {}, values = LIVE.values || {};
    const known = new Set(cat.preferences.map(p => p.key));
    const bridge = (mine, theirs) => {
      RENAMED[mine] = theirs; BACK[theirs] = mine;
      meta[mine] = meta[theirs]; delete meta[theirs];
      if (theirs in values) { values[mine] = values[theirs]; delete values[theirs]; }
    };
    const lost = () => cat.preferences.filter(p => p.type && KIND[p.type] && !(p.key in meta) && !skip(p.key));
    const fresh = () => Object.keys(meta).filter(k => !known.has(k) && !(k in BACK) && meta[k] && KIND[meta[k].type] && !/^morphe_visual_editor_/.test(k));
    // 1. Renames Morphe recorded itself (catalogue.renames, old key -> new key, from its migrations):
    //    an older build of the patches still has the row under the old key.
    const ren = cat.renames || {};
    for (const p of lost()) {
      const olds = Object.keys(ren).filter(o => { let k = o; for (let i = 0; i < 8 && k in ren; i++) { k = ren[k]; if (k === p.key) return true; } return false; });
      const hit = olds.filter(o => o in meta && !known.has(o) && !(o in BACK) && KIND[meta[o].type] === KIND[p.type]);
      if (hit.length === 1) bridge(p.key, hit[0]);
    }
    // 2. A rename after this catalogue was made: one catalogue row without a row in Morphe, and one row
    //    of Morphe the catalogue doesn't know, with the same title and the same kind of control. The
    //    screen decides between rows that share a title ("Hide Subscribe button" exists four times);
    //    anything not one-to-one is left alone and shows as a plain new row. A title of one word ("Height", new
    //    with the Shorts seekbar's screen) says too little on its own: only on the same screen.
    const norm = s => cleanText(String(s || "")).toLowerCase();
    for (const sig of [x => [norm(x.title), norm(x.screenTitle), norm(x.subScreenTitle), KIND[x.type]].join("\n"), x => /\s/.test(norm(x.title)) && [norm(x.title), KIND[x.type]].join("\n")]) {
      const a = {}, b = {};
      for (const p of lost()) if (p.title && sig(p)) (a[sig(p)] = a[sig(p)] || []).push(p.key);
      for (const k of fresh()) if (meta[k].title && sig(meta[k])) (b[sig(meta[k])] = b[sig(meta[k])] || []).push(k);
      for (const s in b) if (b[s].length === 1 && a[s] && a[s].length === 1) bridge(a[s][0], b[s][0]);
    }
  }
  const cmpV = (a, b) => { const x = String(a).split(".").map(Number), y = String(b).split(".").map(Number); for (let i = 0; i < Math.max(x.length, y.length); i++) { const d = (x[i] || 0) - (y[i] || 0); if (d) return d; } return 0; };
  // THE ONE PLACE that decides which rows the in-app editor has. boot.js calls it once the
  // preview's own rows are assembled (the catalogue, then SponsorBlock's categories).
  //   - Morphe decides: LIVE.meta holds one entry per row its own list shows (LiveSettings.meta),
  //     settings and action rows alike. A setting without an entry is not in this build's list
  //     (its patch was left out), so it is not in the editor either.
  //   - The one exception: SponsorBlock builds its category rows in code, so they have no entry of
  //     their own; they are in while SponsorBlock's screen is (morphe_sb_enabled has an entry) and
  //     this build has their setting.
  //   - Every row's facts come from Morphe (applyLive); the catalogue adds only preview hints.
  //   - Rows Morphe has that the catalogue doesn't know are added as plain rows.
  // Elsewhere the editor only leaves out rows that do nothing on this device (offDevice, a design
  // rule). The App view's stand-in (MorpheApp.preview) keeps the preview's catalogue.
  // A setting whose hiding is partly done by another patch (catalogue "alsoIn", extract_catalogue.py load_also_in;
  // "Hide movies section" was On and movies stayed on Home, because most of that hiding runs in the
  // "Hide ads" patch, which his build may not have). A patch is in this build when one of its rows is; a patch the
  // catalogue has no row of can't be told, so it is never named. "partMissing" lists the patches to name on the card.
  const markPartPatches = (cat, exists) => {
    const known = new Set(), here = new Set();
    for (const p of cat.preferences) if (p.patch) { known.add(p.patch); if (exists(p.key)) here.add(p.patch); }
    for (const p of cat.preferences) {
      delete p.partMissing;
      const miss = (p.alsoIn || []).filter(g => g.every(n => known.has(n)) && !g.some(n => here.has(n)));
      if (miss.length) p.partMissing = miss.map(g => g.join(" or "));
    }
  };
  ext.markPartPatches = markPartPatches;
  ext.adaptCatalogue = cat => {
    if (MorpheApp.preview && !window.MORPHE_STOP) { simulateAvailability(cat); return; }
    if (MorpheApp.preview || window.MORPHE_STOP) return;
    const meta = LIVE.meta || {}, values = LIVE.values || {};
    // (switches of Customize captions that only newer Morphe versions have)
    const cap = cat.captionEditor?.settings || {};
    for (const f of ["USE_ANDROID_CAPTION_STYLE", "OVERRIDE_PUBLISHER_CAPTION_STYLES"]) if (cap[f] && !(cap[f].key in values)) delete cap[f];
    const sbScreen = "morphe_sb_enabled" in meta;
    const sbKeys = new Set(SB_CATS.map(([c]) => "morphe_sb_" + c));
    bridgeRenames(cat, k => sbKeys.has(k));
    // (a key Morphe makes once per section, "morphe_captions_about_$section", is there when any of its sections is)
    const exists = k => k in meta || (sbScreen && sbKeys.has(k) && k in values) || (k.endsWith("_$section") && Object.keys(meta).some(m => m.startsWith(k.slice(0, -8))));
    markPartPatches(cat, exists);
    const catalogueRows = cat.preferences;
    // (a setting out of a row's pop-up, "via", or a part of Liquid glass, that dresses a part this build lacks the patch for has nothing to act on)
    // (a switch only a newer Morphe has, under one this build has, "Player buttons" of Glass player controls, does not count)
    const lacks = k => !exists(k) && !catalogueRows.some(p => p.key === k && p.parents.some(x => x.mode === "all" && exists(x.key)));
    cat.preferences = catalogueRows.filter(p => exists(p.key) && !(dresses(p) && [...p.parents.filter(x => x.mode === "all").map(x => x.key), ...(p.availabilityParents || [])].some(lacks)));
    // the SponsorBlock scene draws only the categories this build has
    for (let i = SB_CATS.length - 1; i >= 0; i--) if (!exists("morphe_sb_" + SB_CATS[i][0])) SB_CATS.splice(i, 1);
    applyLive(cat, catalogueRows);
    // the installed YouTube version picks the preview's layout (the newest one at or below it)
    if (Array.isArray(cat.youtubeVersions) && cat.youtubeVersions.length && LIVE.version) {
      const vs = cat.youtubeVersions.toSorted((a, b) => cmpV(b.version, a.version));
      cat.youtubeVersions = [vs.find(v => cmpV(v.version, LIVE.version) <= 0) || vs[vs.length - 1]];
    }
  };
  // Live data: what this Morphe build says (LIVE.meta, from the regular settings rows and the
  // Setting API) wins over the catalogue; the catalogue keeps only preview hints (element,
  // animation, order, grouping). Availability follows Setting.isAvailable(), refreshed after
  // every change (morpheAvailability), instead of the catalogue's copied rules.
  ext.liveAvail = {}; ext.liveWhy = {};
  // Morphe's action rows (not settings): a tap runs the real row in the app, see app-post.js
  ext.liveActions = new Set(Object.keys(LIVE.meta || {}).filter(k => LIVE.meta[k] && LIVE.meta[k].type === "action"));
  // A row Morphe draws with a class of its own (button order, a gesture's action, a file or folder
  // picker) holds text in a format of its own, and a plain text field would break it. Morphe flags
  // these rows ("custom"). Where the editor has a control made for the format (the chip list for
  // words, speeds and channel whitelists, the colour field) that control stays; any other such row
  // is tapped like an action row and opens Morphe's own editor for it. Numbers stay numbers.
  // (a value of code or JSON is never "words" here, whatever its key says: Morphe's own editor opens it)
  const codeLike = v => /^\s*[[{]/.test(v) || String(v).split("\n").some(t => t.length > 80 || /[{}<>;=\\`]|":/.test(t)) || String(v).split("\n").length > 60;
  // (a short pick list is toggles in its own card, list-controls.js pickRows: Launcher actions)
  const togglesHere = p => !!p.pick && !p.pick.single && p.type === "string" && p.pick.choices.length <= 8;
  const dresses = p => !!p.via || p.patch === "Liquid glass";
  // (a choice drawn by a row of its own that sends no choices, like the voice of Voice over translation, opens in Morphe too)
  // (Navigation and Toolbar buttons order have the editor's own dialog of drag handles: list-dialogs.js orderDialog;
  // Morphe's white one opened on the phone)
  const opensInMorphe = (k, m, def) => !!m.custom && m.type === "enum" && !(m.entries || []).length || !!m.custom && m.type === "string" && !(Array.isArray(m.entries) && m.entries.length) && !/_buttons_order$/.test(k)
    && (codeLike(String(m.default ?? def ?? "")) && !/_channel_whitelist$/.test(k) || !(String(m.default ?? def ?? "").includes("\n") || /strings|phrases|speeds|whitelist|filter|color/.test(k)));
  // The App view's stand-in plays Morphe's part in availability as the phone does (Left swipe gesture
  // flashed and restarted its animation on the phone only, "adjust how well it simulates so you can detect issues"):
  // a row's availability is read from the native map (ext.liveAvail), never from the catalogue rule directly, and the
  // map changes only when Morphe answers a change, a moment later (app-post.js simAnswer, from the catalogue's own
  // rules and parents, as Setting.isAvailable() has them).
  ext.simRules = null;
  // The catalogue's own rule of every row, kept for the guess made at each change (app-post.js ext.availLive)
  ext.catRules = {};
  function simulateAvailability(cat) {
    ext.simRules = {};
    for (const p of cat.preferences) {
      if (!p.type) continue;
      ext.simRules[p.key] = ext.catRules[p.key] = p.availability || "";
      // (until the first answer, the opening state: the catalogue's rule, as the app's first state has it)
      const a = `ext.liveAvail[${JSON.stringify(p.key)}]`;
      p.availability = `(${a} === undefined ? (${p.availability || "true"}) : ext.availLive(${JSON.stringify(p.key)}))`;
    }
    setTimeout(() => ext.simSeed && ext.simSeed(), 0); // (once the values are loaded: app-post.js)
  }
  // Match both catalogue titles (even when the known rows were excluded from this build)
  // and localised titles from installed neighbours. Never guess between conflicting IDs.
  function liveLocations(rows, meta) {
    const screens = new Map(), subs = new Map();
    const norm = s => cleanText(String(s || "")).toLowerCase().replace(/\s+/g, " ");
    const add = (map, title, id) => map.set(title, map.has(title) && map.get(title) !== id ? null : id);
    for (const p of rows) {
      if (!p.screen) continue;
      for (const labels of [p, meta[p.key]]) {
        const title = norm(labels?.screenTitle); if (!title) continue;
        add(screens, title, p.screen);
        const sub = norm(labels.subScreenTitle);
        if (sub && p.subScreen) add(subs, title + "\n" + sub, p.subScreen);
      }
    }
    return m => {
      const title = norm(m.screenTitle), screen = screens.get(title) || null;
      return { screen, subScreen: screen && subs.get(title + "\n" + norm(m.subScreenTitle)) || null };
    };
  }
  function applyLive(cat, catalogueRows) {
    const meta = LIVE.meta || {};
    for (const [k, m] of Object.entries(meta)) if (m && m.blockedBy) ext.liveWhy[k] = m.blockedBy; // (list-needs.js liveNeeds)
    const since = cat.newSince ||= {};
    since.keys ||= [];
    since.values ||= {};
    const known = new Set([...cat.preferences, ...catalogueRows.filter(dresses)].map(p => p.key));
    const TYPE_WIDGET = { action: "Preference", boolean: "SwitchPreference", enum: "ListPreference", string: "TextPreference", integer: "TextPreference", long: "TextPreference", float: "TextPreference" };
    const liveType = m => m.type === "action" ? null : m.type;
    const FAMILY = { boolean: "switch", enum: "text", string: "text", integer: "number", long: "number", float: "number" };
    for (const p of cat.preferences) {
      const m = meta[p.key]; if (!m) continue;
      delete p.removedIn; delete p.when; // Morphe shows this row in this build, whatever YouTube version the catalogue rule names
      // Morphe changed the setting's type (a switch became a list, say): its type and widget win,
      // so the control and the value format match what Morphe saves.
      // Within one family (integer / long / float, string / enum) only the value format follows, so
      // a read-only counter stays read-only and a list stays a list.
      if (FAMILY[m.type] && FAMILY[m.type] === FAMILY[p.type]) p.type = m.type;
      else if (m.type && TYPE_WIDGET[m.type] && liveType(m) !== p.type && !(m.type === "action" && p.type == null)) {
        dropHints(p.key); // the preview and animation were made for the old kind of control
        p.live = true;
        p.type = liveType(m);
        p.widget = Array.isArray(m.entries) && m.entries.length ? "ListPreference" : TYPE_WIDGET[m.type];
        delete p.entryVariants; delete p.versionDefault; delete p.summaryOn; delete p.summaryOff;
        if (p.widget !== "ListPreference") { delete p.entries; delete RUNTIME_ENTRIES[p.key]; }
      }
      if (m.title) p.title = m.title;
      if (m.summary != null) p.summary = m.summary;
      if (p.type === "boolean") { if (m.summaryOn != null) p.summaryOn = m.summaryOn; if (m.summaryOff != null) p.summaryOff = m.summaryOff; }
      if (Array.isArray(m.entries) && m.entries.length) {
        // values this editor's stories were not written for (added or renamed since): shown plainly (core.js)
        const mine = [...(p.entries || []), ...(p.entryVariants || []).flatMap(v => v.entries || [])].map(e => String(e.value));
        if (mine.length) {
          const added = m.entries.map(e => String(e[1])).filter(v => !mine.includes(v));
          if (added.length) {
            STALE_VALUES[p.key] = new Set(added);
            since.values[p.key] = [...new Set([...(since.values[p.key] || []), ...added])];
          }
        }
        p.entries = m.entries.map(([label, value]) => ({ label, value }));
        delete p.entryVariants;
        delete RUNTIME_ENTRIES[p.key];
      }
      if ("default" in m) { p.default = m.default; delete p.versionDefault; }
      if (typeof m.rebootApp === "boolean") p.rebootApp = m.rebootApp;
      // the question Morphe asks before this setting leaves its default, in this build's words; an app that
      // sends them (confirmTitle) is the one to follow, so a question Morphe dropped is dropped here too
      if (typeof LIVE.confirmTitle === "string") { if (m.confirm) p.dialog = m.confirm; else delete p.dialog; }
      if (typeof m.available === "boolean") {
        ext.liveAvail[p.key] = m.available; ext.catRules[p.key] = p.availability || "";
        // The value comes from the native map; the catalogue rule stays in the text (never
        // evaluated here) so "Needs ..." and "Take me there" can still name the settings involved.
        // (ext.availLive: the native value, or the catalogue's guess while Morphe's answer to a change is on its way)
        const live = `ext.availLive(${JSON.stringify(p.key)})`;
        p.availability = p.availability ? `!(false && (${p.availability})) && ${live}` : live;
      }
      // (valueType: what Import / Export still reads and writes it as, list-dialogs.js ieKeys)
      if (!togglesHere(p) && opensInMorphe(p.key, m, p.default)) { p.valueType = m.type; p.type = null; p.widget = "Preference"; delete p.entries; ext.liveActions.add(p.key); }
    }
    // Settings this build has that the catalogue doesn't know: rows of their own, so nothing is hidden. They count as
    // new (the New tab lists them, and their page shows them under "New settings", Max, Dec 10), on the page of the
    // Morphe screen they sit on, found by its title among the settings the catalogue knows (else Miscellaneous).
    let locate;
    for (const [k, m] of Object.entries(meta)) {
      if (known.has(k) || !m || !TYPE_WIDGET[m.type] || /^morphe_visual_editor_/.test(k)) continue;
      locate ||= liveLocations(catalogueRows, meta);
      const entries = Array.isArray(m.entries) && m.entries.length ? m.entries.map(([label, value]) => ({ label, value })) : undefined;
      // On a sub-screen the catalogue doesn't know either, its name would be lost ("Height" and "Side space", which took
      // the place of Shorts seekbar: Dec 28, Max did not find them): it leads the title.
      const at = locate(m), sub = !at.subScreen && cleanText(m.subScreenTitle || ""), t = m.title || "";
      cat.preferences.push({ key: k, title: sub && t && !t.toLowerCase().includes(sub.toLowerCase()) ? `${sub}: ${t}` : t, summary: m.summary ?? null, summaryOn: m.summaryOn ?? null, summaryOff: m.summaryOff ?? null, dialog: m.confirm || null,
        widget: entries ? "ListPreference" : TYPE_WIDGET[opensInMorphe(k, m) ? "action" : m.type], type: m.type === "action" || opensInMorphe(k, m) ? null : m.type, valueType: m.type === "action" ? undefined : m.type, default: m.default, rebootApp: !!m.rebootApp, parents: [], customAvailability: [],
        ...at, screenTitle: m.screenTitle || null, subScreenTitle: m.subScreenTitle || null, entries, live: true, fresh: true });
      if (!since.keys.includes(k)) since.keys.push(k);
      if (opensInMorphe(k, m)) ext.liveActions.add(k);
      // availability as Morphe has it, read through the same rule the known rows use
      if (typeof m.available === "boolean") {
        ext.liveAvail[k] = m.available;
        cat.preferences[cat.preferences.length - 1].availability = `ext.liveAvail[${JSON.stringify(k)}] !== false`;
      }
    }
  }
  const fileLoad = store.load;
  store.load = function () {
    const s = fileLoad();
    // (the App view in the browser has no app to read from: it keeps what it saved, LS_STATE)
    if (!MorpheApp.preview) s.state = Object.assign({}, LIVE.values);
    delete s.yt; delete s.device;
    return s;
  };
  navigator.vibrate = ms => { try { MorpheApp.vibrate(Number(Array.isArray(ms) ? ms[0] : ms) || 15); } catch (e) { /* ignore */ } return true; };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { LIVE };
expose({ LIVE: () => LIVE }, { LIVE: v => (LIVE = v) });
