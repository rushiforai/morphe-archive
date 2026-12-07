// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoUploadPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget gallery video upload patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.gold.unlockGoldPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.installVideoTransformerAndEncoderHooks
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: Media3 `VideoTransformer.cropVideo` DEX hook (`installVideoTransformerAndEncoderHooks`)
 * and HBC `EnableCameraRollVideoUpload` mutation inside `assets/index.android.bundle`.
 * Mechanism: Enables selecting and uploading videos from the device gallery alongside photos with
 * configurable pre-transcode size cap while preserving full audio (both lossless square passthrough
 * and audio-aware adaptive transcoding).
 * Constraint: Patch-time only; depends on `Unlock Gold`.
 */
@Suppress("unused")
val videoUploadPatch = patch(
    name = "Upload videos from camera roll",
    description = "Allows selecting and uploading videos from the device gallery alongside photos with full audio preserved. [Patch-time only; requires Unlock Gold]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofSignaturePatch,
        locketSettingsMenuPatch,
        unlockGoldPatch,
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

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_UPLOAD)
        installVideoTransformerAndEncoderHooks()

        val sizeMiB = maxVideoSizeMiB ?: 512
        if (sizeMiB !in 16..2047) {
            throw PatchException("maxVideoSizeMiB must be between 16 and 2047 MiB (got $sizeMiB).")
        }
        val limitBytes = (sizeMiB.toLong() * 1024L * 1024L).toInt()
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_MAX_SIZE_MIB, sizeMiB.toString())

        queueBundleMutations(
            "Upload videos from camera roll",
            HermesMutation.EnableCameraRollVideoUpload(
                maxFileSizeBytes = limitBytes,
                maxSizeValueKey = "maxSize",
            ),
        )
    }
}
