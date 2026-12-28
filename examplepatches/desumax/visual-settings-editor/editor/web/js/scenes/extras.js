"use strict";
// Extra parts patched into the screens above, and the player menu's sub-sheets.
import "./explore.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, ART, thumb, def, selected, V, C } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES, SCENE_SEL } from "./shared.js";
import { sheetBackdrop } from "./sheets.js";
import { DESC } from "./description.js";
import { EXPLORE, MORE_YT } from "./explore.js";
import { inVersion } from "../stories/version.js";
import { pickedFiles } from "../list-render.js";

// Extra adapters on existing scenes, for coverage
def("description", "vis", DESC.map(d => d[0]).join(" ") + " hide_subscribe_button");
def("ambient", "vis", "disable_ambient_mode");
def("ambient", "style", "enhanced_ambient_mode enhanced_ambient_mode_strength enhanced_ambient_mode_blur enhanced_ambient_mode_readable_text");
def("danmaku", "behaviour", "niconico_comments");
def("danmaku", "style", "niconico_comments_font_size niconico_comments_opacity niconico_comments_display_area niconico_comments_travel_duration");
def("danmaku", "style", "niconico_comments_filter niconico_comments_font_color niconico_comments_translate niconico_comments_translate_language niconico_comments_translate_exclude niconico_comments_translate_style niconico_comments_translate_text_color");
def("channel", "vis", "hide_links_preview hide_subscribe_button_in_channel_page hide_join_button hide_store_button hide_community_button hide_filter_bar_in_channel_page hide_members_shelf hide_members_only_videos hide_posts_shelf");
def("explore", "vis", ["hide_explore_button", "hide_privacy_tos_footer", ...EXPLORE.map(e => e[0]), ...MORE_YT.map(e => e[0])].join(" "));
def("watch", "vis", "hide_crowdfunding_box hide_emergency_box hide_medical_panels");
def("flyout", "vis", "hide_player_flyout_quality_header hide_player_flyout_quality_footer hide_player_flyout_captions_header hide_player_flyout_captions_footer hide_player_flyout_audio_track_footer");
def("comments", "vis", "hide_live_chat_top_fans_button hide_comments_gifs_and_images hide_comments_by_members_header hide_live_chat_timed_reactions"); // timed reactions: the emoji bar of the comments and live chat (emoji_control_panel)
def("feed", "vis", "hide_post_like_dislike_buttons hide_post_dislike_button hide_post_comment_button hide_post_share_button hide_post_comments_preview hide_horizontal_shelves hide_playables hide_surveys hide_ticket_shelf");
def("feed", "style", "post_like_dislike_buttons"); // (the list Morphe 2.9 made of the first two)
def("seekbar", "style", "fullscreen_large_seekbar");

// Patch extra components into existing scenes without rewriting them
{
  const wrap = (id, fn) => { const base = SCENES[id]; SCENES[id] = () => fn(base()); };
  wrap("comments", html => html
    .replace('<b style="font-size:16px">Comments</b>', `<b style="font-size:16px">Comments</b>${C("hide_live_chat_top_fans_button", `<span class="chip" style="height:24px;font-size:11px;padding:0 8px;background:#3a3a3a">Top fans</span>`, { tag: "span" })}`)
    .replace(/(Kom igjen! Taket trenger en egen video\.)/, `$1${C("hide_comments_gifs_and_images", `<div style="width:120px;height:68px;border-radius:8px;margin-top:6px;background:${ART[4]}"></div>`)}`)
    .replace(/(<div style="display:flex;align-items:center;gap:8px;padding:6px 12px 8px">)/, `${C("hide_comments_by_members_header", `<div style="margin:0 12px 6px;padding:6px 10px;border-radius:8px;background:#1f3324;font-size:12px">Comments by members</div>`, { blk: 1 })}$1`));
  wrap("feed", html => html
    .replace(/(<div style="display:flex;gap:16px;margin-top:10px" class="t2">)[\s\S]*?(<\/div><\/div>)/, `<div style="display:flex;gap:14px;margin-top:10px;align-items:center" class="t2">
      ${C(PARTS.post.like, `<span style="display:flex;gap:10px;align-items:center">${I("like", "ico", 'style="width:18px;height:18px;fill:#aaa"')}2.1K ${V("morphe_post_like_dislike_buttons") === "HIDE" ? I("dislike", "ico", 'style="width:18px;height:18px;fill:#aaa"') : C(PARTS.post.dislike, I("dislike", "ico", 'style="width:18px;height:18px;fill:#aaa"'), { tag: "span" })}</span>`, { tag: "span" })}
      ${C(PARTS.post.comment, `<span style="display:flex;gap:4px;align-items:center">${I("comment", "ico", 'style="width:18px;height:18px;fill:#aaa"')}340</span>`, { tag: "span" })}
      ${C(PARTS.post.share, I("share", "ico", 'style="width:18px;height:18px;fill:#aaa"'), { tag: "span" })}</div>
      ${C("hide_post_comments_preview", `<div class="t2" style="margin-top:8px;color:#ccc">@sam: Because of a thin water layer!</div>`)}</div>`)
    .replace(/(<div class="c[^"]*" data-k="morphe_hide_mix_playlists")/, `${C("hide_horizontal_shelves", `<div style="padding:0 12px 14px"><b style="font-size:15px">Breaking news</b><div style="display:flex;gap:8px;margin-top:8px;overflow:hidden">${[1, 2, 3].map(i => thumb(i, "width:140px;flex:none")).join("")}</div></div>`, { blk: 1 })}
      ${C("hide_playables", `<div style="margin:0 12px 14px;padding:10px 12px;border-radius:12px;background:#1d2a3a;display:flex;gap:10px;align-items:center">${I("vr")}<div><div class="t1" style="font-size:13px">Playables</div><div class="t2">Play instant games on YouTube</div></div></div>`, { blk: 1 })}
      ${C("hide_surveys", `<div style="margin:0 12px 14px;padding:10px 12px;border-radius:12px;border:1px solid #333"><div class="t1" style="font-size:13px">How are your recommendations?</div><div style="display:flex;gap:6px;margin-top:8px">${["Great", "OK", "Bad"].map(t => `<span class="chip" style="height:26px">${t}</span>`).join("")}</div></div>`, { blk: 1 })}
      ${C("hide_ticket_shelf", `<div style="margin:0 12px 14px;padding:10px 12px;border-radius:12px;background:#272727"><div class="t1" style="font-size:13px">Tickets · Midnight Tapes live in Oslo</div><div class="t2">Sat, 21 Nov · Rockefeller</div></div>`, { blk: 1 })}$1`));
  wrap("seekbar", html => !V("morphe_custom_seekbar_thumb") ? html : html.replace('<div class="knob" id="knob" style="', `<div class="knob" id="knob" data-thumb="${V("morphe_custom_seekbar_thumb_scale_type") === "ORIGINAL" ? "big" : "fit"}" ${pickedFiles.morphe_custom_seekbar_thumb_file ? `data-img style="--img:url('${pickedFiles.morphe_custom_seekbar_thumb_file}');` : 'style="'}`));
  wrap("seekbar", html => inVersion("morphe_fullscreen_large_seekbar") && V("morphe_fullscreen_large_seekbar") ? html.replace('id="seek" style="position:relative;left:0;right:0;height:4px;', 'id="seek" style="position:relative;left:0;right:0;height:9px;') : html);
}

// Player menu sub-sheets: the header and footer settings belong to the Quality, Captions and
// Audio track sheets, so selecting one of them opens that sheet in the preview.
const FLY_SUB = {
  morphe_hide_player_flyout_quality_header: "quality", morphe_hide_player_flyout_quality_footer: "quality",
  morphe_hide_player_flyout_captions_header: "captions", morphe_hide_player_flyout_captions_footer: "captions",
  morphe_hide_player_flyout_audio_track_footer: "audio",
};
let flySub = null;
// the sheet drawn last (flySub) is not the one the new selection opens
SCENE_SEL.flyout = k => (FLY_SUB[k] || null) !== flySub;
{
  const base = SCENES.flyout;
  const opt = (t, sel, sub = "") => `<div style="display:flex;align-items:center;gap:14px;padding:10px 18px"><span style="width:20px;display:grid;place-items:center">${sel ? '<span style="width:8px;height:8px;border-radius:50%;background:#f1f1f1;display:block"></span>' : ""}</span><div><div style="font-size:14px">${t}</div>${sub ? `<div class="t2">${sub}</div>` : ""}</div></div>`;
  const SHEETS = {
    quality: () => `${C("hide_player_flyout_quality_header", `<div style="padding:2px 18px 8px;font-size:15px;font-weight:500">Quality for current video</div>`, { blk: 1 })}
      ${opt("Auto (recommended)", true, "Adjusts to give you the best experience")}${opt("Higher picture quality", false, "Uses more data")}${opt("Data saver", false, "Lower picture quality")}${opt("Advanced", false, "Select a specific resolution")}
      ${C("hide_player_flyout_quality_footer", `<div class="t2" style="padding:8px 18px 12px;border-top:1px solid #333;margin-top:4px">Applies to this video only. To change quality for all videos, go to Settings › Video quality preferences</div>`, { blk: 1 })}`,
    captions: () => `${C("hide_player_flyout_captions_header", `<div style="padding:2px 18px 8px;font-size:15px;font-weight:500">Captions</div>`, { blk: 1 })}
      ${opt("Turn off captions", true)}${opt("English (auto-generated)", false)}${opt("Norwegian", false)}${opt("Auto-translate", false)}
      ${C("hide_player_flyout_captions_footer", `<div style="padding:10px 18px 12px;border-top:1px solid #333;margin-top:4px;display:flex;align-items:center;gap:14px">${I("gear")}<span style="font-size:14px">Caption preferences</span></div>`, { blk: 1 })}`,
    audio: () => `<div style="padding:2px 18px 8px;font-size:15px;font-weight:500">Audio track</div>
      ${opt("English (original)", true)}${opt("Spanish (dubbed)", false)}${opt("German (dubbed)", false)}
      ${C("hide_player_flyout_audio_track_footer", `<div class="t2" style="padding:8px 18px 12px;border-top:1px solid #333;margin-top:4px">Dubbed tracks are generated automatically. The original track is marked as original.</div>`, { blk: 1 })}`,
  };
  SCENES.flyout = () => {
    flySub = FLY_SUB[selected] || null;
    if (!flySub) return base();
    return `<div style="background:#0f0f0f;height:350px;position:relative;overflow:hidden">
      ${sheetBackdrop(4)}
      <div style="position:absolute;left:0;right:0;top:56px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin" class="inner-scroll">
        <div style="width:36px;height:4px;border-radius:2px;background:#555;margin:8px auto 6px"></div>
        ${SHEETS[flySub]()}
      </div></div>`;
  };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { flySub };
expose({ FLY_SUB: () => FLY_SUB, flySub: () => flySub },
  { flySub: v => (flySub = v) });
