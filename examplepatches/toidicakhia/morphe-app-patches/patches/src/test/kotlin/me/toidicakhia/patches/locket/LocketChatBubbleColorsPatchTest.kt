/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import me.toidicakhia.patches.locket.chat.hookChatBubbleColors

class LocketChatBubbleColorsPatchTest {
    @Test
    fun `custom fill bypasses the stock choice and both text paths share the contrast hook`() {
        val method = renderer()
        val stock = method.instructions.toList()
        val fill = stock.single { (it as? ReferenceInstruction)?.reference.toString() == "Lkod;->m:Ltv7;" }
        val textJoin = stock.single { (it as? ReferenceInstruction)?.reference.toString() == "Lej9;->a:Li66;" }
        val stockFillBranch = stock.single { it.opcode == Opcode.IF_EQZ }
        val stockTextBranch = stock.single { it.opcode == Opcode.GOTO } as BuilderOffsetInstruction
        method.hookChatBubbleColors()
        val patched = method.instructions.toList()
        val background = patched.single { referenceEndsWith(it as? ReferenceInstruction, "->background(ZZ)I") }
        val foreground = patched.single { referenceEndsWith(it as? ReferenceInstruction, "->foreground(I)J") }
        val backgroundIndex = patched.indexOf(background)
        val foregroundIndex = patched.indexOf(foreground)

        background as FiveRegisterInstruction
        assertEquals(listOf(11, 12), listOf(background.registerC, background.registerD))
        assertEquals(38, (patched[backgroundIndex + 1] as OneRegisterInstruction).registerA)
        val stockFallback = patched[backgroundIndex + 2] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, stockFallback.opcode)
        assertSame(stockFillBranch, patched[stockFallback.target.location.index + 1])
        val customFill = patched[backgroundIndex + 5] as BuilderOffsetInstruction
        assertSame(fill, customFill.target.location.instruction)

        assertSame(textJoin, stockTextBranch.target.location.instruction)
        assertEquals(patched.indexOf(textJoin) + 2, foregroundIndex)
        assertEquals(5, (patched[foregroundIndex + 1] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `rejects an incompatible renderer without modifying it`() {
        val method = renderer(registerCount = 76)
        val stock = method.instructions.toList()
        assertFailsWith<PatchException> { method.hookChatBubbleColors() }
        assertEquals(stock, method.instructions)
    }

    private fun referenceEndsWith(instruction: ReferenceInstruction?, suffix: String) =
        instruction?.reference?.toString()?.endsWith(suffix) == true

    private fun renderer(registerCount: Int = 75): MutableMethod {
        val instructions = InlineSmaliCompiler.compile(
            """
                iget-boolean v11, v1, Ln0a;->c:Z
                invoke-static {v8}, Lgj9;->j(Ljava/lang/String;)Z
                move-result v34
                const-wide v9, 0xffffffffL
                if-eqz v37, :stock_solid
                goto/16 :stock_text
                :stock_solid
                invoke-static {v9, v10}, Lzs2;->d(J)J
                move-result-wide v11
                sget-object v7, Lkod;->m:Ltv7;
                invoke-static {v3, v11, v12, v7}, Llz3;->o(La5a;JLcfe;)La5a;
                move-result-object v7
                :stock_text
                if-nez v36, :white
                const-wide v5, 0xff000000L
                invoke-static {v5, v6}, Lzs2;->d(J)J
                move-result-wide v5
                goto :text_join
                :white
                invoke-static {v9, v10}, Lzs2;->d(J)J
                move-result-wide v5
                :text_join
                sget-object v10, Lej9;->a:Li66;
                sget-object v9, Lo76;->i:Lo76;
                return-void
            """.trimIndent(),
            "", registerCount, true,
        )
        return MutableMethod(ImmutableMethod(
            "Lf1a;", "c", emptyList(), "V", AccessFlags.STATIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(registerCount, instructions, emptyList(), emptyList()),
        ))
    }
}
