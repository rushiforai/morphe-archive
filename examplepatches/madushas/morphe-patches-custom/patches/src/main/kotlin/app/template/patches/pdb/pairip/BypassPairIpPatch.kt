package app.template.patches.pdb.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.pairIPManifestPatch

/**
 * Pdb 2.145.0 still ships the license-check-only PairIP wrapper:
 * `com.pairip.application.Application` extends `pdb.app.App` and calls
 * `LicenseClient.checkLicense()` before the real application starts. There is no
 * VMRunner/SignatureCheck DEX VM. Replacing the manifest Application class with
 * `pdb.app.App` removes the startup licence call; the manifest cleanup removes
 * `LicenseActivity` and `CHECK_LICENSE`, and the shared LicenseClient neutering
 * covers the provider/background paths as well.
 */
@Suppress("unused")
val pdbBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Pdb's license-check-only PairIP wrapper: restores the real " +
        "Application class (pdb.app.App), removes LicenseActivity and CHECK_LICENSE, and " +
        "neutralises LicenseClient's local/binder checks. This is an app-launch compatibility " +
        "change, not a purchase or entitlement unlock.",
    default = true,
) {
    category("Security")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    dependsOn(pairIPManifestPatch("pdb.app.App"))

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "pairip")
        killPairIpFull(
            // 2.143.0+ renamed connectToLicensingService to bindToLicensingService;
            // the shared killer's list is version-agnostic for optional methods.
            "Lcom/pairip/licensecheck/LicenseClient;" to "bindToLicensingService",
        )
    }
}
