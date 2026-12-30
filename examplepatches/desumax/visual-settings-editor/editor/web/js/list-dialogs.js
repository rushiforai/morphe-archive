"use strict";
// Action rows and the editor's own dialogs: import and export, text, menu filter, colour, Series Tracker, links.
import "./list-needs.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose, ext } from "./env.js";
import { $ } from "./dom.js";
import {
  I,
  NEW_TAG,
  PREF,
  ROW_TOGGLES,
  colCss,
  defaults,
  esc,
  fitValue,
  isNewVal,
  rowless,
  setPref,
  setPrefs,
  shownTitle,
  state,
  store,
  tapFeel,
} from "./core.js";
import { LAYOUT_KEY, ORDER_KEYS, defaultOrderList, orderList, orderValue } from "./btnorder.js";
import { SCN } from "./stories/kit.js";
import { DEMOS, LIVE_HUD } from "./demos/gestures.js";
import { renderBar } from "./list.js";
import { sameVal } from "./list-controls.js";
import { pickedFiles, renderList } from "./list-render.js";
import { optGlide, optSnap, toggleGlide } from "./list-glide.js";
import { commit } from "./list-search.js";
import { closeDialog, openDialog, setDlgOnClose } from "./list-popups.js";
import { captionDialog } from "./list-captions.js";
import { themeDialog } from "./list-theme.js";
import { snack } from "./interactions.js";
import { CHANGE_CHECKS, afterChange, coerce, ensureMod, select } from "./select.js";
import { typeNow } from "./keyboard.js";
import { colorLive, liveDrop } from "./press.js";

// Rows that are a button in Morphe (it runs something instead of storing a value) get a button here too.
// In the app a tap runs Morphe's own row (app-post.js, MorpheApp.action), so its dialog opens exactly as
// in the regular settings; the web preview shows the same dialog with Morphe's texts.
const ACTION_ROWS = {
  morphe_loop_count_clear: { btn: "Clear", icon: "reset", ask: "Clear saved loop counts?", msg: "The videos of your playlists forget their loop count, and Loop video no longer turns on when a playlist plays them", ok: "Clear", done: "Saved loop counts cleared" },
  morphe_pref_import_export: { btn: "Open", icon: "copy", own: true, run: () => importExportDialog() },
  // Settings menu filter (SettingsMenuFilterPickerPreference): the editor's own dialog, in the app too (own)
  morphe_settings_menu_filter: { btn: "Open", icon: "tune", own: true, run: () => menuFilterDialog() },
  // Series Tracker's own rows (BackupPreference, CompletionPreference; Backup and restore did nothing, and
  // the phone said it was not available): in the app Morphe's own sheet opens, here its copy
  morphe_series_tracker_backup: { btn: "Open", icon: "save", run: () => seriesBackupDialog() },
  morphe_series_tracker_completion: { btn: "Edit", icon: "tune", run: () => seriesCompletionDialog() },
  // Customize captions (CaptionAppearanceEditor): the editor's own redraw of Morphe's screen, in the app too (list-captions.js)
  morphe_caption_appearance_editor: { btn: "Open", icon: "tune", own: true, run: () => captionDialog() },
  // Theme colors (ThemeColorPreference): the editor's own redraw of Morphe's dialog with a live preview, in the app too (list-theme.js)
  morphe_theme_colors: { btn: "Open", icon: "palette", own: true, run: () => themeDialog() },
  // Pick photo or PNG (ShortsLikePhotoPreference): the file picker, and once a photo is there Morphe's list, Change or Remove
  morphe_shorts_like_photo_file: { btn: "Choose", icon: "image", run: () => {
    const k = "morphe_shorts_like_photo_file", put = url => { if (pickedFiles[k]) URL.revokeObjectURL(pickedFiles[k]); if (url) pickedFiles[k] = url; else delete pickedFiles[k]; select(k, "list"); };
    const pick = () => { const i = Object.assign(document.createElement("input"), { type: "file", accept: "image/*" }); i.onchange = () => { if (!i.files[0]) return; ensureMod(); setPref("morphe_shorts_like_photo_enabled", true); commit(); put(URL.createObjectURL(i.files[0])); snack("Shorts liked heart updated"); }; i.click(); };
    if (!pickedFiles[k]) return pick();
    openDialog(`<div class="di">${I("image")}</div><h2 id="dlgTitle">Shorts liked heart</h2>
      <div class="acts"><button class="dbtn tonal" id="dChg">Change photo</button><button class="dbtn tonal" id="dRem">Remove</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
    $("dChg").onclick = () => { closeDialog(); pick(); };
    $("dRem").onclick = () => { closeDialog(); put(null); };
    $("dBack").onclick = closeDialog;
  } },
  // Yandex account (YandexSignIn.show): Morphe's dialog. Yandex's own page behind "Sign in" opens on the phone only
  morphe_vot_yandex_account: { btn: "Sign in", icon: "you", run: () => {
    openDialog(`<div class="di">${I("you")}</div><h2 id="dlgTitle">Yandex account</h2><p>Not signed in. Only the live voice of Yandex requires an account</p>
      <div class="acts"><button class="dbtn primary" id="dSign">Sign in</button><button class="dbtn tonal" id="dTok">Enter token</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
    $("dSign").onclick = $("dTok").onclick = () => { closeDialog(); snack("Yandex's sign-in opens in the YouTube app only"); };
    $("dBack").onclick = closeDialog;
  } },
  // Reset manual caption choices (CaptionVisibilityResetPreference): a row that does something, not a setting, so a pill
  // of its own on the right (Dec 11, Max: "should be a separate special element, rather than a default settings card").
  // Morphe's list of actions: forget the saved choice for videos or for Shorts, then its toast. In the app Morphe's row runs.
  morphe_caption_reset_cc: { btn: "Reset", icon: "reset", run: () => {
    openDialog(`<div class="di">${I("reset")}</div><h2 id="dlgTitle">Reset manual caption choices</h2>
      <div class="acts"><button class="dbtn tonal" id="dVid">Forget choice for videos</button><button class="dbtn tonal" id="dSho">Forget choice for Shorts</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
    $("dVid").onclick = () => { closeDialog(); snack("Videos use the current caption visibility mode"); };
    $("dSho").onclick = () => { closeDialog(); snack("Shorts use the current caption visibility mode"); };
    $("dBack").onclick = closeDialog;
  } },
};
// Info rows ("cards like this, that are informative, rather than having a function cannot be displayed
// inside a settings pill as that's reserved for functions"): Morphe's rows that only explain (a screen's About text,
// an attribution, guidelines, a note about another setting) are drawn as a plain note between the cards, with an
// info icon and no card around them (renderList takes them out of their group; list.css .row.note).
// (the Captions screen's About is a group of notes Morphe names by section, morphe_captions_about_<section>: one note here)
const NOTE_KEY = /_(about|about_api|attribution|info|guidelines|not_available|about_\$section)$/;
const isNote = k => { const p = PREF[k]; return !!p && p.widget === "NonInteractivePreference" && !p.type && !ACTION_ROWS[k] && !ROW_TOGGLES[k] && !SCN[k] && !DEMOS[k] && !/^morphe_settings_screen_/.test(k) && NOTE_KEY.test(k.replace(/:.*/, "")) && !/(Tap|Click) here to (continue|fetch)/i.test(String(p.summary || "")); };
const NOTE_CARD = /^<div class="row note[ "]/;
// Import / Export as Morphe's own dialog has it (AbstractPreferenceFragment.showImportExportTextDialog,
// Setting.exportToJson / importFromJSON): the settings that differ from their default, sorted by key, as
// JSON lines without the outer braces, editable; Export to file / Import from file; Save applies the text (a
// setting it names takes that value, every other setting goes back to its default), Copy copies it,
// Cancel closes. The messages are Morphe's. The app has this dialog too, with Morphe's file pickers (app-post.js OWN_DIALOG).
const IE_KINDS = new Set(["boolean", "integer", "long", "float", "string", "enum"]);
// (valueType: a setting whose row opens Morphe's own editor in the app keeps its value kind there, app-pre.js)
const ieKind = k => PREF[k].type || PREF[k].valueType;
const ieKeys = () => [...Object.keys(PREF).filter(k => IE_KINDS.has(ieKind(k))), ...rowless().keys()];
// what Morphe leaves out of its text (ImportExport.EXCLUDE): a text without them leaves them as they are
const IE_LEFT_OUT = new Set(["morphe_proxy_auth_password", "morphe_series_tracker_record_followed_progress", "morphe_series_tracker_youtube_progress"]);
// The name in the text: Morphe's own (the app may know a setting under another one than the catalogue, app-pre.js)
// without its "morphe_" (Setting.getImportExportKey). Texts of older editors have the whole names: both are read.
const ieFull = k => ext.morpheKey ? ext.morpheKey(k) : k, ieName = k => ieFull(k).replace(/^morphe_/, "");
function exportText() {
  const lines = ieKeys().filter(k => !IE_LEFT_OUT.has(k) && !sameVal(state[k], defaults[k])).map(k => [ieName(k), state[k]]).sort(([a], [b]) => a < b ? -1 : 1).map(([k, v]) => `${JSON.stringify(k)}:${JSON.stringify(v)}`);
  return lines.length ? lines.join(",\n") + "," : ""; // (Morphe's ends in a comma)
}
function importText(text) {
  if (text === exportText()) return;
  let t = text.trim().replace(/,$/, ""), json;
  if (!/^\{/.test(t)) t = "{" + t + "}"; // Morphe adds the braces it leaves out of the export
  try { json = JSON.parse(t); if (!json || typeof json !== "object" || Array.isArray(json)) throw new Error("Not a JSON object"); }
  catch (e) { snack(`Import failed: ${esc(e.message)}`); return; } // (the browser's message quotes the pasted text)
  // everything is read before anything is changed: one value that can't be read leaves the settings as they were
  const puts = {}, read = new Set();
  for (const k of ieKeys()) {
    const name = [ieName(k), ieFull(k), k].find(x => Object.hasOwn(json, x)); read.add(name);
    if (!name && IE_LEFT_OUT.has(k)) continue;
    const v = name ? fitValue(k, json[name]) : defaults[k];
    if (v === undefined && name) { snack(`Import failed: ${esc(name)} can't be ${esc(JSON.stringify(json[name]))}`); return; }
    if (!sameVal(state[k], v)) puts[k] = v;
  }
  const n = Object.keys(puts).length;
  setPrefs(puts);
  commit();
  const left = Object.keys(json).filter(x => !read.has(x)).length;
  snack(Object.keys(json).length ? `Imported ${n} settings${left ? `, left out ${left} that this editor has no row for` : ""}` : "Morphe settings reset to default");
  if (n && window.MorpheApp) try { MorpheApp.imported(); } catch { /* the App view, or an older app */ } // (what Morphe does after an import: it asks before a Yandex voice is used)
}
const SEL_ENTS = {}; // a long list's choices, as its button was drawn with them
function choiceDialog(k) {
  const ents = SEL_ENTS[k] || PREF[k].entries || [], v = state[k];
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><div class="chlist" role="listbox" aria-labelledby="dlgTitle">${ents.map(e => `<button class="chopt" role="option" data-chv="${esc(e.value)}" aria-selected="${sameVal(e.value, v)}"><i class="rad"></i><span>${esc(e.label)}${isNewVal(k, e.value) ? NEW_TAG : ""}</span></button>`).join("")}</div>
    <div class="acts"><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const box = $("dlgBox"), on = box.querySelector('.chopt[aria-selected="true"]'), list = box.querySelector(".chlist");
  if (on && list) list.scrollTop = on.offsetTop - list.clientHeight / 2 + on.offsetHeight / 2;
  $("dBack").onclick = closeDialog;
  let pickT = 0; setDlgOnClose(() => clearTimeout(pickT)); // (Cancel or Back while the picked dot fills: nothing is saved)
  list.onclick = e => {
    const b = e.target.closest(".chopt"); if (!b) return; clearTimeout(pickT);
    list.querySelectorAll(".chopt").forEach(x => x.setAttribute("aria-selected", String(x === b))); tapFeel("tick");
    pickT = setTimeout(() => { closeDialog(); ensureMod(); const before = state[k]; setPref(k, coerce(k, b.dataset.chv)); afterChange(k, before); }, 140);
  };
}
// Every list Morphe asks you to pick from with its shared MultiChoiceDialog (Known languages, Caption language order,
// the translation menu, and any new pop-up Morphe builds on it) opens here, in the editor's design (Max, Dec 10: "latest
// morphe patches added several new pop up menus ... The patch must automatically adapt them to our designs"). m is the
// dialog as Morphe builds it (MultiChoiceDialog.Builder): title, message, choices [{value, label}], picked [values],
// single, ordered (limit, limitMessage, pickedTitle, availableTitle, emptyMessage), searchHint / noMatches, saveText,
// extras [{label, checked}] (switches Morphe adds above the list). In the app the dialog is Morphe's own, read off the
// screen (NativeDialogMirror); on the web it comes from the catalogue (choicesOf). done({ picked, extras }) on Save;
// a single choice saves as it is tapped, as the editor's own option lists do. o.onCancel: Cancel, Back or a tap beside.
function choicesDialog(m, done, o = {}) {
  const ch = (m.choices || []).map(c => ({ value: String(c.value), label: String(c.label ?? c.value) }));
  const known = new Set(ch.map(c => c.value)), single = !!m.single, ordered = !!m.ordered && !single;
  const limit = m.limit > 0 ? m.limit : Infinity, extras = (m.extras || []).map(e => ({ label: String(e.label || ""), on: !!e.checked }));
  let picked = [...new Set((m.picked || []).map(String))].filter(v => known.has(v)), q = "";
  // (a list that is not ordered opens with the picked entries first and keeps its order while open, as Morphe's does)
  const listed = ordered ? ch : [...picked.map(v => ch.find(c => c.value === v)), ...ch.filter(c => !picked.includes(c.value))];
  const lab = v => (ch.find(c => c.value === v) || {}).label || v, hit = c => !q || c.label.toLowerCase().includes(q) || c.value.toLowerCase().includes(q);
  const opt = (c, on, dis) => `<button class="chopt${single ? "" : " multi"}" role="option" data-chv="${esc(c.value)}" aria-selected="${on}"${dis ? " disabled" : ""}><i class="${single ? "rad" : "chk"}"></i><span>${esc(c.label)}</span></button>`;
  const prow = v => `<div class="ordrow chpick" data-id="${esc(v)}"><button class="chopt multi" data-chout="${esc(v)}" aria-selected="true"><i class="chk"></i><span>${esc(lab(v))}</span></button><span class="ordh" role="button" aria-label="Drag ${esc(lab(v))}">${I("dragh")}</span></div>`;
  const msg = t => t ? `<p class="chmsg">${esc(t)}</p>` : "";
  const body = () => {
    if (!ordered) { const rows = listed.filter(hit); return rows.length ? rows.map(c => opt(c, picked.includes(c.value))).join("") : msg(m.noMatches); }
    const full = picked.length >= limit, rest = ch.filter(c => !picked.includes(c.value) && hit(c));
    return `${m.pickedTitle ? `<h3 class="chsec">${esc(m.pickedTitle)}</h3>` : ""}<div class="ordlist chpicked" id="chPicked">${picked.map(prow).join("")}</div>${picked.length ? "" : msg(m.emptyMessage)}
      ${m.availableTitle ? `<h3 class="chsec">${esc(m.availableTitle)}</h3>` : ""}${full ? msg(m.limitMessage) : rest.length ? rest.map(c => opt(c, false)).join("") : msg(m.noMatches)}`;
  };
  const ex = extras.map((e, i) => `<button class="chopt multi chex" data-chx="${i}" aria-selected="${e.on}"><i class="chk"></i><span>${esc(e.label)}</span></button>`).join("");
  openDialog(`<h2 id="dlgTitle">${esc(m.title || "")}</h2>${m.message ? `<p>${esc(m.message)}</p>` : ""}${ex ? `<div class="chextras">${ex}</div>` : ""}
    ${m.searchHint ? `<label class="search chsearch">${I("search")}<input type="text" id="chQ" placeholder="${esc(m.searchHint)}" aria-label="${esc(m.searchHint)}" autocomplete="off" spellcheck="false"></label>` : ""}
    <div class="chlist${ordered ? " chord" : ""}" id="chList" role="listbox" aria-labelledby="dlgTitle" aria-multiselectable="${!single}">${body()}</div>
    <div class="acts">${single ? "" : `<button class="dbtn primary" id="chOk">${esc(m.saveText || "Save")}</button>`}<button class="dbtn tonal" id="dBack">Cancel</button></div>`, { low: !!o.low });
  const list = $("chList");
  const redraw = () => { const y = list.scrollTop; list.innerHTML = body(); list.scrollTop = y; if (ordered && $("chPicked")) dragSort($("chPicked")); };
  if (ordered && $("chPicked")) dragSort($("chPicked"));
  list.addEventListener("ordmoved", () => { picked = [...list.querySelectorAll("#chPicked .ordrow")].map(r => r.dataset.id); });
  const on = list.querySelector('.chopt[aria-selected="true"]'); if (single && on) list.scrollTop = on.offsetTop - list.clientHeight / 2 + on.offsetHeight / 2;
  let pickT = 0; setDlgOnClose(() => { clearTimeout(pickT); o.onCancel && o.onCancel(); });
  const save = () => { setDlgOnClose(null); closeDialog(); done({ picked: [...picked], extras: extras.map(e => e.on) }); };
  list.onclick = e => {
    const out = e.target.closest("[data-chout]"); if (out) { picked = picked.filter(v => v !== out.dataset.chout); tapFeel("tick"); redraw(); return; }
    const b = e.target.closest(".chopt[data-chv]"); if (!b || b.disabled) return; const v = b.dataset.chv;
    if (single) { picked = [v]; list.querySelectorAll(".chopt").forEach(x => x.setAttribute("aria-selected", String(x === b))); tapFeel("tick"); clearTimeout(pickT); pickT = setTimeout(save, 140); return; }
    if (ordered) { if (picked.length < limit) { picked.push(v); tapFeel("tick"); redraw(); } return; }
    const was = picked.includes(v); picked = was ? picked.filter(x => x !== v) : [...picked, v]; b.setAttribute("aria-selected", String(!was)); tapFeel("tick");
  };
  const box = $("dlgBox"); box.querySelectorAll("[data-chx]").forEach(b => b.onclick = () => { const e = extras[+b.dataset.chx]; e.on = !e.on; b.setAttribute("aria-selected", String(e.on)); tapFeel("tick"); });
  if ($("chQ")) $("chQ").addEventListener("input", () => { q = $("chQ").value.trim().toLowerCase(); redraw(); });
  if ($("chOk")) $("chOk").onclick = save;
  $("dBack").onclick = closeDialog;
}
// The rows Morphe opens such a list from (Known languages, Preferred languages, Auto-translate menu): on the web the
// catalogue holds the dialog as Morphe's row class builds it (extract_catalogue.py pick_dialog: its entries, sections,
// search, the setting Save writes and how, the switches above the list), so the row opens it here as it does on the
// phone ("'Customize captions' ... settings pill doesn't open in preview", Max, Dec 10: rows that opened nothing). In the
// app Morphe's own row runs and its dialog is shown in this design instead (app-post.js morpheNativeDialog).
// Languages are listed by their English names and sorted by them, as Morphe sorts them by the phone's language.
const LANG_NAMES = (() => { try { return new Intl.DisplayNames(["en"], { type: "language" }); } catch { return null; } })();
const langName = c => { try { return (LANG_NAMES && LANG_NAMES.of(c === "pt" ? "pt-BR" : c)) || c; } catch { return c; } }; // (YouTube's pt is Brazilian, AutoTranslateCaptionsPatch)
const pickable = k => !!(PREF[k] && PREF[k].pick && !(ext.liveActions && ext.liveActions.has(k) && !(window.MorpheApp && MorpheApp.preview)));
const pickVal = (key, d) => key in state ? state[key] : d;
function pickModel(k) {
  const pk = PREF[k].pick, key = pk.save || k;
  const langs = pk.choices.filter(c => c.lang).map(c => ({ value: c.value, label: langName(c.value) })).sort((a, b) => a.label.localeCompare(b.label, "en"));
  const raw = pickVal(key, key === k ? defaults[k] : pk.saveDefault);
  const picked = pk.single ? [String(raw ?? "")] : String(raw ?? "").split(pk.join || ",").map(x => x.trim()).filter(Boolean);
  return { ...pk, title: shownTitle(k), choices: [...pk.choices.filter(c => !c.lang), ...langs], picked,
    extras: (pk.extras || []).map(e => ({ label: e.label, checked: !!pickVal(e.key, e.default) })) };
}
function pickSummary(k) {
  const m = pickModel(k), lab = new Map(m.choices.map(c => [String(c.value), c.label]));
  const names = m.picked.filter(v => lab.has(v)).map(v => lab.get(v));
  return names.length ? names.join(", ") : m.emptyMessage || "None";
}
function pickDialog(k) {
  const pk = PREF[k].pick, key = pk.save || k;
  choicesDialog(pickModel(k), r => {
    const v = pk.single ? r.picked[0] : r.picked.join(pk.join || ","), before = state[key];
    // (only the picks the list can show count: Morphe's "legacy" is no pick, and Save with nothing picked wrote "" over it)
    const was = pickModel(k), had = [...new Set(was.picked)].filter(x => was.choices.some(c => String(c.value) === x));
    const puts = [[key, v, pk.single ? was.picked[0] : had.join(pk.join || ",")], ...(pk.extras || []).map((e, i) => [e.key, r.extras[i], was.extras[i].checked])].filter(([, y, w]) => !sameVal(w, y));
    if (!puts.length) return;
    ensureMod();
    for (const [x, y] of puts) setPref(x, PREF[x] ? coerce(x, y) : y); // (the favourites and the switches are settings of Morphe's own with no row)
    if (PREF[key]) afterChange(key, before); else { store.save(); renderList(); }
  });
}
// Every Reset (and Default) button does nothing while there is nothing to reset: greyed out, it takes no press and opens
// no popup ("when there's nothing to reset (targets are already default) the pop up is not triggered and
// the button does nothing on press"). Returns the check, to run again when what it resets changes.
function resetGuard(btn, atDefault) { if (!btn) return () => {}; const f = () => { btn.disabled = !!atDefault(); }; f(); return f; }
// A dialog whose value the preview follows while it is edited (text, buttons order) sits under the preview like the
// colour picker (openDialog o.low), so what it changes stays in view; one for a setting with no picture stays centred.
// (a part of the preview of its own: a setting that only points at another one's part has nothing there to change)
// (the buttons order: the bar it orders, ORDER_KEYS, btnorder.js)
const drawsPicture = k => !!(SCN[k] || LIVE_HUD[k] || ORDER_KEYS.has(k) || document.querySelector(`#stage [data-k="${CSS.escape(k)}"], #stage [data-also~="${CSS.escape(k)}"]`));
// A text setting's dialog ("API endpoint should open the animated pop up when the box is pressed. apply
// to any other such instances"): Morphe's own text dialog in the editor's design, grown from the box. The field
// takes the keyboard as it opens (typeNow), and the dialog glides up under the top bar (dlgTyping, keyboard.js).
// OK (or Enter) keeps the text, Cancel, Back or a tap beside it leave the value as it was, Default puts Morphe's back.
// Copy: the box's text goes to the clipboard and the dialog closes, as in Morphe's
function copyBox(ta) {
  try { navigator.clipboard.writeText(ta.value).catch(() => { ta.select(); document.execCommand("copy"); }); } catch { try { ta.select(); document.execCommand("copy"); } catch { /* no clipboard */ } }
  snack("Copied to clipboard"); closeDialog();
}
function textDialog(k) {
  // (a default the setting's own check refuses can't be put back: Copy in its place, as Morphe has it: Your private user ID)
  const d = defaults[k], chk = CHANGE_CHECKS[PREF[k].onChange?.check], copy = d != null && chk && !chk.ok(d, k);
  // the field wraps a long value onto more lines and grows with it (API endpoint's link was cut to one
  // line); Enter keeps the value, or adds a line where Morphe's box does (PREF.multiLine: scripts, cookies, words)
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2><textarea class="dtext" id="dText" rows="1" spellcheck="false" autocomplete="off" aria-labelledby="dlgTitle">${esc(state[k] ?? "")}</textarea>
    <div class="acts"><button class="dbtn primary" id="dtOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button>${d != null ? `<button class="dbtn tonal" id="dtDef">${copy ? "Copy" : "Default"}</button>` : ""}</div>`, { low: drawsPicture(k), typing: true });
  const lines = PREF[k].multiLine || /\n/.test(String(state[k] ?? "")); // a list with an entry on each line (isListBox left it as text): its line breaks stay, Enter adds one
  const f = $("dText"), fit = () => { f.style.height = "auto"; f.style.height = f.scrollHeight + "px"; f.style.overflowY = f.scrollHeight > f.clientHeight + 1 ? "auto" : ""; };
  const defChk = resetGuard($("dtDef"), () => f.value === String(d));
  // the preview follows the text as it is typed (colorLive, press.js); Cancel, Back or a tap beside put it back
  const before = state[k], was = before; let moved = false;
  const live = () => { const v = coerce(k, f.value); if (!moved && sameVal(v, was)) return; moved = true; colorLive(k, v, before); };
  fit(); f.addEventListener("input", () => { if (!lines && /\n/.test(f.value)) f.value = f.value.replace(/\n+/g, ""); fit(); defChk(); live(); });
  setDlgOnClose(() => { if (moved) colorLive(k, before, before, true); });
  const keep = () => {
    const v = coerce(k, f.value); setDlgOnClose(null); closeDialog(); liveDrop();
    if (sameVal(v, was)) { if (moved) colorLive(k, before, before, true); return; }
    // a text picked among choices (Custom, TEMPLATE_CUSTOM): the lit pill glides to the one the new text is, like a tap
    const pill = document.querySelector(`#list .ctl.optgrid .opt.tplcustom[data-set="${CSS.escape(k)}"]`); if (pill) optSnap(pill);
    ensureMod(); setPref(k, v); afterChange(k, before); if (pill) optGlide();
  };
  $("dtOk").onclick = keep;
  f.onkeydown = e => { if (e.key === "Enter" && !lines) { e.preventDefault(); keep(); } };
  $("dBack").onclick = closeDialog;
  if ($("dtDef")) $("dtDef").onclick = copy ? () => copyBox(f) : () => { f.value = String(d); fit(); defChk(); live(); tapFeel("tick"); };
  typeNow(f); // the keyboard comes up with the dialog (keyboard.js)
}
// Settings menu filter (Morphe's SettingsMenuFilterPickerPreference, it didn't open in the preview, and
// on the phone Morphe's own list opened, out of the editor's design): the items of YouTube's own settings screen,
// as Morphe found them the last time that screen was open (morphe_settings_menu_filter_discovered, a JSON list of
// {parent, title}), each with a Hide / Show switch. A hidden item is a line of morphe_settings_menu_filter_strings;
// hiding a group hides what is in it, so its items are locked meanwhile. OK saves (YouTube restarts to apply),
// Cancel keeps the old filter, Reset shows everything again.
const MF_FOUND = "morphe_settings_menu_filter_discovered", MF_LIST = "morphe_settings_menu_filter_strings";
// (the preview has no YouTube settings screen behind it: the items it shows on a phone in English)
const MF_SAMPLE = [["General", ["Remind me to take a break", "Remind me when it's bedtime", "Playback in feeds", "Appearance", "App language"]],
  ["Account"], ["Family Center"], ["Data saving"], ["Autoplay"], ["Video quality preferences"], ["Downloads"], ["Watch on TV"],
  ["Manage all history"], ["Your data in YouTube"], ["Privacy"], ["Try experimental new features"], ["Purchases and memberships"],
  ["Billing and payments"], ["Notifications"], ["Connected apps"], ["Live chat"], ["Captions"], ["Accessibility"], ["About"]]
  .flatMap(([t, kids]) => [{ title: t }, ...(kids || []).map(c => ({ parent: t, title: c }))]);
function menuFilterRows() {
  let found = null;
  try { const raw = state[MF_FOUND]; if (typeof raw === "string" && raw.trim()) found = JSON.parse(raw); } catch { found = null; }
  if (!found && !(INAPP && !(window.MorpheApp && MorpheApp.preview))) found = MF_SAMPLE;
  const roots = [], kids = {};
  for (const n of found || []) { if (!n || !n.title) continue; if (n.parent) (kids[n.parent] = kids[n.parent] || new Set()).add(n.title); else if (!roots.includes(n.title)) roots.push(n.title); }
  return roots.flatMap(r => kids[r] && kids[r].size ? [{ title: r, cat: true }, ...[...kids[r]].map(c => ({ title: c, parent: r }))] : [{ title: r }]);
}
function menuFilterDialog() {
  const k = MF_LIST, rows = menuFilterRows(), was = String(state[k] ?? "");
  const hidden = new Set(was.split("\n").map(x => x.trim().toLowerCase()).filter(Boolean));
  const on = t => hidden.has(t.toLowerCase());
  const locked = r => !!r.parent && on(r.parent);
  const sw = r => { const h = on(r.title) || locked(r); return `<button class="lt7" role="switch" data-mf="${esc(r.title)}" aria-checked="${!h}" data-at="${h ? "l" : "r"}" data-tone="${h ? "neg" : "pos"}" aria-label="${esc(r.title)}: ${h ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`; };
  const row = r => `<div class="mfrow${r.parent ? " kid" : ""}${r.cat ? " cat" : ""}${locked(r) ? " dim" : ""}" data-mfrow="${esc(r.title)}"><span class="mfl">${esc(r.title)}</span>${sw(r)}</div>`;
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle("morphe_settings_menu_filter") || "Settings menu filter")}</h2>
    ${rows.length ? `<div class="ordlist mflist" id="mfList">${rows.map(row).join("")}</div>` : `<p>Open the standard app settings screen once to populate the list</p>`}
    <div class="acts"><button class="dbtn primary" id="mfOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn text neg" id="mfReset">Reset</button></div>`);
  const list = $("mfList"), resetChk = resetGuard($("mfReset"), () => !hidden.size);
  const draw = () => { if (!list) return; rows.forEach(r => { const el = list.querySelector(`[data-mfrow="${CSS.escape(r.title)}"]`); if (!el) return; el.classList.toggle("dim", locked(r));
    const b = el.querySelector(".lt7"), h = on(r.title) || locked(r), now = h ? "l" : "r";
    if (b.dataset.at !== now) toggleGlide(b, b.dataset.at, now, v => { b.dataset.at = v; b.dataset.tone = v === "l" ? "neg" : "pos"; b.setAttribute("aria-checked", String(v !== "l")); }); }); resetChk(); };
  if (list) list.addEventListener("click", e => {
    const b = e.target.closest("[data-mf]"); if (!b) return;
    const r = rows.find(x => x.title === b.dataset.mf); if (!r || locked(r)) return;
    const t = r.title.toLowerCase(); if (hidden.has(t)) hidden.delete(t); else hidden.add(t);
    tapFeel("toggle"); draw();
  });
  // the lines as Morphe writes them: the item's own spelling, in the order they were hidden
  const save = () => { const keep = was.split("\n").filter(l => l.trim() && hidden.has(l.trim().toLowerCase())), have = new Set(keep.map(l => l.trim().toLowerCase()));
    const v = [...keep, ...rows.filter(r => hidden.has(r.title.toLowerCase()) && !have.has(r.title.toLowerCase())).map(r => r.title)].join("\n");
    closeDialog(); if (v === was) return; ensureMod(); setPref(k, v); commit(); renderBar(); };
  $("mfOk").onclick = save;
  $("dBack").onclick = closeDialog;
  $("mfReset").onclick = () => { if ($("mfReset").disabled) return; hidden.clear(); draw(); tapFeel("tick"); };
}
// Navigation buttons order and Toolbar buttons order (NavigationButtonsOrderPreference.onClick): the dialog lists the
// buttons, each with a drag handle; the buttons not shown now are dimmed. Dragging a handle moves its row, and a row it
// passes by half its height trades places (Morphe moves the other row, eased here); letting go eases the row into its
// place. OK saves the order when it changed (from no order, it always saves), Cancel keeps the old one, Reset goes
// back to YouTube's order. The bar in the preview is drawn in the saved order (btnorder.js inOrder).
function orderDialog(k) {
  // (Button positions: the bottom row's heading is a row of the list too, so a button dragged past it changes rows)
  const row = b => b.line ? `<div class="ordrow ordhead" data-id="${esc(b.id)}">${esc(b.label)}</div>` : `<div class="ordrow${b.shown ? "" : " dim"}" data-id="${esc(b.id)}"><span class="ordl">${b.icon ? I(b.icon) : ""}<span>${esc(b.label)}</span></span><span class="ordh" role="button" aria-label="Drag ${esc(b.label)}">${I("dragh")}</span></div>`;
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2>${k === LAYOUT_KEY ? `<div class="ordrow ordhead">Top of the player</div>` : ""}<div class="ordlist" id="ordList">${orderList(k).map(row).join("")}</div>
    <div class="acts"><button class="dbtn primary" id="odOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn text neg" id="odReset">Reset</button></div>`, { low: drawsPicture(k) }); // (Reset in red, as in the other dialogs)
  // (Button positions: the default layout is saved as the default value, as Morphe's own save does, so a later default order applies)
  const base = orderValue(defaultOrderList(k).map(b => b.id)), order = () => orderValue([...list.children].map(r => r.dataset.id));
  // the bar in the preview takes each move at once (colorLive, press.js); Cancel, Back or a tap beside put it back
  const before = state[k], was = String(before ?? ""), now = () => k === LAYOUT_KEY && order() === base ? String(defaults[k] ?? "") : order();
  let moved = false, shut = false; // (shut: a row still held as the dialog closes changes nothing more)
  const list = $("ordList"), save = v => { shut = true; setDlgOnClose(null); closeDialog(); liveDrop(); if (v === was) { if (moved) colorLive(k, before, before, true); return; } ensureMod(); setPref(k, v); afterChange(k, before); };
  const resetChk = resetGuard($("odReset"), () => was === String(defaults[k] ?? "") && order() === base);
  setDlgOnClose(() => { shut = true; if (moved) colorLive(k, before, before, true); });
  dragSort(list); list.addEventListener("ordmoved", () => { if (shut) return; resetChk(); moved = true; colorLive(k, now(), before); });
  $("odOk").onclick = () => save(now());
  $("dBack").onclick = closeDialog;
  $("odReset").onclick = () => save(String(defaults[k] ?? ""));
}
// a row moved in the list eases from where it was (transform only)
function slideFrom(el, top) { const d = top - el.offsetTop; if (d) el.animate([{ transform: `translateY(${d}px)` }, { transform: "none" }], { duration: 150, easing: "cubic-bezier(.2,0,0,1)" }); }
const ORD_EDGE = 40, ORD_SPEED = .5; // px from the edge where a dragged row makes the list scroll; px a ms at the most
function dragSort(list) {
  list.addEventListener("pointerdown", e => {
    const h = e.target.closest(".ordh"); if (!h || e.button > 0) return;
    const row = h.closest(".ordrow"); e.preventDefault(); h.setPointerCapture(e.pointerId); tapFeel("tick");
    const z = list.getBoundingClientRect().height / (list.offsetHeight || 1) || 1; // the dialog may be drawn scaled
    let y0 = e.clientY / z, y = e.clientY; row.classList.add("drag");
    // held near the edge of what scrolls (the list, or the list it is part of), it scrolls on and the row stays under the finger
    let sc = list; while (sc.id !== "dlgBox" && sc.scrollHeight - sc.clientHeight < 2) sc = sc.parentElement;
    const end = sc.scrollHeight - sc.clientHeight; let at = sc.scrollTop, t0 = 0, raf = 0; sc.style.overflowAnchor = "none";
    const edge = t => {
      if (!list.offsetHeight) { sc.style.overflowAnchor = ""; return; } // (closed with Back while the row was held)
      const r = sc.getBoundingClientRect(), far = Math.max(0, y - r.bottom + ORD_EDGE) || Math.min(0, y - r.top - ORD_EDGE), was = sc.scrollTop;
      if (far * (y - e.clientY) > 0 && Math.abs(y - e.clientY) > 8) { // (not for a row only taken hold of there)
        at = Math.max(0, Math.min(end, at + Math.max(-1, Math.min(1, far / ORD_EDGE)) * ORD_SPEED * Math.min(50, t - (t0 || t))));
        sc.scrollTop = at; if (sc.scrollTop !== was) { y0 -= sc.scrollTop - was; move(); }
      } else at = was;
      t0 = t; raf = requestAnimationFrame(edge);
    };
    const move = ev => {
      if (ev) y = ev.clientY;
      let off = y / z - y0;
      const next = row.nextElementSibling, prev = row.previousElementSibling;
      if (off > 0 && next && off > next.offsetHeight / 2) { const t = next.offsetTop; list.insertBefore(next, row); slideFrom(next, t); y0 += next.offsetHeight; off -= next.offsetHeight; tapFeel("tick"); list.dispatchEvent(new Event("ordmoved", { bubbles: true })); }
      else if (off < 0 && prev && -off > prev.offsetHeight / 2) { const t = prev.offsetTop; list.insertBefore(prev, row.nextSibling); slideFrom(prev, t); y0 -= prev.offsetHeight; off += prev.offsetHeight; tapFeel("tick"); list.dispatchEvent(new Event("ordmoved", { bubbles: true })); }
      row.style.transform = `translateY(${off}px)`;
    };
    raf = requestAnimationFrame(edge);
    const up = () => {
      cancelAnimationFrame(raf); sc.style.overflowAnchor = "";
      h.removeEventListener("pointermove", move); h.removeEventListener("pointerup", up); h.removeEventListener("pointercancel", up);
      const from = row.style.transform; row.style.transform = ""; row.classList.remove("drag");
      if (from) row.animate([{ transform: from }, { transform: "none" }], { duration: 150, easing: "cubic-bezier(.2,0,0,1)" });
      list.dispatchEvent(new Event("ordmoved", { bubbles: true }));
    };
    h.addEventListener("pointermove", move); h.addEventListener("pointerup", up); h.addEventListener("pointercancel", up);
  });
}
// ---------- Colour settings ("Translated text color" opened the phone's plain white colour box, and the
// preview could not be followed while the colour changed). One picker for every colour setting, in the editor's
// dialog design, grown from the colour pill like every popup. It sits under the preview, which stays in view and
// undimmed, and every move of a knob is drawn there at once (colorLive, press.js). Its parts follow Morphe's own
// colour picker: a saturation and brightness square, a hue bar, an opacity bar for the colours Morphe stores with
// opacity (#AARRGGBB), and the hex value. Cancel, Back or a tap beside it put the colour back.
const isColor = k => PREF[k] && PREF[k].type === "string" && /color/.test(k) && /^#[0-9a-f]{6}([0-9a-f]{2})?$/i.test(String(PREF[k].default ?? ""));
const hsv2rgb = (h, s, v) => { const f = n => { const k = (n + h / 60) % 6; return Math.round(255 * (v - v * s * Math.max(0, Math.min(k, 4 - k, 1)))); }; return [f(5), f(3), f(1)]; };
function rgb2hsv(r, g, b) {
  r /= 255; g /= 255; b /= 255; const mx = Math.max(r, g, b), d = mx - Math.min(r, g, b);
  const h = d ? 60 * (mx === r ? ((g - b) / d + 6) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4) : 0;
  return [h, mx ? d / mx : 0, mx];
}
const hex2 = n => n.toString(16).padStart(2, "0").toUpperCase();
// The colour picker: a square (saturation, brightness), the hue bar, the opacity bar (alpha) and the code. pickerHTML draws it,
// pickerWire brings it to life: changed(hex) runs with every change the person makes; set puts another colour in it.
const pickerHTML = (alpha, before) => `<div class="cpk">
      <div class="cpsv" data-cp="sv" role="slider" aria-label="Saturation and brightness"><i class="cpknob"></i></div>
      <div class="cpbar cphue" data-cp="h" role="slider" aria-label="Hue"><i class="cpknob"></i></div>
      ${alpha ? `<div class="cpbar cpalpha" data-cp="a" role="slider" aria-label="Opacity"><i class="cpknob"></i></div>` : ""}
      <div class="cprow">${before ? `<span class="cpsw" title="Before" style="--c:${colCss(before)}"></span>` : ""}<span class="cpsw now"></span><input class="cphex" id="cpHex" spellcheck="false" autocomplete="off" maxlength="${alpha ? 9 : 7}" aria-label="Hex colour"></div>
    </div>`;
function pickerWire(pk, alpha, changed) {
  const hx = pk.querySelector(".cphex"), c = { a: 255, h: 0, s: 0, v: 0 };
  const read = t => { const m = (alpha ? /^#([0-9a-f]{2})?([0-9a-f]{6})$/i : /^#()([0-9a-f]{6})$/i).exec(t); if (!m) return false; const n = parseInt(m[2], 16); [c.h, c.s, c.v] = rgb2hsv(n >> 16, (n >> 8) & 255, n & 255); return m; };
  const hex = () => "#" + (alpha ? hex2(c.a) : "") + hsv2rgb(c.h, c.s, c.v).map(hex2).join("");
  const draw = (typed) => {
    const [r, g, b] = hsv2rgb(c.h, c.s, c.v), col = `rgb(${r},${g},${b})`;
    pk.style.setProperty("--hue", `hsl(${c.h},100%,50%)`); pk.style.setProperty("--rgb", col); pk.style.setProperty("--now", `rgba(${r},${g},${b},${(c.a / 255).toFixed(3)})`);
    pk.style.setProperty("--sx", c.s); pk.style.setProperty("--vy", 1 - c.v); pk.style.setProperty("--hx", c.h / 360); pk.style.setProperty("--ax", c.a / 255);
    if (!typed) hx.value = hex();
  };
  // knobs: a press anywhere on a square or bar puts its knob there, a drag moves it (the page never scrolls under it)
  pk.addEventListener("pointerdown", e => {
    const part = e.target.closest("[data-cp]"); if (!part) return;
    e.preventDefault(); part.setPointerCapture(e.pointerId); tapFeel("tick");
    const move = ev => {
      const r = part.getBoundingClientRect(), x = Math.max(0, Math.min(1, (ev.clientX - r.left) / r.width)), y = Math.max(0, Math.min(1, (ev.clientY - r.top) / r.height)), w = part.dataset.cp;
      if (w === "sv") { c.s = x; c.v = 1 - y; } else if (w === "h") c.h = Math.min(359.9, x * 360); else c.a = Math.round(x * 255);
      // a colour that was fully see-through (Border color is by default) becomes visible once it is picked
      if (w !== "a" && alpha && c.a === 0) c.a = 255;
      draw(); changed(hex());
    };
    move(e);
    part.onpointermove = move; part.onpointerup = part.onpointercancel = () => { part.onpointermove = part.onpointerup = part.onpointercancel = null; };
  });
  hx.addEventListener("input", () => {
    const m = read(hx.value.trim().replace(/^#?/, "#")); if (!m) return;
    if (alpha) { if (m[1]) c.a = parseInt(m[1], 16); else if (c.a === 0) c.a = 255; } // (a see-through colour becomes visible here too)
    draw(true); changed(hex());
  });
  // (a value that is no colour code, from a pasted backup or the app: the picker stays as it is instead of throwing)
  return { hex, set(v) { const m = read(String(v)); if (m) c.a = m[1] ? parseInt(m[1], 16) : 255; draw(); return !!m; } };
}
function colorPop(k) {
  const before = state[k], def = String(PREF[k].default), alpha = def.length === 9;
  openDialog(`<h2 id="dlgTitle">${esc(shownTitle(k))}</h2>${pickerHTML(alpha, before ?? def)}
    <div class="acts cpacts"><button class="dbtn primary" id="cpOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn tonal" id="cpDef">Default</button></div>`, { low: true });
  const defHex = () => { const d = def.toLowerCase(); return alpha && d.length === 7 ? "#ff" + d.slice(1) : d; };
  const pick = pickerWire($("dlgBox").querySelector(".cpk"), alpha, v => { defChk(); colorLive(k, v, before); });
  if (!pick.set(state[k])) pick.set(def);
  const defChk = resetGuard($("cpDef"), () => pick.hex().toLowerCase() === defHex());
  setDlgOnClose(() => { colorLive(k, before, before, true); });
  $("dBack").onclick = closeDialog;
  $("cpDef").onclick = () => { tapFeel("tick"); pick.set(def); defChk(); colorLive(k, pick.hex(), before); };
  $("cpOk").onclick = () => { setDlgOnClose(null); closeDialog(); colorLive(k, pick.hex(), before, true); };
}
function importExportDialog() {
  const inApp = ext.morpheAction && !(window.MorpheApp && MorpheApp.preview);
  openDialog(`<h2 id="dlgTitle">Import / Export</h2><textarea class="iex" id="iexText" spellcheck="false" autocomplete="off" aria-labelledby="dlgTitle"></textarea>${inApp ? "<p>Morphe resets what this text leaves out, your Yandex sign-in too. Export to file has everything.</p>" : ""}
    <div class="iexrow"><button class="dbtn tonal" id="iexOut">Export to file</button><button class="dbtn tonal" id="iexIn">Import from file</button></div>
    <div class="acts"><button class="dbtn primary" id="iexSave">Save</button><button class="dbtn tonal" id="iexCopy">Copy</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const ta = $("iexText"); ta.value = exportText();
  if (!ta.value) setTimeout(() => ta.focus(), 60); // nothing set yet: ready for pasting, as Morphe does
  $("iexSave").onclick = () => { const v = ta.value; closeDialog(); importText(v); };
  $("iexCopy").onclick = () => copyBox(ta);
  $("dBack").onclick = closeDialog;
  // in the app the files go through Morphe's own Import / Export (it holds the system's file pickers)
  if (inApp) { $("iexOut").onclick = $("iexIn").onclick = () => { closeDialog(); ext.morpheAction("morphe_pref_import_export"); }; return; }
  $("iexOut").onclick = () => {
    try {
      saveTextFile("YouTube_Settings", ta.value);
      snack("Settings exported successfully");
    } catch { snack("Failed to export settings"); }
  };
  $("iexIn").onclick = () => {
    pickTextFile(t => { ta.value = t; snack("Settings imported successfully, tap Save to apply"); }, () => snack("Failed to import settings"));
  };
}
// A text file saved as <prefix>_<yyyy-mm-dd>.txt (throws if the browser refuses), and a text file the person picks.
function saveTextFile(prefix, text) {
  const a = document.createElement("a"), d = new Date(), pad = x => String(x).padStart(2, "0");
  a.href = URL.createObjectURL(new Blob([text], { type: "text/plain" }));
  a.download = `${prefix}_${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}.txt`;
  document.body.appendChild(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 1000);
}
function pickTextFile(onText, onFail) {
  const f = document.createElement("input"); f.type = "file"; f.accept = "text/plain,.txt,application/json";
  f.onchange = () => { const file = f.files && f.files[0]; if (!file) return; file.text().then(onText, onFail); };
  f.click();
}
// Series Tracker's Backup and restore (BackupPreference): Morphe's sheet, its explanation, Restore backup and Save backup.
// Save writes the library as Morphe's backup file (Series_Tracker_<date>.txt; the preview has no series, so an empty
// library); Restore reads a file and says what it would add, or that it is no series backup, in Morphe's words.
const SERIES_KEYS = ["morphe_series_tracker_completion_percent", "morphe_series_tracker_completion_seconds"];
const seriesSetting = (k, d) => { const v = Number(state[k]); return Number.isFinite(v) && state[k] !== "" && state[k] != null ? v : d; };
function seriesBackupDialog() {
  openDialog(`<h2 id="dlgTitle">Backup and restore</h2><p>Saves followed series, episode positions and watched choices. Recording and YouTube progress permissions are not included</p>
    <div class="acts"><button class="dbtn primary" id="sbSave">Save backup</button><button class="dbtn tonal" id="sbRestore">Restore backup</button></div>`);
  $("sbSave").onclick = () => {
    closeDialog();
    try {
      saveTextFile("Series_Tracker", JSON.stringify({ version: 1, series: [] }));
      snack("Series backup saved");
    } catch { snack("Could not save the backup. Try another location"); }
  };
  $("sbRestore").onclick = () => {
    closeDialog();
    pickTextFile(t => {
      let n = -1; try { const j = JSON.parse(t); if (j && Array.isArray(j.series)) n = j.series.length; } catch { /* not a backup */ }
      if (n < 0) { snack("This file is not a supported series backup, or is too large. Your library was not changed"); return; }
      openDialog(`<h2 id="dlgTitle">Restore backup</h2><p>Add ${n} series. 0 series already in your library are kept. Existing video progress is kept</p>
        <div class="acts">${n ? '<button class="dbtn primary" id="sbOk">Restore backup</button>' : ""}<button class="dbtn tonal" id="dBack">Cancel</button></div>`);
      if ($("sbOk")) $("sbOk").onclick = () => { closeDialog(); snack(`Restored ${n} series`); };
      $("dBack").onclick = closeDialog;
    }, () => snack("This file is not a supported series backup, or is too large. Your library was not changed"));
  };
}
// Mark episodes watched (CompletionPreference): Morphe's sheet with its two numbers (percentage watched 1-100, seconds
// remaining 0-300), Cancel and Save; a number out of range keeps the sheet open with Morphe's message.
function seriesCompletionDialog() {
  const [pk, sk] = SERIES_KEYS, pv = seriesSetting(pk, 92), sv = seriesSetting(sk, 30);
  openDialog(`<h2 id="dlgTitle">Mark episodes watched</h2><div class="dbody whole"><p>Automatically mark an episode watched after either threshold. The percentage rule also requires no more than 90 seconds left, so the ending of long episodes is not skipped. The remaining-time rule applies to videos longer than one minute; set it to 0 to disable it. Changes apply to future progress updates. Manual watched/unwatched choices are kept</p>
    <p id="scPctL">Percentage watched (1-100)</p><input type="text" class="dtext" id="scPct" inputmode="numeric" value="${pv}" autocomplete="off" aria-labelledby="scPctL">
    <p id="scSecL">Seconds remaining (0-300; 0 disables)</p><input type="text" class="dtext" id="scSec" inputmode="numeric" value="${sv}" autocomplete="off" aria-labelledby="scSecL"></div>
    <div class="acts"><button class="dbtn primary" id="scOk">Save</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  const num = (id, lo, hi) => { const t = $(id).value.trim(); if (!/^[0-9]{1,3}$/.test(t) || +t < lo || +t > hi) { snack(`Enter a value from ${lo} to ${hi}`); return null; } return +t; };
  $("scOk").onclick = () => {
    const p = num("scPct", 1, 100); if (p == null) return; const q = num("scSec", 0, 300); if (q == null) return;
    // (setPref, not setPrefs: the user's own change, which Morphe may ask about; setPrefs marks a reset, undo or import)
    closeDialog(); ensureMod(); setPref(pk, p); setPref(sk, q); store.save(); renderBar(); renderList();
  };
  $("dBack").onclick = closeDialog;
  typeNow($("scPct")); // the keyboard comes up with the sheet, as for every text box (keyboard.js)
}
function actionFor(k) {
  const a = ACTION_ROWS[k]; if (!a) return "";
  return `<button class="actpill" data-act="${k}">${I(a.icon)}${esc(a.btn)}</button>`;
}
function runActionRow(k) {
  const a = ACTION_ROWS[k]; if (!a) return;
  // In the app Morphe's own row runs instead (app-post.js); this is only reached on an app build that can't.
  // The App view's stand-in has no Morphe behind it (MorpheApp.preview): it gets the web's copy of Morphe's
  // dialog, as the preview does (Import / Export only said "Update the visual editor patch").
  const realApp = INAPP && !(window.MorpheApp && MorpheApp.preview);
  if (a.run && (!realApp || a.own)) return a.run();
  if (realApp) { snack("Update the visual editor patch to use this"); return; }
  openDialog(`<div class="di">${I(a.icon)}</div><h2 id="dlgTitle">${esc(a.ask)}</h2><p>${esc(a.msg)}</p>
    <div class="acts"><button class="dbtn primary neg" id="dAct">${esc(a.ok)}</button><button class="dbtn tonal" id="dBack">Cancel</button></div>`);
  $("dAct").onclick = () => { closeDialog(); snack(a.done); };
  $("dBack").onclick = closeDialog;
}
// An info row Morphe opens a website from ("Tap here to open OpenRouter.ai"): the same link as a button
// An info row whose page Morphe opens in code ("Tap here to download PotHelper"): the page it opens
// (PotHelper's line was not a link). PotHelper: the releases page of MorpheApp/PotHelper, where Morphe's PoToken
// provider change (#2618) sends you to install it.
const LINK_PAGES = { morphe_external_potoken_provider_about: "github.com/MorpheApp/PotHelper/releases/latest" };
const TAP_LINK = /\s*Tap here to (open|download) (\S+?)\.?\s*$/;
function linkFor(k) {
  const t = String(PREF[k].summary || ""), m = /Tap here to open ([A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+)/.exec(t);
  if (m) return `<div class="ctl"><a class="opt linkbtn" href="https://${esc(m[1])}" target="_blank" rel="noopener noreferrer">${I("link")}Open ${esc(m[1])}</a></div>`;
  const d = LINK_PAGES[k] && TAP_LINK.exec(t); if (!d) return "";
  return `<div class="ctl"><a class="opt linkbtn" href="https://${esc(LINK_PAGES[k])}" target="_blank" rel="noopener noreferrer">${I("link")}${d[1] === "download" ? "Download" : "Open"} ${esc(d[2])}</a></div>`;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  ACTION_ROWS,
  LINK_PAGES,
  NOTE_CARD,
  SEL_ENTS,
  SERIES_KEYS,
  TAP_LINK,
  actionFor,
  choiceDialog,
  choicesDialog,
  colorPop,
  isColor,
  isNote,
  linkFor,
  orderDialog,
  pickDialog,
  pickSummary,
  pickable,
  pickerHTML,
  pickerWire,
  resetGuard,
  runActionRow,
  seriesSetting,
  textDialog,
};
expose({
  ACTION_ROWS: () => ACTION_ROWS,
  IE_KINDS: () => IE_KINDS,
  IE_LEFT_OUT: () => IE_LEFT_OUT,
  LANG_NAMES: () => LANG_NAMES,
  LINK_PAGES: () => LINK_PAGES,
  MF_FOUND: () => MF_FOUND,
  MF_LIST: () => MF_LIST,
  MF_SAMPLE: () => MF_SAMPLE,
  NOTE_CARD: () => NOTE_CARD,
  NOTE_KEY: () => NOTE_KEY,
  ORD_EDGE: () => ORD_EDGE,
  ORD_SPEED: () => ORD_SPEED,
  SEL_ENTS: () => SEL_ENTS,
  SERIES_KEYS: () => SERIES_KEYS,
  TAP_LINK: () => TAP_LINK,
  actionFor: () => actionFor,
  choiceDialog: () => choiceDialog,
  choicesDialog: () => choicesDialog,
  colorPop: () => colorPop,
  copyBox: () => copyBox,
  dragSort: () => dragSort,
  drawsPicture: () => drawsPicture,
  exportText: () => exportText,
  hex2: () => hex2,
  hsv2rgb: () => hsv2rgb,
  ieFull: () => ieFull,
  ieKeys: () => ieKeys,
  ieKind: () => ieKind,
  ieName: () => ieName,
  importExportDialog: () => importExportDialog,
  importText: () => importText,
  isColor: () => isColor,
  isNote: () => isNote,
  langName: () => langName,
  linkFor: () => linkFor,
  menuFilterDialog: () => menuFilterDialog,
  menuFilterRows: () => menuFilterRows,
  orderDialog: () => orderDialog,
  pickDialog: () => pickDialog,
  pickModel: () => pickModel,
  pickSummary: () => pickSummary,
  pickTextFile: () => pickTextFile,
  pickVal: () => pickVal,
  pickable: () => pickable,
  pickerHTML: () => pickerHTML,
  pickerWire: () => pickerWire,
  resetGuard: () => resetGuard,
  rgb2hsv: () => rgb2hsv,
  runActionRow: () => runActionRow,
  saveTextFile: () => saveTextFile,
  seriesBackupDialog: () => seriesBackupDialog,
  seriesCompletionDialog: () => seriesCompletionDialog,
  seriesSetting: () => seriesSetting,
  slideFrom: () => slideFrom,
  textDialog: () => textDialog,
});
