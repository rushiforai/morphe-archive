/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.execute
import app.morphe.patches.pinterest.misc.extension.PatchLogCapture
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The title and the "..." button Pinterest draws under every pin in a grid (#57): the static step
 * that picks a grid pin's title, the grid cell step that calls it, and the step that picks the
 * button beside it.
 */
@Category(FixtureTests::class)
class GridPinsFixtureTest {
    private class Grid(val name: String, val classes: List<ClassDef>, val title: Method, val actions: Method)

    private fun read(build: File): Grid {
        val cells = FixtureDex.classesWhere(build, { true }) { "enabled_suppress_short_titles" in it.strings() }
        // A list of experiment names holds the string too, in a class initializer with no parameters.
        val cell = cells.flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes.isNotEmpty() && "enabled_suppress_short_titles" in it.strings()
        }
        val own = cell.parameters()
        val body = cell.instructions()
        val flag = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "enabled_suppress_short_titles" }
        val title = body.take(flag).filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .last { it.returnType == "Ljava/lang/String;" && it.parameters() == own }
        val owner = FixtureDex.classes(build, setOf(title.definingClass)).values.single()
        val source = owner.methods.single { it.name == title.name && it.parameters() == own }
        val reducers = cells.flatMap { it.methods }.filter { method ->
            method.strings().let { "overflow_top_padding" in it && "enabled_suppress_short_titles" in it }
        }
        val module = FixtureDex.classes(build, setOf(CLOSEUP_MODULE)).values.single()
        return Grid(build.name, (cells + owner + module).distinctBy { it.type }, source, reducers.single())
    }

    private fun overflowCheck(body: List<Instruction>): Int = body.indexOfFirst {
        it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).name == "Overflow"
    } - 1

    private fun registers(instruction: Instruction): List<Int> = when (instruction) {
        is RegisterRangeInstruction -> List(instruction.registerCount) { instruction.startRegister + it }
        is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE,
            instruction.registerF, instruction.registerG).take(instruction.registerCount)
        else -> emptyList()
    }

    private fun branchesTo(body: List<Instruction>, index: Int): List<Int> {
        val address = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
        return body.indices.filter { (body[it] as? OffsetInstruction)?.let { branch -> address[it] + branch.codeOffset == address[index] } == true }
    }

    @Test
    fun `each declared APK asks before a grid pin gets its title and before the button beside it is picked`() {
        for (grid in Fixtures.declaredBuilds().map(::read)) {
            val context = PatchContexts.of(ExtensionDex.classes() + grid.classes)
            val warnings = PatchLogCapture.warnings { hidePinDescriptionPatch.execute(context) }
            assertEquals("${grid.name}: $warnings", emptyList<String>(), warnings)
            for (flag in listOf("hidePinDescription", "pinDescription", "gridTitles", "gridMenuButton")) {
                assertEquals("${grid.name}: $flag", 1, PinPageKit.flag(context, flag))
            }

            val stockTitle = grid.title.implementation!!.instructions.toList()
            val title = PinPageKit.patched(context, grid.title)
            assertEquals(grid.name, TITLE_HOOK, PinPageKit.target(title[0]))
            assertEquals(grid.name, Opcode.MOVE_RESULT, title[1].opcode)
            val answer = (title[1] as OneRegisterInstruction).registerA
            assertEquals(grid.name, Opcode.IF_EQZ, title[2].opcode)
            assertEquals(grid.name, answer, (title[2] as OneRegisterInstruction).registerA)
            assertEquals("${grid.name}: a hidden title is an empty one", "", ((title[3] as ReferenceInstruction).reference as StringReference).string)
            assertEquals(grid.name, Opcode.RETURN_OBJECT, title[4].opcode)
            assertEquals("${grid.name}: Pinterest's title step runs when it's shown", 5,
                (title[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals("${grid.name}: Pinterest's title step follows", PinPageKit.kinds(stockTitle), PinPageKit.kinds(title.drop(5)))

            val stockActions = grid.actions.implementation!!.instructions.toList()
            val check = overflowCheck(stockActions)
            assertEquals(grid.name, Opcode.IF_EQZ, stockActions[check].opcode)
            val shown = (stockActions[check] as OneRegisterInstruction).registerA
            val arriving = branchesTo(stockActions, check)
            assertTrue("${grid.name}: the check is a branch landing", arriving.isNotEmpty())

            val actions = PinPageKit.patched(context, grid.actions)
            val hook = overflowCheck(actions) - 2
            assertEquals(grid.name, MENU_BUTTON_HOOK, PinPageKit.target(actions[hook]))
            assertEquals("${grid.name}: the hook reads the answer the check reads", listOf(shown), registers(actions[hook]))
            assertEquals(grid.name, Opcode.MOVE_RESULT, actions[hook + 1].opcode)
            assertEquals(grid.name, shown, (actions[hook + 1] as OneRegisterInstruction).registerA)
            assertEquals(grid.name, Opcode.IF_EQZ, actions[hook + 2].opcode)
            assertEquals("${grid.name}: every branch to the check now runs the hook first", arriving, branchesTo(actions, hook))
            assertEquals("${grid.name}: nothing skips the hook", emptyList<Int>(), branchesTo(actions, hook + 2))
            assertEquals("${grid.name}: nothing else changed", PinPageKit.kinds(stockActions),
                PinPageKit.kinds(actions.filterIndexed { at, _ -> at != hook && at != hook + 1 }))
        }
    }

    @Test
    fun `without the grid classes the pin page switch still goes in and the grid switches stay out`() {
        val grid = read(Fixtures.declaredBuilds().last())
        val withoutTitle = grid.classes.filterNot { it.type == grid.title.definingClass }
        val withoutActions = grid.classes.filterNot { it.type == grid.actions.definingClass }
        for ((reason, input, flags) in listOf(
            Triple("no title step", withoutTitle, listOf(0, 1)),
            Triple("no grid actions", withoutActions, listOf(1, 0)),
        )) {
            val context = PatchContexts.of(ExtensionDex.classes() + input)
            val warnings = PatchLogCapture.warnings { hidePinDescriptionPatch.execute(context) }
            assertEquals("$reason: $warnings", 1, warnings.size)
            assertEquals(reason, 1, PinPageKit.flag(context, "pinDescription"))
            assertEquals(reason, flags, listOf(PinPageKit.flag(context, "gridTitles"), PinPageKit.flag(context, "gridMenuButton")))
        }
    }

    private companion object {
        const val TITLE_HOOK = "Lapp/hushpinterest/extension/pinterest/ui/UiHooks;->hideGridTitles()Z"
        const val MENU_BUTTON_HOOK = "Lapp/hushpinterest/extension/pinterest/ui/UiHooks;->gridMenuButton(I)I"
    }
}
