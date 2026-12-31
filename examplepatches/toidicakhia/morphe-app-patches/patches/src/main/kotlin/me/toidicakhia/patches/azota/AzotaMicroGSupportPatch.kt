package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.gms.applyStandardMicroGHooks
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGAvailability
import me.toidicakhia.patches.shared.gms.microGOptions
import me.toidicakhia.patches.shared.gms.microGResourcePatch

/**
 * Redirects Google Play Services and AndroidX Credential Manager calls in Azota Student
 * to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) without requiring stock GMS or
 * an `.mpe` extension payload.
 *
 * Independent sibling of [azotaSpoofFirebaseCertPatch]: both depend on
 * [azotaPairIpBypassPatch] with no dependency edge between them.
 */
@Suppress("unused")
val azotaMicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch, microGResourcePatch)

    val microG = microGOptions(
        defaultCertSha1 = AzotaConstants.ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of Azota Student's original signing certificate, presented by MicroG for Google Sign-In. Keep in sync with the Spoof Firebase signing certificate patch.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    execute {
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        applyStandardMicroGHooks(gmsCoreVendorGroupId, AzotaConstants.PACKAGE_NAME, sha1)
    }
}
