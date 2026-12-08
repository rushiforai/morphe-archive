// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoUploadPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget gallery video upload patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.gold.unlockGoldPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

@Suppress("unused")
val videoUploadPatch = patch(
    name = "Upload videos from camera roll",
    description = "Allows selecting and uploading videos from the device gallery alongside photos. [Patch-time only; requires Unlock Gold]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofFirebaseCertPatch,
        unlockGoldPatch,
        app.zaxor.patches.locket.settings.locketSettingsMenuPatch,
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
