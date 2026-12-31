package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.*

// Lowercase SHA-1 of Shopee's original signing certificate, presented by
// MicroG when Google Sign-In requests an ID token for this package.
internal const val SHOPEE_ORIGINAL_CERT_SHA1 = "5c85fff9bcfe8d2da4700256f45abd2be210a31e"

/**
 * Repacked Shopee is signed with a different key, so Google Sign-In fails
 * with DEVELOPER_ERROR on a stock build, and the bundled legacy Google
 * Sign-In client cannot work at all on devices without Google Play
 * services. Redirecting the GMS package, permissions, service actions and
 * content authorities to the installed MicroG vendor (plus the spoofed
 * package / signature metadata MicroG reads from the manifest) lets MicroG
 * answer with an ID token issued for the original package and certificate.
 */
@Suppress("unused")
val shopeeMicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = SHOPEE_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of Shopee's original signing certificate, presented by MicroG for Google Sign-In.",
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

        // Resolve and patch all GMS hooks before rewriting "com.google.android.gms"
        // string literals in bytecode: the fingerprints match on the original package.
        ShopeeGooglePlayServicesCheckFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        injectGoogleSignatureVerifier(
            ShopeeGoogleSignatureVerifierFingerprint.matchSingle().method,
            vendorGroupId,
        )

        // Keep CredentialProviderPlayServicesImpl.onGetCredential on the Play Services
        // sign-in path GmsCore implements (upstream GmsCore routing patch; no-op when
        // this AndroidX build has no 252400000 availability gate).
        patchPlayServicesCredentialRouting()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = packageMetadata.packageName
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
