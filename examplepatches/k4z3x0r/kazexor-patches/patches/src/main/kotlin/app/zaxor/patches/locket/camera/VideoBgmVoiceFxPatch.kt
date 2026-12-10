/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoBgmVoiceFxPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Media3 Voice FX Pitch & Custom MP3/M4A BGM Video Mixer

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
import app.zaxor.patches.locket.shared.installVideoSpeedAndMuteHooks
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

internal val VALID_VIDEO_VOICE_FX_PRESETS = setOf("off", "chipmunk", "deep_bass", "helium", "nightcore")

/**
 * Enables Studio #27 (`LocketVideoAudioDialog`) and `LocketVideoAudioMixer`: modulates live
 * recorded & uploaded video pitch via Media3 `SonicAudioProcessor` (`Chipmunk 1.45×`,
 * `Deep Bass 0.70×`, `Helium 1.72×`, `Nightcore 1.24×`) plus offline local MP3/M4A/AAC BGM muxing.
 */
@Suppress("unused")
val videoBgmVoiceFxPatch = patch(
    name = "Video Voice FX & Custom MP3/M4A BGM Mixer",
    description = "Modulate recorded & uploaded video voice pitch (Chipmunk, Deep Bass, Helium, Nightcore) via Media3 and mux local MP3/M4A background music into MP4 exports in Studio #27. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, videoSpeedAndMutePatch)

    val defaultVoiceFx by stringOption(
        key = "defaultVoiceFx",
        default = "off",
        values = mapOf(
            "Off — Natural Voice (Default)" to "off",
            "Chipmunk (1.45× Pitch)" to "chipmunk",
            "Deep Bass (0.70× Pitch)" to "deep_bass",
            "Helium (1.72× Pitch)" to "helium",
            "Nightcore (1.24× Pitch)" to "nightcore",
        ),
        title = "Default Video Voice FX",
        description = "Voice pitch preset applied on fresh install (defaults to Off).",
        required = false,
    ) { value -> value in VALID_VIDEO_VOICE_FX_PRESETS }

    execute {
        val resolved = defaultVoiceFx ?: "off"
        if (resolved !in VALID_VIDEO_VOICE_FX_PRESETS) {
            throw PatchException("defaultVoiceFx must be one of $VALID_VIDEO_VOICE_FX_PRESETS (got '$resolved').")
        }
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_BGM_VOICE_FX)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_VOICE_FX_PRESET, resolved)
        installVideoSpeedAndMuteHooks()
    }
}
