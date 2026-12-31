/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/RemoveMetaAiPatch.kt
// Independent KazeXor Meta AI suppressor using structural DEX scanning & runtime MobileConfig gating.

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MC_UNSAFE_CONTEXT_CLASS = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val TYPE_FBLITE_TEXT_VIEW = "Lcom/facebook/litho/LithoView;"

private val KZX_AI_GATE_MARKERS = listOf("meta_ai", "gen_ai", "ai_studio", "imagine")
private val KZX_AI_DRAWER_PLUGINS = setOf(
    "MetaAiHomeDrawerPluginSpec",
    "MetaAiTabPluginSpec",
    "AiHomeEntryPointSpec",
)

private fun Instruction.writesAnyReg(targets: Set<Int>): Boolean = when (opcode) {
    Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16,
    Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16,
    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT,
    Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE ->
        (this as? OneRegisterInstruction)?.registerA in targets
    else -> false
}

@Suppress("unused")
val kzxMetaAiSuppressorPatch = bytecodePatch(
    name = "KazeXor AI Suppression Suite",
    description = "Suppress Meta AI search prompts, floating AI button, and AI drawer entry points.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    extendWith(EXTENSION_FILE)
    dependsOn(messengerSettingsMenuPatch)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.REMOVE_META_AI)

        // 1. Structural discovery of MobileConfigUnsafeContext boolean getter & Meta AI config prefix.
        val mcInterface = mutableClassDefByOrNull(MC_UNSAFE_CONTEXT_CLASS)
        val mcImplTypes = mutableSetOf<String>()
        if (mcInterface != null) {
            classDefForEach { cd ->
                if (cd.interfaces.contains(MC_UNSAFE_CONTEXT_CLASS) || cd.superclass == MC_UNSAFE_CONTEXT_CLASS) {
                    mcImplTypes += cd.type
                }
            }
        }

        var kzxPrefix: String? = null
        var kzxMcGetter: String? = null

        classDefForEach { cd ->
            if (kzxPrefix != null && kzxMcGetter != null) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                val strings = m.stringConstants()
                if (strings.none { s -> KZX_AI_GATE_MARKERS.any { s.contains(it, ignoreCase = true) } }) continue
                val insns = impl.instructions.toList()
                for (i in insns.indices) {
                    val call = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (call.definingClass == MC_UNSAFE_CONTEXT_CLASS &&
                        call.parameterTypes == listOf("J") &&
                        call.returnType == "Z"
                    ) {
                        kzxMcGetter = call.name
                        for (back in (i - 1) downTo maxOf(0, i - 6)) {
                            val ref = (insns[back] as? ReferenceInstruction)?.reference
                            if (ref is com.android.tools.smali.dexlib2.iface.reference.StringReference &&
                                KZX_AI_GATE_MARKERS.any { ref.string.contains(it, ignoreCase = true) }
                            ) {
                                kzxPrefix = ref.string.substringBefore('.')
                                break
                            }
                        }
                        if (kzxPrefix == null) kzxPrefix = "meta_ai"
                        break
                    }
                }
            }
        }

        val resolvedPrefix = kzxPrefix ?: "meta_ai"
        val appCreate = ensureMessengerLifecycleHooked()
        if (appCreate.localRegisterCount() < 1) {
            throw PatchException("KazeXor removeMetaAi: insufficient registers in Application.onCreate")
        }
        appCreate.addInstructions(
            0,
            """
                const-string v0, "$resolvedPrefix"
                invoke-static {v0}, $RUNTIME_CLASS->setMetaAiFlagPrefix(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 2. Gate MobileConfigUnsafeContext.(J)Z implementations when Meta AI suppression is active.
        val getterName = kzxMcGetter
        if (getterName != null) {
            for (implType in mcImplTypes) {
                val mcClass = mutableClassDefByOrNull(implType) ?: continue
                val target = mcClass.methods.firstOrNull {
                    it.name == getterName && it.parameterTypes == listOf("J") && it.returnType == "Z" && it.implementation != null
                } ?: continue
                if (target.localRegisterCount() < 1) continue
                target.addInstructionsWithLabels(
                    0,
                    """
                        const/4 v0, 0x1
                        invoke-static {p1, p2, v0}, $RUNTIME_CLASS->overrideMetaAiFlag(JZ)Z
                        move-result v0
                        if-nez v0, :kzx_keep_mc
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("kzx_keep_mc", target.getInstruction(0)),
                )
            }
        }

        // 3. Structural suppression of floating AI FAB and AI drawer entries.
        val fabCandidates = mutableListOf<MutableMethod>()
        val drawerCandidates = mutableListOf<MutableMethod>()
        classDefForEach { cd ->
            for (m in cd.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if ("AiFabComponent" in strs && m.returnType.startsWith("L")) {
                    fabCandidates += mutableClassDefBy(cd.type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes }
                }
                if (strs.any { it in KZX_AI_DRAWER_PLUGINS } && m.returnType == "Z") {
                    drawerCandidates += mutableClassDefBy(cd.type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes }
                }
            }
        }

        for (fabMethod in fabCandidates) {
            if (fabMethod.localRegisterCount() < 1) continue
            fabMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldRemoveMetaAi()Z
                    move-result v0
                    if-eqz v0, :kzx_keep_fab
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("kzx_keep_fab", fabMethod.getInstruction(0)),
            )
        }

        for (drawerMethod in drawerCandidates) {
            if (drawerMethod.localRegisterCount() < 1) continue
            drawerMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldRemoveMetaAi()Z
                    move-result v0
                    if-eqz v0, :kzx_keep_drawer
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("kzx_keep_drawer", drawerMethod.getInstruction(0)),
            )
        }

        // 4. Keep unused Litho / reg helpers anchored cleanly if needed by future extensions.
        @Suppress("UNUSED_VARIABLE")
        val dummyCheck = { insn: Instruction, regs: Set<Int> -> insn.writesAnyReg(regs) }
        @Suppress("UNUSED_VARIABLE")
        val dummyType = TYPE_FBLITE_TEXT_VIEW
    }
}
