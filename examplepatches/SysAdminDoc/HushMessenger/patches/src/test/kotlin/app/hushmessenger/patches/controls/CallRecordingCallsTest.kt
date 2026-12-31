package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

/**
 * The Calls list's call sheet being made, cut down to what the hook reads: an instance onViewCreated whose code ends in
 * the super call, as 348119500's does (it branches to that call from further up, never back to the start).
 */
private const val SHEET_BODY = """
    const/4 v0, 0x0
    if-eqz v0, :up
    const/4 v1, 0x1
    :up
    invoke-super {p0, p1, p2}, Lcom/facebook/mig/bottomsheet/MigBottomSheetDialogFragment;->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V
    return-void
"""

/** The sheet's opening instruction is a branch target here, so nothing can go first in it. */
private const val LOOPING_BODY = """
    :top
    const/4 v0, 0x0
    if-eqz v0, :top
    return-void
"""

private fun sheet(body: String = SHEET_BODY, id: String = CALL_LOG_SHEET_CREATED, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, body.trimIndent(), 9, flags)

/** The call sheet as a class of its own, for a fixture APK that patches the whole of Record calls. */
internal fun callLogSheetClass(): MutableClass = fixtureClass(CALL_LOG_SHEET, listOf(sheet()))

private fun classes(vararg methods: MutableMethod): List<MutableClass> =
    methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) }

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

class CallRecordingCallsTest {
    @BeforeTest @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theSheetIsFoundByItsNameAndRecordCallsCarriesItWithTheChatMenu() {
        assertEquals(listOf(CALL_LOG_SHEET_CREATED), findCallRecordingCalls(classes(sheet())).map { it.hookId() })
        assertEquals(setOf(CALL_LOG_SHEET_CREATED), SYNTHETIC_PROFILE.hooks.getValue(CALL_RECORDING_CALLS))
        assertEquals(setOf(CALL_RECORDING, CALL_RECORDING_CALLS, HIDDEN_CHAT_LIST, HIDDEN_CHAT_ROW, HIDDEN_CHAT_TAP),
            controlHooks.getValue("call_recording"))
    }

    @Test fun theSheetAndItsViewGoToTheExtensionFirstAndOnlyOnce() {
        val method = sheet()
        val before = method.code()
        injectControl("call_recording", mapOf(CALL_RECORDING_CALLS to listOf(method)))
        val after = method.code()
        assertEquals(before.size + 1, after.size)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, after[0].opcode)
        assertEquals(CALL_LOG_SHEET_CALL, after[0].ref())
        // this and the view: the method's last three registers, past its six locals.
        assertEquals(6, (after[0] as RegisterRangeInstruction).startRegister)
        assertEquals(2, (after[0] as RegisterRangeInstruction).registerCount)
        assertEquals(before.map { it.opcode }, after.drop(1).map { it.opcode })
        method.injectCallRecordingCalls()
        assertEquals(1, method.code().count { it.ref() == CALL_LOG_SHEET_CALL })
    }

    @Test fun aSheetOfAnotherShapeIsRefusedBeforeAnyEdit() {
        val shapes = mapOf(
            "a jump back to the start" to sheet(LOOPING_BODY),
            "a static method" to sheet(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "another class" to sheet(id = CALL_LOG_SHEET_CREATED.replace("CallLogBottomSheetFragment", "CallLogFragment")),
        )
        for ((why, method) in shapes) {
            assertEquals(emptyList(), findCallRecordingCalls(classes(method)), why)
            val before = method.code()
            assertFailsWith<PatchException>(why) { injectControl("call_recording", mapOf(CALL_RECORDING_CALLS to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheCallSheet() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findCallRecordingCalls(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(CALL_RECORDING_CALLS), found.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(found.single())
            method.injectCallRecordingCalls()
            val first = method.code().first()
            assertEquals(CALL_LOG_SHEET_CALL, first.ref(), code)
            val registers = method.implementation!!.registerCount
            assertTrue((first as RegisterRangeInstruction).startRegister == registers - 3, code)
        }
    }
}
