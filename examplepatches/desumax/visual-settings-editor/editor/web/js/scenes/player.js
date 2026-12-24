"use strict";
// The player screens: player controls, end screen, seekbar and gestures, watch page, fullscreen.
import "./shared.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, VIDEOS, thumb, av, PLAYER_BUTTONS, mode, selected, slid, V, shown, C, pb } from "../core.js";
import { SCENES, SCENE_SEL, SCENE_ABSENT, sharedTime, sharedSeek, videoFrame, playerAdd,
  PLAYER_SCRIM } from "./shared.js";
import { trayOpen } from "./sections.js";
import { availOk } from "../stories/version.js";
import { PARENT_OF } from "../stories/members.js";

SCENES.player = () => {
  const add = playerAdd || {};
  // As in HidePlayerOverlayButtonsPatch: Control buttons background opacity is the alpha of the round
  // background behind each control button and of the time pill (30 = YouTube's own), and Hide control
  // buttons background removes those backgrounds. Player overlay opacity is the alpha of the dark scrim
  // over the video (CustomPlayerOverlayOpacityPatch), not of the buttons (correctness pass).
  const bgHidden = !!V("morphe_hide_player_control_buttons_background");
  const shade = bgHidden ? 0 : slid("morphe_player_control_buttons_background_opacity") / 100;
  const op = slid("morphe_player_overlay_opacity") / 100;
  // "Show resolution on Quality button": 1080 instead of the FHD label
  const qual = `<span class="badge-txt">${V("morphe_video_quality_dialog_button_resolution") ? "1080" : "FHD"}</span>`;
  // Morphe's overlay buttons (core.js PLAYER_BUTTONS), each with what it shows: its icon, or its text
  const text = { video_quality_dialog_button: qual, video_delay_button_overlay: `<span class="badge-txt">${esc(String(V("morphe_video_delay") ?? 0))}</span>` };
  const list = PLAYER_BUTTONS.map(b => [b.key, b.icon === null ? text[b.key] : I(b.icon), b]);
  const btn = ([k, ic, b], extra = "") => C(k, `<div class="pbtn" style="width:32px;height:32px">${ic}</div>`, { cls: extra, ...(b.also ? { also: b.also } : {}) });
  const top = ([, , b]) => b.row === "top";
  // (Ghost mode's button is there only while Ghost mode is on: not offered in the tray without it)
  const can = k => k !== "ghost_play_player_button" || !!V("morphe_ghost_play_enabled"), has = k => can(k) && shown("morphe_" + k);
  const on = list.filter(([k]) => has(k) || can(k) && (mode === "mod" && (selected === "morphe_" + k || PARENT_OF[selected] === "morphe_" + k) && !trayOpen));
  const off = list.filter(([k]) => can(k) && !has(k));
  const pill = off.length && mode === "mod" && !playerAdd
    ? `<button class="traypill" data-tray aria-expanded="${trayOpen}" title="Buttons that are off">${I(trayOpen ? "close" : "plus")}<span>${off.length}</span></button>` : "";
  const tray = trayOpen && off.length && mode === "mod" && !playerAdd
    ? `<div class="tray" role="group" aria-label="Buttons that are off"><div class="trayhead">Off · tap to preview, hold to add</div><div class="trayrow">${off.map(b => btn(b, "intray")).join("")}</div></div>` : "";
  return `<div class="video">
    ${videoFrame(0)}
    <div class="pscrim" style="position:absolute;inset:0;background:rgba(0,0,0,${(PLAYER_SCRIM * op).toFixed(3)});pointer-events:none"></div>
    ${C("hide_player_control_buttons_background", "", { also: "player_control_buttons_background_opacity player_overlay_opacity", cls: "shade", style: "position:absolute;inset:0" })}
    <div class="ctrls" style="position:absolute;inset:0;--pbg:rgba(0,0,0,${shade.toFixed(2)});pointer-events:none">
      <div style="position:absolute;left:6px;top:6px">${pb("hide_collapse_button", I("down"))}</div>
      <div style="position:absolute;right:6px;top:6px;display:flex;gap:2px;align-items:center">
        ${add.topButtons || ""}${on.filter(top).map(b => btn(b)).join("")}
        ${C("hide_autoplay_button", `<div class="pbtn nobg" style="width:48px"><div class="toggle-auto">${I("play")}</div></div>`)}
        ${pb("hide_captions_button", I("cc"))}${pb("hide_cast_button", I("cast"))}${pb("hide_settings_button", I("gear"))}
      </div>
      <div style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);display:flex;gap:28px;align-items:center">
        ${pb("hide_player_previous_next_buttons", I("prev"))}
        <div class="pbtn bigbtn">${I("pause")}</div>
        ${pb("hide_player_previous_next_buttons", I("next"))}
      </div>
      <div style="position:absolute;right:6px;bottom:18px;display:flex;gap:2px;max-width:340px;align-items:center">${pill}${add.buttons || ""}${on.filter(b => !top(b)).map(b => btn(b)).join("")}${pb("hide_fullscreen_button", I("full"))}</div>
      ${sharedTime(add.time || "3:12 / 18:42", "left:12px;bottom:24px")}
      ${sharedSeek(`<div class="buf" style="width:40%"></div>${add.segs || ""}<div class="played" style="width:17%"></div><div class="knob" style="left:17%"></div>`, "left:12px;right:12px;bottom:10px")}
    </div>
    ${add.over || ""}
    ${tray}
  </div>`;
};
const CUSTOM_KEYS = new Set(PLAYER_BUTTONS.map(b => "morphe_" + b.key));
// a selected button that is off, or a sub-option of one (Swap Save and Queue, Show resolution), is drawn in place
// (the scene's selected and PARENT_OF[selected] above)
{
  const cust = x => !!x && [x, PARENT_OF[x]].some(y => y && CUSTOM_KEYS.has(y));
  SCENE_SEL.player = (k, prev) => mode === "mod" && (cust(k) || cust(prev));
}

// the two cards of the end screen's corner: selecting one shows it (selected in the scene below)
const ENDSCREEN_SEL = new Set(["morphe_hide_autoplay_preview", "morphe_hide_end_screen_suggested_video"]);
SCENE_SEL.endscreen = (k, prev) => ENDSCREEN_SEL.has(k) || ENDSCREEN_SEL.has(prev);
SCENE_ABSENT.endscreen = k => k === "morphe_hide_end_screen_suggested_video" ? "Appears only while YouTube's own Autoplay next video is off."
  : k === "morphe_hide_autoplay_preview" ? "Appears only when autoplay is on." : "";
SCENES.endscreen = () => {
  // YouTube's own Autoplay next video decides it (HideEndScreenSuggestedVideoPatch reads YouTube's autoplay check): on,
  // the Up next card; off, the suggested video (version.js YT_APP; Morphe's Autoplay control is another thing)
  const ytAuto = !availOk("morphe_hide_end_screen_suggested_video");
  const card = (i) => `<div style="display:flex;gap:6px;align-items:center;background:rgba(0,0,0,.55);border-radius:6px;padding:4px;width:150px">${thumb(i, "width:64px;flex:none;border-radius:4px")}<div class="t2" style="color:#fff;font-size:10.5px;line-height:1.25">${esc(VIDEOS[i].t.slice(0, 38))}…</div></div>`;
  const upnext = (selected === "morphe_hide_autoplay_preview" || (ytAuto && selected !== "morphe_hide_end_screen_suggested_video"))
    ? C("hide_autoplay_preview", `<div style="width:124px;background:rgba(0,0,0,.6);border-radius:8px;padding:6px">
        <div style="font-size:10px;color:#ddd;margin-bottom:4px">Up next in <b style="color:#fff" class="cd">5</b></div>${thumb(3, "border-radius:6px")}
        <div style="font-size:10.5px;margin-top:4px;line-height:1.25">${esc(VIDEOS[3].t)}</div>
        <div style="display:flex;gap:6px;margin-top:6px"><span class="chip" style="height:22px;font-size:10.5px;padding:0 8px">Cancel</span><span class="chip" style="height:22px;font-size:10.5px;padding:0 8px;background:#fff;color:#000">Play now</span></div></div>`, { cls: "upnext" })
    : C("hide_end_screen_suggested_video", `<div style="width:124px;background:rgba(0,0,0,.6);border-radius:8px;padding:6px">
        <div style="font-size:10px;color:#ddd;margin-bottom:4px">You may also like</div>${thumb(5, "border-radius:6px")}
        <div style="font-size:10.5px;margin-top:4px;line-height:1.25">${esc(VIDEOS[5].t)}</div></div>`);
  return `<div class="video">
    ${videoFrame(1)}<div class="scrim" style="background:rgba(0,0,0,.35)"></div>
    <div style="position:absolute;left:8px;top:8px">${C("hide_end_screen_store_banner", `<div class="chip" style="height:24px;font-size:11px;background:rgba(0,0,0,.65)">${I("shop")} Official store · 4 items</div>`)}</div>
    <div style="position:absolute;right:8px;top:8px">${C("hide_info_cards", `<div class="pbtn" style="width:28px;height:28px;background:rgba(0,0,0,.5)">${I("info")}</div>`)}</div>
    <div style="position:absolute;left:10px;top:44px">${C("hide_end_screen_cards", `<div style="display:grid;gap:6px">${card(1)}${card(2)}</div>`)}</div>
    <div style="position:absolute;right:46px;top:30px">${upnext}</div>
    <div style="position:absolute;right:10px;bottom:12px">${C("hide_channel_watermark", `<div style="opacity:.8">${av(2, 26)}</div>`)}</div>
    ${sharedSeek(`<div class="played" style="width:100%"></div>`, "left:12px;right:12px;bottom:4px")}
  </div>`;
};

SCENES.seekbar = () => {
  const custom = V("morphe_seekbar_custom_color");
  const c1 = custom ? V("morphe_seekbar_custom_color_primary") : "#ff0033";
  const c2 = custom ? V("morphe_seekbar_custom_color_accent") : "#ff0033";
  const seekStyle = custom ? `--seek-1:${c1};` : "";
  return `<div class="video" style="${seekStyle}">
    ${videoFrame(3)}<div class="scrim" style="opacity:.35"></div>
    <div style="position:absolute;left:50%;top:38px;transform:translateX(-50%)">${C("hide_player_gesture_hints", `<div class="toastin" style="position:static;transform:none">Pull up for precise seeking</div>`)}</div>
    <div class="pbtn bigbtn" style="position:absolute;left:50%;top:44%;transform:translate(-50%,-50%);background:rgba(0,0,0,.3)">${I("play")}</div>
    <div id="thumbBubble" style="position:absolute;left:calc(12px + 0.42 * (100% - 24px));bottom:40px;transform:translateX(-50%)">${C("seekbar_thumbnail_preview", `<div style="width:96px">${thumb(4, "border-radius:4px;border:2px solid #fff")}<div class="time" style="text-align:center;margin-top:2px">7:51</div></div>`)}</div>
    ${sharedTime("3:12 / 18:42", "left:12px;bottom:30px")}
    ${C("hide_seekbar", `<div class="seek" id="seek" style="position:relative;left:0;right:0;height:4px;${custom ? `background:linear-gradient(90deg,rgba(255,255,255,.3),rgba(255,255,255,.3))` : ""}">
        <div class="buf" style="width:55%"></div><div class="played" id="played" style="width:17%;${custom ? `background:linear-gradient(90deg,${c1},${c2})` : ""};transition:width .35s"></div>
        <div class="knob" id="knob" style="left:17%;transition:left .35s;${custom ? `background:${c2}` : ""}"></div>
        <div class="c knobring" id="knobRing" data-proxy="morphe_custom_seekbar_thumb" style="position:absolute;top:50%;translate:-50% -50%;left:17%;transition:left .35s;--kr:${V("morphe_custom_seekbar_thumb") && V("morphe_custom_seekbar_thumb_scale_type") === "ORIGINAL" ? 30 : 18}px"></div></div>`, { style: "position:absolute;left:12px;right:12px;bottom:10px;padding:6px 0" })}
    <div id="film" style="position:absolute;left:0;right:0;bottom:30px;display:none;gap:3px;padding:0 12px;justify-content:center">${[0, 1, 2, 3, 4].map(i => thumb(i + 1, "width:58px;border-radius:3px")).join("")}</div>
    <div class="finger" id="finger"></div>
  </div>`;
};

SCENES.fullscreen = () => {
  const scale = V("morphe_fullscreen_video_scale");
  // the video keeps its 16:9 frame (fit, black bars at the sides); stretch widens it to the screen and
  // squashes the picture, zoom scales it evenly so the top and bottom are cropped
  const vstyle = "left:9%;right:9%;top:0;bottom:0;transition:transform .35s var(--ease);transform:" + (scale === "STRETCH" ? "scaleX(1.22)" : scale === "ZOOM" ? "scale(1.22)" : "none");
  const q = (k, ic, label) => C(k, `<div class="chip" style="height:26px;font-size:11px;padding:0 9px;background:rgba(255,255,255,.14)">${I(ic)}${label}</div>`);
  return `<div class="video" style="background:#000">
    <div class="frame" style="${vstyle};position:absolute;background:${ART[0]}"></div>
    <div class="scrim" style="opacity:.4"></div>
    ${C("hide_video_title", `<div style="font-size:13px;font-weight:500;max-width:240px;line-height:1.25">${esc(VIDEOS[2].t)}</div>`, { style: "position:absolute;left:12px;top:10px" })}
    <div style="position:absolute;right:8px;top:4px;display:flex">${C("hide_captions_button", I("cc", "ico", 'style="margin:8px 6px"'))}${C("hide_settings_button", I("gear", "ico", 'style="margin:8px 6px"'))}</div>
    <div class="pbtn bigbtn" style="position:absolute;left:50%;top:44%;transform:translate(-50%,-50%);background:rgba(0,0,0,.3)">${I("pause")}</div>
    ${C("hide_player_related_videos_overlay", `<div style="display:flex;gap:6px;padding:6px 8px;background:linear-gradient(transparent,rgba(0,0,0,.8))"><div class="t2" style="color:#fff;writing-mode:vertical-rl;transform:rotate(180deg);font-size:10px">More videos</div>${[1, 4, 5].map(i => `<div style="width:96px">${thumb(i, "border-radius:4px")}<div style="font-size:9.5px;line-height:1.2;margin-top:2px">${esc(VIDEOS[i].t.slice(0, 30))}…</div></div>`).join("")}</div>`, { cls: "moreoverlay", style: "position:absolute;left:0;right:0;bottom:54px" })}
    ${C("hide_live_chat_replay_button", `<div class="chip" style="height:26px;font-size:11px;padding:0 9px;background:rgba(255,255,255,.14)">${I("chat")}Chat replay</div>`, { style: "position:absolute;right:10px;bottom:40px" })}
    ${sharedTime("21:40 / 41:05", "left:12px;bottom:36px")}
    ${sharedSeek(`<div class="played" style="width:52%"></div><div class="knob" style="left:52%"></div>`, "left:12px;right:12px;bottom:30px")}
    ${C("hide_quick_actions", `<div class="hs7" style="display:flex;gap:5px;overflow-x:auto;scrollbar-width:none;height:26px;-webkit-mask-image:linear-gradient(90deg,#000 calc(100% - 18px),transparent);mask-image:linear-gradient(90deg,#000 calc(100% - 18px),transparent)">
      ${q("hide_quick_actions_like_button", "like", "120K")}${q("hide_quick_actions_dislike_button", "dislike", "")}${q("hide_quick_actions_comments_button", "comment", "1.4K")}${q("hide_quick_actions_live_chat_button", "chat", "")}
      ${q("hide_quick_actions_save_button", "save", "")}${q("hide_quick_actions_share_button", "share", "")}${q("hide_quick_actions_playlist_button", "plist", "")}
      ${q("hide_quick_actions_mix_button", "queue", "")}${q("hide_quick_actions_more_videos_button", "tv", "")}${q("hide_quick_actions_ask_button", "spark", "")}${q("hide_quick_actions_more_button", "moreh", "")}</div>`, { style: "position:absolute;left:10px;right:10px;bottom:6px;height:26px" })}
    <div id="hud" style="position:absolute;display:none;z-index:31"></div>
    <div class="finger" id="finger"></div>
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { CUSTOM_KEYS };
expose({ CUSTOM_KEYS: () => CUSTOM_KEYS, ENDSCREEN_SEL: () => ENDSCREEN_SEL });
