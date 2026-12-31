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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val ADAPTER = "LX/2n1;"
private const val SNIPPET = "LX/3HV;"
internal const val SYNTHETIC_CHAT_TAGS = "$ADAPTER->A02($THREAD_SUMMARY$ADAPTER)$SNIPPET"

/**
 * 591's 500 DefaultThreadRowAdapter.createThreadSnippet without its try block: the plugins' answer, and the empty snippet
 * when they have none, which a branch skips past onto the systrace end.
 */
private val MAKER_BODY = """
    const-string v1, "$CHAT_TAGS_ANCHOR"
    const v0, 0x58b9cd09
    invoke-static {v1, v0}, LX/0Ci;->A05(Ljava/lang/String;I)V
    iget-object v0, p1, $ADAPTER->A05:LX/0T4;
    invoke-interface {v0}, LX/0T4;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LX/2nQ;
    iget-object v0, v0, LX/2nQ;->A00:LX/0T4;
    invoke-interface {v0}, LX/0T4;->getValue()Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0}, LX/Vka;->A0r(Ljava/lang/Object;)V
    check-cast v0, LX/2nT;
    sget-object v1, LX/2n7;->A01:LX/0KD;
    iget-object v0, v0, LX/2nT;->A00:LX/2nR;
    iget-object v0, v0, LX/2nR;->A00:LX/4Bi;
    invoke-interface {v0, v1, p0}, LX/4Bi;->DgF(LX/0KD;$THREAD_SUMMARY)$SNIPPET
    move-result-object v1
    if-nez v1, :keep
    sget-object v1, $SNIPPET->A00:$SNIPPET
    :keep
    const v0, 0x2dabc5e0
    invoke-static {v0}, LX/0Ci;->A00(I)V
    return-object v1
""".trimIndent()

private const val STATIC = 0x19

private fun maker(body: String = MAKER_BODY, flags: Int = STATIC) = fixtureMethod(SYNTHETIC_CHAT_TAGS, body, 4, flags)

internal fun chatTagsFixture(vararg methods: MutableMethod = arrayOf(maker())): List<MutableClass> =
    methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) }

private fun Method.code(): List<Instruction> = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

/** The hook sits right after the plugins' result, hands over the summary and the snippet, and leaves the rest as it was. */
private fun assertSnippetHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val site = before.indexOfFirst { it.opcode == Opcode.INVOKE_INTERFACE && it.ref()!!.contains(THREAD_SUMMARY) }
    val call = before[site] as FiveRegisterInstruction
    val result = (before[site + 1] as OneRegisterInstruction).registerA
    val after = method.code()
    assertEquals(before.size + 3, after.size, label)
    assertEquals(before.take(site + 2).map { it.opcode }, after.take(site + 2).map { it.opcode }, label)
    assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST), after.drop(site + 2).take(3).map { it.opcode }, label)
    val hook = after[site + 2] as FiveRegisterInstruction
    assertEquals(CHAT_TAGS_CALL, after[site + 2].ref(), label)
    // The summary is the plugins call's last argument here, and the snippet its result.
    assertEquals(listOf(2, call.registerE, result), listOf(hook.registerCount, hook.registerC, hook.registerD), label)
    assertEquals(result, (after[site + 3] as OneRegisterInstruction).registerA, label)
    assertEquals(result, (after[site + 4] as OneRegisterInstruction).registerA, label)
    assertEquals(method.returnType, after[site + 4].ref(), label)
    assertEquals(before.drop(site + 2).map { it.opcode }, after.drop(site + 5).map { it.opcode }, label)
}

class ChatTagsTest {
    @BeforeTest @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theSnippetMakerIsFoundByItsSystraceSectionAndChatTagsCarriesTheChatMenuToo() {
        assertEquals(listOf(SYNTHETIC_CHAT_TAGS), findChatTags(chatTagsFixture()).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_CHAT_TAGS), findControls(chatTagsFixture()).getValue(CHAT_TAGS).map { it.hookId() })
        assertEquals(ChatTagsSite(call = 15, summary = 2, result = 1, at = 17), maker().chatTagsSite())
        assertEquals(setOf(CHAT_TAGS, HIDDEN_CHAT_LIST, HIDDEN_CHAT_ROW, HIDDEN_CHAT_TAP), controlHooks.getValue("chat_tags"))
    }

    @Test fun theSnippetAndItsThreadGoToTheExtensionRightAfterThePluginsAnswerAndOnlyOnce() {
        val method = maker()
        val before = method.code()
        val landing = (method.code()[17] as BuilderOffsetInstruction).target.location.index
        injectControl("chat_tags", mapOf(CHAT_TAGS to listOf(method)))
        assertSnippetHook(method, before, "synthetic")
        // The branch past the empty snippet still lands on the systrace end, three instructions further on.
        assertEquals(landing + 3, (method.code()[20] as BuilderOffsetInstruction).target.location.index)
        method.injectChatTags()
        assertEquals(1, method.code().count { it.ref() == CHAT_TAGS_CALL })
    }

    @Test fun aMakerOfAnotherShapeIsRefusedBeforeAnyEdit() {
        val call = "invoke-interface {v0, v1, p0}, LX/4Bi;->DgF(LX/0KD;$THREAD_SUMMARY)$SNIPPET\n    move-result-object v1"
        val shapes = mapOf(
            "an instance method" to maker(flags = AccessFlags.PUBLIC.value),
            "a branch onto the hook's place" to maker(MAKER_BODY.swapOnce("if-nez v1, :keep", ":again\nif-nez v1, :keep")
                .swapOnce("return-object v1", "if-eqz v1, :again\nreturn-object v1")),
            "two plugins calls" to maker(MAKER_BODY.swapOnce(call.substringBefore("\n"), "${call.substringBefore("\n")}\nmove-result-object v1\n${call.substringBefore("\n")}")),
            "no result moved" to maker(MAKER_BODY.swapOnce("move-result-object v1\nif-nez", "if-nez")),
        )
        for ((why, method) in shapes) {
            assertEquals(emptyList(), findChatTags(chatTagsFixture(method)).map { it.hookId() }, why)
            val before = method.code()
            assertFailsWith<PatchException>(why) { injectControl("chat_tags", mapOf(CHAT_TAGS to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
        // Without its systrace section the method isn't found at all.
        val unnamed = maker(MAKER_BODY.swapOnce("const-string v1, \"$CHAT_TAGS_ANCHOR\"", "const-string v1, \"OtherAdapter.createThreadSnippet\""))
        assertEquals(emptyList(), findChatTags(chatTagsFixture(unnamed)))
        assertFailsWith<PatchException> { unnamed.validateChatTags() }
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheSnippetHook() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findChatTags(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(CHAT_TAGS), found.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(found.single())
            val before = method.code()
            method.injectChatTags()
            assertSnippetHook(method, before, code)
        }
    }
}
