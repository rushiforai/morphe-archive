package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.rewriteMicroGStrings

private const val VTVGO_PACKAGE_NAME = "vn.vtv.vtvgo"

// Lowercase form of ORIGINAL_CERT_SHA1 in VtvgoSpoofFirebaseCertPatch: the
// original VTVGo signing-certificate SHA-1 MicroG presents when Google
// Sign-In requests an ID token for this package.
internal const val VTVGO_ORIGINAL_CERT_SHA1 = "4a659e758c7170c3a2252f21fac6362dfa353ff5"
internal val VTVGO_CERT_SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

context(_: BytecodePatchContext)
private fun Fingerprint.stubReturnInt(value: Int): Boolean {
    val target = methodOrNull ?: return false
    target.addInstructions(
        0,
        """
            const/4 v0, $value
            return v0
        """,
    )
    return true
}

context(_: BytecodePatchContext)
private fun Fingerprint.stubVoid(): Boolean {
    val target = methodOrNull ?: return false
    target.addInstructions(0, "return-void")
    return true
}

context(_: BytecodePatchContext)
private fun Fingerprint.stubReturnFalse(): Boolean {
    val target = methodOrNull ?: return false
    target.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """,
    )
    return true
}

private val vtvgoMicroGResourcePatch = resourcePatch {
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
 * Repacked VTVGo is signed with a different key, so Google Sign-In fails
 * with DEVELOPER_ERROR on a stock build, and the google_sign_in_android
 * plugin cannot work at all on devices without Google Play services.
 * Redirecting the GMS package, permissions, service actions and content
 * authorities to the installed MicroG vendor (plus the spoofed package /
 * signature metadata MicroG reads from the manifest) lets MicroG answer
 * with an ID token issued for the original package and certificate, which
 * VTVGo's /auth/login endpoint accepts. Adapted from the W3Schools
 * MicroG-RE support patch in this repository.
 */
@Suppress("unused")
val vtvgoMicroGSupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false
) {
    compatibleWith(VTVGO_COMPATIBILITY)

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
        default = VTVGO_ORIGINAL_CERT_SHA1,
        title = "Original signing certificate SHA-1",
        description = "SHA-1 of VTVGo's original signing certificate, presented by MicroG for Google Sign-In. " +
            "Keep in sync with the Spoof Firebase signing certificate patch.",
        required = true,
        validator = { VTVGO_CERT_SHA1_HEX.matches(it?.trim().orEmpty()) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(vtvgoMicroGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        val sha1 = spoofedSignatureSha1?.trim()?.lowercase()
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!VTVGO_CERT_SHA1_HEX.matches(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode:
        // the availability fingerprints match on that literal.
        if (!VtvgoGooglePlayServicesCheckFingerprint.stubReturnInt(0)) {
            throw PatchException("Could not find VtvgoGooglePlayServicesCheckFingerprint.")
        }
        VtvgoServiceCheckFingerprint.stubVoid()

        // Force Credential Manager through CredentialProviderPlayServicesImpl -> MicroG instead of
        // the Android 14+ system Credential Manager, which has no Google provider on MicroG devices.
        VtvgoFrameworkCredentialProviderFingerprint.stubReturnFalse()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = VTVGO_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
