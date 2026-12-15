package dev.utaa.linimal.patches.features.premium

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.PatchStatus
import dev.utaa.linimal.patches.status.patchStatusCollector
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PremiumUnsendPromotionPatchTest {
    private val eligible = ImmutableFieldReference("LData;", "member", "Z")
    private fun mode(name: String, reg: Int) = ImmutableInstruction21c(
        Opcode.SGET_OBJECT, reg, ImmutableFieldReference("LDialog;", name, "LDialog;"),
    )

    private val confirmation = listOf<Instruction>(
        mode("SUPPORT_SILENTLY", 3), mode("DESCRIPTION_AND_WARNING", 3), mode("SIMPLE", 12),
        ImmutableInstruction22t(Opcode.IF_EQ, 3, 12, 8),
        ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 7, 7, eligible),
        ImmutableInstruction21t(Opcode.IF_NEZ, 7, 4),
        ImmutableInstruction22c(Opcode.IGET_OBJECT, 7, 0, ImmutableFieldReference("LAction;", "clock", "LClock;")),
        ImmutableInstruction10x(Opcode.RETURN_VOID),
    )

    @Test fun `会員分岐の後で上書きされる作業レジスタだけを使う`() {
        assertEquals(ConfirmationPlan(6, 3, 7, "LDialog;"), unsendConfirmationPlan(confirmation, eligible))
        assertNull(unsendConfirmationPlan(confirmation, ImmutableFieldReference("LData;", "enabled", "Z")))
        assertNull(unsendConfirmationPlan(confirmation.drop(1), eligible))
        assertNull(unsendConfirmationPlan(confirmation + confirmation, eligible))
        for (bad in listOf(
            5 to ImmutableInstruction21t(Opcode.IF_EQZ, 7, 4),
            5 to ImmutableInstruction21t(Opcode.IF_NEZ, 7, 2),
            6 to ImmutableInstruction22c(Opcode.IGET_OBJECT, 7, 7, ImmutableFieldReference("LX;", "x", "LY;")),
        )) {
            assertNull(unsendConfirmationPlan(confirmation.toMutableList().apply { this[bad.first] = bad.second }, eligible))
        }
    }

    private fun fixture(code: List<Instruction>, result: String = "V") = MutableMethod(ImmutableMethod(
        "LAction;", "show", emptyList(), result, 1, null, null,
        ImmutableMethodImplementation(14, code, emptyList(), emptyList()),
    ))

    @Test fun `特典対象者はフックを通らずOFFなら画面種別も書き換えない`() {
        val method = fixture(confirmation)
        injectConfirmation(method, requireNotNull(unsendConfirmationPlan(confirmation, eligible)))
        val code = method.implementation!!.instructions.toList()
        fun target(index: Int) = (code[index] as BuilderOffsetInstruction).target.location.instruction
        assertEquals(code.last(), target(5))
        assertEquals(Opcode.IGET_OBJECT, code[12].opcode)
        assertEquals(code[12], target(7))
        assertEquals(code[12], target(10))
        assertEquals(Opcode.IF_EQZ, code[10].opcode)
        assertEquals(7, (code[9] as OneRegisterInstruction).registerA)
        assertEquals(3, (code[11] as OneRegisterInstruction).registerA)
        assertEquals("DESCRIPTION_AND_WARNING", ((code[11] as ReferenceInstruction).reference as FieldReference).name)
    }

    @Test fun `リンク追記から既存の終了分岐に戻れる場合だけ許可する`() {
        fun call(type: String, name: String) = ImmutableInstruction35c(
            Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, ImmutableMethodReference(type, name, emptyList(), "V"),
        )
        val append = call("Landroid/text/SpannableStringBuilder;", "append")
        val body = listOf<Instruction>(
            ImmutableInstruction10x(Opcode.NOP), ImmutableInstruction10x(Opcode.NOP), ImmutableInstruction10x(Opcode.NOP),
            ImmutableInstruction31i(Opcode.CONST, 0, 101), call("Landroid/text/SpannableString;", "setSpan"),
            append, append, call("Landroid/widget/TextView;", "setText"),
        )
        val code = listOf(ImmutableInstruction21t(Opcode.IF_NEZ, 9, 2 + body.sumOf { it.codeUnits })) + body +
            listOf(mode("UNIT", 7), ImmutableInstruction11x(Opcode.RETURN_OBJECT, 7))
        assertTrue(isUnsendLinkBlock(code, 4, 9))
        assertFalse(isUnsendLinkBlock(code.dropLast(1), 4, 8))
        assertFalse(isUnsendLinkBlock(code.toMutableList().apply { this[6] = call("LX;", "append") }, 4, 9))
        assertFalse(isUnsendLinkBlock(code.toMutableList().apply { this[0] = ImmutableInstruction21t(Opcode.IF_NEZ, 9, 3) }, 4, 9))

        val method = fixture(code, "Ljava/lang/Object;")
        injectHistoryLink(method, 4, 9, 0)
        val patched = method.implementation!!.instructions.toList()
        assertEquals(Opcode.IF_NEZ, patched[6].opcode)
        assertEquals(0, (patched[6] as OneRegisterInstruction).registerA)
        assertEquals(101, (patched[7] as NarrowLiteralInstruction).narrowLiteral)
        for (index in listOf(0, 6)) {
            assertEquals(patched[12], (patched[index] as BuilderOffsetInstruction).target.location.instruction)
        }
        assertEquals(Opcode.SGET_OBJECT, patched[12].opcode)
    }

    @Test fun `期限超過は公式の表示判定を通過し通知に成功したときだけ元画面を飛ばす`() {
        val menu = "Lcom/linecorp/line/chat/ui/impl/message/contextmenu/"
        val manager = "Landroidx/fragment/app/Manager;"
        val normal = "${menu}UnsendMessagePromotionDialog;"
        val show = ImmutableMethodReference("Landroidx/fragment/app/DialogFragment;", "show", listOf(manager, "Ljava/lang/String;"), "V")
        fun lite(tag: Int) = listOf(
            ImmutableInstruction21t(Opcode.IF_NEZ, 0, 9),
            ImmutableInstruction21t(Opcode.IF_NEZ, 0, 7),
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 6, ImmutableTypeReference("${menu}UnsendLitePlanUpgradePopupFragment;")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 6, 7, tag, 0, 0, show),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val tail = listOf(
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 6, ImmutableTypeReference(normal)),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 6, 7, 0, 0, 0,
                ImmutableMethodReference(normal, "display", listOf(manager), "V")),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        assertNull(timeoutShowSites(fixture(lite(4) + tail).implementation!!, manager))
        assertNull(timeoutShowSites(fixture(lite(4) + lite(0) + tail).implementation!!, manager))
        val method = fixture(lite(4) + lite(4) + tail)
        val sites = requireNotNull(timeoutShowSites(method.implementation!!, manager))
        assertEquals(listOf(3, 8, 11), sites)
        injectTimeoutPromotion(method, 123, sites)
        val code = method.implementation!!.instructions.toList()
        fun target(index: Int) = (code[index] as BuilderOffsetInstruction).target.location.index
        for (base in listOf(0, 10)) {
            assertEquals(base + 9, target(base))
            assertEquals(base + 9, target(base + 1))
            assertEquals(Opcode.RETURN_VOID, code[base + 9].opcode)
        }
        for (i in listOf(3, 13, 21)) {
            assertEquals(123, (code[i] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.INVOKE_STATIC, code[i + 1].opcode)
            assertEquals(Opcode.MOVE_RESULT, code[i + 2].opcode)
            assertEquals(Opcode.IF_EQZ, code[i + 3].opcode)
            assertEquals(Opcode.RETURN_VOID, code[i + 4].opcode)
            assertEquals(i + 5, target(i + 3))
            assertEquals(Opcode.INVOKE_VIRTUAL, code[i + 5].opcode)
        }
    }

    @Test fun `五件すべてが一致した場合だけ全件注入する`() {
        val id = PatchId.PREMIUM_UNSEND
        try {
            for (count in 0..6) {
                val injected = mutableListOf<Int>()
                applyUnsendPromotionTargets(List(count) { index -> { injected += index } })
                assertEquals(if (count == 5) (0..4).toList() else emptyList(), injected)
                val result = patchStatusCollector.snapshot().single { it.patchId == id }
                val expected = when (count) {
                    0 -> PatchStatus.TARGET_NOT_FOUND
                    5 -> PatchStatus.OK
                    else -> PatchStatus.ERROR
                }
                assertEquals(expected, result.status)
                assertEquals(count, result.actualTargetCount)
            }
        } finally {
            patchStatusCollector.reset()
        }
    }
}
