package me.toidicakhia.patches.gnav.system

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.gnav.GNAV_ORIGINAL_CERT_SHA1
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import me.toidicakhia.patches.shared.gms.applyStandardMicroGHooks
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGAvailability
import me.toidicakhia.patches.shared.gms.microGOptions
import me.toidicakhia.patches.shared.gms.microGResourcePatch

@Suppress("unused")
val gnavMicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services, Firebase Cloud Messaging, and AndroidX Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed " +
        "builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time " +
        "(not runtime-toggleable).",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = GNAV_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of G Navigation's original signing certificate, presented by MicroG for Google Sign-In.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(gnavBypassIntegrityPatch, microGResourcePatch)

    execute {
        val sha1 = spoofedSignatureSha1 ?: throw PatchException("Enter the original signing certificate SHA-1.")
        applyStandardMicroGHooks(gmsCoreVendorGroupId, GNAV_PACKAGE_NAME, sha1)
    }
}
