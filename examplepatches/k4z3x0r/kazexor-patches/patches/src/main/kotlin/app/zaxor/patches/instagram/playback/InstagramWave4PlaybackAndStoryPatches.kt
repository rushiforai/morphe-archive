/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave4PlaybackAndStoryPatches.kt
// Kotlin / Morphe Patcher / 5 Clean-Room Instagram Codec, Reels Resume, Story Layout & Ambient Glow patches

package app.zaxor.patches.instagram.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramVp9CodecQualityLockPatch = bytecodePatch(
    name = "Instagram VP9 Codec & Playback Quality Lock",
    description = "Requests VP9 over AV1 on compatible devices, locks default streaming resolution, and enforces configurable mobile Data Saver caps. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.VP9_CODEC_QUALITY_LOCK)
    }
}

@Suppress("unused")
val instagramReelsMiniPlayerResumeSleepPatch = bytecodePatch(
    name = "Instagram Reels Mini-Player, Resume & Smart Sleep",
    description = "Controls the mini Reel above comments, opens Reel links on that exact Reel, resumes long videos/Reels/Home position, swipes saved Reels, and lets the screen sleep when paused. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REELS_MINIPLAYER_RESUME_SLEEP)
    }
}

@Suppress("unused")
val instagramStoryBarRingLayoutStudioPatch = bytecodePatch(
    name = "Instagram Story Progress Bar, Ring Size & Layout Studio",
    description = "Thickens the story progress bar, customizes story ring size & timestamp format, smooths story opening, places story buttons below media, and shows story rings on saved posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_BAR_RING_LAYOUT_STUDIO)
    }
}

@Suppress("unused")
val instagramStoryPriorityZoomPlaybackPatch = bytecodePatch(
    name = "Instagram Story Priority Queue & Zoom-Safe Playback",
    description = "Pins VIP/close-friend accounts to the start of the Stories tray, filters muted stories, and keeps stories playing smoothly while pinch-zooming. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_PRIORITY_ZOOM_PLAYBACK)
    }
}

@Suppress("unused")
val instagramReelsAmbientGlowBlurPatch = bytecodePatch(
    name = "Instagram Reels Ambient Glow & Blur Borders",
    description = "Applies subtle dynamic ambient glow around Reels and soft blurred letterbox borders for comfortable edge-to-edge playback. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REELS_AMBIENT_GLOW_BLUR)
    }
}
