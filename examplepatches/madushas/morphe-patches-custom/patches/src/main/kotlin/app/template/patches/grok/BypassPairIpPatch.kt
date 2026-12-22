package app.template.patches.grok

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.requirePairIpLicenseCheck

internal val GROK_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses Grok's PairIP launch gate after Morphe re-signing. */
@Suppress("unused")
val grokBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Grok's PairIP / Play licence verification, including repeated and " +
        "custom-trial paths. This is only a re-signing compatibility patch: Play Integrity, " +
        "hardware attestation and server-side subscription/quota decisions are not bypassed.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)

    execute {
        requirePairIpLicenseCheck(*GROK_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*GROK_PAIRIP_EXTRA_NO_OPS.toTypedArray())
    }
}
