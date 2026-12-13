package app.rimixyz.patches.thenotch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val ENTITLEMENT = "Lvh1;"
private const val TIER = "Leq5;"
private const val SOURCE = "Leg4;"

/**
 * The final entitlement arbiter. It receives the cached entitlement, an override enum and the
 * notification-ball state, and publishes the result consumed by every Pro check in the app.
 *
 * Identified by the enum ordinal read, the lifetime-source constant and the entitlement copy call.
 * Obfuscated classes are matched by signature and instructions, never by their short names.
 */
internal object EntitlementArbiterFingerprint : Fingerprint(
    definingClass = "L",
    name = "a",
    isStatic = true,
    returnType = "L",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal", returnType = "I"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(definingClass = SOURCE, name = "f", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = ENTITLEMENT, name = "a", returnType = "L"),
    ),
)

/**
 * The manifest names the PairIP wrapper as the application class. Its attachBaseContext starts a
 * license check before delegating to the real application, and a failed check opens an activity
 * that closes the app. The check call is the only startup trigger; no license provider is declared.
 */
internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "checkLicense",
            returnType = "V",
        ),
    ),
)

/**
 * The history screen computes its own isPro boolean from the same entitlement tier. The branch
 * that clears it is immediately after the PRO constant is loaded.
 */
internal object HistoryLockFingerprint : Fingerprint(
    definingClass = "L",
    name = "k",
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "I"),
    filters = listOf(
        fieldAccess(definingClass = ENTITLEMENT, name = "a", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = TIER, name = "g", opcode = Opcode.SGET_OBJECT),
        opcode(Opcode.IF_NE, InstructionLocation.MatchAfterImmediately()),
    ),
)
