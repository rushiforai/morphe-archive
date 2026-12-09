package app.zaxor.patches.shared

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReturnVoidSafetyTest {

    private fun buildMethod(
        isStatic: Boolean,
        params: List<String>,
        registerCount: Int,
        body: MutableMethodImplementation.() -> Unit,
    ): ImmutableMethod {
        val impl = MutableMethodImplementation(registerCount)
        impl.body()
        val flags = if (isStatic) {
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        } else {
            AccessFlags.PUBLIC.value
        }
        return ImmutableMethod(
            "Lcom/example/Target;",
            "sample",
            params.map { ImmutableMethodParameter(it, null, null) },
            "V",
            flags,
            null,
            null,
            impl,
        )
    }

    @Test
    fun detectsNarrowClobberOnP1JustLikeZaloIssue22() {
        val m = buildMethod(
            isStatic = false,
            params = listOf("Landroid/widget/LinearLayout;"),
            registerCount = 16,
        ) {
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, 15, 0))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        assertEquals(setOf(15), parameterRegistersFor(m, 1))
        assertFalse(isParamRegisterClobbered(m, 0))
        assertTrue(isParamRegisterClobbered(m, 1))
        assertTrue(isParamRegisterClobbered(m, 0, 1))
    }

    @Test
    fun detectsWideUpperHalfOverlapClobberOnP0() {
        val m = buildMethod(
            isStatic = false,
            params = listOf("Landroid/view/View;"),
            registerCount = 5,
        ) {
            addInstruction(BuilderInstruction51l(Opcode.CONST_WIDE, 2, 42L))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        assertTrue(isParamRegisterClobbered(m, 0))
        assertFalse(isParamRegisterClobbered(m, 1))
    }

    @Test
    fun passesCleanMethodThatOnlyWritesLocalRegisters() {
        val m = buildMethod(
            isStatic = false,
            params = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            registerCount = 6,
        ) {
            addInstruction(BuilderInstruction21s(Opcode.CONST_16, 0, 7))
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, 2, 1))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        assertEquals(setOf(3, 4), parameterRegistersFor(m, 0, 1))
        assertFalse(isParamRegisterClobbered(m, 0, 1, 2))
    }

    @Test
    fun failsClosedWhenAnyParamIndexIsOutOfRange() {
        val instanceMethod = buildMethod(
            isStatic = false,
            params = listOf("Landroid/view/View;"),
            registerCount = 5,
        ) {
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 1))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        assertFalse(isParamRegisterClobbered(instanceMethod, 0, 1))
        assertEquals(emptySet<Int>(), parameterRegistersFor(instanceMethod, 2))
        assertTrue(isParamRegisterClobbered(instanceMethod, 2))
        assertEquals(emptySet<Int>(), parameterRegistersFor(instanceMethod, 0, 2))
        assertTrue(isParamRegisterClobbered(instanceMethod, 0, 2))
        assertEquals(emptySet<Int>(), parameterRegistersFor(instanceMethod, -1))
        assertTrue(isParamRegisterClobbered(instanceMethod, -1))

        val staticMethod = buildMethod(
            isStatic = true,
            params = listOf("Landroid/view/View;"),
            registerCount = 4,
        ) {
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        assertFalse(isParamRegisterClobbered(staticMethod, 0))
        assertEquals(emptySet<Int>(), parameterRegistersFor(staticMethod, 1))
        assertTrue(isParamRegisterClobbered(staticMethod, 1))
    }
}
