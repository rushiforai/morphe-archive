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
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * Hide asks in each declared build: Post and ReblogTrail answer their layout through the getter each
 * Moshi adapter writes under "layout", and Tumblr still keeps the ask part's class by the name the
 * extension compares. What the rule takes out is DashboardPostsTest's.
 */
@Category(FixtureTests::class)
class HideAsksFixtureTest {
    @Test
    fun `Hide asks bridges the layouts of a post and its trail and turns its switch on`() {
        val types = ASK_LAYOUT_BRIDGES.flatMap { listOf(it.model, it.adapter) }.toSet() + TRAIL_ASK_LAYOUT
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the models, their adapters and the ask layout", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            askLayoutBridgePatch.execute(context)
            hideAsksPatch.execute(context)

            for (bridge in ASK_LAYOUT_BRIDGES) {
                val model = context.mutableClassDefBy(bridge.model)
                assertTrue("${build.name}: ${bridge.model} is a HushLayout", HUSH_LAYOUT in model.interfaces)
                val call = model.methods.single { it.name == "hushLayout" }.instructionList()[0].methodRef()!!
                assertEquals("${build.name}: ${bridge.model} answers its own getter", bridge.model, call.definingClass)
                assertEquals("${build.name}: ${bridge.model}'s layout is a list", "Ljava/util/List;", call.returnType)
            }
            for (flag in listOf("hideAsks", "askPosts")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
        assertTrue(dashboardPagePatch in hideAsksPatch.dependencies)
        assertTrue(askLayoutBridgePatch in hideAsksPatch.dependencies)
    }
}
