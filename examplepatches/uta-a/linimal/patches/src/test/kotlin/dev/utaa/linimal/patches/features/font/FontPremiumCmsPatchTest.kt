package dev.utaa.linimal.patches.features.font

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FontPremiumCmsPatchTest {
    private val model = "Lcom/linecorp/line/premiumfont/ui/setting/FontSettingViewModel;"
    private val getter = ImmutableMethodReference("LConfig;", "popup", emptyList<String>(), "Z")
    private fun configField(name: String, type: String = "Z") = ImmutableFieldReference("LConfig;", name, type)

    @Test
    fun `reads the popup flag rather than availability or badge expiry`() {
        fun shape(last: String) = ImmutableMethodImplementation(6, listOf(
            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 5, configField("available")),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 5, configField("badge", "Ljava/lang/String;")),
            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 5, 5, configField(last)),
        ), emptyList(), emptyList())
        assertEquals(configField("popup"), cmsPopupField(shape("popup")))
        assertNull(cmsPopupField(shape("available")))
    }

    private fun shape(offset: Int = 7, register: Int = 0, owner: String = model, repeat: Int = 1) =
        ImmutableMethodImplementation(4, List(repeat) {
            listOf(
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, getter),
                ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                ImmutableInstruction21t(Opcode.IF_EQZ, register, offset),
                ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 2, ImmutableFieldReference(owner, "seen", "Z")),
                ImmutableInstruction21t(Opcode.IF_NEZ, 0, 3),
                ImmutableInstruction10x(Opcode.NOP),
                ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference("LState;", "hidden", "LState;")),
            )
        }.flatten(), emptyList(), emptyList())

    @Test
    fun `filters only the original boolean before the shared hidden branch`() {
        assertEquals(ThemeGateInjection(2, 0), cmsPopupGate(shape(), getter))
        assertNull(cmsPopupGate(shape(offset = 6), getter))
        assertNull(cmsPopupGate(shape(register = 1), getter))
        assertNull(cmsPopupGate(shape(owner = "LUnknown;"), getter))
        assertNull(cmsPopupGate(shape(repeat = 2), getter))
        assertNull(cmsPopupGate(shape(), ImmutableMethodReference("LConfig;", "available", emptyList<String>(), "Z")))
    }
}
