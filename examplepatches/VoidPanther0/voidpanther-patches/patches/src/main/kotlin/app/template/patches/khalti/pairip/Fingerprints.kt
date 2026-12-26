package app.template.patches.khalti.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * PairIP license entry point, LicenseClient.checkLicense(Context).
 *
 * PairIP is Google-managed and R8 renames its synthetic lambda classes between
 * releases, so the fingerprint anchors on the null-context log string and the
 * isIsolatedProcess() call instead of any lambda or field name.
 */
object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("Cannot check license with null context."),
        methodCall(definingClass = "this", name = "isIsolatedProcess"),
    ),
)
