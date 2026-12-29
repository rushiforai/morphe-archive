"use strict";
// Theme colors (Morphe's ThemeColorPreference): its dialog redrawn in the editor's design, with a live preview on top (Dec 28,
// Max: "I mean in the pop up, since you can't see changes live from editing ... at least should show main elements that
// apply"; Morphe recolours its own screens behind its dialog instead, which the editor covers). The parts, presets and
// saved values are Morphe's: Dark / Light theme, presets, Background / Text and icons / Accent, System color (the phone's
// palette), the picker, OK / Cancel / Reset. Nothing is saved before OK.
import "./list-captions.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { I, esc, VIDEOS, thumb, state, setPrefs, defaults, tapFeel } from "./core.js";
import { headerLogo } from "./scenes/nav.js";
import { deviceSdk } from "./stories/version.js";
import { themeColor, themeRole, themeInk } from "./stories/misc.js";
import { sameVal } from "./list-controls.js";
import { resetGuard, pickerHTML, pickerWire } from "./list-dialogs.js";
import { toggleGlide } from "./list-glide.js";
import { commit } from "./list-search.js";
import { setDlgOnClose, openDialog, closeDialog } from "./list-popups.js";
import { capSeg, capPlaceThumb, capSegPick } from "./list-captions.js";
import { ensureMod } from "./select.js";
import { ytDark } from "./layout.js";

// Morphe's presets [name, listed background or null (one of its own), background, text, accent]
const RED = "#FF0000", SYS = "@android:color/system_";
const THEME_PRESETS = {
  dark: [["Pure black", "PURE_BLACK", "#000000", "#FFFFFF", RED], ["App default", "APP_DEFAULT", "#0F0F0F", "#FFFFFF", RED], ["Classic YouTube", "CLASSIC_YOUTUBE", "#212121", "#FFFFFF", RED],
    ["Catppuccin (Mocha)", "CATPPUCCIN_MOCHA", "#181825", "#CDD6F4", "#F38BA8"], ["Dark blue", "DARK_BLUE", "#001029", "#E0E8FF", "#7AA2F7"], ["Dark pink", "DARK_PINK", "#290025", "#FFE0F7", "#FF6EC7"],
    ["Dark green", "DARK_GREEN", "#002905", "#E0FFE4", "#4CD964"], ["Dark yellow", "DARK_YELLOW", "#282900", "#FFFFE0", "#FFD60A"], ["Dark orange", "DARK_ORANGE", "#291800", "#FFF0E0", "#FF9F0A"],
    ["Dark red", "DARK_RED", "#290000", "#FFE0E0", "#FF453A"], ["Nord", null, "#2E3440", "#ECEFF4", "#88C0D0"], ["Solarized", null, "#002B36", "#EEE8D5", "#CB4B16"]],
  light: [["White", "WHITE", "#FFFFFF", "#000000", RED], ["App default", "APP_DEFAULT", "#FFFFFF", "#000000", RED], ["Catppuccin (Latte)", "CATPPUCCIN_LATTE", "#E6E9EF", "#4C4F69", "#D20F39"],
    ["Light blue", "LIGHT_BLUE", "#D1E0FF", "#0A1A3A", "#2F5FD0"], ["Light pink", "LIGHT_PINK", "#FCCFF3", "#3A0030", "#C2185B"], ["Light green", "LIGHT_GREEN", "#CCFFCC", "#0A2A0F", "#2E7D32"],
    ["Light yellow", "LIGHT_YELLOW", "#FDFFCC", "#2A2A00", "#8A6D00"], ["Light orange", "LIGHT_ORANGE", "#FFE6CC", "#3A1F00", "#C25E00"], ["Light red", "LIGHT_RED", "#FFD6D6", "#3A0000", "#C62828"],
    ["Nord", null, "#ECEFF4", "#2E3440", "#5E81AC"], ["Solarized", null, "#FDF6E3", "#073642", "#CB4B16"]],
};
const THEME_SYSTEM = { dark: { foreground: SYS + "neutral1_50", accent: SYS + "accent1_200" }, light: { foreground: SYS + "neutral1_900", accent: SYS + "accent1_600" } };
const THEME_ROLES = [["", "Background"], ["foreground", "Text and icons"], ["accent", "Accent"]];
// Material You's (Android 12+), with the text and the accent of the same palette
const themeYou = t => ["PURE_BLACK", "NEUTRAL", "PRIMARY", "SECONDARY", "TERTIARY"].map((n, i) => [`Material You (${i ? n[0] + n.slice(1).toLowerCase() : t === "dark" ? "Pure black" : "White"})`,
  "MATERIAL_YOU_" + (i || t === "dark" ? n : "WHITE"), null, THEME_SYSTEM[t].foreground, i < 3 ? THEME_SYSTEM[t].accent : SYS + `accent${i - 1}_${t === "dark" ? 200 : 600}`]);

let THD = null; // the open dialog: edits (key -> value), the theme and the part being edited
const thKey = (part = "", t = THD.theme) => "morphe_theme_color_" + t + (part && "_" + part);
const thGet = k => THD && k in THD.ed ? THD.ed[k] : state[k];
const thDark = () => THD.theme === "dark";
const thColor = role => role === "accent" ? themeRole(role, thDark(), thGet) || "#ff0033" : role ? themeInk(thDark(), thGet) : themeColor(thDark(), thGet);
// (the picker shows what is stored: YouTube draws a plain white or black text and its red a little off)
const thPicked = role => { const v = String(thGet(thKey(role))); return role && !v.startsWith("@") ? v : thColor(role); };
// what a preset writes, and the colours it shows
const thPuts = ([, listed, bg, ink, accent]) => ({ [thKey()]: listed || "CUSTOM", ...(listed ? {} : { [thKey("custom")]: bg }), [thKey("foreground")]: ink, [thKey("accent")]: accent });
const thPresets = () => { const sdk = deviceSdk(); return [...(sdk >= 31 ? themeYou(THD.theme) : []), ...THEME_PRESETS[THD.theme].filter(p => p[1] || sdk >= 34)]; }; // (a background of its own needs Android 14)
const thOn = p => Object.entries(thPuts(p)).every(([k, v]) => String(thGet(k)).toUpperCase() === v.toUpperCase());
const thDots = () => thPresets().map((p, i) => { const puts = thPuts(p), get = k => k in puts ? puts[k] : thGet(k), d = thDark();
  return `<button class="thdot" role="radio" data-thp="${i}" aria-checked="${thOn(p)}" aria-label="${esc(p[0])}" title="${esc(p[0])}" style="--b:${themeColor(d, get)};--t:${themeInk(d, get)};--a:${themeRole("accent", d, get) || "#ff0000"}"><i></i></button>`; }).join("");
// the parts of YouTube the three colours reach: the page, words and icons, and what is red (logo, bell, watched line, dot)
function thView() {
  const v = VIDEOS[thDark() ? 2 : 4], ic = (n, more = "") => `<span class="thi">${I(n)}${more}</span>`;
  return `<div class="thtop"><i class="thred thlogo"></i><b>${esc(headerLogo()[0])}</b>${ic("bell", '<i class="thred thbell"></i>')}${ic("search")}</div>
    <div class="thvid"><div class="ththumb">${thumb(thDark() ? 2 : 4, "border-radius:0")}<i class="thred thbar"></i></div><div class="thtxt"><b>${esc(v.t)}</b><span>${esc(v.c)}</span><div>${["like", "share", "save"].map(n => ic(n)).join("")}</div></div></div>
    <div class="thnav">${ic("home")}${ic("shorts")}${ic("plus")}${ic("subs", '<i class="thred thbell"></i>')}${ic("you")}</div>`;
}
let thResetChk = () => {};
function thPaint() {
  const v = $("thView"); if (!v) return;
  v.style.setProperty("--b", thColor("")); v.style.setProperty("--t", thColor("foreground")); v.style.setProperty("--a", thColor("accent"));
  $("dlgBox").querySelectorAll("[data-throle]").forEach(b => b.style.setProperty("--c", thColor(b.dataset.throle)));
  const list = thPresets(); $("dlgBox").querySelectorAll(".thdot").forEach((b, i) => b.setAttribute("aria-checked", String(thOn(list[i]))));
  thResetChk();
}
const thIsSys = () => !!THD.role && String(thGet(thKey(THD.role))).startsWith("@");
// the controls of the picked part: the switch for the phone's own colour, and the picker unless that is on
function thPart(grow = true) {
  const box = $("thPart"), h0 = box.offsetHeight, sys = thIsSys(), sw = box.querySelector(".captg"), t = sw.querySelector(".lt7");
  const swOn = !!THD.role && deviceSdk() >= 31, pick = !sys && (!!THD.role || deviceSdk() >= 34);
  sw.hidden = !swOn; box.querySelector(".cpk").hidden = !pick;
  if (t.dataset.at !== (sys ? "r" : "l")) toggleGlide(t, t.dataset.at, sys ? "r" : "l", s => { t.dataset.at = s; t.dataset.tone = s === "l" ? "neg" : "pos"; t.setAttribute("aria-checked", String(s === "r")); });
  THD.pick.set(thPicked(THD.role));
  const h1 = box.offsetHeight; if (grow && h1 !== h0) box.animate([{ height: h0 + "px", overflow: "hidden" }, { height: h1 + "px", overflow: "hidden" }], { duration: 240, easing: "cubic-bezier(.2,0,0,1)" });
}
function thTheme(first) {
  const row = $("thDots"); row.innerHTML = thDots(); $("thView").innerHTML = thView();
  const on = row.querySelector('[aria-checked="true"]'); row.scrollLeft = on ? on.offsetLeft - row.clientWidth / 2 + on.offsetWidth / 2 : 0;
  thPaint(); thPart(!first);
}
function themeDialog() {
  THD = { ed: {}, theme: ytDark() ? "dark" : "light", role: "" };
  openDialog(`<h2 id="dlgTitle">Theme colors</h2><div class="capsegrow">${capSeg("theme", [["dark", "Dark theme"], ["light", "Light theme"]], THD.theme)}</div>
    <div class="thview" id="thView" aria-hidden="true"></div>
    <div class="capscroll"><div class="thdots" id="thDots" role="radiogroup" aria-label="Presets"></div>
      <div class="throles" role="radiogroup" aria-label="Color to change">${THEME_ROLES.map(([r, t]) => `<button class="throle" role="radio" data-throle="${r}" aria-checked="${r === THD.role}"><i></i><span>${t}</span></button>`).join("")}</div>
      <div id="thPart"><div class="caprow captg"><span class="capl" id="thSysL">System color</span><button class="lt7" role="switch" id="thSys" aria-checked="false" data-at="l" data-tone="neg" aria-labelledby="thSysL"><i></i><span>Off</span><span>On</span></button></div>${pickerHTML(false)}</div></div>
    <div class="acts cpacts"><button class="dbtn primary" id="thOk">OK</button><button class="dbtn tonal" id="dBack">Cancel</button><button class="dbtn tonal" id="thReset">Reset</button></div>`);
  const box = $("dlgBox"), keys = ["dark", "light"].flatMap(t => ["", "custom", "foreground", "accent"].map(p => thKey(p, t)));
  box.classList.add("capdlg");
  const put = v => { Object.assign(THD.ed, v); thPaint(); };
  // (a picked background is Custom, as Morphe saves it)
  THD.pick = pickerWire(box.querySelector(".cpk"), false, v => put(THD.role ? { [thKey(THD.role)]: v } : { [thKey()]: "CUSTOM", [thKey("custom")]: v }));
  box.querySelectorAll(".capseg").forEach(s => capPlaceThumb(s, false));
  thResetChk = resetGuard($("thReset"), () => keys.every(k => sameVal(String(thGet(k)).toUpperCase(), String(defaults[k]).toUpperCase())));
  thTheme(true);
  box.onclick = e => {
    const seg = e.target.closest(".capseg button[data-capv]"), dot = e.target.closest("[data-thp]"), role = e.target.closest("[data-throle]");
    if (seg) { if (seg.getAttribute("aria-checked") === "true") return; capSegPick(seg.closest(".capseg"), seg.dataset.capv); THD.theme = seg.dataset.capv; thTheme(); }
    else if (dot) { tapFeel("tick"); put(thPuts(thPresets()[+dot.dataset.thp])); thPart(); }
    else if (role) { tapFeel("tick"); THD.role = role.dataset.throle; box.querySelectorAll("[data-throle]").forEach(b => b.setAttribute("aria-checked", String(b === role))); thPart(); }
    else if (e.target.closest("#thSys")) { tapFeel("toggle"); const now = thColor(THD.role).toUpperCase(); put({ [thKey(THD.role)]: thIsSys() ? now : THEME_SYSTEM[THD.theme][THD.role] }); thPart(); }
  };
  setDlgOnClose(() => box.classList.remove("capdlg"));
  $("dBack").onclick = closeDialog;
  $("thReset").onclick = () => { tapFeel("tick"); put(Object.fromEntries(keys.map(k => [k, defaults[k]]))); thPart(); };
  $("thOk").onclick = () => {
    const puts = Object.fromEntries(Object.entries(THD.ed).filter(([k, v]) => String(state[k]).toUpperCase() !== String(v).toUpperCase()));
    closeDialog();
    if (!Object.keys(puts).length) return;
    ensureMod(); setPrefs(puts); commit();
  };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { themeDialog };
expose({ RED: () => RED, SYS: () => SYS, THEME_PRESETS: () => THEME_PRESETS, THEME_SYSTEM: () => THEME_SYSTEM,
  THEME_ROLES: () => THEME_ROLES, themeYou: () => themeYou, THD: () => THD, thKey: () => thKey, thGet: () => thGet,
  thDark: () => thDark, thColor: () => thColor, thPicked: () => thPicked, thPuts: () => thPuts,
  thPresets: () => thPresets, thOn: () => thOn, thDots: () => thDots, thView: () => thView,
  thResetChk: () => thResetChk, thPaint: () => thPaint, thIsSys: () => thIsSys, thPart: () => thPart,
  thTheme: () => thTheme, themeDialog: () => themeDialog },
  { THD: v => (THD = v), thView: v => (thView = v), thResetChk: v => (thResetChk = v), thPaint: v => (thPaint = v),
  thPart: v => (thPart = v), thTheme: v => (thTheme = v), themeDialog: v => (themeDialog = v) });
