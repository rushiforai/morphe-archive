package app.template.patches.adguard.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * AdGuard 4.16.1 (versionCode 42421001). R8 rotates the class names every release, so the anchors
 * are the developer log strings, the Kotlin data-class toString prefix and the parameter-name
 * intrinsics; all survive obfuscation.
 *
 * Observed in 4.16.1:
 *   PlusManager       LK0/b
 *   PaidLicense       LN0/i$n
 *   LicenseDuration   LN0/i$l$a
 *   Backend supporter LN0/f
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

/**
 * PlusManager.activateLicenseKey(String): one String parameter, void, backend re-verification via
 * INVOKE_INTERFACE. Optional: the patch still applies if the build lacks it.
 */
internal val ActivateLicenseKey = Fingerprint(
    classFingerprint = PlusManagerClass,
    returnType = "V",
    filters = listOf(opcode(Opcode.INVOKE_INTERFACE)),
    custom = { method, _ ->
        method.parameterTypes.size == 1 && method.parameterTypes[0] == "Ljava/lang/String;"
    },
)
