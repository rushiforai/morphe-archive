package me.toidicakhia.patches.shared

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val PAIRIP_LICENSE_ACTIVITY = "Lcom/pairip/licensecheck/LicenseActivity;"

internal object PairIpCheckLicenseFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense", returnType = "V", parameters = listOf("Landroid/content/Context;"))

internal object PairIpInitializeLicenseCheckFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "initializeLicenseCheck", returnType = "V", parameters = emptyList())

internal object PairIpConnectToLicensingServiceFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "connectToLicensingService", returnType = "V", parameters = emptyList())

internal object PairIpInitiateFreshLicensingServiceConnectionFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object PairIpBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object PairIpHandleTrialEndFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "handleTrialEnd",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairIpStopTrialFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "stopTrial",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object PairIpStartPaywallActivityFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

internal object PairIpStartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairIpLicenseActivityShowPaywallFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_ACTIVITY,
    name = "showPaywallAndCloseApp",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairIpLicenseActivityShowErrorFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_ACTIVITY,
    name = "showErrorDialog",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairIpIsLocalCheckPassedFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "isLocalCheckPassed", returnType = "Z", parameters = emptyList())

internal object PairIpPerformLocalInstallerCheckFingerprint : Fingerprint(definingClass = PAIRIP_LICENSE_CLIENT,
    name = "performLocalInstallerCheck", returnType = "Z", parameters = emptyList())

private val pairIpVoidEntryPointFingerprints = listOf(
    PairIpCheckLicenseFingerprint,
    PairIpInitializeLicenseCheckFingerprint,
    PairIpConnectToLicensingServiceFingerprint,
    PairIpInitiateFreshLicensingServiceConnectionFingerprint,
    PairIpBindToLicensingServiceFingerprint,
    PairIpHandleTrialEndFingerprint,
    PairIpStopTrialFingerprint,
    PairIpStartPaywallActivityFingerprint,
    PairIpStartErrorDialogActivityFingerprint,
    PairIpLicenseActivityShowPaywallFingerprint,
    PairIpLicenseActivityShowErrorFingerprint,
)

private val pairIpLocalCheckFingerprints = listOf(
    PairIpIsLocalCheckPassedFingerprint,
    PairIpPerformLocalInstallerCheckFingerprint,
)

/**
 * Stubs PairIP's `LicenseClient` (1.x and 2.x) and `LicenseActivity` dialog entry points
 * (leaving `LicenseActivity.onStart()` untouched so Android lifecycle contracts stay intact),
 * and optionally forces `isLocalCheckPassed` / `performLocalInstallerCheck` to return `true`.
 */
internal fun bypassPairIpLicenseClientWith(
    resolveMethod: (Fingerprint) -> MutableMethod?,
    requireAtLeastOne: Boolean = true,
    includeLocalChecks: Boolean = false,
    minRequired: Int = 1,
) {
    var matched = pairIpVoidEntryPointFingerprints.count { fingerprint ->
        val target = resolveMethod(fingerprint) ?: return@count false
        target.returnEarly()
        true
    }

    if (includeLocalChecks) {
        matched += pairIpLocalCheckFingerprints.count { fingerprint ->
            val target = resolveMethod(fingerprint) ?: return@count false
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

/**
 * Stubs PairIP's `LicenseClient` (1.x and 2.x) and `LicenseActivity` dialog entry points
 * (plus optionally `isLocalCheckPassed` / `performLocalInstallerCheck`) so repacked APKs
 * start without Play signature, installer, or paywall checks.
 */
internal fun bypassPairIpLicenseClient(requireAtLeastOne: Boolean = true,
    includeLocalChecks: Boolean = false, minRequired: Int = 1) {
    bypassPairIpLicenseClientWith(
        resolveMethod = { fingerprint -> fingerprint.methodOrNull },
        requireAtLeastOne = requireAtLeastOne,
        includeLocalChecks = includeLocalChecks,
        minRequired = minRequired,
    )
}
