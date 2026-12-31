package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

/** MailboxSendBinder's dispatcher, as Redex names it on 348119500. */
internal const val SYNTHETIC_SEND_DISPATCH = "LX/AP2;->invoke(Ljava/lang/Object;)Ljava/lang/Object;"
/** The SDK binders' send, on their interface, as 348119500 names it. */
private const val BINDER_SEND = "LX/BRV;->GEp($FB_USER_SESSION${THREAD_KEY_TYPE}LX/5QZ;LX/SYp;Ljava/lang/String;Ljava/lang/String;Z)V"

/**
 * The dispatcher cut down to what the hook reads: its log line, the eight registers it stages and the binder's send
 * over them, in 348119500's registers. Messenger's branch lands on the staging before the send.
 */
private fun body(
    tag: String = SEND_DISPATCH_TAG,
    sends: Int = 1,
    landsOnSend: Boolean = false,
) = buildString {
    appendLine("const-string v0, \"$tag\"")
    for (register in 12..19) appendLine("const/16 v$register, 0x0")
    appendLine("const/4 v1, 0x0")
    appendLine("if-eqz v1, :${if (landsOnSend) "send" else "stage"}")
    appendLine("const/4 v2, 0x0")
    appendLine(":stage")
    appendLine("move-object/from16 v17, v0")
    appendLine(":send")
    repeat(sends) { appendLine("invoke-interface/range {v12 .. v19}, $BINDER_SEND") }
    appendLine("const/4 v0, 0x0")
    append("return-object v0")
}

private fun dispatcher(body: String = body(), id: String = SYNTHETIC_SEND_DISPATCH) = fixtureMethod(id, body, 26)

private fun classes(vararg methods: MutableMethod): List<MutableClass> =
    methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) }

/** The dispatcher's class, for the complete discovery fixture. */
internal fun messageLogSentFixture(): List<MutableClass> = classes(dispatcher())

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

class MessageLogSentTest {
    @BeforeTest @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theDispatcherIsFoundByItsLogLineAndTheBinderSend() {
        assertEquals(listOf(SYNTHETIC_SEND_DISPATCH), findMessageLogSent(messageLogSentFixture()).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_SEND_DISPATCH), findControls(messageLogSentFixture()).getValue(MESSAGE_LOG_SENT).map { it.hookId() })
        assertEquals(setOf(SYNTHETIC_SEND_DISPATCH), SYNTHETIC_PROFILE.hooks.getValue(MESSAGE_LOG_SENT))
        assertEquals(true, MESSAGE_LOG_SENT in controlHooks.getValue("message_log"))
        val site = dispatcher().binderSendSite()!!
        assertEquals(listOf(13, 12), listOf(site.at, site.first))
    }

    @Test fun theSendsOwnRegistersGoToTheExtensionRightBeforeIt() {
        val method = dispatcher()
        val before = method.code()
        injectControl("message_log", mapOf(MESSAGE_LOG_SENT to listOf(method)))
        val after = method.code()
        assertEquals(before.size + 1, after.size)
        val at = after.indexOfFirst { it.ref() == MESSAGE_LOG_SENT_CALL }
        assertEquals(Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
        assertEquals(listOf(12, 8), (after[at] as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
        assertEquals(BINDER_SEND, after[at + 1].ref())
        assertEquals(before.map { it.opcode }, (after.take(at) + after.drop(at + 1)).map { it.opcode })
        // Messenger's branch still lands on its staging move, which runs before the hook.
        val branch = method.implementation!!.instructions.first { it.opcode == Opcode.IF_EQZ } as BuilderOffsetInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, branch.target.location.instruction!!.opcode)
        assertEquals(at - 1, branch.target.location.index)
    }

    @Test fun injectingTwiceChangesNothingMore() {
        val method = dispatcher()
        method.injectMessageLogSent()
        val once = method.code().map { it.opcode to it.ref() }
        injectControl("message_log", mapOf(MESSAGE_LOG_SENT to listOf(method)))
        assertEquals(once, method.code().map { it.opcode to it.ref() })
    }

    @Test fun aDispatcherOfAnotherShapeIsRefusedBeforeAnyEdit() {
        val shapes = mapOf(
            "a branch landing on the send" to dispatcher(body(landsOnSend = true)),
            "two sends" to dispatcher(body(sends = 2)),
        )
        for ((why, method) in shapes) {
            assertNull(method.binderSendSite(), why)
            assertEquals(emptyList(), findMessageLogSent(classes(method)), why)
            val before = method.code()
            assertFailsWith<PatchException>(why) { injectControl("message_log", mapOf(MESSAGE_LOG_SENT to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
        assertEquals(emptyList(), findMessageLogSent(classes(dispatcher(body(tag = "MailboxSendBinder")))))
        val other = dispatcher(id = SYNTHETIC_SEND_DISPATCH.replace("LX/AP2;", "LX/AP3;"))
        assertEquals(emptyList(), findMessageLogSent(classes(dispatcher(), other)))
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheDispatcher() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findMessageLogSent(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG_SENT), found.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(found.single())
            val site = method.validateMessageLogSent()
            method.injectMessageLogSent()
            val after = method.code()
            assertEquals(1, after.count { it.ref() == MESSAGE_LOG_SENT_CALL }, code)
            val at = after.indexOfFirst { it.ref() == MESSAGE_LOG_SENT_CALL }
            assertEquals(site.first, (after[at] as RegisterRangeInstruction).startRegister, code)
            assertEquals(Opcode.INVOKE_INTERFACE_RANGE, after[at + 1].opcode, code)
            assertEquals(site.first, (after[at + 1] as RegisterRangeInstruction).startRegister, code)
        }
    }
}
