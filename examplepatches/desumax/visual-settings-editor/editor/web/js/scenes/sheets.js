"use strict";
// The sheets over the player: comments, the player menu (flyout) and captions.
import "./nav.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, VIDEOS, thumb, av, PREF, selected, slid, V, C } from "../core.js";
import { SCENES, SCENE_SEL, videoFrame } from "./shared.js";
import { CAP_LINE } from "../stories/version.js";

// (Search comments, CommentsSearchFilter: its button beside the panel's close button while it is on)
SCENES.comments = () => {
  const cm = (i, name, txt, likes) => `<div style="display:flex;gap:10px;padding:10px 12px">${av(i, 28)}<div style="flex:1;min-width:0">
    <div class="t2">@${name} · 2d</div><div style="font-size:13.5px;line-height:1.4;margin-top:2px">${txt}</div>
    ${C("hide_comments_translate_button", `<div style="font-size:12px;color:#3ea6ff;margin-top:4px">Translate to English</div>`)}
    <div style="display:flex;gap:16px;align-items:center;margin-top:6px" class="t2">${I("like", "ico", 'style="width:16px;height:16px;fill:#aaa"')}${likes}
      ${C("hide_comments_dislike_button", I("dislike", "ico", 'style="width:16px;height:16px;fill:#aaa"'))}${I("comment", "ico", 'style="width:16px;height:16px;fill:#aaa"')}
      ${C("hide_live_chat_gift_button", I("gift", "ico", 'style="width:16px;height:16px;fill:#aaa"'))}</div></div>
    ${C("hide_comments_menu_button", I("more", "ico", 'style="width:18px;height:18px"'))}</div>`;
  return `<div style="background:#0f0f0f;height:350px;position:relative;overflow:hidden">
    <div style="height:60px;position:relative">${videoFrame(0)}</div>
    <div style="position:absolute;left:0;right:0;top:44px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin">
      <div style="width:36px;height:4px;border-radius:2px;background:#555;margin:8px auto"></div>
      <div style="display:flex;align-items:center;padding:0 12px 6px;gap:8px"><b style="font-size:16px">Comments</b><span class="t2">1.2K</span><div style="flex:1"></div>
        ${C("hide_comments_info_button", I("info", "ico", 'style="width:20px;height:20px"'))}${I("sort", "ico", 'style="width:20px;height:20px"')}${V("morphe_comment_search") ? C("comment_search", I("search", "ico", 'style="width:20px;height:20px"')) : ""}${I("close", "ico", 'style="width:20px;height:20px"')}</div>
      ${C("hide_comments_filter_bar_options", `<div style="display:flex;gap:8px;padding:2px 12px 8px">${["Top", "Newest", "Timed"].map((t, i) => `<span class="chip" style="height:28px;${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : "background:#3a3a3a"}">${t}</span>`).join("")}</div>`, { blk: 1 })}
      ${C("hide_live_chat_timed_reactions", `<div style="display:flex;gap:10px;align-items:center;padding:0 12px 8px;font-size:17px">❤️ 😂 🔥 😮<span class="t2" style="font-size:12px">React at this moment</span></div>`, { blk: 1 })}
      ${C("hide_live_chat_ai_chat_summary", `<div style="margin:0 12px 8px;padding:8px 10px;border-radius:10px;background:#2c2c3a;font-size:12.5px;line-height:1.4">${I("spark", "ico", 'style="width:14px;height:14px;display:inline;vertical-align:-2px;fill:#b9a3ff"')} Viewers love the wood stove and want a follow-up on the roof.</div>`, { blk: 1 })}
      ${C("hide_comments_community_guidelines", `<div class="t2" style="padding:0 12px 6px">Remember to keep comments respectful and to follow our Community Guidelines</div>`, { blk: 1 })}
      ${C("hide_comments_channel_guidelines", `<div class="t2" style="padding:0 12px 6px">Channel guidelines: no spoilers please</div>`, { blk: 1 })}
      <div style="display:flex;align-items:center;gap:8px;padding:6px 12px 8px">${av(6, 26)}<div style="flex:1;color:#aaa;font-size:13px">Add a comment...</div>
        ${C("hide_comments_emoji_button", I("emoji", "ico", 'style="width:20px;height:20px"'))}${C("hide_comments_timestamp_button", I("clock", "ico", 'style="width:20px;height:20px"'))}
        ${C("hide_comments_gif_button", `<span class="badge-txt">GIF</span>`)}${C("hide_comments_thanks_button", I("dollar", "ico", 'style="width:20px;height:20px"'))}</div>
      ${C("hide_comments_create_a_short_button", `<div style="margin:0 12px 6px"><span class="chip" style="height:28px;background:#3a3a3a">${I("shorts")} Create a Short</span></div>`, { blk: 1 })}
      ${cm(2, "nordiclight", 'The wood stove at <span style="color:#3ea6ff">12:04</span> is pure cosiness', "2.4K")}
      ${cm(5, "carpenter_jo", "Kom igjen! Taket trenger en egen video.", "381")}
    </div>
  </div>`;
};

// What a bottom sheet (the player menu, its Quality, Captions and Audio track sheets) opens over: the
// watch page, dimmed, as in the app. Whenever a sheet slides away or in, this is what shows behind it,
// never an empty black screen.
const sheetBackdrop = (i = 4) => `<div class="shbg" style="position:absolute;inset:0;pointer-events:none">
    <div style="aspect-ratio:16/9;position:relative">${videoFrame(i)}</div>
    <div style="padding:10px 12px 4px"><div class="t1" style="font-size:15px">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c} · ${VIDEOS[i].v}</div></div>
    <div style="display:flex;gap:10px;align-items:center;padding:6px 12px">${av(i, 30)}<span style="flex:1;font-size:13px">${VIDEOS[i].c}</span><span style="padding:6px 12px;border-radius:16px;background:#f1f1f1;color:#0f0f0f;font-size:12.5px;font-weight:500">Subscribe</span></div>
    <div style="padding:8px 12px;display:grid;gap:10px">${[1, 2].map(j => `<div style="display:flex;gap:10px">${thumb(j, "width:140px;flex:none")}<div style="min-width:0"><div class="t1">${esc(VIDEOS[j].t)}</div><div class="t2">${VIDEOS[j].c}</div></div></div>`).join("")}</div>
    <div style="position:absolute;inset:0;background:rgba(0,0,0,.6)"></div></div>`;
SCENES.flyout = () => {
  const row = (k, icon, t, val = "") => C(k, `<div style="display:flex;align-items:center;gap:16px;padding:11px 18px">${I(icon)}<span style="flex:1;font-size:14px">${t}</span><span class="t2">${val}</span></div>`, { blk: 1 });
  return `<div style="background:#0f0f0f;height:350px;position:relative;overflow:hidden">
    ${sheetBackdrop(4)}
    <div class="inner-scroll" style="position:absolute;left:0;right:0;top:56px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin;padding-bottom:8px">
      <div style="width:36px;height:4px;border-radius:2px;background:#555;margin:8px auto 4px"></div>
      ${row("hide_player_flyout_quality", "tune", "Quality", "Auto (1080p)")}${row("hide_player_flyout_captions", "cc", "Captions", "Off")}
      ${row("hide_player_flyout_speed", "speed", "Playback speed", "Normal")}${row("hide_player_flyout_sleep_timer", "timer", "Sleep timer", "Off")}
      ${row("hide_player_flyout_loop_video", "loop", "Loop video", "Off")}${row("hide_player_flyout_ambient_mode", "bright", "Ambient mode", "On")}
      ${row("hide_player_flyout_lock_screen", "lock", "Lock screen")}${row("hide_player_flyout_stable_volume", "vol", "Stable volume", "On")}
      ${row("hide_player_flyout_audio_track", "music", "Audio track", "English (original)")}${row("pip_button_flyout", "pip", "Picture-in-picture")}${row("save_to_watch_later_flyout_button", "clock", "Save to Watch later")}
      ${row("video_delay_button_flyout", "clock", "Video delay", "0 ms")}${row("hide_player_flyout_listen_with_youtube_music", "music", "Listen with YouTube Music")}
      ${row("hide_player_flyout_watch_in_vr", "vr", "Watch in VR")}${row("hide_player_flyout_on_the_go", "gesture", "On the go")}
      ${row("hide_player_flyout_additional_settings", "gear", "Additional settings")}${row("hide_player_flyout_help", "help", "Help & feedback")}
    </div>
  </div>`;
};

SCENE_SEL.captions = (k, prev) => k === "morphe_secondary_caption_language" || prev === "morphe_secondary_caption_language";
SCENES.captions = () => {
  // (Morphe 2.6 moved Caption size into its Customize captions dialog: no setting of its own, captions at their size)
  const scale = PREF.morphe_caption_scale ? slid("morphe_caption_scale") / 100 : 1;
  const sec = V("morphe_secondary_caption_language");
  const fs = (14 * scale).toFixed(1);
  return `<div class="video">${videoFrame(7)}<div class="scrim" style="opacity:.15"></div>
    ${C("caption_scale", `<div style="display:grid;justify-items:center;gap:2px"><span id="capLine" style="background:rgba(8,8,8,.75);padding:2px 6px;font-size:${fs}px;line-height:1.3">the pancake needs to rest for one minute</span>
      ${C("secondary_caption_language", `<span style="background:rgba(8,8,8,.75);padding:2px 6px;font-size:${(fs * .9).toFixed(1)}px;color:#ffe680">${sec && sec !== "off" ? CAP_LINE[sec] || CAP_LINE.es : "(no second language)"}</span>`, { tag: "span", cls: sec && sec !== "off" ? "" : selected === "morphe_secondary_caption_language" ? "off ghost" : "off" })}</div>`, { style: "position:absolute;left:12px;right:12px;bottom:14px;display:flex;justify-content:center" })}
    ${C("captions_in_pip", `<div style="width:110px;position:relative;border-radius:6px;overflow:hidden;border:1px solid #444">${thumb(7, "border-radius:0")}<span style="position:absolute;left:4px;right:4px;bottom:3px;background:rgba(8,8,8,.8);font-size:7.5px;text-align:center">rest for one minute</span></div>`, { style: "position:absolute;right:8px;top:8px" })}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { sheetBackdrop };
expose({ sheetBackdrop: () => sheetBackdrop });
