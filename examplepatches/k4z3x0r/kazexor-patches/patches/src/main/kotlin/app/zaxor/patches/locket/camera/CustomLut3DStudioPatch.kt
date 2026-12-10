/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CustomLut3DStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / 3D LUT (.cube) cinema color grading studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.intOption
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

private val ALLOWED_LUT_PRESETS = setOf(
    "off",
    "kodak_2383",
    "fuji_eterna",
    "tokyo_neon",
    "pastel_dream",
    "custom_cube",
)

/**
 * Attachment: Shares `LocketPhotoProcessor` capture/gallery/Photobooth hooks via
 * `liveCameraFiltersPatch` and launches `LocketLutStudioDialog` from Settings.
 * Mechanism: Applies true trilinear-interpolated 3D LUT color grading (4 built-in cinema profiles
 * plus user-imported Adobe/DaVinci `.cube` files via SAF) with live intensity blending.
 */
@Suppress("unused")
val customLut3DStudioPatch = patch(
    name = "3D LUT (.cube) cinema color grading",
    description = "Applies built-in cinema 3D LUTs (Kodak 2383, Fuji Eterna, Tokyo Neon, Pastel Film) or user-imported .cube LUT files with live intensity control. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val lutPreset by stringOption(
        key = "lutPreset",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "Kodak 2383 Teal-Orange" to "kodak_2383",
            "Fuji Eterna Cinema" to "fuji_eterna",
            "Tokyo Cyber Night" to "tokyo_neon",
            "Pastel Film Soft" to "pastel_dream",
            "Custom Imported .cube LUT" to "custom_cube",
        ),
        title = "Default 3D LUT profile",
        description = "Initial 3D LUT applied to captured and uploaded photos.",
        required = false,
    ) { value -> value in ALLOWED_LUT_PRESETS }

    val lutIntensityPct by intOption(
        key = "lutIntensityPct",
        default = 85,
        title = "Default 3D LUT intensity (%)",
        description = "Initial blend intensity (10..100%) for 3D LUT grading.",
        required = false,
    ) { value -> value != null && value in 10..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_LUT_3D_STUDIO)
        val resolvedLut = (lutPreset ?: "off").takeIf { it in ALLOWED_LUT_PRESETS } ?: "off"
        val resolvedPct = (lutIntensityPct ?: 85).coerceIn(10, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.LUT_3D_PRESET, resolvedLut)
        applyPatchDefaultInMainApplication(PatchOptionId.LUT_3D_INTENSITY_PCT, resolvedPct.toString())
    }
}
