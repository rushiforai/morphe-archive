/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.patches.youtube.player.icons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayPauseDelegateTest {
    @Test
    fun styledStatesSkipNativeAnimationButMissingIconsKeepTheirOriginalDispatch() {
        val method = ImmutableMethod(
            "LControls;", "update", emptyList(), "V", AccessFlags.PUBLIC.value,
            null, null, MutableMethodImplementation(3)
        ).toMutable().apply {
            addInstructions(0, """
                iget-object v0, p0, LControls;->button:Landroid/widget/ImageView;
                if-eqz v0, :pause
                const v1, 0x7f1400cb
                if-eqz v1, :playStill
                iget-object v0, p0, LControls;->icons:LICons;
                invoke-interface {v0}, LICons;->a()V
                goto :end
                :playStill
                iget-object v0, p0, LControls;->icons:LICons;
                invoke-interface {v0}, LICons;->d()V
                goto :end
                :pause
                const v1, 0x7f1400c7
                if-eqz v1, :pauseStill
                iget-object v0, p0, LControls;->icons:LICons;
                invoke-interface {v0}, LICons;->b()V
                goto :end
                :pauseStill
                iget-object v0, p0, LControls;->icons:LICons;
                invoke-interface {v0}, LICons;->c()V
                goto :end
                const v1, 0x7f140100
                :end
                return-void
            """)
        }.let { ImmutableMethod.of(it).toMutable() }

        assertTrue(method.hookPlayPauseDelegate(0x7f1400cb, 0x7f1400c7, 0x7f140100))
        val code = method.implementation!!.instructions
        val branches = code.indices.filter { code[it].opcode == Opcode.IF_NEZ }
        val expected = mapOf("a" to "tryPauseToPlay", "d" to "tryPlay", "b" to "tryPlayToPause", "c" to "tryPause")
        assertEquals(expected.size, branches.size)

        for (index in branches) {
            val original = code[index + 2].getReference<MethodReference>()!!.name
            val styled = code[index - 2].getReference<MethodReference>()!!.name
            assertEquals(expected[original], styled)
            assertEquals("button", code[index - 3].getReference<FieldReference>()!!.name)
            assertEquals("icons", code[index + 1].getReference<FieldReference>()!!.name)

            val skip = (code[index] as OffsetInstruction).codeOffset
            assertEquals(code.subList(index, index + 3).sumOf { it.codeUnits }, skip)
            assertEquals(Opcode.GOTO, code[index + 3].opcode)
        }
    }
}
