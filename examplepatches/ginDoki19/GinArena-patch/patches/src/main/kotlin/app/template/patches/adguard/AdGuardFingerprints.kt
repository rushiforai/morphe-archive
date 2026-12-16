package app.template.patches.adguard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * All anchors below are non-obfuscated literals that survive R8:
 *   - developer log strings
 *   - Kotlin data-class toString prefixes
 *   - parameter-name intrinsics
 * None reference an obfuscated class or method name, so a re-obfuscated
 * release (which happens every version) does not break them.
 *
 * Verified against:
 *   AdGuard 4.16.2 phone (versionCode 42422001):
 *     PlusManager      LK0/b;
 *     PaidLicense      LN0/k$n;
 *     LicenseDuration  LN0/k$l$a
 *   AdGuard 4.16.2 Android TV (versionCode 42422002):
 *     PlusManager      LE0/b;
 *     PaidLicense      LH0/i$n;
 *     LicenseDuration  LH0/i$l$a
 *   Also resolved on older builds: 4.15.2 (42321001), 4.16.0 (42420015),
 *   4.16.1 (42421001).
 */

/** Anchors the PlusManager implementation class. */
internal val PlusManagerClass = Fingerprint(
    strings = listOf("Failed to get state from backend. Remaining retry count: "),
)

/** Anchors PlusState.PaidLicense (data-class toString). */
internal val PaidLicenseClass = Fingerprint(
    strings = listOf("PaidLicense(licenseKey="),
)

/**
 * PlusManager.getCachedPlusState(): no params, returns PlusState,
 * reads cache (IGET_OBJECT) and writes it back (IPUT_OBJECT).
 * 4.15.2 -> N6()   4.16.0 -> N6()   4.16.2 -> N6() phone, X1() TV
 */
internal val GetPlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(opcode(Opcode.IGET_OBJECT), opcode(Opcode.IPUT_OBJECT)),
    custom = { m, _ -> m.parameterTypes.isEmpty() },
)

/**
 * PlusManager.setPlusState(PlusState): one arg, void, writes cache
 * (IPUT_OBJECT) then notifies observers (INVOKE_INTERFACE).
 * 4.15.2 -> rb(LK0/i;)V   4.16.0 -> xb(LN0/i;)V
 * 4.16.2 -> xb(LN0/k;)V phone, d2(LH0/i;)V TV
 *
 * The IPUT_OBJECT discriminator matters: other one-arg void methods in
 * PlusManager also call INVOKE_INTERFACE and would crash if matched.
 */
internal val SetPlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "V",
    filters = listOf(opcode(Opcode.IPUT_OBJECT), opcode(Opcode.INVOKE_INTERFACE)),
    custom = { m, _ -> m.parameterTypes.size == 1 },
)

/**
 * PlusManager.fetchAndUpdatePlusState(cacheStrategy, retryStrategy):
 * two args, returns PlusState, INSTANCE_OF then INVOKE_VIRTUAL.
 * 4.16.0 -> o7(LK0/a$a;LK0/a$e;)LN0/i;
 * 4.16.2 -> o7 phone, Y1 TV
 */
internal val FetchAndUpdatePlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(opcode(Opcode.INSTANCE_OF), opcode(Opcode.INVOKE_VIRTUAL)),
    custom = { m, _ ->
        // Both parameters must be objects. The retry wrapper in the same class
        // also takes two parameters and returns PlusState, but its first is a
        // boolean, so matching on shape alone would hit the wrong method.
        m.parameterTypes.size == 2 && m.parameterTypes.all { it.startsWith("L") }
    },
)

/**
 * PlusManager.fetchPlusStateForPromo(cacheStrategy, retryStrategy):
 * anchored on the Kotlin intrinsic parameter-name checks.
 * 4.16.0 -> l7(LK0/a$a;LK0/a$e;)LN0/i;
 * 4.16.2 -> l7 phone, Y0 TV
 */
internal val FetchPlusStateForPromo = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(string("cacheStrategy"), string("retryStrategy")),
)

/** PlusState.PaidLicense constructor (String, LicenseType, LicenseDuration, int, int, String). */
internal val PaidLicenseCtor = Fingerprint(
    classFingerprint = PaidLicenseClass,
    name = "<init>",
)

/** LicenseDuration.Lifetime.toString() - lets us resolve the singleton static field. */
internal val LifetimeDuration = Fingerprint(
    name = "toString",
    filters = listOf(string("Lifetime")),
)

/**
 * PlusManager.activateLicenseKey(String): one String arg, void, backend
 * re-verification via INVOKE_INTERFACE. Optional - methodOrNull skips it
 * when absent. 4.16.0 -> O2(...)V, 4.16.2 -> O2(...)V phone.
 * The Android TV build has no such method: layer 6 skips there.
 */
internal val ActivateLicenseKey = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "V",
    filters = listOf(opcode(Opcode.INVOKE_INTERFACE)),
    custom = { m, _ ->
        m.parameterTypes.size == 1 && m.parameterTypes[0] == "Ljava/lang/String;"
    },
)

/*
 * Update-check anchors (Disable update check) - documentation only, resolved by a
 * read-only literal scan in AdGuardUpdateCheckPatch.kt: the fingerprint matchers
 * bind the classes they resolve, which breaks byte-identical re-apply output.
 *
 * ApplicationUpdateManager's result is a sealed UpdateInfo with three cases, all
 * Kotlin data objects whose toString is a stable literal: FailedToCheckForUpdates,
 * UpToDate and Available(...). R8 rotates their class names every release
 * (4.16.2 phone: i/d$d$a, i/d$d$b, i/d$d$c); the TV build of the same version has
 * a second, unrelated "UpToDate" toString (b2/t$d$e), so the patch takes the
 * UpToDate class that shares FailedToCheckForUpdates' superclass.
 *
 * Verified against:
 *   AdGuard 4.16.2 phone (42422001):      FailedToCheckForUpdates i/d$d$a, UpToDate i/d$d$b
 *   AdGuard 4.16.2 Android TV (42422002): FailedToCheckForUpdates i/d$d$a, UpToDate i/d$d$b,
 *                                         plus unrelated "UpToDate" b2/t$d$e (filtered out
 *                                         by the superclass check in the patch)
 */
