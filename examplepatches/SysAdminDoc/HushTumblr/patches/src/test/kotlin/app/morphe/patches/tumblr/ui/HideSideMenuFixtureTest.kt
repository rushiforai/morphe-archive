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
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The side menu's builder in each declared build. Explore, Communities, Activity, TumblrMart and Go
 * Premium each have their `List.add` swapped for their own hook, on the same list and row, while
 * Home, Messages, Inbox, You and Settings keep Tumblr's add and the rest of the method is unchanged.
 * The patch turns its switch and both targets on. The flag's claim is FlagPatchesFixtureTest's.
 */
@Category(FixtureTests::class)
class HideSideMenuFixtureTest {
    @Test
    fun `each declared build sends the five hidden places' rows through their hooks`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { method ->
                method.instructionList().any { it.fieldRef()?.let { f -> f.definingClass == CORE_STRINGS && f.name == SIDE_MENU_HOME } == true }
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val sites = context.resolveSideMenuRows()
            assertEquals("${build.name}: the hooked rows, in Tumblr's order",
                listOf(SIDE_MENU_EXPLORE_HOOK, SIDE_MENU_COMMUNITIES_HOOK, SIDE_MENU_ACTIVITY_HOOK, SIDE_MENU_TUMBLRMART_HOOK,
                    SIDE_MENU_PREMIUM_HOOK), sites.map { it.hook })
            val method = sites.first().method
            val key = "${method.definingClass}->${method.name}"
            val before = method.instructionList()
            val adds = before.indices.filter { before[it].isAdd() }
            assertEquals("$key: eleven rows, five of them hooked", 11, adds.size)

            hideSideMenuPatch.execute(context)

            val after = context.mutableClassDefBy(method.definingClass).methods
                .single { it.name == method.name && it.parameterTypes.isEmpty() }
                .instructionList()
            assertEquals("$key: nothing added or removed", before.size, after.size)
            for (site in sites) {
                assertEquals("$key@${site.at}", Opcode.INVOKE_STATIC, after[site.at].opcode)
                assertEquals("$key@${site.at}: the hook", site.hook, after[site.at].call())
                assertEquals("$key@${site.at}: the same list and row", before[site.at].namedRegisters(), after[site.at].namedRegisters())
            }
            val hooked = sites.map { it.at }.toSet()
            for (at in before.indices.filter { it !in hooked }) {
                assertEquals("$key@$at: Tumblr's own code", before[at].opcode, after[at].opcode)
                assertEquals("$key@$at: Tumblr's own call", before[at].methodRef()?.toString(), after[at].methodRef()?.toString())
            }
            assertEquals("$key: Home, Saved, Messages, Inbox, You and Settings keep Tumblr's add", 6, after.count { it.isAdd() })
            for (flag in listOf("hideSideMenu", "sideMenuFlags", "sideMenuRows")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    private fun Instruction.isAdd(): Boolean =
        opcode == Opcode.INVOKE_INTERFACE && methodRef()?.let { it.definingClass == "Ljava/util/List;" && it.name == "add" } == true

    private fun Instruction.call(): String? = methodRef()?.let { ref ->
        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
    }
}
