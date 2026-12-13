package app.morphe.patches.xphero

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.xphero.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ORIGINAL_CERT_SHA1 = "00b047aa6101e1153b821759677aa7362aeffb74"

@Suppress("unused")
val xpHeroSpoofSignaturePatch = bytecodePatch(
    name = "XP Hero | Spoof signature",
    description = "Spoofs Signature.toCharsString() calls to return the original XP Hero Play Store certificate (SHA-1: $ORIGINAL_CERT_SHA1).",
) {
    compatibleWith(Constants.XP_HERO)

    execute {
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/pairip/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Landroid/content/pm/Signature;" && ref.name == "toCharsString") {
                            val next = insns.getOrNull(index + 1)
                            if (next?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                val reg = (next as OneRegisterInstruction).registerA
                                mutableClassDefBy(classDef.type).methods
                                    .first { it.name == method.name && it.parameterTypes == method.parameterTypes }
                                    .replaceInstruction(index + 1, "const-string v$reg, \"$ORIGINAL_CERT_SHA1\"")
                            }
                        }
                    }
                }
            }
        }
    }
}
