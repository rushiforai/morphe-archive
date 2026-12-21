package app.template.patches.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StringInstructionsTest {

    @Test
    fun `const-string is detected and rewritten as const-string`() {
        val instruction = ImmutableInstruction21c(
            Opcode.CONST_STRING,
            3,
            ImmutableStringReference("com.google.android.gms"),
        )

        assertEquals("com.google.android.gms", instruction.stringConstantOrNull())

        val replacement = instruction.stringConstantReplacement("app.revanced.android.gms")
        assertEquals(Opcode.CONST_STRING, replacement.opcode)
        assertEquals(3, (replacement as OneRegisterInstruction).registerA)
        assertEquals(
            "app.revanced.android.gms",
            ((replacement as ReferenceInstruction).reference as StringReference).string,
        )
    }

    @Test
    fun `jumbo const-string is detected and preserved on rewrite`() {
        val instruction = ImmutableInstruction31c(
            Opcode.CONST_STRING_JUMBO,
            5,
            ImmutableStringReference("com.google.android.gms"),
        )

        assertEquals("com.google.android.gms", instruction.stringConstantOrNull())

        val replacement = instruction.stringConstantReplacement("app.revanced.android.gms")
        assertTrue(
            "rewriting a jumbo string must keep CONST_STRING_JUMBO",
            replacement.opcode == Opcode.CONST_STRING_JUMBO,
        )
        assertEquals(5, (replacement as OneRegisterInstruction).registerA)
        assertEquals(
            "app.revanced.android.gms",
            ((replacement as ReferenceInstruction).reference as StringReference).string,
        )
    }

    @Test
    fun `non-string instructions are ignored`() {
        val instruction = ImmutableInstruction10x(Opcode.RETURN_VOID)
        assertNull(instruction.stringConstantOrNull())
        assertTrue(!instruction.opcode.isStringConstant())
    }
}
