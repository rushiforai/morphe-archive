// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ForceJpegUploadsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Force pure JPEG uploads instead of Android WebP down-conversion
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (androidUploadUseWebpThumbnail Remote Config guard concept)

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
 * Attachment: `androidUploadUseWebpThumbnail` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Guards `androidUploadUseWebpThumbnail()` behind `RNFBConfigModule` flag
 * `"android_upload_use_webp_thumbnail"` returning `false` when active so Locket Android uses
 * `ImageManipulator.SaveFormat.JPEG` (`.jpg`) matching iOS Locket instead of lossy WebP.
 * Constraint: Restart-toggleable in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val forceJpegUploadsPatch = patch(
    name = "Force crisp JPEG uploads",
    description = "Disables Android's WebP thumbnail down-conversion so Locket uploads crisp universal JPEG images matching iOS quality. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FORCE_JPEG_UPLOADS)

        queueBundleMutations(
            "Force crisp JPEG uploads",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUploadUseWebpThumbnail",
                configKey = "android_upload_use_webp_thumbnail",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
