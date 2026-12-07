package app.fyfix.patches.zedge.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.shared.misc.pairip.LICENSE_CLIENT_CLASS
import app.fyfix.patches.shared.misc.pairip.removePairipProtectionPatch
import app.fyfix.patches.zedge.shared.Constants.COMPATIBILITY_ZEDGE

/**
 * `LicenseClient.checkLicense` — called from `com.pairip.application.Application
 * .attachBaseContext`, i.e. before `MainApplication.onCreate` runs. It binds to
 * Google's licensing service and can show the PairIP paywall / kill the app when
 * the Play licence does not check out (the manifest declares
 * `install_source=market`, so a market-installed build would not pass).
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT_CLASS,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val zedgeLicensePatch = bytecodePatch(
    name = "Zedge License Check",
    description = "Stops Zedge from contacting Google's licensing service at " +
        "start-up, so the patched app cannot be blocked or killed by the PairIP " +
        "licence check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZEDGE)

    dependsOn(removePairipProtectionPatch)

    execute {
        CheckLicenseFingerprint.method.returnEarly()
    }
}
