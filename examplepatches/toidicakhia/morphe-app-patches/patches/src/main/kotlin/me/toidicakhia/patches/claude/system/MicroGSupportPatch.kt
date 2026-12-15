package me.toidicakhia.patches.claude.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.rewriteMicroGStrings

private const val CLAUDE_PACKAGE_NAME = "com.anthropic.claude"

// Lowercase form of ORIGINAL_CERT_SHA1 in SpoofFirebaseCertPatch: the
// original Claude signing-certificate SHA-1 MicroG presents when Google
// Sign-In requests an ID token for this package.
internal const val CLAUDE_ORIGINAL_CERT_SHA1 = "a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d"
internal val CLAUDE_CERT_SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

/**
 * GooglePlayServicesUtil.isGooglePlayServicesAvailable(Context, int) in
 * 1.261211.51 (GMS common, obfuscated to Ln61/j;). The instance wrapper
 * Ln61/g; and its subclass Ln61/f; (GoogleApiAvailability) delegate here,
 * and CredentialProviderPlayServicesImpl gates on Ln61/f;->K, so returning
 * SUCCESS (0) makes every caller talk to the MicroG vendor package (after
 * the package-string rewrite) instead of requiring real Google Play
 * services. Pinned by the "GooglePlayServicesUtil" log tag plus the
 * "com.google.android.gms" literal; unlike other builds this one keeps the
 * "com.google.android.gms.version" literal in the metadata reader it calls
 * (Ln65/c7;), so the (Context, int) -> int signature does the disambiguating.
 */
private object ClaudeGooglePlayServicesCheckFingerprint : Fingerprint(
    definingClass = "Ln61/j;",
    name = "J",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
    ),
)

/**
 * GooglePlayServicesUtil.ensureAllServicesAvailable equivalent in
 * 1.261211.51: Ln61/j;->B(Context, int) runs the check above and throws
 * GooglePlayServicesNotAvailableException / RepairableException when it
 * reports an error. Pinned by its error log literal.
 */
private object ClaudeServiceCheckFingerprint : Fingerprint(
    definingClass = "Ln61/j;",
    name = "B",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("GooglePlayServices not available due to error "),
)

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice in
 * 1.261211.51 (credentials core, obfuscated to Lr4/s;). The credential
 * provider factory (obfuscated to Lb18/l;) prefers this Android 14+
 * system Credential Manager provider when it reports available; returning
 * false forces it back to CredentialProviderPlayServicesImpl, whose GMS
 * intents are rewritten to the MicroG vendor package. The framework path
 * cannot be used with a user-installed GmsCore: the Google ID option
 * produced by AndroidX requires a system provider
 * (CredentialOption.isSystemProviderRequired), which only the stock
 * Google Play services build satisfies. Pinned by the
 * Build.VERSION.SDK_INT availability check.
 */
private object ClaudeFrameworkCredentialProviderFingerprint : Fingerprint(
    definingClass = "Lr4/s;",
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/os/Build\$VERSION;" &&
                    reference.name == "SDK_INT"
            } == true
        } == true
    },
)

/**
 * AndroidX credentials response conversion (Lc9/d;->F in 1.261211.51):
 * reads the framework parcelable extra
 * "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE" from the
 * credential-manager result intent and converts it to the AndroidX
 * GetCredentialResponse. MicroG's IdentityCredentialChooserActivity
 * instead returns that extra as a plain Bundle holding
 * EXTRA_CREDENTIAL_TYPE / EXTRA_CREDENTIAL_DATA, so the typed
 * getParcelableExtra logs a ClassCastException, returns null, and
 * sign-in dies with "No provider data returned" even though MicroG
 * already issued a valid ID token. The patched prologue falls back to
 * building the AndroidX response directly from that Bundle; when the
 * extra really is a framework parcelable (stock GMS) the original code
 * path runs unchanged. Pinned by the response-extra key literal and
 * the (Intent) -> Lr4/w; signature.
 */
private object ClaudeCredentialResponseConversionFingerprint : Fingerprint(
    definingClass = "Lc9/d;",
    name = "F",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Lr4/w;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"),
)

/**
 * AndroidX credentials exception conversion (Lc9/d;->D in 1.261211.51):
 * reads the framework serializable extra
 * "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION".
 * MicroG's chooser returns that extra as a plain Bundle with
 * CREATE_CREDENTIAL_EXCEPTION_TYPE / _MESSAGE string entries (its
 * exception-bundle keys), which the typed getSerializableExtra cannot
 * cast. Same Bundle fallback as the response conversion, so MicroG
 * sign-in failures surface with their real type/message instead of a
 * generic "No provider data returned". Pinned by the exception-extra
 * key literal and the (Intent) -> GetCredentialException signature.
 */
private object ClaudeCredentialExceptionConversionFingerprint : Fingerprint(
    definingClass = "Lc9/d;",
    name = "D",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Landroidx/credentials/exceptions/GetCredentialException;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"),
)

private val claudeMicroGResourcePatch = resourcePatch {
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
 * Repacked Claude is signed with a different key, so Google Sign-In fails
 * with DEVELOPER_ERROR on a stock build, and the Credential Manager flow
 * cannot work at all on devices without Google Play services: on
 * Android 14+ the provider factory picks the system Credential Manager,
 * whose Google ID option requires a system provider that a
 * user-installed GmsCore never is. Redirecting the GMS package,
 * permissions, service actions, content authorities and the AndroidX
 * Google ID credential type to the installed MicroG vendor (plus the
 * spoofed package / signature metadata MicroG reads from the manifest)
 * lets MicroG answer with an ID token issued for the original package
 * and certificate, which Anthropic's sign-in endpoint accepts (the token
 * is requested with the `google_sign_in_web_client_id` server client ID).
 * The AndroidX response/exception conversions are additionally taught to
 * read MicroG's Bundle-shaped credential-manager results (see the
 * conversion fingerprints below). Adapted from the VTVGo/W3Schools
 * MicroG-RE support patches in this repository.
 */
@Suppress("unused")
val claudeMicroGSupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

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
        default = CLAUDE_ORIGINAL_CERT_SHA1,
        title = "Original signing certificate SHA-1",
        description = "SHA-1 of Claude's original signing certificate, presented by MicroG for Google Sign-In. " +
            "Keep in sync with the Spoof Firebase signing certificate patch.",
        required = true,
        validator = { CLAUDE_CERT_SHA1_HEX.matches(it?.trim().orEmpty()) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(claudeMicroGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        val sha1 = spoofedSignatureSha1?.trim()?.lowercase()
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!CLAUDE_CERT_SHA1_HEX.matches(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode:
        // the availability fingerprint matches on that literal.
        ClaudeGooglePlayServicesCheckFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
        ClaudeServiceCheckFingerprint.match().method.returnEarly()

        // Force Credential Manager through CredentialProviderPlayServicesImpl -> MicroG instead of
        // the Android 14+ system Credential Manager, whose Google ID option requires a system
        // provider that a user-installed GmsCore never is.
        ClaudeFrameworkCredentialProviderFingerprint.match().method.returnEarly(false)

        // MicroG's IdentityCredentialChooserActivity returns credential-manager results as
        // plain Bundles (EXTRA_CREDENTIAL_TYPE / EXTRA_CREDENTIAL_DATA, and CREATE_CREDENTIAL_*
        // exception type/message entries), while AndroidX reads framework parcelable /
        // serializable extras and fails the whole sign-in on the resulting ClassCastException.
        // Prologues: keep the original conversion when the extra really is a framework type
        // (stock GMS), otherwise build the AndroidX result directly from MicroG's Bundle.
        ClaudeCredentialResponseConversionFingerprint.match().method.addInstructions(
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
                invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                invoke-static {v1, v0}, Lr4/k;->B(Ljava/lang/String;Landroid/os/Bundle;)Lr4/l;
                move-result-object v0
                new-instance v2, Lr4/w;
                invoke-direct {v2, v0}, Lr4/w;-><init>(Lr4/l;)V
                move-object v0, v2
                return-object v0
                :microg_parcel
            """.trimIndent(),
        )
        ClaudeCredentialExceptionConversionFingerprint.match().method.addInstructions(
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
                invoke-static {v1, p0}, Ll6/g;->BJ(Ljava/lang/String;Ljava/lang/CharSequence;)Landroidx/credentials/exceptions/GetCredentialException;
                move-result-object v0
                return-object v0
                :microg_orig
            """.trimIndent(),
        )

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = CLAUDE_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
