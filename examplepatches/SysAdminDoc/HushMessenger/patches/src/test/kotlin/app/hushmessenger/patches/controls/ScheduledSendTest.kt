package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.io.ByteArrayInputStream
import java.nio.file.Files
import java.nio.file.Path
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val S_REPLY = "LX/SsReply;"
private const val S_SESSIONS = "LX/SsSessions;"
private const val S_READER = "LX/SsReader;"
private const val S_SENDING = "Lcom/google/common/util/concurrent/ListenableFuture;"
private const val S_INTENT = "Landroid/content/Intent;"
private const val S_STRING = "Ljava/lang/String;"
private const val S_REPLY_SEND = "$S_REPLY->A00($S_INTENT$FB_USER_SESSION$S_REPLY$S_STRING${S_STRING}Z)$S_SENDING"
private const val S_SESSION_GET = "$S_SESSIONS->A02()$FB_USER_SESSION"
private const val S_REPLIER_INIT = "$S_REPLY-><init>(Landroid/content/Context;)V"
private const val S_READ = "$S_READER->A00($S_INTENT)$THREAD_KEY_TYPE"
private const val S_PARSE = "$THREAD_KEY_TYPE->A0c($S_STRING)$THREAD_KEY_TYPE"
private const val S_NULL = "const/4 v0, 0x0\nreturn-object v0"
private val S_PUBLIC = AccessFlags.PUBLIC.value
private val S_STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
private val S_CONSTRUCTOR = AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value

// An instance stub needs one more register, for this.
internal fun scheduledSendStub(flags: Int = S_STATIC, body: String = S_NULL) =
    fixtureMethod(SCHEDULED_SEND_TEXT, body, if (AccessFlags.STATIC.isSet(flags)) 3 else 4, flags)
internal fun scheduledSendsStub(flags: Int = S_STATIC, body: String = "const/4 v0, 0x0\nreturn v0") = fixtureMethod(SCHEDULED_SENDS, body, 1, flags)

/** The notification Reply action's service handing the reply to its send, as 588 does: account, helper, text, trigger, flag. */
private fun serviceBody(trigger: String = "const-string v7, \"direct_reply_intent\"", flag: String = "const/4 v8, 0x1") = """
    invoke-static {}, $S_SESSION_GET
    move-result-object v4
    new-instance v5, $S_REPLY
    invoke-direct {v5, p0}, $S_REPLIER_INIT
    move-object/from16 v3, p1
    const/4 v6, 0x0
    $trigger
    $flag
    invoke-static/range {v3 .. v8}, $S_REPLY_SEND
    return-void
""".trimIndent()

/** The reply: reads the chat from the intent, then hands it on. */
private fun replyBody(read: String = S_READ, invoke: String = "invoke-static {v8}") = """
    $invoke, $read
    move-result-object v0
    return-object v0
""".trimIndent()

/** 590 looks the trigger name up in a Redex string table (19d.A00 on 348023523) by a constant key. */
private const val S_TABLE = "LX/19d;->A00(I)$S_STRING"
private val S_TABLES = mapOf(S_TABLE to mapOf(0x1a3 to "direct_reply_intent"))
private const val S_TABLE_TRIGGER = "const/16 v0, 0x1a3\ninvoke-static {v0}, $S_TABLE\nmove-result-object v7"
/** 590's reply reads the chat through an instance method of the object that sends (1mE.A01). */
private const val S_READ_590 = "$S_READER->A01($S_INTENT)$THREAD_KEY_TYPE"

/** 588's 1gr.A00: the chat from the intent's thread key text. */
private fun readerBody(extra: String = SCHEDULED_THREAD_EXTRA) = """
    const-string v0, "$extra"
    invoke-virtual {v2, v0}, $S_INTENT->getStringExtra($S_STRING)$S_STRING
    move-result-object v0
    invoke-static {v0}, $S_PARSE
    move-result-object v0
    return-object v0
""".trimIndent()

/** Every class the scheduled send touches, cut down to what discovery reads. Each argument moves one piece. */
private fun sendClasses(
    service: String = serviceBody(),
    reply: String = replyBody(),
    replySend: String = S_REPLY_SEND,
    replyFlags: Int = S_STATIC,
    replierFlags: Int = S_PUBLIC,
    replierInit: String? = S_REPLIER_INIT,
    reader: String = readerBody(),
    sessionFlags: Int = S_STATIC,
    serviceSend: String = S_REPLY_SEND,
    readId: String = S_READ,
    readerFlags: Int = S_STATIC,
): List<ClassDef> {
    val replyMethods = listOfNotNull(
        fixtureMethod(replySend, if (replySend.endsWith(")V")) "return-void" else reply, 14, replyFlags),
        replierInit?.let { fixtureMethod(it, "return-void", 2, S_CONSTRUCTOR) },
    )
    return listOf(
        fixtureClass(AUTO_REPLY_SERVICE, listOf(fixtureMethod("$AUTO_REPLY_SERVICE->A03($S_INTENT)V",
            service.replace(S_REPLY_SEND, serviceSend), 11, S_PUBLIC))),
        fixtureClass(S_REPLY, replyMethods, flags = replierFlags),
        fixtureClass(S_READER, listOf(fixtureMethod(readId, reader, 3, readerFlags))),
        fixtureClass(THREAD_KEY_TYPE, listOf(fixtureMethod(S_PARSE, S_NULL, 2, S_STATIC))),
        fixtureClass(S_SESSIONS, listOf(fixtureMethod(S_SESSION_GET, S_NULL, 1, sessionFlags))),
    )
}

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

class ScheduledSendTest {
    private val recipe = ScheduledSendRecipe(S_SESSION_GET, S_REPLY, S_REPLY_SEND, "direct_reply_intent", 1)

    @Test fun theRecipeIsTheNotificationReplysOwnSend() {
        assertEquals(recipe, resolveScheduledSendRecipe(sendClasses()))
        assertEquals(recipe.copy(triggerName = "wear_reply", flag = 0),
            resolveScheduledSendRecipe(sendClasses(service = serviceBody("const-string v7, \"wear_reply\"", "const/4 v8, 0x0"))))
    }

    @Test fun the590ReplyIsReadThroughItsStringTableAndItsSendersReader() {
        val classes590 = sendClasses(service = serviceBody(trigger = S_TABLE_TRIGGER),
            reply = replyBody(read = S_READ_590, invoke = "invoke-virtual {v9, v8}"), readId = S_READ_590, readerFlags = S_PUBLIC)
        assertEquals(recipe, resolveScheduledSendRecipe(classes590, S_TABLES))
        // Without the table the name is unknown, and a key the table doesn't hold names nothing.
        assertNull(resolveScheduledSendRecipe(classes590, emptyMap()))
        assertNull(resolveScheduledSendRecipe(sendClasses(service = serviceBody(trigger = S_TABLE_TRIGGER.replace("0x1a3", "0x1a4"))), S_TABLES))
        // The answer has to come straight from the lookup.
        assertNull(resolveScheduledSendRecipe(sendClasses(service = serviceBody(
            trigger = S_TABLE_TRIGGER.replace("move-result-object v7", "move-result-object v7\nmove-object/from16 v7, p1"))), S_TABLES))
        // An instance reader still has to read the extension's thread key text.
        assertNull(resolveScheduledSendRecipe(sendClasses(service = serviceBody(trigger = S_TABLE_TRIGGER),
            reply = replyBody(read = S_READ_590, invoke = "invoke-virtual {v9, v8}"), readId = S_READ_590, readerFlags = S_PUBLIC,
            reader = readerBody("thread_key")), S_TABLES))
    }

    @Test fun aReplyThatMovedLeavesSchedulingOut() {
        val noResult = S_REPLY_SEND.replace(")$S_SENDING", ")V")
        val cases = mapOf(
            "a trigger name that isn't a constant" to sendClasses(service = serviceBody(trigger = "move-object/from16 v7, p1")),
            "a flag that isn't 0 or 1" to sendClasses(service = serviceBody(flag = "const/4 v8, 0x2")),
            "a reply that reads the chat some other way" to sendClasses(reader = readerBody("thread_key")),
            "a reply with no chat reader" to sendClasses(reply = replyBody(read = "$S_READER->A01($S_INTENT)$THREAD_KEY_TYPE")),
            "a reply outside public reach" to sendClasses(replyFlags = AccessFlags.STATIC.value),
            "a helper class outside public reach" to sendClasses(replierFlags = AccessFlags.FINAL.value),
            "an abstract helper class" to sendClasses(replierFlags = S_PUBLIC or AccessFlags.ABSTRACT.value),
            "a helper made without a context" to sendClasses(replierInit = null),
            "an account getter outside public reach" to sendClasses(sessionFlags = AccessFlags.STATIC.value),
            // The built stub reads the reply's result as an object, so a reply that returns nothing would fail verification.
            "a reply that returns nothing" to sendClasses(replySend = noResult, serviceSend = noResult),
        )
        for ((case, classes) in cases) assertNull(resolveScheduledSendRecipe(classes), case)
        // No service at all is the same.
        assertNull(resolveScheduledSendRecipe(sendClasses().filter { it.type != AUTO_REPLY_SERVICE }))
    }

    @Test fun theSendHandsTheReplyTheIntentAccountHelperTextTriggerAndFlag() {
        val built = scheduledSendBuilder(scheduledSendStub(), recipe)
        assertEquals(SCHEDULED_SEND_TEXT, built.hookId())
        val code = built.code()
        assertEquals(listOf(S_SESSION_GET, S_REPLY, S_REPLIER_INIT, "direct_reply_intent", S_REPLY_SEND), code.mapNotNull { it.ref() })
        val call = code.single { it.ref() == S_REPLY_SEND } as RegisterRangeInstruction
        assertEquals(0 to 6, call.startRegister to call.registerCount)
        assertEquals(1, (code[code.indexOf(call as Instruction) - 1] as NarrowLiteralInstruction).narrowLiteral)
        // The intent is p1 and the text p2, with six locals ahead of the three parameters.
        assertEquals(9, built.implementation!!.registerCount)
        assertEquals(listOf(Opcode.MOVE_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ), code.take(4).map { it.opcode })
        // No account: null, which the extension reads as not sent.
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), code.takeLast(2).map { it.opcode })
        val flag = scheduledSendsFlag(scheduledSendsStub()).code()
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), flag.map { it.opcode })
        assertEquals(1, (flag[0] as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test fun aChangedStubStopsThePatchBeforeAnyEdit() {
        assertFailsWith<PatchException> { scheduledSendBuilder(scheduledSendStub(flags = S_PUBLIC), recipe) }
        assertFailsWith<PatchException> { scheduledSendBuilder(scheduledSendStub(body = "const/4 v0, 0x1\nreturn-object v0"), recipe) }
        assertFailsWith<PatchException> { scheduledSendBuilder(scheduledSendsStub(), recipe) }
        assertFailsWith<PatchException> { scheduledSendsFlag(scheduledSendsStub(body = "const/4 v0, 0x1\nreturn v0")) }
        assertFailsWith<PatchException> { scheduledSendsFlag(scheduledSendStub()) }
    }

    @Test fun theReceiverIsDeclaredUnexportedForBootAndUpdates() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ByteArrayInputStream(
            "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"><application/></manifest>".toByteArray()))
        document.addScheduledSends()
        val receiver = document.getElementsByTagName("receiver").item(0) as Element
        assertEquals(SCHEDULED_RECEIVER, receiver.getAttribute("android:name"))
        assertEquals("false", receiver.getAttribute("android:exported"))
        val actions = receiver.getElementsByTagName("action")
        assertEquals(listOf("android.intent.action.BOOT_COMPLETED", "android.intent.action.MY_PACKAGE_REPLACED"),
            (0 until actions.length).map { (actions.item(it) as Element).getAttribute("android:name") })
        val bare = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ByteArrayInputStream("<manifest/>".toByteArray()))
        assertFailsWith<PatchException> { bare.addScheduledSends() }
    }

    @Test fun everySupportedBuildGivesSchedulingItsRecipe() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val found = resolveScheduledSendRecipe(classes, redexStringTables(classes))
            assertNotNull(found, code)
            assertEquals("direct_reply_intent" to 1, found.triggerName to found.flag, code)
            scheduledSendBuilder(scheduledSendStub(), found)
        }
    }
}
