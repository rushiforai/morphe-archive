package dev.utaa.linimal.patches.features.font

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import dev.utaa.linimal.patches.status.FeatureId
import dev.utaa.linimal.patches.status.PatchId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FontSettingsEntryPatchTest {
    private val function2 = "Lcn8/p;"
    private val keys = listOf("IS_RESTARTED_KEY", "ENTRY_TYPE_KEY").map {
        ImmutableInstruction21c(Opcode.CONST_STRING, 12, ImmutableStringReference(it))
    }
    private fun setContent(receiver: Int = 3, count: Int = 2, owner: String = "Landroidx/compose/ui/platform/ComposeView;") =
        ImmutableInstruction35c(
            Opcode.INVOKE_VIRTUAL, count, receiver, 11, 0, 0, 0,
            ImmutableMethodReference(owner, "setContent", listOf(function2), "V"),
        )
    private val result = ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3)
    private val tail = listOf<Instruction>(setContent(), result)

    private fun injection(
        code: List<Instruction>,
        registers: Int = 13,
        handlers: List<ImmutableTryBlock> = emptyList(),
        resolvedType: String? = function2,
    ) = fontSettingsEntryInjection(ImmutableMethodImplementation(registers, code, handlers, emptyList()), resolvedType)

    @Test
    fun `the entry reports independently of custom font selection`() {
        assertEquals(FeatureId.FONT_SETTINGS_ENTRY, PatchId.FONT_SETTINGS_ENTRY.featureId)
        assertEquals("linimal.font-settings-entry", FeatureId.FONT_SETTINGS_ENTRY.value)
        assertEquals("linimal.patch.font-settings-entry", PatchId.FONT_SETTINGS_ENTRY.value)
    }

    @Test
    fun `the receiver of the final setContent is wrapped just before return`() {
        val branch = ImmutableInstruction21t(Opcode.IF_EQZ, 10, 4)
        assertEquals(FontSettingsEntryInjection(4, 3), injection(listOf(branch) + keys + tail))
    }

    @Test
    fun `both argument keys and a single correctly typed setContent are required`() {
        for (key in keys) assertNull(injection(listOf(key) + tail))
        assertNull(injection(keys + setContent() + tail))
        assertNull(injection(keys + setContent(owner = "Lother/View;") + result))
        assertNull(injection(keys + tail, resolvedType = null))
        assertNull(injection(keys + tail, resolvedType = "Lother/Function;"))
    }

    @Test
    fun `invalid registers and nonadjacent or multiple returns are rejected`() {
        assertNull(injection(keys + setContent(receiver = 4) + result))
        assertNull(injection(keys + setContent(count = 1) + result))
        assertNull(injection(keys + tail, registers = 11))
        assertNull(injection(keys + setContent() + ImmutableInstruction10x(Opcode.NOP) + result))
        assertNull(injection(keys + result + tail))
        assertNull(injection(keys + tail + result))
    }

    @Test
    fun `branches into the tail or inside an instruction and exception paths are rejected`() {
        // 分岐命令から見て +6 が setContent、+9 が return-object、+3 は const-string の途中。
        for (offset in listOf(6, 9, 3)) {
            assertNull(injection(listOf(ImmutableInstruction21t(Opcode.IF_EQZ, 10, offset)) + keys + tail))
        }
        val block = ImmutableTryBlock(0, 4, listOf(ImmutableExceptionHandler(null, 7)))
        assertNull(injection(keys + tail, handlers = listOf(block)))
    }
}
