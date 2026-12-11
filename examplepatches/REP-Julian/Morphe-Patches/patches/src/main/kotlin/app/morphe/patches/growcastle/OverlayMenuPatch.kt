package app.morphe.patches.growcastle

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val overlayMenuPatch = bytecodePatch(
    name = "Overlay menu (Experimental)",
    description = "Experimental: adds the MORPHE floating overlay menu with 23 runtime toggles for GrowCastle.",
    default = false,
) {
    compatibleWith("com.raongames.growcastle"("1.51.11"))
    dependsOn(growCastleExtractNativeLibsPatch, growCastleNativeLibPatch)
    extendWith("growcastle/classes.dex")

    execute {
        val activity = mutableClassDefBy("Lcom/unity3d/player/UnityPlayerActivity;")
        val onCreate = activity.methods.first { it.name == "onCreate" }
        onCreate.addInstruction(
            1,
            "invoke-static {p0}, Lcom/modmenu/OverlayMenu;->attach(Landroid/app/Activity;)V"
        )

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/modmenu/") || classDef.type.startsWith("Lcom/pairip/")) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Landroid/provider/Settings\$Secure;" &&
                            ref.name == "getString" &&
                            ref.parameterTypes.size == 2
                        ) {
                            val target = "Lcom/modmenu/DeviceSpoof;->getAndroidId(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;"
                            val replacement = if (insn.opcode == Opcode.INVOKE_STATIC) {
                                val r = insn as FiveRegisterInstruction
                                "invoke-static {v${r.registerC}, v${r.registerD}}, $target"
                            } else {
                                val r = insn as RegisterRangeInstruction
                                "invoke-static/range {v${r.startRegister} .. v${r.startRegister + r.registerCount - 1}}, $target"
                            }
                            mutableClassDefBy(classDef.type).methods
                                .first { it.name == method.name && it.parameterTypes == method.parameterTypes }
                                .replaceInstruction(index, replacement)
                        }
                    }
                }
            }
        }
    }
}
