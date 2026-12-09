// patches/src/main/kotlin/app/zaxor/patches/reddit/shared/RedditConstants.kt
// Kotlin / Morphe Patcher 2.7 / Constants & multi-version compatibility for Reddit X0R

package app.zaxor.patches.reddit.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object RedditConstants {
    const val PACKAGE_REDDIT = "com.reddit.frontpage"
    const val EXTENSION_MPE = "extensions/reddit.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/reddit/"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/reddit/RedditSettings;"
    const val RUNTIME_CLASS = "Lapp/zaxor/extension/reddit/RedditRuntime;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/reddit/RedditHooks;"
    const val AD_INTERCEPTOR_CLASS = "Lapp/zaxor/extension/reddit/RedditAdBlockInterceptor;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.reddit.RedditSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Ads"
    const val CATEGORY_FEED = "Feed & Filters"
    const val CATEGORY_UI = "Interface & Nav"
    const val CATEGORY_BEHAVIOR = "Behavior"
    const val CATEGORY_SYSTEM = "Display & System"

    val REDDIT_SIGNATURES = setOf(
        "970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f",
    )

    val COMPATIBILITY_REDDIT = Compatibility(
        name = "Reddit",
        packageName = PACKAGE_REDDIT,
        apkFileType = ApkFileType.APKM,
        signatures = REDDIT_SIGNATURES,
        targets = listOf(
            AppTarget(version = "2026.49.0", minSdk = 29),
            AppTarget(version = "2026.48.2", minSdk = 29),
            AppTarget(version = "2026.48.0", minSdk = 29),
            AppTarget(version = "2026.47.0", minSdk = 29),
            AppTarget(version = "2026.46.0", minSdk = 29),
            AppTarget(version = "2026.44.0", minSdk = 29),
            AppTarget(version = null, minSdk = 29),
        ),
    )
}

internal enum class RedditFeatureId(val id: String) {
    REMOVE_ADS_TELEMETRY("remove_ads_telemetry"),
    OPEN_LINKS_DIRECTLY("open_links_directly"),
    SANITIZE_SHARE_LINKS("sanitize_share_links"),
    DISABLE_SCREENSHOT_BANNER("disable_screenshot_banner"),
    DISABLE_QUIC("disable_quic"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    AUTOMOD_COMMENTS("automod_comments"),
    KEYWORD_CONTENT_FILTER("keyword_content_filter"),
    BLOCK_NSFW_CONTENT("block_nsfw_content"),
    HIDE_RELATED_POSTS("hide_related_posts"),
    HIDE_VIDEOS_FOR_YOU("hide_videos_for_you"),
    HIDE_VIEW_COUNTS("hide_view_counts"),
    HIDE_AWARDS("hide_awards"),
    HIDE_CROSSPOST("hide_crosspost"),
    HIDE_SCORES("hide_scores"),
    HIDE_SHARE_COUNT("hide_share_count"),
    HIDE_COMMUNITY_BADGES("hide_community_badges"),
    HIDE_USER_FLAIRS("hide_user_flairs"),
    HIDE_COMMUNITY_HIGHLIGHTS("hide_community_highlights"),
    HIDE_COMMUNITY_MENU_BADGE("hide_community_menu_badge"),
    HIDE_ANSWERS_AND_ASK("hide_answers_and_ask"),
    DISABLE_BOTTOM_NAV_AUTOHIDE("disable_bottom_nav_autohide"),
    DISABLE_HOME_SWIPE("disable_home_swipe"),
    DISABLE_POST_SWIPE("disable_post_swipe"),
    TRANSPARENT_NAV_BAR("transparent_nav_bar"),
    DISABLE_HOME_REDIRECT("disable_home_redirect"),
    DISABLE_AUTO_REFRESH("disable_auto_refresh"),
    ENABLE_GUEST_MODE("enable_guest_mode"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
    CLONE_PACKAGE_BRANDING("clone_package_branding"),
}
