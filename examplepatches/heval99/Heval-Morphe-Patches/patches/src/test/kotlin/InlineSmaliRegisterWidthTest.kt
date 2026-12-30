import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * What morphe-patcher does with an instruction whose registers or literal do not fit it. No APK needed.
 *
 * Until 2.8 such an instruction was left out and the rest inserted. Since 2.9.0 it is changed to a form that fits or
 * the insert throws (checked 2026-12-22 on 2.9.0 and 2.9.1). A bundle that declares Patcher-Version 2.9.0 never runs
 * on an older patcher. These tests fail if a patcher update goes back to dropping instructions, and show why the
 * count check in shared/CheckedInstructions.kt stays.
 */
class InlineSmaliRegisterWidthTest {

    /** Non-static `target(II)V` with [registers] registers: p0 = v(n-3), p1 = v(n-2), p2 = v(n-1). */
    private fun target(registers: Int = 21): MutableMethod = MutableMethod(
        ImmutableMethod(
            "Lprobe/Target;",
            "target",
            listOf(ImmutableMethodParameter("I", null, null), ImmutableMethodParameter("I", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(registers, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null),
        )
    )

    private fun MutableMethod.opcodes() = implementation!!.instructions.map { it.opcode }

    @Test
    fun `no instruction is dropped silently, whatever its registers`() {
        val forms = listOf(
            "const/4 vA, 0x0", "const/4 vA, 0x8", "const/16 vA, 0x7", "const/high16 vA, 0x10000", "move vA, vB",
            "move-object vA, vB", "move/from16 vA, vB", "move-wide vA, vB", "iget vA, vB, La;->f:I",
            "iget-object vA, vB, La;->f:Lb;", "iput vA, vB, La;->f:I", "iput-wide vA, vB, La;->f:J", "sget vA, La;->f:I",
            "sput-object vA, La;->f:Lb;", "instance-of vA, vB, La;", "check-cast vA, La;", "array-length vA, vB",
            "new-array vA, vB, [I", "neg-int vA, vB", "int-to-long vA, vB", "add-int/2addr vA, vB", "add-int vA, vB, v2",
            "aget vA, vB, v2", "add-int/lit8 vA, vB, 0x1", "add-int/lit8 vA, vB, 0x80", "add-int/lit16 vA, vB, 0x100",
            "add-int/lit16 vA, vB, 0x8000", "rem-double/2addr vA, vB", "if-eqz vA, :l\n:l", "if-eq vA, vB, :l\n:l",
            "if-lt vA, vB, :l\n:l", "invoke-static {vA}, La;->m(I)V", "invoke-static {vA, vB}, La;->m(II)V",
            "invoke-virtual {vA, vB}, La;->m(I)V", "invoke-static/range {vA .. vA}, La;->m(I)V", "filled-new-array {vA, vB}, [I",
            "monitor-enter vA", "throw vA", "const-string vA, \"x\"", "new-instance vA, La;", "cmp-long vA, vB, v2", "return vA",
            "not-an-opcode vA", "const/4 vA", "goto/16 :missing",
        )
        val formSuffix = Regex("/(range|4|16|from16|high16|2addr|lit8|lit16)$")
        val dropped = mutableListOf<String>()
        var refused = 0
        for (registers in listOf(5, 21, 300)) for (a in listOf(0, 15, 16, 20, 299)) for (b in listOf(0, 17, 258)) for (form in forms) {
            val smali = form.replace("vA", "v$a").replace("vB", "v$b")
            val m = target(registers)
            val thrown = runCatching { m.addInstructions(0, "const/4 v0, 0x1\n$smali\nconst/4 v1, 0x0") }.exceptionOrNull()
            val names = m.opcodes().map { it.name }.dropLast(1)
            if (thrown != null) {
                refused++
                assertTrue(names.isEmpty(), "[$smali] in $registers registers was refused after a partial insert: $names")
            } else if (names.none { it.startsWith(smali.substringBefore(' ').replace(formSuffix, "")) } || names.count { it.startsWith("const") } < 2) {
                dropped += "[$smali] in $registers registers -> $names"
            }
        }
        assertEquals(emptyList<String>(), dropped)
        assertTrue(refused > 0, "nothing was refused, the cases no longer test anything")
    }

    @Test
    fun `fitting can insert more instructions than were written`() {
        // iget has only 4-bit registers: p0 (v18) must be copied below v16 first.
        val m = target()
        m.addInstructions(0, "iget v0, p0, Lprobe/Target;->f:I")
        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET, Opcode.RETURN_VOID), m.opcodes())
    }

    @Test
    fun `addInstruction uses only the first instruction of its snippet`() {
        val m = target()
        m.addInstruction(0, "const/4 v0, 0x0\nconst/4 v1, 0x0")
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN_VOID), m.opcodes())
    }

    @Test
    fun `payload alignment nops shift raw instruction counts`() {
        val m = target(registers = 4)
        m.addInstructions(
            0,
            """
                const/4 v0, 0x0
                packed-switch v0, :table
                :end
                return-void
                :table
                .packed-switch 0x0
                    :end
                .end packed-switch
            """.trimIndent(),
        )
        val before = m.opcodes()
        m.addInstructions(0, "const/4 v1, 0x0")
        val after = m.opcodes()
        // The payload's alignment nop disappears when the insert shifts it to an even offset:
        // a raw before/after count says "0 added" although the instruction is there.
        assertEquals(0, after.size - before.size)
        assertEquals(1, after.count { it != Opcode.NOP } - before.count { it != Opcode.NOP })
    }
}
