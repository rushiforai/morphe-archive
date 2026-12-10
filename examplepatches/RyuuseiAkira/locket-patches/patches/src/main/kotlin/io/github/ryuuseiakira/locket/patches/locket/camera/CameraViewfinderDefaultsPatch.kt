// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraViewfinderDefaultsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Camera viewfinder & orientation defaults patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (androidOrientationRotationEnabled & androidCameraRollHomePreviewEnabled Remote Config guard concepts)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Consolidated camera viewfinder lens, selfie mirror, landscape orientation, and home Camera Roll
 * preview patch.
 *
 * Combines:
 * 1. Default back camera (starts main camera on rear lens; defaults OFF in Settings).
 * 2. Unmirror front camera (horizontally flips front-camera preview and uploaded selfies; defaults OFF in Settings).
 * 3. Camera orientation rotation (unlocks automatic sideways camera control rotation & photo orientation).
 * 4. Force camera roll home preview (forces live latest-photo Camera Roll thumbnail on home screen).
 */
@Suppress("unused")
val cameraViewfinderDefaultsPatch = patch(
    name = "Camera viewfinder & orientation",
    description = "Configures main camera viewfinder defaults: optional rear-lens launch and unmirrored front-camera selfies (both default OFF), automatic sideways camera orientation rotation, and forced live Camera Roll thumbnail preview on home screen. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DEFAULT_BACK_CAMERA)
        markFeatureAppliedInMainApplication(PatchFeatureId.UNMIRROR_SELFIE)
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ORIENTATION_ROTATION)
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW)

        queueBundleMutations(
            "Camera viewfinder & orientation",
            HermesMutation.GuardInitialCameraFacing(
                configKey = "cameraPosition",
            ),
            HermesMutation.UnmirrorFrontCameraSelfie(
                configKey = "is_mirrored",
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidOrientationRotationEnabled",
                configKey = "android_orientation_rotation_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCameraRollHomePreviewEnabled",
                configKey = "android_camera_roll_home_preview",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
