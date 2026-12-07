package app.fyfix.patches.neofilm.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.neofilm.shared.Constants.COMPATIBILITY_NEOFILM
import app.fyfix.patches.shared.misc.pairip.LICENSE_CLIENT_CLASS
import app.fyfix.patches.shared.misc.pairip.removePairipProtectionPatch

/**
 * `LicenseClient.checkLicense` — called from `com.pairip.application.Application
 * .attachBaseContext`, i.e. before `NeoFilmApplication.onCreate` runs. It binds
 * to Google's licensing service and can show the PairIP paywall / kill the app
 * when the Play licence does not check out.
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT_CLASS,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val neoFilmLicensePatch = bytecodePatch(
    name = "NeoFilm License Check",
    description = "Stops NeoFilm from contacting Google's licensing service at " +
        "start-up, so the patched app cannot be blocked or killed by the PairIP " +
        "licence check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEOFILM)

    dependsOn(removePairipProtectionPatch)

    execute {
        CheckLicenseFingerprint.method.returnEarly()
    }
}
