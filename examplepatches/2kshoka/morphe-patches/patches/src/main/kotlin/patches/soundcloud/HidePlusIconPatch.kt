package patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import patches.shared.uniqueMatch

private const val NAV_TARGETS_PROVIDER =
    "Lcom/soundcloud/android/listeners/navigation/NavigationTargetsProvider;"

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

@Suppress("unused")
val hidePlusIconPatch = bytecodePatch(
    name = "Hide plus icon",
    description = "Hides SoundCloud's Plus (+) create/upload button from the bottom navigation bar.",
    default = false,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(originalInput)

    execute {
        val method = Fingerprint(
            definingClass = NAV_TARGETS_PROVIDER,
            returnType = "Ljava/io/Serializable;",
            parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
        ).uniqueMatch().method

        val insns = method.instructions.toList()
        val listField = insns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                insn.fieldRef()?.takeIf {
                    it.definingClass == NAV_TARGETS_PROVIDER && it.type == "Ljava/util/List;"
                }
            } else {
                null
            }
        } ?: throw PatchException("NavigationTargetsProvider list field not found")

        val providerIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                insn.fieldRef()?.let {
                    it.definingClass == NAV_TARGETS_PROVIDER && it.type == "Ljavax/inject/Provider;"
                } == true
        }
        if (providerIdx < 0) {
            throw PatchException("NavigationTargetsProvider plus provider lookup not found")
        }

        val impl = method.implementation
            ?: throw PatchException("NavigationTargetsProvider.getUpdatedTargets has no implementation")
        val paramWords = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
            method.parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
        val localCount = impl.registerCount - paramWords
        if (localCount < 2) {
            throw PatchException("NavigationTargetsProvider.getUpdatedTargets lacks local registers")
        }

        val thisReg = (insns[providerIdx] as TwoRegisterInstruction).registerB
        val listReg = 0
        val tempReg = 1
        if (thisReg > 15 || thisReg == listReg || thisReg == tempReg) {
            throw PatchException("NavigationTargetsProvider.getUpdatedTargets unexpected register layout")
        }

        // Replace in place so the branch target (:cond_4) stays attached to our first instruction.
        method.replaceInstruction(
            providerIdx,
            "iget-object v$listReg, v$thisReg, ${listField.definingClass}->${listField.name}:${listField.type}",
        )
        method.addInstructions(
            providerIdx + 1,
            """
                new-instance v$tempReg, Ljava/util/ArrayList;
                check-cast v$listReg, Ljava/util/Collection;
                invoke-direct {v$tempReg, v$listReg}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                return-object v$tempReg
            """.trimIndent(),
        )
    }
}