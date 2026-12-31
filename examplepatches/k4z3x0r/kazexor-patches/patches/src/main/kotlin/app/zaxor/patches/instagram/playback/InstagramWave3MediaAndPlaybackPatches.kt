/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt
// Kotlin / Morphe Patcher / 10 Instagram Media, Zoom, Reels & Story Power patches

package app.zaxor.patches.instagram.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_AUDIO_FOCUS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramForceSdrAntiHdrPatch = bytecodePatch(
    name = "Instagram Force SDR & Anti-HDR Brightness Guard",
    description = "Enforces comfortable SDR color presentation and caps sudden HDR peak brightness boosts on Reels and feed photos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FORCE_SDR_ANTI_HDR)
    }
}

@Suppress("unused")
val instagramPinchZoomFullResViewerPatch = bytecodePatch(
    name = "Instagram Pinch-to-Zoom & Full-Res Photo Viewer",
    description = "Unlocks full-resolution image display, pinch/long-press zoom on feed, comments, and Reels, plus full-screen profile avatar inspection. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PINCH_ZOOM_FULLRES_VIEWER)
    }
}

@Suppress("unused")
val instagramSmartNamingBatchSaverPatch = bytecodePatch(
    name = "Instagram Smart Media Naming & Batch Carousel Saver",
    description = "Saves photos, Reels, Carousels, Highlights, and comment images with clean @username_YYYYMMDD naming into per-author subfolders with external downloader handoff. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SMART_NAMING_BATCH_SAVER)
    }
}

@Suppress("unused")
val instagramReelsScrollLockQuotaPatch = bytecodePatch(
    name = "Instagram Reels Scroll Lock & Session Quota Guard",
    description = "Enforces Single-Reel scroll lock or a strict per-session Reels viewing quota backed by a 5-second Conscious Gate pause. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REELS_SCROLL_LOCK_QUOTA)
    }
}

