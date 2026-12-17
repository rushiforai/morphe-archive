/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt
// Kotlin / Morphe Patcher / 10 Clean-Room Instagram Media, Zoom, Reels & Story Power patches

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
val instagramReelsSeekFeed2xHoldPatch = bytecodePatch(
    name = "Instagram Reels Double-Tap Seek & Feed 2x Hold",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REELS_SEEK_FEED_2X_HOLD)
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

@Suppress("unused")
val instagramBackgroundAudioLivePipPatch = bytecodePatch(
    name = "Instagram Background Audio & Clean Live PiP",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BACKGROUND_AUDIO_LIVE_PIP)
    }
}

@Suppress("unused")
val instagramStartWithSoundAutoScrollPatch = bytecodePatch(
    name = "Instagram Start Media With Sound & Auto-Scroll",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.START_WITH_SOUND_AUTOSCROLL)
    }
}

@Suppress("unused")
val instagramReelsAudioCaptionExtractorPatch = bytecodePatch(
    name = "Instagram Reels Audio Track & Caption Extractor",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REELS_AUDIO_CAPTION_EXTRACTOR)
    }
}

@Suppress("unused")
val instagramStoryLoopMentionsLedgerPatch = bytecodePatch(
    name = "Instagram Story Loop, Mentions & Viewer Ledger",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_LOOP_MENTIONS_LEDGER)
    }
}

@Suppress("unused")
val instagramUploadExifStripperHdrPatch = bytecodePatch(
    name = "Instagram Upload EXIF Stripper & HDR Preservation",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.UPLOAD_EXIF_STRIPPER_HDR)
    }
}
