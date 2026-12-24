package arpit.morphe.patches.tracked.pairip

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`.
 *
 * Tracked 8.6.3 ships PairIP Variant A (license-only): the manifest application class is
 * `com.pairip.application.Application`, which extends `com.tracked.mobile.MainApplication`
 * and overrides `attachBaseContext` only to call `LicenseClient.checkLicense` before
 * chaining to the real application. There is no `VMRunner`, `StartupLauncher`,
 * `SignatureCheck` or `libpairipcore.so` anywhere in the base APK or the arm64-v8a split,
 * so the entire protection is ordinary DEX code in `classes.dex`.
 *
 * `checkLicense` is the sole public entry point. Its only callers are
 * `com.pairip.application.Application.attachBaseContext` and
 * `LicenseContentProvider.onCreate` (the provider is not declared in the manifest, and
 * calls the same entry point anyway). On a re-signed build it schedules the Play
 * licensing service check, which cannot pass, and ends in the `LicenseActivity` paywall,
 * an error dialog and a scheduled app shutdown.
 *
 * PairIP is a Google SDK and is not R8-renamed, but the fingerprint anchors on the two
 * stable log messages plus the exact method shape instead of the class/method names.
 * Both strings occur only in this method across all smali. Verified against
 * `smali/classes/com/pairip/licensecheck/LicenseClient.smali:545`:
 *
 * ```
 * .method public static checkLicense(Landroid/content/Context;)V
 *     .registers 3
 *     const-string v0, "LicenseClient"
 *     if-nez p0, :cond_a
 *     const-string p0, "Cannot check license with null context."            # :562
 *     ...
 *     :cond_a
 *     invoke-static {}, Lcom/pairip/licensecheck/LicenseClient;->isIsolatedProcess()Z
 *     ...
 *     const-string p0, "Skipping license check in isolated process."        # :577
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
