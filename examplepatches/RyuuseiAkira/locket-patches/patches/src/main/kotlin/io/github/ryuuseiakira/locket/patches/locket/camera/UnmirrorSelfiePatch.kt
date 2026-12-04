// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnmirrorSelfiePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unmirror front camera selfies patch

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
 * Attachment: `captureButtonOnPress`, `PostcaptureMediaPreview`, `generateCaptureThumbnail`, and `generateThumbnail`.
 * Mechanism: Tags front-camera captures with `isMirrored = true`, applies zero-lag `scaleX: -1` in
 * preview, and chains `ImageManipulator.flip("horizontal")` into the existing crop/resize upload pass.
 * Constraint: Defaults OFF in `Locket Patches` Settings (Restart) so stock selfie orientation stays opt-in.
 */
@Suppress("unused")
val unmirrorSelfiePatch = patch(
    name = "Unmirror front camera",
    description = "Horizontally flips front-camera selfies so preview and uploaded photos match what you see. [Toggle in Settings: Restart (defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNMIRROR_SELFIE)

        queueBundleMutations(
            "Unmirror front camera",
            HermesMutation.UnmirrorFrontCameraSelfie(
                configKey = "is_mirrored",
            ),
        )
    }
}
