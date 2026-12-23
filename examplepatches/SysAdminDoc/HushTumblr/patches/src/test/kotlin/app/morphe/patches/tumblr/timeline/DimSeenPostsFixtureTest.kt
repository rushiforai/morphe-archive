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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val HOLDER_BASE = "Landroidx/recyclerview/widget/RecyclerView\$d0;"

/** Dim seen posts in each declared build: a filled row and its card reach the extension once, in every post list. */
@Category(FixtureTests::class)
class DimSeenPostsFixtureTest {
    @Test
    fun `each declared build hands a row over once it's filled and its card is known`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(POST_LIST_FRAGMENT, TIMELINE_ADAPTER, ROW_HOLDER, HOLDER_BASE))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val row = context.resolvePostRow()
            val original = classes.getValue(row.binder.definingClass).methods
                .single { it.name == row.binder.name && it.parameterTypes == row.binder.parameterTypes }.instructionList()
            assertEquals("${build.name}: the view the holder was made with", "$HOLDER_BASE->a:Landroid/view/View;", row.view)
            assertTrue("${build.name}: the parent class fills the row first",
                original.take(row.at).any { it.opcode == Opcode.INVOKE_SUPER })
            val read = original[row.at - 1] as OneRegisterInstruction
            assertEquals("${build.name}: the card it just read", read.registerA, row.card)
            assertNotEquals(row.card, row.scratch)

            dimSeenPostsPatch.execute(context)

            val body = context.mutableClassDefBy(row.binder.definingClass).methods
                .single { it.name == row.binder.name && it.parameterTypes == row.binder.parameterTypes }.instructionList()
            assertEquals("${build.name}: one call", listOf(row.at + 1),
                body.indices.filter { body[it].methodRef()?.toString() == SEEN_ROW_HOOK })
            assertEquals(row.view, body[row.at].fieldRef().toString())
            assertEquals("${build.name}: the row, then its card", listOf(row.scratch, row.card), body[row.at + 1].namedRegisters())
            assertEquals("${build.name}: Tumblr's own code around it", original.map { it.opcode },
                body.filterIndexed { index, _ -> index != row.at && index != row.at + 1 }.map { it.opcode })
        }
        assertTrue(dashboardPagePatch in dimSeenPostsPatch.dependencies)
    }
}
