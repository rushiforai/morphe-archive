/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.drafts

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.stateDigest
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.CONNECTIONS_MANAGER
import app.morphe.patches.telegram.misc.extension.SEND_REQUEST_GATE_SIZE
import app.morphe.patches.telegram.misc.extension.SEND_REQUEST_INTERNAL
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val TL = "Lorg/telegram/tgnet/TLRPC\$"
private const val SEARCH_CLASSES = "Lapp/hushtelegram/extension/telegram/misc/Search"

/**
 * What the search operators call, read or edit on [build]: Telegram's connection, storage and
 * people, both search requests with all they hold, and the chat screen with its search bar.
 */
internal fun advancedSearchHosts(build: File): List<ClassDef> = AdvancedSearchFixtureTest.HOSTS.hostsOf(build.path) {
    val id = FixtureDex.namedBy(build) { TelegramNames.current().resourceId("string", SAVED_SEARCH_HINT) }
    val screens = FixtureDex.classesWhere(build, { true }) { method ->
        val body = method.searchBody()
        body.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id } && body.any { it.setsHint() }
    }
    val items = screens.flatMap { it.methods }.flatMap { it.searchBody() }.filter { it.setsHint() }
        .map { ((it as ReferenceInstruction).reference as MethodReference).definingClass }.toSet()
    (screens + FixtureDex.classes(build, SEARCH_NEEDS.keys + SEARCH_BASE + SEARCH_MAKES + items).values).distinctBy { it.type }
}

/** Search operators and regex (#139) on the pinned builds: the request gate, and the chat screen's search bar. */
class AdvancedSearchFixtureTest {
    @Test fun `every search passes the gate and a chat's search bar is handed over once it has its hint`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = contextFor(build)
            val before = snapshot(context, build)
            val plan = context.resolveAdvancedSearch()
            assertNull("$where: ${plan.missing}", plan.missing)
            assertEquals("$where: resolving edits nothing", before, snapshot(context, build))
            val bar = plan.bar!!
            val sendStock = ImmutableMethod.of(send(context))
            val screenStock = ImmutableMethod.of(bar.method)
            plan.apply()

            val sent = send(context)
            val top = sent.searchBody()
            val p0 = sent.implementation!!.registerCount - sent.numberOfParameterRegisters
            assertEquals("$where: the gate asks first", ADVANCED_SEARCH_TAKES, top[0].origRef())
            assertEquals("$where: it's handed the connection, the request and its callback", listOf(p0, p0 + 1, p0 + 2), top[0].namedRegisters())
            assertEquals("$where: a taken search goes no further", listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID),
                top.subList(1, SEND_REQUEST_GATE_SIZE).map { it.opcode })
            assertEquals("$where: any other goes on", setOf(3, SEND_REQUEST_GATE_SIZE), ControlFlow.of(sent).normal[2].toSet())
            assertEquals("$where: the stock send is whole", sendStock.operations(), top.drop(SEND_REQUEST_GATE_SIZE).operations())

            val screen = bar.method.searchBody()
            assertEquals("$where: the screen's view is made here", "createView", bar.method.origName)
            assertTrue("$where: right after the hint", screen[bar.index - 1].setsHint())
            assertEquals("$where: the bar goes to the extension", ADVANCED_SEARCH_IN_CHAT, screen[bar.index].origRef())
            assertEquals("$where: it's the one the hint went to", listOf(screen[bar.index - 1].namedRegisters().first()), screen[bar.index].namedRegisters())
            assertEquals("$where: the rest of the screen is Telegram's", screenStock.operations(),
                (screen.take(bar.index) + screen.drop(bar.index + 1)).operations())
            val flow = ControlFlow.of(bar.method)
            assertEquals("$where: every way that hints reaches it", listOf(bar.index), flow.normal[bar.index - 1])
            assertEquals("$where: and it goes on", listOf(bar.index + 1), flow.normal[bar.index])
        }
    }

    /** The extension looks up Telegram's types by name while the app runs, where a wrong one would only show as a search that fails. */
    @Test fun `every type of Telegram's the extension names is there and the ones it makes are checked`() {
        val named = ExtensionDex.classes().filter { it.origType.startsWith(SEARCH_CLASSES) }.flatMap { it.methods }.flatMap { it.searchBody() }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
            .map { it.removePrefix("org.telegram.tgnet.TLRPC\$") }.filter { it.startsWith("TL_") }.map { "$TL$it;" }.toSet()
        assertTrue("the extension names Telegram's types: $named", named.size > 20)
        val made = named.filter { "inputMessagesFilter" in it }.toSet() - "${TL}TL_inputMessagesFilterEmpty;"
        assertEquals("every filter it can ask for is one the patch checks", emptySet<String>(), made - SEARCH_MAKES.toSet())
        for (build in Fixtures.declaredBuilds()) {
            assertEquals("${build.name}: by those names", named, FixtureDex.classes(build, named).keys)
        }
    }

    @Test fun `a build that lost a part of a search keeps Telegram's own and says why`() {
        for (build in Fixtures.declaredBuilds()) for ((gone, why) in listOf(
            "${TL}TL_messages_search;" to "${TL}TL_messages_search; no longer has",
            "${TL}TL_inputMessagesFilterVoice;" to "TL_inputMessagesFilterVoice",
            CONNECTIONS_MANAGER to "$CONNECTIONS_MANAGER no longer has sendRequest",
        )) {
            val where = "${build.name} without $gone"
            val context = contextFor(build, gone)
            val before = snapshot(context, build, gone)
            val plan = context.resolveAdvancedSearch()
            assertTrue("$where: ${plan.missing}", plan.missing.orEmpty().contains(why))
            assertNull("$where: no gate", plan.gate)
            assertNull("$where: and no buttons, which would do nothing", plan.bar)
            plan.apply()
            assertEquals("$where: nothing is edited", before, snapshot(context, build, gone))
        }
    }

    @Test fun `a chat screen that moved its hint keeps the operators and goes without the buttons`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = "${build.name} without its hint"
            val context = contextFor(build)
            val site = context.resolveAdvancedSearch().bar
            assertNotNull("$where: stock first", site)
            site!!.method.replaceInstruction(site.index - 1, "nop")
            val screen = site.method.searchBody().operations()
            val plan = context.resolveAdvancedSearch()
            assertTrue("$where: ${plan.missing}", plan.missing.orEmpty().contains("the chat screen's search bar"))
            assertNotNull("$where: the operators still work", plan.gate)
            assertNull(where, plan.bar)
            plan.apply()
            assertEquals("$where: the gate is in", ADVANCED_SEARCH_TAKES, send(context).searchBody()[0].origRef())
            assertEquals("$where: the screen is left alone", screen, site.method.searchBody().operations())
        }
    }

    private fun contextFor(build: File, without: String? = null): BytecodePatchContext =
        PatchContexts.of((ExtensionDex.classes() + advancedSearchHosts(build).filter { it.origType != without }).distinctBy { it.type })

    private fun snapshot(context: BytecodePatchContext, build: File, without: String? = null): Map<String, List<String>> =
        advancedSearchHosts(build).filter { it.origType != without }.map { it.type }
            .associateWith { type -> context.tgMutableClassDefBy(type).methods.map { stateDigest(it.operations()) } }

    private fun send(context: BytecodePatchContext): MutableMethod =
        context.tgMutableClassDefBy(CONNECTIONS_MANAGER).methods.single { it.origName == SEND_REQUEST_INTERNAL }

    private fun Method.operations() = searchBody().operations()

    /** What each instruction does, nops left out and every goto read alike, since an insert can widen one. */
    private fun List<Instruction>.operations(): List<Any?> = filter { it.opcode != Opcode.NOP }.map {
        val opcode = if (it.opcode == Opcode.GOTO_16 || it.opcode == Opcode.GOTO_32) Opcode.GOTO else it.opcode
        listOf(opcode, it.origRef())
    }

    companion object {
        internal val HOSTS = KeptClasses<String, ClassDef>()

        @AfterClass @JvmStatic fun letGo() = HOSTS.kept.clear()
    }
}

private fun Method.searchBody(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun Instruction.setsHint() = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setSearchFieldHint"
