/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/reddit/shared/RedditConstants.kt

package app.zaxor.patches.reddit.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object RedditConstants {
    const val PACKAGE_NAME = "com.reddit.frontpage"
    const val CLONE_PACKAGE_NAME = "com.reddit.frontpage.x0r"
    const val EXTENSION_FILE = "extensions/reddit.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/reddit/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}RedditHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.reddit.RedditSettingsActivity"
    const val APP_CLASS = "Lcom/reddit/frontpage/FrontpageApplication;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Reddit",
        packageName = PACKAGE_NAME,
        description = "Reddit with KazeXor 18-patch clean-room Aurora suite: External Browser Redirect, Tracking Link Sanitizer, Promoted & Read Feed Declutter, Rainbow Comment Threads, Auto-Scroll & Volume Nav, Gallery/Redgifs Saver, Mature Gate Bypass, Translator, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0xFF4500,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "2026.50.0", minSdk = 32),
        ),
    )
}

internal object RedditFeatureId {
    const val SETTINGS_HUB = "rd_settings_hub"
    const val EXTERNAL_BROWSER = "rd_external_browser"
    const val PROMOTED_FILTER = "rd_promoted_filter"
    const val LINK_SANITIZER = "rd_link_sanitizer"
    const val ANTIPHISHING_GUARD = "rd_antiphishing_guard"
    const val TELEMETRY_SHIELD = "rd_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "rd_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "rd_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "rd_flip_panic"
    const val OLED_BLACK = "rd_oled_black"
    const val BEDTIME_DIMMER = "rd_bedtime_dimmer"
    const val REFRESH_120HZ = "rd_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "rd_keep_awake"
    const val DOUBLE_BACK_EXIT = "rd_double_back_exit"
    const val CLONE_PACKAGE = "rd_clone_package"
    const val CUSTOM_APP_NAME = "rd_custom_app_name"
    const val PLAY_STORE_SHIELD = "rd_play_store_shield"
    const val IMAGE_WATERMARK_REMOVER = "rd_image_watermark_remover"
    const val AUTOMOD_COLLAPSER = "rd_automod_collapser"
    const val RECOMMENDED_AI_HIDER = "rd_recommended_ai_hider"
    const val SPOILER_KEYWORD_SHIELD = "rd_spoiler_keyword_shield"
    const val SHAKE_REPORT_SILENCER = "rd_shake_report_silencer"
    const val MEDIA_AUDIO_DOWNLOADER = "rd_media_audio_downloader"
    const val COMPACT_MONOSPACE_READER = "rd_compact_monospace_reader"
    const val AUTO_EXPAND_JUMP_PARENT = "rd_auto_expand_jump_parent"
    const val ANONYMOUS_BROWSING_TOGGLE = "rd_anonymous_browsing_toggle"
    const val HIDE_NFT_AVATAR_FRAMES = "rd_hide_nft_avatar_frames"
    const val JOIN_COMMUNITY_NAG_HIDER = "rd_join_community_nag_hider"
    const val DISABLE_VIDEO_AUTONEXT = "rd_disable_video_autonext"
    const val HIGH_CONTRAST_LINKS_QUOTES = "rd_high_contrast_links"
    const val SCROLL_TOP_DOUBLETAP = "rd_scroll_top_doubletap"
    const val HIDE_AWARDS_GOLD_BUTTONS = "rd_hide_awards_gold"
    const val HIDE_TRENDING_SEARCH_BANNER = "rd_hide_trending_search"
    const val DISABLE_VOTE_HAPTICS = "rd_disable_vote_haptics"
    const val LONGFORM_READING_COMFORT = "rd_longform_reading"
    const val CLEAN_SHARE_URL_SANITIZER = "rd_clean_share_url"
    const val HIDE_RELATED_POSTS_FOOTER = "rd_hide_related_posts_footer"
    const val QUIET_GIF_STICKER_REPLIES = "rd_quiet_gif_sticker_replies"
    const val HIDE_RECENTLY_VISITED_SIDEBAR = "rd_hide_recently_visited"
    const val DISABLE_MIDSCROLL_REFRESH = "rd_disable_midscroll_refresh"
    const val CELLULAR_GIF_VIDEO_MUTE = "rd_cellular_gif_video_mute"
    const val COMMENT_RAINBOW_INDENT = "rd_comment_rainbow_indent"
    const val COLLAPSE_ALL_COMMENTS = "rd_collapse_all_comments"
    const val REMEMBER_COLLAPSED_COMMENTS = "rd_remember_collapsed_comments"
    const val PARENT_COMMENT_JUMPER = "rd_parent_comment_jumper"
    const val QUICK_COPY_TEXT = "rd_quick_copy_text"
    const val DOUBLE_TAP_UPVOTE = "rd_double_tap_upvote"
    const val VOLUME_KEY_NAV = "rd_volume_key_nav"
    const val FEED_AUTO_SCROLL = "rd_feed_auto_scroll"
    const val POST_DETAIL_SWIPE_GUARD = "rd_post_detail_swipe_guard"
    const val FULLSCREEN_REPLY_COMPACT = "rd_fullscreen_reply_compact"
    const val HIDE_READ_POSTS = "rd_hide_read_posts"
    const val HIDE_CROSSPOSTS = "rd_hide_crossposts"
    const val HIDE_METRICS_AND_COUNTS = "rd_hide_metrics_and_counts"
    const val HIDE_FLAIRS_AND_BADGES = "rd_hide_flairs_and_badges"
    const val HIDE_HIGHLIGHTS_STREAMS = "rd_hide_highlights_streams"
    const val CUSTOMIZE_BOTTOM_NAV = "rd_customize_bottom_nav"
    const val PIN_BOTTOM_NAV_BAR = "rd_pin_bottom_nav_bar"
    const val DISABLE_FEED_AUTO_REFRESH = "rd_disable_feed_auto_refresh"
    const val LAUNCH_TAB_AND_R_ALL = "rd_launch_tab_and_r_all"
    const val HIDE_SEARCH_ASK_CLUTTER = "rd_hide_search_ask_clutter"
    const val MEDIA_VIEWER_BLACK_LOCK = "rd_media_viewer_black_lock"
    const val GALLERY_AND_REDGIFS_SAVER = "rd_gallery_and_redgifs_saver"
    const val FEED_MEDIA_SIZE_CONTROL = "rd_feed_media_size_control"
    const val DISABLE_VIDEO_AUTOPLAY = "rd_disable_video_autoplay"
    const val SKIP_MATURE_GATE = "rd_skip_mature_gate"
    const val STRICT_NSFW_BLOCKER = "rd_strict_nsfw_blocker"
    const val AUTO_TRANSLATE_CONTENT = "rd_auto_translate_content"
    const val RECOVER_DELETED_CONTENT = "rd_recover_deleted_content"
    const val SHOW_FEED_SELFTEXT_FLAIRS = "rd_show_feed_selftext_flairs"
    const val USER_INSIGHTS_PILLS = "rd_user_insights_pills"
    const val SEARCH_HIDDEN_PROFILES = "rd_search_hidden_profiles"
    const val FINER_TEXT_AND_FONT = "rd_finer_text_and_font"
    const val TRANSPARENT_BARS_IMMERSIVE = "rd_transparent_bars_immersive"
    const val TABLET_GRID_SIDE_PANEL = "rd_tablet_grid_side_panel"
    const val NETWORK_PROXY_AND_QUIC = "rd_network_proxy_and_quic"
    const val NOTIFICATION_PHONELINK_FIX = "rd_notification_phonelink_fix"
    const val DEBUG_FLAGS_CRASH_LOG = "rd_debug_flags_crash_log"
}
