package arpit.morphe.patches.kbmh.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`.
 *
 * This build carries PairIP Variant A: a licence-only runtime with an installer check.
 * There is no `com.pairip.VMRunner`, `StartupLauncher`, `SignatureCheck` or
 * `libpairipcore.so` anywhere in the base APK or the arm64-v8a split, so the whole
 * protection is ordinary DEX code in `classes2.dex`.
 *
 * `checkLicense` is the single public entry point. It is called from
 * `com.pairip.application.Application.attachBaseContext` (the manifest application class)
 * and from `com.pairip.licensecheck.LicenseContentProvider.onCreate` (not declared in the
 * merged manifest). No class outside `com.pairip` references `com.pairip.*`, so a re-signed
 * build fails `performLocalInstallerCheck()` and then the signature-bound Play licensing
 * service, which ends in the `LicenseActivity` paywall or an error dialog plus a scheduled
 * 30 s process shutdown.
 *
 * The filters are ordered and anchored on the method's own stable literals — the class and
 * method names are PairIP SDK names, but the fingerprint does not depend on them. Verified
 * against `smali/classes2/com/pairip/licensecheck/LicenseClient.smali:512`:
 *
 * ```
 * .method public static checkLicense(Landroid/content/Context;)V
 *     .registers 3
 *     const-string v0, "LicenseClient"                                      # :524
 *     if-nez p0, :cond_a
 *     const-string p0, "Cannot check license with null context."            # :529
 *     ...
 *     :cond_a
 *     invoke-static {}, Lcom/pairip/licensecheck/LicenseClient;->isIsolatedProcess()Z   # :537
 *     move-result v1
 *     if-eqz v1, :cond_16
 *     const-string p0, "Skipping license check in isolated process."        # :544
 *     ...
 *     :cond_16
 *     sget-object v0, Lcom/pairip/licensecheck/LicenseClient;->mainThreadRunner:...
 * ```
 */
object LicenseClientCheckLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("LicenseClient"),
        string("Cannot check license with null context."),
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "isIsolatedProcess",
            parameters = emptyList(),
            returnType = "Z",
        ),
        string("Skipping license check in isolated process."),
    ),
)

/**
 * Matches `LicenseClient.processResponse(int, Bundle)`.
 *
 * Handles the licensing service reply: response code `0` validates the RS256 JWS through
 * `LicenseResponseHelper.validateResponse`, `2` starts the paywall and `3` is an invalid
 * package. Every failure path funnels into `handleError` → `startErrorDialogActivity` /
 * `startPaywallActivity` → `scheduleAppShutdown`, so this is the second-best single point
 * after [LicenseClientCheckLicenseFingerprint].
 *
 * The access flags come from smali (`private`); JADX prints `public` because it emits the
 * `-$$Nest$m` bridge instead. Verified against
 * `smali/classes2/com/pairip/licensecheck/LicenseClient.smali:2119`:
 *
 * ```
 * .method private processResponse(ILandroid/os/Bundle;)V
 *     invoke-static {p2, p1}, Lcom/pairip/licensecheck/LicenseResponseHelper;->validateResponse(Landroid/os/Bundle;Ljava/lang/String;)V   # :2142
 *     const-string p1, "PAYWALL_INTENT"                                     # :2184
 *     invoke-direct {p0, p1}, Lcom/pairip/licensecheck/LicenseClient;->startPaywallActivity(Landroid/app/PendingIntent;)V                # :2193
 * ```
 */
object LicenseClientProcessResponseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseResponseHelper;",
            name = "validateResponse",
            parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
            returnType = "V",
        ),
        string("PAYWALL_INTENT"),
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "startPaywallActivity",
            parameters = listOf("Landroid/app/PendingIntent;"),
            returnType = "V",
        ),
    ),
)

/**
 * Matches `LicenseClient.startPaywallActivity(PendingIntent)`.
 *
 * Schedules the process shutdown before launching `LicenseActivity` with
 * `ActivityType.PAYWALL`. Verified against
 * `smali/classes2/com/pairip/licensecheck/LicenseClient.smali:2494`:
 *
 * ```
 * .method private startPaywallActivity(Landroid/app/PendingIntent;)V
 *     invoke-direct {p0}, Lcom/pairip/licensecheck/LicenseClient;->scheduleAppShutdown()V   # :2506
 *     sget-object v0, Lcom/pairip/licensecheck/LicenseClient;->mainThreadRunner:...
 *     invoke-interface {v0, v1}, Lcom/pairip/licensecheck/LicenseClient$ImmediateTaskExecutor;->run(Ljava/lang/Runnable;)V   # :2515
 * ```
 */
object LicenseClientStartPaywallFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "scheduleAppShutdown",
            parameters = emptyList(),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient\$ImmediateTaskExecutor;",
            name = "run",
            parameters = listOf("Ljava/lang/Runnable;"),
            returnType = "V",
        ),
    ),
)

/**
 * Matches `LicenseResponseHelper.validateResponse(Bundle, String)`.
 *
 * Verifies the RS256 JWS in the licence response and that the package name matches.
 * No-oping it makes `processResponse` take the success branch instead of `handleError`,
 * which alone also removes every paywall/shutdown path.
 *
 * The class name is pinned because `SHA256withRSA` also occurs in `classes4/v7.1/b.smali`
 * (an OkHttp/TLS helper). Verified against
 * `smali/classes2/com/pairip/licensecheck/LicenseResponseHelper.smali:361`:
 *
 * ```
 * .method public static validateResponse(Landroid/os/Bundle;Ljava/lang/String;)V
 *     const-string v0, "alg"                      # :431
 *     ...
 *     const-string v1, "RS256"                    # :437
 *     ...
 *     const-string v0, "SHA256withRSA"            # :446
 * ```
 */
object LicenseResponseHelperValidateResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseResponseHelper;",
    name = "validateResponse",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    filters = listOf(
        string("alg"),
        string("RS256"),
        string("SHA256withRSA"),
    ),
)
