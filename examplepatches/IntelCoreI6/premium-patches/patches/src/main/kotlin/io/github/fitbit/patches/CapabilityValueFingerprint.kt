package io.github.fitbit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The Capability data class stores the capability id and its boolean value.
 * Patching its constructor lets us override one specific capability without
 * touching the shared eligibility flow or any other capability.
 */
object CapabilityValueFingerprint : Fingerprint(
    definingClass = "Lvlf;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/String;",
        ),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        opcode(Opcode.RETURN_VOID),
    ),
)
