package app.template.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSparseSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertEquals
import org.junit.Test

class RegisterLivenessTest {
    @Test
    fun `a register read on one arm of a branch is live before the branch and dead after its write`() {
        val method = smali(
            registers = 3,
            params = listOf("Z"),
            body = """
                if-eqz p0, :skip
                invoke-static {v0}, Lcom/example/Log;->note(Ljava/lang/Object;)V
                :skip
                const/4 v0, 0x0
                invoke-static {v0}, Lcom/example/Log;->note(Ljava/lang/Object;)V
                return-void
            """,
        )

        val liveness = RegisterLiveness.of(method)

        assertEquals(setOf(0, 2), liveness.liveInto(0))
        assertEquals(setOf(0), liveness.liveInto(1))
        assertEquals(emptySet<Int>(), liveness.liveInto(2))
        assertEquals(setOf(0), liveness.liveInto(3))
    }

    @Test
    fun `a backward goto carries a read back around the loop`() {
        val method = smali(
            registers = 3,
            params = listOf("I"),
            body = """
                const/4 v1, 0x0
                :top
                invoke-static {v0}, Lcom/example/Log;->note(Ljava/lang/Object;)V
                add-int/lit8 v1, v1, 0x1
                if-eqz p0, :top
                return-void
            """,
        )

        val liveness = RegisterLiveness.of(method)

        assertEquals(setOf(0, 2), liveness.liveInto(0))
        assertEquals(setOf(0, 1, 2), liveness.liveInto(1))
        assertEquals(setOf(0, 1, 2), liveness.liveInto(3))
    }

    @Test
    fun `wide values occupy the register above as well`() {
        val method = smali(
            registers = 4,
            params = emptyList(),
            body = """
                const-wide/16 v0, 0x0
                move-wide v2, v0
                return-wide v2
            """,
        )

        val liveness = RegisterLiveness.of(method)

        assertEquals(emptySet<Int>(), liveness.liveInto(0))
        assertEquals(setOf(0, 1), liveness.liveInto(1))
        assertEquals(setOf(2, 3), liveness.liveInto(2))
    }

    @Test
    fun `every case of a packed switch is followed`() {
        val payload = ImmutablePackedSwitchPayload(
            listOf(
                ImmutableSwitchElement(0, 7),
                ImmutableSwitchElement(1, 11),
            ),
        )

        val liveness = RegisterLiveness.of(switchMethod(Opcode.PACKED_SWITCH, payload))

        assertEquals(setOf(0, 1, 2, 3), liveness.liveInto(0))
        assertEquals(setOf(1), liveness.liveInto(1))
        assertEquals(setOf(2), liveness.liveInto(3))
        assertEquals(setOf(3), liveness.liveInto(5))
    }

    @Test
    fun `every case of a sparse switch is followed`() {
        val payload = ImmutableSparseSwitchPayload(
            listOf(
                ImmutableSwitchElement(0, 7),
                ImmutableSwitchElement(100, 11),
            ),
        )

        val liveness = RegisterLiveness.of(switchMethod(Opcode.SPARSE_SWITCH, payload))

        assertEquals(setOf(0, 1, 2, 3), liveness.liveInto(0))
        assertEquals(setOf(1), liveness.liveInto(1))
        assertEquals(setOf(2), liveness.liveInto(3))
        assertEquals(setOf(3), liveness.liveInto(5))
    }

    @Test
    fun `a register the exception handler reads is live everywhere inside the try`() {
        val risky = ImmutableMethodReference("Lcom/example/Io;", "risky", emptyList<String>(), "V")
        val note = ImmutableMethodReference("Lcom/example/Log;", "note", listOf("Ljava/lang/Object;"), "V")
        val instructions = listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, risky),
            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, note),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val tryBlock = ImmutableTryBlock(1, 5, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 6)))
        val method = methodWithTryBlock(instructions, tryBlock)

        val liveness = RegisterLiveness.of(method)

        assertEquals(setOf(2), liveness.liveInto(0))
        assertEquals(setOf(2), liveness.liveInto(1))
        assertEquals(setOf(2), liveness.liveInto(2))
        assertEquals(setOf(2), liveness.liveInto(3))
        assertEquals(setOf(2), liveness.liveInto(4))
    }

    @Test
    fun `a throwing write keeps the old value live for the handler that reads it`() {
        val box = ImmutableFieldReference("Lcom/example/Box;", "value", "I")
        val note = ImmutableMethodReference("Lcom/example/Log;", "note", listOf("I"), "V")
        val instructions = listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
            ImmutableInstruction22c(Opcode.IGET, 2, 1, box),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, note),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val tryBlock = ImmutableTryBlock(1, 3, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 4)))
        val method = methodWithTryBlock(instructions, tryBlock)

        val liveness = RegisterLiveness.of(method)

        assertEquals(setOf(1, 2), liveness.liveInto(1))
        assertEquals(setOf(2), liveness.liveInto(0))
    }

    @Test
    fun `a non throwing write keeps the old value live for an injected call that can throw`() {
        val note = ImmutableMethodReference("Lcom/example/Log;", "note", listOf("I"), "V")
        val instructions = listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 2, 1),
            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, note),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val tryBlock = ImmutableTryBlock(1, 2, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 3)))
        val method = methodWithTryBlock(instructions, tryBlock)

        assertEquals(setOf(2), RegisterLiveness.of(method).liveInto(1))
    }

    private fun methodWithTryBlock(
        instructions: List<Instruction>,
        tryBlock: ImmutableTryBlock,
    ) = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            "run",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(3, instructions, listOf(tryBlock), null),
        ),
    )

    private fun switchMethod(opcode: Opcode, payload: Instruction): MutableMethod {
        val note = ImmutableMethodReference(
            "Lcom/example/Log;",
            "note",
            listOf("Ljava/lang/Object;"),
            "V",
        )
        fun call(register: Int) = ImmutableInstruction35c(
            Opcode.INVOKE_STATIC,
            1,
            register,
            0,
            0,
            0,
            0,
            note,
        )
        val returnVoid = ImmutableInstruction10x(Opcode.RETURN_VOID)
        val instructions = listOf(
            ImmutableInstruction31t(opcode, 0, 15),
            call(1),
            returnVoid,
            call(2),
            returnVoid,
            call(3),
            returnVoid,
            payload,
        )
        return MutableMethod(
            ImmutableMethod(
                "Lcom/example/Host;",
                "run",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(4, instructions, null, null),
            ),
        )
    }

    private fun smali(registers: Int, params: List<String>, body: String) = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            "run",
            params.map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(registers, emptyList(), null, null),
        ),
    ).apply { addInstructionsWithLabels(0, body.trimIndent()) }
}
