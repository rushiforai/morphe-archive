"use strict";
// Stories: Shorts player extras.
import "./swipe-overlay.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { P, I, esc, def, selected, V, C } from "../core.js";
import { SHORTS_ICON_STYLES } from "../iconstyles.js";
import { SCENES, SCENE_SEL } from "../scenes/shared.js";

// ------------------------------------------------------------------ shorts player extras
SCENES.shorts = (base => () => {
  let html = base();
  // Drawn from ShortsFilter: the paused overlay is "lens_paused_state" / "shorts_paused_state", the buttons
  // YouTube lays over a paused Short (Google Lens search, Remix); it shows only while paused, so its demo
  // pauses the Short. 'Save music' (bookmark icon), 'New posts' (box pencil) and Upcoming (bell) are
  // suggested actions ("suggested_action"): pills in the row above the channel, like Shop or Use sound.
  // The gesture hints are the hold-for-2x tips YouTube inflates over a Short (ViewStubs reel_speedmaster_edu and
  // speedmaster_indicator_chip, ShortsFilter.hideGestureHints, YouTube 21.17+), not a "Swipe up" tip.
  const chip = (k, icon, t) => C(k, `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${icon ? I(icon) + " " : ""}${t}</span>`);
  const paused = C("hide_shorts_paused_overlay_buttons", `<div style="display:flex;gap:10px">${[["search", "Search"], ["remix", "Remix"]].map(([ic, t]) => `<span class="chip" style="height:30px;background:rgba(0,0,0,.55)">${I(ic)} ${t}</span>`).join("")}</div>`, { style: "position:absolute;left:50%;top:39%;translate:-50% 0;z-index:3" });
  const top = `<div style="position:absolute;left:10px;top:8px;display:flex;gap:6px;align-items:center">
    ${C("hide_shorts_auto_dubbed_label", `<span class="chip" style="height:22px;font-size:10.5px;background:rgba(0,0,0,.5)">Auto-dubbed</span>`, { tag: "span" })}</div>`;
  const hint = C("hide_shorts_gesture_hints", `<div class="toastin shint7" style="position:static;transform:none">${I("speed")}Press and hold for 2x speed</div>`, { style: "position:absolute;left:50%;top:16%;translate:-50% 0;z-index:3" });
  const sugg = chip("hide_shorts_save_sound_button", "bookmark", "Save music") + chip("hide_shorts_new_posts_button", "pencil", "New posts") + chip("hide_shorts_upcoming_button", "bell", "Upcoming");
  html = html.replace(/(<div style="display:flex;flex-wrap:wrap;gap:6px">)/, `$1${sugg}`);
  return html.replace('<div id="heart"', paused + top + hint + '<div id="heart"');
})(SCENES.shorts);
// Autoplay in the Shorts menu (ShortsAutoplayPatch.addFlyoutButton): "Autoplay Shorts · On/Off" after Playback speed,
// its words following Autoplay Shorts; a tap flips Autoplay Shorts and toasts it.
// Shorts "more" menu: picking one of its settings opens the sheet, as on the phone. Drawn from FlyoutUtils
// (addShortsPlayerFlyoutButtons): Morphe adds its items at the top of the menu, Playback speed then Download,
// then a divider, above the app's own items. Download used to be a separate comparison with another menu
// drawing ("animated differently"); it is the same menu, so it opens the same sheet.
// The sheet slides up only when it opens: moving between its settings, or any redraw while it is open,
// keeps it in place (it restarted the opening animation on every pick).
const SHORTS_SHEET = new Set(["morphe_hide_shorts_flyout_audio_track", "morphe_hide_shorts_flyout_captions", "morphe_shorts_playback_speed_flyout_button", "morphe_shorts_download_flyout_button", "morphe_shorts_autoplay_flyout_button"]);
SCENE_SEL.shorts = (k, prev) => SHORTS_SHEET.has(k) || SHORTS_SHEET.has(prev);
SCENES.shorts = (base => () => {
  // "Shorts icon style" (it did nothing): the buttons on the right draw the real icons of the
  // chosen set, from the patch's own drawables (shortsicons, iconstyles.js SHORTS_ICON_STYLES)
  const sty = V("morphe_shorts_icon_style") || "AUTO", set = typeof SHORTS_ICON_STYLES !== "undefined" && SHORTS_ICON_STYLES[sty];
  let html = base().replace('id="shortsStage"', `id="shortsStage" data-icons="${esc(sty)}"`);
  if (set) for (const [n, [vb, svg]] of Object.entries(set)) if (P[n]) html = html.split(`<svg class="ico" viewBox="0 0 24 24" ><path d="${P[n]}"/></svg>`).join(`<svg class="ico sty" viewBox="${vb}">${svg}</svg>`);
  if (!SHORTS_SHEET.has(selected)) return html;
  const open = !!document.querySelector("#stage #shortsStage .shsheet");
  const row = (k, icon, t) => { const r = `<div style="display:flex;align-items:center;gap:16px;padding:11px 18px">${I(icon)}<span style="font-size:14px">${t}</span></div>`; return k ? C(k, r, { blk: 1 }) : r; };
  const sheet = `<div class="shscrim" style="position:absolute;inset:0;background:rgba(0,0,0,.45);z-index:25${open ? "" : ";animation:ghostin .25s var(--ease)"}"></div>
    <div class="shsheet" style="position:absolute;left:0;right:0;bottom:0;z-index:26;background:#212121;border-radius:14px 14px 0 0;padding:6px 0 10px${open ? "" : ";animation:sheetup .28s var(--ease)"}">
      <div style="width:36px;height:4px;border-radius:2px;background:#555;margin:2px auto 6px"></div>
      ${row("shorts_playback_speed_flyout_button", "speed", "Playback speed")}${row("shorts_autoplay_flyout_button", "plist", `Autoplay Shorts · ${V("morphe_shorts_autoplay") ? "On" : "Off"}`)}${row("shorts_download_flyout_button", "dl", "Download")}
      <div style="height:1px;background:#3a3a3a;margin:4px 0"></div>
      ${row(null, "tune", "Quality")}${row("hide_shorts_flyout_captions", "cc", "Captions")}${row("hide_shorts_flyout_audio_track", "music", "Audio track")}
      ${row(null, "info", "Description")}${row(null, "flag", "Report")}${row(null, "help", "Send feedback")}
    </div>`;
  return html.replace('<div class="finger" id="finger"></div>', sheet + '<div class="finger" id="finger"></div>');
})(SCENES.shorts);
def("shorts", "vis", "hide_shorts_flyout_audio_track hide_shorts_flyout_captions shorts_playback_speed_flyout_button shorts_download_flyout_button shorts_autoplay_flyout_button");
def("shorts", "vis", "shorts_clear_screen_button shorts_download_action_button");
def("shorts", "style", "hide_shorts_action_button_labels");
def("shorts", "style", "shorts_icon_style");
def("shorts", "vis", "hide_shorts_paused_overlay_buttons hide_shorts_save_sound_button hide_shorts_new_posts_button hide_shorts_upcoming_button hide_shorts_auto_dubbed_label hide_shorts_gesture_hints");
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ SHORTS_SHEET: () => SHORTS_SHEET });
