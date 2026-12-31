package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.*

private const val HTNCT_PACKAGE_NAME = "ht.nct"

// Lowercase SHA-1 of NCT's original signing certificate, presented by
// MicroG when Google Sign-In requests an ID token for this package.
internal const val HTNCT_ORIGINAL_CERT_SHA1 = "fe810b09d43113f8a5265c4a47efae26e9ad0dfe"

/**
 * Repacked NCT is signed with a different key, so Google Sign-In fails
 * with DEVELOPER_ERROR on a stock build, and legacy Google Sign-In cannot
 * work at all on devices without Google Play services. Redirecting the GMS
 * package, permissions, service actions and content authorities to the
 * installed MicroG vendor (plus the spoofed package / signature metadata
 * MicroG reads from the manifest) lets MicroG answer with an ID token issued
 * for the original package and certificate.
 */
@Suppress("unused")
val htNctMicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(HTNCT_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = HTNCT_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of NCT's original signing certificate, presented by MicroG for Google Sign-In.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(microGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode:
        // the availability fingerprints match on that literal.
        HtNctGooglePlayServicesCheckFingerprint.matchSingle().method.returnEarly(0)
        HtNctServiceCheckFingerprint.matchSingle().method.returnEarly()

        // Keep CredentialProviderPlayServicesImpl.onGetCredential on the Play Services
        // sign-in path GmsCore implements (upstream GmsCore routing patch; no-op when
        // this AndroidX build has no 252400000 availability gate).
        patchPlayServicesCredentialRouting()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = HTNCT_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
