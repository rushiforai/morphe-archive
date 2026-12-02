package app.ru_apps.tbank

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TelemetryWorkerSafetyTest {
    private fun construction(
        type: String = "Ltest/ResultSuccess;",
        owner: String = type,
        receiver: Int = 1,
        result: Int = 1,
        range: Boolean = false,
    ): List<Instruction> {
        val constructor = ImmutableMethodReference(owner, "<init>", emptyList(), "V")
        return listOf(
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(type)),
            if (range) ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, receiver, 1, constructor)
            else ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 1, receiver, 0, 0, 0, 0, constructor),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, result),
        )
    }

    @Test
    fun `uses stock result type instead of assuming historical obfuscated name`() {
        assertEquals(TelemetrySkipResult("Lzd/u;", "Ljava/lang/Object;"), findTelemetrySkipResult(
            construction(type = "Lzd/u;", owner = "Ljava/lang/Object;"),
        ))
    }

    @Test
    fun `preserves a range constructor call owner`() {
        assertEquals(TelemetrySkipResult("Ltest/ResultSuccess;", "Ltest/ResultSuccess;"),
            findTelemetrySkipResult(construction(range = true)))
    }

    @Test
    fun `missing ambiguous or inconsistent stock result aborts patching`() {
        assertFailsWith<PatchException> { findTelemetrySkipResult(emptyList()) }
        assertFailsWith<PatchException> { findTelemetrySkipResult(construction() + construction(type = "Ltest/ResultRetry;")) }
        assertFailsWith<PatchException> { findTelemetrySkipResult(construction(receiver = 0)) }
        assertFailsWith<PatchException> { findTelemetrySkipResult(construction(result = 0)) }
    }
}
