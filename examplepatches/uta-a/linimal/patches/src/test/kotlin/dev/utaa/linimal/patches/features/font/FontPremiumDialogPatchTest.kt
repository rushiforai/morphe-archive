package dev.utaa.linimal.patches.features.font

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FontPremiumDialogPatchTest {
    private val ids = listOf(101, 102, 201, 202)

    private fun dialog(registers: Int = 15, target: Int = 0, owner: String = "LDialog;") =
        ImmutableMethodImplementation(
            registers,
            listOf(
                ImmutableInstruction21c(Opcode.NEW_INSTANCE, target, ImmutableTypeReference("LDialog;")),
                ImmutableInstruction31i(Opcode.CONST, 2, 102),
                ImmutableInstruction31i(Opcode.CONST, 2, 101),
                ImmutableInstruction31i(Opcode.CONST, 1, 202),
                ImmutableInstruction31i(Opcode.CONST, 1, 201),
                ImmutableInstruction3rc(
                    Opcode.INVOKE_DIRECT_RANGE, 0, 6,
                    ImmutableMethodReference(owner, "<init>", listOf("I", "I", "La;", "Lb;", "Lc;"), "V"),
                ),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
            emptyList(), emptyList(),
        )

    @Test
    fun `both subscription variants must match the dialog title and description`() {
        assertTrue(isFontPromotionDialog(dialog(), ids))
        assertFalse(isFontPromotionDialog(dialog(), ids.drop(1)))
        assertFalse(isFontPromotionDialog(dialog(), listOf(101, 101, 201, 202)))
        assertFalse(isFontPromotionDialog(dialog(), listOf(101, 102, 201, 301)))
        assertFalse(isFontPromotionDialog(dialog(), ids.reversed()))
    }

    @Test
    fun `rejects mismatched constructor and unsafe local register`() {
        assertFalse(isFontPromotionDialog(dialog(owner = "LError;"), ids))
        assertFalse(isFontPromotionDialog(dialog(target = 1), ids))
        assertFalse(isFontPromotionDialog(dialog(registers = 2), ids))
        assertFalse(isFontPromotionDialog(null, ids))
    }
}
