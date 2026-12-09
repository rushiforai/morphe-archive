package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

private val DisableAdsToggleFingerprint = Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsToggleEnabled",
    returnType = "Z",
)

private val DisableAdsTogglePersistentFingerprint = Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsTogglePersistentEnabled",
    returnType = "Z",
)

@Suppress("unused")
val forceLocalEntitlementPatch = bytecodePatch(
    default = false,
    name = "Force local entitlement",
    description = "Forces the local ad-free / Zedge Plus entitlement flags on-device.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DisableAdsToggleFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        DisableAdsTogglePersistentFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}