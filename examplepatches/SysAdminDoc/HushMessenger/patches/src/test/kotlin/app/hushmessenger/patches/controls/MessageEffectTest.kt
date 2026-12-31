package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

/** The SDK text binder's send method, as Redex names it on 348119500. */
internal const val SYNTHETIC_TEXT_SEND = "LX/96l;->GEp(Lcom/facebook/auth/usersession/FbUserSession;" +
    "Lcom/facebook/messaging/model/threadkey/ThreadKey;LX/5QZ;LX/SYp;Ljava/lang/String;Ljava/lang/String;Z)V"
private const val MAILBOX_SEND = "LX/4ej;->A0V(Lcom/facebook/msys/mci/LoggingOption;${TEXT_SEND_PARAMS}Ljava/lang/String;Ljava/lang/String;)LX/A5o;"

/**
 * The binder cut down to what the hook reads: its log tag, the params it builds in v9 and the Mailbox send that takes
 * them, in 348119500's registers. The branch lands on the staging move before the send, as 348119500's own does.
 */
private fun body(
    tag: String = TEXT_SEND_BINDER,
    builds: Boolean = true,
    sends: Int = 1,
    send: String = "invoke-virtual {v12, v3, v9, v5, v4}, $MAILBOX_SEND",
    landsOnSend: Boolean = false,
) = buildString {
    appendLine("const-string v0, \"$tag\"")
    if (builds) appendLine("new-instance v9, $TEXT_SEND_PARAMS") else appendLine("const/4 v9, 0x0")
    if (builds) appendLine("invoke-direct {v9}, Ljava/lang/Object;-><init>()V")
    appendLine("const/4 v1, 0x0")
    appendLine("const/4 v2, 0x0")
    appendLine("const/4 v4, 0x0")
    appendLine("const/4 v5, 0x0")
    appendLine("const/4 v12, 0x0")
    appendLine("if-eqz v2, :${if (landsOnSend) "send" else "stage"}")
    appendLine("const/4 v4, 0x0")
    appendLine(":stage")
    appendLine("move-object v3, v1")
    appendLine(":send")
    repeat(sends) {
        appendLine(send)
        appendLine("move-result-object v4")
    }
    append("return-void")
}

private fun binder(body: String = body(), id: String = SYNTHETIC_TEXT_SEND, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, body, 21, flags)

private fun classes(vararg methods: MutableMethod): List<MutableClass> =
    methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) }

/** The binder's class, for the complete discovery fixture. */
internal fun messageEffectFixture(): List<MutableClass> = classes(binder())

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

class MessageEffectTest {
    @BeforeTest @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theBinderIsFoundByItsTagAndItsSend() {
        assertEquals(listOf(SYNTHETIC_TEXT_SEND), findMessageEffect(messageEffectFixture()).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_TEXT_SEND), findControls(messageEffectFixture()).getValue(MESSAGE_EFFECT).map { it.hookId() })
        assertEquals(setOf(SYNTHETIC_TEXT_SEND), SYNTHETIC_PROFILE.hooks.getValue(MESSAGE_EFFECT))
        assertEquals(setOf(MESSAGE_EFFECT), controlHooks.getValue("message_effect"))
        val site = binder().textSendSite()!!
        assertEquals(listOf(11, 9), listOf(site.at, site.params))
    }

    @Test fun theParamsGoToTheExtensionRightBeforeTheSendOnBothPaths() {
        val method = binder()
        val before = method.code()
        injectControl("message_effect", mapOf(MESSAGE_EFFECT to listOf(method)))
        val after = method.code()
        assertEquals(before.size + 1, after.size)
        val at = after.indexOfFirst { it.ref() == MESSAGE_EFFECT_CALL }
        assertEquals(Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
        assertEquals(9, (after[at] as RegisterRangeInstruction).startRegister)
        assertEquals(1, (after[at] as RegisterRangeInstruction).registerCount)
        assertEquals(MAILBOX_SEND, after[at + 1].ref())
        assertEquals(before.map { it.opcode }, (after.take(at) + after.drop(at + 1)).map { it.opcode })
        // Messenger's branch still lands on its staging move, which runs before the hook.
        val branch = method.implementation!!.instructions.first { it.opcode == Opcode.IF_EQZ } as BuilderOffsetInstruction
        assertEquals(Opcode.MOVE_OBJECT, branch.target.location.instruction!!.opcode)
        assertEquals(at - 1, branch.target.location.index)
    }

    @Test fun injectingTwiceChangesNothingMore() {
        val method = binder()
        method.injectMessageEffect()
        val once = method.code().map { it.opcode to it.ref() }
        injectControl("message_effect", mapOf(MESSAGE_EFFECT to listOf(method)))
        assertEquals(once, method.code().map { it.opcode to it.ref() })
    }

    @Test fun theParamsRegisterIsReadPastAWideArgument() {
        val static = "invoke-static {v6, v7, v9}, LX/Send;->send(J$TEXT_SEND_PARAMS)V"
        assertEquals(9, binder(body(send = static)).textSendSite()!!.params)
    }

    @Test fun aBinderOfAnotherShapeIsRefusedBeforeAnyEdit() {
        val shapes = mapOf(
            "a branch landing on the send" to binder(body(landsOnSend = true)),
            "two sends" to binder(body(sends = 2)),
            "params it doesn't build" to binder(body(builds = false)),
            "a static method" to binder(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        )
        for ((why, method) in shapes) {
            assertNull(method.textSendSite(), why)
            assertEquals(emptyList(), findMessageEffect(classes(method)), why)
            val before = method.code()
            assertFailsWith<PatchException>(why) { injectControl("message_effect", mapOf(MESSAGE_EFFECT to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
        assertEquals(emptyList(), findMessageEffect(classes(binder(body(tag = "SdkXMAMessageSendBinder")))))
    }

    @Test fun twoBindersWithTheShapeAreNeitherTaken() {
        val other = binder(id = SYNTHETIC_TEXT_SEND.replace("LX/96l;", "LX/96m;"))
        assertEquals(emptyList(), findMessageEffect(classes(binder(), other)))
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheBinder() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findMessageEffect(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(MESSAGE_EFFECT), found.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(found.single())
            method.injectMessageEffect()
            val after = method.code()
            assertEquals(1, after.count { it.ref() == MESSAGE_EFFECT_CALL }, code)
            val send = (after[after.indexOfFirst { it.ref() == MESSAGE_EFFECT_CALL } + 1] as ReferenceInstruction).reference as MethodReference
            assertEquals(true, send.parameterTypes.any { it.toString() == TEXT_SEND_PARAMS }, code)
        }
    }
}
