"use strict";
// The YouTube version model (which settings and defaults a version has), and settings' availability rules.
import "./player.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ext, expose } from "../env.js";
import { STOCK, PREF, mode, CAT, selected, setSelected, state, setPref, COMPUTED_DEFAULTS, defaults, V, parentsOk,
  unitOf } from "../core.js";
import { baseline } from "../scenes/sections.js";

// ------------------------------------------------------------------ YouTube version model
// The preview follows the YouTube build being patched. Versions are the targets Morphe lists in
// patches/.../youtube/shared/Constants.kt. Rules mirror version checks in Settings.java:
//   MINIPLAYER_TYPE default is MODERN_4 on 21.29+, where YouTube removed the other types,
//   VIDEO_ACTION_BAR_LAYOUT default is DEFAULT (channel inside the action bar) on 21.36+, CLASSIC before.
// The native editor will not need a picker: the patched app knows its own version.
const YT_VERSIONS = ["21.45.82", "21.44.528", "21.43.523", "21.30.216", "21.28.208", "21.23.492", "20.51.39", "20.26.46"];
const YT_EXPERIMENTAL = new Set(["21.45.82", "21.44.528", "21.43.523"]);
let ytVersion = YT_VERSIONS[0];
function setYtVersion(v) { return (ytVersion = v); } // set from another file
const vNum = v => v.split(".").slice(0, 2).map(Number);
const ytAtLeast = (maj, min) => { const [a, b] = vNum(ytVersion); return a > maj || (a === maj && b >= min); };
// Everything below is driven by the catalogue, so new version checks in Morphe show up here
// after regenerating it: "when" (preference only registered on some versions), "entryVariants"
// (list entries that differ by version), "versionDefault" (default that differs by version) and
// "availability" (Setting.Availability rules, which can also depend on the version).
const ytV = (maj, min) => ytAtLeast(maj, min);
const unknownAssume = name => !/spoof/i.test(name); // device checks pass; "is spoofing" checks do not
// Morphe's Utils.isTablet(): smallestScreenWidthDp >= 600. The preview answers it for the screen it is
// shown on (CSS px stand in for dp), so a phone-only or tablet-only setting locks the way it does in
// Morphe; inside the app the live Setting.isAvailable() answer is used instead.
const previewIsTablet = () => { const a = document.getElementById("app"); return !a || Math.min(a.clientWidth, a.clientHeight) >= 600; };
// U("sdkInt"): the Android API level (Glass menus needs Android 12): the phone's own in the app, else a current Android
const deviceSdk = () => (ext.device && +ext.device.sdk) || 36;
const deviceCheck = name => name === "isTablet" ? previewIsTablet() : name === "sdkInt" ? deviceSdk() : unknownAssume(name);
const needsTablet = k => /U\("isTablet"\)/.test(String(PREF[k]?.availability || "")) && !previewIsTablet();
// Settings that only do something on one kind of device are left out where they do nothing,
// so the list matches the phone or tablet the editor runs on, and they come back when the size changes.
// A rule Morphe states itself (availability on Utils.isTablet, such as Force landscape) is read from the
// catalogue (needsTablet). DEVICE_ONLY names the ones Morphe ties to a device size in its code or text
// without stating a rule; an unknown key is never hidden, so upstream changes can't remove a setting.
const DEVICE_ONLY = {
  // FullscreenPlaylistPanelPatch: "Playlist panel exits fullscreen on tablets"; phones already open it
  // over the fullscreen player (YouTube's own overlay). Also counts with Device layout set to Tablet.
  morphe_fullscreen_playlist_panel: "tablet",
  // RestoreOldVideoActionBarPatch: tablets always use YouTube's default action bar, whatever is picked
  morphe_video_action_bar_layout: "phone",
};
const tabletLayout = () => previewIsTablet() || String(state.morphe_change_form_factor) === "LARGE";
const offDevice = k => { const d = DEVICE_ONLY[k]; return d === "tablet" ? !tabletLayout() : d === "phone" ? previewIsTablet() : needsTablet(k); };
// D("key") in a rule: Morphe's Setting.isSetToDefault() (Change foreground colour needs a theme colour
// that is not the default one)
const isDefault = k => !(k in PREF) || JSON.stringify(state[k]) === JSON.stringify(defaults[k]);
const compiled = new Map();
function evalRule(expr, getter) {
  if (!expr) return true;
  let fn = compiled.get(expr);
  if (fn === undefined) { try { fn = new Function("S", "V", "U", "D", `return (${expr});`); } catch { fn = null; } compiled.set(expr, fn); }
  if (!fn) return true;
  try { return !!fn(getter, ytV, deviceCheck, isDefault); } catch { return true; }
}
// in this YouTube version and on this kind of device (offDevice): everything else leaves the lists
const inYtVersion = k => { const p = PREF[k]; return !p || evalRule(p.when, () => null); };
const inVersion = k => inYtVersion(k) && !offDevice(k);
// Why this device leaves a setting out: search still lists it, locked, with this line
const deviceWhy = k => DEVICE_ONLY[k] === "phone" ? "Only on phones" : "Only on tablets and large screens (600 dp or wider)";
// YouTube's own settings a Morphe setting needs ("Hide end screen suggested video" works only while YouTube's
// Autoplay next video is off, HideEndScreenSuggestedVideoPatch reads YouTube's autoplay check): Morphe can't see them,
// so its description says so ("This setting only works if autoplay is turned off. You can change it in YouTube: Settings
// → Playback (or Autoplay) → Autoplay next video"). core.js addEditorRules finds such sentences and adds a rule on the
// YouTube setting (ytApp id "yt:<its name>"); the preview assumes YouTube's default until "It's off" is pressed on the
// locked card, for this visit only (the editor can't read or change YouTube's own settings).
const YT_APP = {}; // id -> { title, where, def, want }
const ytApp = {};
const ytAppVal = id => (id in ytApp ? ytApp[id] : YT_APP[id] ? YT_APP[id].def : null);
function addYtApp(id, info) { YT_APP[id] = info; }
// a value a rule reads: a Morphe setting's, or one of YouTube's own (YT_APP)
const ruleVal = x => (x in PREF ? state[x] : x in YT_APP ? ytAppVal(x) : null);
const availOk = k => { const p = PREF[k]; return !p || !p.availability || evalRule(p.availability, ruleVal); };
// What a setting does right now: its value while it is available, otherwise nothing (a switch counts as
// off, anything else as its default). A preview drawn from V() alone let a hidden setting with an "on"
// default win over a visible one (Glass miniplayer, on by default but only for bar miniplayers, kept
// the corners round whatever "Disable rounded corners" said).
const VE = k => (mode === "orig" || parentsOk(k) ? V(k) : typeof defaults[k] === "boolean" ? false : defaults[k]);
// Lists Morphe builds at runtime (caption languages from YouTube's translation list, the user's own
// custom speeds). The preview uses a representative copy.
const LANGS = [["en", "English"], ["es", "Spanish"], ["fr", "French"], ["de", "German"], ["it", "Italian"], ["pt", "Portuguese"], ["ja", "Japanese"], ["ko", "Korean"], ["zh-Hans", "Chinese (Simplified)"], ["ru", "Russian"], ["ar", "Arabic"], ["hi", "Hindi"]];
const CAP_LINE = { en: "the pancake needs to rest for one minute", es: "el panqueque necesita reposar un minuto", fr: "la crêpe doit reposer une minute", de: "der Pfannkuchen muss eine Minute ruhen", it: "il pancake deve riposare un minuto", pt: "a panqueca precisa descansar um minuto", ja: "パンケーキは1分休ませます", ko: "팬케이크는 1분 동안 두세요", "zh-Hans": "煎饼需要静置一分钟", ru: "блину нужно отдохнуть минуту", ar: "تحتاج الفطيرة إلى الراحة لمدة دقيقة", hi: "पैनकेक को एक मिनट आराम चाहिए" };
const speedList = () => String(V("morphe_custom_playback_speeds") || "0.25 0.5 0.75 1.0 1.25 1.5 1.75 2.0").split(/[\s,]+/).filter(Boolean).map(Number).filter(n => n > 0);
// The refresh rate of the screen the preview runs on, measured from the browser's frames (a browser can't list a
// display's modes as Morphe does on the phone, BaseAppRefreshRatePatch.getAvailableRefreshRates): never a fixed list
// (the choices come from the device and Morphe's code; the round 9 guess of 60/90/120/144 is gone).
let displayHz = 0;
if (typeof requestAnimationFrame === "function") {
  const ts = []; const tick = t => { ts.push(t); if (ts.length < 40) requestAnimationFrame(tick); else { const d = ts.slice(1).map((x, i) => x - ts[i]).sort((a, b) => a - b), mid = d[d.length >> 1]; if (mid > 2) displayHz = Math.round(1000 / mid); } };
  requestAnimationFrame(tick);
}
// The video effects (VideoEffectsPatch.decodeCustomEffects): "@Name" lines, each followed by its shader code. The user's own
// list when the app gives it (the setting holds that text, or that text compressed, which is left for the defaults), else
// Morphe's defaults (catalogue videoEffects.presets, VideoEffectPresets.DEFAULT_CUSTOM_EFFECTS)
function vfxEffects() {
  const own = typeof V === "function" ? V("morphe_video_effects_custom") : null;
  const text = typeof own === "string" && own.startsWith("@") ? own : (CAT?.videoEffects?.presets || "");
  const out = []; let cur = null;
  for (const line of text.split("\n")) {
    if (line.startsWith("@")) out.push(cur = { name: line.slice(1).trim(), code: "" });
    else if (cur) cur.code += line + "\n";
  }
  return out.map(e => ({ ...e, code: e.code.trim() }));
}
const RUNTIME_ENTRIES = {
  morphe_preferred_caption_language: () => [{ label: "Off", value: "off" }, { label: "App language", value: "default" }, ...LANGS.map(([v, l]) => ({ label: l, value: v }))],
  morphe_secondary_caption_language: () => [{ label: "Off", value: "off" }, ...LANGS.map(([v, l]) => ({ label: l, value: v }))],
  morphe_playback_speed_default: () => [{ label: "Auto", value: "-2.0" }, ...speedList().map(n => ({ label: n + "x", value: String(n) }))],
  morphe_shorts_playback_speed_default: () => [{ label: "Auto", value: "-2.0" }, ...speedList().map(n => ({ label: n + "x", value: String(n) }))],
  // Morphe's AppRefreshRateListPreference: Default, then the display's own refresh rates; in the app the phone's list
  // replaces these (app-pre.js), in a browser the one rate it shows at
  morphe_app_refresh_rate: () => [{ label: "Default", value: "DEFAULT" }, ...(displayHz ? [{ label: displayHz + " FPS", value: String(displayHz) }] : [])],
  // Video effect: Off ("") and the names of the effects in Edit video effects (VideoEffectsPatch.getEffectEntries): the
  // setting is a free text that holds one of those names, so the catalogue has no list for it
  morphe_video_effect: () => [{ label: "Off", value: "" }, ...vfxEffects().map(e => ({ label: e.name, value: e.name }))],
  morphe_playback_audio_pitch_default: () => [{ label: "Auto", value: "-2.0" }, ...[0.5, 0.75, 0.9, 1.1, 1.25, 1.5].map(n => ({ label: n + "x", value: String(n) }))],
  // Morphe's own list of voices opens for it in the app (opensInMorphe, app-pre.js); the choices here are the setting's (YandexVoice)
  morphe_vot_yandex_voice: () => [{ label: "Off", value: "OFF" }, { label: "Yandex", value: "REGULAR" }, { label: "Yandex, live voice", value: "LIVE" }],
  morphe_discord_rpc_details_template: () => templatePicks("morphe_discord_rpc_details_template"),
  morphe_discord_rpc_state_template: () => templatePicks("morphe_discord_rpc_state_template"),
};
// Discord Rich Presence's First line and Second line are free text with placeholders Morphe fills in
// (DiscordPresence.renderTemplate: {video.name}, {channel.name} in YouTube; {song.name}, {artist.name}, {album.name} in
// YouTube Music). They are picked as choices, with Custom for any other text (Max, Dec 11, "Pickers plus Custom": the
// placeholder syntax is hard to type by hand). The choices follow the app the setting's default is written for.
// TEMPLATE_CUSTOM: the settings whose list ends with a Custom pill that opens the text (list-controls.js controlFor).
const TEMPLATE_CUSTOM = new Set(["morphe_discord_rpc_details_template", "morphe_discord_rpc_state_template"]);
function templatePicks(k) {
  const music = /\{(song|artist|album)\.name\}/.test(String(PREF[k] && PREF[k].default || ""));
  const [a, b, la, lb, lab] = music ? ["{song.name}", "{artist.name}", "Song title", "Artist", "Song · Artist"] : ["{video.name}", "{channel.name}", "Video title", "Channel name", "Title · Channel"];
  return [{ label: la, value: a }, { label: lb, value: b }, { label: lab, value: `${a} · ${b}` }];
}
// "Off or a choice" lists show as a switch; the choice appears under it once switched on. None any more: Secondary language
// (the only one, a bare switch with no Off / On words) is a drop-down like Known languages and Preferred language beside it
// (Dec 11, Max, UX review: approved).
const OFF_LIST = new Set([]);
const offListPick = {};
function entriesFor(k) {
  if (RUNTIME_ENTRIES[k]) return RUNTIME_ENTRIES[k]();
  const p = PREF[k];
  const v = (p.entryVariants || []).find(x => evalRule(x.when, () => null));
  const ents = v ? v.entries : (p.entries || []);
  // choices that are all "N seconds" read "Ns"; the unit moves to the title (unitOf)
  return (unitOf(k) ? ents.map(e => ({ ...e, label: e.label.replace(/\s*seconds?$/, "s") })) : ents).flatMap(e => deviceEntry(k, e)).map(e => /^Device default\b/.test(e.label) ? { ...e, label: e.label.replace(/^Device default/, "Default") } : e);
} // "Device default (160)" reads "Default (160)" (Volume steps: Morphe adds the device's own number of levels)
// Volume steps as Morphe's SwipeVolumeStepsPreference lists them: the device default names the phone's own
// number of volume levels, "Device default (160)", and a step count finer than two levels is left out
// (unless chosen). The app's own list already has the number; the preview adds it for the phone it shows
// (the phone has 160 levels; "it now only says Default, the 160 is missing").
const DEVICE_VOLUME_LEVELS = 160;
function deviceEntry(k, e) {
  if (k !== "morphe_swipe_volume_steps") return [e];
  if (e.value === "DEVICE_DEFAULT") return [/\(\d+\)/.test(e.label) ? e : { ...e, label: `${e.label} (${DEVICE_VOLUME_LEVELS})` }];
  const n = +(/^STEPS_(\d+)$/.exec(e.value) || [])[1];
  return n && Math.max(1, Math.floor(DEVICE_VOLUME_LEVELS / n)) < 2 && state[k] !== e.value ? [] : [e];
}
function versionDefault(k) { const d = PREF[k].versionDefault; return d ? (evalRule(d.when, () => null) ? d.then : d.else) : undefined; }
function applyVersion() {
  for (const k in PREF) {
    const p = PREF[k];
    const vals = entriesFor(k).map(e => e.value);
    // a default Morphe works out from what the app has (COMPUTED_DEFAULTS, core.js) is worked out from this version's choices:
    // Startup animation's is Morphe Glow 1 where the Rive styles are (21.30+), not Morphe Color from the oldest list
    const nd = versionDefault(k) ?? (COMPUTED_DEFAULTS[k] && p.default == null ? COMPUTED_DEFAULTS[k].find(v => vals.includes(v)) : undefined);
    const target = nd !== undefined ? nd : defaults[k];
    const fix = v => { let x = v === defaults[k] ? target : v; if (vals.length && !vals.includes(String(x))) x = vals.includes(String(target)) ? target : vals[0]; return x; };
    if (nd !== undefined || (p.entryVariants && vals.length)) {
      setPref(k, coerceVal(k, fix(state[k]))); baseline[k] = coerceVal(k, fix(baseline[k]));
      defaults[k] = coerceVal(k, vals.length && !vals.includes(String(target)) ? vals[0] : target);
      if (nd !== undefined) STOCK[k] = defaults[k];
    }
  }
  if (selected && !inVersion(selected)) setSelected(null);
}
function coerceVal(k, v) { const t = PREF[k].type; return (t === "integer" || t === "long" || t === "float") && v !== "" && v != null ? Number(v) : v; }
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { YT_VERSIONS, YT_EXPERIMENTAL, ytVersion, setYtVersion, previewIsTablet, deviceSdk, needsTablet, offDevice,
  evalRule, inYtVersion, inVersion, deviceWhy, YT_APP, addYtApp, ruleVal, availOk, VE, CAP_LINE, speedList, vfxEffects,
  RUNTIME_ENTRIES, TEMPLATE_CUSTOM, OFF_LIST, offListPick, entriesFor, DEVICE_VOLUME_LEVELS, applyVersion };
expose({ YT_VERSIONS: () => YT_VERSIONS, YT_EXPERIMENTAL: () => YT_EXPERIMENTAL, ytVersion: () => ytVersion,
  setYtVersion: () => setYtVersion, vNum: () => vNum, ytAtLeast: () => ytAtLeast, ytV: () => ytV,
  unknownAssume: () => unknownAssume, previewIsTablet: () => previewIsTablet, deviceSdk: () => deviceSdk,
  deviceCheck: () => deviceCheck, needsTablet: () => needsTablet, DEVICE_ONLY: () => DEVICE_ONLY,
  tabletLayout: () => tabletLayout, offDevice: () => offDevice, isDefault: () => isDefault, compiled: () => compiled,
  evalRule: () => evalRule, inYtVersion: () => inYtVersion, inVersion: () => inVersion, deviceWhy: () => deviceWhy,
  YT_APP: () => YT_APP, ytApp: () => ytApp, ytAppVal: () => ytAppVal, addYtApp: () => addYtApp, ruleVal: () => ruleVal,
  availOk: () => availOk, VE: () => VE, LANGS: () => LANGS, CAP_LINE: () => CAP_LINE, speedList: () => speedList,
  displayHz: () => displayHz, vfxEffects: () => vfxEffects, RUNTIME_ENTRIES: () => RUNTIME_ENTRIES,
  TEMPLATE_CUSTOM: () => TEMPLATE_CUSTOM, templatePicks: () => templatePicks, OFF_LIST: () => OFF_LIST,
  offListPick: () => offListPick, entriesFor: () => entriesFor, DEVICE_VOLUME_LEVELS: () => DEVICE_VOLUME_LEVELS,
  deviceEntry: () => deviceEntry, versionDefault: () => versionDefault, applyVersion: () => applyVersion,
  coerceVal: () => coerceVal },
  { ytVersion: v => (ytVersion = v), setYtVersion: v => (setYtVersion = v), evalRule: v => (evalRule = v),
  addYtApp: v => (addYtApp = v), displayHz: v => (displayHz = v), vfxEffects: v => (vfxEffects = v),
  templatePicks: v => (templatePicks = v), entriesFor: v => (entriesFor = v), deviceEntry: v => (deviceEntry = v),
  versionDefault: v => (versionDefault = v), applyVersion: v => (applyVersion = v), coerceVal: v => (coerceVal = v) });
