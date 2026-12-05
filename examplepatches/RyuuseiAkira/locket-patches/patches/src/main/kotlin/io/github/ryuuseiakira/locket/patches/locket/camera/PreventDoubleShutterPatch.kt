// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/PreventDoubleShutterPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Prevent double shutter firing patch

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
 * Attachment: `captureButtonOnPress` (`?anon_0_`) inner `takeSnapshot` exception handler.
 * Mechanism: Retargets the inner `takeSnapshot` catch handler to a runtime-guarded filter that
 * only runs the slow `capturePhoto` fallback when `err?.message === "Camera is not ready for a snapshot"`,
 * routing all other snapshot errors directly to the shared outer failure handler so the shutter
 * never fires a second time unexpectedly.
 * Constraint: Composes cleanly with `UnmirrorFrontCameraSelfie` and `BypassCaptureMethodTakePhoto`
 * on the same function; toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val preventDoubleShutterPatch = patch(
    name = "Prevent double shutter firing",
    description = "Prevents duplicate full-photo shutter fallback on snapshot errors unless the camera preview truly had no frame ready. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PREVENT_DOUBLE_SHUTTER)

        queueBundleMutations(
            "Prevent double shutter firing",
            HermesMutation.FilterSnapshotFallbackCatch(
                configKey = "Camera is not ready for a snapshot",
            ),
        )
    }
}
