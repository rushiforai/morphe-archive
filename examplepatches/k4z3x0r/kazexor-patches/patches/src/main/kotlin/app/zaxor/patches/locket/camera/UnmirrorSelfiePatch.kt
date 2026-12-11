/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/UnmirrorSelfiePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unmirror front camera selfies patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment: `captureButtonOnPress`, `PostcaptureMediaPreview`, `generateCaptureThumbnail`, and `generateThumbnail`.
 * Mechanism: Tags front-camera captures with `isMirrored = true`, applies zero-lag `scaleX: -1` in
 * preview, and chains `ImageManipulator.flip("horizontal")` into the existing crop/resize upload pass.
 * Constraint: Defaults OFF in `Locket Patches` Settings (Restart) so stock selfie orientation stays opt-in.
 */
internal val unmirrorSelfiePatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.UNMIRROR_SELFIE,
            label = "Natural unmirrored selfie orientation",
            HermesMutation.UnmirrorFrontCameraSelfie(
                configKey = "is_mirrored",
            ),
        )
    }
}
