package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import me.toidicakhia.patches.gnav.premium.injectOfflineTicketBypass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GNavOfflineTicketPatchTest {
    private fun mutableMethod(registerCount: Int): MutableMethod {
        val impl = ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
            emptyList(),
            emptyList(),
        )
        return MutableMethod(
            ImmutableMethod(
                "Lyv5;",
                "a",
                listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                "Ltv5;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                impl,
            ),
        )
    }

    @Test
    fun `offline ticket bypass returns a local success ticket implementation`() {
        val method = mutableMethod(6)
        assertEquals(1, injectOfflineTicketBypass(method, "Lqv5;"))
        val references = method.implementation!!.instructions.mapNotNull { insn ->
            (insn as? ReferenceInstruction)?.reference?.toString()
        }
        assertTrue(references.any { it.contains("Lqv5;-><init>(Ljava/lang/String;)V") },
            "Expected qv5 ticket construction")
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
    }

    @Test
    fun `offline ticket bypass rejects too small register layouts`() {
        val method = mutableMethod(1)
        assertFailsWith<PatchException> { injectOfflineTicketBypass(method, "Lqv5;") }
    }
}
