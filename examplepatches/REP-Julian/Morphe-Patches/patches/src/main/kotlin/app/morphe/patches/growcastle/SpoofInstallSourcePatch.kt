package app.morphe.patches.growcastle

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val INSTALLER_METHODS = setOf(
    "getInstallerPackageName",
    "getInstallingPackageName",
    "getInitiatingPackageName",
    "getOriginatingPackageName",
)

@Suppress("unused")
val spoofInstallSourcePatch = bytecodePatch(
    name = "Spoof install source",
    description = "Spoofs PackageManager and InstallSourceInfo installer getters to return com.android.vending (Google Play Store).",
) {
    compatibleWith("com.raongames.growcastle"("1.51.10"))

    execute {
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/pairip/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.name in INSTALLER_METHODS) {
                            val next = insns.getOrNull(index + 1)
                            if (next?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                val reg = (next as OneRegisterInstruction).registerA
                                mutableClassDefBy(classDef.type).methods
                                    .first { it.name == method.name && it.parameterTypes == method.parameterTypes }
                                    .replaceInstruction(index + 1, "const-string v$reg, \"com.android.vending\"")
                            }
                        }
                    }
                }
            }
        }
    }
}
