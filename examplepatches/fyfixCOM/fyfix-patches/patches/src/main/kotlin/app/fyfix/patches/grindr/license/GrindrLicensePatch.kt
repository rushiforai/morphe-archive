package app.fyfix.patches.grindr.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.grindr.shared.Constants.COMPATIBILITY_GRINDR
import app.fyfix.patches.shared.misc.pairip.LICENSE_CLIENT_CLASS
import app.fyfix.patches.shared.misc.pairip.removePairipProtectionPatch

/**
 * `LicenseClient.checkLicense` — binds to Google's licensing service at start-up
 * and can show the PairIP paywall / kill the app when the Play licence does not
 * check out.
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT_CLASS,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val grindrLicensePatch = bytecodePatch(
    name = "Grindr License Check",
    description = "Stops Grindr from contacting Google's licensing service at " +
        "start-up, so the patched app cannot be blocked or killed by the PairIP " +
        "licence check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

    dependsOn(removePairipProtectionPatch)

    execute {
        CheckLicenseFingerprint.method.returnEarly()
    }
}
