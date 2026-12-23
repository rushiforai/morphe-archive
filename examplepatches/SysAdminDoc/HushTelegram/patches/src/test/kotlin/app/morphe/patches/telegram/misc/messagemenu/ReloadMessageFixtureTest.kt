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
import app.morphe.patches.telegram.misc.blocked.MESSAGE_OBJECT
import app.morphe.patches.telegram.misc.blocked.TL_MESSAGE
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Telegram classes Reload this message's stubs name that the message menu's own hosts don't have. */
internal fun reloadMessageHosts(build: File, base: List<ClassDef>): List<ClassDef> =
    FixtureDex.classes(build, RELOAD_TYPES - base.map { it.type }.toSet()).values.map(ImmutableClassDef::of)

/** Reload this message: the request it asks with and the edit updates its answer goes in as, or a clean refusal. */
class ReloadMessageFixtureTest {
    private val controller = "Lorg/telegram/messenger/MessagesController;"

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(MESSAGE_RELOAD).methods.single { it.origName == name }.controlBody()

    private fun BytecodePatchContext.refs(name: String) = stub(name).mapNotNull { it.controlRef() }

    @Test fun `it asks the server for the message and hands the answer over as edits`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + MessageMenuFixtureTest().hosts(build))
            assertEquals("$name: ${context.resolveReloadMessage().missing}", null, context.resolveReloadMessage().missing)
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            assertEquals("$name: reloadMessage", 1L, context.flag("reloadMessage"))

            assertEquals("$name: what keeps the item off", listOf("$MESSAGE_OBJECT->scheduled:Z", "$MESSAGE_OBJECT->isQuickReply()Z",
                "$TL_MESSAGE->send_state:I", "$TL_MESSAGE->ephemeralReceiverBotId:J"),
                context.refs("apart").filter { "->" in it && "messageOwner" !in it })
            assertEquals("$name: one request a kind of chat", listOf(RL_CHANNEL_REQUEST, RL_REQUEST),
                context.stub("request").filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.controlRef() })
            assertTrue("$name: a channel is named", "$controller->getInputChannel(J)Lorg/telegram/tgnet/TLRPC\$InputChannel;" in context.refs("request"))
            assertEquals("$name: a channel's edit, or a chat's", listOf("Ljava/util/ArrayList;", RL_CHANNEL_EDIT, RL_EDIT),
                context.stub("edited").filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.controlRef() })
            assertEquals("$name: Telegram's own update path takes them", RL_PROCESS, context.refs("edited").last())
            assertTrue("$name: nothing of the item deletes or reads", listOf("edited", "request", "sendRequest").flatMap { context.refs(it) }
                .none { "delete" in it.lowercase() || "markDialog" in it || "readHistory" in it })
        }
    }

    @Test fun `a build without the update path leaves it out and the message menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + MessageMenuFixtureTest().hosts(build).map { cls ->
                if (cls.methods.any { it.origName == "processUpdateArray" }) without(cls) else cls
            })
            val missing = context.resolveReloadMessage().missing
            assertTrue("$name: $missing", missing != null && "processUpdateArray" in missing)
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "goes on without Reload this message" in warnings.single())
            assertTrue("$name: the build flag stays off", context.flag("reloadMessage") != 1L)
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
            assertTrue("$name: the stub stays empty", context.refs("edited").isEmpty())
        }
    }

    /** [owner] without processUpdateArray, still read through its build's name table. */
    private fun without(owner: ClassDef): ClassDef {
        val copy = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
            owner.fields, owner.methods.filter { it.origName != "processUpdateArray" })
        return if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy
    }
}
