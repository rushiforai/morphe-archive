/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val COLORS = "Lme/toidicakhia/extension/locket/chat/LocketChatBubbleColors;"

private object MessageBubbleFingerprint : Fingerprint(
    definingClass = "Lf1a;",
    name = "c",
    parameters = listOf(
        "Ln0a;", "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;", "La5a;", "F", "Lni1;",
        "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function1;",
        "Z", "Lso6;", "I", "I",
    ),
    returnType = "V",
)

@Suppress("unused")
val locketChatBubbleColorsPatch = patch(
    name = "Chat Bubble Custom Colors",
    description = "Set separate colors for sent and received text bubbles in Locket Extra. " +
        "Each color can be returned to the stock style.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        MessageBubbleFingerprint.matchSingle().method.hookChatBubbleColors()
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $COLORS->markApplied()V",
        )
    }
}

internal fun MutableMethod.hookChatBubbleColors() {
    val body = instructions.toList()
    fun reference(index: Int) = (body.getOrNull(index) as? ReferenceInstruction)?.reference?.toString()

    // Locket 2.6.2 MessagePresentation.own is v1.c, and v34 holds the emoji-only check.
    val own = body.indices.singleOrNull { index ->
        val instruction = body[index] as? TwoRegisterInstruction
        instruction?.opcode == Opcode.IGET_BOOLEAN && instruction.registerA == 11 && instruction.registerB == 1 &&
            reference(index) == "Ln0a;->c:Z" && reference(index + 1) == "Lgj9;->j(Ljava/lang/String;)Z" &&
            (body.getOrNull(index + 2) as? OneRegisterInstruction)?.let {
                it.opcode == Opcode.MOVE_RESULT && it.registerA == 34
            } == true
    }
    val background = body.indices.singleOrNull { index ->
        val literal = body[index]
        val branch = body.getOrNull(index + 1) as? OneRegisterInstruction
        literal.opcode == Opcode.CONST_WIDE && (literal as? WideLiteralInstruction)?.wideLiteral == 0xffffffffL &&
            (literal as? OneRegisterInstruction)?.registerA == 9 &&
            branch?.opcode == Opcode.IF_EQZ && branch.registerA == 37
    }
    val solidFill = body.indices.singleOrNull { index ->
        val call = body.getOrNull(index + 1) as? FiveRegisterInstruction
        reference(index) == "Lkod;->m:Ltv7;" &&
            reference(index + 1) == "Llz3;->o(La5a;JLcfe;)La5a;" &&
            call?.opcode == Opcode.INVOKE_STATIC && call.registerCount == 4 &&
            call.registerC == 3 && call.registerD == 11 && call.registerE == 12 && call.registerF == 7
    }
    val foreground = solidFill?.let { fill ->
        (fill + 2 until body.size).singleOrNull { index ->
            reference(index) == "Lej9;->a:Li66;" && reference(index + 1) == "Lo76;->i:Lo76;" &&
                (body[index - 1] as? OneRegisterInstruction)?.let {
                    it.opcode == Opcode.MOVE_RESULT_WIDE && it.registerA == 5
                } == true
        }
    }
    if (implementation?.registerCount != 75 || own == null || background == null ||
        solidFill == null || foreground == null || own >= background || background >= solidFill
    ) {
        throw PatchException("Chat bubble colors: unexpected message renderer.")
    }

    // v38 is dead from the background branch onward. Keep one color for both fill and text.
    // Insert after the first instruction at the text-color join so both stock branches run the hook.
    addInstructions(
        foreground + 1,
        """
            if-eqz v38, :stock_text
            invoke-static/range {v38 .. v38}, $COLORS->foreground(I)J
            move-result-wide v5
            :stock_text
            nop
        """.trimIndent(),
    )
    addInstructions(
        background + 1,
        """
            iget-boolean v11, v1, Ln0a;->c:Z
            move/from16 v12, v34
            invoke-static {v11, v12}, $COLORS->background(ZZ)I
            move-result v38
            if-eqz v38, :stock_fill
            invoke-static/range {v38 .. v38}, Lzs2;->b(I)J
            move-result-wide v11
            goto/16 :solid_fill
            :stock_fill
            nop
        """.trimIndent(),
        ExternalLabel("solid_fill", body[solidFill]),
    )
}
