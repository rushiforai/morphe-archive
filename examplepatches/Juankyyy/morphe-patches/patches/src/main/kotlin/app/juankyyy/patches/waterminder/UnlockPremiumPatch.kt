package app.juankyyy.patches.waterminder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Premium features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WATERMINDER)

    execute {
        val is512 = packageMetadata.versionName == WATERMINDER_5_12
        val purchaseState = if (is512) PurchaseState512Fingerprint else PurchaseStateFingerprint
        val featureGates = if (is512) featurePremiumFingerprints512 else listOf(
            ReminderTypePremiumFingerprint,
            CupTypePremiumFingerprint,
            SettingsMenuPremiumFingerprint
        )
        val activeChecks = listOf(SuperwallSubscriptionActiveFingerprint, purchaseState)

        // 5.12 no longer has EntitlementInfo.isActive(); its local purchase gate still exists.
        val purchaseChecks = if (is512) activeChecks else activeChecks + RevenueCatEntitlementActiveFingerprint
        val methodsToEnable = purchaseChecks.map { it.method }
        val methodsToDisable = featureGates.map { it.method }
        for (method in methodsToEnable) {
            method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }
        for (method in methodsToDisable) {
            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}
