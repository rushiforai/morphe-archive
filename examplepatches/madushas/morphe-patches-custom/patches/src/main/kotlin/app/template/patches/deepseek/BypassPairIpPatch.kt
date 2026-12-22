package app.template.patches.deepseek

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.requirePairIpLicenseCheck

internal val DEEPSEEK_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses DeepSeek's PairIP launch gate, including its custom-trial re-check. */
@Suppress("unused")
val deepSeekBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables DeepSeek's PairIP / Play licence verification, including the " +
        "custom-trial re-arm and newer licensing-service connection path, so the app runs " +
        "after Morphe re-signing. This is a launch-gate bypass only, not a subscription patch.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)

    execute {
        requirePairIpLicenseCheck(*DEEPSEEK_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*DEEPSEEK_PAIRIP_EXTRA_NO_OPS.toTypedArray())
    }
}
