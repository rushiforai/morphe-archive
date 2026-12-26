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
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Open the exact reblog in each declared build: the header's bind and its blog name tap each reach the extension first. */
@Category(FixtureTests::class)
class OpenExactReblogFixtureTest {
    @Test
    fun `each declared build hands the header's post over and asks before a reblog name opens the blog`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { POST_HEADER_SOURCE in it.strings() }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val plan = context.resolveExactReblog()
            val binder = plan.binder.instructionList()
            val opener = plan.opener.instructionList()
            assertTrue("${build.name}: the tap opens the blog from the header",
                opener.any { it.methodRef()?.parameterTypes?.size == 3 })

            openExactReblogPatch.execute(context)

            val bound = context.bodyOf(plan.binder)
            assertEquals(Opcode.INVOKE_STATIC_RANGE, bound[0].opcode)
            assertEquals(EXACT_REBLOG_HEADER_HOOK, bound[0].methodRef().toString())
            val post = plan.binder.implementation!!.registerCount - 4
            assertEquals("${build.name}: the post, then its holder", listOf(post, post + 1), bound[0].namedRegisters())
            assertEquals(binder.map { it.opcode }, bound.drop(1).map { it.opcode })

            val asked = context.bodyOf(plan.opener)
            assertEquals(EXACT_REBLOG_OPEN_HOOK, asked[0].methodRef().toString())
            assertEquals(Opcode.MOVE_RESULT, asked[1].opcode)
            assertEquals(Opcode.IF_EQZ, asked[2].opcode)
            assertEquals(Opcode.RETURN_VOID, asked[3].opcode)
            assertEquals("${build.name}: a no goes on to Tumblr's own first step", 4,
                (asked[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals((asked[1] as OneRegisterInstruction).registerA, 0)
            assertEquals(opener.map { it.opcode }, asked.drop(4).map { it.opcode })
        }
    }

    private fun BytecodePatchContext.bodyOf(method: Method): List<Instruction> =
        mutableClassDefBy(method.definingClass).methods
            .single { it.name == method.name && it.parameterTypes == method.parameterTypes }
            .instructionList()
}
