package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.*

private const val TV360_PACKAGE_NAME = "com.viettel.tv360"

/**
 * TV360 signs in with Google through the legacy Google Sign-In client
 * (`GoogleSignInClient` / `SignInHubActivity`). Repacked TV360 is signed with
 * a different key, so Google Sign-In fails with DEVELOPER_ERROR on a stock
 * build, and the legacy flow cannot work at all on devices without Google
 * Play services. Redirecting the GMS package, permissions, service actions
 * and content authorities to the installed MicroG vendor (plus the spoofed
 * package / signature metadata MicroG reads from the manifest) lets MicroG
 * answer with an ID token issued for the original package and certificate,
 * which TV360's `loginGoogle` endpoint accepts.
 */
@Suppress("unused")
val tv360MicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(TV360_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = TV360_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of TV360's original signing certificate, presented by MicroG for Google Sign-In. " +
            "Keep in sync with the Spoof Firebase signing certificate patch.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(tv360PairIpBypassPatch, microGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode:
        // the availability and signature fingerprints match on those literals.
        // GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
        // backs GoogleApiAvailability, GoogleSignInClient and every legacy GMS check.
        Tv360GooglePlayServicesCheckFingerprint.matchSingle().method.returnEarly(0)

        // GoogleSignatureVerifier rejects the user-installed MicroG provider
        // because it is not signed with Google's certificate; accept the
        // configured vendor package before the original check runs.
        injectGoogleSignatureVerifier(
            GoogleSignatureVerifierFingerprint.matchSingle().method,
            vendorGroupId,
        )

        // Keep CredentialProviderPlayServicesImpl.onGetCredential on the Play Services
        // sign-in path GmsCore implements (upstream GmsCore routing patch; no-op when
        // this AndroidX build has no 252400000 availability gate).
        patchPlayServicesCredentialRouting()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = TV360_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
