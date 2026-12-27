package app.darkbyte.patches.habitkit

import app.darkbyte.patches.shared.Constants.HABITKIT_COMPATIBILITY
import app.darkbyte.patches.shared.gms.applyStandardMicroGHooks
import app.darkbyte.patches.shared.gms.isValidSha1Hex
import app.darkbyte.patches.shared.gms.microGAvailability
import app.darkbyte.patches.shared.gms.microGOptions
import app.darkbyte.patches.shared.gms.microGResourcePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val HABITKIT_PACKAGE_NAME = "com.roehl.habitkit"

internal const val HABITKIT_ORIGINAL_CERT_SHA1 = "e99936cd53ce81341729bdd0b608e29e299dc332"

@Suppress("unused")
val habitKitMicroGSupportPatch = patch(
    name = "MicroG support",
    description = "Redirects Google Play Services and Credential Manager to Morphe MicroG (or a custom GmsCore vendor group ID) so Google Sign-In works on re-signed builds — needed for HabitKit's Google Drive backup/restore.",
    default = true,
) {
    compatibleWith(HABITKIT_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = HABITKIT_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of HabitKit's original Play-signed certificate, presented by MicroG for Google Sign-In.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(microGResourcePatch)

    execute {
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        applyStandardMicroGHooks(
            vendorGroupId = gmsCoreVendorGroupId,
            spoofedPackageName = HABITKIT_PACKAGE_NAME,
            spoofedSignatureSha1 = sha1,
            googlePlayServicesAvailableClass = app.darkbyte.patches.shared.gms.GOOGLE_API_AVAILABILITY_LIGHT,
        )
    }
}