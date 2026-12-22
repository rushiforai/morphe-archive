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
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * Board order when saving's Always ask for a board: the save router a pin page's Save goes through,
 * the grid's save, and the quick save experience check, each asking the extension before Pinterest
 * saves to your profile without the Save to sheet.
 */
@Category(FixtureTests::class)
class AlwaysAskForBoardFixtureTest {
    /** Board order's own classes, the three save paths, the board-restrict test and its enum, and the quick save check and its enum. */
    private fun read(build: File): List<ClassDef> {
        val found = FixtureDex.classesWhere(build, { true }) { method ->
            val strings = method.strings()
            (DEFAULT_BOARD_SORT in strings && method.fields().any { it.name == BOARD_PICKER_FIELDS }) ||
                BOARD_SORT_UTILS in strings || BOARD_RESTRICT in strings || QUICK_SAVE_SWITCH in strings || PICKER_EXTRA in strings
        }
        val user = PatchContexts.of(found).asCurrent { profileBoardSort() }.user.definingClass
        val restrict = found.flatMap { it.methods }.filter { BOARD_RESTRICT in it.strings() }.map { it.returnType }.toSet()
        val experiences = mutableSetOf<String>()
        FixtureDex.forEach(build) { dex ->
            for (owner in dex.classes) if (owner.fields.any { it.name == QUICKSAVE_EXPERIENCE && it.type == owner.type }) experiences += owner.type
        }
        val checks = FixtureDex.classesWhere(build, { true }) { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                method.parameters().let { it.size == 2 && it[0] == "Ljava/lang/String;" && it[1] in experiences }
        }
        return (found + checks + FixtureDex.classes(build, setOf(user) + restrict + experiences).values).distinctBy { it.type }
    }

    private fun mutableOf(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameters() == method.parameters() && it.returnType == method.returnType
        } as MutableMethod

    /** Where each branch of the patched [method] lands, by instruction index. */
    private fun landings(context: TestPatchContext, method: Method): Map<Int, Int> =
        mutableOf(context, method).implementation!!.instructions.withIndex()
            .filter { it.value is BuilderOffsetInstruction }
            .associate { it.index to (it.value as BuilderOffsetInstruction).target.location.index }

    /** The stock indexes that branch to [at] rather than falling into it. */
    private fun jumpsOnto(method: Method, at: Int): List<Int> {
        val flow = ControlFlow.of(method)
        return flow.normal.indices.filter { from -> from != at - 1 && at in flow.normal[from] }
    }

    private fun register(instruction: Instruction) = (instruction as OneRegisterInstruction).registerA

    @Test
    fun `each declared APK asks the extension before a Save skips the Save to sheet`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val targets = PatchContexts.of(classes).asCurrent { alwaysAskTargets() }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            boardOrderWhenSavingPatch.execute(context)
            for (flag in listOf("boardOrderWhenSaving", "boardPickerSort", "alwaysAskForBoard")) {
                assertEquals("${build.name}: $flag", 1, PinPageKit.flag(context, flag))
            }

            // The router: the sheet's opener goes to the extension, and a yes jumps straight to the opener's call.
            // Its Holiday finds save sits ahead of that, with three instructions of its own.
            val routed = targets.router.instructions()
            val router = PinPageKit.patched(context, targets.router)
            val holiday = targets.holiday
            assertTrue("${build.name}: the router still has its Holiday finds save", holiday != null)
            holiday!!
            val at = targets.routerAt + 3
            assertEquals(build.name, Opcode.IF_NEZ, routed[targets.routerAt].opcode)
            assertEquals(build.name, OPENS_PICKER_HOOK, PinPageKit.target(router[at]))
            assertEquals("${build.name}: the opener goes in", listOf(targets.picker), router[at].passed())
            assertEquals(build.name, Opcode.MOVE_RESULT, router[at + 1].opcode)
            assertEquals(build.name, Opcode.IF_NEZ, router[at + 2].opcode)
            assertEquals(build.name, register(router[at + 1]), register(router[at + 2]))
            assertNotEquals("${build.name}: the answer has its own register", targets.picker, register(router[at + 1]))
            assertEquals("${build.name}: the opener is still the call after the two flags",
                PinPageKit.target(routed[targets.pickerCall]), PinPageKit.target(router[targets.pickerCall + 6]))
            val routerLands = landings(context, targets.router)
            assertEquals("${build.name}: a yes opens the sheet", targets.pickerCall + 6, routerLands[at + 2])
            fun moved(from: Int) = from + (if (from >= holiday.at) 3 else 0) + (if (from >= targets.routerAt) 3 else 0)
            for (from in jumpsOnto(targets.router, targets.routerAt)) {
                assertEquals("${build.name}: what jumped to the flags comes through the hook", at, routerLands[moved(from)])
            }
            assertTrue("${build.name}: nothing skips the hook", routerLands.values.none { it == at + 3 })

            // A Holiday finds pin: a yes jumps where Pinterest's own check goes for any other feed.
            val h = holiday.at
            assertEquals(build.name, Opcode.IF_EQZ, routed[h].opcode)
            assertEquals(build.name, SKIPS_HOLIDAY_SAVE_HOOK, PinPageKit.target(router[h]))
            assertEquals(build.name, emptyList<Int>(), router[h].passed())
            assertEquals(build.name, Opcode.MOVE_RESULT, router[h + 1].opcode)
            assertEquals(build.name, Opcode.IF_NEZ, router[h + 2].opcode)
            assertEquals(build.name, register(router[h + 1]), register(router[h + 2]))
            assertEquals("${build.name}: Pinterest's check is untouched", register(routed[h]), register(router[h + 3]))
            assertNotEquals("${build.name}: the answer has its own register", register(routed[h]), register(router[h + 1]))
            assertEquals("${build.name}: a yes takes the usual path", moved(holiday.target), routerLands[h + 2])
            assertEquals("${build.name}: so does any other feed", moved(holiday.target), routerLands[h + 3])
            assertTrue("${build.name}: nothing skips the Holiday finds hook", routerLands.values.none { it == h + 1 || it == h + 2 })
            assertEquals("${build.name}: the router is otherwise Pinterest's", PinPageKit.kinds(routed),
                PinPageKit.kinds(router.take(h) + router.subList(h + 3, at) + router.drop(at + 3)))

            // The grid's save: a yes jumps to its own sheet code instead of the profile save.
            val gridded = targets.grid.instructions()
            val grid = PinPageKit.patched(context, targets.grid)
            val g = targets.gridAt
            assertEquals(build.name, Opcode.IF_NE, gridded[g].opcode)
            assertEquals(build.name, ASKS_FOR_BOARD_HOOK, PinPageKit.target(grid[g]))
            assertEquals(build.name, Opcode.MOVE_RESULT, grid[g + 1].opcode)
            assertEquals(build.name, Opcode.IF_NEZ, grid[g + 2].opcode)
            assertEquals(build.name, register(grid[g + 1]), register(grid[g + 2]))
            assertEquals(build.name, Opcode.IF_NE, grid[g + 3].opcode)
            val gridLands = landings(context, targets.grid)
            assertEquals("${build.name}: a yes opens the sheet", targets.gridPicker + 3, gridLands[g + 2])
            assertEquals("${build.name}: Pinterest's own test still opens it", targets.gridPicker + 3, gridLands[g + 3])
            assertTrue("${build.name}: nothing skips the hook", gridLands.values.none { it == g + 1 || it == g + 2 })
            assertEquals("${build.name}: the grid's save is otherwise Pinterest's", PinPageKit.kinds(gridded),
                PinPageKit.kinds(grid.take(g) + grid.drop(g + 3)))

            // The quick save check: a yes answers false at once, before anything else runs.
            val checked = targets.quicksave.instructions()
            val check = PinPageKit.patched(context, targets.quicksave)
            val experience = targets.quicksave.implementation!!.registerCount - 1
            assertEquals(build.name, listOf("Ljava/lang/String;"), targets.quicksave.parameters().take(1))
            assertEquals(build.name, DECLINES_QUICKSAVE_HOOK, PinPageKit.target(check[0]))
            assertEquals("${build.name}: the experience goes in", listOf(experience), check[0].passed())
            assertEquals(build.name, Opcode.MOVE_RESULT, check[1].opcode)
            assertEquals(build.name, Opcode.IF_EQZ, check[2].opcode)
            val answer = register(check[1])
            assertEquals(build.name, answer, register(check[2]))
            assertTrue("${build.name}: v$answer is a local", answer < experience - 1)
            assertEquals(build.name, Opcode.CONST_4, check[3].opcode)
            assertEquals(build.name, answer, register(check[3]))
            assertEquals(build.name, 0, (check[3] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(build.name, Opcode.RETURN, check[4].opcode)
            assertEquals(build.name, answer, register(check[4]))
            assertEquals("${build.name}: a no runs Pinterest's check", 5, landings(context, targets.quicksave)[2])
            assertEquals("${build.name}: the check is otherwise Pinterest's", PinPageKit.kinds(checked), PinPageKit.kinds(check.drop(5)))
        }
    }

    @Test
    fun `a missing stub refuses, and a missing save path leaves Always ask out with Pinterest's saves untouched`() {
        val classes = read(Fixtures.declaredBuilds().last())
        val targets = PatchContexts.of(classes).asCurrent { alwaysAskTargets() }
        val saves = listOf(targets.router, targets.grid, targets.quicksave)

        val noStub = PatchContexts.of(PinPageKit.extensionWithout("alwaysAskForBoard") + classes)
        val thrown = assertThrows(PatchException::class.java) { boardOrderWhenSavingPatch.execute(noStub) }
        assertTrue(thrown.message, thrown.message.orEmpty().contains("alwaysAskForBoard"))
        for (flag in listOf("boardOrderWhenSaving", "boardPickerSort")) assertEquals("no stub: $flag", 0, PinPageKit.flagOrZero(noStub, flag))
        for (method in saves) {
            assertEquals("no stub changed ${method.definingClass}->${method.name}",
                method.instructions().map { it.opcode }, PinPageKit.patched(noStub, method).map { it.opcode })
        }

        val experience = targets.quicksave.parameters()[1]
        val noQuicksave = classes.map { owner ->
            if (owner.type != experience) owner else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass,
                owner.interfaces, owner.sourceFile, owner.annotations, owner.fields.filter { it.name != QUICKSAVE_EXPERIENCE }, owner.methods)
        }
        val cases = linkedMapOf(
            "no quick save experience" to noQuicksave,
            "no grid save" to classes.filter { it.type != targets.grid.definingClass },
            "no save router" to classes.filter { it.type != targets.router.definingClass },
        )
        for ((reason, input) in cases) {
            val context = PatchContexts.of(ExtensionDex.classes() + input)
            boardOrderWhenSavingPatch.execute(context)
            assertEquals("$reason: board order still goes in", 1, PinPageKit.flag(context, "boardOrderWhenSaving"))
            assertEquals("$reason: boardPickerSort", 1, PinPageKit.flag(context, "boardPickerSort"))
            assertEquals("$reason: alwaysAskForBoard", 0, PinPageKit.flag(context, "alwaysAskForBoard"))
            val present = input.map { it.type }.toSet()
            for (method in saves.filter { it.definingClass in present }) {
                assertEquals("$reason changed ${method.definingClass}->${method.name}",
                    method.instructions().map { it.opcode }, PinPageKit.patched(context, method).map { it.opcode })
            }
        }
    }
}
