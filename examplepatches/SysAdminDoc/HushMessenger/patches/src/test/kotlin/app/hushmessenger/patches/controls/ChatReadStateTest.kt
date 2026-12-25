package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val STREAM = "LX/5ot;"
private const val BUILDER = "LX/5oU;"
internal const val SYNTHETIC_CHAT_READ_STATE = "$STREAM-><init>($BUILDER)V"

/** The list's toString as 591 writes it around the read point: its label, then the long it prints. */
private val PRINTER_BODY = """
    new-instance v1, Ljava/lang/StringBuilder;
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
    const-string v0, "$READ_WATERMARK_MARK"
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    iget-wide v2, v4, LX/5ot;->A01:J
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    const-string v0, ", latestLastReadWatermarkTimeStampMs="
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    iget-wide v2, v4, LX/5ot;->A02:J
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    return-object v0
""".trimIndent()

/** 591's builder constructor cut down to the two read points it copies (four registers, so p0 is v2). */
private val CONSTRUCTOR_BODY = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iget-wide v0, p1, LX/5oU;->A02:J
    iput-wide v0, p0, LX/5ot;->A02:J
    iget-wide v0, p1, LX/5oU;->A01:J
    iput-wide v0, p0, LX/5ot;->A01:J
    return-void
""".trimIndent()

private fun constructor(body: String = CONSTRUCTOR_BODY) =
    fixtureMethod(SYNTHETIC_CHAT_READ_STATE, body, 4, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)

private fun longField(owner: String, name: String) = ImmutableField(owner, name, "J", AccessFlags.PUBLIC.value, null, null, null)

internal fun chatReadStateFixture(init: MutableMethod = constructor(), printer: String = PRINTER_BODY): List<MutableClass> = listOf(
    fixtureClass(STREAM, listOf(init, fixtureMethod("$STREAM->toString()Ljava/lang/String;", printer, 5)),
        extraFields = listOf(longField(STREAM, "A01"), longField(STREAM, "A02"))),
    fixtureClass(BUILDER, extraFields = listOf(longField(BUILDER, "A01"), longField(BUILDER, "A02"))),
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

/** The read point goes out right before the one return-void, from this's own field, and the stock code is all kept. */
private fun assertReadHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    val end = after.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
    val read = after[end - 2]
    assertEquals(Opcode.IGET_WIDE, read.opcode, label)
    assertEquals(chatReadField, (read as ReferenceInstruction).reference.toString(), label)
    assertEquals(0, (read as TwoRegisterInstruction).registerA, label)
    assertEquals(Opcode.INVOKE_STATIC, after[end - 1].opcode, label)
    assertEquals(CHAT_READ_HELPER, (after[end - 1] as ReferenceInstruction).reference.toString(), label)
    assertEquals(before.size + 2, after.size, label)
    assertEquals(before.map { it.opcode }, after.filterIndexed { i, _ -> i != end - 2 && i != end - 1 }.map { it.opcode }, label)
}

class ChatReadStateTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theListHandsOverTheReadPointItPrintsBeforeItReturns() {
        assertEquals(listOf(SYNTHETIC_CHAT_READ_STATE), findControls(chatReadStateFixture()).getValue(CHAT_READ_STATE).map { it.hookId() })
        assertEquals("$STREAM->A01:J", chatReadField)
        // A branch onto the return has to go through the hand-over as well.
        val branching = constructor(CONSTRUCTOR_BODY.replace("iget-wide v0, p1, LX/5oU;->A01:J\n",
            "iget-wide v0, p1, LX/5oU;->A01:J\nif-eqz v3, :end\n").replace("return-void", ":end\nreturn-void"))
        findChatReadState(chatReadStateFixture(init = branching))
        val before = branching.code()
        injectControl("chat_jump", mapOf(CHAT_READ_STATE to listOf(branching)))
        assertReadHook(branching, before, "branching")
        val after = branching.code()
        val skip = after.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertEquals(after.indexOfFirst { it.opcode == Opcode.IGET_WIDE && (it as ReferenceInstruction).reference.toString() == chatReadField },
            (after[skip] as BuilderOffsetInstruction).target.location.index)
    }

    @Test fun aChangedListIsNotTakenAndAConstructorWithoutRoomIsRefusedBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "the toString prints something else after the label" to chatReadStateFixture(printer = PRINTER_BODY.replace(
                "iget-wide v2, v4, LX/5ot;->A01:J\n", "iget-wide v2, v4, LX/5oU;->A01:J\n")),
            "no constructor fills the read point" to chatReadStateFixture(init = constructor(CONSTRUCTOR_BODY.replace(
                "iput-wide v0, p0, LX/5ot;->A01:J\n", ""))),
        )) {
            assertEquals(emptyList(), findChatReadState(fixture).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(fixture).getValue(CHAT_READ_STATE), case)
        }
        // With this at v1 there's no pair below it for the long, so the patch stops first.
        val tight = fixtureMethod(SYNTHETIC_CHAT_READ_STATE, CONSTRUCTOR_BODY, 3, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)
        assertEquals(listOf(SYNTHETIC_CHAT_READ_STATE), findControls(chatReadStateFixture(init = tight)).getValue(CHAT_READ_STATE).map { it.hookId() })
        val before = tight.code()
        findChatReadState(chatReadStateFixture(init = tight))
        assertFailsWith<PatchException> { injectControl("chat_jump", mapOf(CHAT_READ_STATE to listOf(tight))) }
        assertEquals(before, tight.code())
    }

    @Tag("native") @Test fun everySupportedBuildHandsOverTheReadPoint() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findChatReadState(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(CHAT_READ_STATE), hooks.map { it.hookId() }.toSet(), code)
            val methods = hooks.map { MutableMethod(it) }
            val before = methods.map { it.code() }
            injectControl("chat_jump", mapOf(CHAT_READ_STATE to methods))
            methods.forEachIndexed { i, method -> assertReadHook(method, before[i], "$code ${method.hookId()}") }
        }
    }
}
