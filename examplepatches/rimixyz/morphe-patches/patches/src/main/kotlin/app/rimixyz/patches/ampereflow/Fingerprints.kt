package app.rimixyz.patches.ampereflow

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PREFS_HELPER = "Lqv2;"
private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"
private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

/**
 * Premium arbiter of the preferences helper.
 *
 * It returns true when either of two boolean preference keys is set: the
 * lifetime key written by the one-time product flow and the subscription
 * key written by the subscription flow. Every premium check in the app
 * funnels through this getter, including the locked styles, widgets and
 * preferences, the paywall, and the gate that keeps the ad SDK and the
 * app-open ad manager from being initialized at all. Filters follow
 * bytecode order (fields and literals in this method: the preferences
 * field, the lifetime key, a getBoolean call, the subscription key, then
 * the second getBoolean call), so the fingerprint matches as an ordered
 * subsequence and survives further obfuscation of class and member names.
 */
internal object PremiumStatusFingerprint : Fingerprint(
    definingClass = PREFS_HELPER,
    name = "q0",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(definingClass = PREFS_HELPER, name = "b", opcode = Opcode.SGET_OBJECT),
        string("jl345j34lk5j34lk5j43lk5j34lk5j43"),
        methodCall(
            definingClass = SHARED_PREFERENCES,
            name = "getBoolean",
            returnType = "Z",
        ),
        string("lk32j4l23kj423lk4jlk2j4l23"),
        methodCall(
            definingClass = SHARED_PREFERENCES,
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * Isolated lifetime getter: only the one-time product preference key.
 * Forced alongside the arbiter so no path can read a stale lifetime flag.
 * Filters follow bytecode order: the preferences field, the lifetime key,
 * then the getBoolean call.
 */
internal object PremiumLifetimeFingerprint : Fingerprint(
    definingClass = PREFS_HELPER,
    name = "I",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(definingClass = PREFS_HELPER, name = "b", opcode = Opcode.SGET_OBJECT),
        string("jl345j34lk5j34lk5j43lk5j34lk5j43"),
        methodCall(
            definingClass = SHARED_PREFERENCES,
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * Isolated subscription getter: only the subscription preference key.
 * Forced alongside the arbiter so no path can read a stale subscription
 * flag. Filters follow bytecode order: the preferences field, the
 * subscription key, then the getBoolean call.
 */
internal object PremiumSubsFingerprint : Fingerprint(
    definingClass = PREFS_HELPER,
    name = "e0",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(definingClass = PREFS_HELPER, name = "b", opcode = Opcode.SGET_OBJECT),
        string("lk32j4l23kj423lk4jlk2j4l23"),
        methodCall(
            definingClass = SHARED_PREFERENCES,
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * Single entry point of the PairIP license check in this build.
 *
 * The manifest names the PairIP wrapper as the application class; its
 * attachBaseContext calls checkLicense before delegating to the real
 * application. That call starts a local installer check (which fails for
 * installs outside the Play Store) plus a remote licensing service check,
 * and a failure opens a license activity that closes the app. There is no
 * PairIP VM in this build (no VM runner, no native PairIP library), so
 * this Java entry point is the only trigger to neutralize; the repeated
 * checks are scheduled from inside checkLicense itself. Filters follow
 * bytecode order (the null-context log literal, the isolated-process
 * call, then the skip log literal).
 */
internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        string("Cannot check license with null context."),
        methodCall(definingClass = PAIRIP_LICENSE_CLIENT, name = "isIsolatedProcess"),
        string("Skipping license check in isolated process."),
    ),
)
