package me.toidicakhia.patches.calc991

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.matchSingle

/**
 * Central entitlement check used by every feature gate and ad loader. It
 * returns true for the paid flavor, when a purchase was verified in this
 * session, or when a valid license file exists on disk. The class and
 * method names are obfuscated in 7.7.8.345, so match them by signature.
 */
internal object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lygffpsehbd/h80/b;",
    name = "d",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

/**
 * License-file check behind the premium flag. The file content is compared
 * against the per-install UUID written at first purchase. The settings
 * screen also uses it directly to show "Purchased" instead of "Free".
 */
internal object LicenseFileCheckFingerprint : Fingerprint(
    definingClass = "Lygffpsehbd/h80/e;",
    name = "c",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

/**
 * PairIP signature check called from the PairIP Application wrapper in
 * attachBaseContext(). A repacked APK is signed with a different key, so the
 * check would throw before the app can start.
 */
internal object PairIpSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V"
)

/**
 * Static initializer of VMRunner. Its only job is to load libpairipcore.so;
 * the VM is never executed after patching, so the library is dead weight
 * (and its JNI_OnLoad is a second crash surface on 32-bit devices).
 */
internal object PairIpVmStaticInitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

/**
 * PairIP VM entry point used by the startup launcher and by the 21
 * virtualized background methods (ad SDK receivers, WorkManager workers).
 * The native interpreter aborts when the APK is re-signed, so the patch
 * makes it a no-op. The startup VM state is restored separately.
 */
internal object PairIpVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;"
)

/**
 * PairIP VM startup entry point, called from the static initializers of the
 * generated AppComponentFactory/CoreComponentFactory and the real
 * Application base class. It runs the encrypted startup program, which
 * populates the app's encrypted string constants and performs the license
 * check for this VM-based PairIP variant. The program must not run on a
 * re-signed APK, so the patch prepends a helper that restores the baked
 * runtime state instead.
 */
internal object PairIpStartupLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    parameters = emptyList(),
    returnType = "V"
)

/**
 * AppLovin native crash reporter loader. It loads
 * libapplovin-native-crash-reporter.so and, on success, installs signal
 * handlers via the native enable() method. Ads are already suppressed by
 * the premium gate, so the reporter is unused; making the loader report
 * failure keeps the 32-bit library (and its handlers) out of the process
 * on every build, including ones patched from the original split bundle.
 * Every caller already handles the load-failure result.
 */
internal object ApplovinNativeLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/impl/sdk/NativeCrashReporter;",
    name = "a",
    parameters = emptyList(),
    returnType = "Z"
)

/**
 * Prepends [instructions] to the single method matched by [fingerprint].
 * The original body remains after the prepended return as dead code, which
 * keeps the register allocation and try ranges of the original method
 * untouched.
 */
internal fun BytecodePatchContext.prependInstructions(
    fingerprint: Fingerprint,
    instructions: String
) {
    fingerprint.matchSingle().method.addInstructions(0, instructions)
}
