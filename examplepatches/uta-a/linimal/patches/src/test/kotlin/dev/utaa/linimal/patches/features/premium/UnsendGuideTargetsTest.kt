package dev.utaa.linimal.patches.features.premium

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UnsendGuideTargetsTest {
    private fun method(
        owner: String, name: String, code: List<Instruction>, registers: Int = 5,
        parameters: List<String> = emptyList(), result: String = "V",
    ) = ImmutableMethod(
        owner, name, parameters.map { ImmutableMethodParameter(it, null, null) }, result,
        AccessFlags.PUBLIC.value, null, null,
        ImmutableMethodImplementation(registers, code, emptyList(), emptyList()),
    )

    private fun assertHook(instruction: Instruction) {
        assertEquals(Opcode.INVOKE_STATIC, instruction.opcode)
        val ref = (instruction as ReferenceInstruction).reference as MethodReference
        assertEquals("Ldev/utaa/linimal/extension/features/PremiumHooks;", ref.definingClass)
        assertEquals("shouldSuppressUnsendPromotion", ref.name)
        assertEquals("Z", ref.returnType)
        assertEquals(0, ref.parameterTypes.size)
    }

    private fun target(instruction: Instruction) = (instruction as BuilderOffsetInstruction).target.location.instruction

    private fun chip(
        visible: String = "Lchip;", hidden: String = "Lgone;", register: Int = 3,
        result: Int = register, jump: Int = 1,
    ) = method(
        "Levaluator;", "evaluate", listOf(
            ImmutableInstruction10t(Opcode.GOTO, jump),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, register, ImmutableFieldReference(visible, "x", visible)),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, result),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 3, ImmutableFieldReference(hidden, "y", hidden)),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3),
        ), parameters = listOf("Lcontinuation;"), result = "Ljava/lang/Object;",
    )

    private fun index(method: ImmutableMethod) = unsendChipReturnIndex(method, "Lchip;") { it == "Lgone;" }

    @Test
    fun `chip guard preserves the visible object and jumps to the original Gone load only when enabled`() {
        val original = chip()
        val method = MutableMethod(original)
        injectUnsendChip(method, assertNotNull(index(original)))
        val code = method.implementation!!.instructions.toList()
        assertEquals(code[1], target(code[0]))
        assertHook(code[2])
        assertEquals(Opcode.MOVE_RESULT, code[3].opcode)
        assertEquals(0, (code[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_NEZ, code[4].opcode)
        assertEquals(Opcode.RETURN_OBJECT, code[5].opcode)
        assertEquals(3, (code[5] as OneRegisterInstruction).registerA)
        assertEquals(code[6], target(code[4]))
        assertEquals(Opcode.SGET_OBJECT, code[6].opcode)
        assertEquals(Opcode.RETURN_OBJECT, code[7].opcode)
    }

    @Test
    fun `other chips unknown fallback clobbered result and bypass branches are rejected`() {
        assertNull(index(chip(visible = "Lmute;")))
        assertNull(index(chip(hidden = "Lother;")))
        assertNull(index(chip(register = 0)))
        assertNull(index(chip(result = 2)))
        assertNull(index(chip(jump = 3)))
    }

    private val view = "Landroid/view/View;"
    private val source = ImmutableFieldReference("Ldata;", "subscribed", "Z")
    private val flag = ImmutableFieldReference("Ltask;", "captured", "Z")
    private val data = method(
        "Ldata;", "toString", listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("PremiumData(isPremiumSubscribedUser=")),
            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 3, 4, source),
        ), result = "Ljava/lang/String;",
    )
    private val init = method(
        "Ltask;", "<init>", listOf(
            ImmutableInstruction22c(Opcode.IPUT_BOOLEAN, 4, 0, flag),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ), parameters = listOf("Lmenu;", view, "Ljava/util/Map;", "Z"),
    )

    private fun caller(argument: Int = 4, between: List<Instruction> = emptyList()) = method(
        "Lmenu;", "post", listOf(ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 4, 1, source)) + between +
            ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 5, 0, 1, 2, 3, argument, init),
    )

    private fun tooltip(captured: ImmutableFieldReference = flag, registers: Int = 12) = method(
        "Ltask;", "run", listOf(
            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 1, 11, captured),
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL, 4, 4, 3, 0, 5, 0,
                ImmutableMethodReference("Lrenderer;", "show", listOf(view, view, "Lcontent;"), "Z"),
            ),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ), registers,
    )

    @Test
    fun `subscribers and setting off both enter the original tooltip code`() {
        val original = tooltip()
        val subscriber = assertNotNull(unsendTooltipSubscriberField(data, caller(), init, original))
        assertEquals(flag, subscriber)
        val method = MutableMethod(original)
        injectUnsendTooltip(method, subscriber)
        val code = method.implementation!!.instructions.toList()
        assertEquals(Opcode.IGET_BOOLEAN, code[0].opcode)
        assertEquals(flag, (code[0] as ReferenceInstruction).reference)
        assertEquals(11, (code[0] as TwoRegisterInstruction).registerB)
        assertEquals(Opcode.IF_NEZ, code[1].opcode)
        assertEquals(code[6], target(code[1]))
        assertHook(code[2])
        assertEquals(Opcode.MOVE_RESULT, code[3].opcode)
        assertEquals(Opcode.IF_EQZ, code[4].opcode)
        assertEquals(code[6], target(code[4]))
        assertEquals(Opcode.RETURN_VOID, code[5].opcode)
        assertEquals(original.implementation!!.instructions.map { it.opcode }, code.drop(6).map { it.opcode })
    }

    @Test
    fun `unknown or overwritten subscription flags and out of range receiver are rejected`() {
        assertNull(unsendTooltipSubscriberField(data, caller(argument = 2), init, tooltip()))
        val overwrite = ImmutableInstruction21s(Opcode.CONST_WIDE_16, 3, 0)
        assertNull(unsendTooltipSubscriberField(data, caller(between = listOf(overwrite)), init, tooltip()))
        val other = ImmutableFieldReference("Ltask;", "other", "Z")
        assertNull(unsendTooltipSubscriberField(data, caller(), init, tooltip(other)))
        assertNull(unsendTooltipSubscriberField(data, caller(), init, tooltip(registers = 17)))
    }
}
