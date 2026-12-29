/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private val HOSTS = KeptClasses<String, ClassDef>()
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"

/** Message history (#182): the chat screen's own search from a sender, and a clean refusal on a build without it. */
class MessageHistoryFixtureTest {
    companion object {
        @AfterClass @JvmStatic fun letGo() = HOSTS.kept.clear()
    }

    private fun hosts(build: java.io.File) = HOSTS.getOrPut(build.name) { MessageMenuFixtureTest().hosts(build) }

    private fun calls(method: Method) = method.controlBody().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

    @Test fun `the item opens the chat screen's search from a person or a group the way Search messages does`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val chat = context.resolveMessageMenu().chat
            val screen = hosts(build).single { it.type == chat }
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            val stubs = context.tgMutableClassDefBy(MESSAGE_HISTORY).methods.associateBy { it.origName }

            // The two openers the stub calls: one for a person, one for a channel or group, both the screen's own.
            val opened = calls(stubs.getValue("open")).filter { it.definingClass == chat }
            assertEquals("$name: the openers", listOf(listOf(USER), listOf(CHAT)), opened.map { call -> call.parameterTypes.map { it.toString() } })
            val openers = opened.map { call -> screen.methods.single { it.toString() == call.toString() } }
            assertTrue("$name: both open from outside", openers.all { AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) })
            // Each hands the sender to the same method, which runs Telegram's search in the chat.
            val setters = openers.map { opener ->
                calls(opener).filter { it.definingClass == chat && it.parameterTypes.map { type -> type.toString() } == listOf(CHAT, USER) }.distinct().single().toString()
            }.distinct()
            assertEquals("$name: one search from a sender", 1, setters.size)
            val setter = screen.methods.single { it.toString() == setters.single() }
            val body = setter.controlBody()
            val search = body.indexOfFirst { it.controlRef()?.startsWith(MH_SEARCH) == true }
            assertTrue("$name: it searches the chat", search > 0)

            // What the stubs read first is what that method gives up on: the first two fields it null-checks before searching.
            val given = body.indices.filter { it < search && body[it].opcode == Opcode.IGET_OBJECT && body.getOrNull(it + 1)?.opcode == Opcode.IF_EQZ }
                .map { body[it].controlField().toString() }.take(2)
            for (stub in listOf("searchable", "open")) {
                val read = stubs.getValue(stub).controlBody().filter { it.opcode == Opcode.IGET_OBJECT }.map { it.controlField().toString() }
                assertEquals("$name: $stub reads", given, read)
            }
            assertTrue("$name: both public", given.all { field -> screen.fields.any { "${screen.type}->${it.name}:${it.type}" == field && AccessFlags.PUBLIC.isSet(it.accessFlags) } })

            assertEquals(name, "Lorg/telegram/messenger/R\$drawable;->msg_search:I", stubs.getValue("icon").controlBody().first().controlRef())
            assertEquals(name, "Lorg/telegram/messenger/ChatObject;->isChannelAndNotMegaGroup($CHAT)Z",
                stubs.getValue("broadcast").controlBody().mapNotNull { it.controlRef() }.last())
            assertEquals(name, listOf("Lorg/telegram/messenger/MessagesController;->getUser(Ljava/lang/Long;)$USER",
                "Lorg/telegram/messenger/MessagesController;->getChat(Ljava/lang/Long;)$CHAT"),
                stubs.getValue("peer").controlBody().mapNotNull { it.controlRef() }.filter { "MessagesController;->get" in it && "getInstance" !in it })
            assertEquals("$name: the build flag", 1L, flag(context.tgMutableClassDefBy(SETTINGS_STATUS), "messageHistory"))
        }
    }

    @Test fun `a build whose chat screen lost its search from a person leaves Message history out and the menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // Making a context picks this build's names, which reading the screen needs.
            val chat = PatchContexts.of(ExtensionDex.classes() + hosts(build)).resolveMessageMenu().chat
            val screen = hosts(build).single { it.type == chat }
            val person = messageHistorySite(screen).person.toString()
            val classes = hosts(build).map { cls -> if (cls.type == chat) cls.with { methods -> methods.filter { it.toString() != person } } else cls }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "goes on without Message history" in warnings.single())
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS)
            assertTrue("$name: the build flag stays off", flag(status, "messageHistory") != 1L)
            assertEquals("$name: the menu's own goes on", 1L, flag(status, "messageMenuRepeat"))
        }
    }

    private fun flag(status: ClassDef, name: String) =
        (status.methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    /** This class with other methods, still read through its build's name table. */
    private fun ClassDef.with(change: (List<Method>) -> List<Method>): ClassDef {
        val copy = ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, change(methods.toList()))
        return if (this is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(versionCode, copy) else copy
    }
}
