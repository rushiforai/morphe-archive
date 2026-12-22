package app.crack.patches.pairip

import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`, PairIP's entry point.
 * It is called from `Application.attachBaseContext` and from `LicenseContentProvider.onCreate`.
 * PairIP keeps its own class and method names (R8 does not touch them), so a name match is exact.
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Stops PairIP's Google Play license check from closing the app.
 *
 * Crack is wrapped with PairIP (`com.pairip.application.Application`, `com.pairip.licensecheck`).
 * On launch, `LicenseClient.checkLicense` runs a local installer check and a Play licensing-service
 * check. A patched, re-signed, sideloaded build fails both: the local check logs
 * "wrong installer", the service answers NOT_LICENSED, and PairIP shows its error dialog or paywall
 * and calls `System.exit(0)`. The app dies before React Native starts, so no injected script runs.
 *
 * Returning from `checkLicense` immediately skips the whole flow. PairIP here is only the license
 * wrapper; it does not encrypt Crack's own bytecode (no `com.pairip.VMRunner`), so neutering the
 * check leaves the rest of the app intact.
 *
 * A patched build cannot launch without it, so it has no name and is never offered on its own: the
 * Palace patch, which every patch pulls in, depends on it.
 */
val pairipLicensePatch = patch {
    compatibleWith(COMPATIBILITY_CRACK)

    execute {
        CheckLicenseFingerprint.method.returnEarly()
    }
}
