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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * #24: every place Tumblr folds text away hands its answer, or its view, to the extension, and
 * nothing else in those methods moves.
 */
@Category(FixtureTests::class)
class UnfoldLongTextFixtureTest {
    private val flags = listOf("unfoldLongText", "longText")

    /** The description's height runnable, which the patch reads to find the expanded flag. */
    private val heightRunnable = EXPANDABLE_TEXT.removeSuffix(";") + "\$c;"

    private fun context(build: java.io.File) = PatchContexts.of(classes(build))

    private fun classes(build: java.io.File) = ExtensionDex.classes() + FixtureDex.classes(
        build,
        setOf(POST_COMPOSER, POST_CARD_BINDER, EXPANDABLE_TEXT, heightRunnable, TV_CAPTION, NOTE_PREVIEW),
    ).values

    /** The method's own steps, leaving out the ones at [added]. */
    private fun opcodes(method: Method, added: Set<Int> = emptySet()): List<Opcode> =
        method.instructionList().filterIndexed { at, _ -> at !in added }.map { it.opcode }.filter { it != Opcode.NOP }

    private fun Instruction.hands(hook: String, registers: List<Int>): Boolean {
        if (opcode != Opcode.INVOKE_STATIC) return false
        val called = methodRef() ?: return false
        if ("${called.definingClass}->${called.name}(${called.parameterTypes.joinToString("")})${called.returnType}" != hook) return false
        val call = this as FiveRegisterInstruction
        return listOf(call.registerC, call.registerD, call.registerE).take(call.registerCount) == registers
    }

    private fun Method.self(): Int = implementation!!.registerCount - parameterTypes.size - 1

    private fun assertAnswer(build: String, site: AnswerSite, hook: String, test: Opcode, steps: List<Opcode>) {
        val built = site.method.instructionList()
        assertTrue("$build ${site.method.definingClass}: the hook takes the answer Tumblr just read",
            built[site.at].hands(hook, listOf(site.answer)))
        val moved = built[site.at + 1]
        assertEquals(Opcode.MOVE_RESULT, moved.opcode)
        assertEquals("$build: the hook's answer goes back where Tumblr reads it", site.answer, (moved as OneRegisterInstruction).registerA)
        val branch = built[site.at + 2]
        assertEquals("$build: Tumblr's own branch decides on the hook's answer", test, branch.opcode)
        assertEquals(site.answer, (branch as OneRegisterInstruction).registerA)
        assertEquals("$build ${site.method.definingClass}: every step of its own stays",
            steps, opcodes(site.method, setOf(site.at, site.at + 1)))
    }

    private fun assertFirst(build: String, method: Method, at: Int, hook: String, steps: List<Opcode>) {
        val built = method.instructionList()
        assertTrue("$build ${method.definingClass}: the view goes to the hook", built[at].hands(hook, listOf(method.self())))
        assertEquals("$build ${method.definingClass}: every step of its own stays", steps, opcodes(method, setOf(at)))
    }

    @Test fun `every fold goes through the extension, and nothing else moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveUnfoldLongText()
            assertEquals(POST_COMPOSER, plan.authorCut.method.definingClass)
            assertEquals(POST_CARD_BINDER, plan.opened.method.definingClass)
            assertEquals(EXPANDABLE_TEXT, plan.description.definingClass)
            assertEquals(TV_CAPTION, plan.caption.definingClass)
            assertEquals(NOTE_PREVIEW, plan.note.definingClass)
            val cutSteps = opcodes(plan.authorCut.method)
            val openedSteps = opcodes(plan.opened.method)
            val descriptionSteps = opcodes(plan.description)
            val captionSteps = opcodes(plan.caption)
            val noteSteps = opcodes(plan.note)

            unfoldLongTextPatch.execute(context)

            assertAnswer(build.name, plan.authorCut, AUTHOR_CUT_HOOK, Opcode.IF_EQZ, cutSteps)
            assertAnswer(build.name, plan.opened, OPENED_HOOK, Opcode.IF_NEZ, openedSteps)
            val description = plan.description.instructionList()
            assertEquals("${build.name}: the text is set before the hook", Opcode.INVOKE_SUPER, description[0].opcode)
            assertFirst(build.name, plan.description, 1, DESCRIPTION_HOOK, descriptionSteps)
            assertEquals("${build.name}: the height runnable is made after the hook", Opcode.NEW_INSTANCE, description[2].opcode)
            assertFirst(build.name, plan.caption, 0, TV_CAPTION_HOOK, captionSteps)
            assertFirst(build.name, plan.note, 0, NOTE_PREVIEW_HOOK, noteSteps)
            assertFlags(context, 1)
        }
    }

    @Test fun `a height cut check of another shape refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveUnfoldLongText()
            // The answer Tumblr reads dropped: the check no longer decides on whether the post was opened.
            plan.opened.method.replaceInstruction(plan.opened.at - 1, "nop")
            val cutSteps = opcodes(plan.authorCut.method)
            val descriptionSteps = opcodes(plan.description)
            assertThrows(PatchException::class.java) { unfoldLongTextPatch.execute(context) }
            assertEquals("${build.name}: the post row composer was edited before the refusal", cutSteps, opcodes(plan.authorCut.method))
            assertEquals("${build.name}: the blog description was edited before the refusal", descriptionSteps, opcodes(plan.description))
            assertFlags(context, 0)
        }
    }

    @Test fun `a Tumblr TV card or reply preview that keeps itself past v15 refuses`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = classes(build)
            val plan = PatchContexts.of(classes).resolveUnfoldLongText()
            for (method in listOf(plan.caption, plan.note)) {
                val refused = assertThrows(PatchException::class.java) {
                    PatchContexts.of(PatchContexts.withMoreLocals(classes, method)).resolveUnfoldLongText()
                }
                assertTrue("${build.name}: ${refused.message}", refused.message!!.contains("past what the added call can name"))
            }
        }
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
