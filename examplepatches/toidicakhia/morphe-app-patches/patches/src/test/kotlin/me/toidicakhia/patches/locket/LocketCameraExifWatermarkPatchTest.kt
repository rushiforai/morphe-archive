package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
            iget-object v1, p1, Lsb9;->c:Ljava/io/File;
            const/4 v3, 0x1
            invoke-static {v0, v3, v3, v3}, Landroid/graphics/Bitmap;->createScaledBitmap(Landroid/graphics/Bitmap;IIZ)Landroid/graphics/Bitmap;
            move-result-object v2
            return-object v2
        """.trimIndent())

        addExifWatermarkToDraft(mutable)

        val instructions = mutable.instructions.toList()
        // rememberSource runs right after the draft file read, on that file's register.
        assertEquals(Opcode.IGET_OBJECT, instructions[0].opcode)
        assertTrue((instructions[1] as ReferenceInstruction).reference.toString()
            .contains("->rememberSource(Ljava/lang/Object;)V"))
        assertEquals(1, (instructions[1] as RegisterRangeInstruction).startRegister)
        assertEquals(Opcode.CONST_4, instructions[2].opcode)
        assertEquals(Opcode.INVOKE_STATIC, instructions[3].opcode)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[4].opcode)
        assertTrue((instructions[5] as ReferenceInstruction).reference.toString()
            .contains("->apply(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;"))
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[6].opcode)
        assertEquals(Opcode.RETURN_OBJECT, instructions[7].opcode)
    }
}
