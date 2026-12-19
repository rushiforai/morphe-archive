package app.morphe.patches.rustoretv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private val badgeInstalledMethodFingerprint = methodFingerprint(
    definingClass = "Lkd0/j;",
    name = "e",
    returnType = "V",
    parameters = listOf("I", "Landroidx/compose/runtime/a;"),
)

private val badgeRouterMethodFingerprint = methodFingerprint(
    definingClass = "Lkd0/j;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lbj0/a;", "Ljava/lang/String;", "I", "Landroidx/compose/runtime/a;", "I"),
)

@Suppress("unused")
val showUpdateBadgePatch = bytecodePatch(
    name = "Бейдж «Обновление» на карточке",
    description = "Показывает «Обновление» вместо «Установлено» на витрине для приложений с доступным обновлением.",
    default = true,
) {
    compatibleWith(RUSTORE_TV_COMPATIBILITY)

    execute {
        val jClass = badgeInstalledMethodFingerprint.classDef
        val eMethod = badgeInstalledMethodFingerprint.method
        val fMethod = badgeRouterMethodFingerprint.method

        val imm = ImmutableMethod.of(eMethod)
        val uMethod = MutableMethod(
            ImmutableMethod(
                imm.definingClass,
                "u",
                imm.parameters,
                imm.returnType,
                imm.accessFlags,
                imm.annotations,
                imm.hiddenApiRestrictions,
                imm.implementation,
            ),
        )

        val uInstructions = uMethod.implementation!!.instructions

        // 1. Change Compose restartGroup key (1482637750 -> 1482637751) so Open <-> IdleUpdate never skips
        val keyIdx = uInstructions.indexOfFirst {
            it is Instruction31i && it.narrowLiteral == 1482637750
        }
        if (keyIdx >= 0) {
            val reg = (uInstructions[keyIdx] as OneRegisterInstruction).registerA
            uMethod.replaceInstruction(keyIdx, "const v$reg, 1482637751")
        }

        // 2. Replace b.r.d(R.string.app_list_installed, r11) with "Обновление"
        val strCallIdx = uInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.endsWith("->d(ILandroidx/compose/runtime/a;)Ljava/lang/String;") == true
        }
        if (strCallIdx < 0) error("Failed to find string lookup in kd0.j.e")
        val strReg = (uInstructions[strCallIdx + 1] as OneRegisterInstruction).registerA
        uMethod.replaceInstruction(strCallIdx, "const-string v$strReg, \"Обновление\"")
        uMethod.replaceInstruction(strCallIdx + 1, BuilderInstruction10x(Opcode.NOP))

        // 3. Bypass x11.f1721d = new f(i11) so recomposition does not revert to kd0.j.e
        val endGroupIdx = uInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE &&
                (insn as? ReferenceInstruction)?.reference?.toString() ==
                "Landroidx/compose/runtime/a;->x()Landroidx/compose/runtime/f;"
        }
        if (endGroupIdx >= 0) {
            val ifIdx = (endGroupIdx + 1 until uInstructions.size).firstOrNull { idx ->
                uInstructions[idx].opcode == Opcode.IF_EQZ
            }
            if (ifIdx != null) {
                val ifInsn = uMethod.getInstruction<BuilderInstruction21t>(ifIdx)
                uMethod.replaceInstruction(ifIdx, BuilderInstruction10t(Opcode.GOTO, ifInsn.target))
            }
        }

        jClass.methods.add(uMethod)

        // 4. Route IdleUpdate (bj0.a$d) in kd0.j.f to kd0.j.u
        val fInstructions = fMethod.implementation!!.instructions
        val eCallIdx = fInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                (insn as? ReferenceInstruction)?.reference?.toString() ==
                "Lkd0/j;->e(ILandroidx/compose/runtime/a;)V"
        }
        if (eCallIdx < 0) error("Failed to find call to kd0.j.e in kd0.j.f")

        val eCallInsn = fMethod.getInstruction<FiveRegisterInstruction>(eCallIdx)
        val vA = eCallInsn.registerC
        val vB = eCallInsn.registerD

        fMethod.removeInstruction(eCallIdx)
        fMethod.addInstructions(
            eCallIdx,
            """
                move-object/from16 v$vA, p0
                instance-of v$vA, v$vA, Lbj0/a${'$'}d;
                if-eqz v$vA, :call_e
                const/4 v$vA, 0x0
                invoke-static {v$vA, v$vB}, Lkd0/j;->u(ILandroidx/compose/runtime/a;)V
                goto :after_badge
                :call_e
                const/4 v$vA, 0x0
                invoke-static {v$vA, v$vB}, Lkd0/j;->e(ILandroidx/compose/runtime/a;)V
                :after_badge
            """.trimIndent(),
        )
    }
}
