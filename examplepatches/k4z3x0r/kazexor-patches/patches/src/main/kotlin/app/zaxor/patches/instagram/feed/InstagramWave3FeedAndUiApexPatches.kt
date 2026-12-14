/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave3FeedAndUiApexPatches.kt
// Kotlin / Morphe Patcher / 10 Clean-Room Instagram Feed, Social, Navigation, Liquid Glass & Eco patches

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramFollowingFirstStartupTabPatch = bytecodePatch(
    name = "Instagram Following-First & Custom Startup Tab",
    description = "Launches Instagram directly into the chronological Following feed or Direct Messages inbox instead of the algorithmic Home feed. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FOLLOWING_FIRST_STARTUP_TAB)
    }
}

@Suppress("unused")
val instagramKeywordBotCommentFilterPatch = bytecodePatch(
    name = "Instagram Smart Keyword & Bot Comment Filter",
    description = "Filters Feed posts, Reels (including AI-labeled, paid partnership, and low-view clips), and spam/bot comments against user-defined offline keywords. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEYWORD_BOT_COMMENT_FILTER)
    }
}

@Suppress("unused")
val instagramExactTimestampsHiddenLikesPatch = bytecodePatch(
    name = "Instagram Exact Timestamps & Hidden Likes Revealer",
    description = "Formats exact post, Reel, and Story publication timestamps and surfaces hidden like counts cleanly on media cards. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXACT_TIMESTAMPS_HIDDEN_LIKES)
    }
}

@Suppress("unused")
val instagramPassiveFriendshipSnapshotPatch = bytecodePatch(
    name = "Instagram Passive Friendship & Unfollower Snapshot",
    description = "Displays mutual-follow indicators and records passive on-device follower diffs with zero API scraping or checkpoint risk. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PASSIVE_FRIENDSHIP_SNAPSHOT)
    }
}

@Suppress("unused")
val instagramGestureGuardsNoDoubleTapPatch = bytecodePatch(
    name = "Instagram Gesture Guards & Double-Tap Like Blocker",
    description = "Disables accidental double-tap likes, swipe-to-camera, tab swiping, accidental comment-tap replies, and unconfirmed pull-to-refresh. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GESTURE_GUARDS_NO_DOUBLETAP)
    }
}

@Suppress("unused")
val instagramExternalBrowserShareDomainPatch = bytecodePatch(
    name = "Instagram External Browser & Custom Share Domain",
    description = "Routes external links to your system browser instead of the in-app webview and rewrites shared URLs to custom preview domains such as vxinstagram. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXTERNAL_BROWSER_SHARE_DOMAIN)
    }
}

@Suppress("unused")
val instagramNavbarNotesCustomizerPatch = bytecodePatch(
    name = "Instagram Navigation Bar & Notes Tray Customizer",
    description = "Hides the Notes tray, Instants shelf, hidden DM requests, and empty bottom gaps while customizing navigation tabs and Saved shortcuts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.NAVBAR_NOTES_CUSTOMIZER)
    }
}

@Suppress("unused")
val instagramLiquidGlassM3ThemePatch = bytecodePatch(
    name = "Instagram Liquid Glass & Material 3 Surface Theme",
    description = "Applies translucent Liquid Glass navigation and chat chrome, Material 3 accent palettes, rounded media corners, and anti-smear dark gray (#121212). [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LIQUID_GLASS_M3_THEME)
    }
}

@Suppress("unused")
val instagramCloseFriendsGuardQuietAlertsPatch = bytecodePatch(
    name = "Instagram Close-Friends Post Guard & Smart Quiet Alerts",
    description = "Confirms before publishing public Stories, masks sensitive notification text, enforces notification grouping, and schedules local DM reminders. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CLOSE_FRIENDS_GUARD_QUIET_ALERTS)
    }
}

@Suppress("unused")
val instagramAutoEcoCacheProHudPatch = bytecodePatch(
    name = "Instagram Auto Eco Mode, Cache Cleaner & Pro Media HUD",
    description = "Throttles background media on cellular or low battery, clears bloated media caches, blocks Meta crash/tracker/popup endpoints, enables Shake-to-Open Hub, and shows a Codec/Bitrate/FPS HUD. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AUTO_ECO_CACHE_PRO_HUD)
        ensureInstagramTigonFilterHook()
    }
}
