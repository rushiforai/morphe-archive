/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the chat buttons need beyond the message menu's own classes: the message field, the chat
 * screen's base fragment and top bar, and the shared media screen.
 */
internal fun chatButtonsHosts(build: File, base: List<ClassDef>): List<ClassDef> {
    val have = base.map { it.type }.toMutableSet()
    val added = mutableListOf<ClassDef>()
    fun fetch(types: Set<String>): List<ClassDef> = FixtureDex.classes(build, types).values
        .filter { it.type !in have }.distinctBy { it.type }.map(ImmutableClassDef::of)
        .also { fresh -> fresh.forEach { have += it.type }; added += fresh }
    val field = (base.filter { it.type == CHAT_BUTTONS_FIELD } + fetch(setOf(CHAT_BUTTONS_FIELD))).single()
    val chat = field.methods.filter { it.name == "<init>" }.flatMap { init -> init.parameterTypes.map { it.toString() } }.toSet()
        .single { type -> base.any { cls -> cls.type == type && cls.methods.any { m -> m.controlBody()
            .any { it.controlRef()?.startsWith("Lorg/telegram/messenger/MediaDataController;->searchMessagesInChat(") == true } } } }
    val fragment = base.single { it.type == chat }.superclass!!
    val baseFragment = (base + added).firstOrNull { it.type == fragment } ?: fetch(setOf(fragment)).single()
    val bar = baseFragment.fields.single { it.name == "actionBar" }.type
    if (bar !in have) fetch(setOf(bar))
    val keys = setOf("dialog_id", "topic_id", "start_from")
    val media = FixtureDex.classesWhere(build, { true }) { m ->
        m.name == "onFragmentCreate" && m.controlBody().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
            .toSet().containsAll(keys)
    }
    added += media.filter { it.type !in have }.distinctBy { it.type }.map(ImmutableClassDef::of)
    return added
}

/** Search and Media buttons in a chat (#161): the message field's attach calls the extension first and the stubs reach Telegram's own screens. */
class ChatButtonsFixtureTest {
    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + MessageMenuFixtureTest().hosts(build))

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.attach() = tgMutableClassDefBy(CHAT_BUTTONS_FIELD).methods.single { it.name == "onAttachedToWindow" }

    private fun BytecodePatchContext.stub(name: String) = tgMutableClassDefBy(CHAT_BUTTONS).methods.single { it.origName == name }.controlBody()

    private fun calls(context: BytecodePatchContext): Int {
        var found = 0
        context.classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/hushtelegram/")) return@classDefForEach
            found += cls.methods.count { m -> m.controlBody().any { it.controlRef() == CHAT_BUTTONS_HOOK } }
        }
        return found
    }

    private fun Iterable<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.called() =
        mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }

    @Test fun `the message field hands itself to the extension first and every stub reaches Telegram's own code`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val chat = context.resolveMessageMenu().chat
            val plan = context.resolveChatButtons(chat)
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val stock = ImmutableMethod.of(context.attach()).controlBody()
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            val attach = context.attach()
            val after = attach.controlBody()
            assertEquals("$name: one call in front of Telegram's own", stock.size + 1, after.size)
            assertEquals(Opcode.INVOKE_STATIC, after[0].opcode)
            assertEquals(CHAT_BUTTONS_HOOK, after[0].controlRef())
            assertEquals("$name: it passes the field itself", listOf(attach.implementation!!.registerCount - 1), after[0].namedRegisters())
            for (i in stock.indices) assertEquals("$name: stock $i", stock[i].controlRef(), after[i + 1].controlRef())
            assertEquals("$name: only the message field calls the hook", 1, calls(context))

            val screen = context.tgClassDefByOrNull(chat)!!
            val owner = context.stub("chat").mapNotNull { it.controlField() }.single()
            assertEquals("$name: the field's own chat screen", chat, owner.type)
            assertEquals(CHAT_BUTTONS_FIELD, owner.definingClass)
            assertEquals("$name: the chat's fragment view", listOf("getFragmentView"),
                context.stub("screen").called().map { it.name })
            val search = context.stub("search").called().single()
            assertEquals("$name: the chat's in-chat search", chat, search.definingClass)
            assertEquals(listOf("Ljava/lang/String;"), search.parameterTypes.map { it.toString() })
            assertTrue("$name: which runs Telegram's search in a chat", screen.methods.single { it.name == search.name &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") }.controlBody()
                .any { it.controlRef()?.startsWith("Lorg/telegram/messenger/MediaDataController;->searchMessagesInChat(") == true })
            val dialog = context.stub("dialog").mapNotNull { it.controlField() }.single()
            assertEquals("$name: the chat's dialog field", "J", dialog.type)
            assertEquals(chat, dialog.definingClass)
            val media = context.stub("media")
            val opened = media.first { it.opcode == Opcode.NEW_INSTANCE }.let { ((it as ReferenceInstruction).reference).toString() }
            val mediaClass = context.tgClassDefByOrNull(opened)!!
            assertEquals("$name: the shared media screen is a fragment like the chat", screen.superclass, mediaClass.superclass)
            assertTrue("$name: which reads the dialog it's given", mediaClass.methods.single { it.name == "onFragmentCreate" }.controlBody()
                .any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "dialog_id" })
            assertEquals("$name: opened the plain way", listOf("presentFragment"), media.called().filter { it.name != "<init>" }.map { it.name })
            assertEquals("$name: the top bar's selection check", listOf("getActionBar", "Z"),
                context.stub("selectingNow").called().map { it.name }.take(1) + context.stub("selectingNow").called().drop(1).map { it.returnType })
            assertTrue("$name: and its search flag", context.stub("searchingNow").any { it.opcode == Opcode.IGET_BOOLEAN })
            assertEquals("$name: chatButtons", 1L, context.flag("chatButtons"))
            assertEquals("$name: messageMenuRepeat", 1L, context.flag("messageMenuRepeat"))
        }
    }

    @Test fun `a message field with nothing of its own on attach keeps Telegram's chat and the rest of the patch`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            context.tgMutableClassDefBy(CHAT_BUTTONS_FIELD).methods.removeIf { it.name == "onAttachedToWindow" }
            val missing = context.resolveChatButtons(context.resolveMessageMenu().chat).missing
            assertTrue("$name: $missing", missing != null && "attached" in missing)
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "goes on without the Search and Media buttons in chats" in warnings.single())
            assertEquals("$name: no hook anywhere", 0, calls(context))
            assertEquals("$name: the stub stays empty", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), context.stub("chat").map { it.opcode })
            assertTrue("$name: the build flag stays off", context.flag("chatButtons") != 1L)
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
        }
    }
}
