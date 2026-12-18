package me.toidicakhia.patches.gnav.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.gnav.GNAV_ORIGINAL_CERT_SHA1
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.microGResourcePatch
import me.toidicakhia.patches.shared.gms.patchPlayServicesCredentialRouting
import me.toidicakhia.patches.shared.gms.rewriteMicroGStrings

private const val GMS_PACKAGE_NAME = "com.google.android.gms"
private const val GET_CREDENTIAL_RESPONSE_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"
private const val GET_CREDENTIAL_EXCEPTION_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"
private const val CREDENTIAL_EXTRA_TYPE =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE"
private const val CREDENTIAL_EXTRA_DATA =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA"
private const val CREDENTIAL_EXCEPTION_TYPE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_TYPE"
private const val CREDENTIAL_EXCEPTION_MESSAGE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_MESSAGE"

/**
 * GooglePlayServicesUtil.isGooglePlayServicesAvailable(Context, int).
 * Returning SUCCESS (0) routes callers to the MicroG vendor package after
 * GMS string rewriting rather than failing without stock Google Play services.
 */
private object GooglePlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    strings = listOf(
        "GooglePlayServicesUtil",
        GMS_PACKAGE_NAME,
        "com.google.android.gms.version",
    ),
)

/**
 * GoogleSignatureVerifier package certificate check.
 * Allows the MicroG provider package to pass signature verification when non-null.
 */
private object GoogleSignatureVerifierVerifyFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    returnType = "Z",
    strings = listOf(
        "com.android.vending",
        GMS_PACKAGE_NAME,
        "Unable to obtain package certificate history.",
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice.
 * Returning false disables the Android 14+ system Credential Manager path so
 * Credential Manager falls back to CredentialProviderPlayServicesImpl -> MicroG.
 */
private object FrameworkCredentialProviderAvailableFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        fieldAccess(definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        fieldAccess(type = "Landroid/credentials/CredentialManager;"),
    ),
)

/**
 * AndroidX Credential Manager response intent conversion helper.
 * Adds a Bundle fallback for MicroG's IdentityCredentialChooserActivity results
 * while preserving the stock framework parcelable path when present.
 */
private object GetCredentialResponseFromIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf(GET_CREDENTIAL_RESPONSE_EXTRA),
)

/**
 * AndroidX Credential Manager exception intent conversion helper.
 * Adds a Bundle fallback for MicroG's exception bundles while preserving the
 * stock framework serializable path when present.
 */
private object GetCredentialExceptionFromIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf(GET_CREDENTIAL_EXCEPTION_EXTRA),
)

@Suppress("unused")
val gnavMicroGSupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services, Firebase Cloud Messaging, and AndroidX Credential Manager to MicroG-RE " +
        "(or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed " +
        "builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time " +
        "(not runtime-toggleable).",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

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
        default = GNAV_ORIGINAL_CERT_SHA1,
        title = "Original signing certificate SHA-1",
        description = "SHA-1 of G Navigation's original signing certificate, presented by MicroG for Google Sign-In.",
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(
        gnavBypassIntegrityPatch,
        microGResourcePatch,
    )

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        if (!isValidVendorGroupId(vendorGroupId)) {
            throw PatchException("Invalid GmsCore vendor group ID: '$vendorGroupId'.")
        }
        val sha1 = spoofedSignatureSha1?.trim()?.lowercase()
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and patch all GMS / Credential Manager hooks before rewriting
        // "com.google.android.gms" string literals in bytecode.
        patchGooglePlayServicesAvailable()
        patchGoogleSignatureVerifier(vendorGroupId)
        patchFrameworkCredentialProvider()
        patchPlayServicesCredentialRouting()
        patchCredentialResponseFromIntent()
        patchCredentialExceptionFromIntent()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = GNAV_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}

private fun BytecodePatchContext.patchGooglePlayServicesAvailable() {
    val method = GooglePlayServicesAvailableFingerprint.match().method
    method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchGoogleSignatureVerifier(vendorGroupId: String) {
    val gmsCorePackageName = "$vendorGroupId.android.gms"
    val method = GoogleSignatureVerifierVerifyFingerprint.match().method
    method.addInstructions(
        0,
        """
            if-eqz p0, :microg_orig
            iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
            const-string v1, "$gmsCorePackageName"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :microg_orig
            const/4 v0, 0x1
            return v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchFrameworkCredentialProvider() {
    val method = FrameworkCredentialProviderAvailableFingerprint.match().method
    method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchCredentialResponseFromIntent() {
    val method = GetCredentialResponseFromIntentFingerprint.match().method
    val parserRef = method.implementation?.instructions
        ?.filter { it.opcode == Opcode.INVOKE_STATIC }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?.firstOrNull {
            it.parameterTypes.map { type -> type.toString() } ==
                listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
        }
        ?: throw PatchException("Failed to resolve Credential parser helper in getCredentialResponse")

    val responseType = method.returnType
    val parserDefiningClass = parserRef.definingClass
    val parserName = parserRef.name
    val credentialBaseType = parserRef.returnType

    method.addInstructions(
        0,
        """
            const-string v0, "$GET_CREDENTIAL_RESPONSE_EXTRA"
            const-class v1, Landroid/credentials/GetCredentialResponse;
            invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v0
            if-nez v0, :microg_orig
            const-string v0, "$GET_CREDENTIAL_RESPONSE_EXTRA"
            invoke-virtual {p0, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_orig
            const-string v1, "$CREDENTIAL_EXTRA_TYPE"
            invoke-virtual {v0, v1}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :microg_ret_null
            const-string p0, "$CREDENTIAL_EXTRA_DATA"
            invoke-virtual {v0, p0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_ret_null
            invoke-static {v1, v0}, $parserDefiningClass->$parserName(Ljava/lang/String;Landroid/os/Bundle;)$credentialBaseType
            move-result-object v0
            new-instance v1, $responseType
            invoke-direct {v1, v0}, $responseType-><init>($credentialBaseType)V
            return-object v1
            :microg_ret_null
            const/4 v0, 0x0
            return-object v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchCredentialExceptionFromIntent() {
    val method = GetCredentialExceptionFromIntentFingerprint.match().method
    val returnType = method.returnType
    val factoryRef = method.implementation?.instructions
        ?.filter { it.opcode == Opcode.INVOKE_STATIC }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?.firstOrNull {
            val paramTypes = it.parameterTypes.map { type -> type.toString() }
            it.returnType == returnType &&
                paramTypes.size == 2 &&
                paramTypes.toSet() == setOf("Ljava/lang/CharSequence;", "Ljava/lang/String;")
        }
        ?: throw PatchException("Failed to resolve Credential exception helper in getCredentialException")

    val factoryDefiningClass = factoryRef.definingClass
    val factoryName = factoryRef.name
    val paramTypesDescriptor = factoryRef.parameterTypes.joinToString("")
    val invokeArgs = if (factoryRef.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;") {
        "v1, v0"
    } else {
        "v0, v1"
    }

    method.addInstructions(
        0,
        """
            const-string v0, "$GET_CREDENTIAL_EXCEPTION_EXTRA"
            const-class v1, Landroid/credentials/GetCredentialException;
            invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;
            move-result-object v0
            if-nez v0, :microg_orig
            const-string v0, "$GET_CREDENTIAL_EXCEPTION_EXTRA"
            invoke-virtual {p0, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_orig
            const-string v1, "$CREDENTIAL_EXCEPTION_TYPE"
            invoke-virtual {v0, v1}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :microg_ret_null
            const-string p0, "$CREDENTIAL_EXCEPTION_MESSAGE"
            invoke-virtual {v0, p0}, Landroid/os/Bundle;->getCharSequence(Ljava/lang/String;)Ljava/lang/CharSequence;
            move-result-object v0
            invoke-static {$invokeArgs}, $factoryDefiningClass->$factoryName($paramTypesDescriptor)$returnType
            move-result-object v0
            return-object v0
            :microg_ret_null
            const/4 v0, 0x0
            return-object v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}
