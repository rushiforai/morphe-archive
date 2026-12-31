package me.toidicakhia.patches.locket

import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import me.toidicakhia.patches.locket.camera.clippingBuilderRegister

class LocketVideoUploadPatchTest {
    @Test
    fun `accepts both compact and range constructor invokes`() {
        val instructions = InlineSmaliCompiler.compile(
            """
            new-instance v3, Lsu9;
            invoke-direct {v3}, Lsu9;-><init>()V
            new-instance v7, Lsu9;
            invoke-direct/range {v7 .. v7}, Lsu9;-><init>()V
            return-void
            """.trimIndent(), "", 8, true,
        )

        val constructors = instructions.filter {
            (it as? ReferenceInstruction)?.reference?.toString() == "Lsu9;-><init>()V"
        }
        assertEquals(3, clippingBuilderRegister(constructors[0]))
        assertEquals(7, clippingBuilderRegister(constructors[1]))
    }
}
