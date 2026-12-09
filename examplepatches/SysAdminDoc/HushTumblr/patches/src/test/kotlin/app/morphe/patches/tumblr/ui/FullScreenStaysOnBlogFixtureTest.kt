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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/** #28: a post opened full screen from a blog swiped on into related posts from all over Tumblr. */
@Category(FixtureTests::class)
class FullScreenStaysOnBlogFixtureTest {
    private val flags = listOf("fullScreenStaysOnBlog", "blogViewer")

    private fun Instruction.buildsTheViewer(): Boolean = opcode == Opcode.INVOKE_DIRECT_RANGE && methodRef()?.let {
        it.name == "<init>" && (it.definingClass == VIDEO_HUB_PARAMS || it.definingClass == IMAGE_HUB_PARAMS)
    } == true

    private fun readsTheImageLimit(method: Method): Boolean = method.instructionList().any { step ->
        step.opcode == Opcode.SGET && step.fieldRef()?.let { it.definingClass == TUMBLR_ARRAYS && it.name == IMAGE_LIMIT_MESSAGE } == true
    }

    /** The viewer's openers and Tumblr's OkHttp, and with [images] what More images per post reads too. */
    private fun context(build: File, images: Boolean = false) =
        PatchContexts.of(ExtensionDex.classes() + FixtureDex.classesWhere(build, { true }) { method ->
            method.instructionList().any { it.buildsTheViewer() } || method.definingClass.startsWith("Lokhttp3/") ||
                images && readsTheImageLimit(method)
        })

    private fun clientBuild(context: BytecodePatchContext): Method =
        context.mutableClassDefBy(CLIENT_BUILDER).methods.single { it.name == "build" && it.parameterTypes.isEmpty() }

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun Instruction.installs(hook: String, self: Int): Boolean =
        opcode == Opcode.INVOKE_STATIC && methodRef().toString() == hook && namedRegisters() == listOf(self)

    @Test fun `each opener hands over its screen first and its first page's address right before the params`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveBlogViewer()
            val openers = listOf(plan.video, plan.image)
            for (opener in openers) {
                assertEquals("${build.name}: the params take the blog, then the post", opener.post - 1, opener.blog)
                assertEquals("${build.name}: and the address after them", true, opener.address > opener.post)
            }
            val before = openers.map { opcodes(it.method.instructionList()) }
            val client = opcodes(clientBuild(context).instructionList())

            fullScreenStaysOnBlogPatch.execute(context)

            for ((k, opener) in openers.withIndex()) {
                val after = opener.method.instructionList()
                val name = "${build.name}: ${opener.method.definingClass}->${opener.method.name}"
                assertEquals("$name hands over its screen first", BLOG_VIEWER_OPENING_HOOK, after[0].methodRef().toString())
                assertEquals(name, listOf(opener.screen), after[0].namedRegisters())
                assertEquals("$name: the screen is its last parameter", opener.method.implementation!!.registerCount - 1, opener.screen)
                val at = opener.build + 1
                assertEquals("$name: the address goes through the extension", BLOG_VIEWER_CONTENT_HOOK, after[at].methodRef().toString())
                assertEquals(name, listOf(opener.blog, opener.post, opener.address), after[at].namedRegisters())
                assertEquals(name, Opcode.MOVE_RESULT_OBJECT, after[at + 1].opcode)
                assertEquals("$name: the params take the extension's address", opener.address, (after[at + 1] as OneRegisterInstruction).registerA)
                assertEquals("$name: the params are built right after", true, after[at + 2].buildsTheViewer())
                assertEquals("$name keeps every step of its own", before[k],
                    opcodes(after.filterIndexed { i, _ -> i != 0 && i != at && i != at + 1 }))
            }
            val patched = clientBuild(context)
            val self = patched.implementation!!.registerCount - 1
            assertEquals("${build.name}: OkHttpClient.Builder.build() hands itself to the blog pages first", true,
                patched.instructionList().first().installs(BLOG_VIEWER_PAGES_HOOK, self))
            assertEquals("${build.name}: OkHttpClient.Builder.build() keeps every step of its own",
                client, opcodes(patched.instructionList()).drop(1))
            assertFlags(context, 1)
        }
    }

    @Test fun `with More images per post too, the client builder hands itself to both`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build, images = true)
            val client = opcodes(clientBuild(context).instructionList())
            moreImagesPerPostPatch.execute(context)
            fullScreenStaysOnBlogPatch.execute(context)
            val patched = clientBuild(context)
            val self = patched.implementation!!.registerCount - 1
            val steps = patched.instructionList()
            assertEquals(build.name, setOf(BLOG_VIEWER_PAGES_HOOK, UPLOAD_SPLIT_HOOK), steps.take(2).map { it.methodRef().toString() }.toSet())
            assertEquals("${build.name}: both handed the builder", true,
                steps.take(2).all { it.opcode == Opcode.INVOKE_STATIC && it.namedRegisters() == listOf(self) })
            assertEquals(build.name, client, opcodes(steps).drop(2))
            assertFlags(context, 1)
        }
    }

    @Test fun `an opener that stops handing the viewer the post's id refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveBlogViewer()
            plan.image.method.addInstructions(plan.image.build, "const-string v${plan.image.post}, \"0\"")
            val video = opcodes(plan.video.method.instructionList())
            val image = opcodes(plan.image.method.instructionList())
            val client = opcodes(clientBuild(context).instructionList())
            assertThrows(PatchException::class.java) { fullScreenStaysOnBlogPatch.execute(context) }
            assertEquals(build.name, video, opcodes(plan.video.method.instructionList()))
            assertEquals(build.name, image, opcodes(plan.image.method.instructionList()))
            assertEquals(build.name, client, opcodes(clientBuild(context).instructionList()))
            assertFlags(context, 0)
        }
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
