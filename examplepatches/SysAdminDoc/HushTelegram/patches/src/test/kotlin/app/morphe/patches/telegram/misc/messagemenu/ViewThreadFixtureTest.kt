/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** View Thread in every group (#161): the extension answers each linked-channel read in the message menu builder, and nothing else moves. */
class ViewThreadFixtureTest {
    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + MessageMenuFixtureTest().hosts(build))

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.site() = resolveMessageMenu()

    private fun Instruction.kind() = when (opcode) {
        Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
        else -> opcode
    }

    private fun Instruction.shape() = listOf(kind(), namedRegisters(), controlRef())

    /** Telegram's methods that call the hook, after the patch ran. */
    private fun callers(context: BytecodePatchContext, hook: String = VIEW_THREAD_HOOK): Int {
        var found = 0
        context.classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/hushtelegram/")) return@classDefForEach
            found += cls.methods.count { m -> m.controlBody().any { it.controlRef() == hook } }
        }
        return found
    }

    @Test fun `each linked-channel read before View Thread goes through the switch and the rest of the menu stays Telegram's`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.site()
            val builder = site.fill
            val choose = site.choose
            val plan = context.resolveViewThread(builder, choose, site.chat)
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val stock = ImmutableMethod.of(builder)
            val before = stock.controlBody()
            val reads = before.indices.filter { before[it].opcode == Opcode.IGET_BOOLEAN && before[it].controlRef() == VIEW_THREAD_HAS_LINK }
            val labels = before.indices.filter { before[it].loadsInt() && before[it].controlRef() == VIEW_THREAD_LABEL }
            assertTrue("$name: Telegram reads the linked channel in front of each View Thread", reads.isNotEmpty() && reads.size == labels.size)
            assertEquals("$name: the plan's sites are those reads", reads, plan.sites)
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            // The menu's own fill hook goes in at the return as well, so the stock part ends one instruction early.
            val after = builder.controlBody()
            val hooks = after.indices.filter { after[it].controlRef() == VIEW_THREAD_HOOK }
            assertEquals("$name: one hook per read", reads.size, hooks.size)
            val fill = after.indices.filter { after[it].controlRef() == FILL }
            assertEquals("$name: the menu's fill hook", 1, fill.size)
            val kept = after.filterIndexed { i, _ -> i !in fill && hooks.none { i == it || i == it + 1 } }
            assertEquals("$name: two instructions per read", before.size, kept.size)
            for (i in before.indices) assertEquals("$name: stock $i", before[i].shape(), kept[i].shape())

            val flow = ControlFlow.of(builder)
            for ((hook, read) in hooks.zip(reads)) {
                val register = (before[read] as OneRegisterInstruction).registerA
                assertEquals("$name: the read comes first", before[read].shape(), after[hook - 1].shape())
                assertEquals(Opcode.INVOKE_STATIC_RANGE, after[hook].opcode)
                assertEquals("$name: the hook gets Telegram's answer", listOf(register), after[hook].namedRegisters())
                assertEquals(Opcode.MOVE_RESULT, after[hook + 1].opcode)
                assertEquals("$name: and hands its own back", listOf(register), after[hook + 1].namedRegisters())
                assertEquals("$name: Telegram's branch reads it", Opcode.IF_NEZ, after[hook + 2].opcode)
                assertEquals(listOf(register), after[hook + 2].namedRegisters())
                // Nothing but the read itself leads into the hook.
                val into = after.indices.filter { hook in flow.normal[it] || hook in flow.exceptional[it] }
                assertEquals("$name: only the read leads into the hook", listOf(hook - 1), into)
            }
            assertEquals("$name: no other method calls the linked hook", 1, callers(context, VIEW_THREAD_HOOK))
            assertEquals("$name: open-thread root hook", 1, callers(context, VIEW_THREAD_ROOT_HOOK))
            assertEquals("$name: open-thread scroll hook", 1, callers(context, VIEW_THREAD_SCROLL_HOOK))
            val chooseAfter = choose.controlBody()
            val scrollCall = chooseAfter.indexOfFirst { it.controlRef() == VIEW_THREAD_SCROLL_HOOK }
            val rootCall = chooseAfter.indexOfFirst { it.controlRef() == VIEW_THREAD_ROOT_HOOK }
            assertTrue("$name: scrollToId runs before threadId so original msgId is still intact", scrollCall > 0 && rootCall == scrollCall + 2)
            assertEquals("$name: openDiscussion call follows null restoration", Opcode.INVOKE_VIRTUAL_RANGE, chooseAfter[rootCall + 4].opcode)
            assertEquals("$name: viewThread", 1L, context.flag("viewThread"))
            assertEquals("$name: messageMenuRepeat", 1L, context.flag("messageMenuRepeat"))
        }
    }

    @Test fun `a builder that no longer branches on the linked channel alone keeps Telegram's menu and the rest of the patch`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.site()
            val builder = site.fill
            val body = builder.controlBody()
            val read = body.indices.last { body[it].opcode == Opcode.IGET_BOOLEAN && body[it].controlRef() == VIEW_THREAD_HAS_LINK }
            // Telegram reading the flag the other way round isn't the gate the hook knows.
            val branch = body[read + 1]
            assertEquals(Opcode.IF_NEZ, branch.opcode)
            val skip = ControlFlow.of(builder).normal[read + 1].single { it != read + 2 }
            val implementation = builder.implementation!!
            implementation.replaceInstruction(read + 1,
                BuilderInstruction21t(Opcode.IF_EQZ, (branch as OneRegisterInstruction).registerA, implementation.newLabelForIndex(skip)))
            val missing = context.resolveViewThread(builder, site.choose, site.chat).missing
            assertTrue("$name: $missing", missing != null && "branches on the linked channel alone" in missing)
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "goes on without View Thread in every group" in warnings.single())
            assertEquals("$name: no linked hook anywhere", 0, callers(context, VIEW_THREAD_HOOK))
            assertEquals("$name: no root hook anywhere", 0, callers(context, VIEW_THREAD_ROOT_HOOK))
            assertTrue("$name: the build flag stays off", context.flag("viewThread") != 1L)
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
        }
    }
}
