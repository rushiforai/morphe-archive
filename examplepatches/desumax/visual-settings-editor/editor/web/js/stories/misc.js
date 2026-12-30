"use strict";
// Stories: rolling numbers, exit fullscreen, ads, app look, snackbar, playback, DeArrow.
import "./miniplayer-gestures.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose, ext } from "../env.js";
import { $ } from "../dom.js";
import {
  A,
  ART,
  C,
  GROUPS,
  I,
  P,
  PREF,
  SECTIONS,
  V,
  VIDEOS,
  av,
  def,
  esc,
  hintOk,
  isNewKey,
  mode,
  replaced,
  section,
  selected,
  thumb,
} from "../core.js";
import { SWAP_KEY, isShown } from "../btnorder.js";
import { SCENES, SCENE_SEL } from "../scenes/shared.js";
import { glassAlpha, glassPaint, headerLogo, liquid, liquidPaint } from "../scenes/nav.js";
import { SCN, SCN_KNOWS, at, device, fingerTo, playerArea, scen, situation, tapF } from "./kit.js";
import { inVersion } from "./version.js";
import { inkOn } from "./sponsorblock.js";
import { DEMOS } from "../demos/gestures.js";
import { cssColor } from "./playback.js";
import { sectionOf } from "./members.js";
import { previewResize, stageEase, stageShut } from "../select.js";

// ------------------------------------------------------------------ player: rolling numbers, exit fullscreen
scen("watch", "disable_rolling_number_animations", (box, disabled) => {
  situation("You tap Like");
  box.innerHTML = device("port", `${playerArea(0)}<div style="position:absolute;left:6px;top:42%;display:flex;gap:4px;align-items:center;font-size:10px;background:#272727;border-radius:9px;padding:2px 7px">👍 <span class="rn" style="display:inline-block;overflow:hidden;height:13px;line-height:13px"><span class="rni" style="display:block;transition:transform .5s var(--ease)">48,201<br>48,202</span></span></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), rni = box.querySelector(".rni"); const H = dev.clientHeight;
  at(150, () => fingerTo(f, 14, H * .42 + 7)); at(450, () => tapF(f));
  at(550, () => { if (disabled) { rni.style.transition = "none"; } rni.style.transform = "translateY(-13px)"; });
  return disabled ? "The count changes instantly" : "The count rolls to the new number";
});

// ------------------------------------------------------------------ Ads, App look, Snackbar, Playback, DeArrow
SECTIONS.push(
  { id: "ads", icon: "dollar", title: "Ads", scopes: [["ADS", null]] },
  { id: "look", icon: "palette", title: "App look", scopes: [["GENERAL", null], ["GENERAL", "morphe_custom_filter_screen"], ["GENERAL", "morphe_series_tracker_screen"]] },
  // Morphe's Ghost mode screen (under General, under Privacy since 2.5.0-dev.10) is its own tab; its three buttons sit in
  // the tabs whose previews show them (members.js MISC_HOME), locked by Enable Ghost mode
  { id: "ghost", icon: "ghost", title: "Ghost mode", scopes: [["GENERAL", "morphe_ghost_play_screen"], ["PRIVACY", "morphe_ghost_play_screen"]] },
  { id: "snackbar", icon: "chat", title: "Snackbar", scopes: [["GENERAL", "morphe_snackbar_screen"]] },
  // Morphe 2.6's Discord Rich Presence screen (DISCORD_RPC, a root screen of its own) is its own tab in App (Max, Dec 10)
  { id: "discord", icon: "game", title: "Discord", scopes: [["DISCORD_RPC", null]] },
  // Morphe's Video screen and its Player screen, kept apart so each tab fits on its group card
  { id: "playback", icon: "speed", title: "Video & audio", scopes: [["VIDEO", null], ["VIDEO", "morphe_vot_screen"]] },
  { id: "behaviour", icon: "loop", title: "Behaviour", scopes: [["PLAYER", null], ["PLAYER", "morphe_loop_count_screen"], ["PLAYER", "morphe_external_downloader_screen"], ["DOWNLOADS", null]] }, // (Morphe 2.6.0-dev.10 moved Downloads to a root screen of its own)
  { id: "dearrow", icon: "eye", title: "DeArrow", scopes: [["DEARROW", null]] },
);
SECTIONS.find(s => s.id === "watch").scopes.push(["RETURN_YOUTUBE_DISLIKE", null]);
SECTIONS.find(s => s.id === "feed").scopes.push(["FEED", "morphe_post_buttons_screen"], ["FEED", "morphe_hide_aislist_screen"], ["FEED", "morphe_hide_keyword_content_screen"]);

// ------------------------------------------------------------------ New tab (App, after Miscellaneous)
// Every setting Morphe added that this editor has not drawn yet, listed again under the page it lives on (Max, Dec 10:
// "an official patch release will include a 'New' tab under 'Miscellaneous' for new settings unsupported by latest
// patch but added from Morphe patches, as well as their respective expected locations in other tabs (duplicated)";
// until then it was a development helper of the private preview only). Those are the catalogue's newSince settings
// and, in the app, the settings the installed Morphe has that the catalogue does not know (app-pre.js marks them).
// They stay where they live too, at the top of that page under "New settings". The tab is there only while there is
// something new. Its preview: none until a setting is pressed, then the page that setting lives on, with its story
// when it has one, the frame growing open (Dec 9: "spawn dynamically ... on request/demand when pressing the target pill").
const NEW_TAB = "new";
const newKeys = () => Object.keys(PREF).filter(k => isNewKey(k) && PREF[k].type !== "screen" && inVersion(k) && !replaced(k));
SECTIONS.push({ id: NEW_TAB, icon: "list", title: "New settings", scopes: [], byPlace: true, keys: newKeys });
function syncNewTab() {
  const app = GROUPS.find(g => g.id === "g_app"); if (!app) return;
  const has = newKeys().length > 0, at = app.tabs.findIndex(([t]) => t === NEW_TAB);
  if (has && at < 0) app.tabs.push([NEW_TAB, "New"]);
  else if (!has && at >= 0) app.tabs.splice(at, 1);
}
const newOrigin = k => {
  // A neighbouring setting's page alone is not a preview for a new setting.
  if (!k || !isNewKey(k) || !(A[k] || SCN[k] || DEMOS[k]) || !hintOk(k, V(k))) return null;
  const o = sectionOf(k);
  return o && o !== NEW_TAB && SCENES[o] ? o : null;
};
// the screen the preview draws: on New, the pressed setting's own (null before one is pressed)
const stageSection = (key = selected) => section === NEW_TAB ? newOrigin(key) : section;
// (read when the stage is drawn: no picture while nothing new is pressed, so the stage stays closed)
Object.defineProperty(SCENES, NEW_TAB, { enumerable: true, get: () => { const o = newOrigin(selected); return o ? () => SCENES[o]() : undefined; } });
// (called by select before it redraws: the tab's picture is the pressed setting's page)
SCENE_SEL[NEW_TAB] = (k, previous) => {
  // (by what is drawn too: a value the preview now shows, on the setting already pressed, opened it in one frame)
  const stick = $("stick"), o = newOrigin(k), open = !stick.classList.contains("noscene");
  if (o === newOrigin(previous) && !!o === open) return !!(o && SCENE_SEL[o] && SCENE_SEL[o](k, previous)); // (the page redraws for what it would redraw for on its own tab)
  // (a story keeps the preview it plays in: the second press on Clear search when opened shut it for good, Dec 27)
  if (!o) { if (open && !SCN[k] && !stick.classList.contains("stageshut")) stageShut(); return !SCN[k]; }
  const box = document.querySelector(".stagebox"), h0 = box && box.offsetParent ? box.offsetHeight : 0;
  requestAnimationFrame(() => { // the frame grows (or shrinks) to its new height
    previewResize?.cancel();
    const h1 = box && box.offsetParent ? box.offsetHeight : 0; if (!box || Math.abs(h1 - h0) < 3) return;
    stageEase(h0, h1);
  });
  // (at once, also under a comparison: left for later, the page of the setting before it, or none, gave the comparison another
  // height than the first change drew; Max, Dec 28, HDR video: "the second I select an option, the dimensions change")
  return "now";
};

SCENES.ads = () => {
  const card = (k, inner, o = {}) => C(k, inner, { blk: 1, ...o });
  return `<div class="inner-scroll" style="background:#0f0f0f;max-height:350px;overflow-y:auto">
    <div style="position:relative;height:118px;background:${ART[1]}">
      ${C("hide_video_ads", `<div style="position:absolute;inset:0;background:${ART[5]};display:flex;align-items:flex-end;justify-content:space-between;padding:8px"><span style="font-size:11px;background:#ffcc00;color:#000;font-weight:700;padding:1px 5px;border-radius:3px">Ad · 0:05</span><span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.7)">Skip ▸|</span></div>`, { style: "position:absolute;inset:0" })}
      ${C("hide_paid_promotion_labels", `<span style="font-size:11px;background:rgba(0,0,0,.7);padding:2px 6px;border-radius:3px">Includes paid promotion</span>`, { style: "position:absolute;left:8px;top:8px" })}
      ${C("hide_player_popup_ads", `<div style="display:flex;gap:6px;align-items:center;background:#fff;color:#000;border-radius:8px;padding:4px 8px 4px 4px;font-size:11px"><div style="width:26px;height:26px;border-radius:5px;background:${ART[7]}"></div><div><b>Pocket Planner</b><div style="color:#555">Install · Free</div></div></div>`, { style: "position:absolute;right:8px;top:8px" })}
      <div class="seek" style="bottom:0;left:0;right:0;border-radius:0"><div class="played" style="width:22%"></div></div>
    </div>
    <div style="padding:10px 12px 4px"><div class="t1" style="font-size:15px">${esc(VIDEOS[1].t)}</div><div class="t2">${VIDEOS[1].c} · ${VIDEOS[1].v}</div></div>
    ${card("hide_merchandise_banners", `<div style="margin:6px 12px;padding:10px;border-radius:12px;background:#272727;display:flex;gap:10px;align-items:center">${I("shop")}<div><div class="t1" style="font-size:13px">Switch Lab merch</div><div class="t2">Keycap set · €29</div></div></div>`)}
    ${card("hide_creator_store_shelf", `<div style="padding:6px 12px"><div class="t1" style="font-size:13px;margin-bottom:6px">Store</div><div style="display:flex;gap:8px">${[2, 3, 4].map(i => `<div style="width:90px"><div style="aspect-ratio:1;border-radius:8px;background:${ART[i]}"></div><div class="t2" style="font-size:11px;margin-top:3px">€${12 + i * 5}</div></div>`).join("")}</div></div>`)}
    ${card("hide_shopping_links", `<div style="margin:6px 12px;font-size:12.5px;color:#3ea6ff">${I("link", "ico", 'style="width:14px;height:14px;fill:#3ea6ff;vertical-align:-2px"')} Products in this video · 3 links</div>`)}
    ${card("hide_youtube_premium_promotions", `<div style="margin:8px 12px;padding:10px 12px;border-radius:12px;background:linear-gradient(90deg,#3a0d12,#1d1d1d)"><div class="t1" style="font-size:13px">Try YouTube Premium</div><div class="t2">Ad-free, background play, downloads</div></div>`)}
    ${card("hide_self_sponsor_ads", `<div style="margin:8px 12px;padding:10px 12px;border-radius:12px;border:1px solid #333"><div class="t2" style="font-size:11px">Sponsored by the creator</div><div class="t1" style="font-size:13px">Get 20% off at switchlab.shop</div></div>`)}
    ${card("hide_general_ads", `<div style="margin:8px 12px 12px;border-radius:12px;overflow:hidden;background:#1c1c1c">${thumb(6, "border-radius:0")}<div style="display:flex;gap:8px;padding:8px 10px;align-items:center"><span style="font-size:10.5px;background:#ffcc00;color:#000;font-weight:700;padding:0 4px;border-radius:3px">Sponsored</span><div class="t1" style="font-size:13px;flex:1">Learn to code in 30 days</div><span class="chip" style="height:26px;background:#3ea6ff;color:#000;font-size:11.5px">Sign up</span></div></div>`)}
  </div>`;
};
def("ads", "vis", "hide_video_ads hide_paid_promotion_labels hide_player_popup_ads hide_merchandise_banners hide_creator_store_shelf hide_shopping_links hide_youtube_premium_promotions hide_self_sponsor_ads hide_general_ads");

// A full Android status bar: clock and notification icons left, system icons right
function statusBar() {
  const sv = (d, w = 13) => `<svg viewBox="0 0 24 24" style="width:${w}px;height:${w}px;fill:#e8e8e8;flex:none"><path d="${d}"/></svg>`;
  const left = [P.play, "M20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4-8 5-8-5V6l8 5 8-5v2z", P.chat, P.dl].map(d => sv(d, 11)).join("");
  const wifi = "M12 21l3.6-4.8A6 6 0 0 0 12 15a6 6 0 0 0-3.6 1.2L12 21zm0-18C7.95 3 4.21 4.34 1.2 6.6L3 9c2.5-1.88 5.62-3 9-3s6.5 1.12 9 3l1.8-2.4C19.79 4.34 16.05 3 12 3zm0 6c-2.7 0-5.19.89-7.2 2.4L6.6 13.8A8.97 8.97 0 0 1 12 12c2.02 0 3.88.67 5.4 1.8l1.8-2.4C17.19 9.89 14.7 9 12 9z";
  const sig = "M2 22h20V2L2 22z", alarm = "M22 5.72l-4.6-3.86-1.29 1.53 4.6 3.86L22 5.72zM7.88 3.39 6.6 1.86 2 5.71l1.29 1.53 4.59-3.85zM12 4c-4.97 0-9 4.03-9 9s4.03 9 9 9 9-4.03 9-9-4.03-9-9-9zm1 9.41V8h-2v6.41l4.29 4.3 1.41-1.42L13 13.41z";
  const bat = `<span style="display:inline-flex;align-items:center;gap:2px;font-size:10px">78%<span style="width:18px;height:9px;border:1.3px solid #e8e8e8;border-radius:2.5px;padding:1px;display:inline-block;position:relative"><i style="display:block;height:100%;width:78%;background:#e8e8e8;border-radius:1px"></i></span></span>`;
  return `<div style="height:22px;display:flex;align-items:center;gap:5px;padding:0 12px;font-size:11.5px;color:#e8e8e8"><b style="font-weight:500;margin-right:3px">9:41</b>${left}<span style="flex:1"></span>${sv(alarm, 11)}${sv(wifi)}${sv(sig, 11)}<span style="font-size:9.5px;font-weight:600">5G</span>${bat}</div>`;
}
// ---- Morphe's theme colours, worked out the way its code does (ThemeColorPatch, BaseThemePatch:
// "the look must react to Dark theme background, Custom dark background and Light theme background exactly
// as the Morphe code expects"). The colour replaces YouTube's background and raised background (yt_black0-4,
// raised_background / yt_white1-4), so the page, sheets and Morphe's own settings take it.
// - App default is YouTube's own: #0F0F0F dark, #FFFFFF light.
// - Material You colours are the phone's system palette (dark: neutral1_900, accent1/2/3_800; light:
//   neutral1_100, accent1/2/3_200). The page can't read the phone's wallpaper colours, so they are drawn from
//   Android's own fallback seed (#1B6EF3) with its Tonal Spot palette: the tone is exact, the hue is Android's
//   default one.
// - Custom: Android's Color.parseColor (#RRGGBB, #AARRGGBB or a colour name), made opaque (| 0xFF000000);
//   anything else falls back to the setting's default (#0F0F0F / #FFFFFF), as Morphe resets it. (Below Android
//   14 Morphe snaps it to its 256-colour palette; the preview is the Realme GT 8 Pro on Android 16.)
// - Change foreground colour: text and icons YouTube draws in its foreground white (#F1F1F1) / black
//   (#0F0F0F) take the other theme's colour, unless the theme shown is App default.
// Morphe's presets [name, listed background or null (one of its own), background, text, accent]
const RED = "#FF0000";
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
// the listed backgrounds, and Material You's black and white
const themeFixed = (t, you, bg) => Object.fromEntries([...THEME_PRESETS[t].filter(p => p[1]).map(p => [p[1], p[2].toLowerCase()]), [you, bg]]);
const THEME_FIXED_DARK = themeFixed("dark", "MATERIAL_YOU_PURE_BLACK", "#000000");
const THEME_FIXED_LIGHT = themeFixed("light", "MATERIAL_YOU_WHITE", "#ffffff");
const THEME_YOU = { MATERIAL_YOU_NEUTRAL: ["n1", 4], MATERIAL_YOU_PRIMARY: ["a1", 36], MATERIAL_YOU_SECONDARY: ["a2", 16], MATERIAL_YOU_TERTIARY: ["a3", 24] };
const ANDROID_COLOR_NAMES = { black: "#000000", darkgray: "#444444", gray: "#888888", lightgray: "#cccccc", white: "#ffffff", red: "#ff0000", green: "#00ff00", blue: "#0000ff", yellow: "#ffff00", cyan: "#00ffff", magenta: "#ff00ff",
  aqua: "#00ffff", fuchsia: "#ff00ff", darkgrey: "#444444", grey: "#888888", lightgrey: "#cccccc", lime: "#00ff00", maroon: "#800000", navy: "#000080", olive: "#808000", purple: "#800080", silver: "#c0c0c0", teal: "#008080" };
function androidColor(v) {
  const s = String(v ?? "").trim();
  if (s[0] !== "#") return ANDROID_COLOR_NAMES[s.toLowerCase()] || null;
  const h = s.slice(1);
  return /^[0-9a-f]{6}$/i.test(h) ? "#" + h.toLowerCase() : /^[0-9a-f]{8}$/i.test(h) ? "#" + h.slice(2).toLowerCase() : null;
}
// CIE L*C*h to sRGB, the chroma lowered until it fits (a tone of a tonal palette: L* is the tone)
function lchHex(L, C, h) {
  const f = t => t > 6 / 29 ? t ** 3 : 3 * (6 / 29) ** 2 * (t - 4 / 29), g = c => { c = c <= .0031308 ? 12.92 * c : 1.055 * c ** (1 / 2.4) - .055; return c; };
  for (let c = C; c >= 0; c -= .5) {
    const a = c * Math.cos(h * Math.PI / 180), b = c * Math.sin(h * Math.PI / 180), fy = (L + 16) / 116;
    const X = .95047 * f(fy + a / 500), Y = f(fy), Z = 1.08883 * f(fy - b / 200);
    const rgb = [3.2406 * X - 1.5372 * Y - .4986 * Z, -.9689 * X + 1.8758 * Y + .0415 * Z, .0557 * X - .2040 * Y + 1.0570 * Z].map(g);
    if (rgb.every(x => x >= -.001 && x <= 1.001) || c < .5) return "#" + rgb.map(x => Math.round(Math.max(0, Math.min(1, x)) * 255).toString(16).padStart(2, "0")).join("");
  }
}
const YOU_SEED_HUE = 290; // Android's fallback seed #1B6EF3, as a CIE LCh hue
// In the app, the phone's own Material You accent (system_accent1_500, WebEditorDialog state().accent) gives
// the hue, so Material You themes show the colours the phone really has (the redesign follows his
// accent colours); the web preview keeps Android's fallback seed.
function youHue() { const h = ext.youHue; return typeof h === "number" && isFinite(h) ? h : YOU_SEED_HUE; }
function hexHue(hex) {
  const m = /^#?([0-9a-f]{6})$/i.exec(String(hex || "").trim()); if (!m) return null;
  const n = parseInt(m[1], 16), lin = c => { c /= 255; return c <= .04045 ? c / 12.92 : ((c + .055) / 1.055) ** 2.4; };
  const [r, g, b] = [n >> 16, (n >> 8) & 255, n & 255].map(lin);
  const f = t => t > (6 / 29) ** 3 ? Math.cbrt(t) : t / (3 * (6 / 29) ** 2) + 4 / 29;
  const X = f((.4124 * r + .3576 * g + .1805 * b) / .95047), Y = f(.2126 * r + .7152 * g + .0722 * b), Z = f((.0193 * r + .1192 * g + .9505 * b) / 1.08883);
  const a = 500 * (X - Y), bb = 200 * (Y - Z);
  if (Math.hypot(a, bb) < 4) return null; // a grey accent has no hue to follow
  return (Math.atan2(bb, a) * 180 / Math.PI + 360) % 360;
}
function youColor(name, dark) {
  const [pal, chroma] = THEME_YOU[name], hue = youHue() + (pal === "a3" ? 60 : 0);
  return lchHex(dark ? (pal === "n1" ? 10 : 20) : (pal === "n1" ? 90 : 80), chroma, hue);
}
// the background a theme shows with the settings as they are (get: V for the preview's values, YouTube's own in Original, or the saved state)
function themeColor(dark, get = V) {
  if (get === V && mode === "orig") return dark ? "#0f0f0f" : "#ffffff";
  const t = get(dark ? "morphe_theme_color_dark" : "morphe_theme_color_light") || (dark ? "PURE_BLACK" : "WHITE");
  if (t === "CUSTOM") return androidColor(get(dark ? "morphe_theme_color_dark_custom" : "morphe_theme_color_light_custom")) || (dark ? "#0f0f0f" : "#ffffff");
  if (THEME_YOU[t]) return youColor(t, dark);
  return (dark ? THEME_FIXED_DARK : THEME_FIXED_LIGHT)[t] || (dark ? "#0f0f0f" : "#ffffff");
}
// The text and icons ("foreground") or the accent of a theme as picked in Morphe's Theme colors dialog; null: YouTube's own
// (ThemeColorPatch.textColor: white, black and red stand for those). "System color" is a tone of the phone's palette.
const THEME_ROLE_OWN = { foreground: ["#ffffff", "#000000"], accent: ["#ff0000", "#ff0000"] };
function themeRole(role, dark, get = V) {
  const v = get(`morphe_theme_color_${dark ? "dark" : "light"}_${role}`), sys = /system_(neutral1|accent[123])_(\d+)$/.exec(v || "");
  const c = (get === V && mode === "orig") || !v ? null : sys ? lchHex(100 - sys[2] / 10, { accent1: 36, accent2: 16, accent3: 24 }[sys[1]] || 4, youHue() + (sys[1] === "accent3" ? 60 : 0)) : androidColor(v);
  return c === THEME_ROLE_OWN[role][dark ? 0 : 1] ? null : c;
}
// The new content indicators (the dot on Subscriptions, the count on the notification bell) are YouTube red;
// a Material You theme, Pure black and White ones included, colours them from its palette instead
// (ThemeColorPatch.getIndicatorColor: system accent1_100 dark, accent1_200 light, the count in neutral1_900).
// Null: YouTube's own red.
function indicatorColor(dark, get = V) {
  if (typeof mode !== "undefined" && mode === "orig") return null;
  const own = themeRole("accent", dark, get); if (own) return { bg: own, ink: inkOn(own) };
  const t = String(get(dark ? "morphe_theme_color_dark" : "morphe_theme_color_light") || "");
  return /^MATERIAL_YOU_/.test(t) ? { bg: lchHex(dark ? 90 : 80, 36, youHue()), ink: lchHex(10, 4, youHue()) } : null;
}
// The color Use theme color for player icons gives the player's icons (PlayerIconTint.color): the dark theme's text
// color, or white when its luminance is under 0.2
const playerInk = (get = V) => { const c = themeInk(true, get), m = /^#([0-9a-f]{6})/i.exec(cssColor(c)); if (!m) return "#fff";
  const n = parseInt(m[1], 16), lin = x => { x /= 255; return x <= .04045 ? x / 12.92 : ((x + .055) / 1.055) ** 2.4; };
  return .2126 * lin(n >> 16) + .7152 * lin(n >> 8 & 255) + .0722 * lin(n & 255) < .2 ? "#fff" : c; };
// YouTube's foreground (text and icons) in a theme: its own white / black, or the other theme's colour
function themeInk(dark, get = V) {
  const own = themeRole("foreground", dark, get); if (own) return own;
  const t = get(dark ? "morphe_theme_color_dark" : "morphe_theme_color_light");
  const appDefault = (typeof mode !== "undefined" && mode === "orig") || t === "APP_DEFAULT";
  return !appDefault && get("morphe_theme_color_change_foreground") ? themeColor(!dark, get) : dark ? "#f1f1f1" : "#0f0f0f";
}
// The App look preview shows the light theme while a light theme setting is the one selected (YouTube shows
// one theme at a time; the light one is how the light background setting can be seen), the dark one otherwise.
const LIGHT_LOOK = new Set(["morphe_theme_color_light", "morphe_theme_color_light_custom"]);
const THEME_ROW = "morphe_theme_colors";
SCENE_SEL.look = (k, prev) => { if (k === THEME_ROW && prev !== k) themeAt = performance.now(); return LIGHT_LOOK.has(k) !== LIGHT_LOOK.has(prev) || (k === THEME_ROW) !== (prev === THEME_ROW); };
// Theme colors (ThemeColorPreference): both themes side by side in the colours as they are, background, text and icons, and
// the accent that takes the place of YouTube's red. Selecting it goes once through three of Morphe's own presets first, or
// with YouTube's colours picked there would be nothing to see. (a redraw meanwhile carries on where it was)
const THEME_SHOW = [[["#2e3440", "#eceff4", "#88c0d0"], ["#eceff4", "#2e3440", "#5e81ac"]], [["#290025", "#ffe0f7", "#ff6ec7"], ["#fccff3", "#3a0030", "#c2185b"]], [["#002905", "#e0ffe4", "#4cd964"], ["#ccffcc", "#0a2a0f", "#2e7d32"]]]; // Nord, pink, green
const THEME_SHOW_MS = 5600;
let themeAt = -1e9;
// the bell of these pages' top bar as the toolbar's settings leave it: hidden, or Create in its place (Swap Create with Notifications)
const bellNow = (bell, plus) => { const swap = V(SWAP_KEY); return isShown(`morphe_hide_toolbar_${swap ? "create" : "notification"}_button`) ? swap ? plus : bell : ""; };
function themeLook() {
  const age = performance.now() - themeAt, play = age < THEME_SHOW_MS;
  // each colour holds a while and glides on to the next
  const keys = (name, prop, i, r, own) => `@keyframes ${name}{${[own, ...THEME_SHOW.map(p => p[i][r]), own].map((c, n) => `${[0, 17, 41, 65, 89][n]}%,${[8, 32, 56, 80, 100][n]}%{${prop}:${c}}`).join("")}}`;
  const icon = n => I(n, "ico", 'style="width:20px;height:20px;fill:currentColor"');
  const panel = i => {
    const dark = !i, own = [themeColor(dark), themeInk(dark), themeRole("accent", dark) || "#ff0033"], n = VIDEOS[i ? 4 : 2];
    const run = r => play ? `;animation:thm${i}${r} ${THEME_SHOW_MS}ms ease-in-out ${-Math.round(age)}ms both` : "";
    const red = (css, html = "") => `<i class="tha7" style="display:block;font-style:normal;background:${own[2]};${css}${run(2)}">${html}</i>`;
    return `<div class="thp7" style="flex:1;min-width:0;overflow:hidden;background:${own[0]}${run(0)}"><div style="color:${own[1]}${run(1)}">
      <div style="display:flex;align-items:center;gap:6px;padding:12px 10px 10px">${red("width:22px;height:16px;border-radius:5px;flex:none")}<b style="font-size:14px;letter-spacing:-.4px;flex:1">${headerLogo()[0]}</b>
        ${bellNow(`<span style="position:relative">${icon("bell")}${red("position:absolute;right:-1px;top:-1px;width:8px;height:8px;border-radius:50%")}</span>`, icon("plus"))}</div>
      <div style="position:relative">${thumb(i ? 4 : 2, "border-radius:0")}${red("position:absolute;left:0;bottom:0;width:58%;height:3px")}</div>
      <div style="padding:9px 10px"><div style="font-size:13px;font-weight:500;line-height:1.3">${esc(n.t)}</div><div style="font-size:11px;opacity:.68;margin-top:3px">${esc(n.c)}</div>
        <div style="display:flex;gap:14px;margin-top:14px">${["like", "share", "save"].map(icon).join("")}</div></div>
      </div>${play ? `<style>${[["background-color", 0], ["color", 1], ["background-color", 2]].map(([p, r]) => keys(`thm${i}${r}`, p, i, r, own[r])).join("")}</style>` : ""}</div>`;
  };
  return `<div data-live="${THEME_ROW}" style="display:flex;height:330px">${panel(0)}${panel(1)}</div>`; // (data-live: its icons take the colour too, never greyed)
}
SCENES.look = () => {
  if (selected === THEME_ROW) return themeLook();
  const dark = !LIGHT_LOOK.has(selected), bg = themeColor(dark), ink = themeInk(dark), soft = dark ? "rgba(255,255,255," : "rgba(0,0,0,";
  const font = V("morphe_custom_font_type") === "SYSTEM" ? "system-ui, sans-serif" : V("morphe_custom_font_type") === "CUSTOM" ? "Georgia, serif" : "inherit";
  // Search bar (WideSearchBarPatch.SearchbarType): Wide puts the search box beside the header logo, Extra wide puts it in the
  // logo's place across the toolbar; both hide the search button (Wide, new in Morphe 2.6 on YouTube 20.31+, was not drawn)
  const sbt = V("morphe_searchbar_type"), wide = sbt === "EXTRA_WIDE" || sbt === "WIDE", extra = sbt === "EXTRA_WIDE";
  const grad = !!V("morphe_gradient_loading_screen");
  // Gradient loading screen (ThemePatch.gradientLoadingScreenEnabled turns on YouTube's own flag 45412406; Morphe draws
  // nothing itself): while the feed loads, its placeholders are washed with slowly moving colours instead of YouTube's
  // flat grey (the colourful loading screen people report). It was drawn as a grey shimmer, which is not what the flag does
  const ph = grad ? `linear-gradient(115deg,${dark ? "#3a2a66,#1e4a86,#16686a,#6a2a58,#3a2a66" : "#e3dcf7,#d6e6fb,#d3f0ee,#f6dbe9,#e3dcf7"}) 0 0/300% 100%;animation:shimmer 3.2s linear infinite` : soft + ".1)";
  return `<div class="look7${dark ? "" : " lite7"}" style="--ink7:${ink};background:${bg};color:${ink};fill:${ink};height:330px;position:relative;overflow:hidden;font-family:${font};transition:background .3s,color .3s">
    <div data-proxy="morphe_hide_status_bar">${statusBar()}</div>
    <div style="display:flex;align-items:center;gap:8px;padding:6px 10px 6px 12px">
      ${extra ? "" : `<div style="width:24px;height:17px;border-radius:5px;background:${headerLogo()[1]};flex:none"></div><b style="font-size:16px;letter-spacing:-.4px">${headerLogo()[0]}</b>${wide ? "" : `<div style="flex:1"></div>`}`}
      ${!wide && !isShown("morphe_hide_toolbar_search_button") ? "" : C("searchbar_type", wide ? `<div style="flex:1;display:flex;align-items:center;gap:8px;height:34px;border-radius:17px;background:${soft}.1);padding:0 12px;color:${dark ? "#aaa" : "#606060"};font-size:13px;min-width:${extra ? 250 : 0}px;white-space:nowrap;overflow:hidden">${I("search", "ico", 'style="width:18px;height:18px;fill:#aaa"')}Search YouTube</div>` : `<div class="pbtn">${I("search")}</div>`, { style: wide ? `flex:1;min-width:0${extra ? "" : ";margin-left:8px"}` : "" })}
      ${bellNow(`<div style="position:relative"><div class="pbtn">${I("bell")}</div><b class="ncount7" style="position:absolute;right:3px;top:4px;min-width:14px;height:14px;padding:0 3px;box-sizing:border-box;border-radius:7px;background:${(indicatorColor(dark) || {}).bg || "#cc0000"};color:${(indicatorColor(dark) || {}).ink || "#fff"};font-size:9px;line-height:14px;font-weight:500;text-align:center;font-family:Roboto,sans-serif">9+</b></div>`, `<div class="pbtn">${I("plus")}</div>`)}
    </div>
    ${C("gradient_loading_screen", `<div style="margin:6px 12px;height:110px;border-radius:12px;background:${ph}"></div>
      <div style="margin:8px 12px;height:12px;width:70%;border-radius:6px;background:${ph}"></div><div style="margin:6px 12px;height:12px;width:45%;border-radius:6px;background:${ph}"></div>`, { blk: 1 })}
    <div style="display:flex;gap:10px;padding:10px 12px">${av(2, 32)}<div><div class="t1">${esc(VIDEOS[2].t)}</div><div class="t2">${VIDEOS[2].c} · ${VIDEOS[2].v}</div></div></div>
    <style>@keyframes shimmer{to{background-position:-300% 0}}.look7 .t2{color:${dark ? "#aaa" : "#606060"}}[data-icons="REGULAR"] .look7 .pbtn svg:not(.sty) path{stroke:var(--ink7)}.look7 .pbtn svg{fill:var(--ink7)}.look7.lite7 [data-proxy="morphe_hide_status_bar"]{color:#1f1f1f}.look7.lite7 [data-proxy="morphe_hide_status_bar"] svg{fill:#1f1f1f!important}</style>
  </div>`;
};
SCN_KNOWS.morphe_searchbar_type = new Set(["WIDE"]); // (drawn above: the box beside the logo)
def("look", "style", "theme_colors theme_color_dark theme_color_dark_custom theme_color_light theme_color_light_custom custom_font_type searchbar_type gradient_loading_screen");

// The page in both of YouTube's themes side by side, each with its snackbar, so the two colours and the shape are
// always in view (the page turning light only while the light colour was picked was confusing).
// SnackbarPatch: stock YouTube draws a snackbar in the opposite theme's colours (light on the dark page, dark on
// the light one); Custom snackbar uses the dark theme colour on the dark page and the light one on the light page,
// with black or white text, whichever reads better, and the corner radius and border below.
SCENES.snackbar = () => {
  const custom = !!V("morphe_custom_snackbar_theme");
  const r = custom ? Number(V("morphe_custom_snackbar_corner_radius")) || 0 : 8;
  // Glass snackbar (SnackbarPatch.glassOf): the page behind it blurred, in the glass of the navigation bar; the custom colors
  // are not used, the custom corners are
  const glass = !!V("morphe_snackbar_glass") && !V("morphe_hide_snackbar") && (liquid("snackbar") ? liquidPaint(1, { blur: 5 }) : glassPaint(glassAlpha()));
  const stroke = custom ? String(V("morphe_custom_snackbar_stroke_color") || "#00000000") : "#00000000";
  const panel = lite => {
    const bg = custom ? String(V(lite ? "morphe_custom_snackbar_color_light" : "morphe_custom_snackbar_color_dark") || (lite ? "#F1F1F1" : "#212121")) : lite ? "#212121" : "#F1F1F1";
    return `<div style="flex:1;min-width:0;position:relative;overflow:hidden;background:${lite ? "#fff;color:#0f0f0f" : "#0f0f0f"}">
      ${thumb(0, "border-radius:0")}
      <div style="display:flex;gap:7px;padding:8px 8px">${av(0, 22)}<div style="min-width:0"><div class="t1" style="font-size:11px;line-height:1.25;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${esc(VIDEOS[0].t)}</div><div class="t2" style="font-size:10px${lite ? ";color:#606060" : ""}">${VIDEOS[0].c}</div></div></div>
      ${glass || selected === "morphe_snackbar_glass" ? `<div style="position:absolute;left:0;right:0;bottom:0">${thumb(3, "border-radius:0")}</div>` : ""}
      ${C("hide_snackbar", `<div style="display:flex;align-items:center;gap:6px;padding:9px 9px;${glass ? `${lite ? glass.replace(/rgba\((?:49,49,49|26,28,34),([\d.]+)/, (m, a) => `rgba(245,245,245,${Math.min(1, +a + .4)}`) : glass};color:${lite ? "#0f0f0f" : "#fff"};border-radius:${r}px` : `background:${cssColor(bg)};color:${inkOn(cssColor(bg).slice(0, 7))};border-radius:${r}px;border:1px solid ${cssColor(stroke)};box-shadow:0 4px 12px rgba(0,0,0,${lite ? .18 : .5})`};font-size:10.5px;white-space:nowrap">Saved to Watch later<span style="margin-left:auto;color:#3ea6ff;font-weight:500">Change</span></div>`, { style: "position:absolute;left:6px;right:6px;bottom:12px", also: "custom_snackbar_theme snackbar_glass" })}
    </div>`;
  };
  return `<div style="display:flex;height:300px;position:relative;overflow:hidden">${panel(false)}${panel(true)}</div>`;
};
def("snackbar", "vis", "hide_snackbar");
def("snackbar", "style", "snackbar_glass custom_snackbar_theme custom_snackbar_color_dark custom_snackbar_color_light custom_snackbar_corner_radius custom_snackbar_stroke_color");
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  NEW_TAB,
  THEME_PRESETS,
  hexHue,
  indicatorColor,
  lchHex,
  playerInk,
  stageSection,
  syncNewTab,
  themeColor,
  themeInk,
  themeRole,
  youColor,
  youHue,
};
expose({
  ANDROID_COLOR_NAMES: () => ANDROID_COLOR_NAMES,
  LIGHT_LOOK: () => LIGHT_LOOK,
  NEW_TAB: () => NEW_TAB,
  RED: () => RED,
  THEME_FIXED_DARK: () => THEME_FIXED_DARK,
  THEME_FIXED_LIGHT: () => THEME_FIXED_LIGHT,
  THEME_PRESETS: () => THEME_PRESETS,
  THEME_ROLE_OWN: () => THEME_ROLE_OWN,
  THEME_ROW: () => THEME_ROW,
  THEME_SHOW: () => THEME_SHOW,
  THEME_SHOW_MS: () => THEME_SHOW_MS,
  THEME_YOU: () => THEME_YOU,
  YOU_SEED_HUE: () => YOU_SEED_HUE,
  androidColor: () => androidColor,
  bellNow: () => bellNow,
  hexHue: () => hexHue,
  indicatorColor: () => indicatorColor,
  lchHex: () => lchHex,
  newKeys: () => newKeys,
  newOrigin: () => newOrigin,
  playerInk: () => playerInk,
  stageSection: () => stageSection,
  statusBar: () => statusBar,
  syncNewTab: () => syncNewTab,
  themeAt: () => themeAt,
  themeColor: () => themeColor,
  themeFixed: () => themeFixed,
  themeInk: () => themeInk,
  themeLook: () => themeLook,
  themeRole: () => themeRole,
  youColor: () => youColor,
  youHue: () => youHue,
}, { themeAt: v => (themeAt = v) });
