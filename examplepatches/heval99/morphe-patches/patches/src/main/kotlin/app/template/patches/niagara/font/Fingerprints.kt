package app.template.patches.niagara.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The static initialiser of the font size enum (R8-renamed; its constants keep their names SCALE_80 .. SCALE_140 and
 * their tags scale_80 .. scale_140). Match indices: 0 = the last constant's name, 1 = its constructor call,
 * 2 = the array of all constants, 3 = its move-result-object, 4 = the write into the values field.
 */
internal object FontSizeEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("scale_80", "scale_100", "scale_140", "SCALE_80"),
    filters = listOf(
        string("SCALE_140"),
        opcode(Opcode.INVOKE_DIRECT_RANGE, location = MatchAfterWithin(5)),
        opcode(Opcode.FILLED_NEW_ARRAY_RANGE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
    ),
)
