// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoSpeedAndMutePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Media3 Video Speed (Slow-Mo 0.5x to Time-Lapse 2.0x) & Mute Export
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Media3 EditedMediaItem removeAudio + SpeedProvider Proxy hook concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.installVideoSpeedAndMuteHooks
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

internal val VALID_VIDEO_SPEED_PRESETS = setOf("0.5", "0.75", "1.0", "1.5", "2.0")

/**
 * Attachment:
 * - DEX (`VideoTransformer.cropVideo` + dynamically discovered Media3 `EditedMediaItem.<init>`):
 *   hooks `removeAudio:Z` and `speedProvider` (via zero-hardcoded-R8 interface discovery and a
 *   lightweight `java.lang.reflect.Proxy` registered in `MainApplication.onCreate`).
 * Mechanism: Scales recorded and gallery video playback speed cleanly inside Media3 Transformer
 * (`0.5x` Slow-Mo to `2.0x` Time-Lapse) and/or strips the audio track cleanly when exporting
 * silent videos, automatically bypassing lossless passthrough whenever active.
 * Constraint: Live toggleable in Akira Patches Settings without restarting Locket.
 */
@Suppress("unused")
val videoSpeedAndMutePatch = patch(
    name = "Video speed & mute export",
    description = "Change recorded & gallery video speed (0.5x Slow-Mo to 2.0x Time-Lapse) or strip video audio cleanly via Media3 Transformer before upload. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultVideoSpeed by stringOption(
        key = "defaultVideoSpeed",
        default = "1.0",
        values = mapOf(
            "0.5x (Slow-Mo)" to "0.5",
            "0.75x (Soft Slow-Mo)" to "0.75",
            "1.0x (Normal - Default)" to "1.0",
            "1.5x (Fast Motion)" to "1.5",
            "2.0x (Time-Lapse)" to "2.0",
        ),
        title = "Default video export speed",
        description = "Playback speed baked into recorded and uploaded videos via Media3.",
        required = false,
    ) { value -> value == null || value in VALID_VIDEO_SPEED_PRESETS }

    val muteExportAudio by booleanOption(
        key = "muteExportAudio",
        default = false,
        title = "Strip audio on video export",
        description = "Removes the audio track cleanly during Media3 export when sending silent videos.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val resolvedSpeed = defaultVideoSpeed ?: "1.0"
        if (resolvedSpeed !in VALID_VIDEO_SPEED_PRESETS) {
            throw PatchException("defaultVideoSpeed must be one of $VALID_VIDEO_SPEED_PRESETS (got '$resolvedSpeed').")
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_SPEED_AND_MUTE)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_EXPORT_SPEED, resolvedSpeed)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_MUTE_EXPORT, (muteExportAudio ?: false).toString())

        installVideoSpeedAndMuteHooks()
    }
}
