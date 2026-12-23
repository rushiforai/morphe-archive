/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.notifications

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.analytics.readsMenuHosts
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val READ_NOTICES_HOSTS = KeptClasses<String, ClassDef>()

/**
 * What the read notices (#168) read from [build]: Telegram's updates, accounts, names and passcode,
 * and the chat screen's slice their menu item sits on. A test that runs Silence people outside your
 * contacts and expects nothing to warn about adds these, or the patch says it goes on without them.
 */
internal fun readNoticesHosts(build: File): List<ClassDef> = READ_NOTICES_HOSTS.hostsOf(build.path) {
    (FixtureDex.classes(build, READ_NOTICES_TYPES).values.map(ImmutableClassDef::of) + readsMenuHosts(build)).distinctBy { it.type }
}

/** Tell me when my message is read (#168): the update hook, the chat's menu item and every stub, on each build's own code. */
class ReadNoticesFixtureTest {
    companion object {
        @JvmStatic @AfterClass fun dropHosts() = READ_NOTICES_HOSTS.kept.clear()
    }

    private val patch = "Silence people outside your contacts"

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + readNoticesHosts(build))

    private fun Instruction.shape() = listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), origRef())
    private fun Instruction.buildRef() = (this as? ReferenceInstruction)?.reference?.toString()
    private fun BytecodePatchContext.stub(owner: String, name: String) =
        tgMutableClassDefBy(owner).methods.single { it.origName == name }.controlBody()

    @Test fun `Telegram's updates reach the extension before Telegram stores a read mark`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val (plan, missing) = context.resolveReadNotices(patch)
            assertNull("$name: $missing", missing)
            val stock = ImmutableMethod.of(plan!!.updates)
            context.installReadNotices(plan)
            val before = stock.controlBody()
            val after = plan.updates.controlBody()

            assertEquals("$name: MessagesController's own list", "processUpdateArray", plan.updates.origName)
            assertEquals("$name: one instruction", before.size + 1, after.size)
            assertEquals(READ_NOTICES_UPDATES, after[0].controlRef())
            // this, three lists, a flag and a date, all one register wide, at the end of the frame.
            val self = plan.updates.implementation!!.registerCount - 6
            assertEquals("$name: the controller and the updates", listOf(self, self + 1), after[0].namedRegisters())
            for (i in before.indices) assertEquals("$name: stock $i", before[i].shape(), after[i + 1].shape())
            assertEquals("$name: every handler", stock.implementation!!.tryBlocks.map { it.codeUnitCount }, plan.updates.implementation!!.tryBlocks.map { it.codeUnitCount })
            assertTrue("$name: nothing comes back to it", ControlFlow.of(plan.updates).normal.none { 0 in it })
            // The marks the hook looks for are the ones this method handles, and Telegram stores them further down.
            val handled = after.filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { it.controlRef() }.toSet()
            assertTrue("$name: a private chat's mark", RN_READ_CHAT in handled)
            assertTrue("$name: a group's mark", RN_READ_GROUP in handled)
        }
    }

    @Test fun `the chat's menu asks for the item and its choice stops there`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveReadNotices(patch).first!!
            val shownBefore = ImmutableMethod.of(plan.header.visibility).controlBody()
            val clickBefore = ImmutableMethod.of(plan.header.delegate).controlBody().filter { it.opcode != Opcode.NOP }
            context.installReadNotices(plan)

            val shown = plan.header.visibility.controlBody()
            assertEquals("$name: one instruction", shownBefore.size + 1, shown.size)
            assertEquals(READ_NOTICES_HEADER, shown[0].controlRef())
            assertEquals("$name: the chat", listOf(plan.header.visibility.implementation!!.registerCount - 1), shown[0].namedRegisters())
            for (i in shownBefore.indices) assertEquals("$name: stock updater $i", shownBefore[i].shape(), shown[i + 1].shape())

            val clicked = plan.header.delegate.controlBody().filter { it.opcode != Opcode.NOP }
            val top = plan.header.delegate.implementation!!.registerCount - 2
            assertEquals("$name: four instructions", clickBefore.size + 4, clicked.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), clicked.take(4).map { it.opcode })
            assertEquals(READ_NOTICES_CLICK, clicked[0].controlRef())
            assertEquals("$name: the delegate and the number", listOf(top, top + 1), clicked[0].namedRegisters())
            assertEquals("$name: a no runs Telegram's code", setOf(3, 4), ControlFlow.of(plan.header.delegate).normal[2].toSet())
            for (i in clickBefore.indices) assertEquals("$name: stock click $i", clickBefore[i].shape(), clicked[i + 4].shape())

            // Its members are the chat's own, the ones the other header items use.
            fun call(stub: String) = context.stub(READ_NOTICES_MENU, stub).single { it.opcode == Opcode.INVOKE_VIRTUAL }.buildRef()
            fun read(stub: String) = context.stub(READ_NOTICES_MENU, stub).single { it.opcode == Opcode.IGET_OBJECT }.buildRef()
            assertEquals("$name: the item adder", plan.header.lazyAdd.toString(), call("addHeaderItem"))
            assertEquals("$name: the item's text", plan.header.setHeaderText.toString(), call("setHeaderText"))
            assertEquals("$name: the chat's ID", plan.header.dialogGetter.toString(), call("dialogId"))
            assertEquals("$name: the chat's account", plan.header.accountGetter, call("account"))
            assertEquals("$name: the delegate's chat", plan.header.outer.toString(), read("chatOf"))
            assertEquals("$name: the menu is built", plan.header.translateItem.toString(), read("hasHeader"))
        }
    }

    /** Every member a notice reads, so nothing here can load, send or ask Telegram's servers. */
    @Test fun `the stubs only read what Telegram already has`() {
        val user = TL_USER
        val expected = mapOf(
            "readDialog" to listOf(RN_READ_CHAT, RN_READ_CHAT, "$RN_READ_CHAT->peer:$RN_PEER", "$RN_PEER->chat_id:J", "$RN_PEER->user_id:J",
                RN_READ_GROUP, RN_READ_GROUP, "$RN_READ_GROUP->channel_id:J"),
            "readMark" to listOf(RN_READ_CHAT, RN_READ_CHAT, "$RN_READ_CHAT->max_id:I", RN_READ_GROUP, RN_READ_GROUP, "$RN_READ_GROUP->max_id:I"),
            "ownId" to listOf("$RN_USER_CONFIG->getInstance(I)$RN_USER_CONFIG", "$RN_USER_CONFIG->getClientUserId()J"),
            "openDialog" to listOf("$NOTIFICATIONS->getInstance(I)$NOTIFICATIONS", "$NOTIFICATIONS->openedDialogId:J"),
            "passcodeUp" to listOf("$RN_UTILITIES->needShowPasscode()Z", "$RN_SHARED_CONFIG->isWaitingForPasscodeEnter:Z"),
            "everyAccount" to listOf("$RN_SHARED_CONFIG->showNotificationsForAllAccounts:Z"),
            "loadedUser" to listOf("$RN_CONTROLLER->getInstance(I)$RN_CONTROLLER", "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;",
                "$RN_CONTROLLER->getUser(Ljava/lang/Long;)$user"),
            "loadedGroup" to listOf("$RN_CONTROLLER->getInstance(I)$RN_CONTROLLER", "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;",
                "$RN_CONTROLLER->getChat(Ljava/lang/Long;)$RN_CHAT"),
            "storedUser" to listOf("$RN_STORAGE->getInstance(I)$RN_STORAGE", "$RN_STORAGE->getUserSync(J)$user"),
            "storedGroup" to listOf("$RN_STORAGE->getInstance(I)$RN_STORAGE", "$RN_STORAGE->getChatSync(J)$RN_CHAT"),
            "firstName" to listOf(user, "$user->first_name:Ljava/lang/String;"),
            "lastName" to listOf(user, "$user->last_name:Ljava/lang/String;"),
            "title" to listOf(RN_CHAT, "$RN_CHAT->title:Ljava/lang/String;"),
            "isSelf" to listOf(user, "$user->self:Z"),
            "isBot" to listOf(user, "$user->bot:Z"),
            "isBroadcast" to listOf(RN_CHAT, "$RN_CHAT->broadcast:Z"),
        )
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            context.installReadNotices(context.resolveReadNotices(patch).first!!)
            for ((stub, refs) in expected) assertEquals("${build.name}: $stub", refs, context.stub(READ_NOTICES, stub).mapNotNull { it.controlRef() })
            val known = context.stub(READ_NOTICES, "knownMark").mapNotNull { it.controlRef() }
            assertTrue("${build.name}: the read marks Telegram keeps", known.any { it.startsWith("$RN_CONTROLLER->dialogs_read_outbox_max:") })
            // Group IDs are negative dialogs, both kinds of them.
            assertEquals("${build.name}: a group's dialog", 2, context.stub(READ_NOTICES, "readDialog").count { it.opcode == Opcode.NEG_LONG })
        }
    }

    @Test fun `a build without one of its pieces says which and changes nothing`() {
        val cases = listOf<Triple<String, String, BytecodePatchContext.() -> Unit>>(
            Triple("no update list", "MessagesController.processUpdateArray") {
                tgMutableClassDefBy(RN_CONTROLLER).methods.removeAll { it.origName == "processUpdateArray" }
            },
            Triple("no read mark", RN_READ_CHAT) { tgMutableClassDefBy(RN_READ_CHAT).fields.removeAll { it.origName == "max_id" } },
            Triple("no open chat", NOTIFICATIONS) { tgMutableClassDefBy(NOTIFICATIONS).fields.removeAll { it.origName == "openedDialogId" } },
        )
        for (build in Fixtures.declaredBuilds()) for ((case, why, change) in cases) {
            val name = "${build.name}, $case"
            val context = context(build)
            val plan = context.resolveReadNotices(patch).first!!
            context.change()
            val methods = listOf(plan.updates, plan.header.visibility, plan.header.delegate)
            val before = methods.map { it.controlBody().map { i -> i.shape() } }
            val (none, missing) = context.resolveReadNotices(patch)
            assertNull(name, none)
            assertTrue("$name: $missing", why in missing.orEmpty())
            assertEquals("$name: looking changes nothing", before, methods.map { it.controlBody().map { i -> i.shape() } })
            assertTrue("$name: the stubs stay empty", context.stub(READ_NOTICES, "readDialog").none { it.controlRef() != null })
        }
    }
}
