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
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.rootmute.DASHBOARD_HOST
import app.morphe.util.namedRegisters
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/** #32: the dashboard's row of tabs, whatever it holds, and the button at its end that edits them. */
@Category(FixtureTests::class)
class HideDashboardTabRowFixtureTest {
    private val flags = listOf("hideDashboardTabRow", "dashboardTabRow")

    /** The dashboard's host fragment, and the extension. */
    private fun context(build: File) =
        PatchContexts.of(ExtensionDex.classes() + FixtureDex.classesWhere(build, { true }) { it.definingClass == DASHBOARD_HOST })

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext, hook: String): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method -> calls += method.instructionList().count { it.methodRef()?.toString() == hook } }
        }
        return calls
    }

    @Test fun `each declared build hides the row where it lands and asks before it shows the edit tabs button`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.resolveTabRow()
            val made = patched(context, sites.made)
            val name = "${build.name}: ${made.definingClass}->${made.name}"
            val stock = made.instructionList()

            assertEquals("$name asks for the row of tabs", TAB_LAYOUT, stock[sites.row - 2].methodRef()?.returnType)
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, stock[sites.row - 1].opcode)
            assertEquals(name, sites.tabs, (stock[sites.row - 1] as OneRegisterInstruction).registerA)
            // The row the hook gets is the row Tumblr ties to the pages, which is what keeps them swiping.
            val tied = stock.indexOfFirst { step ->
                step.opcode == Opcode.INVOKE_DIRECT && step.methodRef()?.let {
                    it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == TAB_LAYOUT
                } == true
            }
            assertTrue("$name ties a row of tabs to its pages after the hook", tied > sites.row)
            assertEquals("$name ties the row the hook gets", sites.tabs, stock[tied].namedRegisters()[1])
            assertTrue("$name keeps the row in its register until then", (sites.row until tied).none { writesRegister(stock[it], sites.tabs) })

            val host = context.classDefBy(DASHBOARD_HOST)
            val button = editTabsField(host, sites.made)
            assertNotNull("$name keeps its edit tabs button in a field", button)
            assertEquals(name, "Landroid/widget/ImageView;", button!!.type)
            val shower = patched(context, sites.shower)
            val showerName = "${build.name}: ${shower.definingClass}->${shower.name}"
            assertTrue("$showerName is an instance method", !shower.isStatic())
            assertTrue("$showerName reads the button", shower.instructionList().any {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.name == button.name })
            val madeBefore = opcodes(stock)
            val showerBefore = opcodes(shower.instructionList())

            hideDashboardTabRowPatch.execute(context)

            val after = patched(context, sites.made).instructionList()
            assertEquals("$name: the extension gets the row", HIDE_TAB_ROW_HOOK, after[sites.row].methodRef().toString())
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[sites.row].opcode)
            assertEquals("$name: in the register it landed in", listOf(sites.tabs), after[sites.row].namedRegisters())
            assertEquals("$name keeps every step of its own", madeBefore, opcodes(after.filterIndexed { i, _ -> i != sites.row }))

            val asked = patched(context, sites.shower).instructionList()
            assertEquals("$showerName: the extension is asked first", SKIP_EDIT_TABS_HOOK, asked[0].methodRef().toString())
            assertEquals(showerName, Opcode.INVOKE_STATIC, asked[0].opcode)
            assertEquals("$showerName: with nothing", emptyList<Int>(), asked[0].namedRegisters())
            assertEquals(showerName, Opcode.MOVE_RESULT, asked[1].opcode)
            assertEquals(showerName, Opcode.IF_EQZ, asked[2].opcode)
            assertEquals("$showerName: the answer is what's tested",
                (asked[1] as OneRegisterInstruction).registerA, (asked[2] as OneRegisterInstruction).registerA)
            assertEquals("$showerName: true returns at once", Opcode.RETURN_VOID, asked[3].opcode)
            assertEquals("$showerName: false goes on to Tumblr's own first step", 4,
                (asked[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals("$showerName keeps every step of its own", showerBefore, opcodes(asked.drop(4)))
            assertEquals(build.name, 1, hookCalls(context, HIDE_TAB_ROW_HOOK))
            assertEquals(build.name, 1, hookCalls(context, SKIP_EDIT_TABS_HOOK))
            assertFlags(context, 1)
        }
    }

    @Test fun `a dashboard that asks for its row of tabs twice refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.resolveTabRow()
            val made = patched(context, sites.made)
            val getter = made.instructionList()[sites.row - 2].methodRef()
            made.addInstructions(0, "invoke-virtual {p0}, $getter\nmove-result-object v0")
            assertRefusedUntouched(context, sites)
        }
    }

    @Test fun `a second reader of the edit tabs button refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.resolveTabRow()
            val button = editTabsField(context.classDefBy(DASHBOARD_HOST), sites.made)!!
            // A local in v0 and this in a register the two-register iget can name.
            val other = context.mutableClassDefBy(DASHBOARD_HOST).methods.first { method ->
                val registers = method.implementation?.registerCount ?: 0
                !method.isStatic() && registers > method.parameterTypes.size + 1 && registers <= 16 &&
                    !method.sameAs(sites.made) && !method.sameAs(sites.shower)
            }
            other.addInstructions(0, "iget-object v0, p0, $button")
            assertRefusedUntouched(context, sites)
        }
    }

    private fun assertRefusedUntouched(context: BytecodePatchContext, sites: TabRowSites) {
        val made = opcodes(patched(context, sites.made).instructionList())
        val shower = opcodes(patched(context, sites.shower).instructionList())
        assertThrows(PatchException::class.java) { hideDashboardTabRowPatch.execute(context) }
        assertEquals(made, opcodes(patched(context, sites.made).instructionList()))
        assertEquals(shower, opcodes(patched(context, sites.shower).instructionList()))
        assertEquals(0, hookCalls(context, HIDE_TAB_ROW_HOOK))
        assertEquals(0, hookCalls(context, SKIP_EDIT_TABS_HOOK))
        assertFlags(context, 0)
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
