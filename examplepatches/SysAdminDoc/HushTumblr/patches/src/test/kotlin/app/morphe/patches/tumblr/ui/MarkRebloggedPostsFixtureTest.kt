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
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Mark posts you already reblogged in each declared build: Tumblr's add and remove of a reblogged
 * id, the reblog state's answer and the reblog button's label each reach the extension once, with
 * Tumblr's own code kept around them.
 */
@Category(FixtureTests::class)
class MarkRebloggedPostsFixtureTest {
    @Test
    fun `each declared build hands the reblogged ids, the reblog state and the button's label over`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + reblogClasses(build))
            val plan = context.resolveRebloggedPosts()
            val stock = listOf(plan.noted, plan.undone, plan.builder, plan.button).map { it.instructionList() }
            val asked = stock[2][plan.markAt - 2]
            assertTrue("${build.name}: the state asks Tumblr's list", asked.methodRef()?.name.orEmpty().isNotEmpty())
            assertEquals("${build.name}: the answer kept", plan.result, (stock[2][plan.markAt - 1] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the label read as text", plan.label, (stock[3][plan.labelAt - 1] as OneRegisterInstruction).registerA)
            assertNotEquals(plan.label, plan.scratch)
            assertTrue("${build.name}: the lit getter", plan.getter.endsWith("()Z"))

            markRebloggedPostsPatch.execute(context)

            val noted = context.bodyOf(plan.noted)
            assertEquals(REBLOG_NOTED_HOOK, noted[0].methodRef().toString())
            assertEquals(REBLOG_UNDONE_HOOK, context.bodyOf(plan.undone)[0].methodRef().toString())
            assertKept(build, stock[0], noted, setOf(0))

            val built = context.bodyOf(plan.builder)
            val mark = built.indices.single { built[it].methodRef()?.toString() == REBLOG_MARKED_HOOK }
            assertEquals("${build.name}: right after the answer", plan.markAt, mark)
            assertEquals(listOf(plan.result, plan.post, plan.id), built[mark].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, built[mark + 1].opcode)
            assertEquals(plan.result, (built[mark + 1] as OneRegisterInstruction).registerA)
            assertKept(build, stock[2], built, setOf(mark, mark + 1))

            val drawn = context.bodyOf(plan.button)
            val label = drawn.indices.single { drawn[it].methodRef()?.toString() == REBLOG_LABEL_HOOK }
            assertEquals("${build.name}: right after the label", plan.labelAt + 3, label)
            val copy = drawn[plan.labelAt] as TwoRegisterInstruction
            assertEquals(Opcode.MOVE_OBJECT_FROM16, drawn[plan.labelAt].opcode)
            assertEquals(listOf(plan.scratch, plan.state), listOf(copy.registerA, copy.registerB))
            assertEquals(plan.getter, drawn[plan.labelAt + 1].methodRef().toString())
            assertEquals(listOf(plan.label, plan.scratch), drawn[label].namedRegisters())
            assertKept(build, stock[3], drawn, (plan.labelAt..plan.labelAt + 4).toSet())
        }
        assertTrue(dashboardPagePatch in markRebloggedPostsPatch.dependencies)
    }

    private fun assertKept(build: File, stock: List<Instruction>, patched: List<Instruction>, added: Set<Int>) {
        assertEquals("${build.name}: Tumblr's own code around it", stock.map { it.opcode.kind() },
            patched.filterIndexed { index, _ -> index !in added }.map { it.opcode.kind() })
    }

    private fun Opcode.kind(): Opcode = if (this == Opcode.GOTO_16 || this == Opcode.GOTO_32) Opcode.GOTO else this

    private fun BytecodePatchContext.bodyOf(method: Method): List<Instruction> =
        mutableClassDefBy(method.definingClass).methods
            .single { it.name == method.name && it.parameterTypes == method.parameterTypes }
            .instructionList()

    /** The list's class and the footer's controls, then every class naming either the list or the reblog state. */
    private fun reblogClasses(build: File) = FixtureDex.classesWhere(build, { true }) { method ->
        method.strings().any { it == REBLOG_IDS_KEY || it.startsWith(FOOTER_CONTROLS) }
    }.let { first ->
        val list = first.filter { owner -> owner.methods.any { REBLOG_IDS_KEY in it.strings() } }.map { it.type }.toSet()
        val states = first.flatMap { it.methods }.filter { method -> method.strings().any { it.startsWith("$FOOTER_CONTROLS$REBLOG_CONTROL (") } }
            .mapNotNull { it.parameterTypes.firstOrNull()?.toString() }.toSet()
        val known = first.map { it.type }.toSet()
        first + FixtureDex.classesWhere(build, { true }) { method ->
            method.definingClass !in known && (method.definingClass in states ||
                method.instructionList().any { it.methodRef()?.definingClass in list })
        }
    }
}
