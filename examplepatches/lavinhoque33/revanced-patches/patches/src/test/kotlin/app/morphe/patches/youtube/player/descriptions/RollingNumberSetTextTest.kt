/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.patches.youtube.player.descriptions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Test

class RollingNumberSetTextTest {
    private fun code(body: String): MutableMethod = ImmutableMethod(
        "LRollingNumberTextView;", "update", emptyList(), "V", AccessFlags.PUBLIC.value,
        null, null, MutableMethodImplementation(8)
    ).toMutable().apply { addInstructions(0, body) }

    private fun MutableMethod.indicesOf(opcode: Opcode, reference: String) =
        implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == opcode && (instruction as ReferenceInstruction).reference.toString() == reference
            }
            .map { it.index }

    private fun MutableMethod.imageSpanIndex() =
        indicesOf(Opcode.NEW_INSTANCE, "Landroid/text/style/ImageSpan;").single()

    private fun MutableMethod.setTextIndices() =
        indicesOf(Opcode.INVOKE_VIRTUAL, "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V")

    @Test
    fun skipsTheTextOnlyBranchAheadOfTheBitmapBranch() {
        // YouTube 21.39 and 21.45: a text-only branch with its own setText precedes the bitmap branch.
        val method = code("""
            if-eqz v0, :bitmap
            invoke-virtual {v7, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            return-void
            :bitmap
            new-instance v2, Landroid/text/style/ImageSpan;
            invoke-virtual {v7}, Landroid/widget/TextView;->getContext()Landroid/content/Context;
            move-result-object v3
            invoke-virtual {v7, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            return-void
        """)
        val (_, bitmapBranchSetText) = method.setTextIndices()

        assertEquals(bitmapBranchSetText, method.indexOfRollingNumberSpanSetText(method.imageSpanIndex()))
    }

    @Test
    fun keepsTheOnlySetTextOfTheOlderLayout() {
        // YouTube 20.05 and 21.13: the bitmap branch is the whole method.
        val method = code("""
            new-instance v1, Landroid/text/style/ImageSpan;
            invoke-virtual {v7}, Landroid/widget/TextView;->getContext()Landroid/content/Context;
            move-result-object v2
            invoke-virtual {v7, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            return-void
        """)

        assertEquals(method.setTextIndices().single(), method.indexOfRollingNumberSpanSetText(method.imageSpanIndex()))
    }
}
