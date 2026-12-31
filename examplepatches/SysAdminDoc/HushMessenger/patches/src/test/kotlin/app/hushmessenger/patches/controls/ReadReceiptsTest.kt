package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val SEEN_HANDLER = "LX/4lQ;"
internal const val SYNTHETIC_CHAT_SEEN = "$SEEN_HANDLER->A00($FB_USER_SESSION${SEEN_HANDLER}Ljava/lang/String;)V"
internal const val SYNTHETIC_SEND_EVENT = "LX/Send;->A01(${FB_USER_SESSION}LX/A;LX/B;LX/Capabilities;LX/Dispatch;LX/C;LX/D;LX/ThreadProvider;LX/E;LX/F;LX/G;${SEND_MESSAGE_EVENT}LX/Map;LX/H;Ljava/lang/String;)V"
private val STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
private val FINAL = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
private val SEEN_BODY = "const-string v0, \"$CHAT_SEEN_JOB\"\nconst-string v1, \"$CHAT_SEEN_TRACE\"\nreturn-void"
private const val DISPATCH = "LX/Dispatch;->send(${FB_USER_SESSION}LX/Enum;LX/Message;Ljava/lang/String;Ljava/lang/String;)V"

/** A copy at the width its registers need, the way Messenger writes them. */
private fun copy(to: Int, from: Int) = if (to < 16 && from < 16) "move-object v$to, v$from" else "move-object/from16 v$to, v$from"

/**
 * Keep the native instruction positions while omitting unrelated composer logic. The default is 591's body, where one
 * of Messenger's own branches lands on the composer's staging, the first String is staged after the account, the
 * Meta AI path reuses the thread's register for a String just before the dispatch, and that register is read again after it.
 */
private fun sendBody(changes: Map<Int, String> = emptyMap(), shape: ReplyReadShape = REPLY_READ_SHAPE, size: Int = shape.sizes.max()): String {
    val c = MutableList(size) { "nop" }
    val n = shape.nullThread
    val d = shape.dispatch
    val s = d - shape.stage
    val first = shape.dispatchStart
    mapOf(
        1 to "const-string v0, \"AdapterSender\"", 2 to "const-string v0, \"meta_ai_invocation\"",
        shape.event to "move-object/from16 v${shape.eventReg}, p11", shape.composer to "move-object/from16 v${shape.composerReg}, p4",
        shape.session to "move-object/from16 v${shape.sessionReg}, p0",
        n to "const/16 v${shape.nullReg}, 0x0", n + 1 to "if-eqz p7, :null_thread",
        n + 2 to "invoke-interface/range {p7 .. p7}, LX/ThreadProvider;->thread()$THREAD_KEY_TYPE", n + 3 to "move-result-object v${shape.threadReg}",
        n + 4 to ":thread_ready\nnop", n + 5 to "goto/16 :send_stage", shape.absent - 1 to "goto :thread_ready",
        shape.absent to ":null_thread\n${copy(shape.threadReg, shape.nullReg)}", shape.absent + 1 to "goto :thread_ready",
        s - 3 to ":send_stage\nnop", s - 1 to "if-eqz v0, :staging", s to ":staging\n${copy(first, shape.composerReg)}",
        s + 1 to copy(first + 1, shape.sessionReg), s + 3 to copy(first + 4, shape.stringReg),
        d - 1 to "const-string v${shape.threadReg}, \"messenger_inbox:meta_ai_invocation\"",
        d to "invoke-interface/range {v$first .. v${first + 5}}, $DISPATCH", d + 1 to "if-eqz v${shape.threadReg}, :sent",
        d + 2 to "invoke-static {v${shape.threadReg}}, LX/H;->use(Ljava/lang/Object;)V", d + 33 to ":sent\nreturn-void",
        size - 1 to "return-void",
    ).plus(changes).forEach { (i, value) -> c[i] = value }
    return c.joinToString("\n")
}
private fun seen(body: String = SEEN_BODY, registers: Int = 9) = fixtureMethod(SYNTHETIC_CHAT_SEEN, body, registers, STATIC)
private fun send(changes: Map<Int, String> = emptyMap(), shape: ReplyReadShape = REPLY_READ_SHAPE) =
    fixtureMethod(SYNTHETIC_SEND_EVENT, sendBody(changes, shape), shape.registers, STATIC)
private fun Method.code() = implementation!!.instructions.map { ImmutableInstruction.of(it) }
private fun assertStockCode(before: List<Instruction>, after: List<Instruction>, inserted: Set<Int>, label: String) {
    val positions = after.indices.filter { it !in inserted }
    // Smali widens a short goto when insertion pushes its existing destination beyond the encoded distance.
    fun opcode(i: Instruction) = if (i.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) Opcode.GOTO else i.opcode
    assertEquals(before.map(::opcode), positions.map { opcode(after[it]) }, label)
    before.indices.forEach { i ->
        if (before[i] is OffsetInstruction) assertEquals(before.branchTarget(i), positions.indexOf(after.branchTarget(positions[i])), label)
        if (before[i] is ReferenceInstruction) assertEquals((before[i] as ReferenceInstruction).reference.toString(), (after[positions[i]] as ReferenceInstruction).reference.toString(), label)
    }
}
private fun field(owner: String, name: String, type: String, flags: Int = FINAL) = ImmutableField(owner, name, type, flags, null, null, null)

private const val DELIVERY_OWNER = "LX/Deliver;"
private const val DELIVERY_HOLDER = "LX/Hold;"
private const val DELIVERY_BATCH = "LX/Batch;"
internal const val SYNTHETIC_DELIVERY =
    "$DELIVERY_OWNER->A02(${FB_USER_SESSION}LX/Payload;Lcom/google/common/base/Optional;Ljava/lang/String;)V"

/**
 * 587's sender in miniature: the three literals it is found by, then the lock, the drain of whatever was waiting,
 * the holder cleared with a proven zero, the lock released and the empty-batch return.
 */
private fun deliveryBody(changes: Map<Int, String> = emptyMap()): String {
    val c = MutableList(15) { "nop" }
    mapOf(
        0 to "const-string v1, \"$DELIVERY_RECEIPT_TAG\"", 1 to "const-string v1, \"$DELIVERY_RECEIPT_OP\"",
        2 to "const-string v1, \"$DELIVERY_RECEIPT_TOPIC\"", 3 to "iget-object v2, p0, $DELIVERY_OWNER->A01:$DELIVERY_HOLDER",
        4 to "monitor-enter v2", 5 to "const/4 v4, 0x0", 6 to "iget-object v5, v2, $DELIVERY_HOLDER->A00:$DELIVERY_BATCH",
        7 to "invoke-static {v5, v5}, $DELIVERY_HOLDER->A00($DELIVERY_BATCH$DELIVERY_BATCH)$DELIVERY_BATCH",
        8 to "move-result-object v3", 9 to "iput-object v4, v2, $DELIVERY_HOLDER->A00:$DELIVERY_BATCH",
        10 to "monitor-exit v2", 11 to "if-eqz v3, :empty_batch", 12 to "invoke-virtual {v3}, $DELIVERY_BATCH->send()V",
        13 to "return-void", 14 to ":empty_batch\nreturn-void",
    ).plus(changes).forEach { (i, value) -> c[i] = value }
    return c.joinToString("\n")
}
private fun delivery(changes: Map<Int, String> = emptyMap(), registers: Int = 11) =
    fixtureMethod(SYNTHETIC_DELIVERY, deliveryBody(changes), registers)

internal fun readReceiptsFixture(seenMethod: MutableMethod = seen(), sendMethod: MutableMethod = send(),
    deliveryMethod: MutableMethod = delivery()): List<MutableClass> = listOf(
    fixtureClass(DELIVERY_OWNER, listOf(deliveryMethod)),
    fixtureClass(SEEN_HANDLER, listOf(seenMethod, fixtureMethod("$SEEN_HANDLER-><init>($FB_USER_SESSION$THREAD_KEY_TYPE)V", """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p2, p0, $SEEN_HANDLER->A04:$THREAD_KEY_TYPE
        return-void
    """.trimIndent(), 4, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)), extraFields = listOf(field(SEEN_HANDLER, "A04", THREAD_KEY_TYPE))),
    fixtureClass(sendMethod.definingClass, listOf(sendMethod)),
    fixtureClass(THREAD_KEY_TYPE, listOf(fixtureMethod("$THREAD_KEY_TYPE->equals(Ljava/lang/Object;)Z", "iget v0, p0, $THREAD_KEY_TYPE->key:I\nreturn v0", 3)),
        extraFields = listOf(field(THREAD_KEY_TYPE, "key", "I")), flags = FINAL),
    fixtureClass("LX/AX0;", listOf(fixtureMethod("LX/AX0;->run()V", "return-void")), "ReadThreadManager\$1"),
)

class ReadReceiptsTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE; readReceiptThreadFields = emptyMap(); activeStringTables = emptyMap() }

    @Test fun discoveryFindsTheTypedSendPathAndLeavesTheReadManagerAlone() {
        val classes = readReceiptsFixture() + reactionFixture()
        activeStringTables = redexStringTables(classes)
        val hooks = findControls(classes)
        assertEquals(listOf(SYNTHETIC_CHAT_SEEN), hooks.getValue(HIDE_READ_RECEIPTS).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_SEND_EVENT), hooks.getValue(REPLY_READ).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_DELIVERY), hooks.getValue(DELIVERY_RECEIPT).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_REACTION, SYNTHETIC_REACTION_V2), hooks.getValue(REACTION_READ).map { it.hookId() })
        validateControls(hooks, setOf(HIDE_READ_RECEIPTS, REPLY_READ, DELIVERY_RECEIPT, REACTION_READ))
        assertTrue(hooks.values.flatten().none { it.definingClass == "LX/AX0;" })
    }

    @Test fun eventConstructionDoesNotCountAsSending() {
        val ctor = fixtureMethod("$SEND_MESSAGE_EVENT-><init>(LX/Enum;LX/Payload;Ljava/lang/String;Ljava/lang/String;Z)V", "return-void", 6)
        assertTrue(findReplyRead(listOf(fixtureClass(SEND_MESSAGE_EVENT, listOf(ctor)))).isEmpty())
    }

    @Test fun seenReceivesTheTypedAccountAndHandlerThreadBeforeAnyStockWork() {
        val method = seen()
        findControls(readReceiptsFixture(seenMethod = method))
        val before = method.code()
        method.injectChatSeen()
        val c = method.code()
        assertEquals("$SEEN_HANDLER->A04:$THREAD_KEY_TYPE", (c[0] as ReferenceInstruction).reference.toString())
        assertEquals("$SETTINGS->hideChatSeen(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z", (c[1] as ReferenceInstruction).reference.toString())
        // The account, the chat, then the handler and message id the Mark as read button replays.
        assertEquals(listOf(method.parameterRegister(0), 0, method.parameterRegister(1), method.parameterRegister(2)),
            (c[1] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF) })
        assertEquals(5, c.branchTarget(3))
        assertStockCode(before, c, (0..4).toSet(), "seen handler")
    }

    @Test fun replyIsRecordedOnlyAfterDispatchWithTheThreadParkedInItsProvider() {
        val n = REPLY_READ_SHAPE.nullThread
        val d = REPLY_READ_SHAPE.dispatch
        val absent = REPLY_READ_SHAPE.absent
        val provider = send().parameterRegister(7)
        val method = send()
        val before = method.code()
        assertEquals(Opcode.INVOKE_INTERFACE_RANGE, before[n + 2].opcode)
        assertEquals("LX/ThreadProvider;->thread()$THREAD_KEY_TYPE", (before[n + 2] as ReferenceInstruction).reference.toString())
        assertEquals(method.parameterRegister(7), (before[n + 2] as RegisterRangeInstruction).startRegister)
        assertEquals(1, (before[n + 2] as RegisterRangeInstruction).registerCount)
        assertEquals(method.parameterTypes[7], ((before[n + 2] as ReferenceInstruction).reference as MethodReference).definingClass)
        assertEquals(emptyList(), ((before[n + 2] as ReferenceInstruction).reference as MethodReference).parameterTypes)
        assertEquals(THREAD_KEY_TYPE, ((before[n + 2] as ReferenceInstruction).reference as MethodReference).returnType)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, before[n + 3].opcode)
        assertEquals(REPLY_READ_SHAPE.threadReg, (before[n + 3] as OneRegisterInstruction).registerA)
        assertEquals(n + 4, before.branchTarget(absent + 1))
        val seam = method.validateReplyRead()
        assertEquals(d, seam.dispatch)
        assertEquals(0, seam.scratch)
        method.injectReplyRead()
        val c = method.code()
        // The thread goes into the provider's register on the getter's path; the null path joins past it, already null there.
        assertEquals(Opcode.MOVE_OBJECT_FROM16, c[n + 4].opcode)
        assertEquals(listOf(provider, REPLY_READ_SHAPE.threadReg), (c[n + 4] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals(n + 5, c.branchTarget(absent + 2))
        assertEquals(DISPATCH, (c[d + 1] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(0, provider), (c[d + 2] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        val note = c[d + 3]
        assertEquals("$SETTINGS->noteMessageSent(Ljava/lang/Object;Ljava/lang/Object;)V", (note as ReferenceInstruction).reference.toString())
        // The account the dispatch was handed, then the chat it went to.
        assertEquals(2, (note as FiveRegisterInstruction).registerCount)
        assertEquals(listOf(REPLY_READ_SHAPE.sessionReg, 0), listOf(note.registerC, note.registerD))
        assertStockCode(before, c, setOf(n + 4, d + 2, d + 3), "send dispatcher")
    }

    /**
     * 590's dispatcher was 440 instructions in a 39-register frame, 589's 537 in 42 and 587's 398 in 36 (587 staged the
     * account over its thread, v12, just before the dispatch). None is patched, and nor is 591's body with its provider
     * used again.
     */
    @Test fun olderDispatchersOrABodyOfAnotherSizeAreRefused() {
        val shape587 = ReplyReadShape(sizes = setOf(398), registers = 36, event = 4, eventReg = 7, composer = 10, composerReg = 20, session = 20,
            sessionReg = 10, nullThread = 26, nullReg = 5, threadReg = 12, absent = 71, dispatch = 238, dispatchStart = 11, stage = 5, stringReg = 18)
        val shape589 = ReplyReadShape(sizes = setOf(537), registers = 42, event = 4, eventReg = 5, composer = 10, composerReg = 26, session = 20,
            sessionReg = 4, nullThread = 27, nullReg = 18, threadReg = 2, absent = 153, dispatch = 342, dispatchStart = 12, stage = 5, stringReg = 23)
        val shape590 = ReplyReadShape(sizes = setOf(440), registers = 39, event = 4, eventReg = 3, composer = 10, composerReg = 23, session = 20,
            sessionReg = 6, nullThread = 26, nullReg = 18, threadReg = 8, absent = 85, dispatch = 266, dispatchStart = 12, stage = 3, stringReg = 22)
        val registers = REPLY_READ_SHAPE.registers
        val d = REPLY_READ_SHAPE.dispatch
        for ((label, method) in listOf(
            "590 send dispatcher" to send(shape = shape590),
            "587 send dispatcher" to send(shape = shape587),
            "589 send dispatcher" to send(shape = shape589),
            "589's frame size" to fixtureMethod(SYNTHETIC_SEND_EVENT, sendBody(), 42, STATIC),
            "one more instruction" to fixtureMethod(SYNTHETIC_SEND_EVENT, sendBody() + "\nnop", registers, STATIC),
            "589's size" to fixtureMethod(SYNTHETIC_SEND_EVENT, sendBody(size = 537), registers, STATIC),
            "the provider read again" to send(mapOf(d - 1 to "move-object/from16 v0, p7")),
            "the provider overwritten" to send(mapOf(d - 1 to "move-object/from16 p7, v0")),
            "the String from another register" to send(mapOf(d - REPLY_READ_SHAPE.stage + 3 to "move-object/from16 v16, v19")),
        )) {
            val before = method.code()
            assertFailsWith<PatchException>(label) { method.injectReplyRead() }
            assertStockCode(before, method.code(), emptySet(), label)
        }
    }

    @Test fun changedIdentityFlowRefusesBothHooksBeforeAnyEdit() {
        val n = REPLY_READ_SHAPE.nullThread
        val d = REPLY_READ_SHAPE.dispatch
        val before = d - REPLY_READ_SHAPE.stage - 3
        val account = REPLY_READ_SHAPE.sessionReg
        val mutations = mapOf(
            "wrong account" to mapOf(REPLY_READ_SHAPE.session to "move-object/from16 v$account, p1"),
            "changed provider" to mapOf(n + 2 to "invoke-interface/range {p7 .. p7}, LX/Other;->thread()$THREAD_KEY_TYPE"),
            "wrong thread type" to mapOf(n + 2 to "invoke-interface/range {p7 .. p7}, LX/ThreadProvider;->thread()Ljava/lang/Object;"),
            "null path keeps another register" to mapOf(REPLY_READ_SHAPE.absent to ":null_thread\nmove-object/from16 v9, v${REPLY_READ_SHAPE.nullReg}"),
            "provider kept past its getter" to mapOf(before to ":send_stage\nmove-object/from16 v0, p7"),
            "account overwritten after it was staged" to mapOf(d - 1 to "const/4 v$account, 0x0"),
            "branch into send" to mapOf(before to ":send_stage\ngoto :bad_send", d to ":bad_send\ninvoke-interface/range {v12 .. v17}, $DISPATCH"),
            "branch past the staging" to mapOf(before to ":send_stage\nif-eqz v0, :late", d - 1 to ":late\nnop"),
        )
        for ((case, changes) in mutations) {
            val good = seen()
            val bad = send(changes)
            val hooks = findControls(readReceiptsFixture(good, bad)).mapValues { (_, methods) -> methods.map { it as MutableMethod } }
            val stock = listOf(good.code(), bad.code())
            assertFailsWith<PatchException>(case) { injectControl(HIDE_READ_RECEIPTS, hooks) }
            assertStockCode(stock[0], good.code(), emptySet(), case)
            assertStockCode(stock[1], bad.code(), emptySet(), case)
        }
    }

    @Test fun missingImmutableThreadContractOrCrampedRegistersRefuseSeen() {
        val fixture = readReceiptsFixture()
        findControls(fixture.filter { it.type != THREAD_KEY_TYPE })
        assertFailsWith<PatchException> { seen().validateChatSeen() }
        findControls(fixture)
        assertFailsWith<PatchException> { seen(SEEN_BODY.replace("v1", "v0"), 3).validateChatSeen() }
        val thread = fixture.single { it.type == THREAD_KEY_TYPE }
        val mutableKey = fixtureClass(THREAD_KEY_TYPE, thread.methods.toList(), extraFields = listOf(field(THREAD_KEY_TYPE, "key", "I", AccessFlags.PUBLIC.value)), flags = FINAL)
        findControls(fixture.filter { it.type != THREAD_KEY_TYPE } + mutableKey)
        assertFailsWith<PatchException> { seen().validateChatSeen() }
    }

    @Test fun hideTheKeyboardSharesTheReplyHookAndAddsNothingOfItsOwn() {
        assertEquals(setOf(CHAT_JUMP, REPLY_READ), controlHooks.getValue("hide_keyboard_on_send"))
        assertEquals(setOf(CHAT_JUMP), controlHooks.getValue("thick_cursor"))
        for (order in listOf(listOf(HIDE_READ_RECEIPTS, "hide_keyboard_on_send"), listOf("hide_keyboard_on_send", HIDE_READ_RECEIPTS))) {
            val method = send()
            val before = method.code()
            assertEquals(false, method.replyReadHooked())
            // Either control can come first; whichever comes second finds the hook in place and passes its checks.
            for (key in order) injectControl(key, mapOf(REPLY_READ to listOf(method)))
            val after = method.code()
            assertEquals(true, method.replyReadHooked(), order.toString())
            assertEquals(before.size + 3, after.size, order.toString())
            assertEquals(1, after.count { (it as? ReferenceInstruction)?.reference?.toString() == MESSAGE_SENT_CALL }, order.toString())
        }
    }

    @Test fun theNewCallbackCannotExtendANativeTryOverTheDispatch() {
        val method = send(mapOf(300 to "move-exception v3", 301 to "invoke-static {v0}, LX/H;->use(Ljava/lang/String;)V", 302 to "throw v3"))
        val d = REPLY_READ_SHAPE.dispatch
        method.implementation!!.apply { addCatch(newLabelForIndex(d), newLabelForIndex(d + 1), newLabelForIndex(300)) }
        val before = method.code()
        val failure = assertFailsWith<PatchException> { method.injectReplyRead() }
        assertTrue(failure.message!!.contains("unprotected send seam"))
        assertStockCode(before, method.code(), emptySet(), "callback catch")
    }

    @Test fun deliveredIsHeldBackOnlyOnceTheBatchHasLeftItsHolder() {
        val method = delivery()
        val before = method.code()
        val at = method.validateDeliveryReceipt()
        assertEquals(12, at)
        method.injectDeliveryReceipt()
        val c = method.code()
        assertEquals("$SETTINGS->hideDeliveryReceipts()Z", (c[at] as ReferenceInstruction).reference.toString())
        assertEquals(Opcode.MOVE_RESULT, c[at + 1].opcode)
        assertEquals(Opcode.RETURN_VOID, c[at + 3].opcode)
        // Off means the stock send, which insertion pushed to at + 4.
        assertEquals(at + 4, c.branchTarget(at + 2))
        assertStockCode(before, c, (at..at + 3).toSet(), "delivery sender")
    }

    /**
     * A failed send puts the batch back, through the same merge the drain uses. The holder it clears is the one it
     * just filled and nothing gates on what came back, so the drain is still the only seam.
     */
    @Test fun theRequeueAfterAFailedSendIsNotTakenForTheDrain() {
        val requeue = """
            monitor-enter v2
            iget-object v5, v2, $DELIVERY_HOLDER->A00:$DELIVERY_BATCH
            invoke-static {v5, v3}, $DELIVERY_HOLDER->A00($DELIVERY_BATCH$DELIVERY_BATCH)$DELIVERY_BATCH
            move-result-object v5
            iput-object v5, v2, $DELIVERY_HOLDER->A00:$DELIVERY_BATCH
            monitor-exit v2
            return-void
        """.trimIndent()
        val method = delivery(mapOf(13 to requeue))
        val before = method.code()
        val at = method.validateDeliveryReceipt()

        assertEquals(12, at)
        method.injectDeliveryReceipt()
        assertStockCode(before, method.code(), (at..at + 3).toSet(), "requeue")
    }

    /** The batch has to come out of the holder under the lock, with nothing left behind and nothing else reaching the send. */
    @Test fun aChangedBatchSeamRefusesDeliveredBeforeAnyEdit() {
        val cases = mapOf(
            "the batch payload moved out" to delivery(mapOf(2 to "const-string v1, \"/t_other\"")),
            "no empty-batch return" to delivery(mapOf(11 to "if-eqz v5, :empty_batch")),
            "the batch holder isn't cleared" to delivery(mapOf(5 to "const/4 v4, 0x1")),
            "a jump lands on the empty-batch exit" to delivery(mapOf(
                12 to ":again\ninvoke-virtual {v3}, $DELIVERY_BATCH->send()V",
                14 to ":empty_batch\nif-eqz v3, :again\nreturn-void")),
            "the empty-batch branch stopped being a bare return" to delivery(mapOf(14 to ":empty_batch\nnop\nreturn-void")),
        )
        for ((label, method) in cases) {
            val before = method.code()
            val failure = assertFailsWith<PatchException>(label) { method.injectDeliveryReceipt() }
            assertTrue(failure.message!!.contains(label), "$label: ${failure.message}")
            assertStockCode(before, method.code(), emptySet(), label)
        }
        assertTrue(findDeliveryReceipt(listOf(fixtureClass(DELIVERY_OWNER, listOf(cases.getValue("the batch payload moved out"))))).isEmpty())
    }

    /** Insertion would stretch a try that ended at the send over the new call, and its handler releases the lock. */
    @Test fun anEmptyCheckInsideTheLockedTryRefusesDelivered() {
        val method = delivery(mapOf(14 to ":empty_batch\nreturn-void\nmove-exception v0\nmonitor-exit v2\nthrow v0"))
        method.implementation!!.apply { addCatch(newLabelForIndex(4), newLabelForIndex(12), newLabelForIndex(15)) }
        val before = method.code()
        val failure = assertFailsWith<PatchException> { method.injectDeliveryReceipt() }
        assertTrue(failure.message!!.contains("the empty check sits inside a try"), failure.message)
        assertStockCode(before, method.code(), emptySet(), "locked try")
    }

    @Tag("native") @Test fun everySupportedBuildHasTheSameTypedContractAndPreservesStockInstructions() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            readReceiptThreadFields = resolveReadReceiptThreadFields(classes)
            val seens = findChatSeen(classes)
            val sends = findReplyRead(classes)
            val deliveries = findDeliveryReceipt(classes)
            assertEquals(activeProfile.hooks.getValue(HIDE_READ_RECEIPTS), seens.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(REPLY_READ), sends.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(DELIVERY_RECEIPT), deliveries.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(HIDE_READ_RECEIPTS to seens, REPLY_READ to sends, DELIVERY_RECEIPT to deliveries),
                setOf(HIDE_READ_RECEIPTS, REPLY_READ, DELIVERY_RECEIPT))
            val seen = MutableMethod(seens.single())
            val seenBefore = seen.code().map { it.opcode }
            seen.injectChatSeen()
            assertEquals(seenBefore, seen.code().drop(5).map { it.opcode }, code)
            val send = MutableMethod(sends.single())
            val sendBefore = send.code()
            val seam = send.validateReplyRead()
            val d = seam.dispatch
            val n = REPLY_READ_SHAPE.nullThread
            send.injectReplyRead()
            // 590 reuses the thread's register before the dispatch, so the thread rides in the provider's register from the getter on.
            val sent = send.code()
            assertEquals(listOf(send.parameterRegister(7), REPLY_READ_SHAPE.threadReg),
                (sent[n + 4] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, code)
            assertEquals("$SETTINGS->noteMessageSent(Ljava/lang/Object;Ljava/lang/Object;)V", (sent[d + 3] as ReferenceInstruction).reference.toString(), code)
            assertEquals(listOf(REPLY_READ_SHAPE.sessionReg, seam.scratch),
                listOf((sent[d + 3] as FiveRegisterInstruction).registerC, (sent[d + 3] as FiveRegisterInstruction).registerD), code)
            assertStockCode(sendBefore, sent, setOf(n + 4, d + 2, d + 3), code)
            val delivered = MutableMethod(deliveries.single())
            val deliveredBefore = delivered.code()
            val at = delivered.validateDeliveryReceipt()
            delivered.injectDeliveryReceipt()
            assertStockCode(deliveredBefore, delivered.code(), (at..at + 3).toSet(), code)
            assertTrue(lifecycleDex(listOf(fixtureClass(seen.definingClass, listOf(seen)), fixtureClass(send.definingClass, listOf(send)))).isNotEmpty(), code)
        }
    }
}
