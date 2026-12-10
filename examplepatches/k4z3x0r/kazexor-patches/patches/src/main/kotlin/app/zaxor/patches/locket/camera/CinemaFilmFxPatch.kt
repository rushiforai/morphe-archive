/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CinemaFilmFxPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / CineStill 800T Red Halation, Vintage Light Leak & RGB Prism FX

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

private val ALLOWED_CINEMA_FX = setOf("off", "halation_800t", "light_leak_warm", "rgb_prism", "cinestill_pack", "snowfall")

/**
 * Adds optical analog film post-processing inside `LocketPhotoProcessor`: CineStill 800T crimson
 * highlight halation bloom, vintage warm light leak edge bleed, and edge-weighted RGB prism shift.
 */
@Suppress("unused")
val cinemaFilmFxPatch = patch(
    name = "CineStill 800T Halation, Light Leak & RGB FX",
    description = "Applies authentic analog film optical effects to captured Locket snapshots: CineStill 800T crimson highlight Halation, warm Light Leaks, RGB Prism dispersion, or full pack. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val cinemaFxPreset by stringOption(
        key = "cinemaFxPreset",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "CineStill 800T Red Halation" to "halation_800t",
            "Vintage Warm Light Leak" to "light_leak_warm",
            "RGB Prism Chromatic Edge" to "rgb_prism",
            "CineStill Full Pack (Halation + Leak)" to "cinestill_pack",
            "Winter Snowfall Overlay" to "snowfall",
        ),
        title = "Optical cinema film effect",
        description = "Default analog optical effect applied to camera captures.",
        required = false,
    ) { value -> value in ALLOWED_CINEMA_FX }

    val cinemaFxIntensityPct by intOption(
        key = "cinemaFxIntensityPct",
        default = 70,
        title = "Cinema FX intensity (%)",
        description = "Strength of Halation bloom, Light Leak warmth, or RGB prism separation (20–100%).",
        required = false,
    ) { value -> value != null && value in 20..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CINEMA_FILM_FX)

        val resolvedPreset = (cinemaFxPreset ?: "off")
            .takeIf { it in ALLOWED_CINEMA_FX } ?: "off"
        val resolvedIntensity = (cinemaFxIntensityPct ?: 70).coerceIn(20, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.CINEMA_FX_PRESET, resolvedPreset)
        applyPatchDefaultInMainApplication(PatchOptionId.CINEMA_FX_INTENSITY_PCT, resolvedIntensity.toString())
    }
}
