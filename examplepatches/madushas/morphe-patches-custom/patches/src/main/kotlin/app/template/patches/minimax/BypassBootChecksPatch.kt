package app.template.patches.minimax

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.requirePairIpLicenseCheck
import app.template.patches.shared.returnVoid

internal val MINIMAX_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses both MiniMax's PairIP gate and its app-owned signer/class boot guard. */
@Suppress("unused")
val miniMaxBypassBootChecksPatch = bytecodePatch(
    name = "Bypass boot checks",
    description = "Disables PairIP / Play licence verification and MiniMax's Ua/c.e() boot " +
        "guard, which combines signer verification with sensitive-class detection and a " +
        "finish/kill path. Both are required for this re-signed build to start.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)

    execute {
        requirePairIpLicenseCheck(*MINIMAX_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*MINIMAX_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        miniMaxBootGuard.method.returnVoid()
    }
}
