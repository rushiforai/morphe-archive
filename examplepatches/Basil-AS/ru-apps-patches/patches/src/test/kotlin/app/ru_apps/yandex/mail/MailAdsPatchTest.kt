package app.ru_apps.yandex.mail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceCanonical
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.*

class MailAdsPatchTest {
    private val guard = MailAdResultGuard(
        "Lfixture/AdAvailability;->result(Ljava/lang/Object;)Ljava/lang/Object;", 7,
        // Independently computed from the canonical text, not from this fixture.
        "1df772fe2acb7a00c9aab1c7121150cdfbca6757c2f6fbc762a92e6226199c4a",
        listOf(5),
    )

    private fun fixture() = MutableMethod(ImmutableMethod(
        "Lfixture/AdAvailability;", "result", listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
            "Ljava/lang/Object;", emptySet(), null)), "Ljava/lang/Object;", 9,
        emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
    )).also {
        it.addInstructions(0, """
            sget-object v0, Lfixture/Coroutine;->SUSPENDED:Ljava/lang/Object;
            if-eq v1, v0, :suspended
            invoke-static {v1}, Lfixture/Errors;->throwOnFailure(Ljava/lang/Object;)V
            if-nez v1, :completed
            sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            :completed
            return-object v1
            :suspended
            return-object v0
        """.trimIndent())
    }.let { assembled ->
        // The assembler's labels belong to its temporary implementation. Freeze
        // numeric offsets, then build the mutable method as the patcher does
        // for DEX input, so branch labels belong to the edited implementation.
        MutableMethod(ImmutableMethod.of(assembled))
    }

    @Test
    fun `incoming success branch reaches false while suspension and exceptions survive`() {
        val method = fixture()
        method.disableMailAdResults(method.prepareMailAdResults(guard))
        val canonical = method.appInterfaceCanonical(0, 7)
        assertTrue("1|IF_EQ|1,0|||7\n" in canonical)
        assertTrue("2|INVOKE_STATIC|1||Lfixture/Errors;->throwOnFailure(Ljava/lang/Object;)V|\n" in canonical)
        assertTrue("3|IF_NEZ|1|||5\n" in canonical)
        assertTrue("5|SGET_OBJECT|1||Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;|\n" in canonical)
        assertTrue("6|RETURN_OBJECT|1|||\n" in canonical)
        assertTrue("7|RETURN_OBJECT|0|||\n" in canonical)
    }

    @Test
    fun `changed coroutine operand is rejected before edits`() {
        val method = fixture().also {
            it.replaceInstruction(0, "sget-object v0, Lfixture/Coroutine;->OTHER:Ljava/lang/Object;")
        }
        val before = method.appInterfaceCanonical(0, 6)
        assertFailsWith<IllegalArgumentException> { method.prepareMailAdResults(guard) }
        assertEquals(before, method.appInterfaceCanonical(0, 6))
    }
}
