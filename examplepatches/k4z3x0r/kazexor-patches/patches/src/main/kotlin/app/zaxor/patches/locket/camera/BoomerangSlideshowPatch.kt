/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/BoomerangSlideshowPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hardware H.264 Boomerang & Photo-to-Video Slideshow Reel Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

internal val VALID_REEL_MOTION_STYLES = setOf("ken_burns", "crossfade", "polaroid_flip", "film_flash")

/**
 * Enables Studio #26 (`LocketBoomerangDialog`) and `LocketReelEncoder`: pure Android API 26+
 * hardware H.264 `MediaCodec` + `MediaMuxer` encoder for 2–5 photo Ken Burns / Crossfade Reels
 * and smooth Forward-Reverse Video Boomerang loops exported under 10 MiB to `Movies/Locket`.
 */
@Suppress("unused")
val boomerangSlideshowPatch = patch(
    name = "Boomerang & Photo-to-Video Reel Studio",
    description = "Adds Studio #26 with pure Android hardware H.264 encoding for 2–5 photo Ken Burns/Crossfade MP4 Reels and smooth Forward-Reverse Video Boomerang loops saved to Movies/Locket. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultMotionStyle by stringOption(
        key = "defaultMotionStyle",
        default = "ken_burns",
        values = mapOf(
            "Ken Burns Zoom (Default)" to "ken_burns",
            "Smooth Crossfade" to "crossfade",
            "Polaroid Flip" to "polaroid_flip",
            "Vintage Film Flash" to "film_flash",
        ),
        title = "Default Photo Reel animation",
        description = "Transition animation preselected in the Boomerang & Photo Reel Studio.",
        required = false,
    ) { value -> value in VALID_REEL_MOTION_STYLES }

    execute {
        val resolved = defaultMotionStyle ?: "ken_burns"
        if (resolved !in VALID_REEL_MOTION_STYLES) {
            throw PatchException("defaultMotionStyle must be one of $VALID_REEL_MOTION_STYLES (got '$resolved').")
        }
        markFeatureAppliedInMainApplication(PatchFeatureId.BOOMERANG_SLIDESHOW)
        applyPatchDefaultInMainApplication(PatchOptionId.REEL_MOTION_STYLE, resolved)
        applyPatchDefaultInMainApplication(PatchOptionId.REEL_CLIP_DURATION_SEC, "5")
    }
}
