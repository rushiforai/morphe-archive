package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val THEME_HANDLER_CLASS = "LX/IUG;"
private const val THEME_SUMMARY = "Lcom/facebook/messaging/model/threads/ThreadSummary;"
internal const val SYNTHETIC_THEME_HANDLER = "$THEME_HANDLER_CLASS->A0W(${THEME_SUMMARY}LX/Izm;)Landroid/os/Bundle;"
internal const val SYNTHETIC_THEME_PICKER =
    "$THEME_PICKER_FRAGMENT->A05(LX/1Wa;$THEME_PICKER_FRAGMENT$THREAD_THEME_INFO${IMMUTABLE_LIST}JZ)V"

/**
 * 591's theme branch of the merged delta handler, cut down: the chat's ThreadKey, the chat's theme built from the delta
 * and a long, then an alternative theme built the same way behind a branch. The handler's tag is only logged there.
 */
private val HANDLER_BODY = """
    const-string v0, "$THEME_HANDLER_TAG"
    invoke-static {p2}, LX/J7M;->A01(Ljava/lang/Object;)$THREAD_KEY_TYPE
    move-result-object v8
    iget-object v5, p2, LX/Izm;->A02:Ljava/lang/Object;
    const-wide/16 v2, 0x7
    invoke-static {v5, v2, v3}, LX/IUE;->A00(Ljava/lang/Object;J)$THREAD_THEME_INFO
    move-result-object v11
    invoke-virtual {v11}, $THREAD_THEME_INFO->B8d()Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :end
    invoke-static {v5, v2, v3}, LX/IUE;->A00(Ljava/lang/Object;J)$THREAD_THEME_INFO
    move-result-object v9
    :end
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

/** 591's picker list method opens by copying the chat's theme and walking the list. */
private val PICKER_BODY = """
    move-object v2, p2
    invoke-virtual {p3}, Ljava/util/AbstractCollection;->iterator()Ljava/util/Iterator;
    move-result-object v0
    return-void
""".trimIndent()

private fun handler(body: String = HANDLER_BODY) = fixtureMethod(SYNTHETIC_THEME_HANDLER, body, 15, AccessFlags.PUBLIC.value)

private fun picker() = fixtureMethod(SYNTHETIC_THEME_PICKER, PICKER_BODY, 10, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

internal fun themeHistoryFixture(): List<MutableClass> = themeHistoryFixture(handler(), picker())

private fun themeHistoryFixture(handler: MutableMethod, picker: MutableMethod): List<MutableClass> =
    listOf(fixtureClass(THEME_HANDLER_CLASS, listOf(handler)), fixtureClass(THEME_PICKER_FRAGMENT, listOf(picker)))

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

class ThemeHistoryTest {
    @Test fun aChatsNewThemeAndThePickersListGoThroughTheExtensionOnceAndTheStockCodeStays() {
        val handler = handler()
        val picker = picker()
        val fixture = themeHistoryFixture(handler, picker)
        assertEquals(listOf(SYNTHETIC_THEME_HANDLER), findThemeHistory(fixture).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_THEME_PICKER), findThemeHistoryPicker(fixture).map { it.hookId() })
        val mirrored = findControls(themeHistoryFixture())
        assertEquals(listOf(SYNTHETIC_THEME_HANDLER), mirrored.getValue(THEME_HISTORY).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_THEME_PICKER), mirrored.getValue(THEME_HISTORY_PICKER).map { it.hookId() })
        // The first theme is the chat's own; the second is an alternative the delta carries.
        assertEquals(ThemeChangeSite(call = 5, theme = 11, key = 8), handler.themeChangeSite())
        val handlerBefore = handler.code()
        val pickerBefore = picker.code()
        repeat(2) {
            injectControl("theme_history", mapOf(THEME_HISTORY to listOf(handler), THEME_HISTORY_PICKER to listOf(picker)))
        }

        val after = handler.code()
        assertEquals(handlerBefore.size + 1, after.size)
        val hook = after[7] as FiveRegisterInstruction
        assertEquals(THEME_CHANGED_CALL, (hook as ReferenceInstruction).reference.toString())
        assertEquals(listOf(2, 8, 11), listOf(hook.registerCount, hook.registerC, hook.registerD))
        assertEquals(handlerBefore.map { it.opcode }, (after.take(7) + after.drop(8)).map { it.opcode })

        // p1 .. p3 of a static method with seven parameter registers in ten: v4 .. v6.
        val top = picker.code()
        assertEquals(pickerBefore.size + 3, top.size)
        val call = top[0] as RegisterRangeInstruction
        assertEquals(THEME_PICKING_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(listOf(4, 3), listOf(call.startRegister, call.registerCount))
        assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST), top.subList(1, 3).map { it.opcode })
        assertEquals(listOf(6, 6), top.subList(1, 3).map { (it as OneRegisterInstruction).registerA })
        assertEquals(IMMUTABLE_LIST, (top[2] as ReferenceInstruction).reference.toString())
        assertEquals(pickerBefore.map { it.opcode }, top.drop(3).map { it.opcode })
    }

    @Test fun aKeyWrittenOverIsNotTakenAndABranchPastTheThemeIsRefusedBeforeAnyEdit() {
        val overwritten = handler(HANDLER_BODY.swapOnce("const-wide/16 v2, 0x7\n", "const-wide/16 v2, 0x7\nconst/4 v8, 0x0\n"))
        assertEquals(emptyList(), findThemeHistory(themeHistoryFixture(overwritten, picker())).map { it.hookId() })

        val branched = handler(HANDLER_BODY
            .swapOnce("move-result-object v8\n", "move-result-object v8\nif-eqz v8, :built\n")
            .swapOnce("move-result-object v11\n", "move-result-object v11\n:built\n"))
        assertEquals(listOf(SYNTHETIC_THEME_HANDLER), findThemeHistory(themeHistoryFixture(branched, picker())).map { it.hookId() })
        val before = branched.code()
        assertFailsWith<PatchException> { injectControl("theme_history", mapOf(THEME_HISTORY to listOf(branched))) }
        assertEquals(before, branched.code())
    }
}
