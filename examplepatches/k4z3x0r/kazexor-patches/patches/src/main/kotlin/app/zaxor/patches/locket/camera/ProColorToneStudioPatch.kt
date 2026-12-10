/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ProColorToneStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Viewfinder Pro Color Tone & 3D LUT Preview Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Unlocks Studio #23 (`LocketColorToneDialog`) and `LocketColorToneEngine`: live Temperature,
 * Contrast, Saturation, and Matte Film Fade sliders composited onto VisionCamera's `TextureView`
 * via Vulkan-safe `setLayerPaint`, baked into `LocketPhotoProcessor` & Media3 video exports, plus
 * real-time 4-corner affine `ColorMatrix` preview of active 3D `.cube` LUTs on the viewfinder.
 */
@Suppress("unused")
val proColorToneStudioPatch = patch(
    name = "Live viewfinder Pro Color Tone & LUT preview",
    description = "Adds Studio #23 for live Temperature, Contrast, Saturation & Matte Film Fade grading on the camera viewfinder (Vulkan-safe), captured photos & videos, plus live 3D LUT viewfinder preview. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch, customLut3DStudioPatch, videoFiltersAndStampPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PRO_COLOR_TONE_STUDIO)
        applyPatchDefaultInMainApplication(PatchOptionId.TONE_TEMP_SHIFT, "0")
        applyPatchDefaultInMainApplication(PatchOptionId.TONE_CONTRAST_SHIFT, "0")
        applyPatchDefaultInMainApplication(PatchOptionId.TONE_SATURATION_SHIFT, "0")
        applyPatchDefaultInMainApplication(PatchOptionId.TONE_FADE_PCT, "0")
        applyPatchDefaultInMainApplication(PatchOptionId.TONE_LIVE_LUT_PREVIEW, "true")
    }
}
