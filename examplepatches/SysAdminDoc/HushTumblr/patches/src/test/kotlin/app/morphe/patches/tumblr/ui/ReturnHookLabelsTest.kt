/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.tumblr.privacy.ADVERTISING_ID
import app.morphe.patches.tumblr.privacy.filterAnswers
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hooks that filter a method's answer go in front of its return. A branch that jumps straight to
 * that return has to run the hook too, not land past it with the unfiltered answer.
 */
class ReturnHookLabelsTest {
    @Test
    fun `a branch to the advertising getter's return hands its answer through the hook`() {
        val hook = "$ADVERTISING_ID->limitTracking(Z)Z"
        val getter = method(
            "Lfixture/Info;", "isLimitAdTrackingEnabled", emptyList(), "Z", static = false,
            """
                iget-boolean v0, p0, Lfixture/Info;->limited:Z
                if-nez v0, :done
                const/4 v0, 0x0
                :done
                return v0
            """,
        )

        getter.filterAnswers("Lfixture/Info;->isLimitAdTrackingEnabled()Z", hook)

        val code = getter.code()
        assertEquals(listOf(Opcode.IGET_BOOLEAN, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN),
            code.map { it.opcode })
        assertEquals(hook, code[3].called())
        assertEquals("the branch past the const lands on the hook", listOf(3), getter.jumpTargets())
    }

    @Test
    fun `a branch to the font picker's answer hands the font through the hook`() {
        val picker = method(
            "Lfixture/Fonts;", "pick", listOf("Landroid/content/Context;", "Lcom/tumblr/font/Font;"), "Landroid/graphics/Typeface;", static = true,
            """
                sget-object v0, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;
                if-nez p1, :answer
                sget-object v0, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;
                :answer
                return-object v0
            """,
        )

        hookFontAnswers(picker, listOf(3 to 0))

        val code = picker.code()
        assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.IF_NEZ, Opcode.SGET_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT,
            Opcode.RETURN_OBJECT), code.map { it.opcode })
        assertEquals(FONT_PROVIDED_HOOK, code[3].called())
        assertEquals("the branch past the second font lands on the hook", listOf(3), picker.jumpTargets())
    }

    private fun method(owner: String, name: String, parameters: List<String>, result: String, static: Boolean, body: String) = MutableMethod(
        ImmutableMethod(
            owner, name, parameters.map { ImmutableMethodParameter(it, null, null) }, result,
            AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0), null, null,
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ),
    ).apply { addInstructions(0, body.trimIndent()) }

    private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

    private fun Instruction.called(): String? = (this as? ReferenceInstruction)?.reference?.toString()

    private fun MutableMethod.jumpTargets(): List<Int> =
        implementation!!.instructions.filterIsInstance<BuilderOffsetInstruction>().map { it.target.location.index }
}
