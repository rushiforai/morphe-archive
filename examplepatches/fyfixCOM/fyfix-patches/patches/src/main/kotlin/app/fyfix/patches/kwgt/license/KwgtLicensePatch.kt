package app.fyfix.patches.kwgt.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.shared.compat.AppCompatibilities
import app.fyfix.patches.shared.misc.pairip.LICENSE_CLIENT_CLASS
import app.fyfix.patches.shared.misc.pairip.removePairipProtectionPatch

/**
 * `LicenseClient.checkLicense` — called from `com.pairip.application.Application
 * .attachBaseContext`, i.e. before `MyApp.onCreate` runs. It binds to Google's
 * licensing service and can show the PairIP paywall / kill the app when the
 * Play licence does not check out.
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT_CLASS,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val kwgtLicensePatch = bytecodePatch(
    name = "KWGT License Check",
    description = "Stops KWGT from contacting Google's licensing service at " +
        "start-up, so the patched app cannot be blocked or killed by the PairIP " +
        "licence check.",
    default = true,
) {
    compatibleWith(AppCompatibilities.KWGT)

    dependsOn(removePairipProtectionPatch)

    execute {
        CheckLicenseFingerprint.method.returnEarly()
    }
}
