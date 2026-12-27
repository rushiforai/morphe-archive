package app.darkbyte.patches.crex

import app.darkbyte.patches.shared.Constants.CREX_COMPATIBILITY
import app.darkbyte.patches.shared.gms.applyStandardMicroGHooks
import app.darkbyte.patches.shared.gms.isValidSha1Hex
import app.darkbyte.patches.shared.gms.microGAvailability
import app.darkbyte.patches.shared.gms.microGOptions
import app.darkbyte.patches.shared.gms.microGResourcePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val CREX_PACKAGE_NAME = "in.cricketexchange.app.cricketexchange"

internal const val CREX_ORIGINAL_CERT_SHA1 = "6f9e505d730a0922cab55cae561e7876b845c053"

@Suppress("unused")
val crexMicroGSupportPatch = patch(
    name = "MicroG support",
    description = "Redirects Google Play Services and Credential Manager to Morphe MicroG (or a custom GmsCore vendor group ID) so Google Sign-In works on re-signed builds.",
    default = true,
) {
    compatibleWith(CREX_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = CREX_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of CREX's original signing certificate, presented by MicroG for Google Sign-In.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(microGResourcePatch)

    execute {
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        applyStandardMicroGHooks(
            vendorGroupId = gmsCoreVendorGroupId,
            spoofedPackageName = CREX_PACKAGE_NAME,
            spoofedSignatureSha1 = sha1,
        )
    }
}