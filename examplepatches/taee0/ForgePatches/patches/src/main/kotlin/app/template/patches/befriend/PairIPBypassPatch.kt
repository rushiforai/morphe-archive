package app.template.patches.befriend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BEFRIEND

/**
 * Finds PairIP's local installer check.
 *
 * The method verifies that the app was installed by the Play Store
 * ("com.android.vending"). A re-signed APK installed from a file manager or
 * from Morphe Manager fails this check, which makes PairIP show a license
 * error dialog.
 */
internal object LocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    filters = listOf(
        string("Local install check failed due to wrong installer.")
    )
)

/**
 * Makes PairIP's local installer check always pass.
 *
 * With the check passing, the license state becomes LOCAL_CHECK_OK, so a
 * failed connection to the Play Store licensing service no longer triggers
 * the license error dialog.
 */
val pairIPBypassPatch = patch(
    name = "Bypass PairIP license check",
    description = "Skips the PairIP check that requires the app to be installed by the Play Store."
) {
    compatibleWith(COMPATIBILITY_BEFRIEND)

    execute {
        LocalInstallerCheckFingerprint.method.returnEarly(true)
    }
}
