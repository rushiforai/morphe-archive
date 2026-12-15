package app.zdrgon.patches.divtracker.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.divtracker.shared.Constants.COMPATIBILITY_DIVTRACKER
import app.zdrgon.patches.divtracker.shared.Strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = Strings.UNLOCK_PREMIUM_NAME,
    description = Strings.UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIVTRACKER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = PremiumLevelFingerprint.method
        val instructions = method.implementation!!.instructions
        val basicLoads = instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.SGET_OBJECT) {
                null
            } else {
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (reference?.definingClass == "LF4/u;" && reference.name == "e") index else null
            }
        }
        if (basicLoads.size != 1) {
            throw PatchException(Strings.basicLoadError(basicLoads.size))
        }
        val register = (instructions[basicLoads[0]] as Instruction21c).registerA
        method.replaceInstruction(
            basicLoads[0],
            "sget-object v$register, LF4/v;->e:LF4/v;",
        )
        logger.info(Strings.UNLOCK_PREMIUM_LOG_PINNED)
    }
}
