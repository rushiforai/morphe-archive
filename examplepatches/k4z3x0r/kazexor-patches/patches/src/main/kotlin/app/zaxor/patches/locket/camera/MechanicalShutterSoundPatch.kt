/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/MechanicalShutterSoundPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Procedural Mechanical Film Camera Shutter Sounds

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

private val ALLOWED_SHUTTER_PROFILES = setOf("leica_m6", "nikon_f3", "polaroid_sx70", "off")

/**
 * Plays zero-asset procedural 44.1 kHz mechanical film shutter acoustics (Leica M6 cloth curtain,
 * Nikon F3 titanium mirror-slap, Polaroid SX-70 snap + motor whirr) on camera capture. Defaults OFF
 * in Settings and automatically yields when Force-Silent Shutter is enabled.
 */
@Suppress("unused")
val mechanicalShutterSoundPatch = patch(
    name = "Mechanical camera shutter sounds",
    description = "Synthesizes realistic 44.1 kHz analog film shutter clicks (Leica M6, Nikon F3, Polaroid SX-70) with live Settings preview; honors Force-Silent Shutter & defaults OFF. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val shutterSoundProfile by stringOption(
        key = "shutterSoundProfile",
        default = "leica_m6",
        values = mapOf(
            "Leica M6 (Cloth Focal-Plane)" to "leica_m6",
            "Nikon F3 (Titanium SLR Slap)" to "nikon_f3",
            "Polaroid SX-70 (Snap + Motor Whirr)" to "polaroid_sx70",
            "Muted (Off)" to "off",
        ),
        title = "Mechanical shutter profile",
        description = "Film camera body acoustic model synthesized on capture.",
        required = false,
    ) { value -> value in ALLOWED_SHUTTER_PROFILES }

    val shutterSoundVolumePct by intOption(
        key = "shutterSoundVolumePct",
        default = 75,
        title = "Shutter sound volume (%)",
        description = "Playback volume for procedural shutter acoustics (10–100%).",
        required = false,
    ) { value -> value != null && value in 10..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MECHANICAL_SHUTTER_SOUND)

        val resolvedProfile = (shutterSoundProfile ?: "leica_m6")
            .takeIf { it in ALLOWED_SHUTTER_PROFILES } ?: "leica_m6"
        val resolvedVol = (shutterSoundVolumePct ?: 75).coerceIn(10, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.SHUTTER_SOUND_PROFILE, resolvedProfile)
        applyPatchDefaultInMainApplication(PatchOptionId.SHUTTER_SOUND_VOLUME_PCT, resolvedVol.toString())
    }
}
