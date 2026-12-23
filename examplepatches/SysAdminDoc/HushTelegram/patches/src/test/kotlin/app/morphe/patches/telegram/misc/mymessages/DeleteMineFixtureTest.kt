/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.blocked.SERVER_CALL_HOSTS
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.branchTarget
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Delete my messages here: the chat it's asked in, a search that can't leave the sender out, and a build without it. */
class DeleteMineFixtureTest {
    private val stubs = setOf("account", "activity")

    @Test fun `it reads the account and window of the chat it was asked in`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + MyMessagesFixtureTest().hosts(build))
            val site = context.resolveMyMessages()
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { myMessagesPatch.execute(context) })
            val calls = context.tgMutableClassDefBy(DELETE_MINE).methods.filter { it.origName in stubs }.associateBy { it.origName }
            fun refs(stub: String) = calls.getValue(stub).controlBody().filterIsInstance<ReferenceInstruction>().map { it.reference.toString() }
            assertEquals("$name: the chat's own account", listOf(site.chat, site.header.accountGetter.toString()), refs("account"))
            assertEquals("$name: the chat's own window", listOf(site.chat, "getParentActivity()Landroid/app/Activity;"),
                refs("activity").map { it.substringAfter("->") })
            assertEquals("$name: the build flag", 1L, flag(context.tgMutableClassDefBy(SETTINGS_STATUS), "deleteMine"))
        }
    }

    /**
     * The extension hands the search a sender and nothing else of the kind. Telegram's own request
     * has to say so on the wire: a search that dropped its sender would answer with everyone's
     * messages. The extension checks each message again, so this is the first of two guards.
     */
    @Test fun `the search says there's a sender whenever it holds one and writes it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val request = MyMessagesFixtureTest().hosts(build).single { it.type == SEARCH }
            val body = request.methods.single { it.name == "serializeToStream" }.controlBody()
            val reads = body.indices.filter { body[it].controlRef() == "$SEARCH->from_id:Lorg/telegram/tgnet/TLRPC\$InputPeer;" }
            assertEquals("$name: once for the flag and once to write it", 2, reads.size)
            val (test, write) = reads
            val sets = (test until write).first { body[it].controlRef() == SET_FLAG }
            val jump = body.indices.first { it > test && body[it].opcode == Opcode.IF_EQZ && body[it].namedRegisters()[0] == body[test].namedRegisters()[0] }
            assertTrue("$name: the flag follows the sender", jump < sets && body.branchTarget(jump) { error(it) } <= sets)
            val bit = body[sets].namedRegisters()[1]
            assertEquals("$name: the sender's own bit", 1,
                (body.take(sets).last { it.opcode == Opcode.CONST_4 && it.namedRegisters()[0] == bit } as NarrowLiteralInstruction).narrowLiteral)
            assertTrue("$name: the flags go out after it", (sets until write).any { body[it].controlRef()?.endsWith("->writeInt32(I)V") == true })
            assertTrue("$name: the sender goes out", body[write + 1].controlRef()?.contains("->serializeToStream(") == true)
        }
    }

    @Test fun `a build without the search or the removal keeps My messages and leaves this out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            for (gone in listOf(SEARCH, "Lorg/telegram/tgnet/TLRPC\$TL_channels_deleteMessages;")) {
                val context = PatchContexts.of(ExtensionDex.classes() + MyMessagesFixtureTest().hosts(build).filter { it.type != gone })
                val before = context.tgMutableClassDefBy(DELETE_MINE).methods.filter { it.origName in stubs }.associate { m -> m.name to m.controlBody().map { it.opcode } }
                val warnings = PatchLogCapture.warnings { myMessagesPatch.execute(context) }
                assertTrue("$name without $gone: $warnings", warnings.single().endsWith("The patch goes on without Delete my messages here."))
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS)
                assertTrue("$name: the item stays out", flag(status, "deleteMine") != 1L)
                for (kept in listOf("myMessages", "adminTools")) assertEquals("$name: $kept goes on", 1L, flag(status, kept))
                assertEquals("$name: the stubs keep their own bodies", before,
                    context.tgMutableClassDefBy(DELETE_MINE).methods.filter { it.origName in stubs }.associate { m -> m.name to m.controlBody().map { it.opcode } })
            }
        }
    }

    private fun flag(status: ClassDef, name: String) =
        (status.methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    internal companion object {
        private const val SEARCH = "Lorg/telegram/tgnet/TLRPC\$TL_messages_search;"
        private const val SET_FLAG = "Lorg/telegram/tgnet/TLObject;->setFlag(IIZ)I"

        /** What Delete my messages here is checked against. Every test that runs My messages needs these, or it goes on without it and logs it. */
        internal val DELETE_MINE_HOSTS = SERVER_CALL_HOSTS + listOf("TL_messages_search", "TL_inputPeerSelf", "TL_inputMessagesFilterEmpty", "messages_Messages",
            "Message", "TL_channels_deleteMessages", "TL_messages_deleteMessages", "TL_messages_affectedMessages", "InputChannel", "Chat")
            .map { "Lorg/telegram/tgnet/TLRPC\$$it;" }
    }
}
