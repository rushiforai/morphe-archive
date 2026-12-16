package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.patchPlayServicesCredentialRouting
import me.toidicakhia.patches.shared.gms.rewriteMicroGStrings

private const val WIFIMASTER_PACKAGE_NAME = "com.halo.wifikey.wifilocating"

// Lowercase form of ORIGINAL_CERT_SHA1 in WiFiKeySpoofFirebaseCertPatch: the
// original WiFi Master signing-certificate SHA-1 MicroG presents when Google
// Sign-In requests an ID token for this package (verified with apksigner
// against the 5.6.7 base APK).
internal const val WIFIMASTER_ORIGINAL_CERT_SHA1 = "0227113ec27989fcf07860430d8d7fb2adb5e150"
internal val WIFIMASTER_CERT_SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

private val wifiKeyMicroGResourcePatch = resourcePatch {
    execute {
        MicroGResourceSession.reset()
    }

    finalize {
        try {
            val (vendorGroupId, permissionReplacements) = MicroGResourceSession.pending ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyMicroGManifestEdits(
                    manifest,
                    vendorGroupId,
                    permissionReplacements,
                    MicroGResourceSession.spoofedPackageName,
                    MicroGResourceSession.spoofedSignatureSha1,
                )
            }
        } finally {
            MicroGResourceSession.reset()
        }
    }
}

/**
 * Repacked WiFi Master is signed with a different key, so Google Sign-In
 * (WKAuthActivity.signInWithGoogle, which collects a Google ID token via
 * Credential Manager and exchanges it through FirebaseAuth) fails with
 * DEVELOPER_ERROR on a stock build, and the Credential Manager flow
 * cannot work at all on devices without Google Play services: on
 * Android 14+ the provider factory picks the system Credential Manager,
 * whose Google ID option requires a system provider that a
 * user-installed GmsCore never is. Redirecting the GMS package,
 * permissions, service actions, content authorities and the AndroidX
 * Google ID credential type to the installed MicroG vendor (plus the
 * spoofed package / signature metadata MicroG reads from the manifest)
 * lets MicroG answer with an ID token issued for the original package
 * and certificate, which FirebaseAuth.signInWithCredential accepts (the
 * token is requested with the `default_web_client_id` server client ID).
 * The AndroidX response/exception conversions are additionally taught to
 * read MicroG's Bundle-shaped credential-manager results (see the
 * conversion fingerprints in WiFiKeyFingerprints.kt). Adapted from the
 * Claude/VTVGo MicroG-RE support patches in this repository.
 */
@Suppress("unused")
val wifiKeyMicroGSupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = GMS_CORE_VENDOR_GROUP_ID,
        values = mapOf(
            "MicroG-RE (app.revanced)" to "app.revanced",
            "Vanced microG (com.mgoogle)" to "com.mgoogle",
            "Upstream microG (org.microg)" to "org.microg",
        ),
        title = "GmsCore vendor group ID",
        description = "Package prefix of the installed GmsCore / MicroG provider (e.g. app.revanced -> app.revanced.android.gms).",
        required = true,
        validator = { isValidVendorGroupId(it) },
    )

    val spoofedSignatureSha1 by stringOption(
        key = "spoofedSignatureSha1",
        default = WIFIMASTER_ORIGINAL_CERT_SHA1,
        title = "Original signing certificate SHA-1",
        description = "SHA-1 of WiFi Master's original signing certificate, presented by MicroG for Google Sign-In. " +
            "Keep in sync with the Spoof Firebase signing certificate patch.",
        required = true,
        validator = { WIFIMASTER_CERT_SHA1_HEX.matches(it?.trim().orEmpty()) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(wifiKeyMicroGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        val sha1 = spoofedSignatureSha1?.trim()?.lowercase()
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!WIFIMASTER_CERT_SHA1_HEX.matches(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode:
        // the availability fingerprint matches on that literal.
        WiFiKeyGooglePlayServicesCheckFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        WiFiKeyPlayServicesEnsureFingerprint.matchSingle().method.returnEarly()

        // Force Credential Manager through CredentialProviderPlayServicesImpl -> MicroG instead of
        // the Android 14+ system Credential Manager, whose Google ID option requires a system
        // provider that a user-installed GmsCore never is.
        WiFiKeyFrameworkCredentialProviderFingerprint.matchSingle().method.returnEarly(false)

        // Keep CredentialProviderPlayServicesImpl.onGetCredential on the Play Services
        // sign-in path GmsCore implements (upstream GmsCore routing patch; no-op when
        // this AndroidX build has no 252400000 availability gate).
        patchPlayServicesCredentialRouting()

        // MicroG's IdentityCredentialChooserActivity returns credential-manager results as
        // plain Bundles (EXTRA_CREDENTIAL_TYPE / EXTRA_CREDENTIAL_DATA, and CREATE_CREDENTIAL_*
        // exception type/message entries), while AndroidX reads framework parcelable /
        // serializable extras and fails the whole sign-in on the resulting ClassCastException.
        // Prologues: keep the original conversion when the extra really is a framework type
        // (stock GMS), otherwise build the AndroidX result directly from MicroG's Bundle.
        WiFiKeyCredentialResponseConversionFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"
                const-class v1, Landroid/credentials/GetCredentialResponse;
                invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/credentials/GetCredentialResponse;
                if-nez v0, :microg_parcel
                const-string v1, "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"
                invoke-virtual {p0, v1}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
                move-result-object v0
                if-nez v0, :microg_bundle
                const/4 v0, 0x0
                return-object v0
                :microg_bundle
                const-string v1, "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE"
                invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v1
                invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                const-string v2, "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA"
                invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
                move-result-object v0
                invoke-static {v0, v1}, Landroidx/credentials/Credential${'$'}Companion;->a(Landroid/os/Bundle;Ljava/lang/String;)Landroidx/credentials/Credential;
                move-result-object v0
                new-instance v2, Landroidx/credentials/GetCredentialResponse;
                invoke-direct {v2, v0}, Landroidx/credentials/GetCredentialResponse;-><init>(Landroidx/credentials/Credential;)V
                move-object v0, v2
                return-object v0
                :microg_parcel
            """.trimIndent(),
        )
        WiFiKeyCredentialExceptionConversionFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"
                const-class v1, Landroid/credentials/GetCredentialException;
                invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;
                move-result-object v0
                check-cast v0, Landroid/credentials/GetCredentialException;
                if-nez v0, :microg_orig
                const-string v1, "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"
                invoke-virtual {p0, v1}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
                move-result-object v0
                if-nez v0, :microg_exc_bundle
                const/4 v0, 0x0
                return-object v0
                :microg_exc_bundle
                const-string p0, "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_MESSAGE"
                invoke-virtual {v0, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
                const-string v1, "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_TYPE"
                invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v1
                invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                invoke-static {v1, p0}, Landroidx/credentials/internal/ConversionUtilsKt;->b(Ljava/lang/String;Ljava/lang/CharSequence;)Landroidx/credentials/exceptions/GetCredentialException;
                move-result-object v0
                return-object v0
                :microg_orig
            """.trimIndent(),
        )

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = WIFIMASTER_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
