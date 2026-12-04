// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/DefaultBackCameraPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Default back camera patch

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

@Suppress("unused")
val defaultBackCameraPatch = patch(
    name = "Default back camera",
    description = "Starts the main camera on the back lens instead of the front selfie camera. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DEFAULT_BACK_CAMERA)

        queueBundleMutations(
            "Default back camera",
            HermesMutation.ReplaceCallStringConst(
                functionName = "Home",
                calleeName = "useState",
                fromValue = "front",
                toValue = "back",
                requiredStrings = listOf(
                    "useCameraDevice",
                    "cameraPosition",
                    "front",
                    "back",
                ),
            ),
        )
    }
}
