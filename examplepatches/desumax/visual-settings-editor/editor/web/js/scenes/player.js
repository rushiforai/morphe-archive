"use strict";
// The player screens: player controls, end screen, seekbar and gestures, watch page, fullscreen.
import "./shared.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, VIDEOS, thumb, av, mode, selected, slid, V, shown, C, pb } from "../core.js";
import { SCENES, sharedTime, sharedSeek, videoFrame, playerAdd, PLAYER_SCRIM } from "./shared.js";
import { trayOpen } from "./sections.js";
import { availOk } from "../stories/version.js";
import { PARENT_OF } from "../stories/members.js";

SCENES.player = () => {
  const add = playerAdd || {};
  // As in HidePlayerOverlayButtonsPatch: Control buttons background opacity is the alpha of the round
  // background behind each control button and of the time pill (30 = YouTube's own), and Hide control
  // buttons background removes those backgrounds. Player overlay opacity is the alpha of the dark scrim
  // over the video (CustomPlayerOverlayOpacityPatch), not of the buttons (Max, Nov 28: correctness pass).
  const bgHidden = !!V("morphe_hide_player_control_buttons_background");
  const shade = bgHidden ? 0 : slid("morphe_player_control_buttons_background_opacity") / 100;
  const op = slid("morphe_player_overlay_opacity") / 100;
  // "Show resolution on Quality button": 1080 instead of the FHD label
  const qual = `<span class="badge-txt">${V("morphe_video_quality_dialog_button_resolution") ? "1080" : "FHD"}</span>`;
  const list = [
    ["copy_video_link_button", I("link")], ["playback_speed_dialog_button", I("speed")], ["video_quality_dialog_button", qual],
    ["loop_video_button", I("loop")], ["mute_video_button", I("vol")], ["pip_button_overlay", I("pip")], ["reload_video_button", I("reload")],
    ["save_to_watch_later_button", I("clock")], ["playlist_panel_button", I("plist")], ["play_all_button", I("queue")],
    ["fullscreen_video_scale_button", I("crop")], ["video_delay_button_overlay", `<span class="badge-txt">${esc(String(V("morphe_video_delay") ?? 0))}</span>`], ["external_downloader_overlay_button", I("dl")],
    // Morphe 2.5's two: Replay slower (ReplayVideoButton) and Ghost mode's button (GhostPlayButton, only while Ghost mode is
    // on), both PlayerOverlayButton.addButton, in the bottom row left of Fullscreen like the others (Max, Dec 6: turned on,
    // Show Replay slower button showed its button nowhere in the preview, only in its story)
    ["replay_video_button", I("restart")], ["ghost_play_player_button", I("ghost")],
  ];
  // (the Video delay button shows the delay itself as its text, VideoDelayDialogButton: String.valueOf(VIDEO_DELAY); Max,
  // Dec 3, engine+ round 1: the preview showed a fixed "ms" and drew nothing for Video delay)
  const ALSO = { video_delay_button_overlay: "video_delay" };
  const btn = ([k, ic], extra = "") => C(k, `<div class="pbtn" style="width:32px;height:32px">${ic}</div>`, { cls: extra, ...(ALSO[k] ? { also: ALSO[k] } : {}) });
  // Where Morphe adds each button: these with addTopControl, in the top row beside the video title (youtube_controls_layout,
  // left of the top buttons; still so on 21.47), the rest with addPlayerBottomButton in the bottom row, left of Fullscreen
  // (Max, Dec 3, engine+ round 1: found by reading Morphe's code)
  const TOP = new Set(["loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button"]);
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
        ${add.topButtons || ""}${on.filter(([k]) => TOP.has(k)).map(b => btn(b)).join("")}
        ${C("hide_autoplay_button", `<div class="pbtn nobg" style="width:48px"><div class="toggle-auto">${I("play")}</div></div>`)}
        ${pb("hide_captions_button", I("cc"))}${pb("hide_cast_button", I("cast"))}${pb("hide_settings_button", I("gear"))}
      </div>
      <div style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);display:flex;gap:28px;align-items:center">
        ${pb("hide_player_previous_next_buttons", I("prev"))}
        <div class="pbtn bigbtn">${I("pause")}</div>
        ${pb("hide_player_previous_next_buttons", I("next"))}
      </div>
      <div style="position:absolute;right:6px;bottom:18px;display:flex;gap:2px;max-width:340px;align-items:center">${pill}${add.buttons || ""}${on.filter(([k]) => !TOP.has(k)).map(b => btn(b)).join("")}${pb("hide_fullscreen_button", I("full"))}</div>
      ${sharedTime(add.time || "3:12 / 18:42", "left:12px;bottom:24px")}
      ${sharedSeek(`<div class="buf" style="width:40%"></div>${add.segs || ""}<div class="played" style="width:17%"></div><div class="knob" style="left:17%"></div>`, "left:12px;right:12px;bottom:10px")}
    </div>
    ${add.over || ""}
    ${tray}
  </div>`;
};
const CUSTOM_KEYS = new Set(["copy_video_link_button", "playback_speed_dialog_button", "video_quality_dialog_button", "loop_video_button", "mute_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "fullscreen_video_scale_button", "video_delay_button_overlay", "external_downloader_overlay_button", "replay_video_button", "ghost_play_player_button"].map(k => "morphe_" + k));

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

SCENES.watch = () => {
  const layout = V("morphe_video_action_bar_layout");
  const minimal = layout === "MINIMAL";
  const two = layout === "CLASSIC_TWO_ROWS";
  const act = (k, icon, label) => C(k, `<div class="chip" ${minimal ? 'style="padding:0 9px"' : ""}>${I(icon)}${minimal ? "" : label}</div>`);
  const likeChip = C("hide_like_dislike_button", `<div class="chip likechip" style="padding:0;gap:0"><span style="display:flex;gap:6px;align-items:center;padding:0 10px 0 12px;border-right:1px solid #444">${I("like")}${minimal ? "" : "48K"}</span><span style="padding:0 12px;display:flex">${I("dislike")}</span></div>`);
  const actions = [likeChip, act("hide_share_button", "share", "Share"), act("hide_remix_button", "remix", "Remix"), act("hide_thanks_button", "dollar", "Thanks"),
    act("hide_download_button", "dl", "Download"), act("hide_clip_button", "clip", "Clip"), act("hide_save_button", "save", "Save"), act("hide_ask_button", "spark", "Ask"),
    act("hide_hype_button", "fire", "Hype"), act("hide_shop_button", "shop", "Shop"), act("hide_promote_button", "speed", "Promote"), act("hide_stop_ads_button", "close", "Stop ads"),
    act("hide_report_button", "flag", "Report"), act("hide_more_button", "moreh", "")].join("");
  const rowStyle = two ? "display:flex;flex-wrap:wrap;gap:8px" : "display:flex;gap:8px;overflow-x:auto;scrollbar-width:none";
  return `<div style="background:#0f0f0f;height:330px;overflow-y:auto;scrollbar-width:thin" class="inner-scroll">
    <div style="height:96px;position:relative">${videoFrame(0)}${sharedSeek(`<div class="played" style="width:30%"></div>`, "left:0;right:0;bottom:0", "border-radius:0")}</div>
    <div style="padding:10px 12px 0">
      <div style="font-size:17px;font-weight:500;line-height:1.3">${esc(VIDEOS[0].t)}</div>
      <div class="t2" style="margin-top:4px">${VIDEOS[0].v} · ${VIDEOS[0].a} <b style="color:#fff">...more</b></div>
    </div>
    ${C("hide_channel_bar", `<div style="display:flex;align-items:center;gap:10px;padding:10px 12px">${av(0, 32)}<div style="flex:1;min-width:0"><span class="t1">${VIDEOS[0].c}</span> <span class="t2">412K</span></div>
      ${C("hide_join_membership_button", `<div class="chip" style="background:transparent;border:1px solid #555">Join</div>`)}
      <div class="chip subbtn" style="background:#f1f1f1;color:#0f0f0f">Subscribe</div></div>`)}
    ${C("hide_action_bar", `<div style="${rowStyle};padding:0 12px 10px">${actions}</div>`)}
    ${C("hide_comments_section", `<div style="margin:0 12px 10px;background:#272727;border-radius:12px;padding:10px 12px">
        <div class="t1">Comments <span class="t2">1.2K</span></div>
        ${C("hide_comments_preview_comment", `<div style="display:flex;gap:8px;margin-top:8px;align-items:center">${av(4, 24)}<div class="t2" style="color:#ddd;flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">The wood stove at 12:04 is pure cosiness</div></div>`)}
      </div>`, { blk: 1 })}
    ${C("hide_info_panels", `<div style="margin:0 12px 10px;border:1px solid #333;border-radius:12px;padding:10px 12px;display:flex;gap:10px">${I("info", "ico", 'style="fill:#aaa;flex:none"')}<div><div class="t1" style="font-size:13px">Norway · Context</div><div class="t2">Norway is a Nordic country in Northern Europe. Wikipedia</div></div></div>`, { blk: 1 })}
    ${C("hide_player_related_videos", `<div style="padding:0 12px 12px;display:grid;gap:10px">${[2, 3].map(i => `<div style="display:flex;gap:10px">${thumb(i, "width:150px;flex:none")}<div style="min-width:0"><div class="t1" style="font-size:13px">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c} · ${VIDEOS[i].v}</div></div></div>`).join("")}</div>`, { blk: 1 })}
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
    ${C("hide_quick_actions", `<div style="display:flex;gap:5px;overflow-x:auto;scrollbar-width:none;height:26px;-webkit-mask-image:linear-gradient(90deg,#000 calc(100% - 18px),transparent);mask-image:linear-gradient(90deg,#000 calc(100% - 18px),transparent)">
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
expose({ CUSTOM_KEYS: () => CUSTOM_KEYS });
