"use strict";
// Stories: App icon and Notification icon.
import "./screens-series.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { esc, ART, AV, defaults, V } from "../core.js";
import { scen, device, scStretch, at, fingerTo, tapF } from "./kit.js";
import { entriesFor } from "./version.js";
import { pageRows, DLG7_BOX, midOf } from "../demos/more.js";
import { ico7, top7, big7, feed7, player7, next7 } from "./kit-more.js";
import { hsTile, homeScreen7, MORPHE_MARK, nextMarkN } from "./screens.js";
import { sameVal } from "../list-controls.js";

// ---------- App icon and Notification icon ("the live preview doesn't show how any of the icons look")
// Morphe's play mark (custom-branding drawable/morphe_adaptive_foreground_play.xml, 512 units)
const MORPHE_PLAY = {
  a: "M338.522,191.141L130,389.345c0,20.488 23.813,33.294 42.863,23.05L254,368.764l84.523,-47.939 66.871,-39.951C414.496,275.434 420,266.055 420,255.983c0,-10.072 -5.504,-19.451 -14.606,-24.889z",
  b: "M211.339,120.261L172.863,99.57c-15.053,-8 -34.225,-1.777 -40.68,13.204c-0.311,0.965 -0.617,1.931 -0.873,2.925c-0.665,2.042 -1.064,4.15 -1.189,6.28c-0.039,0.304 -0.086,0.606 -0.121,0.91v266.186c1.194,15.262 10.893,26.566 27.932,26.886c26.079,0 54.147,-37.845 54.147,-53.491V129.049c0,-3.009 -0.271,-5.94 -0.74,-8.788z",
  c: "M420,255.982c0,-10.072 -5.504,-19.451 -14.606,-24.889l-66.872,-39.952C310.753,174.55 282.571,158.566 254,143.201L172.863,99.57C152.795,89.018 130.905,103.393 130,122.619l208.522,198.205 66.872,-39.952C414.496,275.434 420,266.054 420,255.982z",
};
// the background colour of each Morphe icon (drawable/morphe_adaptive_background_*.xml)
const MORPHE_ICON_BG = { BLACK: "#000000", DARK: "#0B1D33", LIGHT: "#EEEEEE", PLAY: "#EEEEEE", PLAY_BLACK: "#000000", CUSTOM: "#FFFFFF" };
// A Morphe icon as its picker draws it (IconListPreference.renderToRounded): the adaptive icon's 108-unit canvas
// cropped to its middle 72 units, background colour, then the mark (Morphe black, dark, light) or the play mark
// (Morphe play light, play black), scaled to 0.6 of the canvas as in the foreground files. Custom is the user's own
// picture, chosen while patching; it is drawn as Morphe's placeholder (the mark on white).
function morpheIconArt(style) {
  const id = "mi" + nextMarkN(), play = /^PLAY/.test(style);
  const grad = play ? 'x1="129" y1="96" x2="418" y2="320"' : 'x1="83" y1="216" x2="429" y2="216"';
  const parts = play ? [[MORPHE_PLAY.a, "#00AFAE"], [MORPHE_PLAY.b, "#1E5AA8"], [MORPHE_PLAY.c, `url(#${id})`]]
    : [[MORPHE_MARK.left, "#1E5AA8"], [MORPHE_MARK.right, "#00AFAE"], [MORPHE_MARK.wave, `url(#${id})`]];
  return `<svg viewBox="85.333 85.333 341.333 341.333" style="width:100%;height:100%;display:block"><defs><linearGradient id="${id}" gradientUnits="userSpaceOnUse" ${grad}><stop offset="0" stop-color="#1E5AA8"/><stop offset="1" stop-color="#00AFAE"/></linearGradient></defs><rect width="512" height="512" fill="${MORPHE_ICON_BG[style] || "#fff"}"/><g transform="translate(102.4 102.4) scale(.6)">${parts.map(([d, c]) => `<path d="${d}" fill="${c}"/>`).join("")}</g></svg>`;
}
// YouTube's own launcher icons (Original, and from 21.41 the alternative icons YouTube ships without showing them:
// analog, cake, metal, then from 21.47 fur, watercolor, classic and retro TV). In the app the page shows the real ones
// (MorpheApp.icon); here they are drawn after their names, on the 48-unit grid of a launcher icon.
const YT_PLAY = (x, y, w, h, body, tri, extra = "") => { const r = h * .28, cx = x + w * .5, cy = y + h * .5, t = h * .26; return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${body}" ${extra}/><path d="M${cx - t * .8} ${cy - t}v${t * 2}l${t * 1.75} ${-t}z" fill="${tri}"/>`; };
const YT_ICON_ART = {
  ORIGINAL: () => `<rect width="48" height="48" fill="#fff"/>${YT_PLAY(9, 14, 30, 21, "#ff0033", "#fff")}`,
  // analog: printed on warm paper, the ink a little off its place
  YOUTUBE_ICON1: () => `<rect width="48" height="48" fill="#efe4cf"/>${[9, 17, 31, 39].map(y => `<path d="M0 ${y}h48" stroke="#d9cbb0" stroke-width=".6"/>`).join("")}<rect x="10" y="15" width="30" height="21" rx="6" fill="#7a1f19" opacity=".35"/>${YT_PLAY(9, 14, 30, 21, "#c8352b", "#f6efe0")}`,
  // cake: a pink plate, icing running over the top of the red button, sprinkles
  YOUTUBE_ICON2: () => `<rect width="48" height="48" fill="#ffd3dd"/>${YT_PLAY(9, 14, 30, 21, "#e8414d", "#fff")}<path d="M9 19.5v-.5c0-2.8 2.3-5 5-5h20c2.8 0 5 2.2 5 5v.5c-1.6 0-1.6 2.6-3.2 2.6s-1.6-2-3.2-2-1.6 3.4-3.2 3.4-1.6-3-3.2-3-1.6 2.2-3.2 2.2-1.6-2.6-3.2-2.6-1.6 3-3.2 3-1.6-3.6-3.2-3.6z" fill="#fff8f0"/>${[[14, 17, "#4dc3ff"], [20, 16, "#ffd23f"], [27, 17.5, "#7bd389"], [33, 16.2, "#c38bff"]].map(([x, y, c]) => `<rect x="${x}" y="${y}" width="2.2" height=".9" rx=".45" fill="${c}" transform="rotate(-25 ${x} ${y})"/>`).join("")}`,
  // metal: a brushed silver button on a dark tile
  YOUTUBE_ICON3: () => { const id = "ym" + nextMarkN(); return `<defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f4f4f4"/><stop offset=".5" stop-color="#9c9c9c"/><stop offset=".55" stop-color="#bdbdbd"/><stop offset="1" stop-color="#e2e2e2"/></linearGradient></defs><rect width="48" height="48" fill="#1c1c1c"/>${YT_PLAY(9, 14, 30, 21, `url(#${id})`, "#c4161c", 'stroke="#6d6d6d" stroke-width=".8"')}`; },
  // fur: the button's edge is fluffy
  YOUTUBE_ICON4: () => `<rect width="48" height="48" fill="#fff"/><rect x="9" y="14" width="30" height="21" rx="6" fill="#ff2a3a" stroke="#ff2a3a" stroke-width="3.2" stroke-dasharray=".3 1.1" stroke-linecap="round"/><rect x="9.6" y="14.6" width="28.8" height="19.8" rx="5.6" fill="none" stroke="#ff6470" stroke-width="1.6" stroke-dasharray=".2 1.4" stroke-linecap="round"/>${YT_PLAY(10, 15, 28, 19, "#ff2a3a", "#fff")}`,
  // watercolor: soft washes of red bleeding past the button's edge
  YOUTUBE_ICON5: () => { const id = "yw" + nextMarkN(); return `<defs><radialGradient id="${id}" cx=".4" cy=".35" r=".8"><stop offset="0" stop-color="#ff8a8a"/><stop offset=".6" stop-color="#f0324a"/><stop offset="1" stop-color="#c8102e"/></radialGradient></defs><rect width="48" height="48" fill="#fbf8f2"/><ellipse cx="22" cy="25" rx="18" ry="13" fill="#ff9aa8" opacity=".35"/><ellipse cx="29" cy="22" rx="12" ry="10" fill="#ff5a6e" opacity=".25"/>${YT_PLAY(9, 14, 30, 21, `url(#${id})`, "#fff", 'opacity=".92"')}`; },
  // classic: the logo YouTube had before 2017, "You" beside "Tube" in a red box
  YOUTUBE_ICON6: () => `<rect width="48" height="48" fill="#fff"/><text x="5" y="28.5" font-family="Arial,Helvetica,sans-serif" font-weight="700" font-size="10" fill="#282828" letter-spacing="-.4">You</text><rect x="23.5" y="18.5" width="20" height="13" rx="3.8" fill="#e62117"/><text x="25.2" y="28.4" font-family="Arial,Helvetica,sans-serif" font-weight="700" font-size="8.6" fill="#fff" letter-spacing="-.3">Tube</text>`,
  // retro TV: an old red set with its antenna, the play button on the screen
  YOUTUBE_ICON7: () => `<rect width="48" height="48" fill="#ffe9b8"/><path d="M24 15L17 7.5M24 15l6-8" stroke="#3a3a3a" stroke-width="1.4" stroke-linecap="round"/><rect x="7" y="15" width="34" height="24" rx="6" fill="#ff0033"/><rect x="11" y="19" width="21" height="16" rx="4" fill="#1d1d1d"/><path d="M19.5 23.5v7l6-3.5z" fill="#fff"/><circle cx="36.5" cy="23" r="1.7" fill="#fff"/><circle cx="36.5" cy="29.5" r="1.7" fill="#ffd0d6"/><path d="M12 39l-1.5 3M36 39l1.5 3" stroke="#3a3a3a" stroke-width="1.4" stroke-linecap="round"/>`,
};
// The icon of an App icon choice, as a rounded tile of `size` px (the picker's 22% corners). In the app it is the
// app's own icon (MorpheApp.icon draws it the way Morphe's picker does), so YouTube's icons there are the real ones.
function appIconTile(val, size, cls = "") {
  const v = String(val || "ORIGINAL").toUpperCase(), box = `width:${size}px;height:${size}px;border-radius:${size * .22}px;overflow:hidden;flex:none;display:block;box-shadow:0 1px 2px rgba(0,0,0,.35)`;
  let src = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") src = String(MorpheApp.icon("app", v) || ""); } catch { /* an older app */ }
  if (src.startsWith("data:image/")) return `<img class="${cls}" data-icon="${v}" src="${src}" alt="" style="${box}">`;
  const art = v in MORPHE_ICON_BG ? morpheIconArt(v) : `<svg viewBox="0 0 48 48" style="width:100%;height:100%;display:block">${(YT_ICON_ART[v] || YT_ICON_ART.ORIGINAL)()}</svg>`;
  return `<span class="${cls}" data-icon="${v}" style="${box}">${art}</span>`;
}
// App icon and App name: the top of the home screen (the faded half phone, a bigger icon, the app once,
// not in the grid and the dock too), the app in the first row among a few others with its name under it.
// App icon: the other side's icon (or Original) is there first; then the launcher swaps it for this side's icon: the
// old one shrinks away and the new one springs up in its place.
// App name (Custom did nothing): the name under the icon changes to this side's. Custom is the name
// typed into the "App name" patch option while patching (BaseCustomBrandingPatch customName; the choice is only
// in Morphe's list when one was given, and Morphe has no field for it in the app): in the app the launcher's own
// label for it (MorpheApp.icon("label", value)), here a name typed in letter by letter.
const APP_TILE = 21, CUSTOM_NAME_SAMPLE = "MyTube";
function appNameOf(v) {
  const e = entriesFor("morphe_custom_branding_name"), last = e.length ? e[e.length - 1].value : null;
  let live = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") live = String(MorpheApp.icon("label", String(v)) || ""); } catch { /* an older app */ }
  if (live) return { name: live, custom: false };
  const hit = e.find(x => sameVal(x.value, v));
  if (hit && sameVal(hit.value, last) && /^custom$/i.test(hit.label)) return { name: CUSTOM_NAME_SAMPLE, custom: true };
  return { name: hit ? hit.label : "YouTube", custom: false };
}
// (cols: App name has three columns, so the names under the icons have more room and read larger)
function homeAppScreen(box, icon, name, cols = 4) {
  const app = (ic, label, cls = "") => `<span style="display:grid;justify-items:center;gap:3px;width:100%;min-width:0"><span style="position:relative;width:${APP_TILE}px;height:${APP_TILE}px">${ic}</span><span class="${cls}" style="position:relative;font-size:var(--anm-fs, 5.4px);line-height:1.3;color:#fff;white-space:var(--anm-ws, nowrap);text-align:center;max-width:100%;overflow:hidden;text-overflow:ellipsis;display:var(--anm-d, block);-webkit-box-orient:vertical;-webkit-line-clamp:2;overflow-wrap:anywhere;min-height:var(--anm-mh, 0);text-shadow:0 1px 1px rgba(0,0,0,.5)">${label}</span></span>`;
  const other7 = (n, c, label) => app(`<i data-part="" style="position:absolute;inset:0;border-radius:6px;background:${c};display:grid;place-items:center;box-shadow:0 1px 2px rgba(0,0,0,.35)">${ico7(n, 12)}</i>`, label);
  const mine = `<span class="aic7" style="position:absolute;inset:0">${appIconTile(icon, APP_TILE, "old7")}</span>`;
  const others = [["image", "#ea4335", "Photos"], ["music", "#f29900", "Music"], ["clock", "#5f6368", "Clock"], ["search", "#9334e6", "Search"], ["gear", "#80868b", "Settings"], ["bookmark", "#00897b", "Notes"], ["chat", "#1a73e8", "Chat"]].map(o => other7(...o));
  const cells = cols === 3 ? [others[0], app(mine, esc(name), "anm7"), ...others.slice(1, 6)] : [others[0], others[1], app(mine, esc(name), "anm7"), ...others.slice(2)];
  // three columns: the names may take two lines, centred, as a launcher wraps a long app name, and the grid uses the
  // whole width ("YouTube" read cut off in the second column, YouTube Morphe more so)
  // (every name keeps room for two lines and sits at the top of it, so a name that changes length moves no icon)
  const big = cols === 3 ? "--anm-fs:6.2px;--anm-ws:normal;--anm-d:-webkit-box;--anm-mh:2.6em;align-items:start;" : "";
  const side = cols === 3 ? 1 : 3;
  const grid = `<div style="position:absolute;left:${side}px;right:${side}px;top:46px;display:grid;grid-template-columns:repeat(${cols},minmax(0,1fr));justify-items:center;row-gap:8px;${big}">${cells.join("")}</div>`;
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7({ grid, app: hsTile("phone7", "#34a853") })}</div>`);
  return box.querySelector(".dev");
}
function appIconStory(box, v, other) {
  const was = other != null && !sameVal(other, v) ? String(other) : String(v) === "ORIGINAL" ? "LIGHT" : "ORIGINAL";
  // three columns, as App name has (App icon: "3 columns of icons instead of 4?")
  const dev = homeAppScreen(box, was, appNameOf(V("morphe_custom_branding_name")).name, 3);
  if (was === String(v)) return "";
  at(650, () => dev.querySelectorAll(".aic7").forEach(host => {
    const old = host.querySelector(".old7"), size = old.offsetWidth;
    host.insertAdjacentHTML("beforeend", appIconTile(v, size, "new7"));
    const nu = host.lastElementChild; nu.style.position = old.style.position = "absolute"; nu.style.left = nu.style.top = old.style.left = old.style.top = "0";
    old.animate([{ transform: "none", opacity: 1 }, { transform: "scale(.55)", opacity: 0 }], { duration: 200 * scStretch, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" });
    nu.animate([{ transform: "scale(.55)", opacity: 0 }, { transform: "scale(.55)", opacity: 0, offset: .3 }, { transform: "scale(1.08)", opacity: 1, offset: .75 }, { transform: "none", opacity: 1 }], { duration: 520 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "backwards" });
  }));
  return "";
}
function appNameStory(box, v, other) {
  const d = defaults.morphe_custom_branding_name ?? 1, was = other != null && !sameVal(other, v) ? other : sameVal(v, d) ? 2 : d;
  const from = appNameOf(was).name, to = appNameOf(v);
  const dev = homeAppScreen(box, V("morphe_custom_branding_icon") || "ORIGINAL", from, 3);
  const label = dev.querySelector(".anm7");
  if (from === to.name && !to.custom) return "";
  at(650, () => {
    label.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "translateY(-3px)" }], { duration: 160 * scStretch, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" });
  });
  if (!to.custom) {
    at(820, () => { label.getAnimations().forEach(a => a.cancel()); label.textContent = to.name; label.animate([{ opacity: 0, transform: "translateY(3px)" }, { opacity: 1, transform: "none" }], { duration: 220 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)" }); });
    return "";
  }
  // Custom: the name is typed in, a letter at a time, behind a caret that blinks out once it is done
  at(820, () => { label.textContent = ""; label.getAnimations().forEach(a => a.cancel()); label.insertAdjacentHTML("beforeend", `<b class="anc7" style="display:inline-block;width:.6px;height:6px;margin-left:.4px;vertical-align:-1px;background:#fff"></b>`); });
  [...to.name].forEach((ch, i) => at(900 + i * 70 * scStretch, () => { const c = label.querySelector(".anc7"); if (c) c.insertAdjacentText("beforebegin", ch); }));
  at(900 + to.name.length * 70 * scStretch + 380, () => { const c = label.querySelector(".anc7"); if (c) c.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 160, fill: "forwards" }); });
  return "";
}
scen("look", "custom_branding_name", (box, v, other) => appNameStory(box, v, other));
scen("look", "custom_branding_icon", (box, v, other) => appIconStory(box, v, other));
// Notification icon (NotificationIconListPreference): the small white glyph of YouTube's notifications, in the status
// bar beside the clock and in the notification's header. Match app icon takes the glyph of the App icon's style (the
// Morphe icons have one; Original and YouTube's other icons keep YouTube's), Original is YouTube's play button,
// Morphe the mark, Morphe play the play mark, Custom the user's own glyph (drawn as Morphe's placeholder, the mark).
const NOTIF_GLYPH = {
  ORIGINAL: `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" fill-rule="evenodd" d="M6 5h12a5 5 0 0 1 5 5v4a5 5 0 0 1-5 5H6a5 5 0 0 1-5-5v-4a5 5 0 0 1 5-5zm3.6 3.6v6.8l6-3.4z"/></svg>`,
  MARK: `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M3.79688,2.5C1.63503,2.5,1,4.0832,1,5.0332L1,8.45313L1,19.0938C1.06358,20.4237,2.20771,21.5,3.54297,21.5C4.87823,21.5,6.02235,20.4237,6.08594,19.0938L6.08594,10.543C7.86628,12.5696,8.88439,16.053,12,16.1797C15.052,16.053,16.2609,12.633,17.9141,10.543C17.9141,10.543,20.7746,5.85656,23,5.47656C23,3.70323,22.3014,2.5,20.2031,2.5C18.0413,2.5,16.5145,5.66721,15.4336,7.06055C14.3527,8.45388,13.8439,9.97266,12,9.97266C10.1561,9.97266,9.58375,8.39055,8.56641,7.06055C7.48548,5.66721,5.95872,2.5,3.79688,2.5ZM22.7793,7.08008C21.6973,7.04724,18.2658,11.3755,17.9141,13.7109L17.9141,19.0938C17.9777,20.4237,19.1218,21.5,20.457,21.5C21.7923,21.5,22.9364,20.4237,23,19.0938L23,7.1875C22.9454,7.11823,22.871,7.08286,22.7793,7.08008Z"/></svg>`,
  PLAY: `<svg viewBox="0 0 512 512" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M334.855,174.926L76,422.681c0,25.61 29.561,41.617 53.209,28.812l100.722,-54.539 104.925,-59.924 83.012,-49.939c11.3,-6.798 18.132,-18.522 18.132,-31.112c0,-12.59 -6.833,-24.314 -18.132,-31.111zM176.972,86.326L129.209,60.463C110.522,50.463 86.723,58.242 78.71,76.968c-0.386,1.206 -0.766,2.414 -1.084,3.656c-0.825,2.552 -1.321,5.187 -1.476,7.85C76.101,88.854 76.043,89.231 76,89.612V422.344c1.482,19.077 13.522,33.208 34.674,33.607c32.374,0 67.217,-47.306 67.217,-66.864V97.312c0,-3.761 -0.337,-7.425 -0.92,-10.986zM436,255.978c0,-12.59 -6.833,-24.314 -18.132,-31.111l-83.013,-49.94C300.383,154.188 265.399,134.208 229.931,115.002L129.209,60.463C104.297,47.273 77.123,65.241 76,89.274l258.855,247.756 83.013,-49.94c11.299,-6.798 18.132,-18.522 18.132,-31.112z"/></svg>`,
};
// which glyph a Notification icon choice shows (Match app icon follows the App icon, as the picker resolves it)
function notifGlyphOf(val) {
  let v = String(val || "FOLLOW").toUpperCase();
  if (v === "FOLLOW") { const a = String(V("morphe_custom_branding_icon") || "ORIGINAL").toUpperCase(); v = a in MORPHE_ICON_BG ? a : "ORIGINAL"; }
  return v;
}
function notifGlyph(val, size) {
  const v = notifGlyphOf(val), box = `width:${size}px;height:${size}px;display:block;flex:none;color:#fff`;
  let src = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") src = String(MorpheApp.icon("notif", v) || ""); } catch { /* an older app */ }
  if (src.startsWith("data:image/")) return `<img class="ng7" data-glyph="${v}" src="${src}" alt="" style="${box}">`;
  return `<span class="ng7" data-glyph="${v}" style="${box}">${v === "ORIGINAL" ? NOTIF_GLYPH.ORIGINAL : /^PLAY/.test(v) ? NOTIF_GLYPH.PLAY : NOTIF_GLYPH.MARK}</span>`;
}
// A new video's notification comes in: its glyph pops up in the status bar beside the clock, then a swipe down from the
// top opens the shade, where the notification shows the same glyph in its header.
scen("look", "custom_branding_notification_icon", (box, v) => {
  box.innerHTML = device("port", `<div class="hs7" style="position:absolute;inset:0">${homeScreen7()}</div>
    <span class="sbn7" style="position:absolute;left:19px;top:3px;opacity:0;z-index:3">${notifGlyph(v, 5)}</span>
    <div class="sh7n" style="position:absolute;inset:0;z-index:4;background:rgba(20,22,30,.94);transform:translateY(-100%);padding:16px 5px 0;box-sizing:border-box">
      <div style="font-size:9px;color:#fff;font-weight:300;margin-bottom:6px">9:41</div>
      <div style="background:#2a2d36;border-radius:7px;padding:5px;display:grid;gap:3px;color:#e8e8e8">
        <div style="display:flex;gap:3px;align-items:center;font-size:4.6px;color:#bbb">${notifGlyph(v, 6)}<span>YouTube · now</span></div>
        <div style="display:flex;gap:4px;align-items:center"><span style="display:grid;gap:1px;flex:1;min-width:0"><b style="font-size:5.6px;font-weight:600">Fjord &amp; Timber uploaded</b><span style="font-size:5px;color:#bbb;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin</span></span><i style="width:22px;height:13px;border-radius:2px;background:${ART[4]};flex:none"></i></div>
      </div></div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
  at(300, () => dev.querySelector(".sbn7").animate([{ opacity: 0, transform: "scale(.3)" }, { opacity: 1, transform: "scale(1.25)", offset: .6 }, { opacity: 1, transform: "none" }], { duration: 380 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  at(900, () => fingerTo(f, W * .5, 4));
  at(1150, () => fingerTo(f, W * .5, H * .45, 190 * scStretch));
  // (the shade opens in half the time it took, 420 ms, with the finger pulling it)
  at(1150, () => dev.querySelector(".sh7n").animate([{ transform: "translateY(-100%)" }, { transform: "none" }], { duration: 210 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  at(1650, () => f.classList.remove("show"));
  return "";
});
// Ungroup notifications (UngroupNotificationsPatch flattens YouTube's inbox response): in YouTube's Notifications
// screen, a channel's uploads that YouTube puts together as one row ("uploaded 3 videos", the thumbnails stacked) come
// one row a video. The bell is tapped on the feed and the screen opens.
scen("look", "ungroup_notifications", (box, on) => {
  const vids = [[4, "Building a tiny cabin", "2 hours ago"], [5, "Stove install, part 1", "5 hours ago"], [6, "Cabin roof in the rain", "8 hours ago"]];
  const note = (av, text, when, thumb, d) => `<div class="nr7" style="display:flex;gap:4px;align-items:center;opacity:0;transform:translateY(4px);transition:opacity .22s ${d}ms,transform .3s var(--ease) ${d}ms"><i style="width:3px;height:3px;border-radius:50%;background:#3ea6ff;flex:none"></i><span style="width:9px;height:9px;border-radius:50%;background:${AV[av]};flex:none"></span><span style="display:grid;gap:1px;flex:1;min-width:0;font-size:5.6px;line-height:1.25"><span style="display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${text}</span><span style="font-size:4.8px;color:#aaa">${when}</span></span>${thumb}</div>`;
  const th = (a, x = 0) => `<i style="position:absolute;left:${x}px;top:${x}px;width:18px;height:10px;border-radius:2px;background:${ART[a]};box-shadow:0 0 0 .6px #0f0f0f"></i>`;
  const rows = on ? vids.map(([a, t, w], i) => note(0, `Fjord &amp; Timber uploaded: ${t}`, w, `<span style="position:relative;width:18px;height:10px;flex:none">${th(a)}</span>`, 120 + i * 70)).join("")
    : note(0, "Fjord &amp; Timber uploaded 3 videos: Building a tiny cabin and more", "2 hours ago", `<span style="position:relative;width:22px;height:14px;flex:none">${th(6, 4)}${th(5, 2)}${th(4, 0)}</span>`, 120);
  // (the bell is the story's own button: it stays whatever the settings do to the top bar, kit-more.js barNow)
  box.innerHTML = device("port", pageRows(top7("YouTube", ["cast", `<span class="nb7" style="display:contents">${ico7("bell")}</span>`, "search"]) + big7(2, "Night train to Bodø") + big7(3, "Pocket Science: magnets"))
    + `<div class="ntf7" style="position:absolute;inset:0;z-index:3;opacity:0;transform:translateX(14px)">${pageRows(top7("Notifications", ["cast", "search"]) + `<b style="font-size:6px;color:#f1f1f1">Important</b>` + rows + note(1, "Pocket Science is live: Magnets at home", "Yesterday", `<span style="position:relative;width:18px;height:10px;flex:none">${th(3)}</span>`, on ? 360 : 200) + note(2, "Midnight Tapes premieres Friday", "2 days ago", `<span style="position:relative;width:18px;height:10px;flex:none">${th(7)}</span>`, on ? 430 : 270))}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth;
  const bell = dev.querySelector(".nb7 svg"), [bx, by] = midOf(dev, bell);
  at(150, () => fingerTo(f, bx, by + 3));
  at(450, () => tapF(f));
  at(620, () => {
    f.classList.remove("show");
    const n = dev.querySelector(".ntf7"); n.animate([{ opacity: 0, transform: "translateX(14px)" }, { opacity: 1, transform: "none" }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
    requestAnimationFrame(() => requestAnimationFrame(() => n.querySelectorAll(".nr7").forEach(r => { r.style.opacity = "1"; r.style.transform = "none"; })));
  });
  return "";
});
// Force animations (ForceAnimationsPatch): YouTube asks its server whether to play each kind of animation, and a
// phone the server turns them off for jumps between the player's states. Always on plays them, Always off skips
// them, Default leaves it to the server (which plays them on most phones). A video is opened from the feed (the
// thumbnail grows into the player), then the player is swiped down into the miniplayer.
scen("look", "force_animations", (box, v) => {
  const anim = String(v) !== "ALWAYS_OFF";
  box.innerHTML = device("port", pageRows(feed7(big7(2, "Night train to Bodø") + big7(4, "Building a tiny cabin")))
    + `<div class="wt7" style="position:absolute;inset:0;z-index:3;background:#0f0f0f;opacity:0;pointer-events:none">${pageRows(player7(2) + `<b style="font-size:7px;color:#f1f1f1">Night train to Bodø</b>` + next7(4, "Building a tiny cabin") + next7(5, "Stove install, part 1"))}</div>
    <div class="mp7" style="position:absolute;left:0;right:0;bottom:0;height:16px;z-index:4;background:#212121;display:flex;gap:4px;align-items:center;opacity:0"><i style="width:28px;height:16px;background:${ART[2]};flex:none"></i><span style="font-size:5.6px;color:#f1f1f1;flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Night train to Bodø</span>${ico7("pause", 7)}${ico7("close", 7)}</div>`);
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
  const th = dev.querySelector(".th7"), wt = dev.querySelector(".wt7"), mp = dev.querySelector(".mp7"), [tx, ty] = midOf(dev, th);
  const T = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  at(150, () => fingerTo(f, tx, ty));
  at(450, () => tapF(f));
  at(600, () => {
    f.classList.remove("show");
    if (!anim) { wt.style.opacity = "1"; return; } // the player is just there
    const r = th.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / dev.offsetWidth;
    const top = (r.top - d.top) / k - dev.clientTop, bottom = H - ((r.bottom - d.top) / k - dev.clientTop);
    wt.animate([{ opacity: 1, clipPath: `inset(${top}px 6px ${bottom}px 6px round 3px)` }, { opacity: 1, clipPath: "inset(0 0 0 0 round 0)" }], T(380));
  });
  at(1250, () => fingerTo(f, W * .5, 18));
  at(1450, () => fingerTo(f, W * .5, H * .8, 320 * scStretch));
  at(1500, () => {
    if (!anim) { wt.style.opacity = "0"; mp.style.opacity = "1"; return; } // and jumps to the miniplayer
    wt.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: `translateY(${H * .6}px) scale(.4)` }], T(360));
    mp.animate([{ opacity: 0, transform: "translateY(8px)" }, { opacity: 1, transform: "none" }], { ...T(260), delay: 180 * scStretch });
  });
  at(1850, () => f.classList.remove("show"));
  return "";
});
// Ghost mode's quick controls (GhostHistoryDialog.showQuickMenu), opened by holding its top bar toggle or player button
function ghostQuick7(state = "Off") {
  const card = (ic, t, sub) => `<div style="display:flex;gap:5px;align-items:center;padding:4px;border-radius:5px;background:#333">${ico7(ic, 10)}<div style="min-width:0"><b style="font-size:6.5px">${t}</b><div style="color:#aaa;font-size:5.5px">${sub}</div></div></div>`;
  return `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div><div class="dlg7" data-part="" style="${DLG7_BOX};top:18%"><b style="font-size:7.5px">Ghost mode</b>${card("ghost", "Ghost mode active · " + state, "Tap to toggle Ghost mode")}${card("timer", "Timed Ghost mode", "Tap to choose duration")}<div style="display:flex;justify-content:space-between;color:#3ea6ff;font-size:6.5px"><span>All settings</span><span>Close</span></div></div>`;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ghostQuick7 };
expose({ MORPHE_PLAY: () => MORPHE_PLAY, MORPHE_ICON_BG: () => MORPHE_ICON_BG, morpheIconArt: () => morpheIconArt,
  YT_PLAY: () => YT_PLAY, YT_ICON_ART: () => YT_ICON_ART, appIconTile: () => appIconTile, APP_TILE: () => APP_TILE,
  CUSTOM_NAME_SAMPLE: () => CUSTOM_NAME_SAMPLE, appNameOf: () => appNameOf, homeAppScreen: () => homeAppScreen,
  appIconStory: () => appIconStory, appNameStory: () => appNameStory, NOTIF_GLYPH: () => NOTIF_GLYPH,
  notifGlyphOf: () => notifGlyphOf, notifGlyph: () => notifGlyph, ghostQuick7: () => ghostQuick7 },
  { morpheIconArt: v => (morpheIconArt = v), appIconTile: v => (appIconTile = v), appNameOf: v => (appNameOf = v),
  homeAppScreen: v => (homeAppScreen = v), appIconStory: v => (appIconStory = v), appNameStory: v => (appNameStory = v),
  notifGlyphOf: v => (notifGlyphOf = v), notifGlyph: v => (notifGlyph = v), ghostQuick7: v => (ghostQuick7 = v) });
