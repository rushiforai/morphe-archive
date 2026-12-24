package app.template.patches.nagarik.mocklocation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/*
 * Location callback that writes the mock-provider flag, Lbc/a;->b(...).
 * The class name is R8-obfuscated; the fingerprint follows the
 * isFromMockProvider call to the boolean field it stores.
 */
object MockLocationFlagFingerprint : Fingerprint(
    name = "b",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/location/LocationResult;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/location/Location;",
            name = "isFromMockProvider",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(
            definingClass = "Ld8/g1;",
            name = "p",
            type = "Z",
            opcode = Opcode.IPUT_BOOLEAN,
        ),
    ),
)
