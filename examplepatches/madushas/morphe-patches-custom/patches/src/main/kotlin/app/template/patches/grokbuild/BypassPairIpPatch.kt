package app.template.patches.grokbuild

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.GROK_BUILD_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.requirePairIpLicenseCheck

internal val GROK_BUILD_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses Grok Build's PairIP launch gate after Morphe re-signing. */
@Suppress("unused")
val grokBuildBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Grok Build's PairIP / Play licence verification, including " +
        "repeated and custom-trial paths. This is only a re-signing compatibility patch: " +
        "Play Integrity, hardware attestation and server-side account/quota decisions are " +
        "not bypassed.",
    default = true,
) {
    compatibleWith(GROK_BUILD_COMPATIBILITY)

    execute {
        requirePairIpLicenseCheck(*GROK_BUILD_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*GROK_BUILD_PAIRIP_EXTRA_NO_OPS.toTypedArray())
    }
}
