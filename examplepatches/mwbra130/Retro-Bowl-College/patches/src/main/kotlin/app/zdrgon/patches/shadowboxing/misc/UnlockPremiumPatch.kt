package app.zdrgon.patches.shadowboxing.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.shadowboxing.shared.Constants.COMPATIBILITY_SHADOW_BOXING
import app.zdrgon.patches.shadowboxing.shared.Strings.UNLOCK_PREMIUM_DESCRIPTION
import app.zdrgon.patches.shadowboxing.shared.Strings.UNLOCK_PREMIUM_LOG
import app.zdrgon.patches.shadowboxing.shared.Strings.UNLOCK_PREMIUM_NAME
import app.zdrgon.patches.shadowboxing.shared.Strings.UNLOCK_PREMIUM_NO_ARE_EQUAL_ERROR
import app.zdrgon.patches.shadowboxing.shared.Strings.UNLOCK_PREMIUM_NO_MOVE_RESULT_ERROR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = UNLOCK_PREMIUM_NAME,
    description = UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHADOW_BOXING)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = IsPremiumFingerprint.method
        val areEqualIndex = method.instructions.withIndex().singleOrNull { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lii/q;" &&
                reference.name == "a" &&
                reference.parameterTypes == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") &&
                reference.returnType == "Z"
        }?.index ?: throw PatchException(UNLOCK_PREMIUM_NO_ARE_EQUAL_ERROR)
        val moveResultIndex = areEqualIndex + 1
        val moveResult = method.instructions.getOrNull(moveResultIndex)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException(UNLOCK_PREMIUM_NO_MOVE_RESULT_ERROR)
        }
        val register = (moveResult as OneRegisterInstruction).registerA
        method.replaceInstruction(moveResultIndex, "const/4 v$register, 0x1")
        logger.info(UNLOCK_PREMIUM_LOG)
    }
}
