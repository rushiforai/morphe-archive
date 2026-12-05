// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FasterCameraShutterPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Faster camera shutter patch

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

@Suppress("unused")
val fasterCameraShutterPatch = patch(
    name = "Faster camera shutter",
    description = "Uses fast preview snapshots on Android 14+ (API 34+) instead of full-capture takePhoto. Trades HDR/low-light quality for shutter speed. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FAST_CAMERA)

        queueBundleMutations(
            "Faster camera shutter",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isApiLevelInRange",
                configKey = "take_photo_api_levels",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.BypassCaptureMethodTakePhoto(
                configKey = "take_photo_api_levels",
            ),
        )
    }
}
