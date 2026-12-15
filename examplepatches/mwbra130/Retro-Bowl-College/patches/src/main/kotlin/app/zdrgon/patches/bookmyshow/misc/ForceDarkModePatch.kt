package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW_EXPERIMENTAL
import app.zdrgon.patches.bookmyshow.shared.Strings.FORCE_DARK_MODE_CONST_NOT_FOUND
import app.zdrgon.patches.bookmyshow.shared.Strings.FORCE_DARK_MODE_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.FORCE_DARK_MODE_LOG
import app.zdrgon.patches.bookmyshow.shared.Strings.FORCE_DARK_MODE_NAME
import app.zdrgon.patches.bookmyshow.shared.Strings.FORCE_DARK_MODE_NIGHT_MODE_CALL_NOT_FOUND
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private object ForceDarkModeFingerprint : Fingerprint(
    definingClass = "Lcom/movie/bms/BMSApplication;",
    name = "onCreate",
    returnType = "V",
)

@Suppress("unused")
val forceDarkModePatch = bytecodePatch(
    name = FORCE_DARK_MODE_NAME,
    description = FORCE_DARK_MODE_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW_EXPERIMENTAL)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = ForceDarkModeFingerprint.method
        val instructions = method.implementation!!.instructions
        val nightModeCall = instructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC) {
                false
            } else {
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroidx/appcompat/app/AppCompatDelegate;" &&
                    reference.name == "N" &&
                    reference.returnType == "V"
            }
        }
        if (nightModeCall < 1) {
            throw PatchException(FORCE_DARK_MODE_NIGHT_MODE_CALL_NOT_FOUND)
        }
        val constInstruction = instructions[nightModeCall - 1]
        if (constInstruction.opcode != Opcode.CONST_4) {
            throw PatchException(FORCE_DARK_MODE_CONST_NOT_FOUND)
        }
        val const11n = constInstruction as Instruction11n
        if (const11n.narrowLiteral != 1) {
            throw PatchException(FORCE_DARK_MODE_CONST_NOT_FOUND)
        }
        method.replaceInstruction(
            nightModeCall - 1,
            "const/4 v${const11n.registerA}, 0x2",
        )
        logger.info(FORCE_DARK_MODE_LOG)
    }
}
