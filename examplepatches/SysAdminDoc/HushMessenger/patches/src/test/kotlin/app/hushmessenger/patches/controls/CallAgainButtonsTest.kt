package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.jupiter.api.Tag
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The taps' Litho arguments and the call details, as Redex names them in 591. */
private const val CA_VIEW = "Landroid/view/View;"
private const val CA_ARGS = "${CA_VIEW}LX/1Wa;LX/DqH;LX/9iV;"
private const val CA_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val CA_DETAILS = "LX/Iwg;"
private const val CA_LOG = "Lcom/facebook/messaging/model/messages/MessengerCallLogProperties;"
private const val CA_ONE_START = "LX/7xu;->A0G(${CA_SESSION}Z)V"
private const val CA_GROUP_START = "LX/H2Y;->A00($CA_LOG)V"
private const val CA_HOOK_SIZE = 10

internal const val SYNTHETIC_CALL_AGAIN_ONE = "LX/MDe;->F0F($CA_ARGS)V"
internal const val SYNTHETIC_CALL_AGAIN_GROUP = "LX/MDd;->F0F($CA_ARGS)V"

/** The one-to-one bubble's tap as 591 has it, cut down: the strings it logs with, then the call's kind off its details. */
private fun caOneBody(owner: String = "LX/MDe;", tap: String = "tap_one_to_one_call_in_thread_view") = """
    move-object/from16 v7, p0
    iget-object v4, v7, $owner->A00:$CA_SESSION
    const-string v1, "$tap"
    const-string v2, "DefaultRtcAdminMsgActionHandler"
    iget-object v0, v7, $owner->A05:$CA_DETAILS
    iget-boolean v0, v0, $CA_DETAILS->A07:Z
    invoke-static {v4, v0}, $CA_ONE_START
    return-void
""".trimIndent()

/** The group bubble's tap as 591 has it, cut down: Call again starts with the call log, anything else isn't handled. */
private fun caGroupBody(owner: String = "LX/MDd;", action: String = "CALL_AGAIN") = """
    iget-object v1, p0, $owner->A05:Ljava/lang/String;
    const-string v0, "$action"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :missing
    iget-object v2, p0, $owner->A01:$CA_LOG
    invoke-static {v2}, $CA_GROUP_START
    return-void
    :missing
    const-string v0, "CTA not found"
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    return-void
""".trimIndent()

private fun caTap(id: String, body: String, registers: Int = 12) = fixtureMethod(id, body, registers)
private fun caOne(body: String = caOneBody(), registers: Int = 12) = caTap(SYNTHETIC_CALL_AGAIN_ONE, body, registers)
private fun caGroup(body: String = caGroupBody()) = caTap(SYNTHETIC_CALL_AGAIN_GROUP, body)

private fun caClasses(one: MutableMethod? = caOne(), group: MutableMethod? = caGroup(), extra: List<MutableClass> = emptyList()) =
    listOfNotNull(one, group).map { fixtureClass(it.definingClass, listOf(it)) } +
        // Another Litho click handler with the same tap and no call.
        fixtureClass("LX/MDf;", listOf(caTap("LX/MDf;->F0F($CA_ARGS)V", "return-void"))) + extra

/** Both call bubbles' taps, for the complete discovery fixture. */
internal fun callAgainButtonsFixture(): List<MutableClass> = caClasses()

private fun Method.caCode() = implementation!!.instructions.toList()
private fun Instruction.caReference() = (this as? ReferenceInstruction)?.reference?.toString()

class CallAgainButtonsTest {
    private val keys = setOf(CALL_AGAIN_BUTTON)

    @BeforeTest @AfterTest fun synthetic() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theFinderAndItsMirrorTakeBothCallBubblesTaps() {
        val found = findControls(callAgainButtonsFixture())
        assertEquals(listOf(SYNTHETIC_CALL_AGAIN_ONE, SYNTHETIC_CALL_AGAIN_GROUP), found.getValue(CALL_AGAIN_BUTTON).map { it.hookId() })
        validateControls(found, keys)
        assertEquals("A05.A07", caOne().callAgainVideo())
        assertEquals("A01", caGroup().callAgainVideo())
    }

    @Test fun lookalikesAreNotFound() {
        val cases = mapOf(
            "no one-to-one bubble" to caClasses(one = null),
            "no group bubble" to caClasses(group = null),
            "two one-to-one bubbles" to caClasses(extra = listOf(fixtureClass("LX/MDg;",
                listOf(caTap("LX/MDg;->F0F($CA_ARGS)V", caOneBody("LX/MDg;")))))),
            "another tap event" to caClasses(one = caOne(caOneBody(tap = "tap_group_call_in_thread_view"))),
            "a bubble that only joins" to caClasses(group = caGroup(caGroupBody(action = "JOIN"))),
            "no call kind to read" to caClasses(one = caOne(caOneBody().replace("iget-boolean v0, v0, $CA_DETAILS->A07:Z", "const/4 v0, 0x0"))),
            "too few registers to borrow" to caClasses(one = caOne(registers = 10)),
        )
        for ((case, classes) in cases) {
            assertTrue(findCallAgainButtons(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), keys) }
        }
    }

    @Test fun aChangedTapIsRefusedAndLeftAsItWas() {
        val looped = caOne(":top\n" + caOneBody().replace("return-void", "if-eqz v0, :top\nreturn-void"))
        val before = looped.caCode()
        assertFailsWith<PatchException> { looped.validateCallAgain() }
        assertFailsWith<PatchException> { looped.injectCallAgain() }
        assertEquals(before, looped.caCode())
    }

    @Test fun aTapAsksFirstWithWhereItsCallKindSitsAndFallsThroughToItsOwnCode() {
        for ((method, video) in listOf(caOne() to "A05.A07", caGroup() to "A01")) {
            val before = method.caCode()
            method.injectCallAgain()
            assertCallAgainHook(method, before, video, method.definingClass)
        }
    }

    /** Every build at once, so one run names every build whose call bubbles moved. */
    @Tag("native") @Test fun everySupportedBuildHooksBothCallBubbles() {
        val wrong = mutableListOf<String>()
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes = StockFixtureCache.classes(apk)
            activeProfile = controlProfileFor(code)
            val taps = findCallAgainButtons(classes, redexStringTables(classes))
            if (taps.map { it.hookId() }.toSet() != activeProfile.hooks.getValue(CALL_AGAIN_BUTTON)) {
                wrong += "$code: ${taps.map { it.hookId() }}"
                continue
            }
            validateControls(mapOf(CALL_AGAIN_BUTTON to taps), keys)
            for (hook in taps) {
                val tap = MutableMethod(hook)
                val stock = tap.caCode()
                val video = tap.callAgainVideo()!!
                tap.injectCallAgain()
                assertCallAgainHook(tap, stock, video, "$code ${hook.hookId()}")
            }
        }
        assertTrue(wrong.isEmpty(), wrong.joinToString("\n"))
    }

    /** The handler and its four arguments go over in a range with the path to the call's kind, a yes ends the tap, a no runs it untouched. */
    private fun assertCallAgainHook(method: MutableMethod, before: List<Instruction>, video: String, label: String) {
        val after = method.caCode()
        assertEquals(before.size + CA_HOOK_SIZE, after.size, label)
        assertEquals(video, after[5].caReference()?.removeSurrounding("\""), label)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, after[6].opcode, label)
        assertEquals(CALL_AGAIN_ASK, after[6].caReference(), label)
        val call = after[6] as RegisterRangeInstruction
        assertEquals(listOf(0, 6), listOf(call.startRegister, call.registerCount), label)
        assertEquals(Opcode.IF_EQZ, after[8].opcode, label)
        assertEquals(Opcode.RETURN_VOID, after[9].opcode, label)
        assertTrue(CA_HOOK_SIZE in method.jumpTargets(), "$label: a no goes on to the tap's own code")
        assertStockKept(before, after.drop(CA_HOOK_SIZE), label)
    }
}
