"use strict";
// How each screen's list is grouped and ordered: the hand-made tables, in one place. Every key is written
// without "morphe_" (as in AREAS, list-fit.js) and every table holds full keys once loaded (layoutKey), so
// the code reading them uses Morphe's keys as they are. Read by stories/members.js (which tab a setting is
// on, sub-options) and list-render.js (the order of a screen's rows); data only, nothing read at load.
// (The check hand-typed-keys-are-morphe-settings, tools/regress/checks/08.js, reads them by name.)
import "./btnorder.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";

const layoutKey = x => "morphe_" + x;
// an object written with short keys, as full keys; val converts each value
const layoutKeyed = (o, val = v => v) => Object.fromEntries(Object.entries(o).map(([k, v]) => [layoutKey(k), val(v)]));

// ---- which tab a setting is on (members.js buildMembers) -------------------------------------------------
// MISC_HOME: settings without a preview or animation that sit in the main list of a Morphe screen but belong with
// another tab's settings (organised by where they act, not by Morphe's menu): key -> tab id
const MISC_HOME = layoutKeyed({
  seek_notification_media_fast_forward_length: "miniplayer", seek_notification_media_rewind_length: "miniplayer",
  // Ghost mode's buttons: "Play in Ghost mode" in a video's three-dot menu (the Home feed's menu) and the top bar toggle;
  // the player button already sits with the player's overlay buttons (own tab + buttons where they show)
  ghost_play_flyout_button: "feed", ghost_play_toolbar_button: "nav",
});

// ---- sub-options (members.js buildKids, kidVisible) ------------------------------------------------------
// MANUAL_PARENT: groupings Morphe does not express as a dependency: key -> { key: its parent, mode: "not" (shows
// while the parent is off), always: true (shows whatever the parent's value) }
const MANUAL_PARENT = layoutKeyed({
  // the list of speeds is what the custom speed menu shows
  custom_playback_speeds: { key: "custom_speed_menu" },
  // restoring free pinch zoom means nothing while pinch is switched off altogether
  restore_pinch_to_zoom: { key: "disable_fullscreen_zoom_gesture", mode: "not" },
  player_overlay_opacity: { key: "hide_player_control_buttons_background", always: true },
  // the clear button belongs with Loop count (Morphe has them on one screen); it works whether or not the
  // loop count is on, so it always shows in that card
  loop_count_clear: { key: "loop_count", always: true },
  // The swap of Create and Notifications (also NO_NEST, SAME_SLOT and btnorder.js BTNS):
  // with the swap on, Create lives in the top bar (its own toggle there); this one only acts on the bottom bar
  hide_create_button: { key: "swap_create_with_notifications_button", mode: "not" },
  hide_toolbar_notification_button: { key: "swap_create_with_notifications_button", mode: "not" },
}, p => ({ ...p, key: layoutKey(p.key) }));
// MAIN_SWITCH: tabs whose first setting unlocks nearly all the others: tab id -> that setting. It leads the list, drawn
// like an info note with its toggle, and the settings it unlocks follow as cards of their own, not as its sub-options,
// greyed out while it is off (list-render.js mainPlan, markUnder)
const MAIN_SWITCH = Object.fromEntries(Object.entries({ danmaku: "niconico_comments", discord: "discord_rpc_enabled", snackbar: "hide_snackbar", sponsorblock: "sb_enabled", ghost: "ghost_play_enabled" }).map(([s, k]) => [s, layoutKey(k)]));
// NO_NEST: settings that never become a sub-option, whatever they depend on.
// Two settings that are alternatives, not a setting and its sub-option: the second stays its own row,
// greyed out (with its lock) while the first is on. Enhanced Ambient mode takes the place of Ambient mode,
// so nesting "Ambient mode" under "Enhanced Ambient mode" read as one of Enhanced's options.
// The top bar's Create and Notifications buttons depend on the swap, a navigation bar card, but they sit with the other
// top bar cards, not inside the Navigation bar group ("Notifications button" in the navigation bar
// group said "Toolbar")
const NO_NEST = new Set(["disable_ambient_mode", "disable_ambient_mode_where", "hide_toolbar_create_button", "hide_toolbar_notification_button"].map(layoutKey));

// ---- the order of a screen's rows (list-render.js renderList) --------------------------------------------
// SCREEN_TOP: the settings a screen starts with, before those ordered by the preview: DeArrow opens with its About
// note and the API endpoint it is about (SponsorBlock's About this screen at the very top, as on DeArrow): tab id -> keys
const SCREEN_TOP = Object.fromEntries(Object.entries({ dearrow: ["dearrow_about", "dearrow_api_url"], sponsorblock: ["sb_about_api"], captions: ["captions_about_$section"] }).map(([s, ks]) => [s, ks.map(layoutKey)]));
// LAYOUT: screens with a lot of related settings get small captions so it is clear what belongs together; each
// caption lists its settings in order (a caption can take settings without a preview too: they leave "More
// settings" for it). The settings in no caption go first, ordered by the preview: tab id -> [caption, keys]
const LAYOUT = Object.fromEntries(Object.entries({
  fullscreen: [
    ["On the player", ["hide_video_title", "hide_live_chat_replay_button", "hide_player_related_videos_overlay", "hide_quick_actions", "fullscreen_video_scale", "fullscreen_playlist_panel"]],
    ["Swipe zones", ["swipe_left_zone", "swipe_right_zone", "swipe_top_zone", "swipe_zone_preview", "swipe_zone_width"]],
    ["Shared by every swipe zone", ["swipe_overlay_style", "swipe_overlay_background_opacity", "swipe_overlay_progress_brightness_color", "swipe_overlay_progress_volume_color", "swipe_overlay_progress_speed_color", "swipe_text_overlay_size", "swipe_haptic_feedback", "swipe_press_to_engage", "volume_boost", "swipe_ignore_when_locked", "swipe_lowest_value_enable_auto_brightness", "swipe_save_and_restore_brightness", "swipe_threshold", "swipe_brightness_sensitivity", "swipe_volume_distance", "swipe_volume_steps"]],
    ["Swipe to seek", ["swipe_seek"]],
    ["Entering and leaving fullscreen", ["open_videos_fullscreen", "exit_fullscreen", "force_fullscreen_landscape", "disable_fullscreen_dragged_down_gesture", "disable_fullscreen_pulled_up_gesture", "disable_fullscreen_sliding_down_gesture"]],
    ["Pinch to zoom", ["disable_fullscreen_zoom_gesture", "restore_pinch_to_zoom"]],
  ],
  // Feed > Home holds Morphe's whole Feed screen, which lists its switches A to Z (items seemed
  // to repeat and were grouped poorly): grouped by where each one acts in YouTube, read from Morphe's code
  feed: [
    ["Top of the feed", ["hide_youtube_doodles", "hide_latest_videos_button", "disable_auto_feed_refresh", "disable_home_button_feed_refresh", "restore_home_feed", "hide_filter_bar_in_feed", "hide_filter_bar_in_search", "hide_filter_bar_in_related_videos", "hide_filter_bar_in_history", "hide_filter_bar_in_comments"]],
    ["Videos in the feed", ["feed_card_layout", "feed_glass_badges", "uncensor_thumbnails", "show_full_feed_titles", "hide_video_thumbnail", "hide_seekbar_thumbnail", "feed_thumbnail_scrub", "feed_watch_later_button", "hide_view_count", "feed_view_count", "hide_upload_time", "hide_video_labels", "restore_original_titles", "hide_live_streams", "open_channel_of_live_avatar", "hide_notify_me_button", "playback_in_feeds", "playback_in_feeds_seek_buttons", "daily_video_limit_enabled"]],
    ["Tapping a video", ["feed_long_press_menu", "queue_type"]],
    ["Video menu (⋮)", ["hide_feed_flyout_menu", "ask_summarize_flyout_menu", "feed_download_flyout_button", "ads_channel_whitelist_flyout_menu", "playback_speed_channel_whitelist_flyout_menu", "mark_as_watched_flyout_button", "ghost_play_flyout_button"]],
    ["Shelves and sections", ["hide_shorts_home", "hide_horizontal_shelves", "hide_mix_playlists", "hide_playlist_cards", "hide_course_cards", "hide_podcast_cards", "hide_movies_section", "hide_ticket_shelf", "hide_playables", "hide_surveys", "hide_compact_banner"]],
    ["Community posts", ["hide_community_posts_home", "hide_community_posts_subscriptions", "hide_community_posts_channel", "hide_post_like_dislike_buttons", "hide_post_comment_button", "hide_post_share_button", "hide_post_comments_preview", "post_buttons_layout", "post_image_download", "open_post_images_fullscreen", "post_translate", "disable_post_history", "disable_post_card_community_navigation", "expand_feed_post_text", "show_full_feed_post_text"]],
    ["Search", ["hide_floating_microphone_button", "hide_search_term_thumbnails", "hide_you_may_like_section", "hide_artist_cards", "hide_album_cards", "hide_channel_buttons", "hide_image_shelf", "hide_web_search_results", "hide_show_more_button", "hide_help_feedback_menu"]],
    ["Subscriptions and notifications", ["hide_subscribed_channels_bar", "hide_visit_channel_button", "hide_visit_community_button", "hide_notifications_menu_header", "hide_invite_to_message_card"]],
    ["You tab", ["hide_handle", "hide_view_channel_button", "hide_account_menu", "hide_account_menu_downloads", "hide_account_menu_your_videos", "hide_account_menu_watch_later", "hide_account_menu_liked_videos", "hide_account_menu_badges", "hide_account_menu_privacy_tos_footer", "hide_history_shelf", "hide_get_premium_button"]],
    ["Playlists", ["playlist_cleanup", "playlist_long_press_drag", "playlist_wide_drag_handles", "playlist_hide_removal_snackbar", "hide_unavailable_videos_hidden_banner"]],
    // (Dec 11, Max: an About note comes first, right under its caption, before the settings it explains)
    ["Duration filter", ["hide_videos_by_duration_about", "hide_videos_by_duration_home", "hide_videos_by_duration_subscriptions", "hide_videos_by_duration_search", "hide_videos_by_duration_minimum", "hide_videos_by_duration_maximum"]],
    ["View count filter", ["hide_videos_by_views_about", "hide_videos_by_views_home", "hide_videos_by_views_subscriptions", "hide_videos_by_views_search", "hide_videos_by_views_minimum", "hide_videos_by_views_maximum"]],
    ["Unwatched videos", ["unwatched_videos_about", "hide_watched_videos", "unwatched_videos_button"]],
    ["Keyword filter", ["hide_keyword_content_about", "hide_keyword_content_home", "hide_keyword_content_subscriptions", "hide_keyword_content_search", "hide_keyword_content_comments", "hide_keyword_content_posts", "hide_keyword_content_phrases", "hide_keyword_content_about_whole_words"]],
    ["AI channel filter", ["hide_aislist_about", "hide_aislist_attribution", "hide_aislist_blocklist_home", "hide_aislist_blocklist_search", "hide_aislist_warnlist_home", "hide_aislist_warnlist_search", "aislist_submit_flyout_menu"]],
  ],
  // Dec 11 (Max, UX review): the picture-in-picture buttons say what they are, in their order on screen
  behaviour: [["Picture-in-picture buttons", ["pip_action_left", "pip_action_center", "pip_action_right"]]],
  // the Miniplayer tab opens with the miniplayer; the media notification's controls follow under their own caption
  miniplayer: [["Notification and lock screen controls", ["hide_notification_media_prev_next", "disable_notification_media_seekbar", "seek_notification_media_rewind_length", "seek_notification_media_fast_forward_length"]]],
  // the two screens of their own on Morphe's Shorts screen: "Height" and "Photo size" say little without their name
  shorts: [["Shorts liked heart", ["shorts_like_photo_enabled", "shorts_like_photo_file", "shorts_like_photo_heart_shape", "shorts_like_photo_size", "shorts_like_photo_rim", "shorts_like_photo_big_heart"]], ["Shorts seekbar", ["shorts_seekbar_position_percent", "shorts_seekbar_side_margin"]]],
  // DeArrow: the titles are a box (AREAS.dearrow, list-fit.js), the thumbnails one block in the same place order
  dearrow: [["Thumbnails from DeArrow", ["dearrow_thumbnail_stills_about", "dearrow_thumbnail_home", "dearrow_thumbnail_subscription", "dearrow_thumbnail_search", "dearrow_thumbnail_player", "dearrow_thumbnail_library", "dearrow_thumbnail_stills_time"]]],
}).map(([s, caps]) => [s, caps.map(([cap, ks]) => [cap, ks.map(layoutKey)])]));
// RELATED: related settings sit together in a tab's list (the three Shorts speed settings were apart),
// whatever their parts' places in the preview and whether they have a preview at all: each group lands,
// in this order, where its first member would be. A member without a preview leaves "More settings" for
// its group; a group with no previewed member stays together under "More settings". Members in another
// tab, or that are sub-options, are left where they are. One table for every tab (a screen with LAYOUT
// captions orders its captioned settings by LAYOUT afterwards). Sub-settings of one parent keep a group's order too (buildKids).
const RELATED = [
  // Shorts
  ["shorts_playback_speed_default", "shorts_remember_playback_speed", "shorts_playback_speed_flyout_button"],
  ["shorts_autoplay", "shorts_autoplay_background", "shorts_disable_background_playback"],
  ["hide_shorts_flyout_audio_track", "hide_shorts_flyout_captions", "shorts_download_flyout_button"],
  // what the Shorts feed brings next when you swipe
  ["hide_shorts_posts", "disable_shorts_horizontal_swiping", "enable_shorts_incognito_scrolling"],
  // Player controls: the two casting settings side by side (the Cast button itself is in the Top area box)
  ["cast_ad_free_cast_menu", "cast_ad_free_quality", "cast_ad_free_codecs", "restore_old_cast_behavior"],
  // Watch page: the title, and what a tap on it does
  ["copy_video_title", "show_full_video_title"],
  // Video & audio
  ["playback_speed_default", "custom_speed_menu", "remember_playback_speed_last_selected", "disable_playback_speed_music", "playback_speed_channel_whitelist"],
  // (Shorts quality right under video quality, Dec 11)
  ["video_quality_default_wifi", "video_quality_default_mobile", "remember_video_quality_last_selected", "prioritize_video_quality", "advanced_video_quality_menu", "hide_premium_video_quality",
    "shorts_quality_default_wifi", "shorts_quality_default_mobile", "remember_shorts_quality_last_selected"],
  ["video_delay", "video_delay_bluetooth_only"],
  // Watch page: Ambient mode first, its fullscreen switch next to it, then Enhanced (which replaces it) with its options
  ["disable_ambient_mode", "bypass_ambient_mode_restrictions", "disable_fullscreen_ambient_mode", "enhanced_ambient_mode"],
  // Behaviour
  ["autoplay_control", "reverse_playlist_autoplay", "play_all_button_reverse", "restore_old_playlist_button"], // (the playlist's button with the playlist settings)
  ["do_not_remember_loop_video", "loop_count", "loop_count_clear"],
  ["download_force_4k", "download_mode"],
  // (Yandex: the voice first, then what stands in for it, how it is reached, and the account only the live voice needs)
  ["vot_yandex_voice", "vot_yandex_fallback", "vot_yandex_account", "vot_yandex_server", "vot_yandex_custom_server"],
  // Look
  ["theme_colors", "theme_color_dark", "theme_color_dark_custom", "theme_color_light", "theme_color_light_custom", "theme_color_change_foreground"],
  ["custom_font_type", "custom_font_file"],
  ["gradient_loading_screen", "splash_screen_style", "splash_screen_duration"],
  ["series_tracker", "series_tracker_completion", "series_tracker_backup"],
  // (Feed: its captions in LAYOUT.feed keep its related settings together, in their order)
].map(g => g.map(layoutKey));
// MISC_GROUP: Miscellaneous cards that go in one of its groups although Morphe lists them among the screen's own (Dec 11,
// Max, UX review: the debug switches join the Debugging group): key -> the group's name
const MISC_GROUP = layoutKeyed({ debug_litho: "Debugging", debug_save_push_notifications: "Debugging", debug_saved_push_notifications: "Debugging" });
// NEXT_TO: settings that belong right after another one wherever their own parts sit: key -> the key it follows
const NEXT_TO = layoutKeyed({ custom_speed_menu: "playback_speed_default", hide_disabled_comments_button: "hide_comments_button" }, layoutKey); // (the Comments button when the video's comments are off)
// SAME_SLOT: a part drawn in another part's slot, one at a time (the top bar's Notifications button where Create
// is, by the swap: also MANUAL_PARENT, NO_NEST) takes that slot's place in the list when it isn't drawn (it sat
// with the navigation bar's cards): key -> the key whose place it takes
const SAME_SLOT = layoutKeyed({ hide_toolbar_notification_button: "hide_toolbar_create_button", hide_toolbar_create_button: "hide_toolbar_notification_button" }, layoutKey);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { LAYOUT, MAIN_SWITCH, MANUAL_PARENT, MISC_GROUP, MISC_HOME, NEXT_TO, NO_NEST, RELATED, SAME_SLOT, SCREEN_TOP };
expose({
  LAYOUT: () => LAYOUT,
  MAIN_SWITCH: () => MAIN_SWITCH,
  MANUAL_PARENT: () => MANUAL_PARENT,
  MISC_GROUP: () => MISC_GROUP,
  MISC_HOME: () => MISC_HOME,
  NEXT_TO: () => NEXT_TO,
  NO_NEST: () => NO_NEST,
  RELATED: () => RELATED,
  SAME_SLOT: () => SAME_SLOT,
  SCREEN_TOP: () => SCREEN_TOP,
  layoutKey: () => layoutKey,
  layoutKeyed: () => layoutKeyed,
});
