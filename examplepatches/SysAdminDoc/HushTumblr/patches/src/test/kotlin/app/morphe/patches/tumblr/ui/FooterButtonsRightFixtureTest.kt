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
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Footer buttons on the right: the footer row's arrangement goes to the extension with
 * `Arrangement.End` beside it, and reply, reblog and like's shares of the row each go to it with the
 * plain modifier they were made from. Tumblr's own steps are otherwise unchanged.
 */
@Category(FixtureTests::class)
class FooterButtonsRightFixtureTest {
    /** The footer and Compose's Start and End, then the classes the footer calls into (the arrangement holder). */
    private fun classes(build: File): List<ClassDef> {
        val first = FixtureDex.classesWhere(build, { true }) { method ->
            method.strings().any { it.startsWith(POST_FOOTER_NOTE) || it == ARRANGEMENT_START || it == ARRANGEMENT_END }
        }
        val called = first.flatMap { owner -> owner.methods.flatMap { m -> m.instructionList().mapNotNull { it.methodRef()?.definingClass } } }
            .toSet() - first.map { it.type }.toSet()
        return ExtensionDex.classes() + first + FixtureDex.classes(build, called).values
    }

    private fun Instruction.call(): String? = methodRef()?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
    }

    @Test fun `each declared build hands the footer row's arrangement and its three shares to the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(classes(build))
            val plan = context.resolveFooterLayout()
            val name = "${build.name}: ${plan.footer.definingClass}->${plan.footer.name}"
            val before = plan.footer.instructionList().map { it.opcode }
            assertEquals("$name: reply, reblog and like each get a share", 3, plan.widths.size)
            assertTrue("$name: the end getter answers Compose's End", plan.endGetter.endsWith("()${plan.arrangement}"))

            footerButtonsRightPatch.execute(context)

            val body = context.mutableClassDefBy(plan.footer.definingClass).methods
                .single { it.name == plan.footer.name && it.parameterTypes == plan.footer.parameterTypes }.instructionList()
            assertEquals("$name: five steps for the arrangement and four for each share", before.size + 5 + 3 * 4, body.size)

            val at = plan.arrangeAt
            assertEquals("$name: End is read from the holder", plan.endGetter, body[at].call())
            assertEquals(name, listOf(plan.holder), body[at].namedRegisters())
            assertEquals(name, listOf(plan.scratch), body[at + 1].namedRegisters())
            assertEquals("$name: the extension picks the arrangement", FOOTER_ARRANGE_HOOK, body[at + 2].call())
            assertEquals(name, listOf(plan.start, plan.scratch), body[at + 2].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, body[at + 3].opcode)
            assertEquals(name, listOf(plan.start), body[at + 3].namedRegisters())
            assertEquals(name, Opcode.CHECK_CAST, body[at + 4].opcode)
            assertEquals(name, plan.arrangement, ((body[at + 4] as ReferenceInstruction).reference as TypeReference).type)

            val widths = body.indices.filter { body[it].call() == FOOTER_WIDTH_HOOK }
            assertEquals("$name: each share goes to the extension", 3, widths.size)
            widths.forEach { hook ->
                val result = body[hook].namedRegisters().first()
                assertEquals(name, Opcode.MOVE_OBJECT_FROM16, body[hook - 1].opcode)
                assertEquals("$name: with the plain modifier carried down", body[hook - 1].namedRegisters().first(), body[hook].namedRegisters()[1])
                assertEquals("$name: its share was just kept there", Opcode.MOVE_RESULT_OBJECT, body[hook - 2].opcode)
                assertEquals(name, listOf(result), body[hook - 2].namedRegisters())
                assertEquals(name, listOf(result), body[hook + 1].namedRegisters())
                assertEquals(name, plan.modifier, ((body[hook + 2] as ReferenceInstruction).reference as TypeReference).type)
            }

            val added = setOf(at, at + 1, at + 2, at + 3, at + 4) + widths.flatMap { listOf(it - 1, it, it + 1, it + 2) }
            assertEquals("$name keeps every step of its own", before, body.indices.filter { it !in added }.map { body[it].opcode })
            for (flag in listOf("footerButtonsRight", "footerLayout")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }.implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }
}
