package app.template.patches.bing.tier

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BingTierTargetsTest {
    @Test
    fun `tier options map to real AccountTier enum constants`() {
        assertEquals(
            "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;->Pro:" +
                "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;",
            resolveBingTier("Pro"),
        )
        assertEquals(
            "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;->M365Personal:" +
                "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;",
            resolveBingTier("M365Personal"),
        )
        assertEquals(
            "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;->M365Premium:" +
                "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;",
            resolveBingTier("M365Premium"),
        )
        assertThrows(PatchException::class.java) { resolveBingTier("GodMode") }
    }

    @Test
    fun `tier mapper read requires the exact UserResponse accountTier field`() {
        val field = ImmutableFieldReference(USER_RESPONSE, "p", ACCOUNT_TIER)
        val method = ImmutableMethod(
            "Lq4x;",
            "invokeSuspend",
            emptyList(),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                2,
                listOf(BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 1, field)),
                emptyList(),
                emptyList(),
            ),
        )

        assertEquals(0, findBingTierRead(method))
    }

    @Test
    fun `missing accountTier read fails closed`() {
        val method = ImmutableMethod(
            "Lq4x;",
            "invokeSuspend",
            emptyList(),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        )

        assertThrows(PatchException::class.java) { findBingTierRead(method) }
    }
}
