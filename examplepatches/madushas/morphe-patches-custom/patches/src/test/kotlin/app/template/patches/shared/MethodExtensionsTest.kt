package app.template.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MethodExtensionsTest {
    @Test
    fun `clearBody rejects a method without an implementation`() {
        val method = abstractMethod()

        assertThrows(PatchException::class.java) { method.clearBody() }
    }

    @Test
    fun `ensureRegisters rejects a method without an implementation`() {
        val method = abstractMethod()

        assertThrows(PatchException::class.java) { method.ensureRegisters(4) }
    }

    @Test
    fun `ensureRegisters grows only when needed`() {
        val method = implementedMethod(registerCount = 2)

        method.ensureRegisters(5)
        assertEquals(5, method.implementation!!.registerCount)

        method.ensureRegisters(3)
        assertEquals(5, method.implementation!!.registerCount)
    }

    @Test
    fun `clearBody removes instructions and try blocks`() {
        val method = implementedMethod(registerCount = 2)
        method.addInstructionsWithLabels(
            0,
            """
                const/4 v0, 0x0
                return-void
            """.trimIndent(),
        )
        method.implementation!!.apply {
            addCatch(newLabelForIndex(0), newLabelForIndex(1), newLabelForIndex(1))
        }
        assertTrue(method.implementation!!.instructions.isNotEmpty())
        assertTrue(method.implementation!!.tryBlocks.isNotEmpty())

        method.clearBody()

        assertTrue(method.implementation!!.instructions.isEmpty())
        assertTrue(method.implementation!!.tryBlocks.isEmpty())
    }

    private fun implementedMethod(registerCount: Int) = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            "run",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(registerCount, emptyList(), null, null),
        ),
    )

    private fun abstractMethod() = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            "run",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value,
            null,
            null,
            null,
        ),
    )
}
