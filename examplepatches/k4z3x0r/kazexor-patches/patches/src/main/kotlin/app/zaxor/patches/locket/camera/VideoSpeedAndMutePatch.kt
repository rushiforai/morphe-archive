/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoSpeedAndMutePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Media3 Video Speed (Slow-Mo 0.5x to Time-Lapse 2.0x) & Audio Mute Export

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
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

internal val VALID_VIDEO_SPEED_PRESETS = setOf("0.5", "0.75", "1.0", "1.5", "2.0")

/**
 * Attachment:
 * - DEX (`VideoTransformer.cropVideo` + dynamically discovered Media3 `EditedMediaItem.<init>(Builder)`):
 *   hooks `removeAudio:Z` and `speedProvider` (via zero-hardcoded-R8 interface discovery and a
 *   lightweight `java.lang.reflect.Proxy` registered in `MainApplication.onCreate`).
 * Mechanism: Scales both video presentation timestamps and pitch-preserved audio speed cleanly
 * inside Media3 Transformer (`0.5×` Slow-Mo to `2.0×` Time-Lapse), and/or strips the audio track
 * cleanly when sending silent videos — automatically bypassing passthrough whenever active.
 * Constraint: 100% live-toggleable in Settings without restarting Locket.
 */
@Suppress("unused")
val videoSpeedAndMutePatch = patch(
    name = "Video Speed (Slow-Mo / 2×) & Mute Export",
    description = "Change recorded & gallery video speed (0.5× Cinematic Slow-Mo to 2.0× Time-Lapse) or strip video audio cleanly via Media3 Transformer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultVideoSpeed by stringOption(
        key = "defaultVideoSpeed",
        default = "1.0",
        values = mapOf(
            "0.5× (Cinematic Slow-Mo)" to "0.5",
            "0.75× (Soft Slow-Mo)" to "0.75",
            "1.0× (Normal — Default)" to "1.0",
            "1.5× (Fast Motion)" to "1.5",
            "2.0× (Time-Lapse)" to "2.0",
        ),
        title = "Default video export speed",
        description = "Playback speed baked into recorded and uploaded videos via Media3.",
        required = false,
    ) { value -> value in VALID_VIDEO_SPEED_PRESETS }

    val muteExportAudio by booleanOption(
        key = "muteExportAudio",
        default = false,
        title = "Strip audio on video export",
        description = "Cleanly remove microphone/source audio track when uploading video moments.",
        required = false,
    )

    execute {
        val resolvedSpeed = defaultVideoSpeed ?: "1.0"
        if (resolvedSpeed !in VALID_VIDEO_SPEED_PRESETS) {
            throw PatchException(
                "defaultVideoSpeed must be one of $VALID_VIDEO_SPEED_PRESETS (got '$resolvedSpeed').",
            )
        }
        val resolvedMute = muteExportAudio ?: false

        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_SPEED_AND_MUTE)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_PLAYBACK_SPEED, resolvedSpeed)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_MUTE_EXPORT_AUDIO, resolvedMute.toString())

        installVideoSpeedAndMuteHooks()
    }
}
