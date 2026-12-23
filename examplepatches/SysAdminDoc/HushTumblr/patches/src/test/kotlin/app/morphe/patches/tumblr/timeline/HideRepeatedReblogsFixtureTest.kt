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
 * Hide repeated reblogs in each declared build: Post answers its own id and the ids of the posts it
 * came through, each through the getter its Moshi adapter writes under that key. What the rule takes
 * out is RepeatedReblogsTest's.
 */
@Category(FixtureTests::class)
class HideRepeatedReblogsFixtureTest {
    @Test
    fun `Hide repeated reblogs bridges the post's ids and turns its switch on`() {
        val types = setOf(POST_ID_BRIDGE.model, POST_ID_BRIDGE.adapter)
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the post and its adapter", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            postIdBridgePatch.execute(context)
            hideRepeatedReblogsPatch.execute(context)

            val post = context.mutableClassDefBy(POST)
            assertTrue("${build.name}: Post is a HushPostIds", HUSH_POST_IDS in post.interfaces)
            val getters = POST_ID_BRIDGE.getters.associate { getter ->
                getter.name to post.methods.single { it.name == getter.name }.instructionList()[0].methodRef().toString()
            }
            assertEquals("${build.name}: three different ids", 3, getters.values.toSet().size)
            assertEquals("${build.name}: the root", "$POST->N0()Ljava/lang/String;", getters["hushReblogRootId"])
            assertEquals("${build.name}: the parent", "$POST->I0()Ljava/lang/String;", getters["hushReblogParentId"])
            for (flag in listOf("hideRepeatedReblogs", "repeatedReblogs")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
        assertTrue(dashboardPagePatch in hideRepeatedReblogsPatch.dependencies)
    }
}
