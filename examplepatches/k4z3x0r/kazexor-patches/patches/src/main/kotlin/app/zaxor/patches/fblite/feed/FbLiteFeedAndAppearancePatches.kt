/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/feed/FbLiteFeedAndAppearancePatches.kt
// Kotlin / Morphe Patcher / 14 Clean-Room Facebook Lite Feed Declutter, Appearance, Media & Dev Lab patches

package app.zaxor.patches.fblite.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_MEDIA_UX
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied

// --- Feed, Ads & AI Declutter (5) ---

@Suppress("unused")
val fbLiteSponsoredSurfaceFilterPatch = bytecodePatch(
    name = "Facebook Lite Sponsored Surface Filter",
    description = "Live-toggleable view-tree filter that hides Sponsored, Paid partnership, and Promoted cards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.SPONSORED_FILTER) }
}

@Suppress("unused")
val fbLiteMetaAiSurfacePurgePatch = bytecodePatch(
    name = "Facebook Lite Meta AI Surface Purge",
    description = "Hides Meta AI, Ask Meta AI, and Imagine prompt surfaces across Feed and Search.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.META_AI_PURGE) }
}

@Suppress("unused")
val fbLitePymkAndSuggestionsHiderPatch = bytecodePatch(
    name = "Facebook Lite PYMK And Suggestions Hider",
    description = "Hides People You May Know and Suggested for you shelves from the active view tree.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.PYMK_HIDER) }
}

@Suppress("unused")
val fbLiteKeywordContentFilterPatch = bytecodePatch(
    name = "Facebook Lite Keyword Content Filter",
    description = "Filters out feed cards matching custom comma-separated keywords configured inside the Aurora Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.KEYWORD_FILTER) }
}

@Suppress("unused")
val fbLiteUpsellAndBackupNudgeBlockerPatch = bytecodePatch(
    name = "Facebook Lite Upsell And Backup Nudge Blocker",
    description = "Hides Encrypted Backups upsell prompts and cross-app Messenger/Facebook install banners.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.UPSELL_BLOCKER) }
}

// --- Appearance & Display (5) ---

@Suppress("unused")
val fbLitePureBlackOledSurfacePatch = bytecodePatch(
    name = "Facebook Lite Pure Black OLED Surface",
    description = "Applies true #000000 OLED black decor, status bar, and navigation bar colors.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.OLED_BLACK) }
}

@Suppress("unused")
val fbLiteNightBedtimeDimmerPatch = bytecodePatch(
    name = "Facebook Lite Night Bedtime Dimmer",
    description = "Overlays a touch-transparent dimming veil (5%-70%) for comfortable low-light reading.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.BEDTIME_DIMMER) }
}

@Suppress("unused")
val fbLiteHighRefreshRateLockPatch = bytecodePatch(
    name = "Facebook Lite High Refresh Rate Lock",
    description = "Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) for fluid scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.REFRESH_120HZ) }
}

@Suppress("unused")
val fbLiteCustomTypographyScalePatch = bytecodePatch(
    name = "Facebook Lite Custom Typography Scale",
    description = "Scales Facebook Lite font size independently (75%-140%) without changing Android system font settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.FONT_SCALE) }
}

@Suppress("unused")
val fbLiteKeepScreenAwakePatch = bytecodePatch(
    name = "Facebook Lite Keep Screen Awake",
    description = "Prevents the screen from dimming or sleeping while browsing media, Reels, or active calls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.KEEP_SCREEN_AWAKE) }
}

// --- Media, Audio & Labs (4) ---

@Suppress("unused")
val fbLiteReelsAndVideoAutoMutePatch = bytecodePatch(
    name = "Facebook Lite Reels And Video Auto-Mute",
    description = "Mutes media volume once at session entry so Reels and autoplay videos never blare unexpectedly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.VIDEO_AUTO_MUTE) }
}

@Suppress("unused")
val fbLiteEarSafetyVolumeCeilingPatch = bytecodePatch(
    name = "Facebook Lite Ear Safety Volume Ceiling",
    description = "Caps media volume to a user-configured maximum percentage (35%-100%) on resume.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.EAR_VOLUME_CEILING) }
}

@Suppress("unused")
val fbLiteDoubleBackExitGuardPatch = bytecodePatch(
    name = "Facebook Lite Double-Back Exit Guard",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits from Facebook Lite.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.DOUBLE_BACK_EXIT) }
}

@Suppress("unused")
val fbLiteColdStartDeveloperLabPatch = bytecodePatch(
    name = "Facebook Lite Cold-Start Developer Lab",
    description = "Exposes a live inspector for Facebook Lite primary_dex_features cold-start flags and Hook Health telemetry inside the Aurora Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.COLDSTART_DEV_LAB) }
}
