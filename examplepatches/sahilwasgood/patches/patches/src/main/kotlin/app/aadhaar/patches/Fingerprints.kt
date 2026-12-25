package app.aadhaar.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints for Aadhaar (in.gov.uidai.pehchaan v1.5.8, code 180).
 *
 * The app ships behind PairIP (Google) VM-encryption: `com.pairip.application.Application`
 * wraps the real application, `com.pairip.SignatureCheck.verifyIntegrity` throws on a
 * re-signed APK, and `com.pairip.licensecheck.LicenseClient.checkLicense` binds the Play
 * licensing service from `attachBaseContext`. Those Java entry points are plaintext and
 * pinned by exact class + method below (the PairIP package names are not obfuscated).
 *
 * Layers 2+3 (Splash gates + merged engine) are obfuscated (a..z, a0..), so those
 * fingerprints match on stable string constants and framework APIs instead:
 *  - Splash C(): XposedHelpers class probe + substrate/frida file probes.
 *  - Splash E(): merges the two root-tool package lists (general.b h0/z0) + file list (i0).
 *  - Splash F(): http_proxy Settings.Global + http.proxyHost property probe.
 *  - Splash G() (static): /proc/self/maps + /data/local/tmp + stack-trace scan.
 *  - Splash H() (static): Debug.isDebuggerConnected + TracerPid read.
 *  - fb.a(Context): the merged engine - one static method that shuffles 34 checks
 *    (15 native-bitmask `general.f` + 18 Java `general.c` modes + 1 `general.e`
 *    Xposed-module-marker scan) and returns the first hit. Patching its entry point
 *    retires the whole engine at once.
 *  - general.e.a(Context): the Xposed-module marker scan over every installed app.
 *  - general.c.a(Context): the 19-mode Java check battery (dex body too large for jadx,
 *    matched here by the interface it implements).
 */

/**
 * PairIP application wrapper. `attachBaseContext` runs VMRunner setup, signature
 * verification and the Play license check before the real app starts, so a re-signed
 * build dies here before the UI even appears. Neutralising the two calls (keeping
 * `VMRunner.setContext`, which the encrypted code paths need) lets startup proceed.
 *
 * The class name is not obfuscated, so it is safe to pin exactly.
 */
object PairIpApplicationAttachFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(smali = "Lcom/pairip/VMRunner;->setContext(Landroid/content/Context;)V"),
        methodCall(smali = "Lcom/pairip/SignatureCheck;->verifyIntegrity(Landroid/content/Context;)V"),
        methodCall(smali = "Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V")
    )
)

/**
 * `com.pairip.SignatureCheck.verifyIntegrity` - hashes the APK signing certificate
 * (SHA-256, Base64) and throws `SignatureTamperedException` on mismatch. Entry-point
 * rewrite to a no-op return.
 */
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(smali = "Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;")
    )
)

/**
 * `com.pairip.licensecheck.LicenseClient.checkLicense` - starts the Play licensing
 * check (with background re-checks in `initializeLicenseCheck`). Entry-point rewrite
 * to a no-op return stops both the initial and repeated checks.
 */
object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

/**
 * Splash `C()` - Xposed class presence (`de.robv.android.xposed.XposedHelpers`)
 * plus frida/substrate file probes. Instance method returning boolean.
 */
object SplashGateCFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/onboarding/SplashActivity;",
    name = "C",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("de.robv.android.xposed.XposedHelpers")
    )
)

/**
 * Splash `E()` - installed-root-tool blacklist (two merged package lists from
 * `general.b`) plus the 36-path file list. Instance method returning boolean.
 */
object SplashGateEFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/onboarding/SplashActivity;",
    name = "E",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lin/gov/uidai/pehchaan/general/b;",
            name = "h0"
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lin/gov/uidai/pehchaan/general/b;",
            name = "z0"
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lin/gov/uidai/pehchaan/general/b;",
            name = "i0"
        )
    )
)

/**
 * Splash `F()` - HTTP proxy probe (`http_proxy` + `http.proxyHost`).
 * Instance method returning boolean.
 */
object SplashGateFFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/onboarding/SplashActivity;",
    name = "F",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("http_proxy"),
        string("http.proxyHost")
    )
)

/**
 * Splash static `G()` - /proc/self/maps scan (LOADED/frida/xposed), /data/local/tmp
 * listing (frida/gdb/strace) and call-stack scan. Static method returning boolean.
 */
object SplashGateGFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/onboarding/SplashActivity;",
    name = "G",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("frida"),
        string("/proc/self/maps")
    )
)

/**
 * Splash static `H()` - debugger probe (`Debug.isDebuggerConnected` + TracerPid
 * read from /proc/self/status). Static method returning boolean.
 */
object SplashGateHFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/onboarding/SplashActivity;",
    name = "H",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Landroid/os/Debug;->isDebuggerConnected()Z"),
        string("/proc/self/status")
    )
)

/**
 * The merged security engine entry point: `fb.a(Context)` shuffles 34 checks
 * (native bitmask modes, Java re-implementations, and the general.e marker scan)
 * and returns the first violation as a `util.z` (or null when clean). Forcing a
 * null return retires Layer 3 entirely, in one edit.
 *
 * The class lives under an ML Kit package name; the fingerprint pins the method
 * shape (static, Context in, util.z out) plus the `GeneralCameraFeature.d()`
 * native-verdict call that every run starts with.
 */
object MergedEngineFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/mlkit_vision_document_scanner/fb;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lin/gov/uidai/pehchaan/in/gov/uidai/pehchaan/util/z;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(smali = "Lin/gov/uidai/pehchaan/general/GeneralCameraFeature;->d()I")
    )
)

/**
 * `general.e.a(Context)` - the Xposed-module marker scan: walks every installed
 * non-system app looking for `xposedmodule`/`xposedminversion` meta-data or
 * `assets/xposed_init` / `META-INF/xposed/java_init.list` zip entries. This is the
 * check that trips on any installed (even disabled) Xposed-module app.
 */
object XposedMarkerScanFingerprint : Fingerprint(
    definingClass = "Lin/gov/uidai/pehchaan/general/e;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(smali = "Landroid/content/pm/PackageManager;->getInstalledApplications(I)Ljava/util/List;")
    )
)

/**
 * `LicenseClient.performLocalInstallerCheck()` - the local gate behind the
 * "Get this app from Play" paywall: compares the install source against
 * `com.android.vending` and fails for any sideloaded/re-signed build. Forcing
 * true retires the paywall path.
 */
object LocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Landroid/content/pm/PackageManager;->getInstallSourceInfo(Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;"),
        string("com.android.vending")
    )
)

/**
 * `LicenseClient.isLocalCheckPassed()` - state probe consulted by the
 * encrypted VM paths; forcing true keeps them on the licensed branch.
 */
object LocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "licenseCheckState"
        )
    )
)

/**
 * `LicenseActivity.onStart()` - paints the "Get this app from Play" error /
 * paywall dialog. Entry-point no-op (keeping the super call) so the activity
 * finishes blank instead of blocking the app.
 */
object LicenseActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "onStart",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Landroid/app/Activity;->onStart()V"),
        string("activitytype")
    )
)

/**
 * `LicenseClient.processResponse(int, Bundle)` - turns a NOT_LICENSED verdict
 * into the close-app intent / shutdown. Entry-point no-op so a failed
 * Playstamp verdict can never terminate the app.
 */
object ProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;")
)

/**
 * `LicenseClient.handleError(...)` - the error path that schedules shutdown
 * and shows the error dialog. Entry-point no-op.
 */
object HandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;")
)

/**
 * `LicenseClient.scheduleAppShutdown()` - delayed-exit scheduler used by the
 * license failure paths. Entry-point no-op.
 */
object ScheduleShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf()
)

/**
 * `KeyImportActivity$2.onActionRequired(PendingIntent)` - launches the Play
 * intent ("Get this app from Play") when the VM key import needs Playstore
 * action. Entry-point no-op so the redirect never fires.
 */
object KeyImportActionRequiredFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportActivity\$2;",
    name = "onActionRequired",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;")
)

/**
 * `KeyImportActivity$2.onSuccess()` - restarts the app after a successful key
 * import. Entry-point no-op: without a Play-verified key the import can never
 * succeed, and the restart cycle is what exits the process.
 */
object KeyImportSuccessFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportActivity\$2;",
    name = "onSuccess",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf()
)

/**
 * `KeyImportActivity$2.onFailure(Exception)` - shows the key-import error
 * dialog. Entry-point no-op.
 */
object KeyImportFailureFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportActivity\$2;",
    name = "onFailure",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Exception;")
)

/**
 * `KeyImportActivity.closeApp()` / `exitProcess()` - the exit doors behind the
 * error dialog. Entry-point no-ops.
 */
object KeyImportCloseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportActivity;",
    name = "closeApp",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf()
)

object KeyImportExitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportActivity;",
    name = "exitProcess",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf()
)

/**
 * `KeyImportAppComponentFactory.isEncryptionKeyPresent()` - the factory gates
 * every component (activity/application/provider/...) on the VM encryption key
 * being present; when absent it routes to KeyImportActivity first. Forcing
 * true skips the KeyImport flow entirely.
 */
object EncryptionKeyPresentFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/vmencryption/KeyImportAppComponentFactory;",
    name = "isEncryptionKeyPresent",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Lcom/pairip/vmencryption/KeyStoreManager;->isEncryptionKeyPresent(I)Z")
    )
)

/**
 * `StartupLauncher.launch()` - called from `CoreComponentFactory.<clinit>`;
 * runs the encrypted VM startup program. Without a Play-verified key the VM
 * decrypt throws in static init and the process dies before the UI. Entry-point
 * no-op (keeping the launchCalled guard semantics irrelevant).
 */
object StartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Lcom/pairip/VMRunner;->invoke(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;")
    )
)

/**
 * Compose Dialog window security flag: `androidx.compose.ui.window.y` applies
 * `Window.setFlags(8192, -8193)` (FLAG_SECURE) when its `secure` boolean is true.
 * The Aadhaar security dialogs go through this path. Rewriting the setFlags call
 * to clearFlags makes every such dialog capturable.
 */
object ComposeDialogSecureFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/window/y;",
    filters = listOf(
        literal(8192),
        methodCall(smali = "Landroid/view/Window;->setFlags(II)V")
    )
)
