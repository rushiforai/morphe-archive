package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val AAPAM_SETTINGS = "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val ASLI_4K_VIEW_TYPE = "Lcom/hotstar/widget/player/Asli4kBadgingView;"
private const val PLAYER_FRAGMENT_TYPE = "Lcom/hotstar/page/watch/player/PlayerFragment;"

@Suppress("unused")
val hide4kBadgePatch = patch(
    name = "Hide 4K badge",
    description = "Hides the permanent ASLI 4K logo during playback to reduce OLED burn-in risk.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val settingsClass = mutableClassDefBy(AAPAM_SETTINGS)
        val flagMethod = settingsClass.methods.firstOrNull {
            it.name == "isHide4kBadgePatchEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isHide4kBadgePatchEnabled() not found in $AAPAM_SETTINGS")
        flagMethod.returnEarly(true)

        // Hook every View.setVisibility(int) call made on Asli4kBadgingView inside PlayerFragment
        // without hardcoding R8 binding class names (Lje/a;, Lte/a;, etc.) or remote-config fields.
        val playerFrag = mutableClassDefBy(PLAYER_FRAGMENT_TYPE)
        for (method in playerFrag.methods) {
            val insns = method.implementation?.instructions ?: continue
            val badgeRegs = mutableSetOf<Int>()
            val hookSites = mutableListOf<Pair<Int, Int>>()
            insns.forEachIndexed { idx, insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fieldRef?.type == ASLI_4K_VIEW_TYPE) {
                        val reg = (insn as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.registerA
                        if (reg != null) badgeRegs.add(reg)
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL && badgeRegs.isNotEmpty()) {
                    val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (mRef?.definingClass == "Landroid/view/View;" &&
                        mRef.name == "setVisibility" &&
                        mRef.parameterTypes == listOf("I")
                    ) {
                        val five = insn as? FiveRegisterInstruction ?: return@forEachIndexed
                        if (five.registerC in badgeRegs) {
                            hookSites.add(idx to five.registerD)
                        }
                    }
                }
            }
            val filterRef = ImmutableMethodReference(AAPAM_SETTINGS, "filter4kBadgeVisibility", listOf("I"), "I")
            for ((idx, visReg) in hookSites.asReversed()) {
                val invokeInsn = if (visReg < 16) {
                    BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, visReg, 0, 0, 0, 0, filterRef)
                } else {
                    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, visReg, 1, filterRef)
                }
                method.addInstructions(idx, listOf(invokeInsn, BuilderInstruction11x(Opcode.MOVE_RESULT, visReg)))
            }
        }

        // Also guard LiveData observer callbacks/helpers referencing Asli4kBadgingView directly.
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/hotstar/widget/player/Asli4kBadgingView")) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val insns = method.implementation?.instructions ?: continue
                val hookSites = insns.mapIndexedNotNull { idx, insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@mapIndexedNotNull null
                    val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapIndexedNotNull null
                    if (mRef.definingClass == "Landroid/view/View;" &&
                        mRef.name == "setVisibility" &&
                        mRef.parameterTypes == listOf("I")
                    ) {
                        val five = insn as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
                        idx to five.registerD
                    } else {
                        null
                    }
                }
                val filterRef = ImmutableMethodReference(AAPAM_SETTINGS, "filter4kBadgeVisibility", listOf("I"), "I")
                for ((idx, visReg) in hookSites.asReversed()) {
                    val invokeInsn = if (visReg < 16) {
                        BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, visReg, 0, 0, 0, 0, filterRef)
                    } else {
                        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, visReg, 1, filterRef)
                    }
                    method.addInstructions(idx, listOf(invokeInsn, BuilderInstruction11x(Opcode.MOVE_RESULT, visReg)))
                }
            }
        }
    }
}
