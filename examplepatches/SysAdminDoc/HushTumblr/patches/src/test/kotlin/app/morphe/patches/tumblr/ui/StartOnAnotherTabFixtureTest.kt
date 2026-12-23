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
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** The extras Tumblr's screens pass each other, read by `BottomBarTabs.startTab` or by Tumblr after it. */
private const val FROM_LAUNCHER = "intent_extra_launched_from_launcher"
private const val NAMED_TAB = "initial_index"

/** Start on another tab in each declared build: the dashboard's place goes through the extension once. */
@Category(FixtureTests::class)
class StartOnAnotherTabFixtureTest {
    @Test
    fun `each declared build hands the dashboard's place to the extension before anything else names a tab`() {
        for (build in Fixtures.declaredBuilds()) {
            val launch = "Lcom/tumblr/ui/activity/JumpoffActivity;"
            val classes = FixtureDex.classes(build, setOf(ROOT_ACTIVITY, launch))
            assertTrue("${build.name}: the launch screen marks a launch from the icon",
                classes.getValue(launch).methods.any { FROM_LAUNCHER in it.strings() })
            assertTrue("${build.name}: the extension reads the same mark",
                ExtensionDex.classes().single { it.type == BOTTOM_BAR_TABS }.methods.any { FROM_LAUNCHER in it.strings() })
            assertTrue("${build.name}: an intent that names a tab still wins",
                classes.getValue(ROOT_ACTIVITY).methods.any { NAMED_TAB in it.strings() })
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val before = context.resolveStartTab()
            val opcodes = before.method.instructionList().map { it.opcode }

            startOnAnotherTabPatch.execute(context)

            val body = context.mutableClassDefBy(ROOT_ACTIVITY).methods
                .single { it.name == before.method.name && it.parameterTypes == before.method.parameterTypes }.instructionList()
            val at = before.index
            assertEquals(START_TAB_HOOK, body[at].methodRef().toString())
            assertEquals("${build.name}: the screen and the dashboard's place",
                listOf(before.method.implementation!!.registerCount - 2, before.register), body[at].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, body[at + 1].opcode)
            assertEquals(before.register, (body[at + 1] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: Tumblr's own code around it", opcodes,
                body.filterIndexed { index, _ -> index != at && index != at + 1 }.map { it.opcode })
            for (flag in listOf("startTab", "launchTab")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
        assertTrue(bottomBarTabsHookPatch in startOnAnotherTabPatch.dependencies)
    }
}
