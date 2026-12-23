/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Unblock all: the hook on Telegram's list of blocked users, what tells that list from the others, and a build without it. */
class UnblockAllFixtureTest {
    private val stubs = setOf("screenView", "account", "blockedList")

    private fun hosts(build: File): List<ClassDef> = HideBlockedInGroupsFixtureTest().hosts(build)

    @Test fun `the list of blocked users hands itself over first and says which list it is`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val list = hosts(build).single { it.isBlockedList() }
            val stock = ImmutableMethod.of(list.methods.single { it.origName == "onResume" }).controlBody()
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) })
            if (name.contains("-74219")) assertEquals("Lnl8;", list.type)

            val resume = context.tgMutableClassDefBy(list.type).methods.single { it.origName == "onResume" }
            val now = resume.controlBody()
            assertEquals("$name: one instruction", stock.size + 1, now.size)
            assertEquals("$name: the screen goes to the extension", listOf(Opcode.INVOKE_STATIC, UNBLOCK_ALL_RESUMED, listOf(resume.implementation!!.registerCount - 1)),
                listOf(now[0].opcode, now[0].controlRef(), now[0].namedRegisters()))
            for (i in stock.indices) assertEquals("$name: stock $i", listOf(stock[i].opcode, stock[i].namedRegisters(), stock[i].origRef()),
                listOf(now[i + 1].opcode, now[i + 1].namedRegisters(), now[i + 1].origRef()))

            // The settings row makes the screen with no arguments, and that constructor turns the flag on.
            val made = list.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }.controlBody()
            val one = made.filter { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 1 }.map { (it as OneRegisterInstruction).registerA }.toSet()
            val on = made.filter { it.opcode == Opcode.IPUT_BOOLEAN && it.namedRegisters()[0] in one }.map { (it as ReferenceInstruction).reference.toString() }
            val calls = context.tgMutableClassDefBy(UNBLOCK_ALL).methods.filter { it.origName in stubs }.associateBy { it.origName }
            val flag = calls.getValue("blockedList").controlBody().single { it.opcode == Opcode.IGET_BOOLEAN } as ReferenceInstruction
            assertTrue("$name: ${flag.reference} is one of $on", flag.reference.toString() in on)
            assertEquals("$name: every stub reads the screen", stubs, calls.keys)
            for (stub in calls.values) assertEquals("$name: ${stub.name}", list.type, (stub.controlBody().first() as ReferenceInstruction).reference.toString())
            assertTrue("$name: its view", calls.getValue("screenView").controlBody().any { it.controlRef()?.endsWith("->getFragmentView()Landroid/view/View;") == true })
            assertTrue("$name: its account", calls.getValue("account").controlBody().any { it.controlRef()?.endsWith("->getCurrentAccount()I") == true })
            assertEquals("$name: the build flag", 1L, flag(context.tgMutableClassDefBy(SETTINGS_STATUS), "unblockAll"))
        }
    }

    /** People kept from an account's stories are a list of their own, which Unblock all leaves alone. */
    @Test fun `the two requests say whose list they mean by the field the extension sets`() {
        for (build in Fixtures.declaredBuilds()) {
            for (type in listOf(GET_BLOCKED, UNBLOCK)) {
                val request = hosts(build).single { it.type == type }
                val write = request.methods.single { it.name == "serializeToStream" }.controlBody().mapNotNull { it.controlRef() }
                val asked = write.indexOf("$type->my_stories_from:Z")
                assertTrue("${build.name}: $type sets its flags from the field, then writes them", asked >= 0 && asked < write.lastIndexOf("$type->flags:I"))
            }
        }
    }

    @Test fun `a build without the list or the unblock request keeps the rest and leaves Unblock all out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val list = hosts(build).single { it.isBlockedList() }.type
            for ((what, gone) in mapOf("the list" to list, "the request" to UNBLOCK)) {
                val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).filter { it.type != gone })
                val before = context.tgMutableClassDefBy(UNBLOCK_ALL).methods.filter { it.origName in stubs }.associate { m -> m.name to m.controlBody().map { it.opcode } }
                val warnings = PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) }
                assertTrue("$name without $what: $warnings", warnings.single().endsWith("The patch goes on without Unblock all."))
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS)
                assertTrue("$name without $what: the button stays out", flag(status, "unblockAll") != 1L)
                assertEquals("$name without $what: hiding goes on", 1L, flag(status, "hideBlockedInGroups"))
                assertEquals("$name without $what: the stubs keep their own bodies", before,
                    context.tgMutableClassDefBy(UNBLOCK_ALL).methods.filter { it.origName in stubs }.associate { m -> m.name to m.controlBody().map { it.opcode } })
                if (gone != list) assertTrue("$name: the list is left as it is",
                    context.tgMutableClassDefBy(list).methods.single { it.origName == "onResume" }.controlBody().none { it.controlRef() == UNBLOCK_ALL_RESUMED })
            }
        }
    }

    private fun flag(status: ClassDef, name: String) =
        (status.methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    companion object {
        private const val GET_BLOCKED = "Lorg/telegram/tgnet/TLRPC\$TL_contacts_getBlocked;"
        private const val UNBLOCK = "Lorg/telegram/tgnet/TLRPC\$TL_contacts_unblock;"
        private val FIXED = SERVER_CALL_HOSTS + setOf(GET_BLOCKED, UNBLOCK, "Lorg/telegram/tgnet/TLRPC\$contacts_Blocked;",
            "Lorg/telegram/tgnet/TLRPC\$TL_peerBlocked;", "Lorg/telegram/tgnet/TLRPC\$User;", "Lorg/telegram/tgnet/TLRPC\$Chat;")
        private val cache = KeptClasses<String, ClassDef>()

        /**
         * Telegram's list of blocked users with the screens it comes from, and the requests Unblock
         * all sends. Every test that runs Hide blocked users in groups needs these, or it goes on
         * without Unblock all and logs it.
         */
        internal fun blockedListHosts(build: File): List<ClassDef> = cache.hostsOf(build.path) {
            FixtureDex.namedBy(build) {
                val loaded = (FixtureDex.classesWhere(build, { true }) { it.makesBlockedList() } + FixtureDex.classes(build, FIXED).values)
                    .distinctBy { it.type }.toMutableList()
                var next = loaded.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/ui/") }.toSet() - loaded.map { it.type }.toSet()
                while (next.isNotEmpty()) {
                    val more = FixtureDex.classes(build, next).values
                    loaded += more
                    next = more.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/ui/") }.toSet() - loaded.map { it.type }.toSet()
                }
                loaded.map(ImmutableClassDef::of)
            }
        }
    }
}

/** What every job that talks to Telegram's server is checked against. */
internal val SERVER_CALL_HOSTS = setOf("Lorg/telegram/tgnet/ConnectionsManager;", "Lorg/telegram/tgnet/TLRPC\$TL_error;", "Lorg/telegram/tgnet/TLRPC\$Peer;",
    "Lorg/telegram/tgnet/TLRPC\$InputPeer;", "Lorg/telegram/messenger/MessagesController;", "Lorg/telegram/messenger/UserConfig;")
