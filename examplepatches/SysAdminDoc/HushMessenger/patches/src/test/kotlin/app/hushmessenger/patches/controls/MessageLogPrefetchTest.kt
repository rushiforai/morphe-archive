package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val PREFETCHER = "LX/2km;"
private const val LOOKUP_TASK = "LX/Kbq;"
private const val REPLY_TASK = "LX/Kan;"
internal const val SYNTHETIC_MESSAGE_LOG_PREFETCH = "$PREFETCHER->A05(Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V"

/**
 * The prefetcher's (number, message, attachment) method as 591 writes it, eight registers with the prefetcher, the
 * Integer and both strings in v4 to v7: the lookup task made in v3 from all four, put in the queue entry's Runnable field
 * and queued under the prefetch's name.
 */
internal val PREFETCH_QUEUE_BODY = """
    invoke-static {p2}, LX/csz;->A0o(Ljava/lang/Object;)V
    new-instance v3, $LOOKUP_TASK
    invoke-direct {v3, p0, p1, p2, p3}, $LOOKUP_TASK-><init>(${PREFETCHER}Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V
    invoke-static {}, LX/18m;->A0G()LX/1Tc;
    move-result-object v2
    iget-object v0, p0, $PREFETCHER->A02:LX/19I;
    invoke-static {v0}, LX/19I;->A04(LX/19I;)LX/1Lu;
    move-result-object v1
    iput-object v3, v2, LX/1Tc;->A02:Ljava/lang/Runnable;
    const-string v0, "$MEDIA_PREFETCH_TASK"
    iput-object v0, v2, LX/1Tc;->A03:Ljava/lang/String;
    iput-object p3, v2, LX/1Tc;->A05:Ljava/lang/String;
    const-string v0, "DefaultIdle"
    invoke-static {v2, v1, v0}, LX/1Lu;->A01(LX/1Tc;LX/1Lu;Ljava/lang/String;)V
    return-void
""".trimIndent()

/** Its one-string sibling, which queues a reply's lookup under the same name and isn't the hook. */
private val REPLY_QUEUE_BODY = """
    new-instance v3, $REPLY_TASK
    invoke-direct {v3, p0, p1}, $REPLY_TASK-><init>(${PREFETCHER}Ljava/lang/String;)V
    invoke-static {}, LX/18m;->A0G()LX/1Tc;
    move-result-object v2
    iput-object v3, v2, LX/1Tc;->A02:Ljava/lang/Runnable;
    const-string v0, "$MEDIA_PREFETCH_TASK"
    iput-object v0, v2, LX/1Tc;->A03:Ljava/lang/String;
    return-void
""".trimIndent()

/** 590's form, which took the two strings alone. */
private val TWO_STRING_BODY = PREFETCH_QUEUE_BODY.replace("p2", "p1").replace("p3", "p2")
    .replace("{v3, p0, p1, p1, p2}", "{v3, p0, p1, p2}").replace("${PREFETCHER}Ljava/lang/Integer;", PREFETCHER)

/** The prefetcher class with both queuing methods. */
internal fun mediaPrefetcherFixture(body: String = PREFETCH_QUEUE_BODY, flags: Int = AccessFlags.PUBLIC.value,
    id: String = SYNTHETIC_MESSAGE_LOG_PREFETCH) = listOf(fixtureClass(PREFETCHER, listOf(
        fixtureMethod("$PREFETCHER->A04(Ljava/lang/String;)V", REPLY_QUEUE_BODY, 6),
        fixtureMethod(id, body, 8, flags),
    )))

class MessageLogPrefetchTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun queuingOf(classes: List<MutableClass>) = classes.single().methods.single { it.name == "A05" }
    private fun reference(at: Int, code: List<Instruction>) = (code[at] as ReferenceInstruction).reference.toString()

    /**
     * The task goes to the extension right after its constructor, before it's queued, from the register that holds it.
     * Nothing else moves, the one-string sibling isn't found, and a second pass changes nothing.
     */
    @Test fun theLookupTaskGoesToTheExtensionRightAfterItsBuilt() {
        val classes = mediaPrefetcherFixture()
        val found = findControls(classes)
        assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG_PREFETCH).toList(), found.getValue(MESSAGE_LOG_PREFETCH).map { it.hookId() })
        validateControls(found, setOf(MESSAGE_LOG_PREFETCH))
        val method = queuingOf(classes)
        val before = method.code()
        val built = before.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
        injectControl(MESSAGE_LOG_PREFETCH, mapOf(MESSAGE_LOG_PREFETCH to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(before.take(built + 1).map { it.opcode }, code.take(built + 1).map { it.opcode })
        assertEquals(ENCRYPTED_MEDIA_PREFETCH_QUEUED, reference(built + 1, code))
        val call = code[built + 1] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, call.opcode)
        assertEquals(1, call.registerCount)
        assertEquals(3, call.registerC)
        assertEquals(before.drop(built + 1).map { it.opcode }, code.drop(built + 2).map { it.opcode })
        injectControl(MESSAGE_LOG_PREFETCH, mapOf(MESSAGE_LOG_PREFETCH to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun aQueuingMethodThatIsntShapedLikeThePrefetchersIsRefusedBeforeAnyEdit() {
        // Each case's find text has to be in the body exactly once, so no case can run on the body unchanged.
        fun changed(vararg swaps: Pair<String, String>): List<MutableClass> {
            var body = PREFETCH_QUEUE_BODY
            for ((old, new) in swaps) {
                assertEquals(1, body.split(old).size - 1, old)
                body = body.replace(old, new)
            }
            return mediaPrefetcherFixture(body)
        }
        val init = "invoke-direct {v3, p0, p1, p2, p3}, $LOOKUP_TASK-><init>(${PREFETCHER}Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V"
        val cases = mapOf(
            "queued under another name" to changed("\"$MEDIA_PREFETCH_TASK\"" to "\"BackgroundPrefetch\""),
            "two tasks built" to changed("$init\n" to "$init\n$init\n"),
            "a constructor that doesn't take the prefetcher" to changed(init to
                "invoke-direct {v3, p1, p2, p3}, $LOOKUP_TASK-><init>(Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V"),
            "a task that never gets the number" to changed(init to
                "invoke-direct {v3, p0, p2, p3}, $LOOKUP_TASK-><init>(${PREFETCHER}Ljava/lang/String;Ljava/lang/String;)V"),
            "590's method of two strings" to mediaPrefetcherFixture(TWO_STRING_BODY, id = "$PREFETCHER->A05(Ljava/lang/String;Ljava/lang/String;)V"),
            "the task isn't the new instance" to changed("new-instance v3, $LOOKUP_TASK" to "new-instance v3, $REPLY_TASK"),
            "the task never goes in a Runnable field" to changed("iput-object v3, v2, LX/1Tc;->A02:Ljava/lang/Runnable;" to
                "iput-object v3, v2, LX/1Tc;->A02:Ljava/lang/Object;"),
            "a static method" to mediaPrefetcherFixture(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        )
        for ((case, classes) in cases) {
            assertEquals(emptyList(), findControls(classes)[MESSAGE_LOG_PREFETCH].orEmpty(), case)
            val method = queuingOf(classes)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl(MESSAGE_LOG_PREFETCH, mapOf(MESSAGE_LOG_PREFETCH to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    private fun askStub(body: String = "const/4 v0, 0x0\nreturn v0") =
        fixtureMethod(ENCRYPTED_PREFETCH_ASK, body, 2, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    private fun prefetcherWithAccount(ctor: String = "$PREFETCHER-><init>($FB_USER_SESSION)V") = fixtureClass(PREFETCHER, listOf(
        fixtureMethod(ctor, "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void", 2),
        fixtureMethod(SYNTHETIC_MESSAGE_LOG_PREFETCH, PREFETCH_QUEUE_BODY, 8),
    ))

    /**
     * #239: the stub becomes the prefetcher made for the account it's handed, asked with the crypto layer's photo number
     * for every attachment (a null one) of the message with the key it's handed. Something that isn't an account asks
     * nothing. A prefetcher without that constructor leaves the stub alone, and a changed stub stops the patch.
     */
    @Test fun theEncryptedAskMakesThePrefetcherForTheAccountAndAsksForEveryAttachment() {
        val prefetcher = prefetcherWithAccount()
        val prefetch = prefetcher.methods.single { it.name == "A05" }
        val built = encryptedPrefetchAskBuilder(askStub(), prefetch, prefetcher)!!
        assertEquals(ENCRYPTED_PREFETCH_ASK, built.hookId())
        val code = built.code()
        assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT,
            Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CONST_4, Opcode.INVOKE_VIRTUAL,
            Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN), code.map { it.opcode })
        assertEquals(12, code.branchTarget(1))
        assertEquals("$PREFETCHER-><init>($FB_USER_SESSION)V", reference(4, code))
        assertEquals(2, (code[5] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral)
        assertEquals(SYNTHETIC_MESSAGE_LOG_PREFETCH, reference(9, code))
        val ask = code[9] as FiveRegisterInstruction
        // The prefetcher, the number, the key (p1) and a null attachment.
        assertEquals(listOf(0, 1, 4, 2), listOf(ask.registerC, ask.registerD, ask.registerE, ask.registerF))
        assertEquals(null, encryptedPrefetchAskBuilder(askStub(), prefetch, prefetcherWithAccount("$PREFETCHER-><init>()V")))
        assertFailsWith<PatchException> { encryptedPrefetchAskBuilder(askStub("const/4 v0, 0x1\nreturn v0"), prefetch, prefetcher) }
    }

    @Tag("native") @Test fun everySupportedBuildHandsOverItsPrefetchersLookupTask() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes = StockFixtureCache.classes(apk)
            val found = findMessageLogPrefetch(classes)
            assertEquals(controlProfiles.getValue(code.toInt()).hooks.getValue(MESSAGE_LOG_PREFETCH).toList(), found.map { it.hookId() }, code)
            val method = MutableMethod(found.single())
            val before = method.code()
            val built = before.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT && ((it as ReferenceInstruction).reference as MethodReference).name == "<init>" &&
                    (it.reference as MethodReference).definingClass != "Ljava/lang/Object;"
            }
            val task = (before[built] as FiveRegisterInstruction).registerC
            method.injectMessageLogPrefetch()
            val after = method.code()
            assertEquals(before.size + 1, after.size, code)
            assertEquals(ENCRYPTED_MEDIA_PREFETCH_QUEUED, reference(built + 1, after), code)
            assertEquals(task, (after[built + 1] as FiveRegisterInstruction).registerC, code)
            // #239: every build's prefetcher can be made for an account from the extension and asked by a message's key.
            val ask = encryptedPrefetchAskBuilder(askStub(), found.single(), StockFixtureCache.classesByType(apk)[found.single().definingClass])
            assertEquals(found.single().hookId(), ask?.code()?.let { reference(9, it) }, code)
        }
    }
}
