package app.zdrgon.patches.pikaspot.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.pikaspot.shared.Constants.COMPATIBILITY_PIKASPOT
import app.zdrgon.patches.pikaspot.shared.Strings
import app.zdrgon.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val SPOOF_CLASS = "Lapp/template/extension/pikaspot/AdvertiseSpoof;"
private const val SIGNATURE_UTILS_CLASS = "Lcom/pika/spot/utils/SignatureUtils;"

@Suppress("unused")
val spoofAppSignaturePatch = bytecodePatch(
    name = Strings.FIX_SERVER_NAME,
    description = Strings.FIX_SERVER_DESCRIPTION,
    default = true
) {
    compatibleWith(COMPATIBILITY_PIKASPOT)

    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val method = DeviceParamFingerprint.method
        val insns = method.instructionsOrNull?.toList()
            ?: throw PatchException(Strings.FIX_SERVER_ERROR)

        val index = insns.indexOfFirst { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@indexOfFirst false
            val reference = insn.getReference<MethodReference>() ?: return@indexOfFirst false
            reference.definingClass == SIGNATURE_UTILS_CLASS &&
                reference.name == "getSignature"
        }
        if (index < 0) {
            throw PatchException(Strings.FIX_SERVER_ERROR)
        }

        val invoke = insns[index] as Instruction35c
        if (invoke.registerCount != 3) {
            throw PatchException(Strings.FIX_SERVER_ERROR)
        }
        method.replaceInstruction(
            index,
            "invoke-static {v${invoke.registerD}, v${invoke.registerE}}, " +
                "$SPOOF_CLASS->getSignature(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;"
        )
        logger.info(Strings.FIX_SERVER_LOG)
    }
}
