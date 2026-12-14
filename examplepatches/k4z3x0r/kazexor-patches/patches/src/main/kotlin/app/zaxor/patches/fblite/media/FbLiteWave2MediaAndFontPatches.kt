/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/media/FbLiteWave2MediaAndFontPatches.kt
// Kotlin / Morphe Patcher / 7 Clean-Room Facebook Lite Wave 2 Reels, Download, Profile Routing, System Font & Focus patches

package app.zaxor.patches.fblite.media

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_MEDIA_UX
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied

@Suppress("unused")
val fbLiteReelsDoubleTapTimeSkipPatch = bytecodePatch(
    name = "Facebook Lite Reels Double-Tap Time Skip",
    description = "Double-tap the left or right half of any video or Reel to seek backward or forward by 5s/10s/15s with an on-screen HUD.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.REELS_DOUBLE_TAP_SEEK) }
}

@Suppress("unused")
val fbLiteShortVideoScrubberBarPatch = bytecodePatch(
    name = "Facebook Lite Short Video Scrubber Bar",
    description = "Overlays a compact seek bar and quick skip buttons on Reels and short videos whenever native playback controls are hidden.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.SHORT_VIDEO_SCRUBBER) }
}

@Suppress("unused")
val fbLiteMediaDownloaderAndAutoAdvancePatch = bytecodePatch(
    name = "Facebook Lite Media Downloader And Auto-Advance",
    description = "Adds an HD/SD quality video download picker (Downloads/FacebookLiteX0R/) and optional auto-advance to the next Reel.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.MEDIA_DOWNLOAD_AUTONEXT) }
}

@Suppress("unused")
val fbLiteDirectCreatorProfileRouterPatch = bytecodePatch(
    name = "Facebook Lite Direct Creator Profile Router",
    description = "Bypasses standalone or empty creator Reels shells and routes directly to the creator's main profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.DIRECT_CREATOR_PROFILE) }
}

@Suppress("unused")
val fbLiteNativeSystemFontOverridePatch = bytecodePatch(
    name = "Facebook Lite Native System Font Override",
    description = "Blocks downloaded Meta fonts (Optimistic, Instagram Sans) and renders news feed posts and comments using Android's native system typeface.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.SYSTEM_FONT_OVERRIDE) }
}

@Suppress("unused")
val fbLiteExclusiveTextCopyStudioPatch = bytecodePatch(
    name = "Facebook Lite Exclusive Text Copy Studio",
    description = "Unlocks native text selection and clipboard copying across news feed posts and comment threads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.COPY_TRANSLATE_STUDIO) }
}

@Suppress("unused")
val fbLiteDoomscrollFocusGuardPatch = bytecodePatch(
    name = "Facebook Lite Doomscroll Focus Guard",
    description = "Tracks continuous foreground browsing duration and triggers a gentle break reminder when your focus limit is reached.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.DOOMSCROLL_GUARD) }
}
