/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Restore the dashboard position in each declared build: a filled row reaches the place keeper beside Dim seen posts. */
@Category(FixtureTests::class)
class RestoreDashboardPlaceFixtureTest {
    @Test
    fun `each declared build hands a filled row to the place keeper and to Dim seen posts once each`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(POST_LIST_FRAGMENT, TIMELINE_ADAPTER, ROW_HOLDER,
                "Landroidx/recyclerview/widget/RecyclerView\$d0;"))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val row = context.resolvePostRow()
            val original = classes.getValue(row.binder.definingClass).methods
                .single { it.name == row.binder.name && it.parameterTypes == row.binder.parameterTypes }.instructionList()

            dimSeenPostsPatch.execute(context)
            restoreDashboardPlacePatch.execute(context)

            val body = context.mutableClassDefBy(row.binder.definingClass).methods
                .single { it.name == row.binder.name && it.parameterTypes == row.binder.parameterTypes }.instructionList()
            assertEquals("${build.name}: one call to the place keeper", listOf(row.at + 1),
                body.indices.filter { body[it].methodRef()?.toString() == PLACE_ROW_HOOK })
            assertEquals("${build.name}: Dim seen posts' call stays", listOf(row.at + 3),
                body.indices.filter { body[it].methodRef()?.toString() == SEEN_ROW_HOOK })
            assertEquals(row.view, body[row.at].fieldRef().toString())
            val scratch = (body[row.at] as OneRegisterInstruction).registerA
            assertEquals("${build.name}: the row, then its card", listOf(scratch, row.card), body[row.at + 1].namedRegisters())
            assertEquals("${build.name}: Tumblr's own code around both", original.map { it.opcode },
                body.filterIndexed { index, _ -> index !in row.at..row.at + 3 }.map { it.opcode })
        }
        assertTrue(dashboardPagePatch in restoreDashboardPlacePatch.dependencies)
    }
}
