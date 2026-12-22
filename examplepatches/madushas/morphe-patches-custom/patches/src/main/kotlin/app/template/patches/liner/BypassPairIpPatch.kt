package app.template.patches.liner

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.pairIPManifestPatch
import app.template.patches.shared.requirePairIpLicenseCheck

/** Liner ships the same license-check-only PairIP build as Kimi (no VM, no signature check). */
internal val LINER_PAIRIP_EXTRA_NO_OPS = listOf(
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd",
    "Lcom/pairip/licensecheck/LicenseClient;" to "startErrorDialogActivity",
    "Lcom/pairip/licensecheck/LicenseClient;" to "handleError",
    "Lcom/pairip/licensecheck/LicenseClient;" to "scheduleAppShutdown",
    "Lcom/pairip/licensecheck/LicenseClient;" to "initiateFreshLicensingServiceConnection",
)

/** Bypasses Liner's license-check-only PairIP launch gate after re-signing. */
@Suppress("unused")
val linerBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Liner's PairIP / Play licence verification, including the " +
        "custom-trial and repeated-check paths, and restores the real MainApplication class " +
        "so the PairIP attachBaseContext wrapper no longer runs. This build has no PairIP VM. " +
        "The patch is a re-signing compatibility measure, not a premium or quota override.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)

    dependsOn(pairIPManifestPatch("com.getliner.liner.MainApplication"))

    execute {
        requirePairIpLicenseCheck(*LINER_PAIRIP_EXTRA_NO_OPS.toTypedArray())
        killPairIpFull(*LINER_PAIRIP_EXTRA_NO_OPS.toTypedArray())
    }
}
