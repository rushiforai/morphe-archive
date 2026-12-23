/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.stories

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.apps.GET_CHAT_BY_ID
import app.morphe.patches.telegram.misc.apps.TL_CHAT
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private val STORY_ROW_HOST_CACHE = KeptClasses<String, ClassDef>()

/** The classes of [build] that log either of the story row's anchors: StoriesController in each build. */
internal fun storyRowHosts(build: File): List<ClassDef> = STORY_ROW_HOST_CACHE.hostsOf(build.path) {
    FixtureDex.classesWhere(build, { true }) { method -> method.body().any { it.loads(STORY_LIST_LOG) || it.loads(STORY_PEER_LOG) } }
}

/**
 * Only stories from chats you're in (#117). Telegram's story bar takes a channel or group in two
 * places, the whole story list and one peer's new stories, and each skips only a chat it can't
 * find. The check goes right after each lookup and hands back that same null for a chat you
 * aren't in, so Telegram's own skip does the rest.
 */
class StoriesRowFixtureTest {
    @Test fun `every declared build checks the chat at both places the story bar takes a channel or group in`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = contextFor(build)
            val plan = context.resolveStoryRow()
            assertNull("${build.name}: ${plan.missing}", plan.missing)
            assertEquals("${build.name}: the list and one peer's stories", listOf(STORY_LIST_LOG, STORY_PEER_LOG),
                plan.sites.map { site -> listOf(STORY_LIST_LOG, STORY_PEER_LOG).single { log -> site.method.body().any { it.loads(log) } } })
            val originals = plan.sites.map { ImmutableMethod.of(it.method) }
            assertNull("${build.name}: rehearsal", plan.rehearse())
            plan.apply()
            for ((site, original) in plan.sites.zip(originals)) assertChecked("${build.name} ${site.method.name}", original, site)
        }
    }

    @Test fun `a build whose story bar moved keeps both places stock and says why`() {
        class Case(val name: String, val reason: String, val change: (List<StoryRowSite>) -> Unit)
        val cases = listOf(
            Case("no list log", "0 methods log \"processAllStoriesResponse {\", not one") { sites ->
                val method = sites[0].method
                val log = method.body().indexOfFirst { it.loads(STORY_LIST_LOG) }
                method.replaceInstruction(log, "const-string v${method.body()[log].namedRegisters().single()}, \"elsewhere\"")
            },
            Case("no lookup", "one peer's new stories looks a chat up 0 times, not once") { sites ->
                val site = sites[1]
                site.method.replaceInstruction(site.result - 1, "nop")
                site.method.replaceInstruction(site.result, "const/4 v${site.register}, 0x0")
            },
            Case("the chat isn't kept", "the story list doesn't keep the chat it looked up") { sites ->
                sites[0].method.replaceInstruction(sites[0].result, "nop")
            },
            Case("no null test", "one peer's new stories no longer skips a chat it can't find") { sites ->
                sites[1].method.replaceInstruction(sites[1].result + 1, "nop")
            },
            // The check sits in front of Telegram's test, whose label stays on Telegram's instruction.
            Case("a jump onto the test", "something else jumps to where the story list tests the chat") { sites ->
                val site = sites[0]
                site.method.addInstructionsWithLabels(0, "goto/16 :hush_test", ExternalLabel("hush_test", site.method.getInstruction(site.result + 1)))
            },
        )
        for (build in Fixtures.declaredBuilds()) for (case in cases) {
            val where = "${build.name} ${case.name}"
            val context = contextFor(build)
            val stock = context.resolveStoryRow()
            assertNull("$where: stock first: ${stock.missing}", stock.missing)
            case.change(stock.sites)
            val before = snapshot(context, build)
            val plan = context.resolveStoryRow()
            assertTrue("$where: ${plan.missing}", plan.missing.orEmpty().contains(case.reason))
            assertTrue("$where: no place without its partner", plan.sites.isEmpty())
            assertEquals("$where: rehearsal says why", plan.missing, plan.rehearse())
            plan.apply()
            assertEquals("$where: nothing is edited", before, snapshot(context, build))
        }
    }

    private fun contextFor(build: File) = PatchContexts.of((ExtensionDex.classes() + storyRowHosts(build)).distinctBy { it.type })

    private fun snapshot(context: BytecodePatchContext, build: File): Map<String, List<List<Any?>>> =
        storyRowHosts(build).associate { host -> host.type to context.tgMutableClassDefBy(host.type).methods.map { it.operations() } }

    /** The lookup, the chat it keeps, the check on that chat and then Telegram's own null test, the rest as it was. */
    private fun assertChecked(where: String, original: Method, site: StoryRowSite) {
        val before = original.body()
        val after = site.method.body()
        val register = site.register
        assertEquals("$where: Telegram's lookup", GET_CHAT_BY_ID, before[site.result - 1].origRef())
        assertEquals("$where: keeps its chat", Opcode.MOVE_RESULT_OBJECT, before[site.result].opcode)
        assertEquals("$where: the chat's register", register, (before[site.result] as OneRegisterInstruction).registerA)
        assertTrue("$where: asks the extension", after[site.result + 1].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE))
        assertEquals("$where: about that chat", STORY_ROW_CHAT, after[site.result + 1].origRef())
        assertEquals("$where: about that chat", listOf(register), after[site.result + 1].namedRegisters())
        assertEquals("$where: keeps the answer", Opcode.MOVE_RESULT_OBJECT, after[site.result + 2].opcode)
        assertEquals("$where: in the chat's register", register, (after[site.result + 2] as OneRegisterInstruction).registerA)
        assertEquals("$where: as a chat again", Opcode.CHECK_CAST, after[site.result + 3].opcode)
        assertEquals("$where: as a chat again", register, (after[site.result + 3] as OneRegisterInstruction).registerA)
        assertEquals("$where: as a chat again", TL_CHAT, after[site.result + 3].origRef())
        assertEquals("$where: Telegram's null test comes next", operation(before[site.result + 1]), operation(after[site.result + 4]))
        val added = site.result + 1..site.result + 3
        assertEquals("$where: the rest is Telegram's", original.operations(),
            after.filterIndexed { index, _ -> index !in added }.filter { it.opcode != Opcode.NOP }.map(::operation))
        // Nothing lands inside the check or on the test after it: the only way in is the lookup.
        val flow = ControlFlow.of(site.method)
        for (index in flow.normal.indices) for (destination in flow.normal[index]) {
            if (destination in site.result + 1..site.result + 4) assertEquals("$where: $index jumps into the check", destination - 1, index)
        }
    }
}

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun Method.operations() = body().filter { it.opcode != Opcode.NOP }.map(::operation)
/** An insert can push a branch past a plain goto's reach, and dexlib2 widens it. */
private fun operation(instruction: Instruction): List<Any?> = listOf(
    instruction.opcode.let { if (it == Opcode.GOTO_16 || it == Opcode.GOTO_32) Opcode.GOTO else it },
    instruction.origRef(), instruction.namedRegisters())
private fun Instruction.loads(text: String) = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == text
