"use strict";
// Loading the catalogue and starting the editor.
import "./tutorial.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose, ext } from "./env.js";
import { $ } from "./dom.js";
import {
  CAT,
  LS,
  LS_STATE,
  PREF,
  SECTIONS,
  addCoveredParents,
  addEditorRules,
  changedOnly,
  defaults,
  design,
  fromOutside,
  grouped,
  initialValue,
  isCompanion,
  lastTab,
  loadPrefs,
  omitFromRedesign,
  rowless,
  section,
  setCAT,
  setDesign,
  setGrouped,
  setSection,
  setTabOrder,
  state,
  store,
  tabOrder,
} from "./core.js";
import { baseline, setBaseline, setTrayOpen } from "./scenes/sections.js";
import { YT_EXPERIMENTAL, YT_VERSIONS, applyVersion, setYtVersion, ytVersion } from "./stories/version.js";
import { SB_BEHAVIOUR, SB_CATS } from "./stories/sponsorblock.js";
import { syncNewTab } from "./stories/misc.js";
import { buildMembers } from "./stories/members.js";
import { renderBar } from "./list.js";
import { applyOrder, customOrder, groupOrder, renderStage, setCustomOrder, setGroupOrder } from "./list-menu.js";
import { renderList } from "./list-render.js";
import { commit, renderAll, renderInspector } from "./list-search.js";
import { pendingDialog, pendingRestart } from "./list-popups.js";
import { borrowed, tabletCheck } from "./list-changes.js";
import {
  DEVICES,
  UI_DESIGNS,
  applyDevice,
  applyLayout,
  applyTheme,
  device_,
  setDevice_,
  setTheme,
  theme,
} from "./layout.js";
import { runTutorial, tick } from "./tutorial.js";

// ------------------------------------------------------------------ boot
async function boot() {
  if (window.MORPHE_STOP) return; // in the app with no settings to edit: the app shows its regular list (app-pre.js)
  try { const r = await fetch("catalogue.json"); setCAT(await r.json()); }
  catch (err) { if (ext.loadFailed && ext.loadFailed()) return; $("list").innerHTML = `<div class="secnote" style="padding:20px 16px">Could not load catalogue.json. Serve this folder over HTTP (for example <code>python3 -m http.server</code>) and reload.</div>`; return; }
  CAT.preferences.push(...SB_CATS.map(([k, t, d]) => ({ key: "morphe_sb_" + k, title: t, summary: "What SponsorBlock does with this kind of segment", widget: "ListPreference", type: "string", default: d, rebootApp: false, parents: [{ key: "morphe_sb_enabled", mode: "all" }], customAvailability: [], screen: "SPONSORBLOCK", subScreen: null, synthetic: true, entries: SB_BEHAVIOUR })).filter(p => !CAT.preferences.some(x => x.key === p.key)));
  if (ext.adaptCatalogue) ext.adaptCatalogue(CAT); // in the app: Morphe's own rows decide (app-pre.js)
  omitFromRedesign(CAT);
  addCoveredParents(CAT.preferences);
  addEditorRules(CAT.preferences);
  // Morphe writes a few descriptions as HTML (Html.fromHtml on the phone): line breaks become new lines here, and
  // the bold parts stay bold where a description is drawn (sumHtml); the tags were shown as text
  // (Match whole words)
  for (const p of CAT.preferences) for (const f of ["summary", "summaryOn", "summaryOff"]) if (typeof p[f] === "string" && /<br\s*\/?>/i.test(p[f])) p[f] = p[f].replace(/<br\s*\/?>/gi, "\n");
  for (const p of CAT.preferences) { PREF[p.key] = p; defaults[p.key] = initialValue(p); }
  for (const [k, r] of rowless()) defaults[k] = r.def;
  loadPrefs(defaults);
  const saved = store.load();
  // The YouTube version's own defaults are in place before the saved values come in: a saved value that equals the
  // catalogue's default (Video action bar layout "Classic One-Row") read as "still the default" and was replaced
  // by the version's default on every reload.
  if (CAT.youtubeVersions && CAT.youtubeVersions.length) {
    YT_VERSIONS.length = 0; YT_EXPERIMENTAL.clear();
    CAT.youtubeVersions.forEach(v => { YT_VERSIONS.push(v.version); if (v.experimental) YT_EXPERIMENTAL.add(v.version); });
    setYtVersion(YT_VERSIONS[0]);
  }
  if (saved.yt && YT_VERSIONS.includes(saved.yt)) setYtVersion(saved.yt);
  applyVersion();
  // (with a setting's companion that has no row of its own: what Morphe found for it, isCompanion, core.js)
  if (saved.state) for (const k in saved.state) if (k in PREF || isCompanion(k)) loadPrefs({ [k]: saved.state[k] });
  setBaseline({ ...state });
  try { const b = JSON.parse(localStorage.getItem(LS_STATE + "-baseline") || "null"); if (b) for (const k in b) if (k in PREF || isCompanion(k)) baseline[k] = fromOutside(k, b[k]); } catch { /* storage unavailable */ }
  if (saved.section && SECTIONS.some(s => s.id === saved.section)) setSection(saved.section);
  if (UI_DESIGNS.some(([id]) => id === saved.theme)) setTheme(saved.theme);
  if (saved.lv >= 2 && typeof saved.grouped === "boolean") setGrouped(saved.grouped); // older saves predate tabs being the default
  if (saved.tabs) Object.assign(lastTab, saved.tabs);
  applyTheme();
  if (saved.device && DEVICES.some(d => d.id === saved.device)) setDevice_(saved.device);
  applyVersion(); // (again: a saved value this version does not offer)
  $("ytVer").innerHTML = YT_VERSIONS.map(v => `<option value="${v}" ${v === ytVersion ? "selected" : ""}>${v}${YT_EXPERIMENTAL.has(v) ? " (experimental)" : ""}</option>`).join("");
  $("ytVer").onchange = e => { setYtVersion(e.target.value); applyVersion(); setTrayOpen(false); buildMembers(); commit(); };
  if (window.innerWidth > 860) applyDevice(); else { $("devBtns").innerHTML = ""; tabletCheck(); } // (the size first: which settings there are depends on it)
  buildMembers();
  syncNewTab(); // (the App group's New tab, while Morphe has settings this editor has not drawn yet)
  if (Array.isArray(saved.order)) setCustomOrder(saved.order);
  if (Array.isArray(saved.groupOrder)) setGroupOrder(saved.groupOrder.filter(id => typeof id === "string"));
  if (saved.tabOrder && typeof saved.tabOrder === "object") setTabOrder(saved.tabOrder);
  // the press-and-hold design ("classic") was removed on Dec 4: a saved one opens as the switch design, now named Morphe
  if (saved.design === "classic") setDesign("toggles");
  else if (["toggles", "clean"].includes(saved.design)) setDesign(saved.design);
  if (saved.borrowed && typeof saved.borrowed === "object") for (const [sec, ks] of Object.entries(saved.borrowed)) if (Array.isArray(ks)) borrowed[sec] = new Set(ks.filter(x => PREF[x]));
  applyOrder();
  // In the app the editor opens on its screen menu, with the screen behind it hidden: only the menu is
  // drawn before the app is told the page is ready (app-post.js), and the hidden screen's list and
  // preview follow once the page is shown (ext.drawBehind), so the editor appears sooner.
  let seenTut = false; try { seenTut = localStorage.getItem(LS + "-tutorial") === "1"; } catch { /* storage unavailable */ }
  if (INAPP && seenTut) {
    renderBar(); renderInspector(); applyLayout(); store.save();
    ext.drawBehind = () => { ext.drawBehind = null; renderStage(); renderList(); };
  } else renderAll();
  tick(); setInterval(tick, 30000);
  if (!seenTut) runTutorial();
  // changes saved for later on the last visit that still wait for a restart: ask what to do with them
  else { let pend = null; try { pend = JSON.parse(localStorage.getItem(LS_STATE + "-pending") || "null"); } catch { /* storage unavailable */ } if (Array.isArray(pend) && pendingRestart().some(k => pend.includes(k))) pendingDialog(); }
}
store.save = function () { try { localStorage.setItem(LS_STATE, JSON.stringify({ state: changedOnly(), section, device: device_, yt: ytVersion, theme, grouped, lv: 2, design, tabs: lastTab, tabOrder, order: customOrder, groupOrder, borrowed: Object.fromEntries(Object.entries(borrowed).map(([s, v]) => [s, [...v]])) })); localStorage.setItem(LS_STATE + "-baseline", JSON.stringify(baseline)); } catch { /* storage unavailable */ } };
ext.booted = boot();
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ boot: () => boot });
