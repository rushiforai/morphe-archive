package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val CHAT = "LX/1hl;"
private const val BASE = "LX/4nt;"
private const val VIEW_ARGS = "(Landroid/view/View;Landroid/os/Bundle;)V"
internal const val SYNTHETIC_CHAT_JUMP = "$CHAT->onViewCreated$VIEW_ARGS"

/** The chat fragment's onViewCreated as 585 starts it, cut down. Five registers, so p0 is v2 and the view v3. */
private fun chatView(id: String = SYNTHETIC_CHAT_JUMP, flags: Int = AccessFlags.PUBLIC.value): MutableMethod =
    fixtureMethod(id, "invoke-super {v2, v3, v4}, $BASE->onViewCreated$VIEW_ARGS\nreturn-void", registers = 5, flags = flags)

private fun chatClass(original: String? = CHAT_FRAGMENT_NAME, methods: List<MutableMethod> = listOf(chatView())): MutableClass =
    fixtureClass(CHAT, listOf(fixtureMethod("$CHAT-><init>()V", "return-void")) + methods, original, superclass = BASE)

private fun Method.code() = implementation!!.instructions.toList()

private fun ClassDef.originalName() =
    (fields.firstOrNull { it.name == "__redex_internal_original_name" }?.initialValue as? StringEncodedValue)?.value

class ChatJumpTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(CHAT_JUMP).map { it.hookId() }

    @Test fun theHookIsTheChatFragmentsOwnViewCreated() {
        assertEquals(listOf(SYNTHETIC_CHAT_JUMP), found(listOf(chatClass())))
        validateControls(findControls(listOf(chatClass())), setOf(CHAT_JUMP))
        assertEquals(setOf(SYNTHETIC_CHAT_JUMP), SYNTHETIC_PROFILE.hooks.getValue(CHAT_JUMP))
        assertEquals(setOf("LX/1uQ;->onViewCreated$VIEW_ARGS"), BASE_PROFILE.hooks.getValue(CHAT_JUMP))
        // The chat fragment's class is the one the slide-in switch already names.
        assertEquals(BASE_PROFILE.hooks.getValue("chat_fragment").single().substringBefore("->"),
            BASE_PROFILE.hooks.getValue(CHAT_JUMP).single().substringBefore("->"))
    }

    @Test fun anotherFragmentOrAnotherShapeIsNotTheChat() {
        val cases = mapOf(
            "the older chat route" to listOf(chatClass("ThreadViewFragment")),
            "no original name" to listOf(chatClass(null)),
            "static" to listOf(chatClass(methods = listOf(chatView(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))),
            "no saved state" to listOf(chatClass(methods = listOf(fixtureMethod("$CHAT->onViewCreated(Landroid/view/View;)V", "return-void", registers = 3)))),
            "the view is made, not ready" to listOf(chatClass(methods = listOf(fixtureMethod(
                "$CHAT->onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;",
                "const/4 v0, 0x0\nreturn-object v0", registers = 5)))),
            "no chat at all" to listOf(fixtureClass("LX/Unrelated;")),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(CHAT_JUMP)) }
        }
    }

    @Test fun theExtensionGetsTheFragmentAndItsViewFirst() {
        val method = chatView()
        val before = method.code()
        injectControl(CHAT_JUMP, mapOf(CHAT_JUMP to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        val call = code.first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(CHAT_JUMP_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(listOf(2, 2), (call as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
        assertEquals(before.map { it.opcode }, code.drop(1).map { it.opcode })
    }

    @Test fun lockChosenChatsSharesTheHandoverAndTheCallGoesInOnce() {
        assertEquals("Lock chosen chats", chatLockPatch.name)
        assertEquals(setOf(HIDDEN_CHAT_LIST, HIDDEN_CHAT_ROW, HIDDEN_CHAT_TAP, CHAT_JUMP, QUIET_MODE), controlHooks.getValue("chat_lock"))
        val method = chatView()
        val before = method.code()
        // Jump to and Lock chosen chats each inject their hooks, so the same method comes round twice.
        injectControl(CHAT_JUMP, mapOf(CHAT_JUMP to listOf(method)))
        injectControl("chat_lock", mapOf(CHAT_JUMP to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(1, code.count { (it as? ReferenceInstruction)?.reference?.toString() == CHAT_JUMP_CALL })
        assertEquals(before.map { it.opcode }, code.drop(1).map { it.opcode })
    }

    @Test fun sendWithEnterSharesTheHandoverAndAddsNothing() {
        assertEquals("Send with Enter on a keyboard", enterSendsPatch.name)
        assertEquals(setOf(CHAT_JUMP), controlHooks.getValue("enter_sends"))
        val method = chatView()
        val before = method.code()
        // Either control can come first; whichever comes second finds the call in place.
        injectControl("enter_sends", mapOf(CHAT_JUMP to listOf(method)))
        injectControl(CHAT_JUMP, mapOf(CHAT_JUMP to listOf(method)))
        injectControl("chat_lock", mapOf(CHAT_JUMP to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(1, code.count { (it as? ReferenceInstruction)?.reference?.toString() == CHAT_JUMP_CALL })
        assertEquals(before.map { it.opcode }, code.drop(1).map { it.opcode })
    }

    @Test fun anUnusableMethodRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            "the constructor" to fixtureMethod("$CHAT-><init>()V", "return-void", registers = 1),
            "static" to chatView(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "no saved state" to fixtureMethod("$CHAT->onViewCreated(Landroid/view/View;)V", "return-void", registers = 3),
        )
        for ((case, bad) in cases) {
            val badBefore = bad.code()
            assertFailsWith<PatchException>(case) { injectControl(CHAT_JUMP, mapOf(CHAT_JUMP to listOf(bad))) }
            assertEquals(badBefore, bad.code(), case)
        }
    }

    @Tag("native") @Test fun everySupportedBuildHandsOverTheChatFromOneMethod() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val views = StockFixtureCache.classes(apk)
                .filter { it.originalName() == CHAT_FRAGMENT_NAME }
                .flatMap { it.methods }.filter { it.isChatJumpView() }
            assertEquals(activeProfile.hooks.getValue(CHAT_JUMP), views.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(CHAT_JUMP to views), setOf(CHAT_JUMP))
            val method = MutableMethod(views.single())
            val self = method.parameterRegister(0)
            method.injectChatJump()
            val call = method.code().first()
            assertEquals(CHAT_JUMP_CALL, (call as ReferenceInstruction).reference.toString(), code)
            assertEquals(listOf(self, 2), (call as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) }, code)
        }
    }
}
