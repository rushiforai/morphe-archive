package me.toidicakhia.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.returnEarly

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

internal object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object PairIpInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairIpConnectToLicensingServiceFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "connectToLicensingService",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Stubs PairIP's `LicenseClient` entry points (`checkLicense`,
 * `initializeLicenseCheck`, `connectToLicensingService`) so repacked APKs
 * start without Play signature or installer checks.
 */
internal fun BytecodePatchContext.bypassPairIpLicenseClient(requireAtLeastOne: Boolean = true) {
    val matched = listOf(
        PairIpCheckLicenseFingerprint,
        PairIpInitializeLicenseCheckFingerprint,
        PairIpConnectToLicensingServiceFingerprint,
    ).count { fingerprint ->
        val target = fingerprint.methodOrNull ?: return@count false
        target.returnEarly()
        true
    }

    if (requireAtLeastOne && matched == 0) {
        throw PatchException("Could not find any PairIP LicenseClient entry points to bypass.")
    }
}
