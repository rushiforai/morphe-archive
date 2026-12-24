package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

// TSF (7.4 line) wraps its own Application class in Google's Play Integrity licence check
// (PairIP): com.pairip.application.Application extends the real app class and runs the check
// when the process starts, opening a "Something went wrong" dialog when the installed APK is
// not the store build. Pointing the manifest at the real app class and removing the leftover
// licence activity is enough for the app to start normally.
private const val REAL_APPLICATION = "com.newspaperdirect.pressreader.android.app_oem.App"

private val pairipApplicationOff = manifestPatch(
    remove = setOf("com.pairip.licensecheck.LicenseActivity"),
    applicationName = REAL_APPLICATION,
)

@Suppress("unused")
val removeLicenseCheckPatch = patch(
    name = "Remove license check",
    description = "Removes the Play Integrity licence check that blocks the app from opening " +
        "when it is not installed from Google Play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TSF)

    dependsOn(pairipApplicationOff)

    execute {}
}
