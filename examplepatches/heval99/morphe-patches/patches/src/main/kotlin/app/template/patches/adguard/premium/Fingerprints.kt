package app.template.patches.adguard.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * AdGuard 4.16.2 (versionCode 42422001; 4.16.1 had the same shapes). R8 rotates the class names
 * every release, so the anchors are the developer log strings, the Kotlin data-class toString
 * prefix and the parameter-name intrinsics; all survive obfuscation.
 *
 * Observed in 4.16.2:
 *   PlusManager       LK0/b
 *   PaidLicense       LN0/k$n
 *   LicenseDuration   LN0/k$l$a
 *
 * The Android TV build of the same version (versionCode 42422002, issue #221) is a separate R8 run:
 * PlusManager LE0/b, PaidLicense LH0/i$n, LicenseDuration LH0/i$l$a. Every fingerprint below still
 * matches it OK-unique, because they are string and shape anchors, not class names.
 */

/** The PlusManager implementation class. */
internal val PlusManagerClass = Fingerprint(
    strings = listOf("Failed to get state from backend. Remaining retry count: "),
)

/** PlusState.PaidLicense, via its data-class toString. */
internal val PaidLicenseClass = Fingerprint(
    strings = listOf("PaidLicense(licenseKey="),
)

/**
 * PlusManager.getCachedPlusState(): no parameters, returns PlusState, reads the cache
 * (IGET_OBJECT) and writes it back (IPUT_OBJECT).
 */
internal val GetPlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(opcode(Opcode.IGET_OBJECT), opcode(Opcode.IPUT_OBJECT)),
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

/**
 * PlusManager.setPlusState(PlusState): one parameter, void, writes the cache (IPUT_OBJECT) then
 * notifies observers (INVOKE_INTERFACE). The IPUT_OBJECT filter keeps the other one-argument
 * void methods in PlusManager out.
 */
internal val SetPlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "V",
    filters = listOf(opcode(Opcode.IPUT_OBJECT), opcode(Opcode.INVOKE_INTERFACE)),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/**
 * PlusManager.fetchAndUpdatePlusState(cacheStrategy, retryStrategy): two object parameters,
 * returns PlusState, INSTANCE_OF then INVOKE_VIRTUAL.
 */
internal val FetchAndUpdatePlusState = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(opcode(Opcode.INSTANCE_OF), opcode(Opcode.INVOKE_VIRTUAL)),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes.all { it.startsWith("L") }
    },
)

/**
 * PlusManager.fetchPlusStateForPromo(cacheStrategy, retryStrategy), anchored on the Kotlin
 * parameter-name intrinsics.
 */
internal val FetchPlusStateForPromo = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "L",
    filters = listOf(string("cacheStrategy"), string("retryStrategy")),
)

/** PlusState.PaidLicense(String, LicenseType, LicenseDuration, int, int, String). */
internal val PaidLicenseCtor = Fingerprint(
    classFingerprint = PaidLicenseClass,
    name = "<init>",
)

/** PlusState.LicenseDuration.Lifetime.toString(), used to resolve the singleton field. */
internal val LifetimeDuration = Fingerprint(
    name = "toString",
    filters = listOf(string("Lifetime")),
)
