package app.template.patches.hermitcrab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Hermit Crab — com.chimbori.hermitcrab
 * versionName 32.1.2, versionCode 320102, minSdk 32.
 *
 * v1 / minimal: force Lyv3.a()Z true so premium features are entitled.
 * Only local purchase-status gate. No billing, no processProductDetails,
 * no UI / PremiumInfoCard / cm.a changes.
 */

private val HERMIT_CRAB = Compatibility(
    name = "Hermit Crab",
    packageName = "com.chimbori.hermitcrab",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x4CAF50,
    targets = listOf(
        AppTarget(version = "32.1.2", versionCode = 320102, minSdk = 32),
        AppTarget(version = null),
    ),
)

private object HermitPurchaseStatusIsEntitledFingerprint : Fingerprint(
    definingClass = "Lyv3;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = false,
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Hermit Crab premium features by forcing the local purchase-status gate only. Does not alter billing, settings navigation, or UI.",
    default = true,
) {
    compatibleWith(HERMIT_CRAB)

    execute {
        HermitPurchaseStatusIsEntitledFingerprint.method.returnEarly(true)
    }
}
