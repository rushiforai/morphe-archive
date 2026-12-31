// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/gms/MicroGRESupportPatch.kt
package me.toidicakhia.patches.w3schools.misc.gms

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.gms.*
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTEGRATIONS
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_PACKAGE_NAME
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_SIGNATURE_SHA1

@Suppress("unused")
val microGRESupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTEGRATIONS)

    val gmsCoreVendorGroupId by microGVendorOption()

    microGAvailability()

    dependsOn(pairipLicenseBypassPatch, microGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode.
        (
            GooglePlayUtilityFingerprint.methodOrNull
                ?: throw PatchException("Could not find GooglePlayUtilityFingerprint.")
            ).returnEarly(0)
        (
            ServiceCheckFingerprint.methodOrNull
                ?: throw PatchException("Could not find ServiceCheckFingerprint.")
            ).returnEarly()

        // Force Android 14+ CredentialManager through CredentialProviderPlayServicesImpl -> MicroG.
        (
            TryCreatePostUProviderFingerprint.methodOrNull
                ?: throw PatchException("Could not find TryCreatePostUProviderFingerprint.")
            ).returnEarly(null)

        // Keep CredentialProviderPlayServicesImpl.onGetCredential on the Play Services
        // sign-in path GmsCore implements (upstream GmsCore routing patch; no-op when
        // this AndroidX build has no 252400000 availability gate).
        patchPlayServicesCredentialRouting()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = W3S_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = W3S_SIGNATURE_SHA1
    }
}
