package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.privacy.BlockedReturn
import me.toidicakhia.patches.locket.privacy.prependTelemetryGuard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LocketDisableTelemetryPatchTest {

    private fun wrapInClass(method: ImmutableMethod) =
        ImmutableClassDef(
            method.definingClass,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(method),
        ).toMutable()

    @Test
    fun `zero-local method allocates a fresh local register so primitive parameter is not clobbered on fallthrough`() {
        // Mirrors LocketAmplitudeTrackFingerprint: static void j(Lfu;, String, Map, int)
        // with 0 locals (registerCount == 4, incoming params in v0..v3).
        val original = ImmutableMethod(
            "Lfu;",
            "j",
            listOf(
                ImmutableMethodParameter("Lfu;", null, "instance"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "event"),
                ImmutableMethodParameter("Ljava/util/Map;", null, "props"),
                ImmutableMethodParameter("I", null, "flags"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        )
        val mutableClass = wrapInClass(original)
        val method = mutableClass.methods.single().apply {
            addInstructions(
                0,
                """
                    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                    return-void
                """.trimIndent(),
            )
        }

        val patched = method.prependTelemetryGuard(mutableClass, BlockedReturn.VOID)

        assertNotSame(method, patched, "Zero-local method must be cloned with an added local register")
        assertSame(patched, mutableClass.methods.single(), "Expanded method must replace original in class")

        val impl = patched.implementation!!
        // 4 parameter registers + 1 freshly added local register = 5; incoming params now live in v1..v4.
        assertEquals(5, impl.registerCount)

        val insns = patched.instructions
        assertEquals(Opcode.INVOKE_STATIC, insns[0].opcode)
        val moveResult = insns[1] as OneRegisterInstruction
        assertEquals(Opcode.MOVE_RESULT, moveResult.opcode)
        assertEquals(0, moveResult.registerA, "Scratch must be the fresh local v0, not any incoming param v1..v4")

        val branch = insns[2] as BuilderInstruction21t
        assertEquals(Opcode.IF_EQZ, branch.opcode)
        assertEquals(0, branch.registerA)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)

        // Unblocked fallthrough jumps to index 4, which copies incoming params v1..v4 into v0..v3
        // before running the original body (whose invoke-static reads v3 = original `flags` int).
        val targetIndex = branch.target.location.index
        assertEquals(4, targetIndex)
        val moveP0 = insns[4] as TwoRegisterInstruction
        val moveP1 = insns[5] as TwoRegisterInstruction
        val moveP2 = insns[6] as TwoRegisterInstruction
        val moveP3 = insns[7] as TwoRegisterInstruction
        assertEquals(0 to 1, moveP0.registerA to moveP0.registerB)
        assertEquals(1 to 2, moveP1.registerA to moveP1.registerB)
        assertEquals(2 to 3, moveP2.registerA to moveP2.registerB)
        assertEquals(3 to 4, moveP3.registerA to moveP3.registerB)
        assertEquals(Opcode.INVOKE_STATIC, insns[8].opcode)
    }

    @Test
    fun `zero-local instance method returning SELF returns intact p0 without clobbering it`() {
        val original = ImmutableMethod(
            "Lcom/appsflyer/internal/AFa1ySDK;",
            "init",
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "key")),
            "Lcom/appsflyer/AppsFlyerLib;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2), // 0 locals: p0=this, p1=key
        )
        val mutableClass = wrapInClass(original)
        val method = mutableClass.methods.single().apply {
            addInstructions(0, "return-object v0")
        }

        val patched = method.prependTelemetryGuard(mutableClass, BlockedReturn.SELF)

        val impl = patched.implementation!!
        assertEquals(3, impl.registerCount) // 1 local (v0) + p0(v1) + p1(v2)

        val insns = patched.instructions
        assertEquals(0, (insns[1] as OneRegisterInstruction).registerA)
        val ret = insns[3] as OneRegisterInstruction
        assertEquals(Opcode.RETURN_OBJECT, ret.opcode)
        assertEquals(1, ret.registerA, "Blocked SELF return must return p0 (v1), not scratch v0")
    }

    @Test
    fun `method with existing local register patches in place and casts NULL_OBJECT return`() {
        val original = ImmutableMethod(
            "Lxyc;",
            "a",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", null, "ctx"),
                ImmutableMethodParameter("D", null, "sampleRate"),
            ),
            "Lpzd;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4), // 1 local (v0) + 3 param regs (v1, v2..v3)
        )
        val mutableClass = wrapInClass(original)
        val method = mutableClass.methods.single().apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        }

        val patched = method.prependTelemetryGuard(mutableClass, BlockedReturn.NULL_OBJECT)

        assertSame(method, patched, "Method with existing local should be patched in place")
        assertEquals(4, patched.implementation!!.registerCount)

        val insns = patched.instructions
        assertEquals(0, (insns[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.INVOKE_STATIC, insns[3].opcode)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[4].opcode)
        assertEquals(Opcode.CHECK_CAST, insns[5].opcode)
        assertEquals(Opcode.RETURN_OBJECT, insns[6].opcode)
        assertTrue((insns[2] as BuilderInstruction21t).target.location.index == 7)
    }
}
