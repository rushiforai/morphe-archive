/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave4PlaybackAndStoryPatches.kt
// Kotlin / Morphe Patcher / 5 Instagram Codec, Reels Resume, Story Layout & Ambient Glow patches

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

