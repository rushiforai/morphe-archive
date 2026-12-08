// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Facebook X0R constants & 52 Zero-Stub Feature IDs

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object FacebookConstants {
    const val PACKAGE_NAME = "com.facebook.katana"
    const val EXTENSION_FILE = "extensions/facebook.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/facebook/"

    /** Excludes ALL Zaxor classes (both extension & shared-ui AuroraComponents) from host bytecode rewrites! */
    const val ZAXOR_EXTENSION_ROOT = "Lapp/zaxor/"

    /** Verified official Meta Platforms V3 (minSdk 33) & Facebook Corp V2/V3 signing certificates on 589.0.0.103.55. */
    const val FACEBOOK_CERT_V3_SHA256 =
        "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    const val FACEBOOK_CERT_LEGACY_SHA256 =
        "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/facebook/FacebookRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/facebook/FacebookSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookHooks;"
    const val SUPERSET_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookSupersetHooks;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/facebook/FacebookWindowController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.facebook.FacebookSettingsActivity"

    const val FACEBOOK_APPLICATION_DESC = "Lcom/facebook/katana/app/FacebookApplication;"
    const val MAIN_TAB_ACTIVITY_DESC = "Lcom/facebook/katana/activity/FbMainTabActivity;"
    const val FEED_UNIT_EDGE_DESC = "Lcom/facebook/graphql/model/GraphQLFeedUnitEdge;"
    const val FEED_STORY_CATEGORY_DESC = "Lcom/crossapp/graphql/facebook/enums/GraphQLFeedStoryCategory;"
    const val GRAPHQL_STORY_DESC = "Lcom/facebook/graphql/model/GraphQLStory;"
    const val BASE_MODEL_WITH_TREE_DESC = "Lcom/facebook/graphql/modelutil/BaseModelWithTree;"
    const val IMMUTABLE_LIST_DESC = "Lcom/google/common/collect/ImmutableList;"
    const val IMMUTABLE_LIST_BUILDER_DESC = "Lcom/google/common/collect/ImmutableList\$Builder;"
    const val BROWSER_LITE_DI_DESC = "Lcom/facebook/browser/litev2/lite/BrowserLiteDIActivity;"
    const val BROWSER_LITE_ORIG_DESC = "Lcom/facebook/browser/lite/BrowserLiteActivity;"
    const val ATTRIBUTION_PROVIDER_DESC = "Lcom/facebook/katana/provider/AttributionIdProvider\$Impl;"
    const val SCREENSHOT_OBSERVER_DESC = "Lcom/facebook/screenshot/ScreenshotContentObserver;"
    const val LIVE_SHARE_DIALOG_MODEL_DESC =
        "Lcom/facebook/facecast/display/sharedialog/utils/LiveStreamingShareDialogModel;"

    const val ORIG_META_PREFIX = "com.facebook."
    const val RENAMED_META_PREFIX = "app.zaxor.facebook."
    const val PERM_APP_COMM = "com.facebook.permission.prod.FB_APP_COMMUNICATION"
    const val PERM_RECEIVER_ACCESS = "com.facebook.receiver.permission.ACCESS"
    const val PERM_APP_COMM_FMT = "com.facebook.permission.%s.FB_APP_COMMUNICATION"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_ADS = "Ads & Commercial Blockers"
    const val CATEGORY_FEED_AI = "Feed, Reels & AI Clean-Up"
    const val CATEGORY_PRIVACY = "Privacy & Anti-Tracking"
    const val CATEGORY_MEDIA_NAV = "Display, Media & Navigation"
    const val CATEGORY_SYSTEM = "System, Security & Coexistence"

    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = PACKAGE_NAME,
        description = "Customize Facebook with Facebook X0R (Aurora X0R v2.1, 53 zero-stub verified patches): Ad Blockers (Sponsored Posts, Sponsored Stories across all 4 bucket sources, Sponsored Profile Posts, 7 Background Ad Prefetch & ML Ranker Jobs, Disable Audience Network, Instant Games Ads, Promotional Notifications Filter), Feed & AI Clean-Up (Suggested/Groups/PYMK, Inline Reels, Meta AI Feed Units & Comment Summaries, Stories Tray, Throwback Memories, Background-Return Refresh Guard, Custom Keyword Filter, Following Feed on Home, Hide Seen Posts, Keep Post Dates, Hide Carrier Data Banners, Hide Reel Interest Prompts), Privacy (Ad Telemetry & Null AttributionIdProvider, Screenshot/Recording Detection Block, Tracking Link Sanitizer, External Browser Redirect, Safe Allow Screenshots, FB Chat Read Receipts & Typing Indicator Block, Don't Save Search History, Don't Send Reel Watch History, Skip Location Prompts, View Stories Anonymously, Original Quality Chat Media), Display & Media (HDR Brightness Clamp, Liquid Glass Floating Tab Bar, Upload Stories HD, 30s Photo Story Music, Save Files to Downloads, Tag Suggestions Only After @, Hide Reels Tab Dot & Tab Badges, Marketplace Seller View Profile, Hide Get Messenger Card), and System (AMOLED Pure Black, OLED Night Dimmer + 120Hz, Biometric/PIN App Lock + Recents Shield, Floating X0R Pill + Double-Back Guard, Turn Off Haptics, System Emoji Font, Stop Update Prompts, Disable Play Store Updates, Meta Family Coexistence + Own-UID Trust Restoration + x86 Start, Side-by-Side Clone). 100% non-root, zero hardcoded Redex names.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0866FF,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(FACEBOOK_CERT_V3_SHA256, FACEBOOK_CERT_LEGACY_SHA256),
        targets = listOf(
            AppTarget(
                version = "589.0.0.103.55",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 707827228,
                ),
                minSdk = 30,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 26,
            ),
        ),
    )
}

internal object FacebookFeatureId {
    // 1. Ads & Commercial Blockers (7)
    const val HIDE_SPONSORED_POSTS = "hide_sponsored_posts"
    const val HIDE_SPONSORED_STORIES = "hide_sponsored_stories"
    const val BLOCK_AD_PREFETCH = "block_ad_prefetch"
    const val DISABLE_AUDIENCE_NETWORK = "disable_audience_network"
    const val BLOCK_INSTANT_GAMES_ADS = "block_instant_games_ads"
    const val HIDE_SPONSORED_PROFILE_POSTS = "hide_sponsored_profile_posts"
    const val BLOCK_PROMO_NOTIFICATIONS = "block_promo_notifications"

    // 2. Feed, Reels & AI Clean-Up (13)
    const val HIDE_SUGGESTED_POSTS = "hide_suggested_posts"
    const val HIDE_FEED_REELS = "hide_feed_reels"
    const val HIDE_META_AI = "hide_meta_ai"
    const val HIDE_STORIES_TRAY = "hide_stories_tray"
    const val HIDE_MEMORIES_CARDS = "hide_memories_cards"
    const val BLOCK_RETURN_REFRESH = "block_return_refresh"
    const val HIDE_POSTS_BY_KEYWORDS = "hide_posts_by_keywords"
    const val FOLLOWING_FEED_HOME = "following_feed_home"
    const val HIDE_SEEN_POSTS = "hide_seen_posts"
    const val KEEP_POST_DATES = "keep_post_dates"
    const val HIDE_META_AI_COMMENT_SUMMARIES = "hide_meta_ai_comment_summaries"
    const val HIDE_CARRIER_BANNERS = "hide_carrier_banners"
    const val HIDE_REEL_INTEREST_PROMPTS = "hide_reel_interest_prompts"

    // 3. Privacy & Anti-Tracking (12)
    const val BLOCK_AD_TELEMETRY = "block_ad_telemetry"
    const val BLOCK_SCREENSHOT_DETECTION = "block_screenshot_detection"
    const val SANITIZE_SHARING_LINKS = "sanitize_sharing_links"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val ALLOW_SCREENSHOTS = "allow_screenshots"
    const val HIDE_CHAT_READ_RECEIPTS = "hide_chat_read_receipts"
    const val HIDE_TYPING_INDICATOR = "hide_typing_indicator"
    const val DONT_SAVE_SEARCH_HISTORY = "dont_save_search_history"
    const val DONT_SEND_REEL_WATCH_HISTORY = "dont_send_reel_watch_history"
    const val SKIP_LOCATION_PROMPTS = "skip_location_prompts"
    const val VIEW_STORIES_ANONYMOUSLY = "view_stories_anonymously"
    const val ORIGINAL_CHAT_MEDIA = "original_chat_media"

    // 4. Display, Media & Navigation (10)
    const val DISABLE_HDR_BRIGHTNESS = "disable_hdr_brightness"
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val UPLOAD_STORIES_HD = "upload_stories_hd"
    const val LONGER_STORY_MUSIC = "longer_story_music"
    const val SAVE_FILES_TO_DOWNLOADS = "save_files_to_downloads"
    const val TAG_SUGGESTIONS_ONLY_AT = "tag_suggestions_only_at"
    const val HIDE_REELS_TAB_DOT = "hide_reels_tab_dot"
    const val HIDE_TAB_BADGES = "hide_tab_badges"
    const val SELLER_VIEW_PROFILE = "seller_view_profile"
    const val HIDE_GET_MESSENGER_CARD = "hide_get_messenger_card"

    // 5. System, Security & Coexistence (10)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val OLED_DIMMER_120HZ = "oled_dimmer_120hz"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val FLOATING_PILL_BACK_GUARD = "floating_pill_back_guard"
    const val TURN_OFF_HAPTICS = "turn_off_haptics"
    const val USE_SYSTEM_EMOJI = "use_system_emoji"
    const val STOP_UPDATE_PROMPTS = "stop_update_prompts"
    const val DISABLE_PLAY_STORE_UPDATES = "disable_play_store_updates"
    const val COEXIST_META_RESTORE_TRUST = "coexist_meta_restore_trust"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL: List<String> = listOf(
        HIDE_SPONSORED_POSTS,
        HIDE_SPONSORED_STORIES,
        BLOCK_AD_PREFETCH,
        DISABLE_AUDIENCE_NETWORK,
        BLOCK_INSTANT_GAMES_ADS,
        HIDE_SPONSORED_PROFILE_POSTS,
        BLOCK_PROMO_NOTIFICATIONS,
        HIDE_SUGGESTED_POSTS,
        HIDE_FEED_REELS,
        HIDE_META_AI,
        HIDE_STORIES_TRAY,
        HIDE_MEMORIES_CARDS,
        BLOCK_RETURN_REFRESH,
        HIDE_POSTS_BY_KEYWORDS,
        FOLLOWING_FEED_HOME,
        HIDE_SEEN_POSTS,
        KEEP_POST_DATES,
        HIDE_META_AI_COMMENT_SUMMARIES,
        HIDE_CARRIER_BANNERS,
        HIDE_REEL_INTEREST_PROMPTS,
        BLOCK_AD_TELEMETRY,
        BLOCK_SCREENSHOT_DETECTION,
        SANITIZE_SHARING_LINKS,
        OPEN_LINKS_EXTERNALLY,
        ALLOW_SCREENSHOTS,
        HIDE_CHAT_READ_RECEIPTS,
        HIDE_TYPING_INDICATOR,
        DONT_SAVE_SEARCH_HISTORY,
        DONT_SEND_REEL_WATCH_HISTORY,
        SKIP_LOCATION_PROMPTS,
        VIEW_STORIES_ANONYMOUSLY,
        ORIGINAL_CHAT_MEDIA,
        DISABLE_HDR_BRIGHTNESS,
        LIQUID_GLASS_TAB_BAR,
        UPLOAD_STORIES_HD,
        LONGER_STORY_MUSIC,
        SAVE_FILES_TO_DOWNLOADS,
        TAG_SUGGESTIONS_ONLY_AT,
        HIDE_REELS_TAB_DOT,
        HIDE_TAB_BADGES,
        SELLER_VIEW_PROFILE,
        HIDE_GET_MESSENGER_CARD,
        AMOLED_DARK_THEME,
        OLED_DIMMER_120HZ,
        BIOMETRIC_APP_LOCK,
        FLOATING_PILL_BACK_GUARD,
        TURN_OFF_HAPTICS,
        USE_SYSTEM_EMOJI,
        STOP_UPDATE_PROMPTS,
        DISABLE_PLAY_STORE_UPDATES,
        COEXIST_META_RESTORE_TRUST,
        CHANGE_PACKAGE_NAME,
    )
}
