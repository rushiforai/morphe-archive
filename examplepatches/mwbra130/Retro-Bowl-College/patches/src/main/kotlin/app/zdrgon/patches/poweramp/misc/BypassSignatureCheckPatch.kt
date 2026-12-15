package app.zdrgon.patches.poweramp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zdrgon.patches.poweramp.shared.Constants.COMPATIBILITY_POWERAMP
import app.zdrgon.patches.poweramp.shared.Strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private object SignatureCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    definingClass = "Lcom/maxmpz/app/base/BaseApplication;",
    name = "onCreate",
    strings = listOf("Detected version change, from="),
)

@Suppress("unused")
val bypassSignatureCheckPatch = bytecodePatch(
    name = Strings.BYPASS_SIGNATURE_CHECK_NAME,
    description = Strings.BYPASS_SIGNATURE_CHECK_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_POWERAMP)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = SignatureCheckFingerprint.method
        val instructions = method.instructions
        val warningPosts = instructions.indices.filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference
                as? MethodReference
            instructions[index].opcode == Opcode.INVOKE_DIRECT &&
                reference?.name == "<init>" &&
                reference.parameterTypes ==
                listOf("Lcom/maxmpz/app/base/BaseApplication;", "I")
        }
        if (warningPosts.size != 1) {
            throw PatchException(Strings.signatureCheckAnchorError(warningPosts.size))
        }
        val warningIndex = warningPosts[0]
        val postIndices = (warningIndex + 1..warningIndex + 4).filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference
                as? MethodReference
            instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.returnType == "V" &&
                reference.parameterTypes == listOf("Ljava/lang/Runnable;", "J")
        }
        if (postIndices.size != 1) {
            throw PatchException(Strings.signatureCheckPostError(postIndices.size))
        }
        val postIndex = postIndices[0]
        val flagStoreIndex = (postIndex + 1 until instructions.size).firstOrNull { index ->
            instructions[index].opcode == Opcode.SPUT_BOOLEAN &&
                instructions[index - 1].opcode == Opcode.XOR_INT_2ADDR
        } ?: throw PatchException(Strings.BYPASS_SIGNATURE_CHECK_FLAG_STORE_NOT_FOUND)
        val flagField = (instructions[flagStoreIndex] as? ReferenceInstruction)?.reference
            as? FieldReference
            ?: throw PatchException(Strings.BYPASS_SIGNATURE_CHECK_FLAG_STORE_NOT_FOUND)
        val flagRegister = (instructions[flagStoreIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException(Strings.BYPASS_SIGNATURE_CHECK_FLAG_STORE_NOT_FOUND)
        method.addInstructions(
            flagStoreIndex + 1,
            "const/4 v$flagRegister, 0x0\n" +
                "sput-boolean v$flagRegister, ${flagField.definingClass}->${flagField.name}:Z",
        )
        method.addInstructionsWithLabels(
            postIndex,
            "goto :after_warning_post",
            ExternalLabel("after_warning_post", method.getInstruction(postIndex + 1)),
        )
        logger.info(Strings.BYPASS_SIGNATURE_CHECK_LOG_FORCED)
    }
}
