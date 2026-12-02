package app.ru_apps.avito

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BytecodeSafetyTest {
    private fun method(
        name: String = "bind",
        parameters: List<String> = listOf("Ljava/lang/Object;", "I", "Ljava/util/List;"),
        registers: Int = 5,
        static: Boolean = false,
    ) = ImmutableMethod(
        "Ltest/Fixture;",
        name,
        parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        "V",
        AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    )

    @Test
    fun `instance hooks reject constructors and static helpers`() {
        assertTrue(method().isRegularInstanceMethod())
        assertFalse(method(name = "<init>").isRegularInstanceMethod())
        assertFalse(method(name = "<clinit>", static = true).isRegularInstanceMethod())
        assertFalse(method(static = true).isRegularInstanceMethod())
    }

    @Test
    fun `zero locals cannot be used as v0 scratch`() {
        assertFailsWith<PatchException> { method(registers = 4).requireLocalRegisters(1, "test") }
        method(registers = 5).requireLocalRegisters(1, "test")
    }

    @Test
    fun `wide parameters consume two register words`() {
        val noLocals = method(parameters = listOf("J", "D", "I"), registers = 6)
        assertEquals(6, noLocals.parameterRegisterCount())
        assertFailsWith<PatchException> { noLocals.requireLocalRegisters(1, "test") }
        method(parameters = listOf("J", "D", "I"), registers = 7).requireLocalRegisters(1, "test")
        assertEquals(5, method(parameters = listOf("J", "D", "I"), static = true).parameterRegisterCount())
    }

    @Test
    fun `short invokes reject parameter registers above v15`() {
        method(registers = 17).requireShortParameterRegisters(2, "test") // 13 locals + p2 = v15.
        assertFailsWith<PatchException> { method(registers = 18).requireShortParameterRegisters(2, "test") }
        assertFailsWith<PatchException> { method().requireShortParameterRegisters(4, "test") }
    }
}
