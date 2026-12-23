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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The font a paragraph's style brings goes through the extension where post text is drawn and where
 * it's measured, the formats go through it before they're put on the text, and nothing else moves.
 */
@Category(FixtureTests::class)
class PlainPostTextFixtureTest {
    /** The class that draws post text, its style and font enums, and the color format. */
    private fun slice(build: File): List<ClassDef> {
        val drawer = FixtureDex.classesWhere(build, { true }) { COLOR_FAILURE in it.strings() }.single()
        val fonts = drawer.methods.flatMap { it.instructionList() }.mapNotNull { it.methodRef() }
            .filter { it.returnType.startsWith("Lcom/tumblr/font/") }
        val enums = fonts.flatMap { listOf(it.definingClass, it.returnType) }.toSet()
        return listOf(drawer) + FixtureDex.classes(build, enums + COLOR_FORMAT).values
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + slice(build))

    private fun steps(method: Method, added: Set<Int> = emptySet()): List<Opcode> =
        method.instructionList().filterIndexed { at, _ -> at !in added }.map { it.opcode }.filter { it != Opcode.NOP }
            .map { if (it == Opcode.GOTO_16 || it == Opcode.GOTO_32) Opcode.GOTO else it }

    private fun Instruction.calls(hook: String): Boolean = methodRef()?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == hook
    } == true

    private fun lands(step: Instruction, register: Int) =
        step.opcode == Opcode.MOVE_RESULT_OBJECT && (step as OneRegisterInstruction).registerA == register

    @Test fun `both fonts and the formats go through the extension, and nothing else moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolvePostText()
            val formatter = plan.formatter
            val list = formatter.parameterRegisterNumber(plan.formats)
            assertTrue("${build.name}: the formatter is the one that knows colors", formatter.instructionList().any {
                it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == COLOR_FORMAT
            })
            assertEquals("${build.name}: drawn and measured", 2, plan.fonts.size)
            val formatSteps = steps(formatter)
            val fontSteps = plan.fonts.map { steps(it.method) }

            plainPostTextPatch.execute(context)

            for ((site, was) in plan.fonts.zip(fontSteps)) {
                val built = site.method.instructionList()
                val where = "${build.name} ${site.method.name}"
                assertTrue("$where: the hook takes the style and its font",
                    built[site.at].calls(POST_FONT_HOOK) && built[site.at].namedRegisters() == listOf(site.style, site.font))
                assertTrue(lands(built[site.at + 1], site.font))
                assertEquals("$where: the answer is a font again", Opcode.CHECK_CAST, built[site.at + 2].opcode)
                assertEquals(site.type, (built[site.at + 2] as ReferenceInstruction).reference.toString())
                assertEquals("$where: and the typeface is made of it", "Landroid/graphics/Typeface;", built[site.at + 3].methodRef()?.returnType)
                assertEquals(site.font, built[site.at + 3].namedRegisters()[1])
                assertEquals("$where keeps every step of its own", was, steps(site.method, setOf(site.at, site.at + 1, site.at + 2)))
            }
            val built = formatter.instructionList()
            assertTrue("${build.name}: the formats go to the hook first thing", built[0].calls(POST_FORMATS_HOOK))
            assertEquals(list, (built[0] as RegisterRangeInstruction).startRegister)
            assertTrue("${build.name}: and its answer is the list Tumblr walks", lands(built[1], list))
            assertEquals("${build.name}: the formatter keeps every step of its own", formatSteps, steps(formatter, setOf(0, 1)))
            assertFlags(context, 1)
        }
    }

    @Test fun `a style whose font isn't used at once refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolvePostText()
            val last = plan.fonts.last()
            last.method.replaceInstruction(last.at - 1, "nop")
            val before = (plan.fonts.map { it.method } + plan.formatter).map { steps(it) }
            assertThrows(PatchException::class.java) { plainPostTextPatch.execute(context) }
            assertEquals("${build.name}: edited before the refusal", before, (plan.fonts.map { it.method } + plan.formatter).map { steps(it) })
            assertFlags(context, 0)
        }
    }

    @Test fun `the style and font enums still name the constants the extension looks for`() {
        for (build in Fixtures.declaredBuilds()) {
            val names = slice(build).filter { it.superclass == "Ljava/lang/Enum;" }
                .associate { owner -> owner.type to owner.methods.single { it.name == "<clinit>" }.strings() }
            assertEquals("${build.name}: one style enum and one font enum", 2, names.size)
            assertTrue(names.values.any { "QUIRKY" in it && "CODE" in it })
            assertTrue(names.values.any { "FAIRWATER" in it && "FAVORIT" in it })
        }
    }

    private fun assertFlags(context: BytecodePatchContext, answer: Int) {
        val status = context.mutableClassDefBy(SETTINGS_STATUS)
        for (flag in listOf("plainPostText", "postTextStyle")) {
            val first = status.methods.single { it.name == flag }.instructionList().first()
            assertEquals("$flag answers $answer", answer,
                (first as NarrowLiteralInstruction).narrowLiteral)
        }
    }
}
