/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideMediaBoxPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloMessagesBoxAnchor Media Box filter

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val hideMediaBoxPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_MEDIA_BOX_IN_MESSAGES)
        val method = ZaloMessagesBoxAnchor.resolveBuilderMethod("HideMediaBox")
        val instructions = method.implementation!!.instructions.toList()
        val mediaIndex = instructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString().contains("->MediaBox:")
        }
        check(mediaIndex > 0)
        val startIndex = (0 until mediaIndex).last { instructions[it].opcode == Opcode.RETURN_VOID } + 1
        check(!app.zaxor.patches.shared.isParamRegisterClobbered(method, 6)) {
            "HideMediaBox: p6 clobbered before startIndex"
        }
        check(instructions[startIndex].opcode == Opcode.INVOKE_VIRTUAL)
        check((instructions[startIndex] as ReferenceInstruction).reference.toString().endsWith("()I"))
        check(instructions[startIndex + 1].opcode == Opcode.MOVE_RESULT)
        val originalCall = (instructions[startIndex] as ReferenceInstruction).reference
        method.replaceInstruction(
            startIndex,
            "invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;",
        )
        method.addInstructionsWithLabels(
            startIndex + 1,
            """
                move-result-object p5
                invoke-static {p5}, $MESSAGES_TAB->isMediaBoxHidden(Landroid/content/Context;)Z
                move-result p5
                if-nez p5, :zaxor_hide_media_box
                invoke-virtual {p6}, $originalCall
            """.trimIndent(),
            ExternalLabel("zaxor_hide_media_box", instructions[startIndex - 1]),
        )

        registerHooks(PatchId.HIDE_MEDIA_BOX_IN_MESSAGES, method)
        attachZaxorSettings("attachMediaBox")
    }
}
