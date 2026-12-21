package me.toidicakhia.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.returnEarly

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

internal object PairIpCheckLicenseFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense", returnType = "V", parameters = listOf("Landroid/content/Context;"))

internal object PairIpInitializeLicenseCheckFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "initializeLicenseCheck", returnType = "V", parameters = emptyList())

internal object PairIpConnectToLicensingServiceFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "connectToLicensingService", returnType = "V", parameters = emptyList())

internal object PairIpIsLocalCheckPassedFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "isLocalCheckPassed", returnType = "Z", parameters = emptyList())

internal object PairIpPerformLocalInstallerCheckFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "performLocalInstallerCheck", returnType = "Z", parameters = emptyList())

/**
 * Stubs PairIP's `LicenseClient` entry points (`checkLicense`,
 * `initializeLicenseCheck`, `connectToLicensingService`, and optionally
 * `isLocalCheckPassed` / `performLocalInstallerCheck`) so repacked APKs
 * start without Play signature or installer checks.
 */
internal fun BytecodePatchContext.bypassPairIpLicenseClient(requireAtLeastOne: Boolean = true,
    includeLocalChecks: Boolean = false, minRequired: Int = 1) {
    var matched = listOf(PairIpCheckLicenseFingerprint,
        PairIpInitializeLicenseCheckFingerprint, PairIpConnectToLicensingServiceFingerprint).count { fingerprint ->
        val target = fingerprint.methodOrNull ?: return@count false
        target.returnEarly()
        true
    }

    if (includeLocalChecks) {
        matched += listOf(PairIpIsLocalCheckPassedFingerprint,
            PairIpPerformLocalInstallerCheckFingerprint).count { fingerprint ->
            val target = fingerprint.methodOrNull ?: return@count false
            target.returnEarly(true)
            true
        }
    }

    val required = if (requireAtLeastOne) minRequired else 0
    if (required > 0 && matched < required) {
        throw PatchException(
            "Could not bypass enough PairIP LicenseClient entry points (matched $matched, expected at least $required).",
        )
    }
}
