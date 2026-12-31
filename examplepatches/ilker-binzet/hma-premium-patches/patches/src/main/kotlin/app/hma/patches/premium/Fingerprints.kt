package app.hma.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Getter that reads the premium flag:
 * `iget-object (this) → iget-object → iget-boolean <flag>:Z → return`.
 *
 * The owning class and the field are taken from `fieldReference` of the match, so the patch does
 * not depend on class or method names that change with obfuscation.
 */
object PremiumFlagGetterFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.IGET_OBJECT, MatchAfterWithin(2)),
        opcode(Opcode.IGET_BOOLEAN, MatchAfterWithin(2)),
        opcode(Opcode.RETURN, MatchAfterWithin(2)),
    ),
)

/**
 * Native license validation wrapper: `validateLicenseNative(...) → move-result → return`.
 * The body shape stayed stable across releases, so the call plus the return pattern is used
 * instead of a name.
 */
object ValidateLicenseFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/wowsoftware/hidemyandroid/jni/DeviceInfoProvider;",
            name = "validateLicenseNative",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.RETURN, MatchAfterWithin(1)),
    ),
)

/**
 * Offline license evaluation wrapper: `evalBlobNative(...) → move-result → return`.
 */
object EvalBlobFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/wowsoftware/hidemyandroid/jni/DeviceInfoProvider;",
            name = "evalBlobNative",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.RETURN, MatchAfterWithin(1)),
    ),
)
