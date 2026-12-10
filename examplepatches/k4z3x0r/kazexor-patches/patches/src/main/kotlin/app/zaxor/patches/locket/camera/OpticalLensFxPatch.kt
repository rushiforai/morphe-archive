/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/OpticalLensFxPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Optical Lens FX (0.5x Fisheye, Portrait Bokeh, Tilt-Shift, Disposable, Auto-HDR)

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

internal val VALID_LENS_FX_MODES = setOf(
    "off",
    "fisheye",
    "portrait_bokeh",
    "tilt_shift",
    "disposable_lens",
    "backlight_hdr",
)

/**
 * Enables Studio #25 (`LocketLensFxDialog`) and `LocketLensFxEngine` wired into Stage 1 of
 * `LocketPhotoProcessor`: pure-pixel `0.5× Fisheye` barrel distortion, Portrait Radial Bokeh,
 * Tilt-Shift Miniature, Disposable plastic lens, and Auto-HDR Backlight Rescue.
 */
@Suppress("unused")
val opticalLensFxPatch = patch(
    name = "Optical Lens FX (0.5× Fisheye, Bokeh & Auto-HDR)",
    description = "Adds pure-pixel 0.5× Fisheye barrel lens distortion, Portrait radial bokeh, Tilt-Shift miniature, Disposable lens & Backlight Auto-HDR rescue with interactive preview Studio #25. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val defaultLensMode by stringOption(
        key = "defaultLensMode",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "0.5× Fisheye Barrel Lens" to "fisheye",
            "Portrait Radial Bokeh" to "portrait_bokeh",
            "Tilt-Shift Miniature" to "tilt_shift",
            "Disposable Plastic Lens" to "disposable_lens",
            "Auto-HDR Backlight Rescue" to "backlight_hdr",
        ),
        title = "Default Optical Lens FX mode",
        description = "Lens shader preselected on fresh install (defaults to Off so snapshots stay stock until chosen).",
        required = false,
    ) { value -> value in VALID_LENS_FX_MODES }

    execute {
        val resolvedMode = defaultLensMode ?: "off"
        if (resolvedMode !in VALID_LENS_FX_MODES) {
            throw PatchException("defaultLensMode must be one of $VALID_LENS_FX_MODES (got '$resolvedMode').")
        }
        markFeatureAppliedInMainApplication(PatchFeatureId.OPTICAL_LENS_FX)
        applyPatchDefaultInMainApplication(PatchOptionId.LENS_FX_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.LENS_FX_STRENGTH_PCT, "75")
    }
}
