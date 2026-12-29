package app.morphe.patches.tiktok.interaction.gesture

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tiktok.misc.absettings.isRawAbGetter
import app.morphe.patches.tiktok.misc.absettings.keyedReturnCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PortContractsTest {
    private val owner = "Lfixture/Listener;"
    private val playback = "Lfixture/Playback;"
    private val clicks = "Lfixture/Clicks;"
    private val event = "Landroid/view/MotionEvent;"
    private val string = "Ljava/lang/String;"

    private fun method(
        name: String,
        params: List<String>,
        result: String,
        registers: Int,
        body: MethodImplementationBuilder.() -> Unit = {},
    ): ImmutableMethod {
        val code = MethodImplementationBuilder(registers).apply(body)
        return ImmutableMethod(
            owner, name, params.map { ImmutableMethodParameter(it, emptySet(), null) }, result,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet(), emptySet(), code.methodImplementation,
        )
    }

    private fun listener(withPlayback: Boolean, actionRegister: Int): ClassDef {
        val single = method("onSingleTapConfirmed", listOf(event), "Z", 4) {
            addInstruction(BuilderInstruction22c(Opcode.IGET_OBJECT, 1, 2, ImmutableFieldReference(owner, "a", playback)))
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, actionRegister, 4))
            if (withPlayback) {
                val target = ImmutableMethodReference(playback, "b", listOf("I"), "V")
                addInstruction(BuilderInstruction35c(Opcode.INVOKE_INTERFACE, 2, 1, 0, 0, 0, 0, target))
            }
        }
        val double = method("onDoubleTap", listOf(event), "Z", 3) {
            addInstruction(BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 1, ImmutableFieldReference(owner, "c", clicks)))
            val target = ImmutableMethodReference(clicks, "handleDoubleClick", listOf(event), "V")
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_INTERFACE, 2, 0, 2, 0, 0, 0, target))
        }
        val press = method("onLongPress", listOf(event), "V", 4) {
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        return ImmutableClassDef(
            owner, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(), listOf(single, double, press),
        )
    }

    @Test fun resolvesRenamedDelegatesAndNativeAction() {
        val targets = listener(true, 0).gestureTargets()!!
        assertEquals("$owner->a:$playback", targets.playbackField)
        assertEquals("$owner->c:$clicks", targets.doubleTapField)
        assertEquals("$playback->b(I)V", targets.playbackCall)
        assertEquals(4, targets.playbackAction)
    }

    @Test fun rejectsMissingPlaybackOrUnrelatedLiteral() {
        assertNull(listener(false, 0).gestureTargets())
        assertNull(listener(true, 1).gestureTargets())
    }

    @Test fun appAbCallKeepsLowRegistersAndProtectsKey() {
        assertTrue(method("a", listOf(string, "Z"), "Ljava/lang/Object;", 5).isRawAbGetter())
        val getter = method("b", listOf("I", "I", string, "Z"), "I", 10)
        assertEquals("invoke-static {p3, v0}, bridge", getter.keyedReturnCall("p3", 0, "bridge"))
        assertThrows(PatchException::class.java) { getter.keyedReturnCall("p3", 8, "bridge") }
    }

    @Test fun appAbCallStagesHighAndWideArgumentsInDisjointLocals() {
        val large = method("c", listOf("I", "I", string, "Z"), "I", 20)
        val largeCall = large.keyedReturnCall("p3", 0, "bridge")
        assertTrue(largeCall.startsWith("move-object/from16 v1, p3"))
        assertTrue(largeCall.endsWith("invoke-static/range {v1 .. v2}, bridge"))
        val wide = method("d", listOf("D", "I", string, "Z"), "D", 23)
        val wideCall = wide.keyedReturnCall("p4", 1, "bridge")
        assertTrue(wideCall.contains("move-wide/from16 v4, v1"))
        assertTrue(wideCall.endsWith("invoke-static/range {v3 .. v5}, bridge"))
    }
}
