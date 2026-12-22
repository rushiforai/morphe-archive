/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Patcher 2.8.0 deprecated addInstructionsWithLabels() for addInstructions() with external labels,
 * and the patches moved over. Each case puts the same hook into two copies of one host, once
 * through each call, and both copies have to come out instruction for instruction the same, every
 * jump on the same place. Each case also holds the new call to where the jump has to land, taken
 * from the host: the instruction the hook goes in front of, which is the host's own object, moved
 * down past the hook. 2.8.0 read a hook whose last line is a label as naming an external label and
 * refused it (2.8.1 took it again), so one case ends on a label.
 */
class ExternalLabelOverloadTest {
    @Test
    fun `a hook that ends on its own label lands on the host instruction it went in front of`() {
        val hook = "if-eqz p0, :end\ninvoke-static {}, Lcom/example/Probe;->hook()V\n:end"
        val (method, anchor) = insertBoth(hook) { emptyArray() }
        val instructions = method.implementation!!.instructions.toList()
        assertEquals(
            listOf(Opcode.CONST_4, Opcode.IF_EQZ, Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC, Opcode.RETURN_VOID),
            instructions.map { it.opcode },
        )
        assertSame("the skip lands on the host's own call", anchor, instructions[targetOf(method, 1)])
        assertEquals("Lcom/example/Probe;->host()V", (instructions[3] as ReferenceInstruction).reference.toString())
    }

    @Test
    fun `a label named on the instruction the hook goes in front of lands on that instruction`() {
        val hook = "if-eqz p0, :anchor\ninvoke-static {}, Lcom/example/Probe;->hook()V"
        val (method, anchor) = insertBoth(hook) { host -> arrayOf(ExternalLabel("anchor", host.getInstruction(ANCHOR))) }
        val instructions = method.implementation!!.instructions.toList()
        assertSame("the skip lands on the host's own call", anchor, instructions[targetOf(method, 1)])
        assertEquals(3, targetOf(method, 1))
    }

    @Test
    fun `a label named by index on the instruction the hook goes in front of lands on that instruction`() {
        val hook = "if-eqz p0, :anchor\ninvoke-static {}, Lcom/example/Probe;->hook()V"
        val (method, anchor) = insertBoth(hook) { arrayOf(ExternalLabel("anchor", ANCHOR)) }
        assertSame("the skip lands on the host's own call", anchor, method.getInstruction(targetOf(method, 1)))
    }

    @Test
    fun `a label named on a later instruction still lands on it`() {
        val hook = "if-nez p0, :out\ninvoke-static {}, Lcom/example/Probe;->hook()V"
        lateinit var exit: Instruction
        val (method, _) = insertBoth(hook) { host ->
            arrayOf(ExternalLabel("out", host.getInstruction(ANCHOR + 1))).also { exit = host.getInstruction(ANCHOR + 1) }
        }
        assertEquals(4, targetOf(method, 1))
        assertEquals(Opcode.RETURN_VOID, method.getInstruction(4).opcode)
        assertSame("the jump lands on the host's own return", exit, method.getInstruction(4))
    }

    /**
     * Puts [hook] at [ANCHOR] into two fresh hosts, through each call, and holds them to the same
     * result. Returns the copy made with the new call, built last, and the instruction that sat at
     * [ANCHOR] in it.
     */
    private fun insertBoth(hook: String, labels: (MutableMethod) -> Array<ExternalLabel>): Pair<MutableMethod, Instruction> {
        val deprecated = host()
        @Suppress("DEPRECATION")
        deprecated.addInstructionsWithLabels(ANCHOR, hook, *labels(deprecated))

        val current = host()
        val anchor = current.getInstruction(ANCHOR)
        current.addInstructions(ANCHOR, hook, *labels(current))

        assertEquals("both calls leave the same code", describe(deprecated), describe(current))
        return current to anchor
    }

    /** const/4, the host's own call at [ANCHOR], return-void. */
    private fun host() = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;", "run", listOf(ImmutableMethodParameter("Z", null, null)), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            ImmutableMethodImplementation(2, emptyList(), null, null),
        ),
    ).apply {
        addInstructions(0, "const/4 v0, 0x1\ninvoke-static {}, Lcom/example/Probe;->host()V\nreturn-void")
    }

    /** Each instruction's opcode, first register, reference and, for a jump, the index it lands on. */
    private fun describe(method: MutableMethod): List<String> =
        method.implementation!!.instructions.mapIndexed { index, instruction ->
            buildString {
                append(instruction.opcode)
                (instruction as? OneRegisterInstruction)?.let { append(" v").append(it.registerA) }
                (instruction as? ReferenceInstruction)?.let { append(' ').append(it.reference) }
                if (instruction is OffsetInstruction) append(" -> ").append(targetOf(method, index))
            }
        }

    /** The index the jump at [index] lands on, from the code addresses as ART reads them. */
    private fun targetOf(method: MutableMethod, index: Int): Int {
        val instructions = method.implementation!!.instructions.toList()
        var address = 0
        val addresses = instructions.map { instruction -> address.also { address += instruction.codeUnits } }
        return addresses.indexOf(addresses[index] + (instructions[index] as OffsetInstruction).codeOffset)
    }

    private companion object {
        const val ANCHOR = 1
    }
}
