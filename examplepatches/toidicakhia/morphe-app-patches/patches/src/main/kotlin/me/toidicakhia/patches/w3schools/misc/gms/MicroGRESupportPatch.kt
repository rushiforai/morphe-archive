// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/gms/MicroGRESupportPatch.kt
package me.toidicakhia.patches.w3schools.misc.gms

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.rewriteMicroGStrings
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTEGRATIONS
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.stubReturnInt
import me.toidicakhia.patches.w3schools.shared.stubReturnNull
import me.toidicakhia.patches.w3schools.shared.stubVoid

private val microGREResourcePatch = resourcePatch {
    execute {
        MicroGREResourceSession.reset()
    }

    finalize {
        try {
            val (vendorGroupId, permissionReplacements) = MicroGREResourceSession.pending ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyMicroGManifestEdits(manifest, vendorGroupId, permissionReplacements)
            }
        } finally {
            MicroGREResourceSession.reset()
        }
    }
}

@Suppress("unused")
val microGRESupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTEGRATIONS)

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

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(pairipLicenseBypassPatch, microGREResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode.
        if (!GooglePlayUtilityFingerprint.stubReturnInt(0)) {
            throw PatchException("Could not find GooglePlayUtilityFingerprint.")
        }
        ServiceCheckFingerprint.stubVoid()

        // Force Android 14+ CredentialManager through CredentialProviderPlayServicesImpl -> MicroG.
        TryCreatePostUProviderFingerprint.stubReturnNull()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGREResourceSession.pending = vendorGroupId to permissionReplacements
    }
}
