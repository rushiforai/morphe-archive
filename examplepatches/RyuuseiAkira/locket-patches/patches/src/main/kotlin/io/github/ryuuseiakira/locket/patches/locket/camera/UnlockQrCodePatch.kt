// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockQrCodePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock QR code & scanner patch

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
 * Attachment: `androidQrCodeConfig` and `androidQrCodeDiscoveryTooltipsEnabled`.
 * Mechanism: Returns `{ profileEnabled: true, scanningEnabled: true }` when active, unlocking the
 * 3D gyroscope-tilting QR Profile Sheet (`QrCodeSheetModal`) and live camera QR friend scanner.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val unlockQrCodePatch = patch(
    name = "Unlock QR code & scanner",
    description = "Enables Locket's hidden 3D gyroscope QR profile card and in-app camera QR friend scanner. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_QR_CODE)

        queueBundleMutations(
            "Unlock QR code & scanner",
            HermesMutation.UnlockQrCode(
                configKey = "android_qr_code_config",
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidQrCodeDiscoveryTooltipsEnabled",
                configKey = "android_qr_code_config",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
