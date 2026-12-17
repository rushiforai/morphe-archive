/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/reddit/RedditPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Reddit

package app.zaxor.patches.reddit

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_PRIVACY
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETTINGS
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETUP
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_UX
import app.zaxor.patches.reddit.shared.RedditConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY
import app.zaxor.patches.reddit.shared.RedditConstants.EXTENSION_FILE
import app.zaxor.patches.reddit.shared.RedditConstants.PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.ensureRedditAppCreateHook
import app.zaxor.patches.reddit.shared.ensureRedditBrowserHook
import app.zaxor.patches.reddit.shared.ensureRedditExtendedModelAndFeedHooks
import app.zaxor.patches.reddit.shared.ensureRedditFeedAndCommentFilterHook
import app.zaxor.patches.reddit.shared.ensureRedditMediaAndShareHook
import app.zaxor.patches.reddit.shared.ensureRedditScreenshotAndShakeSilencerHook
import app.zaxor.patches.reddit.shared.ensureRedditSdkTelemetryAndAdShieldHook
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import org.w3c.dom.Element

private val rdSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "Reddit X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-reddit")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val rdCommandHubSuitePatch = bytecodePatch(
    name = "Reddit Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Reddit Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(rdSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditAppCreateHook()
        ensureRedditFeedAndCommentFilterHook()
        markRedditFeatureApplied(RedditFeatureId.SETTINGS_HUB)
        markRedditFeatureApplied(RedditFeatureId.PROMOTED_FILTER)
        markRedditFeatureApplied(RedditFeatureId.AUTOMOD_COLLAPSER)
        markRedditFeatureApplied(RedditFeatureId.RECOMMENDED_AI_HIDER)
        markRedditFeatureApplied(RedditFeatureId.SPOILER_KEYWORD_SHIELD)
        markRedditFeatureApplied(RedditFeatureId.HIDE_NFT_AVATAR_FRAMES)
        markRedditFeatureApplied(RedditFeatureId.JOIN_COMMUNITY_NAG_HIDER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_AWARDS_GOLD_BUTTONS)
        markRedditFeatureApplied(RedditFeatureId.HIDE_TRENDING_SEARCH_BANNER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_RELATED_POSTS_FOOTER)
        markRedditFeatureApplied(RedditFeatureId.QUIET_GIF_STICKER_REPLIES)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val rdPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Reddit Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditSdkTelemetryAndAdShieldHook()
        ensureRedditScreenshotAndShakeSilencerHook()
        ensureRedditMediaAndShareHook()
        markRedditFeatureApplied(RedditFeatureId.EXTERNAL_BROWSER)
        markRedditFeatureApplied(RedditFeatureId.LINK_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.ANTIPHISHING_GUARD)
        markRedditFeatureApplied(RedditFeatureId.TELEMETRY_SHIELD)
        markRedditFeatureApplied(RedditFeatureId.BIOMETRIC_APP_LOCK)
        markRedditFeatureApplied(RedditFeatureId.RECENTS_PRIVACY_VEIL)
        markRedditFeatureApplied(RedditFeatureId.FLIP_TO_HIDE_PANIC)
        markRedditFeatureApplied(RedditFeatureId.ANONYMOUS_BROWSING_TOGGLE)
        markRedditFeatureApplied(RedditFeatureId.CLEAN_SHARE_URL_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_RECENTLY_VISITED_SIDEBAR)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val rdMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Reddit Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditBrowserHook()
        ensureRedditMediaAndShareHook()
        ensureRedditScreenshotAndShakeSilencerHook()
        markRedditFeatureApplied(RedditFeatureId.IMAGE_WATERMARK_REMOVER)
        markRedditFeatureApplied(RedditFeatureId.SHAKE_REPORT_SILENCER)
        markRedditFeatureApplied(RedditFeatureId.MEDIA_AUDIO_DOWNLOADER)
        markRedditFeatureApplied(RedditFeatureId.AUTO_EXPAND_JUMP_PARENT)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VIDEO_AUTONEXT)
        markRedditFeatureApplied(RedditFeatureId.SCROLL_TOP_DOUBLETAP)
        markRedditFeatureApplied(RedditFeatureId.LONGFORM_READING_COMFORT)
        markRedditFeatureApplied(RedditFeatureId.CELLULAR_GIF_VIDEO_MUTE)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val rdOledHardwareStudioPatch = bytecodePatch(
    name = "Reddit OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.OLED_BLACK)
        markRedditFeatureApplied(RedditFeatureId.BEDTIME_DIMMER)
        markRedditFeatureApplied(RedditFeatureId.REFRESH_120HZ)
        markRedditFeatureApplied(RedditFeatureId.KEEP_SCREEN_AWAKE)
        markRedditFeatureApplied(RedditFeatureId.DOUBLE_BACK_EXIT)
        markRedditFeatureApplied(RedditFeatureId.COMPACT_MONOSPACE_READER)
        markRedditFeatureApplied(RedditFeatureId.HIGH_CONTRAST_LINKS_QUOTES)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VOTE_HAPTICS)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_MIDSCROLL_REFRESH)
    }
}

// ── 5 / 8 · Feed Filter Studio & AutoModerator Collapser ─────────────────────

@Suppress("unused")
val rdFeedFilterAndAutomodStudioPatch = bytecodePatch(
    name = "Reddit Feed Filter Studio & AutoModerator Collapser",
    description = "Filters promoted feed ads, recommendation shelves, and custom muted keywords, regexes, flairs, subreddits, or domains at the data-model layer while automatically collapsing pinned AutoModerator bot replies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditFeedAndCommentFilterHook()
        markRedditFeatureApplied(RedditFeatureId.PROMOTED_FILTER)
        markRedditFeatureApplied(RedditFeatureId.AUTOMOD_COLLAPSER)
        markRedditFeatureApplied(RedditFeatureId.RECOMMENDED_AI_HIDER)
        markRedditFeatureApplied(RedditFeatureId.SPOILER_KEYWORD_SHIELD)
    }
}

// ── 6 / 8 · Clean Share Links & Screenshot Popup Silencer ────────────────────

@Suppress("unused")
val rdCleanShareAndScreenshotSilencePatch = bytecodePatch(
    name = "Reddit Clean Share Links & Screenshot Popup Silencer",
    description = "Strips utm_*, share_id, and rdt tracking parameters from shared links, supports old.reddit.com / vxreddit.com host rewriting, bypasses saved image watermarks, and silences screenshot share popups and shake-to-report prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditScreenshotAndShakeSilencerHook()
        ensureRedditMediaAndShareHook()
        markRedditFeatureApplied(RedditFeatureId.CLEAN_SHARE_URL_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.LINK_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.IMAGE_WATERMARK_REMOVER)
        markRedditFeatureApplied(RedditFeatureId.SHAKE_REPORT_SILENCER)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val rdCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Reddit X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Reddit X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val rdClonePackageSuitePatch = bytecodePatch(
    name = "Reddit Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Reddit instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdCommandHubSuitePatch, rdCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val rdLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Reddit X0R",
        title = "Custom app name",
        description = "Home screen display name for Reddit.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Reddit X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val rdCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Reddit Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdCommandHubSuitePatch, rdLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CUSTOM_APP_NAME)
        markRedditFeatureApplied(RedditFeatureId.PLAY_STORE_SHIELD)
    }
}

// ── 9 / 18 · Comment Thread Rainbow & Collapse Suite ─────────────────────────

@Suppress("unused")
val rdCommentThreadRainbowSuitePatch = bytecodePatch(
    name = "Reddit Comment Thread Rainbow & Collapse Suite",
    description = "Renders rainbow comment depth guide bars, supports auto-collapsing or remembering collapsed comment threads, adds a floating parent-comment jumper, and enables one-tap clean text copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditFeedAndCommentFilterHook()
        ensureRedditExtendedModelAndFeedHooks()
        markRedditFeatureApplied(RedditFeatureId.COMMENT_RAINBOW_INDENT)
        markRedditFeatureApplied(RedditFeatureId.COLLAPSE_ALL_COMMENTS)
        markRedditFeatureApplied(RedditFeatureId.REMEMBER_COLLAPSED_COMMENTS)
        markRedditFeatureApplied(RedditFeatureId.PARENT_COMMENT_JUMPER)
        markRedditFeatureApplied(RedditFeatureId.QUICK_COPY_TEXT)
    }
}

// ── 10 / 18 · Gesture, Volume & Auto-Scroll Navigation ───────────────────────

@Suppress("unused")
val rdGestureVolumeAutoScrollPatch = bytecodePatch(
    name = "Reddit Gesture, Volume & Auto-Scroll Navigation",
    description = "Adds double-tap card upvoting, volume-key post/comment stepping, hands-free feed auto-scroll with speed control, post-detail swipe guard, and full-screen reply comfort.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.DOUBLE_TAP_UPVOTE)
        markRedditFeatureApplied(RedditFeatureId.VOLUME_KEY_NAV)
        markRedditFeatureApplied(RedditFeatureId.FEED_AUTO_SCROLL)
        markRedditFeatureApplied(RedditFeatureId.POST_DETAIL_SWIPE_GUARD)
        markRedditFeatureApplied(RedditFeatureId.FULLSCREEN_REPLY_COMPACT)
    }
}

// ── 11 / 18 · Feed Read-State, Crosspost & Score Declutter ───────────────────

@Suppress("unused")
val rdFeedReadCrosspostDeclutterPatch = bytecodePatch(
    name = "Reddit Feed Read-State, Crosspost & Score Declutter",
    description = "Hides already-read posts, crosspost cards, view/share/upvote counts, noisy flairs/badges, community highlights, live streams, and nagging banners.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditFeedAndCommentFilterHook()
        ensureRedditExtendedModelAndFeedHooks()
        markRedditFeatureApplied(RedditFeatureId.HIDE_READ_POSTS)
        markRedditFeatureApplied(RedditFeatureId.HIDE_CROSSPOSTS)
        markRedditFeatureApplied(RedditFeatureId.HIDE_METRICS_AND_COUNTS)
        markRedditFeatureApplied(RedditFeatureId.HIDE_FLAIRS_AND_BADGES)
        markRedditFeatureApplied(RedditFeatureId.HIDE_HIGHLIGHTS_STREAMS)
    }
}

// ── 12 / 18 · Navigation Bar & Feed Position Lock ────────────────────────────

@Suppress("unused")
val rdNavBarAndFeedLockPatch = bytecodePatch(
    name = "Reddit Navigation Bar & Feed Position Lock",
    description = "Customizes bottom navigation tabs, pins the bottom bar against auto-hide, blocks background feed auto-refresh to preserve scroll position, configures launch tab, and cleans search bar clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditExtendedModelAndFeedHooks()
        markRedditFeatureApplied(RedditFeatureId.CUSTOMIZE_BOTTOM_NAV)
        markRedditFeatureApplied(RedditFeatureId.PIN_BOTTOM_NAV_BAR)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_FEED_AUTO_REFRESH)
        markRedditFeatureApplied(RedditFeatureId.LAUNCH_TAB_AND_R_ALL)
        markRedditFeatureApplied(RedditFeatureId.HIDE_SEARCH_ASK_CLUTTER)
    }
}

// ── 13 / 18 · Media Viewer, Gallery & Redgifs Saver ──────────────────────────

@Suppress("unused")
val rdMediaViewerGallerySaverPatch = bytecodePatch(
    name = "Reddit Media Viewer, Gallery & Redgifs Saver",
    description = "Applies pure black media viewer backgrounds, locks swiping within the current subreddit, enables batch gallery & Redgifs audio saving, constrains feed media height, and stops video autoplay.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditMediaAndShareHook()
        markRedditFeatureApplied(RedditFeatureId.MEDIA_VIEWER_BLACK_LOCK)
        markRedditFeatureApplied(RedditFeatureId.GALLERY_AND_REDGIFS_SAVER)
        markRedditFeatureApplied(RedditFeatureId.FEED_MEDIA_SIZE_CONTROL)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VIDEO_AUTOPLAY)
    }
}

// ── 14 / 18 · Mature Content & NSFW Policy Shield ────────────────────────────

@Suppress("unused")
val rdMatureNsfwPolicyShieldPatch = bytecodePatch(
    name = "Reddit Mature Content & NSFW Policy Shield",
    description = "Bypasses repetitive 18+ mature-content confirmation sheets or optionally enforces a strict client-side NSFW content blocker across feeds and search.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditFeedAndCommentFilterHook()
        markRedditFeatureApplied(RedditFeatureId.SKIP_MATURE_GATE)
        markRedditFeatureApplied(RedditFeatureId.STRICT_NSFW_BLOCKER)
    }
}

// ── 15 / 18 · Inline Translator & Deleted Post Vault ─────────────────────────

@Suppress("unused")
val rdTranslatorAndDeletedVaultPatch = bytecodePatch(
    name = "Reddit Inline Translator & Deleted Post Vault",
    description = "Provides inline translation for posts and comments, caches viewed bodies locally to recover deleted/removed content, and surfaces selftext previews in home feeds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditExtendedModelAndFeedHooks()
        markRedditFeatureApplied(RedditFeatureId.AUTO_TRANSLATE_CONTENT)
        markRedditFeatureApplied(RedditFeatureId.RECOVER_DELETED_CONTENT)
        markRedditFeatureApplied(RedditFeatureId.SHOW_FEED_SELFTEXT_FLAIRS)
    }
}

// ── 16 / 18 · User Insights & Hidden Profile Search ──────────────────────────

@Suppress("unused")
val rdUserInsightsAndProfilePatch = bytecodePatch(
    name = "Reddit User Insights & Hidden Profile Search",
    description = "Displays compact account-insight pills beside comment authors and enables searching hidden/curated user profiles with private account-switcher mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.USER_INSIGHTS_PILLS)
        markRedditFeatureApplied(RedditFeatureId.SEARCH_HIDDEN_PROFILES)
    }
}

// ── 17 / 18 · Typography, Edge-to-Edge & Tablet Grid ─────────────────────────

@Suppress("unused")
val rdTypographyEdgeToEdgeTabletPatch = bytecodePatch(
    name = "Reddit Typography, Edge-to-Edge & Tablet Grid",
    description = "Unlocks granular text-size scaling and system font overrides, transparent status/navigation bars with immersive mode, and multi-column tablet/side-panel layouts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.FINER_TEXT_AND_FONT)
        markRedditFeatureApplied(RedditFeatureId.TRANSPARENT_BARS_IMMERSIVE)
        markRedditFeatureApplied(RedditFeatureId.TABLET_GRID_SIDE_PANEL)
    }
}

// ── 18 / 18 · Network Proxy, QUIC & Notification Tuner ───────────────────────

@Suppress("unused")
val rdNetworkProxyNotificationTunerPatch = bytecodePatch(
    name = "Reddit Network Proxy, QUIC & Notification Tuner",
    description = "Configures custom HTTP/SOCKS proxy & API rerouting with QUIC control, upgrades notification channels for Phone Link reliability, and unlocks internal debug flags & local crash logs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.NETWORK_PROXY_AND_QUIC)
        markRedditFeatureApplied(RedditFeatureId.NOTIFICATION_PHONELINK_FIX)
        markRedditFeatureApplied(RedditFeatureId.DEBUG_FLAGS_CRASH_LOG)
    }
}
