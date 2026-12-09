/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.misc.settings

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.ui.VIEW_IDS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The bottom bar's long press in each declared build: one listener method opens search on Explore,
 * Tumblr's bar hands that listener to the Home tab by Home's view id, and the settings entry is
 * asked first thing in it, with the tab, returning its true answer and running Tumblr's own code
 * unchanged on false.
 */
@Category(FixtureTests::class)
class HomeTabLongPressFixtureTest {
    @Test
    fun `each declared build asks the settings entry first when a bottom bar tab is long pressed`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { method ->
                EXPLORE_LONG_PRESS in method.strings() || method.instructionList().any { it.readsHomeTabId() }
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val press = context.bottomBarLongPresses().single()

            // The listener is the one the bar gives Home: a method that reads Home's view id passes
            // it on, with that id, to whatever sets the tab's listeners.
            assertTrue("${build.name}: the bar hands this listener to the Home tab", classes.any { owner ->
                owner.methods.any { method ->
                    val body = method.instructionList()
                    val read = body.indexOfFirst { it.readsHomeTabId() }
                    read >= 0 && body.drop(read + 1).any { call ->
                        call.methodRef()?.parameterTypes?.map { it.toString() }?.contains(press.definingClass) == true
                    }
                }
            })

            val before = press.instructionList()
            assertTrue("${build.name}: the hook goes in", context.hookHomeTabLongPress())

            val patched = context.mutableClassDefBy(press.definingClass).methods
                .single { it.name == press.name && it.parameterTypes.map { p -> p.toString() } == press.parameterTypes.map { p -> p.toString() } }
            val body = patched.implementation!!.instructions.toList()
            assertEquals("${build.name}: four instructions added", before.size + 4, body.size)

            val ask = body[0]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, ask.opcode)
            assertEquals("${build.name}: the settings entry is asked", TAB_LONG_PRESS_HOOK, ask.methodRef()?.descriptor())
            val range = ask as RegisterRangeInstruction
            val tab = patched.implementation!!.registerCount - 1
            assertEquals("${build.name}: it gets the pressed tab, the listener's one parameter", tab, range.startRegister)
            assertEquals(build.name, 1, range.registerCount)

            val answer = body[1] as OneRegisterInstruction
            assertEquals(build.name, Opcode.MOVE_RESULT, body[1].opcode)
            assertTrue("${build.name}: the answer goes in a local", answer.registerA < tab - 1)
            assertEquals(build.name, Opcode.IF_EQZ, body[2].opcode)
            assertEquals("${build.name}: on false, Tumblr's own first instruction runs", 4,
                (body[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals("${build.name}: on true, the answer is returned", Opcode.RETURN, body[3].opcode)
            assertEquals(build.name, answer.registerA, (body[3] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: then Tumblr's own code, unchanged",
                before.map { it.opcode }, body.drop(4).map { it.opcode })
        }
    }

    private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.readsHomeTabId(): Boolean =
        opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == VIEW_IDS && it.name == HOME_TAB_ID } == true

    private companion object {
        const val HOME_TAB_ID = "dashboard_button_wrapper"
    }
}
