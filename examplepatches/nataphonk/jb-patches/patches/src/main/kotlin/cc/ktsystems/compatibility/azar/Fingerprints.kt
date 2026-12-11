package cc.ktsystems.compatibility.azar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val PRESENTATION_FLAG = 0x8

/** Identify the presentation-display scan by Android APIs and its existing loop. */
internal object MirroringDisplayScanFingerprint : Fingerprint(
    name = "call", // java.util.concurrent.Callable override, not an obfuscated name.
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/hardware/display/DisplayManager;",
            name = "getDisplays",
            parameters = emptyList(),
            returnType = "[Landroid/view/Display;"
        ),
        opcode(Opcode.AGET_OBJECT, MatchAfterWithin(7)),
        methodCall(
            definingClass = "Landroid/view/Display;",
            name = "getFlags",
            parameters = emptyList(),
            returnType = "I",
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        literal(PRESENTATION_FLAG, listOf(Opcode.AND_INT_LIT8), MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/view/Display;",
            name = "getName",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(5)
        ),
        methodCall(
            definingClass = "Landroid/view/Display;",
            name = "getName",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(6)
        ),
        literal(1, listOf(Opcode.ADD_INT_LIT8), MatchAfterWithin(12)),
        opcode(Opcode.GOTO, MatchAfterImmediately())
    )
)
