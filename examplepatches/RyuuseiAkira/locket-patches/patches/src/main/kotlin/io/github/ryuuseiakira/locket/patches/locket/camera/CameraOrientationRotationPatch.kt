// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraOrientationRotationPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock camera orientation rotation support
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (androidOrientationRotationEnabled Remote Config guard concept)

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
 * Attachment: `androidOrientationRotationEnabled` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Guards `androidOrientationRotationEnabled()` behind `RNFBConfigModule` flag
 * `"android_orientation_rotation_enabled"` returning `true` when active so camera controls and
 * captured photo orientation adapt smoothly when holding the phone sideways in landscape.
 * Constraint: Restart-toggleable in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val cameraOrientationRotationPatch = patch(
    name = "Camera orientation rotation",
    description = "Unlocks automatic camera control rotation and orientation handling when holding the phone sideways. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ORIENTATION_ROTATION)

        queueBundleMutations(
            "Camera orientation rotation",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidOrientationRotationEnabled",
                configKey = "android_orientation_rotation_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
