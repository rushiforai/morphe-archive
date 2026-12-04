package app.privacy.patches.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceCanonical
import app.privacy.patches.vpn.appInterfaceHash
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.*

class AppsFlyer7StoppedStateTest {
    /** Synthetic stateful getter: state writes and failure branches are intentional. */
    private fun fixture(registers: Int = 3) = MutableMethod(ImmutableMethod(
        "Lfixture/State;", "stopped", emptyList(), "Z", 1, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    )).also { it.addInstructions(0, """
        sget v0, Lfixture/State;->counter:I
        add-int/lit8 v0, v0, 0x1
        sput v0, Lfixture/State;->counter:I
        iget-boolean v1, v2, Lfixture/State;->stopped:Z
        if-ltz v0, :failure
        if-eqz v1, :result
        invoke-static {}, Lfixture/State;->mark()V
        :result
        return v1
        :failure
        const/4 v0, 0x0
        throw v0
    """.trimIndent()) }

    private fun spec(method: MutableMethod) = AppsFlyer7Fingerprint(
        "Lfixture/State;->stopped()Z", 10, method.appInterfaceHash(0, 9),
    )

    @Test
    fun `forced stopped return retains state writes original calls throw and incoming label`() {
        val method = fixture()
        val before = method.implementation!!.instructions.toList()
        val returnLabel = (before[5] as BuilderOffsetInstruction).target
        val failureLabel = (before[4] as BuilderOffsetInstruction).target
        val edit = method.prepareStoppedStateReturn(spec(method))
        assertEquals(7 to 1, edit)
        method.applyStoppedStateReturn(edit)
        val after = method.implementation!!.instructions.toList()
        assertEquals(11, after.size)
        (0..6).forEach { assertSame(before[it], after[it]) }
        assertSame(before[8], after[9])
        assertSame(before[9], after[10])
        assertSame(returnLabel, (after[5] as BuilderOffsetInstruction).target)
        assertSame(failureLabel, (after[4] as BuilderOffsetInstruction).target)
        assertEquals(7, returnLabel.location.index)
        assertEquals(Opcode.CONST_4, after[7].opcode)
        assertEquals(1L, (after[7] as WideLiteralInstruction).wideLiteral)
        assertEquals(Opcode.RETURN, after[8].opcode)
        assertEquals(3, method.implementation!!.registerCount)
    }

    @Test
    fun `changed state field literal or register count is rejected before modification`() {
        val expected = spec(fixture())
        val variants = listOf(
            fixture().also { it.replaceInstruction(3, "iget-boolean v1, v2, Lfixture/State;->other:Z") },
            fixture().also { it.replaceInstruction(1, "add-int/lit8 v0, v0, 0x2") },
            fixture(4),
        )
        variants.forEach { method ->
            val before = method.appInterfaceCanonical(0, 9)
            assertFailsWith<IllegalArgumentException> { method.prepareStoppedStateReturn(expected) }
            assertEquals(before, method.appInterfaceCanonical(0, 9))
        }
    }

    @Test
    fun `changed normal-return contract is rejected even with refreshed hash`() {
        val method = fixture().also { it.replaceInstruction(7, "throw v1") }
        assertFailsWith<IllegalArgumentException> { method.prepareStoppedStateReturn(spec(method)) }
    }
}
