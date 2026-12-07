// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CapCameraPhotoResolutionPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cap VisionCamera default photo resolution fallback to FHD_4_3 (1440x1920)
//
// Upstream inspiration & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (CommonResolutions.UHD_4_3 -> FHD_4_3 photo output cap concept)
// - k4z3x0r/kazexor-patches (single-pass HBC v96 integration)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: VisionCamera `usePhotoOutput()` resolution fallback inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Replaces the `CommonResolutions.UHD_4_3` (3024x4032, 12MP+) fallback used when Remote
 * Config omits `photo.resolution` with `CommonResolutions.FHD_4_3` (1440x1920), keeping 4:3 framing
 * while cutting intermediate capture latency and bitmap RAM ~4x (explicit camera-config resolutions
 * still take precedence).
 * Constraint: Patch-time HBC mutation (non-toggleable at runtime).
 */
@Suppress("unused")
val capCameraPhotoResolutionPatch = patch(
    name = "Cap camera photo resolution",
    description = "Caps VisionCamera's default photo output fallback at 1440x1920 (FHD_4_3) instead of 12MP+ UHD_4_3 for ~4x faster photo capture and lower RAM usage. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION)

        queueBundleMutations(
            "Cap camera photo resolution",
            HermesMutation.CapCameraPhotoResolution,
        )
    }
}
