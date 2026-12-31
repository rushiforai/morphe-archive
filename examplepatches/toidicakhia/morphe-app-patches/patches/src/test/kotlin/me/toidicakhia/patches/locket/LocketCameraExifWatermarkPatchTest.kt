package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.camera.addExifWatermarkToDraft

class LocketCameraExifWatermarkPatchTest {
    @Test
    fun `draft result is badged before it is written`() {
        val method = ImmutableMethod(
            "Lv3e;", "c",
            listOf(ImmutableMethodParameter("Lsb9;", null, null), ImmutableMethodParameter("Lzib;", null, null)),
            "Lu3e;", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(8),
        )
        val mutable = ImmutableClassDef("Lv3e;", AccessFlags.PUBLIC.value, "Ljava/lang/Object;",
            emptyList(), null, emptySet(), emptyList(), listOf(method)).toMutable().methods.single()
        mutable.addInstructions(0, """
            const/4 v1, 0x1
            invoke-static {v0, v1, v1, v1}, Landroid/graphics/Bitmap;->createScaledBitmap(Landroid/graphics/Bitmap;IIZ)Landroid/graphics/Bitmap;
            move-result-object v2
            return-object v2
        """.trimIndent())

        addExifWatermarkToDraft(mutable)

        val instructions = mutable.instructions.toList()
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[2].opcode)
        assertTrue((instructions[3] as ReferenceInstruction).reference.toString()
            .contains("->rememberSource(Ljava/lang/Object;)V"))
        assertTrue((instructions[4] as ReferenceInstruction).reference.toString()
            .contains("->apply(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;"))
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[5].opcode)
        assertEquals(Opcode.RETURN_OBJECT, instructions[6].opcode)
    }
}
