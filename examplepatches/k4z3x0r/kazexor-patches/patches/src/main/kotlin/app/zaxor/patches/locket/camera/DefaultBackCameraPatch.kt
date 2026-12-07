// patches/src/main/kotlin/app/zaxor/patches/locket/camera/DefaultBackCameraPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Default back camera patch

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

@Suppress("unused")
val defaultBackCameraPatch = patch(
    name = "Default back camera",
    description = "Starts the main camera on the back lens instead of the front selfie camera. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DEFAULT_BACK_CAMERA)

        queueBundleMutations(
            "Default back camera",
            HermesMutation.GuardInitialCameraFacing(
                configKey = "cameraPosition",
            ),
        )
    }
}
