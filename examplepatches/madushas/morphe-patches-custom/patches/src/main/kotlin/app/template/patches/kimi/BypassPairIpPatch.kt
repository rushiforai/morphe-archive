package app.template.patches.kimi

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.requirePairIpLicenseCheck

internal val KIMI_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses Kimi's license-check-only PairIP launch gate after re-signing. */
@Suppress("unused")
val kimiBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Kimi's PairIP / Play licence verification, including the " +
        "custom-trial and repeated-check paths. This build has no PairIP VM. The patch is a " +
        "re-signing compatibility measure, not a membership or quota override.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)

    execute {
        requirePairIpLicenseCheck(*KIMI_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*KIMI_PAIRIP_EXTRA_NO_OPS.toTypedArray())
    }
}
