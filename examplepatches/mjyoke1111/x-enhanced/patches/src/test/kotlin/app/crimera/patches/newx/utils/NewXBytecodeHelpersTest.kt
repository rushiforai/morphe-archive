package app.crimera.patches.newx.utils

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NewXBytecodeHelpersTest {
    @Test
    fun `writesWideRegisterRange detects SGET_WIDE and MOVE_WIDE across overlapping wide pairs`() {
        val wideField = ImmutableFieldReference("Lcom/x/xds/core/a;", "c", "J")
        val sgetWide = ImmutableInstruction21c(Opcode.SGET_WIDE, 4, wideField)
        assertFalse(sgetWide.writesWideRegisterRange(2))
        assertTrue(sgetWide.writesWideRegisterRange(3))
        assertTrue(sgetWide.writesWideRegisterRange(4))
        assertTrue(sgetWide.writesWideRegisterRange(5))
        assertFalse(sgetWide.writesWideRegisterRange(6))

        val moveWide = ImmutableInstruction12x(Opcode.MOVE_WIDE, 4, 6)
        assertFalse(moveWide.writesWideRegisterRange(2))
        assertTrue(moveWide.writesWideRegisterRange(3))
        assertTrue(moveWide.writesWideRegisterRange(4))
        assertTrue(moveWide.writesWideRegisterRange(5))
        assertFalse(moveWide.writesWideRegisterRange(6))
    }

    @Test
    fun `writesRegisterSlot detects SGET_WIDE pair and primitive IGET_BOOLEAN`() {
        val wideField = ImmutableFieldReference("Lcom/x/xds/core/a;", "c", "J")
        val sgetWide = ImmutableInstruction21c(Opcode.SGET_WIDE, 4, wideField)
        assertFalse(sgetWide.writesRegisterSlot(3))
        assertTrue(sgetWide.writesRegisterSlot(4))
        assertTrue(sgetWide.writesRegisterSlot(5))
        assertFalse(sgetWide.writesRegisterSlot(6))

        val boolField = ImmutableFieldReference("Lcom/x/xds/core/a;", "isLight", "Z")
        val igetBoolean = ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 2, 1, boolField)
        assertFalse(igetBoolean.writesRegisterSlot(1))
        assertTrue(igetBoolean.writesRegisterSlot(2))
        assertFalse(igetBoolean.writesRegisterSlot(3))
    }
}
