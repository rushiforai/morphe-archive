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
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.settings.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * Hide blog header images in each declared build: every place a blog's page asks its theme whether
 * to show the header picture hands the answer to the extension and takes its answer back in the
 * same register, while the screens that edit, compare or save a blog's look keep asking the theme
 * straight.
 */
@Category(FixtureTests::class)
class BlogHeaderImagesFixtureTest {
    @Test
    fun `each declared build hands a blog page's header question to the extension and leaves the editors alone`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { method ->
                method.definingClass == BLOG_THEME || method.instructionList().any { instruction ->
                    instruction.methodRef()?.definingClass == BLOG_THEME ||
                        instruction.fieldRef()?.let { it.definingClass == LAYOUT_IDS && it.name == BLOG_DETAILS_LAYOUT } == true
                }
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val found = context.resolveBlogHeaderReads()
            assertNotNull("${build.name}: the reads are found", found)
            found!!

            val headerView = classes.single { owner ->
                owner.methods.any { method ->
                    method.instructionList().any { it.fieldRef()?.let { f -> f.definingClass == LAYOUT_IDS && f.name == BLOG_DETAILS_LAYOUT } == true }
                }
            }.type
            val owners = found.reads.map { it.method.definingClass }.toSet()
            assertTrue("${build.name}: the blog header asks", headerView in owners)
            assertTrue("${build.name}: the blog page around it asks", BLOG_PAGES_ACTIVITY in owners)
            assertTrue("${build.name}: your own blog's tab asks", OWN_BLOG_TAB in owners)
            assertEquals("${build.name}: one more owner, the blog theme helper", 4, owners.size)
            assertFalse("${build.name}: the editor of your own blog's look kept its answer",
                owners.any { it.startsWith("Lcom/tumblr/ui/widget/BlogDetailsEditorView") })
            found.reads.forEach { read ->
                assertFalse("${build.name}: ${read.method.name} compares or saves a theme",
                    SHOW_HEADER_KEY in read.method.strings())
            }

            val before = found.reads.associate { read -> read.key() to read.method.instructionList().size }
            context.hookBlogHeaderReads(found)

            for (read in found.reads) {
                val body = context.mutableClassDefBy(read.method.definingClass).methods
                    .single { it.name == read.method.name && it.parameterTypes.map { p -> p.toString() } == read.method.parameterTypes.map { p -> p.toString() } }
                    .instructionList()
                val at = read.index + 2 * found.reads.count { it.key() == read.key() && it.index < read.index }
                val asked = body[at - 2]
                assertEquals("${build.name}: the theme is asked first", found.getter.name, asked.methodRef()?.name)
                assertEquals(build.name, read.register, (body[at - 1] as OneRegisterInstruction).registerA)
                val hook = body[at]
                assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                assertEquals("${build.name}: the extension gets the answer", HEADER_SHOWN_HOOK, hook.methodRef()?.descriptor())
                assertEquals(build.name, read.register, (hook as RegisterRangeInstruction).startRegister)
                assertEquals(build.name, 1, hook.registerCount)
                assertEquals(build.name, Opcode.MOVE_RESULT, body[at + 1].opcode)
                assertEquals("${build.name}: its answer goes back where Tumblr's was",
                    read.register, (body[at + 1] as OneRegisterInstruction).registerA)
                val reads = found.reads.count { it.key() == read.key() }
                assertEquals("${build.name}: two instructions per read", before.getValue(read.key()) + 2 * reads, body.size)
            }

            // Everything that compares, saves or edits a theme still reads the getter straight.
            val hooked = found.reads.map { it.key() }.toSet()
            val askers = classes.filter { owner ->
                owner.methods.any { method ->
                    method.instructionList().any { it.methodRef()?.let { m -> m.definingClass == BLOG_THEME && m.name == found.getter.name } == true }
                }
            }
            assertTrue("${build.name}: the theme editors and savers ask too", askers.size > owners.size)
            for (owner in askers) {
                for (method in context.mutableClassDefBy(owner.type).methods) {
                    if (key(method.definingClass, method.name, method.parameterTypes) in hooked) continue
                    assertFalse("${build.name}: ${owner.type}->${method.name} got the hook",
                        method.instructionList().any { it.methodRef()?.descriptor() == HEADER_SHOWN_HOOK })
                }
            }
        }
    }

    private fun HeaderRead.key() = key(method.definingClass, method.name, method.parameterTypes)

    private fun key(owner: String, name: String, parameters: List<CharSequence>) =
        "$owner->$name(${parameters.joinToString("") { it.toString() }})"

    private companion object {
        const val LAYOUT_IDS = "Lcom/tumblr/R\$layout;"
    }
}
