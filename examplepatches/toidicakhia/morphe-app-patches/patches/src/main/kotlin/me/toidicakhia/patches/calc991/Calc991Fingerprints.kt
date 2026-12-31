package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle

/**
 * Central entitlement check used by every feature gate and ad loader. It
 * returns true for the paid flavor, when a purchase was verified in this
 * session, or when a valid license file exists on disk. The class and
 * method names are obfuscated in 7.8.4.99, so match them by signature.
 */
internal object PremiumCheckFingerprint : Fingerprint(definingClass = "Lygffpsehbd/wc0/b;", name = "d",
    parameters = listOf("Landroid/content/Context;"), returnType = "Z")

/**
 * License-file check behind the premium flag. The file content is compared
 * against the per-install UUID written at first purchase. The settings
 * screen also uses it directly to show "Purchased" instead of "Free".
 */
internal object LicenseFileCheckFingerprint : Fingerprint(definingClass = "Lygffpsehbd/wc0/d;", name = "c",
    parameters = listOf("Landroid/content/Context;"), returnType = "Z")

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
    definingClass = "Lcom/applovin/impl/sdk/NativeCrashReporter;", name = "a",
    parameters = emptyList(), returnType = "Z")

/**
 * Prepends [instructions] to the single method matched by [fingerprint].
 * The original body remains after the prepended return as dead code, which
 * keeps the register allocation and try ranges of the original method
 * untouched.
 */
internal fun prependInstructions(fingerprint: Fingerprint, instructions: String) {
    fingerprint.matchSingle().method.addInstructions(0, instructions)
}
