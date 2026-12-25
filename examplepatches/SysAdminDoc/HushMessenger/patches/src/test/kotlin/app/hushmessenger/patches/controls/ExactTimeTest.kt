package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val SUMMARY = "Lcom/facebook/messaging/model/threads/ThreadSummary;"
internal const val SYNTHETIC_EXACT_TIME = "$EXACT_TIME_CLASS->A00($SUMMARY)Ljava/lang/String;"
private const val WRITER_FLAGS = 0x11

/**
 * 591's MessengerThreadListTimestamp.A00: Messenger's own flag can pick another writer, a thread with no time gets no
 * text, and both of those branches land on the return.
 */
private val WRITER_BODY = """
    iget-object v0, p0, $EXACT_TIME_CLASS->A02:LX/0T4;
    invoke-interface {v0}, LX/0T4;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Boolean;
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v0
    const/4 v6, 0x0
    if-nez v0, :end
    const/16 v1, 0x4580
    iget-object v0, p0, $EXACT_TIME_CLASS->A03:Landroid/content/Context;
    new-instance v5, LX/2zF;
    invoke-direct {v5, v0, v1}, LX/2zF;-><init>(Landroid/content/Context;I)V
    iget-wide v3, p1, $SUMMARY->A0M:J
    const-wide/16 v1, 0x0
    cmp-long v0, v3, v1
    if-lez v0, :end
    invoke-virtual {v5}, LX/2zF;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LX/2qS;
    invoke-static {v0, v3, v4}, LX/2qS;->A02(LX/2qS;J)Ljava/lang/String;
    move-result-object v6
    :end
    return-object v6
""".trimIndent()

private fun writer(body: String = WRITER_BODY, registers: Int = 9) = fixtureMethod(SYNTHETIC_EXACT_TIME, body, registers, WRITER_FLAGS)

internal fun exactTimeFixture(): List<MutableClass> = exactTimeFixture(writer())

internal fun exactTimeFixture(vararg methods: MutableMethod): List<MutableClass> = listOf(
    fixtureClass(EXACT_TIME_CLASS, methods.toList() + fixtureMethod("$EXACT_TIME_CLASS->A01()Z", "const/4 v0, 0x1\nreturn v0", 1)),
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

/** Where each branch lands, by index, read before the hook goes in: dexlib2's targets move with the code. */
private fun MutableMethod.landings(): Map<Int, Int> = code().withIndex()
    .mapNotNull { (at, instruction) -> (instruction as? BuilderOffsetInstruction)?.let { at to it.target.location.index } }.toMap()

private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

/**
 * The formatter's text and its time go through the extension right after the result is moved, the branches that skip the
 * formatter still land on the return past the hook, and the stock body is untouched.
 */
private fun assertTimeHook(method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, site: Int, label: String) {
    val after = method.code()
    val call = before[site] as FiveRegisterInstruction
    val result = (before[site + 1] as OneRegisterInstruction).registerA
    assertEquals(before.take(site + 2).map { it.opcode }, after.take(site + 2).map { it.opcode }, label)
    assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT), after.drop(site + 2).take(2).map { it.opcode }, label)
    val hook = after[site + 2] as FiveRegisterInstruction
    assertEquals(EXACT_TIME_HELPER, (hook as ReferenceInstruction).reference.toString(), label)
    assertEquals(listOf(3, result, call.registerD, call.registerE), listOf(hook.registerCount, hook.registerC, hook.registerD, hook.registerE), label)
    assertEquals(result, (after[site + 3] as OneRegisterInstruction).registerA, label)
    assertEquals(before.drop(site + 2).map { it.opcode }, after.drop(site + 4).map { it.opcode }, label)
    // A branch past the formatter still lands where it did, now two instructions further on, never on the hook.
    for ((at, landing) in landings) {
        assertEquals(if (landing >= site + 2) landing + 2 else landing, (after[at] as BuilderOffsetInstruction).target.location.index, label)
    }
}

class ExactTimeTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theFormattersTextAndItsTimeGoThroughTheExtensionAndTheSkippingBranchesStayOnTheReturn() {
        val method = writer()
        assertEquals(listOf(SYNTHETIC_EXACT_TIME), findExactTime(exactTimeFixture(method)).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_EXACT_TIME), findControls(exactTimeFixture()).getValue(EXACT_TIME).map { it.hookId() })
        val before = method.code()
        val landings = method.landings()
        val end = before.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        assertEquals(mapOf(7 to end, 15 to end), landings)
        assertEquals(ExactTimeSite(call = 19, result = 6, time = 3), method.exactTimeSite())
        injectControl("exact_time", mapOf(EXACT_TIME to listOf(method)))
        assertTimeHook(method, before, landings, 19, "first")
        injectControl("exact_time", mapOf(EXACT_TIME to listOf(method)))
        assertTimeHook(method, before, landings, 19, "a second inject leaves it as it was")
    }

    @Test fun aChangedWriterIsNotTakenAndOneWithoutRoomIsRefusedBeforeAnyEdit() {
        val call = "invoke-static {v0, v3, v4}, LX/2qS;->A02(LX/2qS;J)Ljava/lang/String;\nmove-result-object v6\n"
        for ((case, fixture) in listOf(
            "two formatter calls" to exactTimeFixture(writer(WRITER_BODY.swapOnce(call, call + call))),
            "the time isn't the thread's" to exactTimeFixture(writer(WRITER_BODY.swapOnce("iget-wide v3, p1, $SUMMARY->A0M:J",
                "iget-wide v3, p0, $EXACT_TIME_CLASS->A05:J"))),
            "a second writer" to exactTimeFixture(writer(), fixtureMethod("$EXACT_TIME_CLASS->A04($SUMMARY)Ljava/lang/String;",
                WRITER_BODY, 9, WRITER_FLAGS)),
            "a static writer" to exactTimeFixture(fixtureMethod(SYNTHETIC_EXACT_TIME,
                WRITER_BODY.replace("p0", "v7").replace("p1", "v8"), 9, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
        )) assertEquals(emptyList(), findExactTime(fixture).map { it.hookId() }, case)
        // The formatter's text lands on the time's own register, so the time is gone by the time the hook would run.
        val tight = writer(WRITER_BODY.swapOnce("move-result-object v6\n", "move-result-object v4\nmove-object v6, v4\n"))
        assertEquals(listOf(SYNTHETIC_EXACT_TIME), findExactTime(exactTimeFixture(tight)).map { it.hookId() })
        val before = tight.code()
        assertFailsWith<PatchException> { injectControl("exact_time", mapOf(EXACT_TIME to listOf(tight))) }
        assertEquals(before, tight.code())
    }

    @Tag("native") @Test fun everySupportedBuildSendsTheChatListTimeThroughTheExtension() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val writers = findExactTime(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(EXACT_TIME), writers.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(writers.single())
            val before = method.code()
            val landings = method.landings()
            val site = method.validateExactTime().call
            injectControl("exact_time", mapOf(EXACT_TIME to listOf(method)))
            assertTimeHook(method, before, landings, site, code)
        }
    }
}
