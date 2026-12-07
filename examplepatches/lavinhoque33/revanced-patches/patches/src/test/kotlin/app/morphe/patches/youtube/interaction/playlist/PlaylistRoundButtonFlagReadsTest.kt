/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04
 */

package app.morphe.patches.youtube.interaction.playlist

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.general.navigation.overrideNavigationFeatureFlag
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The shapes of the reads of the flag in YouTube 21.39 and 21.45: a getter taking the flag as its second
 * argument, and a literal that the app keeps in a register pair for several reads of a method.
 */
class PlaylistRoundButtonFlagReadsTest {
    private val hook = "LExtension;->usePlaylistRoundButton(Z)Z"

    private fun method(smali: String): MutableMethod = ImmutableMethod(
        "LTest;", "test", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(8)
    ).toMutable().apply { addInstructions(0, smali) }

    /** The registers of the results that the hook replaces, in the order of the method. */
    private fun MutableMethod.hookedResults(): List<Int> {
        val instructions = implementation!!.instructions.toList()
        return instructions.indices.filter { index ->
            instructions[index].opcode == Opcode.MOVE_RESULT &&
                instructions.getOrNull(index + 1)?.getReference<MethodReference>()?.toString() == hook
        }.map { (instructions[it] as OneRegisterInstruction).registerA }
    }

    @Test
    fun literalKeptInRegistersIsOverriddenAtEveryReadAndNotAtOtherResults() {
        val method = method("""
            const-wide/32 v2, 45798642
            invoke-static {}, LTest;->count()I
            move-result v0
            if-eqz v0, :second
            const/16 v1, 0x17
            invoke-virtual {v5, v1, v2, v3, v4}, LTest;->read(IJZ)Z
            move-result v6
            return-void
            :second
            invoke-virtual {v5, v1, v2, v3, v4}, LTest;->read(IJZ)Z
            move-result v6
            invoke-virtual {v5, v1, v2, v3, v4}, LTest;->read(IJZ)Z
            move-result v7
            return-void
        """)

        assertEquals(3, method.overrideNavigationFeatureFlag(45798642L, hook))
        assertEquals(listOf(6, 6, 7), method.hookedResults())
    }

    @Test
    fun readOfAnotherFlagThroughTheSameGetterKeepsTheAppValue() {
        val method = method("""
            const-wide/32 v2, 45798642
            invoke-virtual {v5, v1, v2, v3, v4}, LTest;->read(IJZ)Z
            move-result v6
            const-wide/32 v2, 45798643
            invoke-virtual {v5, v1, v2, v3, v4}, LTest;->read(IJZ)Z
            move-result v7
            return-void
        """)

        assertEquals(1, method.overrideNavigationFeatureFlag(45798642L, hook))
        assertEquals(listOf(6), method.hookedResults())
    }

    @Test
    fun literalThatIsNotReadAsABooleanFlagKeepsTheAppValue() {
        val method = method("""
            const-wide/32 v2, 45798642
            invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v0
            return-void
        """)

        assertEquals(0, method.overrideNavigationFeatureFlag(45798642L, hook))
        assertEquals(emptyList<Int>(), method.hookedResults())
    }
}
