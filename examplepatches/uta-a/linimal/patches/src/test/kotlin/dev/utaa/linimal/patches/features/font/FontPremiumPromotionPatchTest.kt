package dev.utaa.linimal.patches.features.font

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import dev.utaa.linimal.patches.features.home.SAMPLE_COMPOSE
import dev.utaa.linimal.patches.status.FeatureId
import dev.utaa.linimal.patches.status.PatchId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FontPremiumPromotionPatchTest {
    private val compose = SAMPLE_COMPOSE
    private val state = "Lsample/Banner;"
    private val visible = ImmutableFieldReference(state, "visible", "Z")
    private val text = ImmutableFieldReference(state, "text", "I")
    private val lyp = 0x7f151d82
    private val line = 0x7f151d81
    private val modelReads = listOf(
        ImmutableInstruction22c(Opcode.IGET, 3, 5, text),
        ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 4, 5, visible),
    )
    private fun model(reads: List<Instruction>) = ImmutableMethod(
        state, "toString", emptyList(), "Ljava/lang/String;", AccessFlags.PUBLIC.value, null, null,
        ImmutableMethodImplementation(6, reads, emptyList(), emptyList()),
    )

    private val end = ImmutableMethodReference(
        compose.composerImpl, compose.endRestartGroupMethod, emptyList(), compose.endRestartGroupResult,
    )
    private val done = ImmutableInstruction10x(Opcode.RETURN_VOID)
    private val body = listOf<Instruction>(
        ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 43),
        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
        ImmutableInstruction35c(
            Opcode.INVOKE_VIRTUAL, 3, 9, 4, 5, 0, 0,
            ImmutableMethodReference(compose.composerImpl, compose.shouldExecuteMethod, listOf("I", "Z"), "Z"),
        ),
        ImmutableInstruction11x(Opcode.MOVE_RESULT, 4),
        ImmutableInstruction21t(Opcode.IF_EQZ, 4, 22),
        ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 4, 0, visible),
        ImmutableInstruction21t(Opcode.IF_NEZ, 4, 16),
        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 9, 0, 0, 0, 0, end),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3),
        ImmutableInstruction21t(Opcode.IF_EQZ, 3, 12),
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 4, ImmutableTypeReference("Lcallback;")),
        ImmutableInstruction35c(
            Opcode.INVOKE_DIRECT, 4, 4, 0, 1, 2, 0,
            ImmutableMethodReference("Lcallback;", "<init>", listOf(state, compose.modifier, "I"), "V"),
        ),
        ImmutableInstruction22c(
            Opcode.IPUT_OBJECT, 4, 3, ImmutableFieldReference(compose.endRestartGroupResult, "block", compose.function2),
        ),
        done,
        ImmutableInstruction22c(Opcode.IGET, 4, 0, text),
        done,
    )
    private fun content(code: List<Instruction>) = ImmutableMethod(
        "Lsample/Content;", "banner",
        listOf(state, compose.modifier, compose.composer, "I").map { ImmutableMethodParameter(it, null, null) },
        "V", AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(47, code, emptyList(), emptyList()),
    )
    private fun plan(code: List<Instruction> = body, reads: List<Instruction> = modelReads) =
        fontPromotionInjection(model(reads), content(code), compose, lyp, line)

    @Test
    fun `promotion has an independent feature and patch id`() {
        assertEquals(FeatureId.FONT_PREMIUM_PROMOTION, PatchId.FONT_PREMIUM_PROMOTION.featureId)
        assertEquals("linimal.font-premium-promotion", FeatureId.FONT_PREMIUM_PROMOTION.value)
        assertEquals("linimal.patch.font-premium-promotion", PatchId.FONT_PREMIUM_PROMOTION.value)
    }

    @Test
    fun `only visible exclusive font offers can clear the local flag before the original branch`() {
        val method = MutableMethod(content(body))
        val injection = assertNotNull(plan())
        assertEquals(FontPromotionInjection(6, text, lyp, line), injection)
        injectFontPromotion(method, injection)
        val code = method.implementation!!.instructions.toList()
        fun target(i: Int) = (code[i] as BuilderOffsetInstruction).target.location.instruction
        fun register(i: Int) = (code[i] as OneRegisterInstruction).registerA
        fun literal(i: Int) = (code[i] as NarrowLiteralInstruction).narrowLiteral
        assertEquals(body.map { it.opcode }, (code.take(6) + code.drop(16)).map { it.opcode })
        assertEquals(
            listOf(Opcode.IF_EQZ, Opcode.IGET, Opcode.CONST, Opcode.IF_EQ, Opcode.CONST, Opcode.IF_NE,
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4),
            code.subList(6, 16).map { it.opcode },
        )
        assertEquals(4, register(6))
        assertEquals(text, (code[7] as ReferenceInstruction).reference)
        assertEquals(0, (code[7] as TwoRegisterInstruction).registerB)
        assertEquals(10, register(7))
        assertEquals(listOf(lyp, line), listOf(literal(8), literal(10)))
        for (i in listOf(9, 11)) {
            assertEquals(12, register(i - 1))
            assertEquals(10, register(i))
            assertEquals(12, (code[i] as TwoRegisterInstruction).registerB)
        }
        assertEquals(code[12], target(9))
        assertEquals(
            ImmutableMethodReference("Ldev/utaa/linimal/extension/features/font/FontPromotionHooks;", "shouldHidePromotion", emptyList(), "Z"),
            (code[12] as ReferenceInstruction).reference,
        )
        assertEquals(10, register(13))
        assertEquals(10, register(14))
        for (i in listOf(6, 11, 14)) assertEquals(code[16], target(i))
        assertEquals(0, literal(15))
        assertEquals(4, register(15))
        assertEquals(4, register(16))
        assertEquals(end, (code[17] as ReferenceInstruction).reference)
        assertEquals(code[24], target(16))
        assertEquals(code.last(), target(4))
        assertEquals(code.last(), target(19))
    }

    @Test
    fun `missing or overlapping ids and ambiguous fields are not patched`() {
        for ((a, b) in listOf(null to line, lyp to null, line to line, 0 to line)) {
            assertNull(fontPromotionInjection(model(modelReads), content(body), compose, a, b))
        }
        assertNull(plan(reads = modelReads.drop(1)))
        assertNull(plan(reads = modelReads + modelReads.last()))
        assertNull(plan(body + body[5]))
        assertNull(plan(body + body[14]))
    }

    @Test
    fun `rejects diverted branches wrong state registers and changed Compose cleanup`() {
        fun reject(index: Int, replacement: Instruction) = assertNull(plan(body.toMutableList().apply { set(index, replacement) }))
        reject(0, ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 44))
        reject(1, ImmutableInstruction11n(Opcode.CONST_4, 0, 0))
        reject(1, ImmutableInstruction11n(Opcode.CONST_4, 10, 1))
        reject(1, ImmutableInstruction21s(Opcode.CONST_WIDE_16, 11, 0))
        reject(4, ImmutableInstruction21t(Opcode.IF_EQZ, 4, 4))
        reject(5, ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 0, visible))
        reject(6, ImmutableInstruction21t(Opcode.IF_EQZ, 4, 16))
        reject(6, ImmutableInstruction21t(Opcode.IF_NEZ, 4, 15))
        reject(7, ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 8, 0, 0, 0, 0, end))
        reject(9, ImmutableInstruction21t(Opcode.IF_EQZ, 3, 10))
        reject(13, ImmutableInstruction10t(Opcode.GOTO, -24))
    }
}
