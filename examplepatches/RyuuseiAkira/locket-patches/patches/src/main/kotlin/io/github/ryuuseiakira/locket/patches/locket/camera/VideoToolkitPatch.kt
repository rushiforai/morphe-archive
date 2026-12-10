// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoToolkitPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Video upload, lossless passthrough & Media3 export toolkit patch
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Media3 EditedMediaItem removeAudio + SpeedProvider Proxy hook concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.gold.locketGoldPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.installVideoSpeedAndMuteHooks
import io.github.ryuuseiakira.locket.patches.shared.installVideoTransformerAndEncoderHooks
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal val VALID_VIDEO_SPEED_PRESETS = setOf("0.5", "0.75", "1.0", "1.5", "2.0")

/**
 * Consolidated gallery video upload, lossless square passthrough, and Media3 speed/mute export
 * toolkit patch.
 *
 * Combines:
 * 1. Upload videos from camera roll (`EnableCameraRollVideoUpload` + Media3 adaptive transcode hooks; requires Locket Gold).
 * 2. Lossless square video passthrough (stream-copies matching square videos `<= 10.0 MB` without Media3 re-encoding).
 * 3. Video speed & mute export (0.5x Slow-Mo to 2.0x Time-Lapse and clean audio stripping inside Media3 Transformer).
 */
@Suppress("unused")
val videoToolkitPatch = patch(
    name = "Video upload & export toolkit",
    description = "Enables gallery video uploads with configurable size cap and preserved audio, adds lossless square video passthrough to skip unnecessary re-encoding, and adds live Media3 video speed (0.5x–2.0x) and audio mute export controls. [Toggle in Settings: Live / Patch-time; requires Locket Gold & cosmetics]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofSignaturePatch,
        locketSettingsMenuPatch,
        locketGoldPatch,
    )

    val maxVideoSizeMiB by intOption(
        key = "maxVideoSizeMiB",
        default = 512,
        values = mapOf(
            "100 MiB (Stock)" to 100,
            "256 MiB" to 256,
            "512 MiB (Default)" to 512,
            "1024 MiB (1 GiB)" to 1024,
        ),
        title = "Max video file size (MiB)",
        description = "Pre-transcode file-size limit for videos picked from the gallery (16–2047 MiB).",
        required = true,
    ) { value -> value != null && value in 16..2047 }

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
    )

    execute {
        val sizeMiB = maxVideoSizeMiB ?: 512
        if (sizeMiB !in 16..2047) {
            throw PatchException("maxVideoSizeMiB must be between 16 and 2047 MiB (got $sizeMiB).")
        }
        val resolvedSpeed = defaultVideoSpeed ?: "1.0"
        if (resolvedSpeed !in VALID_VIDEO_SPEED_PRESETS) {
            throw PatchException("defaultVideoSpeed must be one of $VALID_VIDEO_SPEED_PRESETS (got '$resolvedSpeed').")
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_UPLOAD)
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_PASSTHROUGH)
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_SPEED_AND_MUTE)

        val limitBytes = (sizeMiB.toLong() * 1024L * 1024L).toInt()
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_MAX_SIZE_MIB, sizeMiB.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_EXPORT_SPEED, resolvedSpeed)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_MUTE_EXPORT, (muteExportAudio ?: false).toString())

        installVideoTransformerAndEncoderHooks()
        installVideoSpeedAndMuteHooks()

        queueBundleMutations(
            "Video upload & export toolkit",
            HermesMutation.EnableCameraRollVideoUpload(
                maxFileSizeBytes = limitBytes,
                maxSizeValueKey = "maxSize",
            ),
        )
    }
}
