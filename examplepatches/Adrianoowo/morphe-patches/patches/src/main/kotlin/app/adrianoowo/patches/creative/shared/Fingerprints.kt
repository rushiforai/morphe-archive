package app.adrianoowo.patches.creative.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal val DashboardModuleClickFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "ambientControlNotAvailable",
        "bothEarbudsRequiredDialog",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "MegapodsP2",
        ),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
        string("ambientControlNotAvailable"),
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
    ),
)
