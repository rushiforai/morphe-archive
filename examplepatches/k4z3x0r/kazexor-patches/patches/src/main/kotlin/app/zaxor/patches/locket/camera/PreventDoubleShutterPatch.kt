/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/PreventDoubleShutterPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Prevent double shutter firing patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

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

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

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
