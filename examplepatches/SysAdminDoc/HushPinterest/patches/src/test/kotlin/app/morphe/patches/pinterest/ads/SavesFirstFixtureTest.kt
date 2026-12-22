/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.ui.PinPageKit
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.parameters
import app.morphe.patches.pinterest.ui.passed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The board tab enum and every class with a method taking a tab after one other argument, the
 * board's tab select among them. [FeedFixtureTest] reads these too, so Filter feed finds the
 * select there without a warning.
 */
internal fun boardTabClasses(build: File): List<ClassDef> {
    val tabs = mutableSetOf<String>()
    FixtureDex.forEach(build) { dex -> for (owner in dex.classes) if (owner.isBoardTabEnum()) tabs += owner.type }
    val takers = FixtureDex.classesWhere(build, { true }) { method ->
        method.parameters().let { it.size == 2 && it[1] in tabs }
    }
    return (FixtureDex.classes(build, tabs).values + takers).distinctBy { it.type }
}

/**
 * Filter feed's Open boards on All saves: the board's tab select asks the extension first, so a
 * board whose "Show recommendations first" is on stays on All saves, where it opened.
 */
@Category(FixtureTests::class)
class SavesFirstFixtureTest {
    /** Where each branch of the patched [method] lands, by instruction index. */
    private fun landings(context: TestPatchContext, method: Method): Map<Int, Int> =
        context.mutable(method).implementation!!.instructions.withIndex()
            .filter { it.value is BuilderOffsetInstruction }
            .associate { it.index to (it.value as BuilderOffsetInstruction).target.location.index }

    private fun register(instruction: Instruction) = (instruction as OneRegisterInstruction).registerA

    @Test
    fun `each declared APK asks the extension before an open board moves to another tab`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = boardTabClasses(build)
            val tabs = classes.filter { it.isBoardTabEnum() }
            assertEquals("${build.name}: board tab enums", 1, tabs.size)
            val tab = tabs.single()
            assertEquals(build.name, setOf("Ideas", "Saves", "Shop"), tab.fields.filter { it.type == tab.type }.map { it.name }.toSet())

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val target = context.asCurrent { savesFirstOrNull() }!!
            val select = target.select
            val stock = select.instructions()
            assertEquals(build.name, tab.type, select.parameters().last())
            assertTrue("${build.name}: the select asks whether the board has the tab",
                stock.any { PinPageKit.target(it) == "Ljava/util/List;->contains(Ljava/lang/Object;)Z" })
            context.asCurrent { installSavesFirst(target) }

            // The tab goes to the hook before anything else runs, and a yes returns before Pinterest moves the board.
            val patched = PinPageKit.patched(context, select)
            val frame = select.implementation!!.registerCount
            val tabRegister = frame - 1
            assertEquals(build.name, STAYS_ON_SAVES_HOOK, PinPageKit.target(patched[0]))
            assertEquals("${build.name}: the tab goes in", listOf(tabRegister), patched[0].passed())
            assertEquals(build.name, Opcode.MOVE_RESULT, patched[1].opcode)
            assertEquals(build.name, Opcode.IF_EQZ, patched[2].opcode)
            val answer = register(patched[1])
            assertEquals(build.name, answer, register(patched[2]))
            assertTrue("${build.name}: v$answer is a local", answer < frame - 3)
            assertEquals(build.name, Opcode.RETURN_VOID, patched[3].opcode)
            assertEquals("${build.name}: a no runs Pinterest's select", 4, landings(context, select)[2])
            assertEquals("${build.name}: the select is otherwise Pinterest's", PinPageKit.kinds(stock), PinPageKit.kinds(patched.drop(4)))

            // Only the select asks: the board options sheet's own tab state stays Pinterest's.
            for (owner in classes) {
                for (method in context.mutableClassDefBy(owner.type).methods) {
                    if (method.name == select.name && method.definingClass == select.definingClass &&
                        method.parameters() == select.parameters()) continue
                    assertTrue("${build.name}: $method asks the extension", method.calls().none { "$it" == STAYS_ON_SAVES_HOOK })
                }
            }

            context.asCurrent { installSavesFirst(target) }
            assertEquals("${build.name}: the hook goes in once", 1,
                PinPageKit.patched(context, select).count { PinPageKit.target(it) == STAYS_ON_SAVES_HOOK })
        }
    }

    @Test
    fun `no tab enum means nothing to find, and a tab enum without its select refuses`() {
        val classes = boardTabClasses(Fixtures.declaredBuilds().last())
        val tab = classes.single { it.isBoardTabEnum() }
        assertNull(PatchContexts.of(classes.filter { it.type != tab.type }).asCurrent { savesFirstOrNull() })

        val select = PatchContexts.of(classes).asCurrent { savesFirstOrNull() }!!.select
        val noSelect = PatchContexts.of(classes.filter { it.type != select.definingClass })
        val thrown = assertThrows(PatchException::class.java) { noSelect.asCurrent { savesFirstOrNull() } }
        assertTrue(thrown.message, thrown.message.orEmpty().contains("the board's tab select"))
    }
}
