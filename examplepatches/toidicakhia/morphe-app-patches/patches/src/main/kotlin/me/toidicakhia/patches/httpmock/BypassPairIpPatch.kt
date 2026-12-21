package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.HTTPMOCK_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

@Suppress("unused")
val bypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Bypasses the PairIP license check and security-check dialog so the repacked app starts without its signature and installer checks.",
    default = true,
) {
    compatibleWith(HTTPMOCK_COMPATIBILITY)
    dependsOn(httpMockPayloadWorkspacePatch)

    execute {
        // PairIP's license check lives in the stub dex that ships in the APK
        // (com.pairip.licensecheck.LicenseClient in classes.dex).
        bypassPairIpLicenseClient()

        // The security-check dialog method only exists inside the hardened
        // payload; the workspace finalize disables it when re-encrypting.
        HttpMockPayloadWorkspace.enableSecurityCheckBypass()
    }
}
