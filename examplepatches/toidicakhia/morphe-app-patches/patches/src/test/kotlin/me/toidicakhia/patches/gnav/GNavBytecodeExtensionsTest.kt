package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.HiddenApiRestriction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.debug.DebugItem
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GNavBytecodeExtensionsTest {
    private fun mutableMethodWith(
        instructions: List<Instruction>,
        registerCount: Int = 24,
    ): MutableMethod {
        val implementation: MethodImplementation = ImmutableMethodImplementation(
            registerCount,
            instructions,
            emptyList<TryBlock<ExceptionHandler>>(),
            emptyList<DebugItem>(),
        )
        val method = ImmutableMethod(
            "LTestClass;",
            "testMethod",
            emptyList<MethodParameter>(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet<Annotation>(),
            emptySet<HiddenApiRestriction>(),
            implementation,
        )
        return MutableMethod(method)
    }

    @Test
    fun `inserts CONST_4 when register is below 16 and value fits 4-bit signed range`() {
        for (value in listOf(0, 1, -8, 7)) {
            val reg = 3
            val method = mutableMethodWith(
                listOf(
                    ImmutableInstruction11x(Opcode.MOVE_RESULT, reg),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
            )

            method.setRegisterConstAfter(0, value)

            val instructions = method.implementation!!.instructions
            assertEquals(3, instructions.size)
            assertEquals(Opcode.MOVE_RESULT, instructions[0].opcode)

            val inserted = instructions[1]
            assertEquals(Opcode.CONST_4, inserted.opcode)
            assertEquals(reg, (inserted as OneRegisterInstruction).registerA)
            assertEquals(value, (inserted as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN_VOID, instructions[2].opcode)
        }
    }

    @Test
    fun `inserts CONST_16 when register is 16 or higher even for 4-bit literal`() {
        val method = mutableMethodWith(
            listOf(
                ImmutableInstruction11x(Opcode.MOVE_RESULT, 20),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
            registerCount = 24,
        )

        method.setRegisterConstAfter(0, 0)

        val instructions = method.implementation!!.instructions
        assertEquals(3, instructions.size)

        val inserted = instructions[1]
        assertEquals(Opcode.CONST_16, inserted.opcode)
        assertEquals(20, (inserted as OneRegisterInstruction).registerA)
        assertEquals(0, (inserted as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `inserts CONST_16 when register is below 16 and value is outside 4-bit signed range`() {
        for (value in listOf(12, -100, Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())) {
            val reg = 5
            val method = mutableMethodWith(
                listOf(
                    ImmutableInstruction11x(Opcode.MOVE_RESULT, reg),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
            )

            method.setRegisterConstAfter(0, value)

            val instructions = method.implementation!!.instructions
            assertEquals(3, instructions.size)

            val inserted = instructions[1]
            assertEquals(Opcode.CONST_16, inserted.opcode)
            assertEquals(reg, (inserted as OneRegisterInstruction).registerA)
            assertEquals(value, (inserted as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `throws PatchException when instruction at moveResultIndex is not MOVE_RESULT`() {
        val returnVoidMethod = mutableMethodWith(
            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
        )
        assertFailsWith<PatchException> {
            returnVoidMethod.setRegisterConstAfter(0, 0)
        }

        val moveResultObjectMethod = mutableMethodWith(
            listOf(
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            moveResultObjectMethod.setRegisterConstAfter(0, 0)
        }
    }

    @Test
    fun `throws PatchException when value is outside 16-bit signed range`() {
        for (invalidValue in listOf(Short.MAX_VALUE + 1, Short.MIN_VALUE - 1)) {
            val method = mutableMethodWith(
                listOf(
                    ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
            )

            assertFailsWith<PatchException> {
                method.setRegisterConstAfter(0, invalidValue)
            }
            assertEquals(2, method.implementation!!.instructions.size)
        }
    }
}
