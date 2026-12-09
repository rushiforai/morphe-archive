// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraRollHomePreviewPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock live Camera Roll thumbnail preview on home screen
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (androidCameraRollHomePreviewEnabled Remote Config guard concept)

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
 * Attachment: `androidCameraRollHomePreviewEnabled` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Guards `androidCameraRollHomePreviewEnabled()` behind `RNFBConfigModule` flag
 * `"android_camera_roll_home_preview"` returning `true` when active so the home camera screen
 * displays a live preview thumbnail of the latest photo in your Camera Roll.
 * Constraint: Restart-toggleable in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val cameraRollHomePreviewPatch = patch(
    name = "Force camera roll home preview",
    description = "Forces the live thumbnail preview of your latest Camera Roll photo on Locket's home camera screen even if Remote Config disables it for your account. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW)

        queueBundleMutations(
            "Force camera roll home preview",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCameraRollHomePreviewEnabled",
                configKey = "android_camera_roll_home_preview",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
