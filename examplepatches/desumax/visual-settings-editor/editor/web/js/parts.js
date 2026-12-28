"use strict";
// The parts of YouTube's screens that a setting of Morphe's hides, each named once: the screen it is on, its name (its
// icon's name where it is an icon: I(), ico7) and the setting, or settings, that hide it, without "morphe_".
// "" marks a part of YouTube's own that looks like one of these and that no setting hides (a Short's Dislike button).
// Read by the live previews (scenes/*.js), by the story kit (stories/kit.js, stories/kit-more.js: part7, pb7, sb7) and
// by the private engine's follow check, which knows from it what an icon a story draws without a tag should have been.
// The buttons of the two bars are in btnorder.js (BTNS) instead: a setting can also add, swap and reorder those.
// A new setting that hides a part: add the part here, then draw it through this table in the preview and in the kit.
import "./core.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
const PARTS = {
  player: {
    down: "hide_collapse_button", cc: "hide_captions_button", cast: "hide_cast_button", gear: "hide_settings_button",
    full: "hide_fullscreen_button", seekbar: "hide_seekbar", time: "hide_timestamp", prevNext: "hide_player_previous_next_buttons",
    loop: "loop_video_button", chapter: "hide_chapters_button", upnext: "hide_autoplay_preview",
  },
  // the player's settings menu, by its rows' icons (item7, kit-more.js); audio and listen share an icon
  menu: {
    tune: "hide_player_flyout_quality", cc: "hide_player_flyout_captions", speed: "hide_player_flyout_speed",
    timer: "hide_player_flyout_sleep_timer", loop: "hide_player_flyout_loop_video", bright: "hide_player_flyout_ambient_mode",
    lock: "hide_player_flyout_lock_screen", vol: "hide_player_flyout_stable_volume", audio: "hide_player_flyout_audio_track",
    listen: "hide_player_flyout_listen_with_youtube_music", vr: "hide_player_flyout_watch_in_vr", gesture: "hide_player_flyout_on_the_go",
    gear: "hide_player_flyout_additional_settings", help: "hide_player_flyout_help",
  },
  // the row of buttons under the seekbar in fullscreen
  quick: {
    bar: "hide_quick_actions", like: "hide_quick_actions_like_button", dislike: "hide_quick_actions_dislike_button",
    comment: "hide_quick_actions_comments_button", chat: "hide_quick_actions_live_chat_button", save: "hide_quick_actions_save_button",
    share: "hide_quick_actions_share_button", plist: "hide_quick_actions_playlist_button", queue: "hide_quick_actions_mix_button",
    tv: "hide_quick_actions_more_videos_button", spark: "hide_quick_actions_ask_button", moreh: "hide_quick_actions_more_button",
  },
  short: {
    like: "hide_shorts_like_button", dislike: "", comment: "hide_shorts_comments_button",
    share: "hide_shorts_share_button", save: "hide_shorts_save_button", remix: "hide_shorts_remix_button",
    sound: "hide_shorts_sound_button", channel: "hide_shorts_channel_bar", subscribe: "hide_shorts_subscribe_button",
    title: "hide_shorts_video_title", soundLabel: "hide_shorts_sound_metadata_label",
    // (the bar under a Short goes with either setting; the live preview ties it to the first)
    navBar: "hide_shorts_navigation_bar hide_navigation_bar",
    // (the header holds the other two: ShortsFilter hides it whole, or one button in it)
    header: "hide_shorts_header", chat: "hide_shorts_chat_button", gemini: "hide_shorts_gemini_button",
  },
  // under a video: the action bar and its buttons, the channel, the comments' entry and the videos that come next
  watch: {
    bar: "hide_action_bar", like: "hide_like_dislike_button", comment: "hide_comments_button", share: "hide_share_button",
    save: "hide_save_button", clip: "hide_clip_button", moreh: "hide_more_button", subscribe: "hide_channel_profile_subscribe_button",
    // (either setting takes the whole channel away; the live preview draws one inside the other)
    channel: "hide_channel_bar hide_channel_profile_button",
    comments: "hide_comments_section", preview: "hide_comments_preview_comment", related: "hide_player_related_videos",
  },
  description: { chapters: "hide_chapters_section" },
  comments: { filter: "hide_comments_filter_bar_options", emoji: "hide_comments_emoji_button" },
  liveChat: { emoji: "hide_live_chat_emoji_button" },
  // a community post's buttons (Dislike sits inside Like's: the first setting takes both)
  post: {
    like: "hide_post_like_dislike_buttons", dislike: "hide_post_dislike_button", comment: "hide_post_comment_button",
    share: "hide_post_share_button",
  },
  // the top bar's parts the order setting cannot move (its buttons: BTNS), and the search bar's microphone
  toolbar: { cast: "hide_toolbar_cast_button", phone: "hide_toolbar_companion_button", mic: "hide_toolbar_microphone_button" },
  // (views: the words under a title, in the feed and under a video; the badge on a thumbnail is feed_view_count's own)
  feed: { chips: "hide_filter_bar_in_feed", watchLater: "feed_watch_later_button", views: "hide_view_count", post: "hide_community_posts_home", queue: "native_queue_thumbnail_button" },
  you: { gear: "hide_toolbar_settings_button" },
  app: { navBar: "hide_navigation_bar" },
  miniplayer: { buttons: "miniplayer_hide_overlay_buttons" },
  notification: { prevNext: "hide_notification_media_prev_next", seekbar: "disable_notification_media_seekbar" },
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { PARTS };
expose({ PARTS: () => PARTS });
