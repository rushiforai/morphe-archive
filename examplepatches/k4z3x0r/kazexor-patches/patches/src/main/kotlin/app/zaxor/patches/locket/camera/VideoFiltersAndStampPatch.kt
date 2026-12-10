/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoFiltersAndStampPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Media3 GPU Video Filters, Retro Date Stamp & No-Crop Video Fit

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.installVideoEffectsAndOverlayHooks
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment:
 * 1. `VideoTransformer.cropVideo` (layout arg to Media3 `Presentation` & `videoEffects` list to `Effects.<init>`).
 * 2. Media3 `DefaultShaderProgram.drawFrame` right before `GlProgram.setFloatsUniform("uRgbMatrix", float[16])`.
 * 3. Dynamically resolved Media3 `OverlayEffect` & `BitmapOverlay` classes registered in `MainApplication.onCreate`.
 *
 * Mechanism:
 * Runs all 15 GPU film color filters directly inside Media3's OpenGL ES `uRgbMatrix` uniform
 * with zero extra shader passes, attaches a GPU `OverlayEffect(BitmapOverlay)` for Retro Date
 * Stamps on videos, and switches `Presentation` layout to `LAYOUT_SCALE_TO_FIT (0)` when
 * Video No-Crop Fit is enabled.
 */
@Suppress("unused")
val videoFiltersAndStampPatch = patch(
    name = "Video GPU filters, date stamp & no-crop",
    description = "Applies your active GPU film color filters, Retro Date Stamp, or No-Crop letterbox fit directly onto recorded and uploaded videos inside Media3 OpenGL. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val syncVideoFilter by booleanOption(
        key = "syncVideoFilter",
        default = true,
        title = "Sync active camera filter to videos",
        description = "Applies your active GPU film filter to recorded and uploaded videos (live toggleable in Settings).",
        required = false,
    )

    val syncVideoDateStamp by booleanOption(
        key = "syncVideoDateStamp",
        default = true,
        title = "Imprint Retro Date Stamp on videos",
        description = "Overlays your Retro Film Date Stamp onto video frames when Retro Date Stamp is ON (live toggleable).",
        required = false,
    )

    val videoNoCropFit by booleanOption(
        key = "videoNoCropFit",
        default = false,
        title = "Default No-Crop video fit",
        description = "Fits portrait/landscape uploaded videos uncropped inside 1:1 square instead of center-cropping.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_FILTERS_AND_STAMP)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_FILTER_SYNC, (syncVideoFilter ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_DATE_STAMP_SYNC, (syncVideoDateStamp ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_NO_CROP_FIT, (videoNoCropFit ?: false).toString())

        installVideoEffectsAndOverlayHooks()
    }
}
