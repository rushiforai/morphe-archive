/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/** #30: Tumblr's own tab settings can hide every dashboard tab but For you. */
@Category(FixtureTests::class)
class HideForYouTabFixtureTest {
    private val flags = listOf("hideForYouTab", "forYouTab")

    /** The tab, and everything that asks a tab anything. */
    private fun context(build: File) =
        PatchContexts.of(ExtensionDex.classes() + FixtureDex.classesWhere(build, { true }) { method ->
            method.definingClass == DASHBOARD_TAB || method.instructionList().any { it.methodRef()?.definingClass == DASHBOARD_TAB }
        })

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method ->
                calls += method.instructionList().count { it.methodRef()?.toString() == DASHBOARD_TAB_HIDDEN_HOOK }
            }
        }
        return calls
    }

    @Test fun `each declared build asks the extension about a tab right before the dashboard keeps it`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.resolveVisibleTabs()
            val name = "${build.name}: ${found.method.definingClass}->${found.method.name}"
            val stock = patched(context, found.method).instructionList()

            assertEquals("$name asks the tab whether it's hidden", "$DASHBOARD_TAB->${found.getter}()Z", stock[found.asked].methodRef().toString())
            assertEquals("$name: Tumblr's answer decides", Opcode.IF_NEZ, stock[found.asked + 2].opcode)
            assertEquals(name, found.hidden, (stock[found.asked + 2] as OneRegisterInstruction).registerA)
            assertEquals("$name: the tab that's kept goes to the hook", found.tab, stock[found.asked + 3].namedRegisters()[1])
            val filled = (found.asked downTo 1).first { writesRegister(stock[it], found.tab) }
            assertEquals("$name: the tab comes off the list being walked", Opcode.MOVE_RESULT_OBJECT, stock[filled].opcode)
            assertEquals(name, "Ljava/util/Iterator;->next()Ljava/lang/Object;", stock[filled - 1].methodRef().toString())
            val skips = (stock[found.asked + 2] as BuilderOffsetInstruction).target.location.index
            assertTrue("$name: a hidden tab goes back for the next one", skips < found.asked)
            val before = opcodes(stock)

            hideForYouTabPatch.execute(context)

            val after = patched(context, found.method).instructionList()
            val at = found.asked + 2
            assertEquals("$name: the extension is asked", DASHBOARD_TAB_HIDDEN_HOOK, after[at].methodRef().toString())
            assertEquals(name, Opcode.INVOKE_STATIC, after[at].opcode)
            assertEquals("$name: with the tab and Tumblr's answer", listOf(found.tab, found.hidden), after[at].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[at + 1].opcode)
            assertEquals("$name: its answer goes where Tumblr's was", found.hidden, (after[at + 1] as OneRegisterInstruction).registerA)
            assertEquals("$name: and decides right after", Opcode.IF_NEZ, after[at + 2].opcode)
            assertEquals(name, found.hidden, (after[at + 2] as OneRegisterInstruction).registerA)
            assertEquals("$name: a hidden tab still goes back for the next one", skips,
                (after[at + 2] as BuilderOffsetInstruction).target.location.index)
            assertEquals("$name keeps every step of its own", before, opcodes(after.filterIndexed { i, _ -> i != at && i != at + 1 }))
            assertEquals("${build.name}: Tumblr's tab settings and its saved tabs ask the tab straight", 1, hookCalls(context))
            assertFlags(context, 1)
        }
    }

    /** The extension tells For you by these parts of a tab's description, in this order. */
    @Test fun `each declared build's tab describes itself the way the extension reads it`() {
        for (build in Fixtures.declaredBuilds()) {
            val tab = FixtureDex.classes(build, setOf(DASHBOARD_TAB)).getValue(DASHBOARD_TAB)
            val labels = tab.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }.instructionList().mapNotNull { it.stringRef() }
            assertEquals(build.name, listOf("Tab(id=", ", title=", ", description=", ", isHidden=", ", isMoveable=", ", isHideable=",
                ", timelineUri=", ", searchTimelineUri=", ", loggingId=", ", isNew=", ", lab=", ", isSponsored=", ", isPinnable=", ")"), labels)
            assertTrue("${build.name}: one getter answers whether a tab is hidden", hiddenGetterOf(tab, TAB_HIDDEN_LABEL) != null)
            assertEquals("${build.name}: a label the description doesn't print finds no getter", null, hiddenGetterOf(tab, ", isGone="))
        }
    }

    @Test fun `a dashboard that stops deciding on the tab's own answer refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.resolveVisibleTabs()
            val method = patched(context, found.method)
            method.addInstructions(found.asked + 2, "const/16 v${found.hidden}, 0x0")
            val before = opcodes(method.instructionList())
            assertThrows(PatchException::class.java) { hideForYouTabPatch.execute(context) }
            assertEquals(build.name, before, opcodes(patched(context, found.method).instructionList()))
            assertEquals(build.name, 0, hookCalls(context))
            assertFlags(context, 0)
        }
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
