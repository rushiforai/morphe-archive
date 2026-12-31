package app.wouter0100.patches.dawarich.mtls

import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.wouter0100.patches.shared.Constants.COMPATIBILITY_DAWARICH

// Google Play license check (PairIP). The class name is not obfuscated.
private const val LICENSE_CLIENT_CLASS = "Lcom/pairip/licensecheck/LicenseClient;"

/**
 * The app calls LicenseClient.checkLicense(Context) from its Application class. A re-signed APK
 * fails that check and the app closes, so the patched app skips it. Only the license check is in
 * the APK, not the PairIP VM code protection.
 */
internal val disablePlayLicenseCheckPatch = patch(
    description = "Skips the Google Play license check, which fails for a re-signed APK.",
) {
    compatibleWith(COMPATIBILITY_DAWARICH)

    execute {
        // Not every version has the check, so a missing class is fine.
        mutableClassDefByOrNull(LICENSE_CLIENT_CLASS)?.methods?.filter {
            it.name == "checkLicense" && it.returnType == "V"
        }?.forEach { it.returnEarly() }
    }
}
