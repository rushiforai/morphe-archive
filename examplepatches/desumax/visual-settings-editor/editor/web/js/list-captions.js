"use strict";
// Customize captions (Morphe's CaptionAppearanceEditor): a screen Morphe draws by hand, redrawn in the editor's design
// ("'Customize captions' in 'captions' doesn't work, no animation, settings pill doesn't open in preview. It does open on
// my phone but a) design is not adapted to the redesign; b) not animated", Max, Dec 10). The row opens it as one of the
// editor's dialogs, grown from the card, on the web and in the app (app-post.js OWN_DIALOG), with Morphe's parts: Single /
// Bilingual profiles, a live caption preview, the Layout / Text / Background / Edge tabs, Primary / Secondary when each
// language is customized, and Reset. Its words and the settings it writes come from Morphe (catalogue captionEditor,
// extract_catalogue.py), and it writes them as Morphe's editor does: the same values, the same style encoding
// (CaptionAppearanceStyle "1,<9 fields>", "" when all inherit), saved when it closes ("Changes save automatically").
// Every change moves in place: the preview eases to the new size, place, width and colours, the tab's controls slide in,
// switches glide, the segment thumbs glide, and controls that appear or go open and close in height.
import "./list-changes.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose, ext } from "./env.js";
import { $ } from "./dom.js";
import { CAT, esc, setPref, state, store, tapFeel } from "./core.js";
import { ytAtLeast } from "./stories/version.js";
import { renderBar } from "./list.js";
import { resetGuard } from "./list-dialogs.js";
import { renderList } from "./list-render.js";
import { GLIDE_REDUCED, toggleGlide } from "./list-glide.js";
import { DLG_CLOSE_MS, closeDialog, dlgFit, openDialog, setDlgOnClose } from "./list-popups.js";
import { snack } from "./interactions.js";
import { ensureMod } from "./select.js";
import { liquidSoon } from "./layout.js";
import { knobPicture } from "./slider-glass.js";

// CaptionAppearanceStyle.Field, in its order, with each field's highest option
const CAPF = { FONT: 0, TEXT_COLOR: 1, TEXT_OPACITY: 2, LINE_COLOR: 3, LINE_OPACITY: 4, WINDOW_COLOR: 5, WINDOW_OPACITY: 6, SHADOW: 7, SHADOW_COLOR: 8 };
const CAPF_MAX = [3, 6, 10, 6, 10, 6, 10, 3, 6];
const CAP_EXPLICIT_DEFAULT = "1,-1,-1,-1,-1,-1,-1,-1,-1,-1";
// colour options 0-6 (CaptionAppearanceStyle.colorSample) and their names; -1 is Auto
const CAP_RGB = ["#ffffff", "#000000", "#ffff00", "#00ffff", "#00ff00", "#ff0000", "#0000ff"];
const CAP_COLOR_WORDS = ["white", "black", "yellow", "cyan", "green", "red", "blue"];
// font options (fontSample: Android's sans-serif, serif, monospace, sans-serif-condensed) and edge options in Morphe's order
const CAP_FONTS = [[-1, "default"], [0, "sans_serif"], [1, "serif"], [2, "monospace"], [3, "condensed"]];
const CAP_FONT_CSS = { "-1": "Roboto, Arial, sans-serif", 0: "Roboto, Arial, sans-serif", 1: "'Noto Serif', 'Droid Serif', Georgia, serif",
  2: "'Roboto Mono', 'Droid Sans Mono', ui-monospace, monospace", 3: "'Roboto Condensed', 'Arial Narrow', sans-serif" };
const CAP_EDGES = [[-1, "default"], [3, "none"], [2, "outline"], [0, "hard_shadow"], [1, "soft_shadow"]];
const CAP_TABS = ["layout", "text_group", "background", "edge"];
const CAP_EASE = "cubic-bezier(.2,0,0,1)";
const capMs = ms => GLIDE_REDUCED.matches ? 0 : ms; // (reduced motion: the parts change at once)

function capDecode(s) {
  const out = Array(9).fill(-1); s = String(s ?? ""); if (!s) return out;
  const p = s.split(","); if (p.length !== 10 || p[0] !== "1") return out;
  for (let i = 0; i < 9; i++) {
    if (!/^-?\d+$/.test(p[i + 1].trim())) return Array(9).fill(-1);
    const v = +p[i + 1]; if (v >= -1 && (v <= CAPF_MAX[i] || i === CAPF.FONT)) out[i] = v; // (a font above 3 is one the person imported)
  }
  return out;
}
const capEncode = a => a.every(v => v === -1) ? "" : "1," + a.join(",");

let CAPE = null; // the open editor: edits (key -> value), profile, tab, language, the manual values a switch puts back
const capCat = () => (CAT && CAT.captionEditor) || null;
const capStr = k => { const s = capCat()?.strings || {}; return s[k] ?? k; };
const capKey = f => capCat().settings[f].key;
const capDef = f => capCat().settings[f].default;
const capRaw = f => { const k = capKey(f); return k in CAPE.ed ? CAPE.ed[k] : state[k] != null ? state[k] : capDef(f); };
const capNum = f => { const v = Number(capRaw(f)); return Number.isFinite(v) ? Math.round(v) : Number(capDef(f)); };
const capBool = f => { const v = capRaw(f); return v === true || v === "true"; };
const capPut = (f, v) => { CAPE.ed[capKey(f)] = v; };
const capSize = () => CAPE.dual ? "BILINGUAL_CAPTION_SCALE" : "CAPTION_SCALE";
const capWidth = () => CAPE.dual ? "BILINGUAL_CAPTION_WIDTH" : "CAPTION_WIDTH";
const capMode = () => CAPE.dual ? "BILINGUAL_CAPTION_WIDTH_MODE" : "CAPTION_WIDTH_MODE";
const capPos = () => CAPE.dual ? "BILINGUAL_CAPTION_POSITION" : "CAPTION_POSITION";
// How much of the editor works here, as Morphe's decides it (CaptionAppearanceEditor full, styling): what the app says (app-pre.js),
// on the web the chosen YouTube version. Not full: only the size; no styling: no tabs, no languages apart, no publisher styles.
const capFull = () => ext.captions ? ext.captions.full !== false : ytAtLeast(21, 15);
const capStyling = () => capFull() && ext.captions?.styling !== false;
const CAP_BOTH = { android: "USE_ANDROID_CAPTION_STYLE", publisher: "OVERRIDE_PUBLISHER_CAPTION_STYLES" }; // one for both profiles, not part of Reset
const capHas = f => capStyling() && f in capCat().settings; // (an older Morphe has no such setting: app-pre.js)
const capAndroid = () => capHas(CAP_BOTH.android) && capBool(CAP_BOTH.android);
const capStyleF = () => CAPE.dual ? "BILINGUAL_CAPTION_STYLE" : "CAPTION_STYLE";
const capIndep = () => CAPE.dual && capStyling() && !capAndroid() && capBool("BILINGUAL_CAPTION_INDEPENDENT");
// Settings.automaticCaptionWidth: chosen, or never chosen and the width still Morphe's own
const capAutoWidth = () => { const m = capNum(capMode()); return m === 1 || (m !== 0 && capNum(capWidth()) === Number(capDef(capWidth()))); };
const capPrimary = () => capDecode(capRaw(capStyleF()));
const capSecStored = () => String(capRaw("BILINGUAL_SECONDARY_CAPTION_STYLE") ?? "");
const capEditStyle = () => { const v = capIndep() && CAPE.sec ? capSecStored() : ""; return v ? capDecode(v) : capPrimary(); };
const capShared = i => i === CAPF.WINDOW_COLOR || i === CAPF.WINDOW_OPACITY; // the window is one for both languages
function capApply(i, v) {
  if (capShared(i) || !(capIndep() && CAPE.sec)) {
    const a = capShared(i) ? capPrimary() : capEditStyle(); a[i] = v; const e = capEncode(a);
    if (e !== String(capRaw(capStyleF()))) capPut(capStyleF(), e);
  } else { const a = capEditStyle(); a[i] = v; capPut("BILINGUAL_SECONDARY_CAPTION_STYLE", capEncode(a) || CAP_EXPLICIT_DEFAULT); }
}
const capPct = v => `${Math.round(v)}%`;

// ---------- parts
const capSeg = (id, opts, cur) => `<div class="seg3 capseg" role="radiogroup" data-seg="cap-${id}" data-capseg="${id}"><i class="seg3-th"></i>${opts.map(([v, t]) => `<button role="radio" data-capv="${esc(String(v))}" aria-checked="${String(v) === String(cur)}">${esc(t)}</button>`).join("")}</div>`;
const capToggle = (id, on, field = "") => `<div class="caprow captg"><span class="capl" id="capt-${id}${field}">${esc(capStr(id))}</span><button class="lt7" role="switch" data-captg="${id}"${field !== "" ? ` data-capfield="${field}"` : ""} aria-checked="${on}" data-at="${on ? "r" : "l"}" data-tone="${on ? "pos" : "neg"}" aria-labelledby="capt-${id}${field}"><i></i><span>Off</span><span>On</span></button></div>`;
const capSlider = (id, label, v, min, max, step, fmt, on, note) => `<div class="capsl${on ? "" : " off"}" data-capsl="${id}" data-fmt="${esc(fmt)}"><div class="caprow"><span class="capl">${esc(label)}</span><span class="capv">${esc(note ?? capFmt(fmt, v))}</span></div>
  <div class="ctl"><input type="range" min="${min}" max="${max}" step="${step}" value="${v}" data-caprange="${id}" aria-label="${esc(label)}" style="--pf:${max > min ? ((v - min) / (max - min)).toFixed(3) : 0}"${on ? "" : " disabled"}></div></div>`;
const capFmt = (fmt, v) => fmt === "pct" ? capPct(v) : fmt === "op" ? capPct(v * 10) : fmt === "gap" ? (v < 0 ? capStr("default") : String(v)) : String(v);
const capHead = t => `<h3 class="caph">${esc(t)}</h3>`;
const capNote = t => `<p class="capnote">${esc(t)}</p>`;
function capColors(i, label, heading = true) {
  const cur = (capShared(i) ? capPrimary() : capEditStyle())[i];
  return `${heading ? capHead(label) : ""}<div class="capsws" role="radiogroup" aria-label="${esc(label)}"><button class="capsw auto" role="radio" data-capf="${i}" data-capo="-1" aria-checked="${cur === -1}">${esc(capStr("color_auto"))}</button>${CAP_RGB.map((c, o) => `<button class="capsw" role="radio" data-capf="${i}" data-capo="${o}" aria-checked="${cur === o}" aria-label="${esc(capStr(CAP_COLOR_WORDS[o]))}" style="--c:${c}"><i></i></button>`).join("")}</div>`;
}
function capTiles(i, label, opts) {
  const cur = capEditStyle()[i], picked = opts.some(([o]) => o === cur) ? cur : null; // (an imported font is none of these: Default can be picked)
  const sample = o => i === CAPF.FONT ? `<b style="font-family:${CAP_FONT_CSS[o]}${o === 3 ? ";font-stretch:condensed" : ""}">Aa</b>` : `<b class="capedge" style="${capEdgeCss(o, "#000")};color:#fff">Aa</b>`;
  return `${capHead(label)}<div class="captiles${i === CAPF.SHADOW ? " edges" : ""}" role="radiogroup" aria-label="${esc(label)}">${opts.map(([o, w]) => `<button class="captile" role="radio" data-capf="${i}" data-capo="${o}" aria-checked="${picked === o}" ${o === -1 && i === CAPF.SHADOW ? `title="${esc(capStr("edge_default_detail"))}"` : ""}>${sample(o)}<span>${esc(capStr(w))}</span></button>`).join("")}</div>`;
}
function capOpacity(i, key) {
  const op = (capShared(i) ? capPrimary() : capEditStyle())[i];
  return capToggle("default_opacity", op < 0, i)
    + capSlider("op" + i, capStr(key), op < 0 ? 10 : op, 0, 10, 1, "op", op >= 0, op < 0 ? capStr("default") : null);
}
// the controls of the open tab, as Morphe's render() lists them
function capControls() {
  if (capAndroid()) return capNote(capStr("android_summary")) + (INAPP && MorpheApp.captionSettings ? `<button class="dbtn tonal capact" data-capact="android">${esc(capStr("android_settings"))}</button>` : "");
  const tab = CAPE.tab, ind = capIndep(), sec = ind && CAPE.sec; let h = "";
  if (CAPE.dual && tab === 0 && capStyling()) h += capToggle("independent", ind);
  if (sec && tab !== 0 && !capSecStored()) h += capNote(capStr("matches_primary_style"));
  if (sec && tab === 0) h += `<button class="dbtn tonal capact" data-capact="match">${esc(capStr("match_primary"))}</button>`;
  if (tab === 1) {
    h += capTiles(CAPF.FONT, capStr("font"), CAP_FONTS) + capColors(CAPF.TEXT_COLOR, capStr("text_color")) + capOpacity(CAPF.TEXT_OPACITY, "text_opacity");
  } else if (tab === 2) {
    h += capHead(capStr("line_group")) + capColors(CAPF.LINE_COLOR, capStr("line_color"), false) + capOpacity(CAPF.LINE_OPACITY, "opacity")
      + `<hr class="capdiv">` + capHead(capStr(CAPE.dual ? "shared_window" : "window_group")) + capColors(CAPF.WINDOW_COLOR, capStr("window_color"), false) + capOpacity(CAPF.WINDOW_OPACITY, "opacity");
  } else if (tab === 3) {
    const e = capEditStyle()[CAPF.SHADOW];
    h += capTiles(CAPF.SHADOW, capStr("shadow"), CAP_EDGES);
    if (e >= 0 && e !== 3) h += capColors(CAPF.SHADOW_COLOR, capStr("shadow_color"));
  } else {
    const scaling = sec ? "BILINGUAL_SECONDARY_CAPTION_SCALE" : capSize(), matches = capNum(scaling) === -1, scale = matches ? capNum(capSize()) : capNum(scaling);
    const titles = capCat().titles || {};
    h += capSlider("size", titles.size || "Size", scale, 30, 150, 5, "pct", true, matches ? capStr("matches_primary").replace("%s", capPct(scale)) : null);
    if (!capFull()) return h;
    if (ind) h += `<hr class="capdiv">` + capHead(capStr("shared_layout"));
    const aw = capAutoWidth(), pos = capNum(capPos());
    h += capToggle("automatic_width", aw) + capSlider("width", titles.width || "Width", capNum(capWidth()), 50, 100, 1, "pct", !aw, aw ? capStr("automatic_width") : null);
    h += capToggle("automatic_position", pos < 0) + capSlider("pos", titles.position || "Position", Math.max(0, pos), 0, 100, 1, "pct", pos >= 0, pos < 0 ? capStr("automatic_position") : null);
    h += `<div class="capends"><span>${esc(capStr("bottom"))}</span><span>${esc(capStr("top"))}</span></div>`;
    if (ind) {
      h += capSlider("gap", capStr("gap"), capNum("BILINGUAL_CAPTION_GAP"), -1, 32, 1, "gap", true, null);
      h += `<div class="capsegrow">${capSeg("order", [[0, capStr("primary_above")], [1, capStr("primary_below")]], capBool("BILINGUAL_PRIMARY_BELOW") ? 1 : 0)}</div>`;
    }
    if (capHas(CAP_BOTH.publisher)) h += `<hr class="capdiv">` + capToggle("override_publisher_styles", capBool(CAP_BOTH.publisher)) + capNote(capStr("override_publisher_styles_summary"));
  }
  return h;
}

// ---------- the preview: Morphe's sample sentences on its gradient, drawn with the values being edited
const capRgba = (hex, a) => { const n = parseInt(hex.slice(1), 16); return `rgba(${n >> 16},${(n >> 8) & 255},${n & 255},${a})`; };
function capEdgeCss(o, col) {
  if (o === 2) return `text-shadow:-.06em -.06em 0 ${col},.06em -.06em 0 ${col},-.06em .06em 0 ${col},.06em .06em 0 ${col},0 .07em 0 ${col},0 -.07em 0 ${col}`;
  if (o === 0) return `text-shadow:.08em .08em 0 ${col}`;
  if (o === 1) return `text-shadow:0 0 .18em ${col},.05em .05em .2em ${col}`;
  return "text-shadow:none";
}
function capLineCss(a, mult) {
  const op = (s, d) => s < 0 ? d : s / 10;
  const text = capRgba(a[1] < 0 ? "#ffffff" : CAP_RGB[a[1]], op(a[2], 1)), line = capRgba(a[3] < 0 ? "#000000" : CAP_RGB[a[3]], op(a[4], .75));
  const edge = a[8] < 0 ? "#000000" : CAP_RGB[a[8]];
  return `color:${text};background-color:${line};font-family:${CAP_FONT_CSS[a[0]] || CAP_FONT_CSS[-1]};font-stretch:${a[0] === 3 ? "condensed" : "normal"};${capEdgeCss(a[7], edge)};--mult:${mult}`;
}
function capPreview() {
  const v = $("capView"); if (!v) return;
  // (with Android's style, or without styles in this YouTube, the captions keep their own look)
  const own = capAndroid(), first = own || !capStyling() ? capDecode("") : capPrimary(), ind = capIndep(), size = own ? 100 : capNum(capSize());
  let second = first, mult = 1;
  if (ind) { // BilingualCaptionAppearance.secondaryStyle: its own style, the primary's window, its own size against the primary's
    const st = capSecStored(); second = st ? capDecode(st) : first.slice(); second[CAPF.WINDOW_COLOR] = first[CAPF.WINDOW_COLOR]; second[CAPF.WINDOW_OPACITY] = first[CAPF.WINDOW_OPACITY];
    const ss = capNum("BILINGUAL_SECONDARY_CAPTION_SCALE"), cl = x => Math.max(30, Math.min(150, x)); if (ss !== -1) mult = cl(ss) / cl(size);
  }
  const pos = own ? -1 : capNum(capPos()), win = capRgba(first[5] < 0 ? "#000000" : CAP_RGB[first[5]], first[6] < 0 ? 0 : first[6] / 10);
  v.style.setProperty("--sz", size / 100); v.style.setProperty("--cw", (own || capAutoWidth() ? 92 : capNum(capWidth())) + "%");
  v.style.setProperty("--py", pos < 0 ? 0 : pos / 100); v.style.setProperty("--pb", pos < 0 ? "7%" : `calc(4% + ${pos / 100} * 92%)`);
  const gap = ind ? capNum("BILINGUAL_CAPTION_GAP") : -1;
  v.style.setProperty("--gap", (gap < 0 ? 2 : gap * .6) + "px"); v.style.setProperty("--win", win);
  v.classList.toggle("dual", CAPE.dual); v.classList.toggle("below", ind && capBool("BILINGUAL_PRIMARY_BELOW")); v.classList.toggle("lay", CAPE.tab === 0 && !own);
  $("capL1").style.cssText = capLineCss(first, 1); $("capL2").style.cssText = capLineCss(second, mult);
}

// ---------- the dialog
function capPlaceThumb(seg, glide) {
  const th = seg.querySelector(".seg3-th"), on = seg.querySelector('button[aria-checked="true"]'); if (!th || !on) return;
  if (!glide) th.style.transition = "none";
  th.style.left = on.offsetLeft + "px"; th.style.width = on.offsetWidth + "px"; seg.classList.add("th");
  if (!glide) { void th.offsetWidth; th.style.transition = ""; }
}
function capSegPick(seg, v) { seg.querySelectorAll("button").forEach(b => b.setAttribute("aria-checked", String(b.dataset.capv === String(v)))); capPlaceThumb(seg, true); tapFeel("tick"); }
function capHeader() {
  const lang = $("capLang"), ind = capIndep(), had = !!lang.firstChild, h0 = lang.offsetHeight;
  if (ind === had) return;
  if (ind) { lang.innerHTML = capSeg("lang", [[0, capStr("primary")], [1, capStr("secondary")]], CAPE.sec ? 1 : 0); capPlaceThumb(lang.firstChild, false); }
  else lang.innerHTML = "";
  dlgFit();
  lang.animate([{ height: h0 + "px", opacity: had ? 1 : 0, overflow: "hidden" }, { height: lang.offsetHeight + "px", opacity: 1, overflow: "hidden" }], { duration: capMs(240), easing: CAP_EASE });
}
// The parts that come and go with the Android switch: [the part, shown]. Returns what plays the change once the dialog has its new place.
function capParts(first) {
  const and = capAndroid(), box = $("dlgBox"), plays = [], ms = { duration: capMs(240), easing: CAP_EASE };
  $("capAnd").innerHTML = capHas(CAP_BOTH.android) ? `<div style="margin-bottom:8px">${capToggle("use_android_style", and)}</div>` : "";
  for (const [q, on] of [[".capprof", capFull() && !and], [".captabs", capStyling() && !and], ["#capReset", !and]]) {
    const el = box.querySelector(q), was = el.dataset.off !== "1"; if (was === on) continue;
    el.getAnimations().forEach(a => a.cancel());
    const h0 = el.offsetHeight, set = v => { el.style.display = v ? "" : "none"; };
    el.dataset.off = on ? "" : "1"; set(on);
    if (on) el.querySelectorAll(".capseg").forEach(s => capPlaceThumb(s, false));
    if (first || q === "#capReset") continue;
    const cut = { overflow: "hidden", flexShrink: 0 }, shut = { height: 0, marginBottom: 0, opacity: 0, ...cut }, open = { height: (on ? el.offsetHeight : h0) + "px", opacity: 1, ...cut }; // (a full dialog squeezes a row that is cut)
    plays.push(() => { set(true); el.animate(on ? [shut, open] : [open, shut], ms).onfinish = () => set(el.dataset.off !== "1"); });
  }
  return () => plays.forEach(f => f());
}
// how: slide (-1 / 1, a tab change), grow (controls appear or go), glide: [toggle id, the side it was on], first: the dialog opens
function capRender(how = {}) {
  const box = $("capCtl"); if (!box) return;
  const h0 = box.offsetHeight, dlg = $("dlgBox"), d0 = dlg.offsetHeight;
  box.innerHTML = capControls();
  const play = capParts(how.first);
  box.querySelectorAll(".capseg").forEach(s => capPlaceThumb(s, false));
  capHeader(); capPreview(); capResetChk(); capPin(); play();
  if (how.slide) box.animate([{ opacity: 0, transform: `translateX(${how.slide * 28}px)` }, { opacity: 1, transform: "none" }], { duration: capMs(260), easing: CAP_EASE });
  else { const h1 = box.offsetHeight; if (h1 !== h0) {
    const at = dlg._unfold = Math.max(d0, dlg.offsetHeight); // (one glass for the whole way, layout.js)
    box.animate([{ height: h0 + "px", overflow: "hidden" }, { height: h1 + "px", overflow: "hidden" }], { duration: capMs(240), easing: CAP_EASE }).finished.catch(() => {}).then(() => { if (dlg._unfold === at) { dlg._unfold = 0; liquidSoon(); } });
  } }
  if (how.glide) {
    const b = $("dlgBox").querySelector(`[data-captg="${how.glide[0]}"]${how.glide[2] != null ? `[data-capfield="${how.glide[2]}"]` : ""}`);
    if (b) toggleGlide(b, how.glide[1], b.dataset.at, s => { b.dataset.at = s; b.dataset.tone = s === "l" ? "neg" : "pos"; b.setAttribute("aria-checked", String(s === "r")); });
  }
}
// The dialog keeps its top where it opened while its parts come and go (Single / Bilingual: centred, it moved up and down
// by half of each change, the toggle under the finger with it), and grows downwards; only a dialog that would run off
// the bottom moves up, as far as it needs, in the same motion.
const CAP_PAD = 24;
function capPin() {
  const box = $("dlgBox"), sc = $("dlg"); if (!box || !sc) return;
  if (box._capTop == null) { box._capTop = box.offsetTop; box.style.alignSelf = "start"; box.style.marginTop = (box._capTop - CAP_PAD) + "px"; void box.offsetWidth; box.style.transition = (getComputedStyle(box).transition || "") + `, margin-top 240ms ${CAP_EASE}`; }
  const top = Math.max(CAP_PAD / 2, Math.min(box._capTop, sc.clientHeight - CAP_PAD / 2 - box.offsetHeight));
  box.style.marginTop = (top - CAP_PAD) + "px";
}
function capUnpin() { const box = $("dlgBox"); if (!box) return; box._capTop = null; ["alignSelf", "marginTop", "transition"].forEach(q => { box.style[q] = ""; }); }
// Reset (Morphe's toolbar button): the profile, or with each language customized, the primary style, the secondary style or the
// whole bilingual profile, each asked first with Morphe's words. Greyed out while nothing differs from Morphe's defaults.
let capResetChk = () => {};
// (of the profile on screen, the one Reset acts on)
const capResets = () => capStyling() ? Object.keys(capCat().settings).filter(f => f.startsWith("BILINGUAL_") === !!CAPE.dual && !Object.values(CAP_BOTH).includes(f)) : capFull() ? [capSize(), capWidth(), capMode(), capPos()] : [capSize()];
const capAllDefault = () => capResets().every(f => String(capRaw(f)) === String(capDef(f)));
function capReset(scope) {
  const size = capSize();
  // the manual values a switch puts back go with what is reset
  const forget = (o, ...ks) => ks.forEach(k => { delete o[k]; }), ops = [CAPF.TEXT_OPACITY, CAPF.LINE_OPACITY];
  if (scope !== "secondary") forget(CAPE.opMem, ...ops.map(i => capStyleF() + i));
  if (scope === "secondary" || scope === "profile" && CAPE.dual) forget(CAPE.opMem, ...ops.map(i => "sec" + i));
  if (scope === "profile") { forget(CAPE.opMem, capStyleF() + CAPF.WINDOW_OPACITY); forget(CAPE.posMem, capPos()); }
  if (scope === "primary") { // resetPrimaryStyle
    const p = capPrimary(); let sec = capSecStored(), ss = capNum("BILINGUAL_SECONDARY_CAPTION_SCALE");
    if (!sec) { const a = p.slice(); a[5] = -1; a[6] = -1; sec = capEncode(a); }
    if (ss === -1 && capNum(size) !== Number(capDef(size))) ss = capNum(size);
    const d = Array(9).fill(-1); d[5] = p[5]; d[6] = p[6];
    capPut("BILINGUAL_SECONDARY_CAPTION_STYLE", sec); capPut("BILINGUAL_SECONDARY_CAPTION_SCALE", ss); capPut(size, Number(capDef(size))); capPut(capStyleF(), capEncode(d));
  } else if (scope === "secondary") {
    capPut("BILINGUAL_SECONDARY_CAPTION_STYLE", CAP_EXPLICIT_DEFAULT); capPut("BILINGUAL_SECONDARY_CAPTION_SCALE", Number(capDef(size)));
  } else {
    for (const f of capResets()) capPut(f, capDef(f));
    CAPE.sec = false;
  }
  capRender({ grow: true });
}
const capAskShut = () => { const ask = $("capAsk"); ask.hidden = true; ask.innerHTML = ""; dlgFit(); };
function capAsk() {
  const ask = $("capAsk"), open = scope => {
    const label = capStr(scope === "primary" ? "reset_primary" : scope === "secondary" ? "reset_secondary" : CAPE.dual ? "reset_bilingual" : "reset_single");
    const detail = capStr(scope === "primary" ? "reset_primary_detail" : scope === "secondary" ? "reset_secondary_detail" : "reset_profile_detail");
    ask.innerHTML = `<h3 class="caph">${esc(label)}</h3><p>${esc(detail)}</p><div class="capaskb"><button class="dbtn primary neg" data-capreset="${scope}">Reset</button><button class="dbtn tonal" data-capreset="">Cancel</button></div>`;
  };
  if (capIndep()) ask.innerHTML = `<h3 class="caph">Reset</h3><div class="capaskl">${["primary", "secondary", "profile"].map(s => `<button class="dbtn tonal" data-capscope="${s}">${esc(capStr(s === "primary" ? "reset_primary" : s === "secondary" ? "reset_secondary" : "reset_bilingual"))}</button>`).join("")}</div><div class="capaskb"><button class="dbtn tonal" data-capreset="">Cancel</button></div>`;
  else open("profile");
  ask._open = open;
  ask.hidden = false; ask.animate([{ opacity: 0, transform: "translateY(10px)" }, { opacity: 1, transform: "none" }], { duration: capMs(220), easing: CAP_EASE });
  dlgFit(); capPin(); $("dlgBox").scrollTop = 1e5; // (on a small phone the question came up below the edge)
}
// What was changed is saved; the dialog can stay open (Morphe saves when its editor loses the screen too)
function capSave() {
  const ed = CAPE.ed; CAPE.ed = {};
  const defs = Object.fromEntries(Object.values(capCat().settings).map(s => [s.key, s.default]));
  const puts = Object.keys(ed).filter(k => String(state[k] ?? defs[k] ?? "") !== String(ed[k]));
  if (!puts.length) return;
  ensureMod();
  for (const k of puts) setPref(k, ed[k]);
  store.save(); renderBar(); renderList();
}
const capAway = () => { if (CAPE) capSave(); }; // (Android may end the app while it is away)
window.addEventListener("blur", capAway);
document.addEventListener("visibilitychange", () => { if (document.hidden) capAway(); });
function captionDialog() {
  if (!capCat()) { snack("Update the visual editor to use this"); return; }
  CAPE = { ed: {}, dual: false, tab: 0, sec: false, posMem: {}, opMem: {} };
  const pv = capCat().preview || [];
  knobPicture();
  openDialog(`<h2 id="dlgTitle">${esc(capStr("editor_title"))}</h2><p class="capsub">${esc(capStr("auto_save"))}</p>
    <div id="capAnd"></div><div class="capsegrow capprof">${capSeg("profile", [[0, capStr("profile_single")], [1, capStr("profile_bilingual")]], 0)}</div>
    <div class="capview" id="capView" aria-hidden="true"><div class="capgrp"><div class="capwin"><span class="capln" id="capL1">${esc(pv[0] || "")}</span><span class="capln two" id="capL2">${esc(pv[1] || "")}</span></div></div></div>
    <div class="capsegrow captabs">${capSeg("tab", CAP_TABS.map((t, i) => [i, capStr(t)]), 0)}</div><div class="caplang" id="capLang"></div>
    <div class="capscroll"><div class="capctl" id="capCtl"></div></div>
    <div class="capask" id="capAsk" hidden></div>
    <div class="acts capacts"><button class="dbtn primary" id="capOk">OK</button><button class="dbtn text neg" id="capReset">Reset</button></div>`);
  const box = $("dlgBox");
  box.classList.add("capdlg");
  box.querySelectorAll(".capseg").forEach(s => capPlaceThumb(s, false));
  capResetChk = resetGuard($("capReset"), capAllDefault);
  capRender({ first: true }); dlgFit();
  setDlgOnClose(() => { box.classList.remove("capdlg"); setTimeout(() => { if (!box.classList.contains("capdlg")) capUnpin(); }, DLG_CLOSE_MS + 40); if (CAPE) { capSave(); CAPE = null; } });
  $("capOk").onclick = closeDialog;
  $("capReset").onclick = () => { if (!$("capReset").disabled) { tapFeel("tick"); capAsk(); } };
  box.onclick = e => {
    if (!CAPE) return;
    const sb = e.target.closest(".capseg button[data-capv]");
    if (sb) {
      const seg = sb.closest(".capseg"), id = seg.dataset.capseg, v = +sb.dataset.capv; if (sb.getAttribute("aria-checked") === "true") return;
      capSegPick(seg, v);
      // (a Reset question still up was about the other profile, and its Reset then reset this one)
      if (id === "profile") { CAPE.dual = v === 1; CAPE.sec = false; capAskShut(); capRender({ grow: true }); }
      else if (id === "tab") { const was = CAPE.tab; CAPE.tab = v; capRender({ slide: v > was ? 1 : -1 }); }
      else if (id === "lang") { CAPE.sec = v === 1; capRender({ grow: true }); }
      else if (id === "order") { capPut("BILINGUAL_PRIMARY_BELOW", v === 1); capPreview(); capResetChk(); }
      return;
    }
    const tg = e.target.closest("[data-captg]");
    if (tg) {
      const id = tg.dataset.captg, on = tg.getAttribute("aria-checked") !== "true", was = tg.dataset.at; tapFeel("toggle");
      if (id === "use_android_style") { capPut(CAP_BOTH.android, on); capAskShut(); }
      else if (id === "override_publisher_styles") capPut(CAP_BOTH.publisher, on);
      else if (id === "independent") { capPut("BILINGUAL_CAPTION_INDEPENDENT", on); if (!on) CAPE.sec = false; capAskShut(); }
      else if (id === "automatic_width") capPut(capMode(), on ? 1 : 0);
      else if (id === "automatic_position") { const f = capPos(), cur = capNum(f); if (on) CAPE.posMem[f] = cur; capPut(f, on ? -1 : CAPE.posMem[f] ?? 100); }
      else if (id === "default_opacity") {
        const i = +tg.dataset.capfield, mem = (capShared(i) || !(capIndep() && CAPE.sec) ? capStyleF() : "sec") + i, cur = (capShared(i) ? capPrimary() : capEditStyle())[i];
        if (on) CAPE.opMem[mem] = cur; capApply(i, on ? -1 : CAPE.opMem[mem] ?? 10);
      }
      capRender({ glide: [id, was, tg.dataset.capfield] });
      return;
    }
    const ch = e.target.closest("[data-capf]");
    if (ch) {
      const i = +ch.dataset.capf, o = +ch.dataset.capo; if (ch.getAttribute("aria-checked") === "true") return;
      capApply(i, o); tapFeel("tick");
      if (i === CAPF.SHADOW) { capRender({ grow: true }); return; }
      ch.parentElement.querySelectorAll("[data-capf]").forEach(b => b.setAttribute("aria-checked", String(b === ch)));
      capPreview(); capResetChk(); return;
    }
    if (e.target.closest('[data-capact="android"]')) { MorpheApp.captionSettings(); return; }
    if (e.target.closest('[data-capact="match"]')) { capPut("BILINGUAL_SECONDARY_CAPTION_STYLE", ""); capPut("BILINGUAL_SECONDARY_CAPTION_SCALE", -1); tapFeel("tick"); capRender({ grow: true }); return; }
    const sc = e.target.closest("[data-capscope]"); if (sc) { $("capAsk")._open(sc.dataset.capscope); return; }
    const rs = e.target.closest("[data-capreset]");
    if (rs) { capAskShut(); if (rs.dataset.capreset) { tapFeel("tick"); capReset(rs.dataset.capreset); } }
  };
  box.oninput = e => {
    const r = e.target.closest("[data-caprange]"); if (!r || !CAPE) return;
    const id = r.dataset.caprange, v = +r.value, sl = r.closest(".capsl");
    r.style.setProperty("--pf", ((v - r.min) / (r.max - r.min)).toFixed(3)); sl.querySelector(".capv").textContent = capFmt(sl.dataset.fmt, v);
    if (id === "size") capPut(capIndep() && CAPE.sec ? "BILINGUAL_SECONDARY_CAPTION_SCALE" : capSize(), v);
    else if (id === "width") capPut(capWidth(), v);
    else if (id === "pos") capPut(capPos(), v);
    else if (id === "gap") capPut("BILINGUAL_CAPTION_GAP", v);
    else if (id.startsWith("op")) capApply(+id.slice(2), v);
    capPreview(); capResetChk();
  };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { CAP_FONT_CSS, capPlaceThumb, capSeg, capSegPick, captionDialog };
expose({
  CAPE: () => CAPE,
  CAPF: () => CAPF,
  CAPF_MAX: () => CAPF_MAX,
  CAP_BOTH: () => CAP_BOTH,
  CAP_COLOR_WORDS: () => CAP_COLOR_WORDS,
  CAP_EASE: () => CAP_EASE,
  CAP_EDGES: () => CAP_EDGES,
  CAP_EXPLICIT_DEFAULT: () => CAP_EXPLICIT_DEFAULT,
  CAP_FONTS: () => CAP_FONTS,
  CAP_FONT_CSS: () => CAP_FONT_CSS,
  CAP_PAD: () => CAP_PAD,
  CAP_RGB: () => CAP_RGB,
  CAP_TABS: () => CAP_TABS,
  capAllDefault: () => capAllDefault,
  capAndroid: () => capAndroid,
  capApply: () => capApply,
  capAsk: () => capAsk,
  capAskShut: () => capAskShut,
  capAutoWidth: () => capAutoWidth,
  capAway: () => capAway,
  capBool: () => capBool,
  capCat: () => capCat,
  capColors: () => capColors,
  capControls: () => capControls,
  capDecode: () => capDecode,
  capDef: () => capDef,
  capEdgeCss: () => capEdgeCss,
  capEditStyle: () => capEditStyle,
  capEncode: () => capEncode,
  capFmt: () => capFmt,
  capFull: () => capFull,
  capHas: () => capHas,
  capHead: () => capHead,
  capHeader: () => capHeader,
  capIndep: () => capIndep,
  capKey: () => capKey,
  capLineCss: () => capLineCss,
  capMode: () => capMode,
  capMs: () => capMs,
  capNote: () => capNote,
  capNum: () => capNum,
  capOpacity: () => capOpacity,
  capParts: () => capParts,
  capPct: () => capPct,
  capPin: () => capPin,
  capPlaceThumb: () => capPlaceThumb,
  capPos: () => capPos,
  capPreview: () => capPreview,
  capPrimary: () => capPrimary,
  capPut: () => capPut,
  capRaw: () => capRaw,
  capRender: () => capRender,
  capReset: () => capReset,
  capResetChk: () => capResetChk,
  capResets: () => capResets,
  capRgba: () => capRgba,
  capSave: () => capSave,
  capSecStored: () => capSecStored,
  capSeg: () => capSeg,
  capSegPick: () => capSegPick,
  capShared: () => capShared,
  capSize: () => capSize,
  capSlider: () => capSlider,
  capStr: () => capStr,
  capStyleF: () => capStyleF,
  capStyling: () => capStyling,
  capTiles: () => capTiles,
  capToggle: () => capToggle,
  capUnpin: () => capUnpin,
  capWidth: () => capWidth,
  captionDialog: () => captionDialog,
}, { CAPE: v => (CAPE = v), capResetChk: v => (capResetChk = v) });
