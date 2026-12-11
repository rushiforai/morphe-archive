/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal val conversationGlassMenuPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, liquidGlassNavigationBarPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CONVERSATION_GLASS_MENU)
        val method = ZaloConversationMenuAnchor.resolveMenuCreateMethod()
        val code = checkNotNull(method.implementation).instructions.toList()
        val returnIdx = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
        val popupReg = (code[returnIdx] as OneRegisterInstruction).registerA
        method.replaceInstruction(
            returnIdx,
            "invoke-static/range {v$popupReg .. v$popupReg}, $CONVERSATION_GLASS->attach(Landroid/view/View;)V",
        )
        method.addInstructions(returnIdx + 1, "return-object v$popupReg")
        registerHooks(PatchId.CONVERSATION_GLASS_MENU, method)
    }
}
