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
import app.morphe.patches.tumblr.timeline.hidePostsWithWordsPatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val CHIP = "Lcom/tumblr/ui/widget/t;"

/** Touch and hold a tag to hide it, in each declared build: the chip and its tag reach the extension once. */
@Category(FixtureTests::class)
class TagPressFixtureTest {
    @Test
    fun `each declared build hands a tag's chip over right after the tag is written on it`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(WRAPPED_TAGS, CHIP))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val hook = context.resolveTagChip()
            val before = hook.method.instructionList().map { it.opcode }
            assertTrue("${build.name}: Tumblr has no long press on a chip of its own",
                classes.values.flatMap { it.methods }.flatMap { it.instructionList() }
                    .none { it.methodRef()?.name == "setOnLongClickListener" })

            tagPressHookPatch.execute(context)

            val body = context.mutableClassDefBy(WRAPPED_TAGS).methods
                .single { it.name == hook.method.name && it.parameterTypes == hook.method.parameterTypes }.instructionList()
            val added = body.indices.filter { body[it].methodRef()?.toString() == TAG_PRESS_HOOK }
            assertEquals("${build.name}: one call", listOf(hook.index), added)
            val write = body[hook.index - 1]
            assertEquals(Opcode.INVOKE_VIRTUAL, write.opcode)
            assertEquals("${build.name}: the chip and the tag the call before it wrote",
                write.namedRegisters().take(2), body[hook.index].namedRegisters())
            assertEquals("${build.name}: Tumblr's own code around it", before,
                body.filterIndexed { index, _ -> index != hook.index }.map { it.opcode })
        }
        assertTrue(tagPressHookPatch in hidePostsWithWordsPatch.dependencies)
    }
}
