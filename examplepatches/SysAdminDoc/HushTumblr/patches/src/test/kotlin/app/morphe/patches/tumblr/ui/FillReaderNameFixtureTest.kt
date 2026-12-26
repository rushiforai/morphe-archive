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
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.timeline.TEXT_BLOCK
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The factory that makes a paragraph's text goes through the extension with the paragraph's block,
 * its answer makes the text, and nothing else moves.
 */
@Category(FixtureTests::class)
class FillReaderNameFixtureTest {
    private fun context(build: File) = PatchContexts.of(
        ExtensionDex.classes() + FixtureDex.classesWhere(build, { true }) { COLOR_FAILURE in it.strings() },
    )

    private fun steps(method: Method, added: Set<Int> = emptySet()): List<Opcode> =
        method.instructionList().filterIndexed { at, _ -> at !in added }.map { it.opcode }.filter { it != Opcode.NOP }

    private fun Instruction.calls(hook: String): Boolean = methodRef()?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == hook
    } == true

    @Test fun `the factory goes through the extension with the block before it makes the text`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val site = context.resolveReaderNameSite()
            assertEquals("${build.name}: it makes a paragraph's text from its block", listOf(TEXT_BLOCK),
                site.method.parameterTypes.map(Any::toString))
            val was = steps(site.method)

            fillReaderNamePatch.execute(context)

            val built = site.method.instructionList()
            val where = "${build.name} ${site.method.name}"
            assertTrue("$where: the hook takes the factory and the block",
                built[site.at].calls(READER_NAME_HOOK) && built[site.at].namedRegisters() == listOf(site.factory, site.block))
            assertTrue("$where: its answer is the factory", built[site.at + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (built[site.at + 1] as OneRegisterInstruction).registerA == site.factory)
            val makes = built.indexOfFirst { it.methodRef()?.name == "newSpannable" }
            assertTrue("$where: and it makes the text", makes > site.at + 1 && built[makes].namedRegisters().first() == site.factory)
            assertEquals("$where keeps every step of its own", was, steps(site.method, setOf(site.at, site.at + 1)))
            assertFlags(context, 1)
        }
    }

    @Test fun `a block read over before the hook refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val site = context.resolveReaderNameSite()
            site.method.addInstructions(0, "const/4 v${site.block}, 0x0")
            val before = steps(site.method)
            assertThrows(PatchException::class.java) { fillReaderNamePatch.execute(context) }
            assertEquals("${build.name}: edited before the refusal", before, steps(site.method))
            assertFlags(context, 0)
        }
    }

    private fun assertFlags(context: BytecodePatchContext, answer: Int) {
        val status = context.mutableClassDefBy(SETTINGS_STATUS)
        for (flag in listOf("fillReaderName", "readerNameText")) {
            val first = status.methods.single { it.name == flag }.instructionList().first()
            assertEquals("$flag answers $answer", answer, (first as NarrowLiteralInstruction).narrowLiteral)
        }
    }
}
