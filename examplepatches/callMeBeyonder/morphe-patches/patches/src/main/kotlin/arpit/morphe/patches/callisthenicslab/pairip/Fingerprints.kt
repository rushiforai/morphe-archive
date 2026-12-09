package arpit.morphe.patches.callisthenicslab.pairip

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`.
 *
 * This build carries PairIP Variant A: a license-only runtime with an installer
 * check. There is no `com.pairip.VMRunner`, `StartupLauncher`, `SignatureCheck`
 * or `libpairipcore.so`, so the whole protection is ordinary DEX code.
 *
 * `checkLicense` is the single public entry point. It is called from
 * `com.pairip.application.Application.attachBaseContext` (the manifest
 * application class) and from `LicenseContentProvider.onCreate`; no class outside
 * `com.pairip` references `com.pairip.*` at all. A re-signed build therefore fails
 * `performLocalInstallerCheck()` (installing package is not `com.android.vending`)
 * and then the signature-bound Play licensing service, which ends in
 * `LicenseActivity` (Play Store redirect) or the error dialog plus a scheduled
 * 30 s app shutdown.
 *
 * PairIP is a Google SDK and is not R8-renamed, but the fingerprint deliberately
 * anchors on the two stable log messages instead of the class and method names,
 * plus the exact method shape. Both strings occur exactly once in the whole DEX
 * (`LicenseClient.smali:440` and `:455`) and only in this method.
 *
 * Verified against `smali/classes/com/pairip/licensecheck/LicenseClient.smali:423`:
 *
 * ```
 * .method public static checkLicense(Landroid/content/Context;)V
 *     .registers 3
 *     const-string v0, "LicenseClient"
 *     if-nez p0, :cond_a
 *     const-string p0, "Cannot check license with null context."
 *     ...
 *     :cond_a
 *     invoke-static {}, Lcom/pairip/licensecheck/LicenseClient;->isIsolatedProcess()Z
 *     ...
 *     :cond_16
 *     sget-object v0, Lcom/pairip/licensecheck/LicenseClient;->mainThreadRunner:...
 * ```
 */
object LicenseClientCheckLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "Cannot check license with null context.",
        "Skipping license check in isolated process.",
    ),
)
