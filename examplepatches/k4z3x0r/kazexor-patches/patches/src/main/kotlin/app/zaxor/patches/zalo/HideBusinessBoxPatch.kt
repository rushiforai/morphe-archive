/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideBusinessBoxPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloMessagesBoxAnchor Business Box filter

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val hideBusinessBoxPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_BUSINESS_BOX_IN_MESSAGES)
        val method = ZaloMessagesBoxAnchor.resolveBuilderMethod("HideBusinessBox")
        val instructions = method.implementation!!.instructions.toList()
        val bizBoxIndex = instructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString().contains("->BizBox:")
        }
        val constructors = instructions.indices.filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            index > bizBoxIndex && instructions[index].opcode == Opcode.INVOKE_DIRECT &&
                reference?.name == "<init>" && reference.parameterTypes == listOf(
                    ZALO_CONVERSATION_MODEL,
                    "Ljava/lang/String;",
                )
        }
        check(bizBoxIndex > 0 && constructors.size == 1)
        val constructorIndex = constructors.single()
        val rowType = ((instructions[constructorIndex] as ReferenceInstruction).reference as MethodReference)
            .definingClass
        val rowIndex = (bizBoxIndex until constructorIndex).single { index ->
            instructions[index].opcode == Opcode.NEW_INSTANCE &&
                (instructions[index] as ReferenceInstruction).reference.toString() == rowType
        }
        val guardIndex = rowIndex - 3
        check(guardIndex > bizBoxIndex)
        check(instructions[guardIndex].opcode == Opcode.INVOKE_VIRTUAL)
        check(instructions[guardIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        check(instructions[guardIndex + 2].opcode == Opcode.IF_NEZ)
        val cacheCall = (instructions[guardIndex] as ReferenceInstruction).reference as MethodReference
        check(cacheCall.definingClass == method.parameters.last().type && cacheCall.parameterTypes.isEmpty())
        check((instructions[guardIndex] as FiveRegisterInstruction).registerC == 15)
        check(
            instructions[constructorIndex + 2].opcode == Opcode.INVOKE_VIRTUAL &&
                (instructions[constructorIndex + 2] as ReferenceInstruction).reference.toString() ==
                "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z",
        )
        val returnIndex = (constructorIndex + 3 until instructions.size).first {
            instructions[it].opcode == Opcode.RETURN_VOID
        }
        check(!app.zaxor.patches.shared.isParamRegisterClobbered(method, 6)) {
            "HideBusinessBox: p6 clobbered before guardIndex"
        }
        method.replaceInstruction(
            guardIndex,
            "invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;",
        )
        method.addInstructionsWithLabels(
            guardIndex + 1,
            """
                move-result-object v0
                invoke-static {v0}, $MESSAGES_TAB->isBusinessBoxHidden(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :zaxor_hide_business_box
                invoke-virtual {p6}, $cacheCall
            """.trimIndent(),
            ExternalLabel("zaxor_hide_business_box", instructions[returnIndex]),
        )

        registerHooks(PatchId.HIDE_BUSINESS_BOX_IN_MESSAGES, method)
        attachZaxorSettings("attachBusinessBox")
    }
}
